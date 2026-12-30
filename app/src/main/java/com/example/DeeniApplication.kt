package com.example

import android.app.Application
import com.example.data.services.ReminderAlarmScheduler
import com.example.widget.PrayerAppWidgetProvider

/**
 * Ensures prayer, Adhan, Iqama, gradual post-prayer Athkar, occasions, Surah,
 * and daily inspiration alarms are always registered in the background even if
 * the user never opens the main activity.
 */
class DeeniApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            com.example.data.services.PrayerNotificationManager(this)
        } catch (_: Exception) {
        }
        try {
            ReminderAlarmScheduler.rescheduleFromPreferences(this)
        } catch (_: Exception) {
        }
        try {
            PrayerAppWidgetProvider.updateAllWidgets(this)
        } catch (_: Exception) {
        }
    }
}
