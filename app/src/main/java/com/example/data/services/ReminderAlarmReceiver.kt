package com.example.data.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val guardKey = intent.getStringExtra(EXTRA_GUARD_KEY).orEmpty()
        val channelKind = intent.getStringExtra(EXTRA_CHANNEL_KIND) ?: KIND_ATHKAR
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 3100)
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
        val body = intent.getStringExtra(EXTRA_BODY).orEmpty()
        val prayerName = intent.getStringExtra(EXTRA_PRAYER_NAME).orEmpty()
        val prayerTime = intent.getStringExtra(EXTRA_PRAYER_TIME).orEmpty()
        val cityName = intent.getStringExtra(EXTRA_CITY_NAME).orEmpty()
        val isFullScreen = intent.getBooleanExtra(EXTRA_FULLSCREEN, false)

        if (title.isBlank() && channelKind != KIND_AT_ADHAN) return

        val guardPrefs = context.getSharedPreferences("deeni_notif_guard", Context.MODE_PRIVATE)
        if (guardKey.isNotEmpty() && guardPrefs.getBoolean(guardKey, false)) {
            return
        }

        val notifManager = PrayerNotificationManager(context)
        when (channelKind) {
            KIND_PRE_ADHAN -> {
                notifManager.showAdhanReminderNotification(title = title, message = body)
            }
            KIND_AT_ADHAN -> {
                notifManager.showAdhanAlertNotification(
                    prayerName = prayerName.ifBlank { "الصلاة" },
                    prayerTime = prayerTime,
                    cityName = cityName,
                    isFullScreenMode = isFullScreen
                )
            }
            KIND_DAILY_INSPIRATION -> {
                notifManager.showDailyInspirationNotification(
                    notificationId = notificationId,
                    title = title,
                    body = body
                )
            }
            else -> {
                notifManager.showAthkarReminderNotification(
                    notificationId = notificationId,
                    title = title,
                    body = body,
                    withAudioStopAction = false
                )
            }
        }

        if (guardKey.isNotEmpty()) {
            guardPrefs.edit().putBoolean(guardKey, true).apply()
        }
    }

    companion object {
        const val EXTRA_GUARD_KEY = "extra_guard_key"
        const val EXTRA_CHANNEL_KIND = "extra_channel_kind"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_PRAYER_NAME = "extra_prayer_name"
        const val EXTRA_PRAYER_TIME = "extra_prayer_time"
        const val EXTRA_CITY_NAME = "extra_city_name"
        const val EXTRA_FULLSCREEN = "extra_fullscreen"

        const val KIND_PRE_ADHAN = "pre_adhan"
        const val KIND_AT_ADHAN = "at_adhan"
        const val KIND_POST_ADHAN = "post_adhan"
        const val KIND_ATHKAR = "athkar"
        const val KIND_DAILY_INSPIRATION = "daily_inspiration"
    }
}
