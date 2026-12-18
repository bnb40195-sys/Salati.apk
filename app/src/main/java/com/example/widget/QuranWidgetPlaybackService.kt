package com.example.widget

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppPreferences
import com.example.data.local.IslamicDataset
import com.example.data.local.IslamicRepository
import com.example.data.local.QuranRiwayahsDataset
import com.example.data.models.Qari
import com.example.data.services.AudioPlayerManager
import com.example.data.services.OfflineAudioCacheManager
import com.example.data.services.SmartVoiceManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Foreground mediaPlayback service that backs Quran recitation triggered directly
 * from the home-screen Quran player widget, even when MainActivity is not open.
 */
class QuranWidgetPlaybackService : Service() {

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private lateinit var audioPlayer: AudioPlayerManager
    private lateinit var cacheManager: OfflineAudioCacheManager
    private lateinit var voiceManager: SmartVoiceManager
    private lateinit var repository: IslamicRepository

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannel(this)
        isRunning = true
        instance = this
        cacheManager = OfflineAudioCacheManager(applicationContext)
        voiceManager = SmartVoiceManager(applicationContext)
        repository = IslamicRepository(applicationContext)
        audioPlayer = AudioPlayerManager(applicationContext, registerAsActive = false).apply {
            attachOfflineDependencies(cacheManager, voiceManager)
            setLooping(QuranWidgetStateStore.read(applicationContext).isLooping)
            onStateChangedListener = { st ->
                QuranWidgetStateStore.syncFromPlaybackState(applicationContext, st)
                QuranPlayerWidgetProvider.updateAllWidgets(applicationContext)
                postOrUpdateNotification()
                if (!st.isPlaying && !st.isBuffering && st.errorMessage != null) {
                    stopForegroundAndSelf(keepWidgetState = true)
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Always enter foreground immediately to satisfy Android 8+ startForegroundService contract
        postOrUpdateNotification(startForeground = true)

        val action = intent?.action ?: ACTION_PLAY_PAUSE
        val requestedSurah = intent?.getIntExtra(
            EXTRA_SURAH_NUMBER,
            QuranWidgetStateStore.read(applicationContext).surahNumber
        ) ?: QuranWidgetStateStore.DEFAULT_SURAH_NUMBER

        when (action) {
            ACTION_STOP -> {
                audioPlayer.stopAudio()
                QuranWidgetStateStore.setPlaybackFlags(applicationContext, isPlaying = false, isBuffering = false)
                QuranPlayerWidgetProvider.updateAllWidgets(applicationContext)
                stopForegroundAndSelf(keepWidgetState = true)
                return START_NOT_STICKY
            }
            ACTION_PLAY_SURAH -> {
                startSurahPlayback(requestedSurah)
            }
            ACTION_PREV_SURAH -> {
                val cur = QuranWidgetStateStore.read(applicationContext).surahNumber
                val prev = if (cur <= 1) 114 else cur - 1
                startSurahPlayback(prev)
            }
            ACTION_NEXT_SURAH -> {
                val cur = QuranWidgetStateStore.read(applicationContext).surahNumber
                val next = if (cur >= 114) 1 else cur + 1
                startSurahPlayback(next)
            }
            ACTION_PLAY_PAUSE -> {
                val st = audioPlayer.playbackState.value
                if (st.surahNumber == requestedSurah && audioPlayer.hasPreparedAudio()) {
                    audioPlayer.togglePlayPause()
                } else if (st.isPlaying || st.isBuffering) {
                    audioPlayer.stopAudio()
                    QuranWidgetStateStore.setPlaybackFlags(applicationContext, isPlaying = false, isBuffering = false)
                    QuranPlayerWidgetProvider.updateAllWidgets(applicationContext)
                    postOrUpdateNotification()
                } else {
                    startSurahPlayback(requestedSurah)
                }
            }
        }
        return START_NOT_STICKY
    }

    private fun startSurahPlayback(surahNumber: Int) {
        val safeNum = surahNumber.coerceIn(1, 114)
        val surah = IslamicDataset.surahs.firstOrNull { it.number == safeNum } ?: return
        val qari = resolveSelectedQari()

        // Ensure any in-app player stops so two reciters never overlap
        AudioPlayerManager.activePlayer?.let { active ->
            if (active !== audioPlayer) active.stopAudio()
        }

        val widgetState = QuranWidgetStateStore.read(applicationContext)
        audioPlayer.setLooping(widgetState.isLooping)
        QuranWidgetStateStore.setSurah(applicationContext, safeNum, qari.nameAr)
        QuranWidgetStateStore.setPlaybackFlags(applicationContext, isPlaying = false, isBuffering = true)
        QuranPlayerWidgetProvider.updateAllWidgets(applicationContext)
        postOrUpdateNotification()

        scope.launch {
            val localFile = cacheManager.getLocalSurahFile(qari.id, surah.number)
            if (localFile != null) {
                audioPlayer.playAudio(
                    url = localFile.absolutePath,
                    title = "سورة ${surah.nameAr}",
                    subtitle = "${qari.nameAr} • بدون نت ✓",
                    surahNumber = surah.number,
                    qariId = qari.id,
                    qari = qari
                )
            } else {
                val audioUrl = repository.resolveQariSurahAudioUrl(qari, surah.number)
                val fallbackUrls = QuranRiwayahsDataset.getFallbackSurahUrls(qari, surah.number)
                val everyAyahBase = QuranRiwayahsDataset.getEveryAyahBaseUrl(qari.id)
                audioPlayer.playAudio(
                    url = audioUrl,
                    title = "سورة ${surah.nameAr}",
                    subtitle = qari.nameAr,
                    surahNumber = surah.number,
                    qariId = qari.id,
                    fallbackUrls = fallbackUrls,
                    everyAyahBaseUrl = everyAyahBase,
                    totalAyahs = surah.versesCount,
                    qari = qari,
                    onFallback = {
                        QuranWidgetStateStore.setPlaybackFlags(applicationContext, isPlaying = false, isBuffering = false)
                        QuranPlayerWidgetProvider.updateAllWidgets(applicationContext)
                        stopForegroundAndSelf(keepWidgetState = true)
                    }
                )
            }
        }
    }

    private fun resolveSelectedQari(): Qari {
        val prefs = AppPreferences(applicationContext)
        val widgetCustomQari = QuranWidgetStateStore.read(applicationContext).customQariId
        val qariId = widgetCustomQari.ifBlank { prefs.selectedQariId.value }
        val riwayahId = prefs.selectedRiwayahId.value
        val riwayahQaris = runCatching { QuranRiwayahsDataset.getRecitersForRiwayah(riwayahId) }.getOrDefault(emptyList())
        return IslamicDataset.qaris.firstOrNull { it.id == qariId }
            ?: riwayahQaris.firstOrNull { it.id == qariId }
            ?: riwayahQaris.firstOrNull()
            ?: IslamicDataset.qaris.first()
    }

    private fun postOrUpdateNotification(startForeground: Boolean = false) {
        val notification = buildNotification()
        if (startForeground) {
            val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            } else {
                0
            }
            ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, fgsType)
        } else {
            runCatching {
                val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.notify(NOTIFICATION_ID, notification)
            }
        }
    }

