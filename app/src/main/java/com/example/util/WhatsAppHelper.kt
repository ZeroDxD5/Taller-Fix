package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import com.example.model.CheckItemKey
import com.example.model.CheckStatus
import com.example.model.OrderStatus
import com.example.model.RepairOrder
import com.example.model.WARRANTY_CONDITIONS_TEXT

object WhatsAppHelper {
    fun buildReceiptMessage(order: RepairOrder): String {
        val checkSummary = CheckItemKey.entries.joinToString(separator = "\n") { item ->
            val status = order.receptionCheck[item] ?: CheckStatus.SIN_PROBAR
            val icon = when (status) {
                CheckStatus.FUNCIONA -> "✅"
                CheckStatus.NO_FUNCIONA -> "❌"
                CheckStatus.SIN_PROBAR -> "⚪"
            }
            "• ${item.label}: $icon ${status.label}"
        }

        val repairSection = if (order.repairNotes.isNotBlank()) {
            "\n*Trabajo realizado:* ${order.repairNotes.trim()}"
        } else {
            ""
        }

        return buildString {
            appendLine("¡Hola ${order.clientName}! Te saludamos de *TallerFix* 📱🔧")
            appendLine()
            appendLine("*Comprobante de Orden:* ${order.orderCode}")
            appendLine("*Fecha de ingreso:* ${Formatters.formatDateTime(order.createdAtMillis)}")
            appendLine("*Equipo:* ${order.deviceModel}")
            appendLine("*Falla reportada:* ${order.reportedIssue}")
            append("*Estado actual:* ${order.status.label}")
            if (repairSection.isNotEmpty()) {
                append(repairSection)
            }
            appendLine()
            appendLine()
            appendLine("*Chequeo de recepción:*")
            appendLine(checkSummary)
            appendLine()
            appendLine("*Entrega estimada:* ${Formatters.formatDate(order.estimatedDeliveryMillis)}")
            appendLine("*Presupuesto estimado:* ${Formatters.formatCurrency(order.estimatedBudget)}")
            appendLine()
            appendLine("*Garantía y Condiciones:*")
            append(WARRANTY_CONDITIONS_TEXT)
        }
    }

    fun buildStatusNotificationMessage(
        order: RepairOrder,
        statusOverride: OrderStatus = order.status,
        priceOverride: Double = order.estimatedBudget
    ): String {
        return when (statusOverride) {
            OrderStatus.RECIBIDO,
            OrderStatus.EN_DIAGNOSTICO,
            OrderStatus.EN_REPARACION ->
                "Hola ${order.clientName}, te informamos que tu ${order.deviceModel} (Orden #${order.orderCode}) ya está siendo revisado en nuestro taller."

            OrderStatus.ESPERANDO_REPUESTO ->
                "Hola ${order.clientName}, ya gestionamos el repuesto para tu ${order.deviceModel} (Orden #${order.orderCode}). Te avisamos apenas llegue."

            OrderStatus.LISTO_PARA_ENTREGAR ->
                "Hola ${order.clientName}, ¡buenas noticias! Tu ${order.deviceModel} (Orden #${order.orderCode}) ya está reparado y probado. El total es ${Formatters.formatCurrency(priceOverride)}. ¡Te esperamos para retirarlo!"

            OrderStatus.ENTREGADO ->
                "Hola ${order.clientName}, gracias por retirar tu ${order.deviceModel} (Orden #${order.orderCode}). Recuerda que cuentas con 30 días de garantía sobre la reparación realizada."
        }
    }

    fun sanitizePhoneForWhatsApp(rawPhone: String): String =
        rawPhone.filter { it.isDigit() }

    fun openWhatsAppReceipt(context: Context, order: RepairOrder): Result<Unit> =
        launchWhatsAppWithMessage(
            context = context,
            rawPhone = order.clientPhone,
            message = buildReceiptMessage(order)
        )

    fun openWhatsAppStatusNotification(
        context: Context,
        order: RepairOrder,
        statusOverride: OrderStatus = order.status,
        priceOverride: Double = order.estimatedBudget
    ): Result<Unit> =
        launchWhatsAppWithMessage(
            context = context,
            rawPhone = order.clientPhone,
            message = buildStatusNotificationMessage(
                order = order,
                statusOverride = statusOverride,
                priceOverride = priceOverride
            )
        )

    private fun launchWhatsAppWithMessage(
        context: Context,
        rawPhone: String,
        message: String
    ): Result<Unit> {
        val sanitizedPhone = sanitizePhoneForWhatsApp(rawPhone)
        if (sanitizedPhone.isBlank()) {
            return Result.failure(IllegalArgumentException("El número de teléfono del cliente no es válido."))
        }
        val encodedText = Uri.encode(message)
        val uri = Uri.parse("https://wa.me/$sanitizedPhone?text=$encodedText")

        val baseIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        val installedWhatsApp = findInstalledWhatsAppPackage(context.packageManager)
        if (installedWhatsApp != null) {
            baseIntent.setPackage(installedWhatsApp)
        }

        return try {
            context.startActivity(baseIntent)
            Result.success(Unit)
        } catch (_: ActivityNotFoundException) {
            try {
                val fallbackIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallbackIntent)
                Result.success(Unit)
            } catch (_: ActivityNotFoundException) {
                Result.failure(
                    IllegalStateException("No se encontró WhatsApp ni un navegador para abrir el enlace.")
                )
            }
        }
    }

    private fun findInstalledWhatsAppPackage(pm: PackageManager): String? {
        val candidates = listOf("com.whatsapp", "com.whatsapp.w4b")
        return candidates.firstOrNull { pkg ->
            runCatching { pm.getPackageInfo(pkg, 0) }.isSuccess
        }
    }
}
