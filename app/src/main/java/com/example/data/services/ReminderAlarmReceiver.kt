package com.example.data.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import com.example.R
import com.example.data.local.AlertSoundsCatalog
import com.example.data.local.DailyInspirationType
import java.io.File
import java.io.FileInputStream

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
        val soundId = intent.getStringExtra(EXTRA_SOUND_ID).orEmpty()
        val soundUrl = intent.getStringExtra(EXTRA_SOUND_URL)
        val withStopAction = intent.getBooleanExtra(
            EXTRA_WITH_STOP_ACTION,
            soundId.isNotBlank() && soundId != "vibrate_only"
        )
        val athkarCategoryId = intent.getStringExtra(EXTRA_ATHKAR_CATEGORY)
        val dailyTypeId = intent.getStringExtra(EXTRA_DAILY_TYPE_ID)
        val dailyItemId = intent.getStringExtra(EXTRA_DAILY_ITEM_ID)

        if (title.isBlank() && channelKind != KIND_AT_ADHAN) return

        val guardPrefs = context.getSharedPreferences("deeni_notif_guard", Context.MODE_PRIVATE)
        if (guardKey.isNotEmpty() && guardPrefs.getBoolean(guardKey, false)) {
            return
        }

        val notifManager = PrayerNotificationManager(context)
        when (channelKind) {
            KIND_PRE_ADHAN -> {
                notifManager.showAdhanReminderNotification(title = title, message = body)
                if (soundId.isNotBlank()) {
                    playBackgroundSound(context.applicationContext, soundId, soundUrl)
                }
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
                val dailyType = DailyInspirationType.entries.find { it.id == dailyTypeId }
                    ?: ReminderDeepLink.dailyTypeForNotificationId(notificationId)
                notifManager.showDailyInspirationNotification(
                    notificationId = notificationId,
                    title = title,
                    body = body,
                    type = dailyType,
                    itemId = dailyItemId
                )
            }
            else -> {
                notifManager.showAthkarReminderNotification(
                    notificationId = notificationId,
                    title = title,
                    body = body,
                    withAudioStopAction = withStopAction,
                    athkarCategoryId = athkarCategoryId
                )
                if (soundId.isNotBlank()) {
                    playBackgroundSound(context.applicationContext, soundId, soundUrl)
                }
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
        const val EXTRA_SOUND_ID = "extra_sound_id"
        const val EXTRA_SOUND_URL = "extra_sound_url"
        const val EXTRA_WITH_STOP_ACTION = "extra_with_stop_action"
        const val EXTRA_ATHKAR_CATEGORY = ReminderDeepLink.EXTRA_ATHKAR_CATEGORY
        const val EXTRA_DAILY_TYPE_ID = ReminderDeepLink.EXTRA_DAILY_TYPE_ID
        const val EXTRA_DAILY_ITEM_ID = ReminderDeepLink.EXTRA_DAILY_ITEM_ID

        const val KIND_PRE_ADHAN = "pre_adhan"
        const val KIND_AT_ADHAN = "at_adhan"
        const val KIND_POST_ADHAN = "post_adhan"
        const val KIND_ATHKAR = "athkar"
        const val KIND_DAILY_INSPIRATION = "daily_inspiration"

        @Volatile
        private var activePlayer: MediaPlayer? = null
        private val playerLock = Any()

        fun stopBackgroundSound() {
            synchronized(playerLock) {
                val mp = activePlayer
                activePlayer = null
                if (mp != null) {
                    try {
                        if (mp.isPlaying) mp.stop()
                    } catch (_: Exception) {
                    }
                    try {
                        mp.reset()
                    } catch (_: Exception) {
                    }
                    try {
                        mp.release()
                    } catch (_: Exception) {
                    }
                }
            }
        }

        fun playBackgroundSound(context: Context, soundId: String, customAudioUrl: String?) {
            val normalized = AlertSoundsCatalog.normalizeSoundId(soundId, "raw_adhan_fajr_afasy")
            if (normalized == "vibrate_only") return
            stopBackgroundSound()
            try {
                val mp = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .build()
                    )
                    setOnCompletionListener { stopBackgroundSound() }
                    setOnErrorListener { _, _, _ ->
                        stopBackgroundSound()
                        true
                    }
                    setOnPreparedListener { prepared ->
                        try {
                            prepared.start()
                        } catch (_: Exception) {
                            stopBackgroundSound()
                        }
                    }
                }
                val sourceUrl = customAudioUrl?.trim().takeIf { !it.isNullOrBlank() }
                when {
                    sourceUrl != null && !sourceUrl.startsWith("android.resource://") -> {
                        val file = when {
                            sourceUrl.startsWith("file://") -> Uri.parse(sourceUrl).path?.let { File(it) }
                            sourceUrl.startsWith("/") -> File(sourceUrl)
                            else -> null
                        }?.takeIf { it.exists() && it.isFile }
                        if (file != null) {
                            FileInputStream(file).use { fis -> mp.setDataSource(fis.fd) }
                        } else if (sourceUrl.startsWith("content://") || sourceUrl.startsWith("file://")) {
                            mp.setDataSource(context, Uri.parse(sourceUrl))
                        } else {
                            mp.setDataSource(sourceUrl)
                        }
                    }
                    else -> {
                        val uri = if (sourceUrl != null && sourceUrl.startsWith("android.resource://")) {
                            Uri.parse(sourceUrl)
                        } else {
                            Uri.parse("android.resource://${context.packageName}/${resolveRawResId(normalized)}")
                        }
                        mp.setDataSource(context, uri)
                    }
                }
                synchronized(playerLock) {
                    activePlayer = mp
                }
                mp.prepareAsync()
            } catch (_: Exception) {
                stopBackgroundSound()
            }
        }

        private fun resolveRawResId(normalized: String): Int = when (normalized) {
            "raw_adhan_complete" -> R.raw.adhan_complete
            "raw_adhan_fajr_afasy" -> R.raw.adhan_fajr_afasy
            "raw_adhan_fajr_mansour_zahrani" -> R.raw.adhan_fajr_mansour_zahrani
            "raw_adhan_nasser_qatami" -> R.raw.adhan_nasser_qatami
            "raw_adhan_fajr_khashi" -> R.raw.adhan_fajr_khashi
            "raw_salawat_muhammad" -> R.raw.salawat_muhammad
            "raw_talbiyah_hajj" -> R.raw.talbiyah_hajj
            "raw_athkar_wakeup" -> R.raw.athkar_wakeup
            else -> R.raw.adhan_fajr_afasy
        }
    }
}
