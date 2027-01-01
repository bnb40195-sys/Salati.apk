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
    onOpenAthkarCategoryDirectly: (String) -> Unit = { cat ->
        onUpdateInitialAthkarCat(cat)
    },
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
            val isAthkarAlertPlaying by smartVoiceManager.isAthkarAlertPlaying.collectAsStateWithLifecycle()
            val homeHeroBannerType by appPreferences.homeHeroBannerType.collectAsStateWithLifecycle()
            val homeHeroCustomPath by appPreferences.homeHeroCustomPath.collectAsStateWithLifecycle()
            val fridayFirstAdhan by appPreferences.fridayFirstAdhan.collectAsStateWithLifecycle()
            val fridayFirstTimeMode by appPreferences.fridayFirstTimeMode.collectAsStateWithLifecycle()
            val fridayFirstMinutesAfterDhuhr by appPreferences.fridayFirstAdhanMinutesAfterDhuhr.collectAsStateWithLifecycle()
            val fridayFirstAdhanTime by appPreferences.fridayFirstAdhanTime.collectAsStateWithLifecycle()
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
                            onFallback = { smartVoiceManager.playAdhanReminderSound("raw_adhan_complete") }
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
                onPlaySalawatVoice = {
                    val customUrl = adhanAudiosList.find { it.id == salawatSoundType }?.audioUrl?.takeIf { salawatSoundType.startsWith("custom_snd_") }
                    smartVoiceManager.playSalawatReminder(salawatSoundType, customUrl)
                },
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
                isAthkarAlertPlaying = isAthkarAlertPlaying,
                onStopAdhanReminder = {
                    smartVoiceManager.stopAdhanReminderSound()
                    smartVoiceManager.stopAthkarAlertSound()
                    audioPlayerManager.stopAudio()
                    managers.prayerNotificationManager.cancelAdhanReminderNotification()
                    managers.prayerNotificationManager.cancelAthkarNotification(com.example.data.services.PrayerNotificationManager.NOTIFICATION_ID_WAKEUP_ATHKAR)
                    managers.prayerNotificationManager.cancelAthkarNotification(com.example.data.services.PrayerNotificationManager.NOTIFICATION_ID_SLEEP_ATHKAR)
                },
                homeHeroBannerType = homeHeroBannerType,
                homeHeroCustomPath = homeHeroCustomPath,
                fridayFirstAdhanEnabled = fridayFirstAdhan,
                fridayFirstTimeMode = fridayFirstTimeMode,
                fridayFirstMinutesAfterDhuhr = fridayFirstMinutesAfterDhuhr,
                fridayFirstAdhanTime = fridayFirstAdhanTime,
                modifier = modifier
            )
        }

        AppTab.ADHAN -> MainAdhanTab(
            managers = managers,
            prayerTimes = prayerTimes,
            triggerCenterNotification = triggerCenterNotification,
            onNavigateTab = onNavigateTab,
            onNavigateSubScreen = onNavigateSubScreen,
            onOpenAthkarCategory = onOpenAthkarCategoryDirectly,
            onOpenDrawer = onOpenDrawer,
            onTestAdhanWindowMode = onTestAdhanWindowMode,
            modifier = modifier
        )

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
                onStartCompass = {
                    compassSensorManager.startListening()
                    if (com.example.data.services.LocationHelper.hasLocationPermission(context) &&
                        com.example.data.services.LocationHelper.isLocationServiceEnabled(context) &&
                        appPreferences.autoGpsLocation.value &&
                        !isGpsDetecting
                    ) {
                        onDetectGpsLocation()
                    }
                },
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
            val managedHadiths by customContentManager.sunnahHadiths.collectAsStateWithLifecycle()

            val activeRiwayahQaris = remember(selectedRiwayahId, managedQaris) {
                val filtered = managedQaris.filter { q ->
                    q.riwayahId.equals(selectedRiwayahId, ignoreCase = true) ||
                        q.riwayahId.equals("all", ignoreCase = true)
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
                                subtitle = "${qari.nameAr} • بدون نت ✓",
                                surahNumber = surah.number,
                                qariId = qari.id,
                                qari = qari
                            )
                        } else {
                            val audioUrl = repository.resolveQariSurahAudioUrl(qari, surah.number)
                            val fallbackUrls = com.example.data.local.QuranRiwayahsDataset.getFallbackSurahUrls(qari, surah.number)
                            val everyAyahBase = com.example.data.local.QuranRiwayahsDataset.getEveryAyahBaseUrl(qari.id)
                            audioPlayerManager.playAudio(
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
                                    audioPlayerManager.reportOfflineSurahUnavailable(surah, qari)
                                }
                            )
                        }
                    }
                },
                onTogglePlayPause = { audioPlayerManager.togglePlayPause() },
                onStopAudio = { audioPlayerManager.stopAudio() },
                onCycleAudioSpeed = { audioPlayerManager.cycleSpeed() },
                onToggleAudioLoop = { audioPlayerManager.toggleLoop() },
                onSeekAudioTo = { audioPlayerManager.seekTo(it) },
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
                hadiths = managedHadiths,
                onSpeakHadith = { smartVoiceManager.speakWithVoice(it, appPreferences.readerVoiceId.value) },
                onStopSpeaking = { smartVoiceManager.stop() },
                isSpeaking = isSmartSpeaking,
                allQaris = managedQaris,
                onOpenDrawer = onOpenDrawer,
                onBack = null,
                onSearchAyahs = { query -> repository.searchAyahsAcrossQuran(query) },
                appPreferences = appPreferences,
                readerController = managers.backgroundReaderController,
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
                onSpeakDhikr = { smartVoiceManager.speakWithVoice(it, appPreferences.readerVoiceId.value) },
                onStopSpeaking = { smartVoiceManager.stop() },
                onBack = { onNavigateTab(AppTab.HOME) },
                appPreferences = appPreferences,
                readerController = managers.backgroundReaderController,
                smartVoiceManager = smartVoiceManager,
                audioPlayerManager = managers.audioPlayerManager,
                modifier = modifier
            )
        }

        AppTab.SETTINGS -> MainSettingsTab(
            managers = managers,
            selectedCity = selectedCity,
            weatherInfo = weatherInfo,
            isDarkTheme = isDarkTheme,
            isGpsDetecting = isGpsDetecting,
            settingsInitialTab = settingsInitialTab,
            onDetectGpsLocation = onDetectGpsLocation,
            triggerCenterNotification = triggerCenterNotification,
            onUpdateInitialAthkarCat = onUpdateInitialAthkarCat,
            onNavigateTab = onNavigateTab,
            onNavigateSubScreen = onNavigateSubScreen,
            onOpenCitySelector = onOpenCitySelector,
            onTestAdhanWindowMode = onTestAdhanWindowMode,
            modifier = modifier
        )
    }
}
