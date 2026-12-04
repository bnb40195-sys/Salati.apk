package com.example.ui.screens

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.SubScreen
import com.example.data.models.*
import com.example.data.services.WeatherInfo
import com.example.ui.screens.*
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun SubScreenDispatcher(
    currentSubScreen: SubScreen,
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
    initialStoriesTab: Int = 0,
    initialPillarsTab: Int = 0,
    initialAlertsTab: Int = 0,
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
    val smartVoiceManager = managers.smartVoiceManager

    when (currentSubScreen) {
        SubScreen.ADVANCED_SETTINGS -> {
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
                initialTab = 1,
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
                salawatSoundType = salawatSoundType,
                onUpdateSalawatSoundType = { appPreferences.setSalawatSoundType(it) },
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
                onBack = { onNavigateSubScreen(null) },
                modifier = modifier
            )
        }

        SubScreen.CREATOR_STUDIO -> {
            val developerEmail by appPreferences.developerEmail.collectAsStateWithLifecycle()
            val developerSecQuestion by appPreferences.developerSecurityQuestion.collectAsStateWithLifecycle()
            val developerSecAnswer by appPreferences.developerSecurityAnswer.collectAsStateWithLifecycle()
            val isDeveloperUnlocked by appPreferences.isDeveloperUnlocked.collectAsStateWithLifecycle()

            if (!isDeveloperUnlocked) {
                LaunchedEffect(Unit) { onNavigateSubScreen(null) }
                return
            }

            val tawbahStoriesList by customContentManager.tawbahStories.collectAsStateWithLifecycle()
            val prophetStoriesList by customContentManager.prophetStories.collectAsStateWithLifecycle()
            val sahabaStoriesList by customContentManager.sahabaStories.collectAsStateWithLifecycle()
            val quranStoriesList by customContentManager.quranStories.collectAsStateWithLifecycle()
            val adhanAudiosList by customContentManager.adhanAudios.collectAsStateWithLifecycle()
            val sectionsList by customContentManager.sections.collectAsStateWithLifecycle()
            val wallpapersList by customContentManager.wallpapers.collectAsStateWithLifecycle()
            val playbackState by audioPlayerManager.playbackState.collectAsStateWithLifecycle()
            val editableAppTexts by appPreferences.editableAppTexts.collectAsStateWithLifecycle()
            val salawatCustomText by appPreferences.salawatCustomText.collectAsStateWithLifecycle()
            val prePrayerDuaCustomText by appPreferences.prePrayerDuaCustomText.collectAsStateWithLifecycle()
            val morningAthkarCustomText by appPreferences.morningAthkarCustomText.collectAsStateWithLifecycle()
            val eveningAthkarCustomText by appPreferences.eveningAthkarCustomText.collectAsStateWithLifecycle()
            val postPrayerCustomText by appPreferences.postPrayerCustomText.collectAsStateWithLifecycle()
            val activeColorPalette by appPreferences.activeColorPalette.collectAsStateWithLifecycle()
            val savedColorPalettes by appPreferences.savedColorPalettes.collectAsStateWithLifecycle()
            val adhkarItemsList by customContentManager.adhkarItems.collectAsStateWithLifecycle()
            val prayerDefinitionsList by customContentManager.prayerDefinitions.collectAsStateWithLifecycle()
            val islamPillarsList by customContentManager.islamPillars.collectAsStateWithLifecycle()
            val imanPillarsList by customContentManager.imanPillars.collectAsStateWithLifecycle()
            val ruqyahItemsList by customContentManager.ruqyahItems.collectAsStateWithLifecycle()
            val qarisList by customContentManager.qaris.collectAsStateWithLifecycle()

            CreatorStudioScreen(
                developerEmail = developerEmail,
                securityQuestion = developerSecQuestion,
                securityAnswer = developerSecAnswer,
                isUnlocked = isDeveloperUnlocked,
                customStories = emptyList(),
                prophetsList = prophetStoriesList,
                tawbahStoriesList = tawbahStoriesList,
                sahabaStoriesList = sahabaStoriesList,
                quranStoriesList = quranStoriesList,
                adhanAudiosList = adhanAudiosList,
                sectionsList = sectionsList,
                wallpapersList = wallpapersList,
                onUnlockCreator = { inputEmail, inputAnswer ->
                    appPreferences.checkAndUnlockDeveloper(inputEmail, inputAnswer)
                },
                onChangeDeveloperEmail = { appPreferences.setDeveloperEmail(it) },
                onAddCustomStory = { title, person, details ->
                    customContentManager.addCustomTawbahStory(title, person, details, "مضافة من صانع التطبيق", "العبرة والرجوع إلى الله")
                },
                onUpdateTawbahStory = { id, title, person, details, source, moral ->
                    customContentManager.updateTawbahStory(id, title, person, details, source, moral)
                },
                onDeleteCustomStory = { id ->
                    customContentManager.deleteTawbahStory(id)
                },
                onAddProphetStory = { name, title, verses, miracles, lessons, story ->
                    customContentManager.addCustomProphetStory(name, title, verses, miracles, lessons, story)
                },
                onUpdateProphetStory = { id, name, title, summary, fullStory, miracles, lessons ->
                    customContentManager.updateProphetStory(id, name, title, summary, fullStory, miracles, lessons)
                },
                onDeleteProphetStory = { id ->
                    customContentManager.deleteProphetStory(id)
                },
                onAddSahabaStory = { title, category, summary, fullStory, lessons, source ->
                    customContentManager.addCustomSahabaStory(title, category, summary, fullStory, lessons, source)
                },
                onUpdateSahabaStory = { id, title, category, summary, fullStory, lessons, source ->
                    customContentManager.updateSahabaStory(id, title, category, summary, fullStory, lessons, source)
                },
                onDeleteSahabaStory = { id ->
                    customContentManager.deleteSahabaStory(id)
                },
                onAddQuranStory = { title, category, summary, fullStory, lessons, source ->
                    customContentManager.addCustomQuranStory(title, category, summary, fullStory, lessons, source)
                },
                onUpdateQuranStory = { id, title, category, summary, fullStory, lessons, source ->
                    customContentManager.updateQuranStory(id, title, category, summary, fullStory, lessons, source)
                },
                onDeleteQuranStory = { id ->
                    customContentManager.deleteQuranStory(id)
                },
                onAddSound = { name, desc, url, cat ->
                    customContentManager.addCustomSound(name, desc, url, cat)
                },
                onDeleteSound = { id ->
                    customContentManager.deleteSound(id)
                },
                onToggleSection = { id, enabled ->
                    customContentManager.toggleSection(id, enabled)
                },
                onUpdateSection = { id, title, sub ->
                    customContentManager.updateSection(id, title, sub)
                },
                onDeleteSection = { id ->
                    customContentManager.deleteSection(id)
                },
                onAddSection = { title, sub ->
                    customContentManager.addCustomSection(title, sub)
                },
                onResetSections = {
                    customContentManager.resetSections()
                },
                onDeleteWallpaper = { id ->
                    customContentManager.deleteWallpaper(id)
                },
                onAddWallpaper = { name, desc, col, url ->
                    customContentManager.addCustomWallpaper(name, desc, col, url)
                },
                onResetWallpapers = {
                    customContentManager.resetWallpapers()
                },
                onPlayAudio = { url, name ->
                    if (playbackState.isPlaying) {
                        audioPlayerManager.stopAudio()
                    } else {
                        audioPlayerManager.playAudio(url, name, "استماع للتسجيل")
                    }
                },
                editableAppTexts = editableAppTexts,
                onUpdateEditableTexts = { appPreferences.updateEditableAppTexts(it) },
                onResetEditableTexts = { appPreferences.resetEditableAppTexts() },
                salawatText = salawatCustomText,
                onSaveSalawatText = { appPreferences.setSalawatCustomText(it) },
                prePrayerDuaText = prePrayerDuaCustomText,
                onSavePrePrayerDuaText = { appPreferences.setPrePrayerDuaCustomText(it) },
                morningAthkarText = morningAthkarCustomText,
                onSaveMorningAthkarText = { appPreferences.setMorningAthkarCustomText(it) },
                eveningAthkarText = eveningAthkarCustomText,
                onSaveEveningAthkarText = { appPreferences.setEveningAthkarCustomText(it) },
                postPrayerText = postPrayerCustomText,
                onSavePostPrayerText = { appPreferences.setPostPrayerCustomText(it) },
                activeColorPalette = activeColorPalette,
                savedColorPalettes = savedColorPalettes,
                onApplyColorPalette = { appPreferences.applyColorPalette(it) },
                onSaveCustomColorPalette = { palette, applyNow -> appPreferences.saveCustomColorPalette(palette, applyNow) },
                onDeleteCustomColorPalette = { appPreferences.deleteCustomColorPalette(it) },
                onResetColorPalettes = { appPreferences.resetColorPalettes() },
                onAddSectionWithRoute = { title, sub, route ->
                    customContentManager.addCustomSection(title, sub, route)
                },
                onUpdateSectionFull = { id, title, sub, route ->
                    customContentManager.updateSection(id, title, sub, route)
                },
                onMoveSection = { id, moveUp ->
                    customContentManager.moveSection(id, moveUp)
                },
                onOpenWidgetsStudio = { onNavigateSubScreen(SubScreen.WIDGETS_STUDIO) },
                customContentManager = customContentManager,
                adhkarItemsList = adhkarItemsList,
                prayerDefinitionsList = prayerDefinitionsList,
                islamPillarsList = islamPillarsList,
                imanPillarsList = imanPillarsList,
                ruqyahItemsList = ruqyahItemsList,
                qarisList = qarisList,
                onPlayQariSample = { qari ->
                    if (playbackState.isPlaying) {
                        audioPlayerManager.stopAudio()
                    } else {
                        scope.launch {
                            val localFile = managers.offlineAudioCacheManager.getLocalSurahFile(qari.id, 1)
                            val fatihah = repository.getSurahs().firstOrNull()
                            if (localFile != null) {
                                audioPlayerManager.playAudio(localFile.absolutePath, "سورة الفاتحة", "${qari.nameAr} • بدون نت ✓")
                            } else if (!managers.weatherService.isNetworkAvailable() && fatihah != null) {
                                val ayahs = repository.getSurahAyahs(1)
                                audioPlayerManager.playOfflineSurahRecitation(fatihah, qari, ayahs)
                            } else {
                                val url = repository.resolveQariSurahAudioUrl(qari, 1)
                                audioPlayerManager.playAudio(url, "سورة الفاتحة", qari.nameAr) {
                                    if (fatihah != null) {
                                        scope.launch {
                                            audioPlayerManager.playOfflineSurahRecitation(fatihah, qari, repository.getSurahAyahs(1))
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                onBack = { onNavigateSubScreen(null) },
                modifier = modifier
            )
        }

        SubScreen.UNIFIED_ADHAN_REMINDER -> {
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
            val fajrAdhanSound by appPreferences.fajrAdhanSound.collectAsStateWithLifecycle()
            val dhuhrAdhanSound by appPreferences.dhuhrAdhanSound.collectAsStateWithLifecycle()
            val asrAdhanSound by appPreferences.asrAdhanSound.collectAsStateWithLifecycle()
            val maghribAdhanSound by appPreferences.maghribAdhanSound.collectAsStateWithLifecycle()
            val ishaAdhanSound by appPreferences.ishaAdhanSound.collectAsStateWithLifecycle()
            val morningAthkarSoundEnabled by appPreferences.morningAthkarSoundEnabled.collectAsStateWithLifecycle()
            val eveningAthkarSoundEnabled by appPreferences.eveningAthkarSoundEnabled.collectAsStateWithLifecycle()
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
                fajrAdhanSound = fajrAdhanSound,
                dhuhrAdhanSound = dhuhrAdhanSound,
                asrAdhanSound = asrAdhanSound,
                maghribAdhanSound = maghribAdhanSound,
                ishaAdhanSound = ishaAdhanSound,
                onUpdatePrayerAdhanSound = { type, sId -> appPreferences.setPrayerAdhanSound(type, sId) },
                morningAthkarSoundEnabled = morningAthkarSoundEnabled,
                onToggleMorningAthkarSound = { appPreferences.setMorningAthkarSoundEnabled(it) },
                eveningAthkarSoundEnabled = eveningAthkarSoundEnabled,
                onToggleEveningAthkarSound = { appPreferences.setEveningAthkarSoundEnabled(it) },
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
                onBack = { onNavigateSubScreen(null) },
                modifier = modifier
            )
        }

        SubScreen.UNIFIED_QURAN_SUNNAH -> {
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
            val currentQari = remember(managedQaris, activeRiwayahQaris, selectedQariId) {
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
                onBack = { onNavigateSubScreen(null) },
                onSearchAyahs = { query -> repository.searchAyahsAcrossQuran(query) },
                modifier = modifier
            )
        }

        SubScreen.SUNNAH_HADITH -> {
            val isSmartSpeaking by smartVoiceManager.isSpeaking.collectAsStateWithLifecycle()
            SunnahScreen(
                hadiths = repository.getSunnahHadiths(),
                onSpeakHadith = { smartVoiceManager.speakDhikr(it) },
                onStopSpeaking = { smartVoiceManager.stop() },
                isSpeaking = isSmartSpeaking,
                onBack = { onNavigateSubScreen(null) },
                modifier = modifier
            )
        }

        SubScreen.MONTHLY_CALENDAR -> {
            val calcMethod by appPreferences.calculationMethod.collectAsStateWithLifecycle()
            val juristicMethod by appPreferences.juristicMethod.collectAsStateWithLifecycle()
            val prayerOffsets by appPreferences.prayerOffsets.collectAsStateWithLifecycle()
            val digitType by appPreferences.digitType.collectAsStateWithLifecycle()
            val cal = java.util.Calendar.getInstance()
            val monthTimes = remember(selectedCity, calcMethod, juristicMethod, prayerOffsets) {
                com.example.data.services.MonthlyPrayerCalculator.generateMonthPrayerTimes(
                    city = selectedCity,
                    year = cal.get(java.util.Calendar.YEAR),
                    month = cal.get(java.util.Calendar.MONTH) + 1,
                    method = calcMethod,
                    juristic = juristicMethod,
                    offsets = prayerOffsets
                )
            }
            MonthlyCalendarScreen(
                selectedCity = selectedCity,
                monthPrayerTimes = monthTimes,
                hijriEvents = repository.getHijriEvents(),
                digitType = digitType,
                onBack = { onNavigateSubScreen(null) },
                onOpenDrawer = onOpenDrawer,
                modifier = modifier
            )
        }

        SubScreen.WIDGETS_STUDIO -> {
            val widgetConfig by appPreferences.widgetConfig.collectAsStateWithLifecycle()
            val widgetConfigsMap by appPreferences.widgetConfigsMap.collectAsStateWithLifecycle()

            WidgetsPreviewScreen(
                selectedCity = selectedCity,
                prayerTimes = prayerTimes,
                hijriDate = hijriDate,
                initialConfig = widgetConfig,
                configsMap = widgetConfigsMap,
                temperatureDisplay = "${weatherInfo.temperatureC.toInt()}°C",
                onSaveFullConfig = { appPreferences.saveFullWidgetConfig(it) },
                onResetConfig = { appPreferences.resetWidgetConfig() },
                onSaveConfigForSlot = { slot, cfg -> appPreferences.saveWidgetConfigForSlot(slot, cfg) },
                onResetConfigForSlot = { slot -> appPreferences.resetWidgetConfigForSlot(slot) },
                onBack = { onNavigateSubScreen(null) },
                modifier = modifier
            )
        }

        SubScreen.PRAYER_ADJUSTMENT -> {
            val prayerOffsets by appPreferences.prayerOffsets.collectAsStateWithLifecycle()
            val salawatInterval by appPreferences.salawatIntervalMinutes.collectAsStateWithLifecycle()
            val salawatSoundType by appPreferences.salawatSoundType.collectAsStateWithLifecycle()
            val prePrayerMinsBefore by appPreferences.prePrayerMinutesBefore.collectAsStateWithLifecycle()
            val prePrayerSoundType by appPreferences.prePrayerSoundType.collectAsStateWithLifecycle()
            val prePrayerBigMsg by appPreferences.prePrayerBigMessage.collectAsStateWithLifecycle()

            PrayerAdjustmentScreen(
                selectedCity = selectedCity,
                prayerTimes = prayerTimes,
                prayerOffsets = prayerOffsets,
                salawatIntervalMinutes = salawatInterval,
                salawatSoundType = salawatSoundType,
                prePrayerMinutesBefore = prePrayerMinsBefore,
                prePrayerSoundType = prePrayerSoundType,
                prePrayerBigMessage = prePrayerBigMsg,
                onSetOffset = { type, off -> appPreferences.setPrayerOffset(type, off) },
                onResetOffsets = {
                    PrayerType.values().forEach { appPreferences.setPrayerOffset(it, 0) }
                },
                onUpdateSalawatInterval = { appPreferences.setSalawatInterval(it) },
                onUpdateSalawatSoundType = { appPreferences.setSalawatSoundType(it) },
                onUpdatePrePrayerSettings = { en, mins, sound ->
                    appPreferences.setPrePrayerSettings(en, mins, "إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا ۝ صدق الله العظيم")
                    appPreferences.setPrePrayerSoundType(sound)
                },
                onPlayPrePrayerTest = { smartVoiceManager.playPrePrayerReminder(it) },
                onPlaySalawatTest = { smartVoiceManager.playSalawatReminder(it) },
                onOpenPostPrayerAthkar = {
                    onUpdateInitialAthkarCat("post_prayer")
                    onNavigateSubScreen(SubScreen.ATHKAR_DUAS)
                },
                onBack = { onNavigateSubScreen(null) },
                modifier = modifier
            )
        }

        SubScreen.ATHKAR_DUAS -> {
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
                onBack = { onNavigateSubScreen(null) },
                appPreferences = appPreferences,
                readerController = managers.backgroundReaderController,
                modifier = modifier
            )
        }

        SubScreen.UNIFIED_INVENTIONS_BATTLES -> {
            UnifiedInventionsBattlesScreen(
                battles = repository.getBattles(),
                majorConquests = repository.getMajorConquests(),
                majorSaraya = repository.getMajorSaraya(),
                inventions = repository.getInventions(),
                onBack = { onNavigateSubScreen(null) },
                modifier = modifier
            )
        }

        SubScreen.UNIFIED_PROPHETS_TAWBAH -> {
            val prophetStoriesList by customContentManager.prophetStories.collectAsStateWithLifecycle()
            val tawbahStoriesList by customContentManager.tawbahStories.collectAsStateWithLifecycle()
            val sahabaStoriesList by customContentManager.sahabaStories.collectAsStateWithLifecycle()
            val quranStoriesList by customContentManager.quranStories.collectAsStateWithLifecycle()
            val digitType by appPreferences.digitType.collectAsStateWithLifecycle()

            UnifiedProphetsTawbahScreen(
                prophets = prophetStoriesList,
                tawbahStories = tawbahStoriesList,
                sahabaStories = sahabaStoriesList,
                quranStories = quranStoriesList,
                initialTab = initialStoriesTab,
                digitType = digitType,
                onBack = { onNavigateSubScreen(null) },
                onOpenDrawer = onOpenDrawer,
                onOpenCreatorStudio = { if (appPreferences.isDeveloperUnlocked.value) onNavigateSubScreen(SubScreen.CREATOR_STUDIO) },
                onSpeakText = { smartVoiceManager.speakDhikr(it) },
                onStopSpeaking = { smartVoiceManager.stop() },
                onAddProphetStory = { name, title, verses, miracles, lessons, story ->
                    customContentManager.addCustomProphetStory(name, title, verses, miracles, lessons, story)
                },
                onDeleteProphetStory = { id ->
                    customContentManager.deleteProphetStory(id)
                },
                onAddTawbahStory = { title, person, details, source, moral ->
                    customContentManager.addCustomTawbahStory(title, person, details, source, moral)
                },
                onDeleteTawbahStory = { id ->
                    customContentManager.deleteTawbahStory(id)
                },
                appPreferences = appPreferences,
                readerController = managers.backgroundReaderController,
                modifier = modifier
            )
        }

        SubScreen.ALERTS_AND_REMINDERS, SubScreen.DAILY_INSPIRATION -> {
            val postPrayerDelayMinutes by appPreferences.postPrayerDelayMinutes.collectAsStateWithLifecycle()
            val digitType by appPreferences.digitType.collectAsStateWithLifecycle()
            val ayahEnabled by appPreferences.dailyAyahReminderEnabled.collectAsStateWithLifecycle()
            val quoteEnabled by appPreferences.dailyQuoteReminderEnabled.collectAsStateWithLifecycle()
            val wisdomEnabled by appPreferences.dailyWisdomReminderEnabled.collectAsStateWithLifecycle()
            val hadithEnabled by appPreferences.dailyHadithReminderEnabled.collectAsStateWithLifecycle()
            val notifTime by appPreferences.dailyInspirationTime.collectAsStateWithLifecycle()
            val ayahTime by appPreferences.dailyAyahTime.collectAsStateWithLifecycle()
            val quoteTime by appPreferences.dailyQuoteTime.collectAsStateWithLifecycle()
            val wisdomTime by appPreferences.dailyWisdomTime.collectAsStateWithLifecycle()
            val hadithTime by appPreferences.dailyHadithTime.collectAsStateWithLifecycle()
            val specialOccasions by appPreferences.specialOccasions.collectAsStateWithLifecycle()
            val adhanAudiosList by customContentManager.adhanAudios.collectAsStateWithLifecycle()

            val playAlertSound: (String) -> Unit = { soundId ->
                when {
                    soundId.startsWith("adhan_reminder_") -> smartVoiceManager.playAdhanReminderSound(soundId)
                    soundId in setOf(
                        "tts_calm",
                        "tts_reverent",
                        "voice_haram_makkah",
                        "voice_madinah_nabawi",
                        "chime_gentle",
                        "chime_madinah"
                    ) -> smartVoiceManager.playSalawatReminder(soundId)
                    else -> {
                        val customAudio = adhanAudiosList.find { it.id == soundId }
                        if (customAudio != null && customAudio.audioUrl.isNotBlank()) {
                            audioPlayerManager.playAudio(
                                url = customAudio.audioUrl,
                                title = customAudio.nameAr,
                                subtitle = "تنبيه صوتي"
                            ) {
                                smartVoiceManager.playAdhanReminderSound("adhan_reminder_takbeer")
                            }
                        } else {
                            smartVoiceManager.playAdhanReminderSound("adhan_reminder_takbeer")
                        }
                    }
                }
            }

            AlertsAndRemindersScreen(
                onBack = { onNavigateSubScreen(null) },
                onOpenDrawer = onOpenDrawer,
                postPrayerDelayMinutes = postPrayerDelayMinutes,
                onUpdatePostPrayerDelay = { appPreferences.setPostPrayerDelayMinutes(it) },
                onSendCenterNotification = triggerCenterNotification,
                onPlayTestSound = playAlertSound,
                digitType = digitType,
                initialTab = if (currentSubScreen == SubScreen.DAILY_INSPIRATION) 1 else initialAlertsTab,
                ayahEnabled = ayahEnabled,
                quoteEnabled = quoteEnabled,
                wisdomEnabled = wisdomEnabled,
                hadithEnabled = hadithEnabled,
                dailyNotificationTime = notifTime,
                ayahTime = ayahTime,
                quoteTime = quoteTime,
                wisdomTime = wisdomTime,
                hadithTime = hadithTime,
                onToggleDailyTypeNotification = { type, enabled ->
                    when (type) {
                        com.example.data.local.DailyInspirationType.AYAH ->
                            appPreferences.setDailyInspirationSettings(ayahEnabled = enabled)
                        com.example.data.local.DailyInspirationType.QUOTE ->
                            appPreferences.setDailyInspirationSettings(quoteEnabled = enabled)
                        com.example.data.local.DailyInspirationType.WISDOM ->
                            appPreferences.setDailyInspirationSettings(wisdomEnabled = enabled)
                        com.example.data.local.DailyInspirationType.HADITH ->
                            appPreferences.setDailyInspirationSettings(hadithEnabled = enabled)
                    }
                },
                onUpdateDailyNotificationTime = { time ->
                    appPreferences.setDailyInspirationSettings(time = time)
                },
                onUpdateDailyTypeTime = { type, time ->
                    appPreferences.setDailyInspirationTypeTime(type.id, time)
                },
                onSendDailyTestNotification = { type ->
                    val item = com.example.data.local.DailyInspirationDataset.getTodayItem(type)
                    managers.prayerNotificationManager.showDailyInspirationNotification(
                        notificationId = 2000 + type.ordinal,
                        title = "${type.titleAr}: ${item.titleAr}",
                        body = com.example.data.services.DigitFormatter.format(
                            "${item.textAr}\n— ${item.referenceAr}",
                            digitType
                        )
                    )
                },
                onSpeakDailyText = { smartVoiceManager.speakDhikr(it) },
                onStopDailySpeaking = { smartVoiceManager.stop() },
                specialOccasions = specialOccasions,
                adhanAudiosList = adhanAudiosList,
                onUpsertSpecialOccasion = { appPreferences.alertsStore.upsertSpecialOccasion(it) },
                onDeleteSpecialOccasion = { appPreferences.alertsStore.deleteSpecialOccasion(it) },
                onResetSpecialOccasions = { appPreferences.alertsStore.resetSpecialOccasions() },
                modifier = modifier
            )
        }

        SubScreen.UNIFIED_QUESTIONS -> {
            UnifiedQuestionsScreen(
                religiousQAs = repository.getQAs(),
                generalQAs = repository.getGeneralQAs(),
                onBack = { onNavigateSubScreen(null) },
                modifier = modifier
            )
        }

        SubScreen.HAJJ_UMRAH -> {
            val digitType by appPreferences.digitType.collectAsStateWithLifecycle()
            val hajjReadSteps by appPreferences.hajjReadSteps.collectAsStateWithLifecycle()
            val umrahReadSteps by appPreferences.umrahReadSteps.collectAsStateWithLifecycle()
            val lastHajjStep by appPreferences.lastHajjStep.collectAsStateWithLifecycle()
            val lastUmrahStep by appPreferences.lastUmrahStep.collectAsStateWithLifecycle()
            val lastGuideType by appPreferences.lastGuideType.collectAsStateWithLifecycle()
            val adhkarList by customContentManager.adhkarItems.collectAsStateWithLifecycle()

            AthkarDuasScreen(
                adhkarList = adhkarList,
                initialCategory = "hajj_umrah",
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
                onBack = { onNavigateSubScreen(null) },
                appPreferences = appPreferences,
                readerController = managers.backgroundReaderController,
                modifier = modifier
            )
        }

        SubScreen.WORLD_PRAYER_TIMES -> {
            val timeFormat by appPreferences.timeFormat.collectAsStateWithLifecycle()
            val digitType by appPreferences.digitType.collectAsStateWithLifecycle()

            WorldPrayerTimesScreen(
                selectedCity = selectedCity,
                timeFormat = timeFormat,
                digitType = digitType,
                weatherService = managers.weatherService,
                onSelectCountryAsCity = {},
                onBack = { onNavigateSubScreen(null) },
                modifier = modifier
            )
        }

        SubScreen.PILLARS_AND_PRAYERS -> {
            val digitType by appPreferences.digitType.collectAsStateWithLifecycle()
            val islamPillarsList by customContentManager.islamPillars.collectAsStateWithLifecycle()
            val imanPillarsList by customContentManager.imanPillars.collectAsStateWithLifecycle()
            val prayerDefinitionsList by customContentManager.prayerDefinitions.collectAsStateWithLifecycle()
            val ruqyahItemsList by customContentManager.ruqyahItems.collectAsStateWithLifecycle()

            PillarsAndPrayersScreen(
                initialTab = initialPillarsTab,
                digitType = digitType,
                islamPillars = islamPillarsList,
                imanPillars = imanPillarsList,
                prayerDefinitions = prayerDefinitionsList,
                ruqyahItems = ruqyahItemsList,
                onSpeakText = { smartVoiceManager.speakDhikr(it) },
                onStopSpeaking = { smartVoiceManager.stop() },
                onOpenDrawer = onOpenDrawer,
                onBack = { onNavigateSubScreen(null) },
                appPreferences = appPreferences,
                readerController = managers.backgroundReaderController,
                modifier = modifier
            )
        }
    }
}
