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

        reminderJob = scope.launch {
            while (isActive) {
                delay(intervalMinutes * 60 * 1000L)
                triggerSalawatNotification(soundType, customAudioUrl, customSoundName)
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
}
