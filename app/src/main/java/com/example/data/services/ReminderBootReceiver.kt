package com.example.data.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.widget.PrayerAppWidgetProvider

/**
 * Reschedules all prayer, Adhan, Iqama, pre-Adhan, Athkar, Surah, Salawat, and
 * daily inspiration alarms automatically after device reboot, app update, or
 * system time/timezone changes.
 */
class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action in SUPPORTED_ACTIONS) {
            val appContext = context.applicationContext
            try {
                ReminderAlarmScheduler.rescheduleFromPreferences(appContext)
            } catch (_: Exception) {
            }
            try {
                PrayerAppWidgetProvider.updateAllWidgets(appContext)
            } catch (_: Exception) {
            }
        }
    }

    companion object {
        const val ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED =
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"

        val SUPPORTED_ACTIONS: Set<String> = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_LOCKED_BOOT_COMPLETED,
            "android.intent.action.QUICKBOOT_POWERON",
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED
        )
    }
}
