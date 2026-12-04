package com.example.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.model.OrderStatus
import com.example.model.RepairOrder
import com.example.util.Formatters

data class AlertEvaluation(
    val dueTodayOrders: List<RepairOrder>,
    val staleReadyOrders: List<RepairOrder>
)

data class AlertCheckResult(
    val dueTodayCount: Int,
    val staleReadyCount: Int,
    val permissionGranted: Boolean,
    val notificationsSent: Int
)

object DeliveryAlertNotifier {
    const val CHANNEL_ID = "tallerfix_delivery_alerts"
    const val CHANNEL_NAME = "Alertas de entrega TallerFix"
    const val NOTIF_ID_DUE_TODAY = 1001
    const val NOTIF_ID_STALE_READY = 1002
    const val NOTIF_ID_MANUAL_OK = 1003
    const val TWENTY_FOUR_HOURS_MILLIS = 24L * 60L * 60L * 1000L

    fun evaluateAlerts(
        orders: List<RepairOrder>,
        nowMillis: Long = System.currentTimeMillis()
    ): AlertEvaluation {
        val dueToday = orders.filter { order ->
            order.status != OrderStatus.ENTREGADO &&
                Formatters.isSameLocalDay(order.estimatedDeliveryMillis, nowMillis)
        }
        val staleReady = orders.filter { order ->
            order.status == OrderStatus.LISTO_PARA_ENTREGAR &&
                (nowMillis - order.updatedAtMillis) >= TWENTY_FOUR_HOURS_MILLIS
        }
        return AlertEvaluation(
            dueTodayOrders = dueToday,
            staleReadyOrders = staleReady
        )
    }

    fun buildDueTodayMessage(count: Int): String =
        "Entregas para hoy: tienes $count equipos programados para entregar hoy"

    fun buildDueTodayBigText(orders: List<RepairOrder>): String {
        val header = buildDueTodayMessage(orders.size)
        val details = orders.take(5).joinToString("\n") { order ->
            "• ${order.orderCode} · ${order.deviceModel} (${order.clientName})"
        }
        val extra = if (orders.size > 5) "\n• y ${orders.size - 5} equipo(s) más..." else ""
        return "$header\n$details$extra"
    }

    fun buildStaleReadyMessage(orders: List<RepairOrder>): String {
        return if (orders.size == 1) {
            val single = orders.first()
            "Aviso pendiente: ${single.deviceModel} (${single.orderCode}) lleva más de 24 h listo para entregar. Recuerda avisar a ${single.clientName}."
        } else {
            "Tienes ${orders.size} equipos marcados como \"Listo para entregar\" desde hace más de 24 horas. Recuerda avisar a los clientes."
        }
    }

    fun buildStaleReadyBigText(orders: List<RepairOrder>): String {
        val header = buildStaleReadyMessage(orders)
        val details = orders.take(5).joinToString("\n") { order ->
            "• ${order.orderCode} · ${order.clientName} (${order.deviceModel})"
        }
        val extra = if (orders.size > 5) "\n• y ${orders.size - 5} equipo(s) más..." else ""
        return "$header\n$details$extra"
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Recordatorios diarios de entregas programadas y equipos listos sin retirar."
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun checkAndNotify(
        context: Context,
        orders: List<RepairOrder>,
        isManualTest: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ): AlertCheckResult {
        val evaluation = evaluateAlerts(orders, nowMillis)
        val permissionGranted = hasNotificationPermission(context)
        if (!permissionGranted) {
            return AlertCheckResult(
                dueTodayCount = evaluation.dueTodayOrders.size,
                staleReadyCount = evaluation.staleReadyOrders.size,
                permissionGranted = false,
                notificationsSent = 0
            )
        }

        ensureNotificationChannel(context)
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) {
            return AlertCheckResult(
                dueTodayCount = evaluation.dueTodayOrders.size,
                staleReadyCount = evaluation.staleReadyOrders.size,
                permissionGranted = false,
                notificationsSent = 0
            )
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            2001,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        var sentCount = 0

        if (evaluation.dueTodayOrders.isNotEmpty()) {
            val shortText = buildDueTodayMessage(evaluation.dueTodayOrders.size)
            val bigText = buildDueTodayBigText(evaluation.dueTodayOrders)
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification_repair)
                .setContentTitle("Entregas para hoy")
                .setContentText(shortText)
                .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(contentPendingIntent)
                .build()
            manager.notify(NOTIF_ID_DUE_TODAY, notification)
            sentCount++
        }

        if (evaluation.staleReadyOrders.isNotEmpty()) {
            val shortText = buildStaleReadyMessage(evaluation.staleReadyOrders)
            val bigText = buildStaleReadyBigText(evaluation.staleReadyOrders)
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification_repair)
                .setContentTitle("Recordatorio: equipos listos (+24h)")
                .setContentText(shortText)
                .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(contentPendingIntent)
                .build()
            manager.notify(NOTIF_ID_STALE_READY, notification)
            sentCount++
        }

        if (isManualTest && sentCount == 0) {
            val summaryText = "Revisión completada: no hay entregas pendientes para hoy ni equipos listos con más de 24 h."
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification_repair)
                .setContentTitle("TallerFix · Alertas al día")
                .setContentText(summaryText)
                .setStyle(NotificationCompat.BigTextStyle().bigText(summaryText))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(contentPendingIntent)
                .build()
            manager.notify(NOTIF_ID_MANUAL_OK, notification)
            sentCount++
        }

        return AlertCheckResult(
            dueTodayCount = evaluation.dueTodayOrders.size,
            staleReadyCount = evaluation.staleReadyOrders.size,
            permissionGranted = true,
            notificationsSent = sentCount
        )
    }
}
