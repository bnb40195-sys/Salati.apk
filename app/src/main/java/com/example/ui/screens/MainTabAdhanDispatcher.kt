package com.example.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.SubScreen
import com.example.data.models.AppManagers
import com.example.data.models.DayPrayerTimes
import com.example.data.models.PrayerType
import com.example.ui.components.AppTab

@Composable
internal fun MainAdhanTab(
    managers: AppManagers,
    prayerTimes: DayPrayerTimes?,
    triggerCenterNotification: () -> Unit,
    onNavigateTab: (AppTab) -> Unit,
    onNavigateSubScreen: (SubScreen?) -> Unit,
    onOpenAthkarCategory: (String) -> Unit = {},
    onOpenDrawer: () -> Unit,
    onTestAdhanWindowMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appPreferences = managers.appPreferences
    val customContentManager = managers.customContentManager
    val audioPlayerManager = managers.audioPlayerManager
    val smartVoiceManager = managers.smartVoiceManager

    val playbackState by audioPlayerManager.playbackState.collectAsStateWithLifecycle()
    val selectedMuadhinId by appPreferences.selectedMuadhin.collectAsStateWithLifecycle()
    val adhanAudiosList by customContentManager.adhanAudios.collectAsStateWithLifecycle()
    val fridayFirstAdhan by appPreferences.fridayFirstAdhan.collectAsStateWithLifecycle()
    val fridaySecondAdhan by appPreferences.fridaySecondAdhan.collectAsStateWithLifecycle()
    val fridaySoundOnly by appPreferences.fridaySoundOnly.collectAsStateWithLifecycle()
    val fridayFirstAdhanSound by appPreferences.fridayFirstAdhanSound.collectAsStateWithLifecycle()
    val fridaySecondAdhanSound by appPreferences.fridaySecondAdhanSound.collectAsStateWithLifecycle()
    val fridayFirstAdhanMins by appPreferences.fridayFirstAdhanMinutesBefore.collectAsStateWithLifecycle()
    val fridaySecondAdhanMins by appPreferences.fridaySecondAdhanMinutes.collectAsStateWithLifecycle()
    val autoGpsLocation by appPreferences.autoGpsLocation.collectAsStateWithLifecycle()
    val salawatCustomText by appPreferences.salawatCustomText.collectAsStateWithLifecycle()
    val morningAthkarCustomText by appPreferences.morningAthkarCustomText.collectAsStateWithLifecycle()
    val eveningAthkarCustomText by appPreferences.eveningAthkarCustomText.collectAsStateWithLifecycle()
    val postPrayerCustomText by appPreferences.postPrayerCustomText.collectAsStateWithLifecycle()
    val prePrayerDuaCustomText by appPreferences.prePrayerDuaCustomText.collectAsStateWithLifecycle()
    val prePrayerBigMsg by appPreferences.prePrayerBigMessage.collectAsStateWithLifecycle()
    val prePrayerMinsBefore by appPreferences.prePrayerMinutesBefore.collectAsStateWithLifecycle()
    val prePrayerSoundType by appPreferences.prePrayerSoundType.collectAsStateWithLifecycle()
    val iqamaReminderEnabled by appPreferences.iqamaReminderEnabled.collectAsStateWithLifecycle()
    val iqamaMinutesAfter by appPreferences.iqamaMinutesAfter.collectAsStateWithLifecycle()
    val iqamaSoundType by appPreferences.iqamaSoundType.collectAsStateWithLifecycle()
    val perPrayerIqamaConfigs by appPreferences.perPrayerIqamaConfigs.collectAsStateWithLifecycle()
    val perPrayerPreAdhanDuas by appPreferences.perPrayerPreAdhanDuas.collectAsStateWithLifecycle()
    val morningAthkarReminder by appPreferences.morningAthkarReminder.collectAsStateWithLifecycle()
    val morningAthkarTime by appPreferences.morningAthkarTime.collectAsStateWithLifecycle()
    val eveningAthkarReminder by appPreferences.eveningAthkarReminder.collectAsStateWithLifecycle()
    val eveningAthkarTime by appPreferences.eveningAthkarTime.collectAsStateWithLifecycle()
    val morningAthkarSound by appPreferences.morningAthkarSound.collectAsStateWithLifecycle()
    val eveningAthkarSound by appPreferences.eveningAthkarSound.collectAsStateWithLifecycle()
    val postPrayerAthkarRem by appPreferences.postPrayerAthkarReminder.collectAsStateWithLifecycle()
    val postPrayerAthkarTime by appPreferences.postPrayerAthkarTime.collectAsStateWithLifecycle()
    val postPrayerAthkarSound by appPreferences.postPrayerAthkarSound.collectAsStateWithLifecycle()
    val salawatInterval by appPreferences.salawatIntervalMinutes.collectAsStateWithLifecycle()
    val salawatSoundType by appPreferences.salawatSoundType.collectAsStateWithLifecycle()
    val prayerOffsets by appPreferences.prayerOffsets.collectAsStateWithLifecycle()
    val isDeveloperUnlocked by appPreferences.isDeveloperUnlocked.collectAsStateWithLifecycle()
    val postPrayerDelayMinutes by appPreferences.postPrayerDelayMinutes.collectAsStateWithLifecycle()
    val fajrAdhanSound by appPreferences.fajrAdhanSound.collectAsStateWithLifecycle()
    val dhuhrAdhanSound by appPreferences.dhuhrAdhanSound.collectAsStateWithLifecycle()
    val asrAdhanSound by appPreferences.asrAdhanSound.collectAsStateWithLifecycle()
    val maghribAdhanSound by appPreferences.maghribAdhanSound.collectAsStateWithLifecycle()
    val ishaAdhanSound by appPreferences.ishaAdhanSound.collectAsStateWithLifecycle()
    val morningAthkarSoundEnabled by appPreferences.morningAthkarSoundEnabled.collectAsStateWithLifecycle()
    val eveningAthkarSoundEnabled by appPreferences.eveningAthkarSoundEnabled.collectAsStateWithLifecycle()
    val editableAppTexts by appPreferences.editableAppTexts.collectAsStateWithLifecycle()
    val adhanReminderSoundEnabled by appPreferences.adhanReminderSoundEnabled.collectAsStateWithLifecycle()
    val adhanReminderSoundId by appPreferences.adhanReminderSoundId.collectAsStateWithLifecycle()
    val digitType by appPreferences.digitType.collectAsStateWithLifecycle()
    val adhanNotificationMode by appPreferences.adhanNotificationMode.collectAsStateWithLifecycle()
    val sleepAthkarReminder by appPreferences.sleepAthkarReminder.collectAsStateWithLifecycle()
    val sleepAthkarTime by appPreferences.sleepAthkarTime.collectAsStateWithLifecycle()
    val sleepAthkarCustomText by appPreferences.sleepAthkarCustomText.collectAsStateWithLifecycle()
    val wakeupAthkarReminder by appPreferences.wakeupAthkarReminder.collectAsStateWithLifecycle()
    val wakeupAthkarTime by appPreferences.wakeupAthkarTime.collectAsStateWithLifecycle()
    val wakeupAthkarCustomText by appPreferences.wakeupAthkarCustomText.collectAsStateWithLifecycle()
    val wakeupAthkarSoundEnabled by appPreferences.wakeupAthkarSoundEnabled.collectAsStateWithLifecycle()
    val wakeupAthkarSound by appPreferences.wakeupAthkarSound.collectAsStateWithLifecycle()
    val sleepAthkarSoundEnabled by appPreferences.sleepAthkarSoundEnabled.collectAsStateWithLifecycle()
    val sleepAthkarSound by appPreferences.sleepAthkarSound.collectAsStateWithLifecycle()
    val isAdhanReminderPlaying by smartVoiceManager.isAdhanReminderPlaying.collectAsStateWithLifecycle()
    val activeAdhanReminderSoundId by smartVoiceManager.activeAdhanReminderSoundId.collectAsStateWithLifecycle()
    val isAthkarAlertPlaying by smartVoiceManager.isAthkarAlertPlaying.collectAsStateWithLifecycle()
    val activeAthkarAlertSoundId by smartVoiceManager.activeAthkarAlertSoundId.collectAsStateWithLifecycle()

    UnifiedAdhanReminderScreen(
        prayerTimes = prayerTimes,
        playbackState = playbackState,
        selectedMuadhinId = selectedMuadhinId,
        adhanAudiosList = adhanAudiosList,
        onSelectMuadhin = { id ->
            appPreferences.setSelectedMuadhin(id)
            val adhan = adhanAudiosList.find { it.id == id }
            if (adhan != null) {
                audioPlayerManager.playAudio(
                    url = adhan.audioUrl,
                    title = adhan.nameAr,
                    subtitle = "النداء للصلاة",
                    onFallback = { smartVoiceManager.playAdhanReminderSound("raw_adhan_complete") }
                )
            }
        },
        onTestAudio = { url, name ->
            if (playbackState.isPlaying) {
                audioPlayerManager.stopAudio()
            } else {
                audioPlayerManager.playAudio(
                    url = url,
                    title = name,
                    subtitle = "استماع للتنبيه الصوتي",
                    onFallback = { smartVoiceManager.playAdhanReminderSound("raw_adhan_fajr_afasy") }
                )
            }
        },
        onTogglePlayPause = { audioPlayerManager.togglePlayPause() },
        onStopAudio = { audioPlayerManager.stopAudio() },
        fridayFirstAdhan = fridayFirstAdhan,
        fridaySecondAdhan = fridaySecondAdhan,
        fridaySoundOnly = fridaySoundOnly,
        fridayFirstAdhanSoundId = fridayFirstAdhanSound,
        fridaySecondAdhanSoundId = fridaySecondAdhanSound,
        onUpdateFridaySettings = { first, second, soundOnly ->
            appPreferences.setFridaySettings(first, second, soundOnly)
        },
        fridayFirstAdhanMinutesBefore = fridayFirstAdhanMins,
        fridaySecondAdhanMinutes = fridaySecondAdhanMins,
        onUpdateFridayMinutes = { first, second -> appPreferences.setFridayMinutes(first, second) },
        autoGpsLocation = autoGpsLocation,
        onToggleAutoGpsLocation = { appPreferences.setAutoGpsLocation(it) },
        salawatCustomText = salawatCustomText,
        onUpdateSalawatCustomText = { appPreferences.setSalawatCustomText(it) },
        morningAthkarCustomText = morningAthkarCustomText,
        onUpdateMorningAthkarCustomText = { appPreferences.setMorningAthkarCustomText(it) },
        eveningAthkarCustomText = eveningAthkarCustomText,
        onUpdateEveningAthkarCustomText = { appPreferences.setEveningAthkarCustomText(it) },
        postPrayerCustomText = postPrayerCustomText,
        onUpdatePostPrayerCustomText = { appPreferences.setPostPrayerCustomText(it) },
        prePrayerDuaCustomText = prePrayerDuaCustomText,
        onUpdatePrePrayerDuaCustomText = { appPreferences.setPrePrayerDuaCustomText(it) },
        onUpdateFridayFirstSound = { appPreferences.setFridayFirstAdhanSound(it) },
        onUpdateFridaySecondSound = { appPreferences.setFridaySecondAdhanSound(it) },
        prePrayerBigMessage = prePrayerBigMsg,
        prePrayerMinutesBefore = prePrayerMinsBefore,
        prePrayerSoundType = prePrayerSoundType,
        onUpdatePrePrayerSettings = { enabled, mins, sound ->
            appPreferences.setPrePrayerSettings(enabled, mins, "إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا ۝ صدق الله العظيم")
            appPreferences.setPrePrayerSoundType(sound)
        },
        iqamaReminderEnabled = iqamaReminderEnabled,
        iqamaMinutesAfter = iqamaMinutesAfter,
        iqamaSoundType = iqamaSoundType,
        onUpdateIqamaSettings = { enabled, mins, sound ->
            appPreferences.setIqamaReminder(enabled, mins, sound)
        },
        morningAthkarReminder = morningAthkarReminder,
        morningAthkarTime = morningAthkarTime,
        onUpdateMorningAthkar = { enabled, time ->
            appPreferences.setMorningAthkarSettings(enabled, time)
        },
        eveningAthkarReminder = eveningAthkarReminder,
        eveningAthkarTime = eveningAthkarTime,
        onUpdateEveningAthkar = { enabled, time ->
            appPreferences.setEveningAthkarSettings(enabled, time)
        },
        morningAthkarSoundId = morningAthkarSound,
        onUpdateMorningAthkarSound = { appPreferences.setMorningAthkarSound(it) },
        eveningAthkarSoundId = eveningAthkarSound,
        onUpdateEveningAthkarSound = { appPreferences.setEveningAthkarSound(it) },
        postPrayerAthkarReminder = postPrayerAthkarRem,
        postPrayerAthkarTime = postPrayerAthkarTime,
        onUpdatePostPrayerAthkar = { enabled, time ->
            appPreferences.setPostPrayerAthkarSettings(enabled, time)
        },
        postPrayerAthkarSoundId = postPrayerAthkarSound,
        onUpdatePostPrayerAthkarSound = { appPreferences.setPostPrayerAthkarSound(it) },
        postPrayerAudioEnabled = appPreferences.postPrayerAudioEnabled.collectAsStateWithLifecycle().value,
        onTogglePostPrayerAudio = { appPreferences.setPostPrayerAudioEnabled(it) },
        salawatIntervalMinutes = salawatInterval,
        salawatSoundType = salawatSoundType,
        onUpdateSalawatSettings = { mins, sound ->
            appPreferences.setSalawatInterval(mins)
            appPreferences.setSalawatSoundType(sound)
        },
        onPlaySalawatTest = { soundId ->
            val customUrl = adhanAudiosList.find { it.id == soundId }?.audioUrl?.takeIf { soundId.startsWith("custom_snd_") }
            smartVoiceManager.playSalawatReminder(soundId, customUrl)
        },
        prayerOffsets = prayerOffsets,
        onSetOffset = { type, off ->
            appPreferences.setPrayerOffset(type, off)
            com.example.widget.PrayerAppWidgetProvider.updateAllWidgets(context)
        },
        onResetOffsets = {
            PrayerType.values().forEach { appPreferences.setPrayerOffset(it, 0) }
            com.example.widget.PrayerAppWidgetProvider.updateAllWidgets(context)
        },
        onAddSound = { name, desc, url, cat ->
            customContentManager.addCustomSound(name, desc, url, cat)
        },
        onAddCustomSalawatSound = { name, desc, url ->
            customContentManager.addCustomSoundAndReturn(name, desc, url, "salawat").id
        },
        onUpdateSound = { id, name, desc, url, cat ->
            customContentManager.updateSound(id, name, desc, url, cat)
        },
        onDeleteSound = { id ->
            customContentManager.deleteSound(id)
        },
        onStopSalawatTest = { smartVoiceManager.stop() },
        onOpenCreatorStudio = { if (isDeveloperUnlocked) onNavigateSubScreen(SubScreen.CREATOR_STUDIO) },
        isDeveloperUnlocked = isDeveloperUnlocked,
        onSendCenterNotification = triggerCenterNotification,
        onOpenDrawer = onOpenDrawer,
        postPrayerDelayMinutes = postPrayerDelayMinutes,
        onUpdatePostPrayerDelayMinutes = { appPreferences.setPostPrayerDelayMinutes(it) },
        fajrAdhanSound = fajrAdhanSound,
        dhuhrAdhanSound = dhuhrAdhanSound,
        asrAdhanSound = asrAdhanSound,
        maghribAdhanSound = maghribAdhanSound,
        ishaAdhanSound = ishaAdhanSound,
        onUpdatePrayerAdhanSound = { prayer, soundId ->
            appPreferences.setPrayerAdhanSound(prayer, soundId)
        },
        morningAthkarSoundEnabled = morningAthkarSoundEnabled,
        onToggleMorningAthkarSound = {
            appPreferences.setMorningAthkarSoundEnabled(it)
        },
        eveningAthkarSoundEnabled = eveningAthkarSoundEnabled,
        onToggleEveningAthkarSound = {
            appPreferences.setEveningAthkarSoundEnabled(it)
        },
        adhanReminderSoundEnabled = adhanReminderSoundEnabled,
        adhanReminderSoundId = adhanReminderSoundId,
        onUpdateAdhanReminder = { enabled, soundId ->
            appPreferences.setAdhanReminderSettings(enabled, soundId)
            if (!enabled) {
                smartVoiceManager.stopAdhanReminderSound()
                managers.prayerNotificationManager.cancelAdhanReminderNotification()
            }
        },
        onPlayAdhanReminderTest = { soundId ->
            smartVoiceManager.playAdhanReminderSound(soundId)
        },
        isAdhanReminderPlaying = isAdhanReminderPlaying,
        activeAdhanReminderSoundId = activeAdhanReminderSoundId,
        onStopAdhanReminder = {
            smartVoiceManager.stopAdhanReminderSound()
            audioPlayerManager.stopAudio()
            managers.prayerNotificationManager.cancelAdhanReminderNotification()
        },
        digitType = digitType,
        adhanNotificationMode = adhanNotificationMode,
        onUpdateAdhanNotificationMode = { appPreferences.setAdhanNotificationMode(it) },
        onTestAdhanWindowMode = onTestAdhanWindowMode,
        sleepAthkarReminder = sleepAthkarReminder,
        sleepAthkarTime = sleepAthkarTime,
        onUpdateSleepAthkar = { en, time -> appPreferences.setSleepAthkarSettings(en, time) },
        sleepAthkarCustomText = sleepAthkarCustomText,
        onUpdateSleepAthkarCustomText = { appPreferences.setSleepAthkarCustomText(it) },
        wakeupAthkarReminder = wakeupAthkarReminder,
        wakeupAthkarTime = wakeupAthkarTime,
        onUpdateWakeupAthkar = { en, time -> appPreferences.setWakeupAthkarSettings(en, time) },
        wakeupAthkarCustomText = wakeupAthkarCustomText,
        onUpdateWakeupAthkarCustomText = { appPreferences.setWakeupAthkarCustomText(it) },
        wakeupAthkarSoundEnabled = wakeupAthkarSoundEnabled,
        onToggleWakeupAthkarSound = {
            appPreferences.setWakeupAthkarSoundEnabled(it)
            if (!it) {
                smartVoiceManager.stopAthkarAlertSound()
                managers.prayerNotificationManager.cancelAthkarNotification(com.example.data.services.PrayerNotificationManager.NOTIFICATION_ID_WAKEUP_ATHKAR)
            }
        },
        wakeupAthkarSoundId = wakeupAthkarSound,
        onUpdateWakeupAthkarSound = { appPreferences.setWakeupAthkarSound(it) },
        sleepAthkarSoundEnabled = sleepAthkarSoundEnabled,
        onToggleSleepAthkarSound = {
            appPreferences.setSleepAthkarSoundEnabled(it)
            if (!it) {
                smartVoiceManager.stopAthkarAlertSound()
                managers.prayerNotificationManager.cancelAthkarNotification(com.example.data.services.PrayerNotificationManager.NOTIFICATION_ID_SLEEP_ATHKAR)
            }
        },
        sleepAthkarSoundId = sleepAthkarSound,
        onUpdateSleepAthkarSound = { appPreferences.setSleepAthkarSound(it) },
        isAthkarAlertPlaying = isAthkarAlertPlaying,
        activeAthkarAlertSoundId = activeAthkarAlertSoundId,
        onPlayAthkarAlertTest = { soundId ->
            val customAudio = adhanAudiosList.find { it.id == soundId }
            val customUrl = customAudio?.audioUrl?.takeIf { soundId.startsWith("custom_snd_") }
            smartVoiceManager.playAthkarAlertSound(soundId, customUrl)
        },
        onStopAthkarAlert = {
            smartVoiceManager.stopAthkarAlertSound()
            managers.prayerNotificationManager.cancelAthkarNotification(com.example.data.services.PrayerNotificationManager.NOTIFICATION_ID_WAKEUP_ATHKAR)
            managers.prayerNotificationManager.cancelAthkarNotification(com.example.data.services.PrayerNotificationManager.NOTIFICATION_ID_SLEEP_ATHKAR)
        },
        perPrayerIqamaConfigs = perPrayerIqamaConfigs,
        perPrayerPreAdhanDuas = perPrayerPreAdhanDuas,
        onUpdatePrayerIqamaConfig = { prayer, cfg -> appPreferences.setPrayerIqamaConfig(prayer, cfg) },
        onApplyIqamaConfigToAll = { cfg -> appPreferences.applyIqamaConfigToAll(cfg) },
        onResetPerPrayerIqamaConfigs = { appPreferences.resetPerPrayerIqamaConfigs() },
        onUpdatePrayerPreAdhanDuaConfig = { prayer, cfg -> appPreferences.setPrayerPreAdhanDuaConfig(prayer, cfg) },
        onApplyPreAdhanDuaToAll = { cfg -> appPreferences.applyPreAdhanDuaToAll(cfg) },
        onResetPerPrayerPreAdhanDuas = { appPreferences.resetPerPrayerPreAdhanDuas() },
        onImportPerPrayerSound = { name, desc, path, cat ->
            customContentManager.addCustomSoundAndReturn(name, desc, path, cat).id
        },
        onOpenAthkarCategory = onOpenAthkarCategory,
        headerTitle = editableAppTexts.adhanHeaderTitle,
        onBack = { onNavigateTab(AppTab.HOME) },
        modifier = modifier
    )
}
