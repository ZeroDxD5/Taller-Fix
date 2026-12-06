package com.example.notifications

import android.content.Context
import java.util.Locale

data class AlertSettings(
    val enabled: Boolean = true,
    val hour: Int = 9,
    val minute: Int = 0
) {
    fun formattedTime(): String = String.format(Locale.US, "%02d:%02d", hour, minute)
}

class AlertPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun getAlertSettings(): AlertSettings {
        val enabled = prefs.getBoolean(KEY_ALERTS_ENABLED, true)
        val hour = prefs.getInt(KEY_ALERT_HOUR, DEFAULT_HOUR).coerceIn(0, 23)
        val minute = prefs.getInt(KEY_ALERT_MINUTE, DEFAULT_MINUTE).coerceIn(0, 59)
        return AlertSettings(
            enabled = enabled,
            hour = hour,
            minute = minute
        )
    }

    fun saveAlertSettings(enabled: Boolean, hour: Int, minute: Int) {
        prefs.edit()
            .putBoolean(KEY_ALERTS_ENABLED, enabled)
            .putInt(KEY_ALERT_HOUR, hour.coerceIn(0, 23))
            .putInt(KEY_ALERT_MINUTE, minute.coerceIn(0, 59))
            .apply()
    }

    fun hasAskedNotificationPermission(): Boolean =
        prefs.getBoolean(KEY_ASKED_NOTIF_PERMISSION, false)

    fun markAskedNotificationPermission() {
        prefs.edit().putBoolean(KEY_ASKED_NOTIF_PERMISSION, true).apply()
    }

    fun isTutorialCompleted(): Boolean =
        prefs.getBoolean(KEY_TUTORIAL_COMPLETED, false)

    fun setTutorialCompleted(completed: Boolean = true) {
        prefs.edit().putBoolean(KEY_TUTORIAL_COMPLETED, completed).apply()
    }

    companion object {
        private const val PREFS_NAME = "tallerfix_alert_prefs"
        private const val KEY_ALERTS_ENABLED = "alerts_enabled"
        private const val KEY_ALERT_HOUR = "alert_hour"
        private const val KEY_ALERT_MINUTE = "alert_minute"
        private const val KEY_ASKED_NOTIF_PERMISSION = "asked_notif_permission"
        private const val KEY_TUTORIAL_COMPLETED = "tutorial_completado"
        const val DEFAULT_HOUR = 9
        const val DEFAULT_MINUTE = 0
    }
}
