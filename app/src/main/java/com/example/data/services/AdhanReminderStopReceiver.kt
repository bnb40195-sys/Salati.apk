package com.example.data.services

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AdhanReminderStopReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        ReminderAlarmReceiver.stopBackgroundSound()
        if (intent?.action == PrayerNotificationManager.ACTION_STOP_ATHKAR_ALERT) {
            val targetId = intent.getIntExtra(PrayerNotificationManager.EXTRA_NOTIFICATION_ID, -1)
            if (targetId != -1) {
                notificationManager?.cancel(targetId)
            } else {
                notificationManager?.cancel(PrayerNotificationManager.NOTIFICATION_ID_WAKEUP_ATHKAR)
                notificationManager?.cancel(PrayerNotificationManager.NOTIFICATION_ID_SLEEP_ATHKAR)
            }
            onAthkarStopRequested?.invoke()
        } else {
            notificationManager?.cancel(PrayerNotificationManager.NOTIFICATION_ID_ADHAN_REMINDER)
            onStopRequested?.invoke()
        }
    }

    companion object {
        @Volatile
        var onStopRequested: (() -> Unit)? = null

        @Volatile
        var onAthkarStopRequested: (() -> Unit)? = null
    }
}
