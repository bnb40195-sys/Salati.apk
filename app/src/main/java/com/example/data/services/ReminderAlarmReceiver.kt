package com.example.data.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import com.example.R
import com.example.data.local.AlertSoundsCatalog
import com.example.data.local.DailyInspirationType
import java.io.File
import java.io.FileInputStream
import java.util.concurrent.atomic.AtomicBoolean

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
            soundId.isNotBlank() && soundId != "vibrate_only" && soundId != "silent"
        )
        val athkarCategoryId = intent.getStringExtra(EXTRA_ATHKAR_CATEGORY)
        val dailyTypeId = intent.getStringExtra(EXTRA_DAILY_TYPE_ID)
        val dailyItemId = intent.getStringExtra(EXTRA_DAILY_ITEM_ID)
        val surahNumber = intent.getIntExtra(EXTRA_SURAH_NUMBER, 0)

        val prayerTypeName = intent.getStringExtra(EXTRA_PRAYER_TYPE).orEmpty()
        val muadhinName = intent.getStringExtra(EXTRA_MUADHIN_NAME).orEmpty()

        if (title.isBlank() && channelKind != KIND_AT_ADHAN) return

        val guardPrefs = context.getSharedPreferences("deeni_notif_guard", Context.MODE_PRIVATE)
        if (guardKey.isNotEmpty() && guardPrefs.getBoolean(guardKey, false)) {
            return
        }

        val appContext = context.applicationContext
        val replayableSoundId = soundId.takeIf { it.isNotBlank() && it != "vibrate_only" && it != "silent" }
        val notifManager = PrayerNotificationManager(appContext)
        val willPlaySound = replayableSoundId != null && channelKind != KIND_DAILY_INSPIRATION
        var startedByForegroundService = false

        when (channelKind) {
            KIND_PRE_ADHAN -> {
                notifManager.showAdhanReminderNotification(
                    title = title,
                    message = body,
                    replaySoundId = replayableSoundId,
                    replaySoundUrl = soundUrl
                )
            }
            KIND_AT_ADHAN -> {
                val effectiveSound = replayableSoundId ?: "raw_adhan_complete"
                val resolvedPrayerName = prayerName.ifBlank { "الصلاة" }
                startedByForegroundService = AdhanAlertForegroundService.startAdhan(
                    context = appContext,
                    prayerName = resolvedPrayerName,
                    prayerTime = prayerTime,
                    cityName = cityName,
                    muadhinName = muadhinName,
                    prayerTypeName = prayerTypeName,
                    isFullScreenMode = true,
                    soundId = effectiveSound,
                    soundUrl = soundUrl
                )
                // Post the big full-screen Adhan notification immediately so strict OEM devices always show both
                notifManager.showAdhanAlertNotification(
                    prayerName = resolvedPrayerName,
                    prayerTime = prayerTime,
                    cityName = cityName,
                    isFullScreenMode = true,
                    muadhinName = muadhinName,
                    soundId = effectiveSound,
                    soundUrl = soundUrl,
                    prayerTypeName = prayerTypeName,
                    audioStartedByService = startedByForegroundService
                )
                if (!startedByForegroundService) {
                    // Fallback audio if foreground service start is blocked by OS
                    playBackgroundSound(
                        context = appContext,
                        soundId = effectiveSound,
                        customAudioUrl = soundUrl
                    )
                }
                if (isFullScreen) {
                    runCatching {
                        val fullIntent = Intent(appContext, com.example.FullScreenAdhanActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                            putExtra("prayer_name", resolvedPrayerName)
                            putExtra("prayer_time", prayerTime)
                            putExtra("city_name", cityName)
                            putExtra("prayer_type", prayerTypeName)
                            putExtra("sound_id", effectiveSound)
                            if (!soundUrl.isNullOrBlank()) putExtra("sound_url", soundUrl)
                            if (muadhinName.isNotBlank()) putExtra("muadhin_name", muadhinName)
                            putExtra(
                                AdhanAlertForegroundService.EXTRA_AUDIO_STARTED_BY_SERVICE,
                                startedByForegroundService
                            )
                        }
                        appContext.startActivity(fullIntent)
                    }
                }
            }
            KIND_SALAWAT -> {
                val isPeriodicInterval = guardKey.startsWith("sched_salawat_") &&
                    !guardKey.startsWith("sched_salawat_time_")
                if (isPeriodicInterval) {
                    val prefs = com.example.data.local.AppPreferences(appContext)
                    val intervalMins = prefs.salawatIntervalMinutes.value
                    val now = System.currentTimeMillis()
                    if (!SalawatReminderManager.canFireIntervalSalawat(appContext, intervalMins, now)) {
                        if (guardKey.isNotEmpty()) {
                            guardPrefs.edit().putBoolean(guardKey, true).apply()
                        }
                        try {
                            ReminderAlarmScheduler.rescheduleFromPreferences(appContext)
                        } catch (_: Exception) {
                        }
                        return
                    }
                    SalawatReminderManager.markSalawatTriggered(appContext, now)
                }
                notifManager.showSalawatNotification(
                    title = title,
                    message = body,
                    replaySoundId = replayableSoundId,
                    replaySoundUrl = soundUrl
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
            KIND_SURAH_REMINDER -> {
                notifManager.showSurahReminderNotification(
                    notificationId = notificationId,
                    title = title,
                    body = body,
                    surahNumber = surahNumber.takeIf { it in 1..114 },
                    replaySoundId = replayableSoundId,
                    replaySoundUrl = soundUrl
                )
            }
            KIND_SPECIAL_OCCASION -> {
                notifManager.showSpecialOccasionNotification(
                    notificationId = notificationId,
                    title = title,
                    body = body,
                    replaySoundId = replayableSoundId,
                    replaySoundUrl = soundUrl
                )
            }
            else -> {
                notifManager.showAthkarReminderNotification(
                    notificationId = notificationId,
                    title = title,
                    body = body,
                    withAudioStopAction = withStopAction,
                    athkarCategoryId = athkarCategoryId,
                    replaySoundId = replayableSoundId,
                    replaySoundUrl = soundUrl
                )
            }
        }

        if (guardKey.isNotEmpty()) {
            guardPrefs.edit().putBoolean(guardKey, true).apply()
        }

        if (willPlaySound && replayableSoundId != null && channelKind != KIND_AT_ADHAN && !startedByForegroundService) {
            startedByForegroundService = AdhanAlertForegroundService.startAlertSound(
                context = appContext,
                notificationId = notificationId,
                title = title.ifBlank { prayerName.ifBlank { "تنبيه ديني" } },
                body = body,
                soundId = replayableSoundId,
                soundUrl = soundUrl
            )
            if (!startedByForegroundService) {
                val pendingResult = goAsync()
                val finished = AtomicBoolean(false)
                val finishOnce = {
                    if (finished.compareAndSet(false, true)) {
                        try {
                            pendingResult.finish()
                        } catch (_: Exception) {
                        }
                    }
                }
                // Safety release well before Android's 10s broadcast ANR window
                Handler(Looper.getMainLooper()).postDelayed(finishOnce, 5_000L)
                playBackgroundSound(
                    context = appContext,
                    soundId = replayableSoundId,
                    customAudioUrl = soundUrl,
                    onStartedOrFailed = finishOnce
                )
            }
        }

        // Automatically keep future occurrences scheduled even if the user never reopens the app
        try {
            ReminderAlarmScheduler.rescheduleFromPreferences(appContext)
        } catch (_: Exception) {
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
        const val EXTRA_PRAYER_TYPE = "extra_prayer_type"
        const val EXTRA_MUADHIN_NAME = "extra_muadhin_name"
        const val EXTRA_FULLSCREEN = "extra_fullscreen"
        const val EXTRA_SOUND_ID = "extra_sound_id"
        const val EXTRA_SOUND_URL = "extra_sound_url"
        const val EXTRA_WITH_STOP_ACTION = "extra_with_stop_action"
        const val EXTRA_SURAH_NUMBER = "extra_surah_number"
        const val EXTRA_ATHKAR_CATEGORY = ReminderDeepLink.EXTRA_ATHKAR_CATEGORY
        const val EXTRA_DAILY_TYPE_ID = ReminderDeepLink.EXTRA_DAILY_TYPE_ID
        const val EXTRA_DAILY_ITEM_ID = ReminderDeepLink.EXTRA_DAILY_ITEM_ID

        const val KIND_PRE_ADHAN = "pre_adhan"
        const val KIND_AT_ADHAN = "at_adhan"
        const val KIND_POST_ADHAN = "post_adhan"
        const val KIND_ATHKAR = "athkar"
        const val KIND_DAILY_INSPIRATION = "daily_inspiration"
        const val KIND_SURAH_REMINDER = "surah_reminder"
        const val KIND_SPECIAL_OCCASION = "special_occasion"
        const val KIND_SALAWAT = "salawat"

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

        fun playBackgroundSound(
            context: Context,
            soundId: String,
            customAudioUrl: String?,
            onStartedOrFailed: (() -> Unit)? = null
        ) {
            val normalized = AlertSoundsCatalog.normalizeSoundId(soundId, "raw_adhan_fajr_afasy")
            if (normalized == "vibrate_only" || normalized == "silent") {
                onStartedOrFailed?.invoke()
                return
            }
            stopBackgroundSound()
            try {
                val mp = MediaPlayer().apply {
                    try {
                        setWakeMode(context.applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
                    } catch (_: Exception) {
                    }
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .build()
                    )
                    setOnCompletionListener { stopBackgroundSound() }
                    setOnErrorListener { _, _, _ ->
                        stopBackgroundSound()
                        onStartedOrFailed?.invoke()
                        true
                    }
                    setOnPreparedListener { prepared ->
                        try {
                            prepared.seekTo(0)
                            prepared.start()
                        } catch (_: Exception) {
                            stopBackgroundSound()
                        } finally {
                            onStartedOrFailed?.invoke()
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
                            resolveBundledResourceUri(context, sourceUrl)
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
                onStartedOrFailed?.invoke()
            }
        }

        internal fun resolveBundledResourceUri(context: Context, uriString: String): Uri {
            val trimmed = uriString.trim()
            if (!trimmed.startsWith("android.resource://")) return Uri.parse(trimmed)
            val afterScheme = trimmed.removePrefix("android.resource://")
            val slashIdx = afterScheme.indexOf('/')
            if (slashIdx <= 0) return Uri.parse(trimmed)
            val resourcePath = afterScheme.substring(slashIdx + 1)
            val normalizedPath = resourcePath.trimStart('/')
            return Uri.parse("android.resource://${context.packageName}/$normalizedPath")
        }

        internal fun resolveRawResId(normalized: String): Int = when (normalized) {
            "raw_adhan_complete" -> R.raw.adhan_complete
            "raw_adhan_fajr_afasy" -> R.raw.adhan_fajr_afasy
            "raw_adhan_fajr_mansour_zahrani" -> R.raw.adhan_fajr_mansour_zahrani
            "raw_adhan_nasser_qatami" -> R.raw.adhan_nasser_qatami
            "raw_adhan_fajr_khashi" -> R.raw.adhan_fajr_khashi
            "raw_pre_adhan_ayah_1" -> R.raw.pre_adhan_ayah_1
            "raw_pre_adhan_ayah_2" -> R.raw.pre_adhan_ayah_2
            "raw_athkar_after_prayer_alafasy" -> R.raw.athkar_after_prayer_alafasy
            "raw_athkar_morning_hisyam" -> R.raw.athkar_morning_hisyam
            "raw_athkar_morning_badr" -> R.raw.athkar_morning_badr
            "raw_athkar_evening_rawae" -> R.raw.athkar_evening_rawae
            "raw_athkar_evening_badr" -> R.raw.athkar_evening_badr
            "raw_salawat_muhammad" -> R.raw.salawat_muhammad
            "raw_talbiyah_hajj" -> R.raw.talbiyah_hajj
            "raw_athkar_wakeup" -> R.raw.athkar_wakeup
            else -> R.raw.adhan_fajr_afasy
        }
    }
}
