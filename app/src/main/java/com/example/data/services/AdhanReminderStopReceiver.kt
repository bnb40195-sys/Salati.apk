package com.example.data.services

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AdhanReminderStopReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        notificationManager?.cancel(PrayerNotificationManager.NOTIFICATION_ID_ADHAN_REMINDER)
        onStopRequested?.invoke()
    }

    companion object {
        @Volatile
        var onStopRequested: (() -> Unit)? = null
    }
}
