package com.example.data.services

import android.content.Context
import android.os.Vibrator
import com.example.data.local.AlertSoundsCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class SalawatAlert(
    val id: Long = 0,
    val textAr: String = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ ﷺ",
    val isVisible: Boolean = false,
    val soundName: String = "صلِّ على محمد ﷺ"
)

class SalawatReminderManager(
    private val context: Context,
    private val audioPlayerManager: AudioPlayerManager,
    private val smartVoiceManager: SmartVoiceManager,
    private val prayerNotificationManager: PrayerNotificationManager = PrayerNotificationManager(context)
) {
    private val scope = CoroutineScope(Dispatchers.Main + Job())
    private var reminderJob: Job? = null

    private val _currentAlert = MutableStateFlow(SalawatAlert())
    val currentAlert: StateFlow<SalawatAlert> = _currentAlert.asStateFlow()

    private val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

    fun startSalawatTimer(
        intervalMinutes: Int,
        soundType: String = "raw_salawat_muhammad",
        customAudioUrl: String? = null,
        customSoundName: String? = null
    ) {
        stopSalawatTimer()
        if (intervalMinutes <= 0) return
        val safeIntervalMinutes = intervalMinutes.coerceIn(MIN_INTERVAL_MINUTES, 720)
        val intervalMs = safeIntervalMinutes * 60_000L

        reminderJob = scope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                val lastMs = getLastSalawatTriggerMs(context)
                val nextAtMs = if (lastMs > 0L) lastMs + intervalMs else now + intervalMs
                val waitMs = (nextAtMs - now).coerceAtLeast(1_000L)
                delay(waitMs)
                val fireNow = System.currentTimeMillis()
                if (canFireIntervalSalawat(context, safeIntervalMinutes, fireNow)) {
                    markSalawatTriggered(context, fireNow)
                    triggerSalawatNotification(soundType, customAudioUrl, customSoundName)
                }
            }
        }
    }

    fun triggerSalawatNotification(
        soundType: String = "raw_salawat_muhammad",
        customAudioUrl: String? = null,
        customSoundName: String? = null
    ) {
        val normalizedSound = AlertSoundsCatalog.normalizeSoundId(soundType, "raw_salawat_muhammad")
        val soundLabel = customSoundName?.takeIf { it.isNotBlank() }
            ?: AlertSoundsCatalog.resolveSoundName(normalizedSound)

        val salawatText = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى نَبِيِّنَا مُحَمَّدٍ ﷺ"

        _currentAlert.value = SalawatAlert(
            id = System.currentTimeMillis(),
            textAr = salawatText,
            isVisible = true,
            soundName = soundLabel
        )

        smartVoiceManager.playSalawatReminder(normalizedSound, customAudioUrl)

        prayerNotificationManager.showSalawatNotification(
            title = "🕌 تذكير بالصلاة على النبي ﷺ",
            message = salawatText
        )

        scope.launch {
            delay(12000)
            if (_currentAlert.value.isVisible) {
                _currentAlert.value = _currentAlert.value.copy(isVisible = false)
            }
        }
    }

    fun dismissAlert() {
        _currentAlert.value = _currentAlert.value.copy(isVisible = false)
    }

    fun stopSalawatTimer() {
        reminderJob?.cancel()
        reminderJob = null
    }

    companion object {
        const val PREFS_NAME = "deeni_notif_guard"
        const val KEY_LAST_SALAWAT_TRIGGER_MS = "last_salawat_trigger_ms"
        const val MIN_INTERVAL_MINUTES = 5

        fun getLastSalawatTriggerMs(context: Context): Long {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return prefs.getLong(KEY_LAST_SALAWAT_TRIGGER_MS, 0L)
        }

        fun markSalawatTriggered(context: Context, nowMillis: Long = System.currentTimeMillis()) {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putLong(KEY_LAST_SALAWAT_TRIGGER_MS, nowMillis).apply()
        }

        fun canFireIntervalSalawat(
            context: Context,
            intervalMinutes: Int,
            nowMillis: Long = System.currentTimeMillis()
        ): Boolean {
            val safeIntervalMs = intervalMinutes.coerceIn(MIN_INTERVAL_MINUTES, 720) * 60_000L
            val lastMs = getLastSalawatTriggerMs(context)
            if (lastMs <= 0L) return true
            // 10-second tolerance for AlarmManager scheduling jitter
            return (nowMillis - lastMs) >= (safeIntervalMs - 10_000L)
        }
    }
}
