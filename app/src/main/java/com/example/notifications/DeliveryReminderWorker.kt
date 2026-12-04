package com.example.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.TallerFixDatabase
import com.example.data.toDomain
import java.util.Calendar
import java.util.concurrent.TimeUnit

class DeliveryReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = AlertPreferences(applicationContext)
        if (!prefs.getAlertSettings().enabled) {
            return Result.success()
        }
        val dao = TallerFixDatabase.getInstance(applicationContext).repairOrderDao()
        val orders = dao.getAllOrdersSnapshot().map { it.toDomain() }
        DeliveryAlertNotifier.checkAndNotify(
            context = applicationContext,
            orders = orders,
            isManualTest = false
        )
        return Result.success()
    }
}

object DeliveryAlertScheduler {
    const val UNIQUE_DAILY_WORK_NAME = "tallerfix_daily_delivery_alerts"

    fun computeInitialDelayMillis(
        targetHour: Int,
        targetMinute: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val targetCal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, targetHour.coerceIn(0, 23))
            set(Calendar.MINUTE, targetMinute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMillis) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return (targetCal.timeInMillis - nowMillis).coerceAtLeast(0L)
    }

    fun scheduleOrCancelFromPreferences(context: Context) {
        val appContext = context.applicationContext
        val settings = AlertPreferences(appContext).getAlertSettings()
        val workManager = WorkManager.getInstance(appContext)
        if (!settings.enabled) {
            workManager.cancelUniqueWork(UNIQUE_DAILY_WORK_NAME)
            return
        }

        val initialDelayMillis = computeInitialDelayMillis(
            targetHour = settings.hour,
            targetMinute = settings.minute
        )

        val request = PeriodicWorkRequestBuilder<DeliveryReminderWorker>(
            24L,
            TimeUnit.HOURS
        )
            .setInitialDelay(initialDelayMillis, TimeUnit.MILLISECONDS)
            .build()

        workManager.enqueueUniquePeriodicWork(
            UNIQUE_DAILY_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun saveAndSchedule(
        context: Context,
        enabled: Boolean,
        hour: Int,
        minute: Int
    ): AlertSettings {
        val appContext = context.applicationContext
        val prefs = AlertPreferences(appContext)
        prefs.saveAlertSettings(enabled = enabled, hour = hour, minute = minute)
        scheduleOrCancelFromPreferences(appContext)
        return prefs.getAlertSettings()
    }
}
