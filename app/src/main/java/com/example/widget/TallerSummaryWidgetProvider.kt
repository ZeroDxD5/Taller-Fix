package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.ROUTE_DASHBOARD
import com.example.ROUTE_NEW_ORDER
import com.example.data.TallerFixDatabase
import com.example.data.toDomain
import com.example.model.OrderStatus
import com.example.model.RepairOrder
import com.example.util.Formatters
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

data class WidgetCounts(
    val pendingCount: Int,
    val dueTodayCount: Int
)

class TallerSummaryWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        if (appWidgetIds.isEmpty()) return
        val appContext = context.applicationContext
        val pendingResult = goAsync()
        widgetScope.launch {
            try {
                updateWidgetsFromDatabase(appContext, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH_WIDGET) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val ids = manager.getAppWidgetIds(
                ComponentName(appContext, TallerSummaryWidgetProvider::class.java)
            )
            if (ids.isNotEmpty()) {
                val pendingResult = goAsync()
                widgetScope.launch {
                    try {
                        updateWidgetsFromDatabase(appContext, manager, ids)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }

    companion object {
        const val ACTION_REFRESH_WIDGET = "com.example.widget.ACTION_REFRESH_WIDGET"
        private const val REQUEST_CODE_OPEN_DASHBOARD = 3101
        private const val REQUEST_CODE_OPEN_NEW_ORDER = 3102
        private const val REQUEST_CODE_REFRESH = 3103

        private val widgetScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun computeWidgetCounts(
            orders: List<RepairOrder>,
            nowMillis: Long = System.currentTimeMillis()
        ): WidgetCounts {
            val pending = orders.count { it.isPending }
            val dueToday = orders.count { order ->
                order.status != OrderStatus.ENTREGADO &&
                    Formatters.isSameLocalDay(order.estimatedDeliveryMillis, nowMillis)
            }
            return WidgetCounts(
                pendingCount = pending,
                dueTodayCount = dueToday
            )
        }

        fun refreshAllWidgets(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val ids = manager.getAppWidgetIds(
                ComponentName(appContext, TallerSummaryWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return
            widgetScope.launch {
                updateWidgetsFromDatabase(appContext, manager, ids)
            }
        }

        private suspend fun updateWidgetsFromDatabase(
            appContext: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val orders = runCatching {
                TallerFixDatabase.getInstance(appContext)
                    .repairOrderDao()
                    .getAllOrdersSnapshot()
                    .map { it.toDomain() }
            }.getOrDefault(emptyList())

            val counts = computeWidgetCounts(orders)
            appWidgetIds.forEach { widgetId ->
                val views = buildRemoteViews(appContext, counts)
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }

        fun buildRemoteViews(appContext: Context, counts: WidgetCounts): RemoteViews {
            val views = RemoteViews(appContext.packageName, R.layout.widget_taller_summary)
            views.setTextViewText(R.id.widget_tv_pending, "Pendientes: ${counts.pendingCount}")
            views.setTextViewText(R.id.widget_tv_due_today, "Para hoy: ${counts.dueTodayCount}")

            val openAppIntent = Intent(appContext, MainActivity::class.java).apply {
                putExtra(MainActivity.EXTRA_OPEN_ROUTE, ROUTE_DASHBOARD)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            val openAppPendingIntent = PendingIntent.getActivity(
                appContext,
                REQUEST_CODE_OPEN_DASHBOARD,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_header, openAppPendingIntent)

            val newOrderIntent = Intent(appContext, MainActivity::class.java).apply {
                action = "com.example.widget.ACTION_OPEN_NEW_ORDER"
                putExtra(MainActivity.EXTRA_OPEN_ROUTE, ROUTE_NEW_ORDER)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            val newOrderPendingIntent = PendingIntent.getActivity(
                appContext,
                REQUEST_CODE_OPEN_NEW_ORDER,
                newOrderIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_btn_new_order, newOrderPendingIntent)

            val refreshIntent = Intent(appContext, TallerSummaryWidgetProvider::class.java).apply {
                action = ACTION_REFRESH_WIDGET
            }
            val refreshPendingIntent = PendingIntent.getBroadcast(
                appContext,
                REQUEST_CODE_REFRESH,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_btn_refresh, refreshPendingIntent)

            return views
        }
    }
}
