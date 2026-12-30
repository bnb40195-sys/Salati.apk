package com.example.data.services

import android.app.Notification
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.data.local.AlertSoundsCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileInputStream

/**
 * Foreground mediaPlayback service that guarantees Adhan and reminder audio
 * play reliably in the background (screen locked or app swiped away) and keeps
 * playback synchronized with FullScreenAdhanActivity without double audio.
 */
class AdhanAlertForegroundService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var currentNotificationId: Int = PrayerNotificationManager.NOTIFICATION_ID_ADHAN_FULLSCREEN
    private var lastSoundId: String = "raw_adhan_complete"
    private var lastSoundUrl: String? = null
    private var lastIsAdhan: Boolean = false
    private var lastPrayerName: String = "الصلاة"
    private var lastPrayerTime: String = ""
    private var lastCityName: String = ""
    private var lastMuadhinName: String = ""
    private var lastPrayerTypeName: String = ""
    private var lastTitle: String = ""
    private var lastBody: String = ""
    private var lastFullScreen: Boolean = true
    private var wakeLock: PowerManager.WakeLock? = null

    private fun acquireBriefWakeLock() {
        try {
            val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
            if (wakeLock?.isHeld == true) return
            val wl = pm.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                "deeni:AdhanAlertWakeLock"
            ).apply {
                setReferenceCounted(false)
                acquire(15_000L)
            }
            wakeLock = wl
        } catch (_: Exception) {
        }
    }

    private fun releaseWakeLock() {
        try {
            val wl = wakeLock
            wakeLock = null
            if (wl?.isHeld == true) wl.release()
        } catch (_: Exception) {
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val safeIntent = intent ?: run {
            stopAudioInternal()
            _isPlaying.value = false
            _activeSoundId.value = null
            _activePrayerName.value = null
            stopForegroundAndFinish()
            return START_NOT_STICKY
        }
        val action = safeIntent.action ?: ACTION_STOP_ALERT
        when (action) {
            ACTION_STOP_ALERT -> {
                stopAudioInternal()
                _isPlaying.value = false
                _activeSoundId.value = null
                _activePrayerName.value = null
                stopForegroundAndFinish()
                return START_NOT_STICKY
            }

            ACTION_PLAY_ADHAN -> {
                acquireBriefWakeLock()
                lastIsAdhan = true
                lastPrayerName = safeIntent.getStringExtra(EXTRA_PRAYER_NAME).orEmpty().ifBlank { "الصلاة" }
                lastPrayerTime = safeIntent.getStringExtra(EXTRA_PRAYER_TIME).orEmpty()
                lastCityName = safeIntent.getStringExtra(EXTRA_CITY_NAME).orEmpty()
                lastMuadhinName = safeIntent.getStringExtra(EXTRA_MUADHIN_NAME).orEmpty()
                lastPrayerTypeName = safeIntent.getStringExtra(EXTRA_PRAYER_TYPE).orEmpty()
                lastFullScreen = safeIntent.getBooleanExtra(EXTRA_FULLSCREEN, true)
                lastSoundId = AlertSoundsCatalog.normalizeSoundId(
                    safeIntent.getStringExtra(EXTRA_SOUND_ID),
                    "raw_adhan_complete"
                )
                lastSoundUrl = safeIntent.getStringExtra(EXTRA_SOUND_URL)
                currentNotificationId = PrayerNotificationManager.NOTIFICATION_ID_ADHAN_FULLSCREEN

                val notifManager = PrayerNotificationManager(this)
                val notification = notifManager.buildAdhanAlertNotification(
                    prayerName = lastPrayerName,
                    prayerTime = lastPrayerTime,
                    cityName = lastCityName,
                    isFullScreenMode = lastFullScreen,
                    muadhinName = lastMuadhinName,
                    soundId = lastSoundId,
                    soundUrl = lastSoundUrl,
                    prayerTypeName = lastPrayerTypeName,
                    audioStartedByService = true
                )
                promoteToForeground(currentNotificationId, notification)

                _activePrayerName.value = lastPrayerName
                if (lastSoundId != "vibrate_only" && lastSoundId != "silent") {
                    startMediaPlayback(lastSoundId, lastSoundUrl)
                } else {
                    _isPlaying.value = false
                    releaseWakeLock()
                }
                return START_NOT_STICKY
            }

            ACTION_PLAY_ALERT_SOUND -> {
                lastIsAdhan = false
                lastTitle = safeIntent.getStringExtra(EXTRA_TITLE).orEmpty().ifBlank { "تنبيه ديني" }
                lastBody = safeIntent.getStringExtra(EXTRA_BODY).orEmpty()
                lastSoundId = AlertSoundsCatalog.normalizeSoundId(
                    safeIntent.getStringExtra(EXTRA_SOUND_ID),
                    "raw_adhan_fajr_afasy"
                )
                lastSoundUrl = safeIntent.getStringExtra(EXTRA_SOUND_URL)
                currentNotificationId = safeIntent.getIntExtra(EXTRA_NOTIFICATION_ID, FOREGROUND_ALERT_NOTIFICATION_ID)

                val notification = buildAlertPlaybackNotification(
                    title = lastTitle,
                    body = lastBody,
                    soundId = lastSoundId,
                    soundUrl = lastSoundUrl,
                    targetNotificationId = currentNotificationId
                )
                promoteToForeground(FOREGROUND_ALERT_NOTIFICATION_ID, notification)

                _activePrayerName.value = null
                if (lastSoundId != "vibrate_only" && lastSoundId != "silent") {
                    startMediaPlayback(lastSoundId, lastSoundUrl)
                } else {
                    stopForegroundAndFinish()
                }
                return START_NOT_STICKY
            }

            ACTION_REPLAY_ALERT -> {
                val requestedSound = safeIntent.getStringExtra(EXTRA_SOUND_ID)?.takeIf { it.isNotBlank() } ?: lastSoundId
                val requestedUrl = safeIntent.getStringExtra(EXTRA_SOUND_URL) ?: lastSoundUrl
                lastSoundId = AlertSoundsCatalog.normalizeSoundId(requestedSound, "raw_adhan_fajr_afasy")
                lastSoundUrl = requestedUrl
                val notification = if (lastIsAdhan) {
                    PrayerNotificationManager(this).buildAdhanAlertNotification(
                        prayerName = lastPrayerName,
                        prayerTime = lastPrayerTime,
                        cityName = lastCityName,
                        isFullScreenMode = lastFullScreen,
                        muadhinName = lastMuadhinName,
                        soundId = lastSoundId,
                        soundUrl = lastSoundUrl,
                        prayerTypeName = lastPrayerTypeName,
                        audioStartedByService = true
                    )
                } else {
                    buildAlertPlaybackNotification(
                        title = lastTitle.ifBlank { "إعادة تشغيل التنبيه" },
                        body = lastBody,
                        soundId = lastSoundId,
                        soundUrl = lastSoundUrl,
                        targetNotificationId = currentNotificationId
                    )
                }
                promoteToForeground(
                    if (lastIsAdhan) PrayerNotificationManager.NOTIFICATION_ID_ADHAN_FULLSCREEN
                    else FOREGROUND_ALERT_NOTIFICATION_ID,
                    notification
                )
                startMediaPlayback(lastSoundId, lastSoundUrl)
                return START_NOT_STICKY
            }
        }
        return START_NOT_STICKY
    }

    private fun promoteToForeground(notificationId: Int, notification: Notification) {
        val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
        } else {
            0
        }
        try {
            ServiceCompat.startForeground(this, notificationId, notification, fgsType)
        } catch (_: Exception) {
            // Best effort if system restricts FGS start
        }
    }

    private fun buildAlertPlaybackNotification(
        title: String,
        body: String,
        soundId: String,
        soundUrl: String?,
        targetNotificationId: Int
    ): Notification {
        val notifManager = PrayerNotificationManager(this)
        return notifManager.buildForegroundAlertAudioNotification(
            title = title,
            body = body,
            soundId = soundId,
            soundUrl = soundUrl,
            targetNotificationId = targetNotificationId
        )
    }

    private fun startMediaPlayback(soundId: String, customAudioUrl: String?) {
        stopAudioInternal()
        ReminderAlarmReceiver.stopBackgroundSound()
        _activeSoundId.value = soundId
        _isPlaying.value = true

        try {
            val mp = MediaPlayer().apply {
                try {
                    setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
                } catch (_: Exception) {
                }
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .build()
                )
                setOnPreparedListener { prepared ->
                    try {
                        prepared.seekTo(0)
                        prepared.start()
                        _isPlaying.value = true
                    } catch (_: Exception) {
                        onPlaybackDone()
                    }
                }
                setOnCompletionListener { onPlaybackDone() }
                setOnErrorListener { _, _, _ ->
                    onPlaybackDone()
                    true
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
                        mp.setDataSource(this, Uri.parse(sourceUrl))
                    } else {
                        mp.setDataSource(sourceUrl)
                    }
                }
                else -> {
                    val uri = if (sourceUrl != null && sourceUrl.startsWith("android.resource://")) {
                        ReminderAlarmReceiver.resolveBundledResourceUri(this, sourceUrl)
                    } else {
                        Uri.parse("android.resource://$packageName/${ReminderAlarmReceiver.resolveRawResId(soundId)}")
                    }
                    mp.setDataSource(this, uri)
                }
            }
            mediaPlayer = mp
            mp.prepareAsync()
        } catch (_: Exception) {
            onPlaybackDone()
        }
    }

    private fun onPlaybackDone() {
        stopAudioInternal()
        _isPlaying.value = false
        _activeSoundId.value = null
        if (lastIsAdhan) {
            // Post a helpful post-Adhan dua reminder once the call to prayer finishes
            try {
                val prayerLabel = lastPrayerName.removePrefix("صلاة ").trim().ifBlank { "الصلاة" }
                PrayerNotificationManager(this).showAthkarReminderNotification(
                    notificationId = 2390,
                    title = "🤲 الدعاء بعد أذان $prayerLabel",
                    body = "${AdhanTextCatalog.POST_ADHAN_DUA_AR}\nلا تنسَ الدعاء بين الأذان والإقامة فإنه لا يُردّ.",
                    withAudioStopAction = false,
                    athkarCategoryId = ReminderDeepLink.CATEGORY_POST_PRAYER
                )
            } catch (_: Exception) {
            }
            // Keep the big Adhan message visible as a dismissible notification after audio finishes
            try {
                ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_DETACH)
            } catch (_: Exception) {
            }
            stopSelf()
        } else {
            stopForegroundAndFinish()
        }
    }

    private fun stopAudioInternal() {
        val mp = mediaPlayer
        mediaPlayer = null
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

    private fun stopForegroundAndFinish() {
        try {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        } catch (_: Exception) {
        }
        stopSelf()
    }

    override fun onDestroy() {
        stopAudioInternal()
        releaseWakeLock()
        _isPlaying.value = false
        _activeSoundId.value = null
        _activePrayerName.value = null
        super.onDestroy()
    }

    companion object {
        const val FOREGROUND_ALERT_NOTIFICATION_ID = 1098
        const val ACTION_PLAY_ADHAN = "com.example.adhan.ACTION_PLAY_ADHAN"
        const val ACTION_PLAY_ALERT_SOUND = "com.example.adhan.ACTION_PLAY_ALERT_SOUND"
        const val ACTION_REPLAY_ALERT = "com.example.adhan.ACTION_REPLAY_ALERT"
        const val ACTION_STOP_ALERT = "com.example.adhan.ACTION_STOP_ALERT"

        const val EXTRA_PRAYER_NAME = "extra_prayer_name"
        const val EXTRA_PRAYER_TIME = "extra_prayer_time"
        const val EXTRA_CITY_NAME = "extra_city_name"
        const val EXTRA_MUADHIN_NAME = "extra_muadhin_name"
        const val EXTRA_PRAYER_TYPE = "extra_prayer_type"
        const val EXTRA_FULLSCREEN = "extra_fullscreen"
        const val EXTRA_SOUND_ID = "extra_sound_id"
        const val EXTRA_SOUND_URL = "extra_sound_url"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
        const val EXTRA_AUDIO_STARTED_BY_SERVICE = "extra_audio_started_by_service"

        private val _isPlaying = MutableStateFlow(false)
        val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

        private val _activeSoundId = MutableStateFlow<String?>(null)
        val activeSoundId: StateFlow<String?> = _activeSoundId.asStateFlow()

        private val _activePrayerName = MutableStateFlow<String?>(null)
        val activePrayerName: StateFlow<String?> = _activePrayerName.asStateFlow()

        fun startAdhan(
            context: Context,
            prayerName: String,
            prayerTime: String,
            cityName: String,
            muadhinName: String,
            prayerTypeName: String,
            isFullScreenMode: Boolean,
            soundId: String,
            soundUrl: String?
        ): Boolean {
            val intent = Intent(context, AdhanAlertForegroundService::class.java).apply {
                action = ACTION_PLAY_ADHAN
                putExtra(EXTRA_PRAYER_NAME, prayerName)
                putExtra(EXTRA_PRAYER_TIME, prayerTime)
                putExtra(EXTRA_CITY_NAME, cityName)
                putExtra(EXTRA_MUADHIN_NAME, muadhinName)
                putExtra(EXTRA_PRAYER_TYPE, prayerTypeName)
                putExtra(EXTRA_FULLSCREEN, isFullScreenMode)
                putExtra(EXTRA_SOUND_ID, soundId)
                if (!soundUrl.isNullOrBlank()) putExtra(EXTRA_SOUND_URL, soundUrl)
            }
            return try {
                ContextCompat.startForegroundService(context, intent)
                true
            } catch (_: Exception) {
                false
            }
        }

        fun startAlertSound(
            context: Context,
            notificationId: Int,
            title: String,
            body: String,
            soundId: String,
            soundUrl: String?
        ): Boolean {
            val intent = Intent(context, AdhanAlertForegroundService::class.java).apply {
                action = ACTION_PLAY_ALERT_SOUND
                putExtra(EXTRA_NOTIFICATION_ID, notificationId)
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_BODY, body)
                putExtra(EXTRA_SOUND_ID, soundId)
                if (!soundUrl.isNullOrBlank()) putExtra(EXTRA_SOUND_URL, soundUrl)
            }
            return try {
                ContextCompat.startForegroundService(context, intent)
                true
            } catch (_: Exception) {
                false
            }
        }

        fun replay(context: Context, soundId: String? = null, soundUrl: String? = null): Boolean {
            val intent = Intent(context, AdhanAlertForegroundService::class.java).apply {
                action = ACTION_REPLAY_ALERT
                if (!soundId.isNullOrBlank()) putExtra(EXTRA_SOUND_ID, soundId)
                if (!soundUrl.isNullOrBlank()) putExtra(EXTRA_SOUND_URL, soundUrl)
            }
            return try {
                ContextCompat.startForegroundService(context, intent)
                true
            } catch (_: Exception) {
                false
            }
        }

        fun stop(context: Context) {
            try {
                context.stopService(Intent(context, AdhanAlertForegroundService::class.java))
            } catch (_: Exception) {
            }
            _isPlaying.value = false
            _activeSoundId.value = null
            _activePrayerName.value = null
        }
    }
}
