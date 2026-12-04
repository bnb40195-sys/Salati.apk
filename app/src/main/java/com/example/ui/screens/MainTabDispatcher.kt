package com.example.ui.screens

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.SubScreen
import com.example.data.models.*
import com.example.data.services.WeatherInfo
import com.example.ui.components.AppTab
import com.example.ui.screens.*
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun MainTabDispatcher(
    currentTab: AppTab,
    managers: AppManagers,
    selectedCity: CityLocation,
    prayerTimes: DayPrayerTimes?,
    hijriDate: HijriDate,
    weatherInfo: WeatherInfo,
    isDarkTheme: Boolean,
    isGpsDetecting: Boolean,
    onDetectGpsLocation: () -> Unit,
    triggerCenterNotification: () -> Unit,
    initialAthkarCat: String,
    onUpdateInitialAthkarCat: (String) -> Unit,
    onUpdateInitialStoriesTab: (Int) -> Unit = {},
    onUpdateInitialPillarsTab: (Int) -> Unit = {},
    settingsInitialTab: Int = 0,
    onNavigateTab: (AppTab) -> Unit,
    onNavigateSubScreen: (SubScreen?) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenCitySelector: () -> Unit,
    onTestAdhanWindowMode: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val appPreferences = managers.appPreferences
    val repository = managers.repository
    val customContentManager = managers.customContentManager
    val audioPlayerManager = managers.audioPlayerManager
    val compassSensorManager = managers.compassSensorManager
    val smartVoiceManager = managers.smartVoiceManager
    val salawatReminderManager = managers.salawatReminderManager

    when (currentTab) {
        AppTab.HOME -> {
            val showWeatherHome by appPreferences.showWeatherHome.collectAsStateWithLifecycle()
            val timeFormat by appPreferences.timeFormat.collectAsStateWithLifecycle()
            val digitType by appPreferences.digitType.collectAsStateWithLifecycle()
            val salawatAlert by salawatReminderManager.currentAlert.collectAsStateWithLifecycle()
            val prePrayerBigMsg by appPreferences.prePrayerBigMessage.collectAsStateWithLifecycle()
            val postPrayerAthkarRem by appPreferences.postPrayerAthkarReminder.collectAsStateWithLifecycle()
            val postPrayerAthkarTime by appPreferences.postPrayerAthkarTime.collectAsStateWithLifecycle()
            val prePrayerSoundType by appPreferences.prePrayerSoundType.collectAsStateWithLifecycle()
            val salawatSoundType by appPreferences.salawatSoundType.collectAsStateWithLifecycle()
            val selectedMuadhinId by appPreferences.selectedMuadhin.collectAsStateWithLifecycle()
            val adhanAudiosList by customContentManager.adhanAudios.collectAsStateWithLifecycle()
            val sectionsList by customContentManager.sections.collectAsStateWithLifecycle()
            val bgTheme by appPreferences.appBackgroundTheme.collectAsStateWithLifecycle()
            val wallpapersList by customContentManager.wallpapers.collectAsStateWithLifecycle()
            val editableAppTexts by appPreferences.editableAppTexts.collectAsStateWithLifecycle()
            val salawatCustomText by appPreferences.salawatCustomText.collectAsStateWithLifecycle()
            val weatherOnlineEnabled by appPreferences.weatherOnlineEnabled.collectAsStateWithLifecycle()
            val isAdhanReminderPlaying by smartVoiceManager.isAdhanReminderPlaying.collectAsStateWithLifecycle()
            var postPrayerDismissed by remember { mutableStateOf(false) }

            val currentWallpaper = remember(bgTheme, wallpapersList) {
                wallpapersList.find { it.id == bgTheme } ?: wallpapersList.firstOrNull()
            }

            HomeScreen(
                prayerTimes = prayerTimes,
                hijriDate = hijriDate,
                selectedCity = selectedCity,
                weatherInfo = weatherInfo,
                showWeatherOnHome = showWeatherHome,
                weatherOnlineEnabled = weatherOnlineEnabled,
                onToggleWeatherOnline = { enabled ->
                    appPreferences.setWeatherOnlineEnabled(enabled)
                    scope.launch {
                        managers.weatherService.refreshWeather(selectedCity.latitude, selectedCity.longitude)
                    }
                },
                timeFormat = timeFormat,
                digitType = digitType,
                onDetectLocationGps = onDetectGpsLocation,
                isGpsDetecting = isGpsDetecting,
                salawatAlertVisible = salawatAlert.isVisible,
                prePrayerMessageVisible = prePrayerBigMsg,
                postPrayerReminderVisible = postPrayerAthkarRem && !postPrayerDismissed,
                postPrayerAthkarTime = postPrayerAthkarTime,
                onDismissPostPrayerReminder = { postPrayerDismissed = true },
                onNavigateTab = onNavigateTab,
                onOpenCitySelector = onOpenCitySelector,
                onOpenDrawer = onOpenDrawer,
                onPlayAdhan = {
                    val adhan = adhanAudiosList.find { it.id == selectedMuadhinId }
                        ?: adhanAudiosList.firstOrNull()
                    if (adhan != null) {
                        audioPlayerManager.playAudio(
                            url = adhan.audioUrl,
                            title = adhan.nameAr,
                            subtitle = "أذان بصوت ندي",
                            onFallback = { smartVoiceManager.playAdhanReminderSound("adhan_reminder_takbeer") }
                        )
                    }
                    onNavigateSubScreen(SubScreen.UNIFIED_ADHAN_REMINDER)
                },
                onOpenMonthlyCalendar = { onNavigateSubScreen(SubScreen.MONTHLY_CALENDAR) },
                onOpenOnThisDay = {},
                onOpenSunnah = { onNavigateSubScreen(SubScreen.SUNNAH_HADITH) },
                onOpenAdvancedSettings = { onNavigateSubScreen(SubScreen.ADVANCED_SETTINGS) },
                onOpenWidgetsStudio = { onNavigateSubScreen(SubScreen.WIDGETS_STUDIO) },
                onRefreshWeather = {
                    scope.launch {
                        managers.weatherService.refreshWeather(selectedCity.latitude, selectedCity.longitude)
                    }
                },
                onOpenPrayerAdjustments = { onNavigateSubScreen(SubScreen.UNIFIED_ADHAN_REMINDER) },
                onOpenAthkarDuas = { cat ->
                    onUpdateInitialAthkarCat(cat)
                    onNavigateSubScreen(SubScreen.ATHKAR_DUAS)
                },
                onPlayPrePrayerVoice = { smartVoiceManager.playPrePrayerReminder(prePrayerSoundType) },
                onPlaySalawatVoice = { smartVoiceManager.playSalawatReminder(salawatSoundType) },
                onDismissSalawatAlert = { salawatReminderManager.dismissAlert() },
                onOpenUnifiedProphetsTawbah = { tab ->
                    onUpdateInitialStoriesTab(tab)
                    onNavigateSubScreen(SubScreen.UNIFIED_PROPHETS_TAWBAH)
                },
                onOpenUnifiedInventionsBattles = { onNavigateSubScreen(SubScreen.UNIFIED_INVENTIONS_BATTLES) },
                onOpenUnifiedQuestions = { onNavigateSubScreen(SubScreen.UNIFIED_QUESTIONS) },
                onOpenCapitals = {},
                onOpenUnifiedAdhanReminder = { onNavigateSubScreen(SubScreen.UNIFIED_ADHAN_REMINDER) },
                onOpenUnifiedQuranSunnah = { onNavigateSubScreen(SubScreen.UNIFIED_QURAN_SUNNAH) },
                onOpenCreatorStudio = { if (appPreferences.isDeveloperUnlocked.value) onNavigateSubScreen(SubScreen.CREATOR_STUDIO) },
                onOpenAlertsAndReminders = { onNavigateSubScreen(SubScreen.ALERTS_AND_REMINDERS) },
                onOpenDailyInspiration = { onNavigateSubScreen(SubScreen.DAILY_INSPIRATION) },
                onOpenHajjUmrah = {
                    onUpdateInitialAthkarCat("hajj_umrah")
                    onNavigateSubScreen(SubScreen.ATHKAR_DUAS)
                },
                onOpenWorldPrayerTimes = { onNavigateSubScreen(SubScreen.WORLD_PRAYER_TIMES) },
                onOpenPillarsAndPrayers = { tab ->
                    onUpdateInitialPillarsTab(tab)
                    onNavigateSubScreen(SubScreen.PILLARS_AND_PRAYERS)
                },
                sections = sectionsList,
                currentWallpaper = currentWallpaper,
                editableAppTexts = editableAppTexts,
                salawatCustomText = salawatCustomText,
                isAdhanReminderPlaying = isAdhanReminderPlaying,
                onStopAdhanReminder = {
                    smartVoiceManager.stopAdhanReminderSound()
                    audioPlayerManager.stopAudio()
                    managers.prayerNotificationManager.cancelAdhanReminderNotification()
                },
                modifier = modifier
            )
        }

        AppTab.ADHAN -> {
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
            val isAdhanReminderPlaying by smartVoiceManager.isAdhanReminderPlaying.collectAsStateWithLifecycle()
            val activeAdhanReminderSoundId by smartVoiceManager.activeAdhanReminderSoundId.collectAsStateWithLifecycle()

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
                            onFallback = { smartVoiceManager.playAdhanReminderSound("adhan_reminder_takbeer") }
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
                            onFallback = { smartVoiceManager.playAdhanReminderSound("adhan_reminder_takbeer") }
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
                salawatIntervalMinutes = salawatInterval,
                salawatSoundType = salawatSoundType,
                onUpdateSalawatSettings = { mins, sound ->
                    appPreferences.setSalawatInterval(mins)
                    appPreferences.setSalawatSoundType(sound)
                },
                onPlaySalawatTest = { smartVoiceManager.playSalawatReminder(it) },
                prayerOffsets = prayerOffsets,
                onSetOffset = { type, off -> appPreferences.setPrayerOffset(type, off) },
                onResetOffsets = {
                    PrayerType.values().forEach { appPreferences.setPrayerOffset(it, 0) }
                },
                onAddSound = { name, desc, url, cat ->
                    customContentManager.addCustomSound(name, desc, url, cat)
                },
                onDeleteSound = { id ->
                    customContentManager.deleteSound(id)
                },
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
                headerTitle = editableAppTexts.adhanHeaderTitle,
                onBack = { onNavigateTab(AppTab.HOME) },
                modifier = modifier
            )
        }

        AppTab.QIBLA -> {
            val azimuth by compassSensorManager.azimuth.collectAsStateWithLifecycle()
            val isSensorAvailable by compassSensorManager.isSensorAvailable.collectAsStateWithLifecycle()
            val editableAppTexts by appPreferences.editableAppTexts.collectAsStateWithLifecycle()
            QiblaScreen(
                currentAzimuth = azimuth,
                isSensorAvailable = isSensorAvailable,
                selectedCity = selectedCity,
                titleText = editableAppTexts.qiblaTitleText,
                onBack = { onNavigateTab(AppTab.HOME) },
                onOpenDrawer = onOpenDrawer,
                onOpenCitySelector = onOpenCitySelector,
                modifier = modifier
            )
        }

        AppTab.QURAN -> {
            val selectedRiwayahId by appPreferences.selectedRiwayahId.collectAsStateWithLifecycle()
            val selectedQariId by appPreferences.selectedQariId.collectAsStateWithLifecycle()
            val playbackState by audioPlayerManager.playbackState.collectAsStateWithLifecycle()
            val lastReadSurah by appPreferences.lastReadSurah.collectAsStateWithLifecycle()
            val bookmarkSurah by appPreferences.bookmarkSurah.collectAsStateWithLifecycle()
            val bookmarkAyah by appPreferences.bookmarkAyah.collectAsStateWithLifecycle()
            val bookmarkSurahName by appPreferences.bookmarkSurahName.collectAsStateWithLifecycle()
            val bookmarkAyahText by appPreferences.bookmarkAyahText.collectAsStateWithLifecycle()
            val hasActiveBookmark by appPreferences.hasActiveBookmark.collectAsStateWithLifecycle()
            val selectedTranslationLang by appPreferences.selectedTranslationLang.collectAsStateWithLifecycle()
            val isTranslationVisible by appPreferences.isTranslationVisible.collectAsStateWithLifecycle()
            val quranFontSize by appPreferences.quranFontSize.collectAsStateWithLifecycle()
            val isSmartSpeaking by smartVoiceManager.isSpeaking.collectAsStateWithLifecycle()
            val digitType by appPreferences.digitType.collectAsStateWithLifecycle()
            val quranReaderMode by appPreferences.quranReaderMode.collectAsStateWithLifecycle()
            val managedQaris by customContentManager.qaris.collectAsStateWithLifecycle()

            val activeRiwayahQaris = remember(selectedRiwayahId, managedQaris) {
                val filtered = managedQaris.filter { q ->
                    q.riwayahId.equals(selectedRiwayahId, ignoreCase = true) ||
                        q.riwayahId.equals("all", ignoreCase = true) ||
                        (selectedRiwayahId.equals("hafs", ignoreCase = true) && q.id == "abdelaziz_suhaim")
                }
                filtered.ifEmpty { managedQaris.ifEmpty { repository.getQaris() } }
            }
            val currentQari = remember(selectedQariId, managedQaris, activeRiwayahQaris) {
                managedQaris.find { it.id == selectedQariId }
                    ?: activeRiwayahQaris.firstOrNull()
                    ?: repository.getQaris().first()
            }

            UnifiedQuranSunnahScreen(
                surahs = repository.getSurahs(),
                qaris = activeRiwayahQaris,
                selectedQari = currentQari,
                playbackState = playbackState,
                lastReadSurahNumber = lastReadSurah,
                onSelectQari = { qari -> appPreferences.setSelectedQariId(qari.id) },
                onPlaySurah = { surah, qari ->
                    scope.launch {
                        val localFile = managers.offlineAudioCacheManager.getLocalSurahFile(qari.id, surah.number)
                        if (localFile != null) {
                            audioPlayerManager.playAudio(
                                url = localFile.absolutePath,
                                title = "سورة ${surah.nameAr}",
                                subtitle = "${qari.nameAr} • بدون نت ✓"
                            )
                        } else if (!managers.weatherService.isNetworkAvailable()) {
                            val ayahs = repository.getSurahAyahs(surah.number)
                            if (ayahs.isNotEmpty()) {
                                audioPlayerManager.playOfflineSurahRecitation(surah, qari, ayahs)
                            } else {
                                smartVoiceManager.reciteAyahOfflineWithVoice(1, "سورة ${surah.nameAr}", qari.id)
                            }
                        } else {
                            val audioUrl = repository.resolveQariSurahAudioUrl(qari, surah.number)
                            audioPlayerManager.playAudio(
                                url = audioUrl,
                                title = "سورة ${surah.nameAr}",
                                subtitle = qari.nameAr,
                                onFallback = {
                                    scope.launch {
                                        val ayahs = repository.getSurahAyahs(surah.number)
                                        if (ayahs.isNotEmpty()) {
                                            audioPlayerManager.playOfflineSurahRecitation(surah, qari, ayahs)
                                        }
                                    }
                                }
                            )
                        }
                    }
                },
                onTogglePlayPause = { audioPlayerManager.togglePlayPause() },
                onStopAudio = { audioPlayerManager.stopAudio() },
                onLoadAyahs = { num -> repository.getSurahAyahs(num) },
                onSaveLastRead = { surah, ayah -> appPreferences.setLastRead(surah, ayah) },
                bookmarkSurahNumber = bookmarkSurah,
                bookmarkAyahNumber = bookmarkAyah,
                bookmarkSurahName = bookmarkSurahName,
                bookmarkAyahText = bookmarkAyahText,
                hasActiveBookmark = hasActiveBookmark,
                onSaveBookmark = { sNum, sName, aNum, aText ->
                    appPreferences.setBookmark(sNum, sName, aNum, aText)
                },
                onClearBookmark = { appPreferences.clearBookmark() },
                selectedRiwayahId = selectedRiwayahId,
                onSelectRiwayah = { riwayahId ->
                    appPreferences.setSelectedRiwayahId(riwayahId)
                    val qarisForRiwayah = managedQaris.filter {
                        it.riwayahId.equals(riwayahId, ignoreCase = true) || it.riwayahId.equals("all", ignoreCase = true)
                    }
                    if (qarisForRiwayah.isNotEmpty()) {
                        appPreferences.setSelectedQariId(qarisForRiwayah.first().id)
                    }
                },
                selectedTranslationLang = selectedTranslationLang,
                isTranslationVisible = isTranslationVisible,
                onSelectTranslationLang = { appPreferences.setSelectedTranslationLang(it) },
                onToggleTranslationVisibility = { appPreferences.setTranslationVisible(it) },
                savedFontSize = quranFontSize,
                onUpdateFontSize = { appPreferences.setQuranFontSize(it) },
                digitType = digitType,
                quranReaderMode = quranReaderMode,
                onUpdateQuranReaderMode = { appPreferences.setQuranReaderMode(it) },
                hadiths = repository.getSunnahHadiths(),
                onSpeakHadith = { smartVoiceManager.speakDhikr(it) },
                onStopSpeaking = { smartVoiceManager.stop() },
                isSpeaking = isSmartSpeaking,
                onPlayAudio = { url, title, sub -> audioPlayerManager.playAudio(url, title, sub) },
                allQaris = managedQaris,
                onPlaySmartQariAudio = { surah, ayah, qari ->
                    scope.launch {
                        val audioUrl = repository.resolveSmartRecitationAudioUrl(qari, surah.number, ayah.numberInSurah)
                        val resolved = managers.offlineAudioCacheManager.resolveAnyUrl(audioUrl, managedQaris)
                        val isCachedLocal = resolved.startsWith("/")
                        if (!isCachedLocal && !managers.weatherService.isNetworkAvailable()) {
                            smartVoiceManager.reciteAyahOfflineWithVoice(
                                ayahNumber = ayah.numberInSurah,
                                ayahText = ayah.textAr,
                                qariId = qari.id
                            )
                        } else {
                            audioPlayerManager.playAudio(
                                url = resolved,
                                title = "سورة ${surah.nameAr} - آية ${ayah.numberInSurah}",
                                subtitle = "بصوت ${qari.nameAr}",
                                onFallback = {
                                    smartVoiceManager.reciteAyahOfflineWithVoice(
                                        ayahNumber = ayah.numberInSurah,
                                        ayahText = ayah.textAr,
                                        qariId = qari.id
                                    )
                                }
                            )
                        }
                    }
                },
                onOpenDrawer = onOpenDrawer,
                onBack = null,
                onSearchAyahs = { query -> repository.searchAyahsAcrossQuran(query) },
                modifier = modifier
            )
        }

        AppTab.ATHKAR_DUAS -> {
            val digitType by appPreferences.digitType.collectAsStateWithLifecycle()
            val hajjReadSteps by appPreferences.hajjReadSteps.collectAsStateWithLifecycle()
            val umrahReadSteps by appPreferences.umrahReadSteps.collectAsStateWithLifecycle()
            val lastHajjStep by appPreferences.lastHajjStep.collectAsStateWithLifecycle()
            val lastUmrahStep by appPreferences.lastUmrahStep.collectAsStateWithLifecycle()
            val lastGuideType by appPreferences.lastGuideType.collectAsStateWithLifecycle()
            val adhkarList by customContentManager.adhkarItems.collectAsStateWithLifecycle()
            AthkarDuasScreen(
                adhkarList = adhkarList,
                initialCategory = initialAthkarCat,
                digitType = digitType,
                hajjReadSteps = hajjReadSteps,
                umrahReadSteps = umrahReadSteps,
                lastHajjStep = lastHajjStep,
                lastUmrahStep = lastUmrahStep,
                lastGuideType = lastGuideType,
                onMarkHajjStepRead = { appPreferences.markHajjStepRead(it) },
                onMarkUmrahStepRead = { appPreferences.markUmrahStepRead(it) },
                onSpeakDhikr = { smartVoiceManager.speakDhikr(it) },
                onStopSpeaking = { smartVoiceManager.stop() },
                onBack = { onNavigateTab(AppTab.HOME) },
                appPreferences = appPreferences,
                readerController = managers.backgroundReaderController,
                modifier = modifier
            )
        }

        AppTab.SETTINGS -> {
            val autoGpsLocation by appPreferences.autoGpsLocation.collectAsStateWithLifecycle()
            val calcMethod by appPreferences.calculationMethod.collectAsStateWithLifecycle()
            val juristicMethod by appPreferences.juristicMethod.collectAsStateWithLifecycle()
            val prayerOffsets by appPreferences.prayerOffsets.collectAsStateWithLifecycle()
            val fridayFirstAdhan by appPreferences.fridayFirstAdhan.collectAsStateWithLifecycle()
            val fridaySecondAdhan by appPreferences.fridaySecondAdhan.collectAsStateWithLifecycle()
            val fridaySoundOnly by appPreferences.fridaySoundOnly.collectAsStateWithLifecycle()
            val salawatInterval by appPreferences.salawatIntervalMinutes.collectAsStateWithLifecycle()
            val salawatSoundType by appPreferences.salawatSoundType.collectAsStateWithLifecycle()
            val prePrayerBigMsg by appPreferences.prePrayerBigMessage.collectAsStateWithLifecycle()
            val prePrayerMinsBefore by appPreferences.prePrayerMinutesBefore.collectAsStateWithLifecycle()
            val hijriType by appPreferences.hijriCalendarType.collectAsStateWithLifecycle()
            val hijriAdjustment by appPreferences.hijriAdjustmentDays.collectAsStateWithLifecycle()
            val monthDisplayMode by appPreferences.monthDisplayMode.collectAsStateWithLifecycle()
            val utcMode by appPreferences.utcMode.collectAsStateWithLifecycle()
            val manualUtcHours by appPreferences.manualUtcHours.collectAsStateWithLifecycle()
            val bgTheme by appPreferences.appBackgroundTheme.collectAsStateWithLifecycle()
            val sectionsList by customContentManager.sections.collectAsStateWithLifecycle()
            val wallpapersList by customContentManager.wallpapers.collectAsStateWithLifecycle()
            val adhanAudiosList by customContentManager.adhanAudios.collectAsStateWithLifecycle()
            val tawbahStoriesList by customContentManager.tawbahStories.collectAsStateWithLifecycle()
            val prophetStoriesList by customContentManager.prophetStories.collectAsStateWithLifecycle()
            val islamicQAsList by customContentManager.islamicQAs.collectAsStateWithLifecycle()
            val timeFormat by appPreferences.timeFormat.collectAsStateWithLifecycle()
            val digitType by appPreferences.digitType.collectAsStateWithLifecycle()
            val ongoingPrayerNotification by appPreferences.ongoingPrayerNotification.collectAsStateWithLifecycle()
            val googleAccountEmail by appPreferences.googleAccountEmail.collectAsStateWithLifecycle()
            val isGoogleSignedIn by appPreferences.isGoogleSignedIn.collectAsStateWithLifecycle()
            val isDeveloperUnlocked by appPreferences.isDeveloperUnlocked.collectAsStateWithLifecycle()
            val autoRegionCalcMethod by appPreferences.autoRegionCalcMethod.collectAsStateWithLifecycle()
            val quickStartEnabled by appPreferences.quickStartEnabled.collectAsStateWithLifecycle()
            val postPrayerDelayMinutes by appPreferences.postPrayerDelayMinutes.collectAsStateWithLifecycle()
            val activeColorPalette by appPreferences.activeColorPalette.collectAsStateWithLifecycle()
            val savedColorPalettes by appPreferences.savedColorPalettes.collectAsStateWithLifecycle()
            val weatherOnlineEnabled by appPreferences.weatherOnlineEnabled.collectAsStateWithLifecycle()
            val temperatureOffsetC by appPreferences.temperatureOffsetC.collectAsStateWithLifecycle()
            val adhanNotificationMode by appPreferences.adhanNotificationMode.collectAsStateWithLifecycle()

            SettingsScreen(
                selectedCity = selectedCity,
                initialTab = settingsInitialTab,
                autoGpsLocation = autoGpsLocation,
                onToggleAutoGpsLocation = { appPreferences.setAutoGpsLocation(it) },
                calculationMethod = calcMethod,
                juristicMethod = juristicMethod,
                prayerOffsets = prayerOffsets,
                weatherInfo = weatherInfo,
                isDarkMode = isDarkTheme,
                fridayFirstAdhan = fridayFirstAdhan,
                fridaySecondAdhan = fridaySecondAdhan,
                fridaySoundOnly = fridaySoundOnly,
                salawatIntervalMinutes = salawatInterval,
                prePrayerBigMessage = prePrayerBigMsg,
                prePrayerMinutesBefore = prePrayerMinsBefore,
                hijriType = hijriType,
                hijriAdjustment = hijriAdjustment,
                monthDisplayMode = monthDisplayMode,
                utcMode = utcMode,
                manualUtcHours = manualUtcHours,
                currentBgTheme = bgTheme,
                sections = sectionsList,
                wallpapers = wallpapersList,
                adhanAudios = adhanAudiosList,
                tawbahStories = tawbahStoriesList,
                prophetStories = prophetStoriesList,
                islamicQAs = islamicQAsList,
                timeFormat = timeFormat,
                onUpdateTimeFormat = { appPreferences.setTimeFormat(it) },
                digitType = digitType,
                onUpdateDigitType = { appPreferences.setDigitType(it) },
                ongoingNotification = ongoingPrayerNotification,
                onToggleOngoingNotification = { appPreferences.setOngoingPrayerNotification(it) },
                onSendCenterNotification = triggerCenterNotification,
                onDetectLocationGps = onDetectGpsLocation,
                isGpsDetecting = isGpsDetecting,
                onOpenCitySelector = onOpenCitySelector,
                onSavePlaceLocation = { city ->
                    appPreferences.setAutoRegionCalcMethod(true)
                    appPreferences.setCity(city)
                    com.example.widget.PrayerAppWidgetProvider.updateAllWidgets(context)
                },
                onSelectCalculationMethod = { appPreferences.setCalculationMethod(it) },
                onSelectJuristicMethod = { appPreferences.setJuristicMethod(it) },
                onSetPrayerOffset = { type, off -> appPreferences.setPrayerOffset(type, off) },
                onRefreshWeather = {
                    scope.launch {
                        managers.weatherService.refreshWeather(selectedCity.latitude, selectedCity.longitude)
                    }
                },
                onToggleDarkMode = { appPreferences.setDarkMode(it) },
                onUpdateFridaySettings = { first, second, soundOnly ->
                    appPreferences.setFridaySettings(first, second, soundOnly)
                },
                onUpdateSalawatInterval = { appPreferences.setSalawatInterval(it) },
                onUpdatePrePrayerSettings = { enabled, mins ->
                    appPreferences.setPrePrayerBigMessage(enabled, mins)
                },
                onUpdateHijriSettings = { type, adj, mode ->
                    appPreferences.setHijriSettings(type, adj, mode)
                },
                onUpdateUtcSettings = { mode, hours ->
                    appPreferences.setUtcSettings(mode, hours)
                },
                onSelectBgTheme = { appPreferences.setAppBackgroundTheme(it) },
                onOpenCreatorStudio = { if (isDeveloperUnlocked) onNavigateSubScreen(SubScreen.CREATOR_STUDIO) },
                onOpenWidgetsStudio = { onNavigateSubScreen(SubScreen.WIDGETS_STUDIO) },
                onToggleSection = { id, enabled -> customContentManager.toggleSection(id, enabled) },
                onDeleteSection = { id -> customContentManager.deleteSection(id) },
                onAddSection = { title, sub -> customContentManager.addCustomSection(title, sub) },
                onResetSections = { customContentManager.resetSections() },
                onAddWallpaper = { name, desc, col, url -> customContentManager.addCustomWallpaper(name, desc, col, url) },
                onDeleteWallpaper = { id -> customContentManager.deleteWallpaper(id) },
                onResetWallpapers = { customContentManager.resetWallpapers() },
                onAddSound = { name, desc, url, cat -> customContentManager.addCustomSound(name, desc, url, cat) },
                onDeleteSound = { id -> customContentManager.deleteSound(id) },
                onResetSounds = { customContentManager.resetSounds() },
                onAddTawbahStory = { t, p, d, s, m -> customContentManager.addCustomTawbahStory(t, p, d, s, m) },
                onDeleteTawbahStory = { id -> customContentManager.deleteTawbahStory(id) },
                onResetTawbahStories = { customContentManager.resetTawbahStories() },
                onAddProphetStory = { n, t, v, m, l, s -> customContentManager.addCustomProphetStory(n, t, v, m, l, s) },
                onDeleteProphetStory = { id -> customContentManager.deleteProphetStory(id) },
                onResetProphetStories = { customContentManager.resetProphetStories() },
                onAddQA = { q, a, c, e -> customContentManager.addCustomQA(q, a, c, e) },
                onDeleteQA = { id -> customContentManager.deleteQA(id) },
                onResetQAs = { customContentManager.resetQAs() },
                onPlayTestAudio = { url, title -> audioPlayerManager.playAudio(url, title, "تجربة صوتية") },
                onOpenPrayerAdjustments = { onNavigateSubScreen(SubScreen.PRAYER_ADJUSTMENT) },
                onOpenAthkarDuas = { cat ->
                    onUpdateInitialAthkarCat(cat)
                    onNavigateSubScreen(SubScreen.ATHKAR_DUAS)
                },
                googleAccountEmail = googleAccountEmail,
                isGoogleSignedIn = isGoogleSignedIn,
                onUpdateGoogleAccount = { email, signedIn -> appPreferences.setGoogleAccount(email, signedIn) },
                isDeveloperUnlocked = isDeveloperUnlocked,
                onUnlockDeveloper = { email, ans -> appPreferences.checkAndUnlockDeveloper(email, ans) },
                onLockDeveloper = { appPreferences.lockDeveloper() },
                autoRegionCalcMethod = autoRegionCalcMethod,
                onToggleAutoRegionCalcMethod = { appPreferences.setAutoRegionCalcMethod(it) },
                quickStartEnabled = quickStartEnabled,
                onUpdateQuickStartEnabled = { appPreferences.setQuickStartEnabled(it) },
                postPrayerDelayMinutes = postPrayerDelayMinutes,
                onUpdatePostPrayerDelayMinutes = { appPreferences.setPostPrayerDelayMinutes(it) },
                salawatSoundType = salawatSoundType,
                onUpdateSalawatSoundType = { appPreferences.setSalawatSoundType(it) },
                onLogoutAccount = { appPreferences.logoutAccount() },
                activeColorPalette = activeColorPalette,
                savedColorPalettes = savedColorPalettes,
                onApplyColorPalette = { appPreferences.applyColorPalette(it) },
                onSaveCustomColorPalette = { palette, applyNow -> appPreferences.saveCustomColorPalette(palette, applyNow) },
                onDeleteCustomColorPalette = { appPreferences.deleteCustomColorPalette(it) },
                onResetColorPalettes = { appPreferences.resetColorPalettes() },
                weatherOnlineEnabled = weatherOnlineEnabled,
                onToggleWeatherOnline = { enabled ->
                    appPreferences.setWeatherOnlineEnabled(enabled)
                    scope.launch {
                        managers.weatherService.refreshWeather(selectedCity.latitude, selectedCity.longitude)
                    }
                },
                temperatureOffsetC = temperatureOffsetC,
                onUpdateTemperatureOffset = { offset ->
                    appPreferences.setTemperatureOffsetC(offset)
                    scope.launch {
                        managers.weatherService.refreshWeather(selectedCity.latitude, selectedCity.longitude)
                    }
                },
                adhanNotificationMode = adhanNotificationMode,
                onUpdateAdhanNotificationMode = { appPreferences.setAdhanNotificationMode(it) },
                onTestAdhanWindowMode = onTestAdhanWindowMode,
                onBack = { onNavigateTab(AppTab.HOME) },
                modifier = modifier
            )
        }
    }
}
