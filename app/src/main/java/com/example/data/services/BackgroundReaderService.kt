package com.example.data.services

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
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

class BackgroundReaderService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannel(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == ACTION_STOP_SERVICE) {
            stopForegroundCompat()
            stopSelf()
            return START_NOT_STICKY
        }

        if (action in listOf(
                BackgroundReaderActionReceiver.ACTION_PREVIOUS,
                BackgroundReaderActionReceiver.ACTION_PLAY_PAUSE,
                BackgroundReaderActionReceiver.ACTION_NEXT,
                BackgroundReaderActionReceiver.ACTION_STOP
            )
        ) {
            BackgroundReaderActionReceiver.onActionReceived?.invoke(action!!)
            if (action == BackgroundReaderActionReceiver.ACTION_STOP) {
                stopForegroundCompat()
                stopSelf()
                return START_NOT_STICKY
            }
        }

        val category = intent?.getStringExtra(EXTRA_CATEGORY) ?: latestCategory
        val voice = intent?.getStringExtra(EXTRA_VOICE) ?: latestVoice
        val snippet = intent?.getStringExtra(EXTRA_SNIPPET) ?: latestSnippet
        val counter = intent?.getStringExtra(EXTRA_COUNTER) ?: latestCounter
        val isPlaying = intent?.getBooleanExtra(EXTRA_IS_PLAYING, latestIsPlaying) ?: latestIsPlaying
        val progress = intent?.getIntExtra(EXTRA_PROGRESS, latestProgress) ?: latestProgress

        latestCategory = category
        latestVoice = voice
        latestSnippet = snippet
        latestCounter = counter
        latestIsPlaying = isPlaying
        latestProgress = progress

        val notification = buildNotification(
            context = this,
            category = category,
            voice = voice,
            snippet = snippet,
            counter = counter,
            isPlaying = isPlaying,
            progress = progress
        )

        val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
        } else {
            0
        }
        ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, fgsType)
        return START_STICKY
    }

    private fun stopForegroundCompat() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
    }

    companion object {
        const val CHANNEL_ID = "deeni_background_reader_channel"
        const val NOTIFICATION_ID = 1099
        const val ACTION_UPDATE = "com.example.reader.ACTION_UPDATE"
        const val ACTION_STOP_SERVICE = "com.example.reader.ACTION_STOP_SERVICE"

        const val EXTRA_CATEGORY = "extra_category"
        const val EXTRA_VOICE = "extra_voice"
        const val EXTRA_SNIPPET = "extra_snippet"
        const val EXTRA_COUNTER = "extra_counter"
        const val EXTRA_IS_PLAYING = "extra_is_playing"
        const val EXTRA_PROGRESS = "extra_progress"

        @Volatile
        private var latestCategory: String = "الأذكار والمعلومات الإسلامية"
        @Volatile
        private var latestVoice: String = "الشيخ مشاري راشد العفاسي"
        @Volatile
        private var latestSnippet: String = "ألا بذكر الله تطمئن القلوب"
        @Volatile
        private var latestCounter: String = "1 / 1"
        @Volatile
        private var latestIsPlaying: Boolean = true
        @Volatile
        private var latestProgress: Int = 0

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        "تشغيل الأذكار والقصص في الخلفية",
                        NotificationManager.IMPORTANCE_LOW
                    ).apply {
                        description = "مشغل الصوت في الخلفية للأذكار والأدعية والقصص والمعلومات الإسلامية"
                        setShowBadge(false)
                    }
                    nm.createNotificationChannel(channel)
                }
            }
        }

        fun startOrUpdate(
            context: Context,
            category: String,
            voice: String,
            snippet: String,
            counter: String,
            isPlaying: Boolean,
            progress: Int
        ) {
            try {
                val intent = Intent(context, BackgroundReaderService::class.java).apply {
                    action = ACTION_UPDATE
                    putExtra(EXTRA_CATEGORY, category)
                    putExtra(EXTRA_VOICE, voice)
                    putExtra(EXTRA_SNIPPET, snippet)
                    putExtra(EXTRA_COUNTER, counter)
                    putExtra(EXTRA_IS_PLAYING, isPlaying)
                    putExtra(EXTRA_PROGRESS, progress.coerceIn(0, 100))
                }
                ContextCompat.startForegroundService(context, intent)
            } catch (_: Exception) {
            }
        }

        fun stop(context: Context) {
            try {
                val intent = Intent(context, BackgroundReaderService::class.java).apply {
                    action = ACTION_STOP_SERVICE
                }
                context.startService(intent)
            } catch (_: Exception) {
                try {
                    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    nm?.cancel(NOTIFICATION_ID)
                } catch (_: Exception) {
                }
            }
        }

        fun buildNotification(
            context: Context,
            category: String,
            voice: String,
            snippet: String,
            counter: String,
            isPlaying: Boolean,
            progress: Int
        ): Notification {
            ensureChannel(context)

            val contentIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val contentPendingIntent = PendingIntent.getActivity(
                context,
                910,
                contentIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            fun actionPendingIntent(action: String, reqCode: Int): PendingIntent {
                val i = Intent(context, BackgroundReaderActionReceiver::class.java).apply {
                    this.action = action
                }
                return PendingIntent.getBroadcast(
                    context,
                    reqCode,
                    i,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            }

            val prevPi = actionPendingIntent(BackgroundReaderActionReceiver.ACTION_PREVIOUS, 911)
            val playPausePi = actionPendingIntent(BackgroundReaderActionReceiver.ACTION_PLAY_PAUSE, 912)
            val nextPi = actionPendingIntent(BackgroundReaderActionReceiver.ACTION_NEXT, 913)
            val stopPi = actionPendingIntent(BackgroundReaderActionReceiver.ACTION_STOP, 914)

            val playPauseIcon = if (isPlaying) {
                android.R.drawable.ic_media_pause
            } else {
                android.R.drawable.ic_media_play
            }

            val compactViews = RemoteViews(context.packageName, R.layout.notification_background_reader_compact).apply {
                setTextViewText(R.id.notif_compact_title, category)
                setTextViewText(R.id.notif_compact_subtitle, "$voice • $counter")
                setImageViewResource(R.id.notif_compact_play_pause, playPauseIcon)
                setOnClickPendingIntent(R.id.notif_compact_prev, prevPi)
                setOnClickPendingIntent(R.id.notif_compact_play_pause, playPausePi)
                setOnClickPendingIntent(R.id.notif_compact_next, nextPi)
            }

            val expandedViews = RemoteViews(context.packageName, R.layout.notification_background_reader).apply {
                setTextViewText(R.id.notif_reader_category, category)
                setTextViewText(R.id.notif_reader_voice, voice)
                setTextViewText(R.id.notif_reader_counter, counter)
                setTextViewText(R.id.notif_reader_snippet, snippet)
                setProgressBar(R.id.notif_reader_progress, 100, progress.coerceIn(0, 100), false)
                setImageViewResource(R.id.notif_btn_play_pause, playPauseIcon)
                setOnClickPendingIntent(R.id.notif_btn_prev, prevPi)
                setOnClickPendingIntent(R.id.notif_btn_play_pause, playPausePi)
                setOnClickPendingIntent(R.id.notif_btn_next, nextPi)
                setOnClickPendingIntent(R.id.notif_btn_stop, stopPi)
            }

            return NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(category)
                .setContentText("$voice • $snippet")
                .setSubText(counter)
                .setCustomContentView(compactViews)
                .setCustomBigContentView(expandedViews)
                .setStyle(NotificationCompat.DecoratedCustomViewStyle())
                .setOngoing(isPlaying)
                .setOnlyAlertOnce(true)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setContentIntent(contentPendingIntent)
                .build()
        }
    }
}