    private fun buildNotification(): Notification {
        val state = QuranWidgetStateStore.read(applicationContext)
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_TAB, "QURAN")
        }
        val contentPending = PendingIntent.getActivity(
            this,
            6100,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        fun serviceAction(action: String, reqCode: Int): PendingIntent {
            val i = Intent(this, QuranWidgetPlaybackService::class.java).apply {
                this.action = action
                putExtra(EXTRA_SURAH_NUMBER, state.surahNumber)
            }
            return PendingIntent.getService(
                this,
                reqCode,
                i,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        val isActive = state.isPlaying || state.isBuffering
        val playPauseIcon = if (isActive) R.drawable.ic_widget_pause else R.drawable.ic_widget_play
        val playPauseLabel = getString(if (isActive) R.string.widget_player_pause_cd else R.string.widget_player_play_cd)
        val contentText = when {
            state.isBuffering -> "جارٍ تحميل التلاوة..."
            state.qariNameAr.isNotBlank() -> state.qariNameAr
            else -> getString(R.string.app_name)
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_widget_play)
            .setContentTitle(state.surahTitleAr)
            .setContentText(contentText)
            .setContentIntent(contentPending)
            .setOngoing(isActive)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(R.drawable.ic_widget_skip_prev, getString(R.string.widget_player_prev_cd), serviceAction(ACTION_PREV_SURAH, 6101))
            .addAction(playPauseIcon, playPauseLabel, serviceAction(ACTION_PLAY_PAUSE, 6102))
            .addAction(R.drawable.ic_widget_skip_next, getString(R.string.widget_player_next_cd), serviceAction(ACTION_NEXT_SURAH, 6103))
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, getString(R.string.widget_player_stop_cd), serviceAction(ACTION_STOP, 6104))
            .build()
    }

    private fun stopForegroundAndSelf(keepWidgetState: Boolean) {
        if (!keepWidgetState) {
            QuranWidgetStateStore.setPlaybackFlags(applicationContext, isPlaying = false, isBuffering = false)
            QuranPlayerWidgetProvider.updateAllWidgets(applicationContext)
        }
        runCatching { ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE) }
        stopSelf()
    }

    override fun onDestroy() {
        isRunning = false
        if (instance === this) instance = null
        audioPlayer.onStateChangedListener = null
        audioPlayer.release()
        voiceManager.release()
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "QuranWidgetService"
        const val CHANNEL_ID = "deeni_quran_widget_player_channel"
        const val NOTIFICATION_ID = 1105

        const val ACTION_PLAY_PAUSE = "com.example.widget.service.PLAY_PAUSE"
        const val ACTION_PLAY_SURAH = "com.example.widget.service.PLAY_SURAH"
        const val ACTION_PREV_SURAH = "com.example.widget.service.PREV_SURAH"
        const val ACTION_NEXT_SURAH = "com.example.widget.service.NEXT_SURAH"
        const val ACTION_STOP = "com.example.widget.service.STOP"
        const val EXTRA_SURAH_NUMBER = "extra_surah_number"

        @Volatile
        var isRunning: Boolean = false
            private set

        @Volatile
        private var instance: QuranWidgetPlaybackService? = null

        fun updateLoopingIfRunning(looping: Boolean) {
            instance?.audioPlayer?.setLooping(looping)
        }

        fun stopIfRunning(context: Context) {
            if (!isRunning) return
            runCatching {
                val intent = Intent(context, QuranWidgetPlaybackService::class.java).apply {
                    action = ACTION_STOP
                }
                context.startService(intent)
            }.onFailure {
                instance?.stopForegroundAndSelf(keepWidgetState = true)
            }
        }

        fun sendCommand(context: Context, action: String, surahNumber: Int) {
            val intent = Intent(context, QuranWidgetPlaybackService::class.java).apply {
                this.action = action
                putExtra(EXTRA_SURAH_NUMBER, surahNumber.coerceIn(1, 114))
            }
            runCatching {
                if (action == ACTION_STOP) {
                    if (isRunning) context.startService(intent)
                } else {
                    ContextCompat.startForegroundService(context, intent)
                }
            }.onFailure { e ->
                Log.w(TAG, "Unable to start QuranWidgetPlaybackService for action=$action", e)
            }
        }

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        "مشغل القرآن المصغر",
                        NotificationManager.IMPORTANCE_LOW
                    ).apply {
                        description = "التحكم بتلاوة القرآن الكريم من الويدجت في الخلفية"
                        setShowBadge(false)
                    }
                    nm.createNotificationChannel(channel)
                }
            }
        }
    }
}
