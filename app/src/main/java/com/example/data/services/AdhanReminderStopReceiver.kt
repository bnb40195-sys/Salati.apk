package com.example.data.services

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import java.util.concurrent.atomic.AtomicBoolean

class AdhanReminderStopReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action
        val appContext = context.applicationContext
        if (action == PrayerNotificationManager.ACTION_REPLAY_REMINDER_SOUND) {
            val soundId = intent.getStringExtra(PrayerNotificationManager.EXTRA_REPLAY_SOUND_ID)
                ?.takeIf { it.isNotBlank() && it != "vibrate_only" }
                ?: return
            val soundUrl = intent.getStringExtra(PrayerNotificationManager.EXTRA_REPLAY_SOUND_URL)
            val callback = onReplayRequested
            if (callback != null) {
                callback(soundId, soundUrl)
            } else {
                val startedService = AdhanAlertForegroundService.replay(appContext, soundId, soundUrl)
                if (!startedService) {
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
                    Handler(Looper.getMainLooper()).postDelayed(finishOnce, 5_000L)
                    ReminderAlarmReceiver.playBackgroundSound(
                        context = appContext,
                        soundId = soundId,
                        customAudioUrl = soundUrl,
                        onStartedOrFailed = finishOnce
                    )
                }
            }
            return
        }

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        ReminderAlarmReceiver.stopBackgroundSound()
        AdhanAlertForegroundService.stop(appContext)
        when (action) {
            PrayerNotificationManager.ACTION_STOP_ADHAN_ALERT -> {
                notificationManager?.cancel(PrayerNotificationManager.NOTIFICATION_ID_ADHAN_FULLSCREEN)
                onStopRequested?.invoke()
            }
            PrayerNotificationManager.ACTION_STOP_ATHKAR_ALERT -> {
                val targetId = intent.getIntExtra(PrayerNotificationManager.EXTRA_NOTIFICATION_ID, -1)
                if (targetId != -1) {
                    notificationManager?.cancel(targetId)
                } else {
                    notificationManager?.cancel(PrayerNotificationManager.NOTIFICATION_ID_WAKEUP_ATHKAR)
                    notificationManager?.cancel(PrayerNotificationManager.NOTIFICATION_ID_SLEEP_ATHKAR)
                }
                onAthkarStopRequested?.invoke()
            }
            else -> {
                notificationManager?.cancel(PrayerNotificationManager.NOTIFICATION_ID_ADHAN_REMINDER)
                onStopRequested?.invoke()
            }
        }
    }

    companion object {
        @Volatile
        var onStopRequested: (() -> Unit)? = null

        @Volatile
        var onAthkarStopRequested: (() -> Unit)? = null

        @Volatile
        var onReplayRequested: ((soundId: String, soundUrl: String?) -> Unit)? = null
    }
}
