package com.example.ui.screens

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.SubScreen
import com.example.data.local.AlertSoundsCatalog
import com.example.data.local.DailyInspirationDataset
import com.example.data.local.DailyInspirationType
import com.example.data.models.AppManagers
import com.example.data.models.CityLocation
import com.example.data.models.DayPrayerTimes
import com.example.data.models.HijriDate
import com.example.data.models.PrayerType
import com.example.data.services.DigitFormatter
import com.example.data.services.PrayerNotificationManager
import com.example.data.services.ReminderDeepLink
import com.example.data.services.WeatherInfo
import kotlinx.coroutines.launch

@Composable
internal fun DispatchAdvancedSettingsScreen(
    managers: AppManagers,
    selectedCity: CityLocation,
    weatherInfo: WeatherInfo,
    isDarkTheme: Boolean,
    isGpsDetecting: Boolean,
    onDetectGpsLocation: () -> Unit,
    triggerCenterNotification: () -> Unit,
    onUpdateInitialAthkarCat: (String) -> Unit,
    onNavigateSubScreen: (SubScreen?) -> Unit,
    onOpenCitySelector: () -> Unit,
    onTestAdhanWindowMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appPreferences = managers.appPreferences
    val customContentManager = managers.customContentManager
    val audioPlayerManager = managers.audioPlayerManager
    val smartVoiceManager = managers.smartVoiceManager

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
    val quranFontSize by appPreferences.quranFontSize.collectAsStateWithLifecycle()
    val readerFontId by appPreferences.readerFontFamily.collectAsStateWithLifecycle()
    val homeHeroBannerType by appPreferences.homeHeroBannerType.collectAsStateWithLifecycle()
    val homeHeroCustomPath by appPreferences.homeHeroCustomPath.collectAsStateWithLifecycle()

    SettingsScreen(
        selectedCity = selectedCity,
        quranFontSize = quranFontSize,
        onUpdateQuranFontSize = { appPreferences.setQuranFontSize(it) },
        readerFontId = readerFontId,
        onSelectReaderFontId = { appPreferences.setReaderFontFamily(it) },
        homeHeroBannerType = homeHeroBannerType,
        homeHeroCustomPath = homeHeroCustomPath,
        onSelectHomeHeroBannerType = { appPreferences.setHomeHeroBannerType(it) },
        onSetHomeHeroCustomPath = { appPreferences.setHomeHeroCustomPath(it) },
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
        onUpdateTimeFormat = {
            appPreferences.setTimeFormat(it)
            com.example.widget.PrayerAppWidgetProvider.updateAllWidgets(context)
        },
        digitType = digitType,
        onUpdateDigitType = {
            appPreferences.setDigitType(it)
            com.example.widget.PrayerAppWidgetProvider.updateAllWidgets(context)
        },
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
        onSelectCalculationMethod = {
            appPreferences.setCalculationMethod(it)
            com.example.widget.PrayerAppWidgetProvider.updateAllWidgets(context)
        },
        onSelectJuristicMethod = {
            appPreferences.setJuristicMethod(it)
            com.example.widget.PrayerAppWidgetProvider.updateAllWidgets(context)
        },
        onSetPrayerOffset = { type, off ->
            appPreferences.setPrayerOffset(type, off)
            com.example.widget.PrayerAppWidgetProvider.updateAllWidgets(context)
        },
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
            com.example.widget.PrayerAppWidgetProvider.updateAllWidgets(context)
        },
        onUpdateUtcSettings = { mode, hours ->
            appPreferences.setUtcSettings(mode, hours)
            com.example.widget.PrayerAppWidgetProvider.updateAllWidgets(context)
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
        onUpdateSound = { id, name, desc, url, cat -> customContentManager.updateSound(id, name, desc, url, cat) },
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
        onPlayTestAudio = { url, title ->
            if (url.startsWith("raw_") || url == "vibrate_only" || adhanAudiosList.any { it.id == url }) {
                val customUrl = adhanAudiosList.find { it.id == url }?.audioUrl?.takeIf {
                    url.startsWith("custom_snd_") || !it.startsWith("android.resource://")
                }
                smartVoiceManager.playSalawatReminder(url, customUrl)
            } else {
                audioPlayerManager.playAudio(url, title, "تجربة صوتية")
            }
        },
        onStopTestAudio = {
            smartVoiceManager.stop()
            audioPlayerManager.stopAudio()
        },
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

@Composable
internal fun DispatchCreatorStudioScreen(
    managers: AppManagers,
    onNavigateSubScreen: (SubScreen?) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val appPreferences = managers.appPreferences
    val repository = managers.repository
    val customContentManager = managers.customContentManager
    val audioPlayerManager = managers.audioPlayerManager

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
    val creatorRemindersList by customContentManager.creatorReminders.collectAsStateWithLifecycle()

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
        onDeleteCustomStory = { id -> customContentManager.deleteTawbahStory(id) },
        onAddProphetStory = { name, title, verses, miracles, lessons, story ->
            customContentManager.addCustomProphetStory(name, title, verses, miracles, lessons, story)
        },
        onUpdateProphetStory = { id, name, title, summary, fullStory, miracles, lessons ->
            customContentManager.updateProphetStory(id, name, title, summary, fullStory, miracles, lessons)
        },
        onDeleteProphetStory = { id -> customContentManager.deleteProphetStory(id) },
        onAddSahabaStory = { title, category, summary, fullStory, lessons, source ->
            customContentManager.addCustomSahabaStory(title, category, summary, fullStory, lessons, source)
        },
        onUpdateSahabaStory = { id, title, category, summary, fullStory, lessons, source ->
            customContentManager.updateSahabaStory(id, title, category, summary, fullStory, lessons, source)
        },
        onDeleteSahabaStory = { id -> customContentManager.deleteSahabaStory(id) },
        onAddQuranStory = { title, category, summary, fullStory, lessons, source ->
            customContentManager.addCustomQuranStory(title, category, summary, fullStory, lessons, source)
        },
        onUpdateQuranStory = { id, title, category, summary, fullStory, lessons, source ->
            customContentManager.updateQuranStory(id, title, category, summary, fullStory, lessons, source)
        },
        onDeleteQuranStory = { id -> customContentManager.deleteQuranStory(id) },
        onAddSound = { name, desc, url, cat -> customContentManager.addCustomSound(name, desc, url, cat) },
        onUpdateSound = { id, name, desc, url, cat -> customContentManager.updateSound(id, name, desc, url, cat) },
        onDeleteSound = { id -> customContentManager.deleteSound(id) },
        onToggleSection = { id, enabled -> customContentManager.toggleSection(id, enabled) },
        onUpdateSection = { id, title, sub -> customContentManager.updateSection(id, title, sub) },
        onDeleteSection = { id -> customContentManager.deleteSection(id) },
        onAddSection = { title, sub -> customContentManager.addCustomSection(title, sub) },
        onResetSections = { customContentManager.resetSections() },
        onDeleteWallpaper = { id -> customContentManager.deleteWallpaper(id) },
        onAddWallpaper = { name, desc, col, url -> customContentManager.addCustomWallpaper(name, desc, col, url) },
        onResetWallpapers = { customContentManager.resetWallpapers() },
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
        onAddSectionWithRoute = { title, sub, route -> customContentManager.addCustomSection(title, sub, route) },
        onUpdateSectionFull = { id, title, sub, route -> customContentManager.updateSection(id, title, sub, route) },
        onMoveSection = { id, moveUp -> customContentManager.moveSection(id, moveUp) },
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
                        audioPlayerManager.reportOfflineSurahUnavailable(fatihah, qari)
                    } else {
                        val url = repository.resolveQariSurahAudioUrl(qari, 1)
                        audioPlayerManager.playAudio(url, "سورة الفاتحة", qari.nameAr) {
                            if (fatihah != null) {
                                audioPlayerManager.reportOfflineSurahUnavailable(fatihah, qari)
                            }
                        }
                    }
                }
            }
        },
        creatorRemindersList = creatorRemindersList,
        onAddCreatorReminder = { title, message, timeHHmm, soundName, audioUrl ->
            customContentManager.addCreatorReminder(title, message, timeHHmm, soundName, audioUrl)
        },
        onUpdateCreatorReminder = { id, title, message, timeHHmm, soundName, audioUrl, enabled ->
            customContentManager.updateCreatorReminder(id, title, message, timeHHmm, soundName, audioUrl, enabled)
        },
        onToggleCreatorReminder = { id, enabled ->
            customContentManager.toggleCreatorReminder(id, enabled)
        },
        onDeleteCreatorReminder = { id ->
            customContentManager.deleteCreatorReminder(id)
        },
        onBack = { onNavigateSubScreen(null) },
        modifier = modifier
    )
}

@Composable
internal fun DispatchUnifiedAdhanReminderScreen(
    managers: AppManagers,
    prayerTimes: DayPrayerTimes?,
    triggerCenterNotification: () -> Unit,
    onNavigateSubScreen: (SubScreen?) -> Unit,
    onOpenAthkarCategory: (String) -> Unit = {},
    onOpenDrawer: () -> Unit,
    onTestAdhanWindowMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appPreferences = managers.appPreferences
    val customContentManager = managers.customContentManager
    val audioPlayerManager = managers.audioPlayerManager
    val smartVoiceManager = managers.smartVoiceManager

    val playbackState by audioPlayerManager.playbackState.collectAsStateWithLifecycle()
    val selectedMuadhinId by appPreferences.selectedMuadhin.collectAsStateWithLifecycle()
    val adhanAudiosList by customContentManager.adhanAudios.collectAsStateWithLifecycle()
    val selectedCity by appPreferences.selectedCity.collectAsStateWithLifecycle()
    val timeFormat by appPreferences.timeFormat.collectAsStateWithLifecycle()
    val fridayFirstAdhan by appPreferences.fridayFirstAdhan.collectAsStateWithLifecycle()
    val fridaySecondAdhan by appPreferences.fridaySecondAdhan.collectAsStateWithLifecycle()
    val fridaySoundOnly by appPreferences.fridaySoundOnly.collectAsStateWithLifecycle()
    val fridayFirstAdhanSound by appPreferences.fridayFirstAdhanSound.collectAsStateWithLifecycle()
    val fridaySecondAdhanSound by appPreferences.fridaySecondAdhanSound.collectAsStateWithLifecycle()
    val fridayFirstAdhanMins by appPreferences.fridayFirstAdhanMinutesBefore.collectAsStateWithLifecycle()
    val fridayFirstAdhanMinsAfterDhuhr by appPreferences.fridayFirstAdhanMinutesAfterDhuhr.collectAsStateWithLifecycle()
    val fridayFirstTimeMode by appPreferences.fridayFirstTimeMode.collectAsStateWithLifecycle()
    val fridayFirstAdhanTime by appPreferences.fridayFirstAdhanTime.collectAsStateWithLifecycle()
    val fridaySecondAdhanMins by appPreferences.fridaySecondAdhanMinutes.collectAsStateWithLifecycle()
    val fridayPreDuaEnabled by appPreferences.fridayPreDuaEnabled.collectAsStateWithLifecycle()
    val fridayPreDuaMinsBefore by appPreferences.fridayPreDuaMinutesBefore.collectAsStateWithLifecycle()
    val fridayPreDuaText by appPreferences.fridayPreDuaText.collectAsStateWithLifecycle()
    val fridayPreDuaSoundId by appPreferences.fridayPreDuaSoundId.collectAsStateWithLifecycle()
    val fridayIqamaEnabled by appPreferences.fridayIqamaEnabled.collectAsStateWithLifecycle()
    val fridayIqamaMinsAfter by appPreferences.fridayIqamaMinutesAfter.collectAsStateWithLifecycle()
    val fridayIqamaText by appPreferences.fridayIqamaText.collectAsStateWithLifecycle()
    val fridayIqamaSoundId by appPreferences.fridayIqamaSoundId.collectAsStateWithLifecycle()
    val fridayPostAthkarEnabled by appPreferences.fridayPostAthkarEnabled.collectAsStateWithLifecycle()
    val fridayPostAthkarDelayMins by appPreferences.fridayPostAthkarDelayMinutes.collectAsStateWithLifecycle()
    val fridayPostAthkarText by appPreferences.fridayPostAthkarText.collectAsStateWithLifecycle()
    val fridayPostAthkarSoundEnabled by appPreferences.fridayPostAthkarSoundEnabled.collectAsStateWithLifecycle()
    val fridayPostAthkarSoundId by appPreferences.fridayPostAthkarSoundId.collectAsStateWithLifecycle()
    val fridaySalawatEnabled by appPreferences.fridaySalawatEnabled.collectAsStateWithLifecycle()
    val fridaySalawatMode by appPreferences.fridaySalawatMode.collectAsStateWithLifecycle()
    val fridaySalawatMinsAfterFirst by appPreferences.fridaySalawatMinutesAfterFirst.collectAsStateWithLifecycle()
    val fridaySalawatTime by appPreferences.fridaySalawatTime.collectAsStateWithLifecycle()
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
    val salawatReminderEnabled by appPreferences.salawatReminderEnabled.collectAsStateWithLifecycle()
    val salawatMode by appPreferences.salawatMode.collectAsStateWithLifecycle()
    val salawatInterval by appPreferences.salawatIntervalMinutes.collectAsStateWithLifecycle()
    val salawatTime by appPreferences.salawatTime.collectAsStateWithLifecycle()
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
        fridayFirstTimeMode = fridayFirstTimeMode,
        fridayFirstAdhanTime = fridayFirstAdhanTime,
        onUpdateFridayFirstTimeConfig = { mode, time ->
            appPreferences.setFridayFirstTimeConfig(mode, time)
        },
        fridaySecondAdhanMinutes = fridaySecondAdhanMins,
        onUpdateFridayMinutes = { first, second -> appPreferences.setFridayMinutes(first, second) },
        fridaySalawatEnabled = fridaySalawatEnabled,
        fridaySalawatMode = fridaySalawatMode,
        fridaySalawatMinutesAfterFirst = fridaySalawatMinsAfterFirst,
        fridaySalawatTime = fridaySalawatTime,
        onUpdateFridaySalawatSettings = { enabled, mode, minsAfter, exactTime ->
            appPreferences.setFridaySalawatSettings(enabled, mode, minsAfter, exactTime)
        },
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
        postPrayerAudioEnabled = appPreferences.postPrayerAudioEnabled.collectAsStateWithLifecycle().value,
        onTogglePostPrayerAudio = { appPreferences.setPostPrayerAudioEnabled(it) },
        salawatReminderEnabled = salawatReminderEnabled,
        salawatMode = salawatMode,
        salawatIntervalMinutes = salawatInterval,
        salawatTime = salawatTime,
        salawatSoundType = salawatSoundType,
        onUpdateSalawatSettings = { mins, sound ->
            appPreferences.setSalawatInterval(mins)
            appPreferences.setSalawatSoundType(sound)
        },
        onUpdateSalawatEnabledAndMode = { enabled, mode, mins, exactTime ->
            appPreferences.setSalawatSettings(enabled, mode, mins)
            appPreferences.setSalawatTime(exactTime)
        },
        onPlaySalawatTest = { soundId ->
            val customUrl = adhanAudiosList.find { it.id == soundId }?.audioUrl?.takeIf {
                soundId.startsWith("custom_snd_") || !it.startsWith("android.resource://")
            }
            smartVoiceManager.playSalawatReminder(soundId, customUrl)
        },
        prayerOffsets = prayerOffsets,
        onSetOffset = { type, off -> appPreferences.setPrayerOffset(type, off) },
        onResetOffsets = {
            PrayerType.values().forEach { appPreferences.setPrayerOffset(it, 0) }
        },
        onAddSound = { name, desc, url, cat -> customContentManager.addCustomSound(name, desc, url, cat) },
        onAddCustomSalawatSound = { name, desc, url ->
            customContentManager.addCustomSoundAndReturn(name, desc, url, "salawat").id
        },
        onUpdateSound = { id, name, desc, url, cat ->
            customContentManager.updateSound(id, name, desc, url, cat)
        },
        onDeleteSound = { id -> customContentManager.deleteSound(id) },
        onStopSalawatTest = { smartVoiceManager.stop() },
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
        onPlayAdhanReminderTest = { soundId -> smartVoiceManager.playAdhanReminderSound(soundId) },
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
                managers.prayerNotificationManager.cancelAthkarNotification(PrayerNotificationManager.NOTIFICATION_ID_WAKEUP_ATHKAR)
            }
        },
        wakeupAthkarSoundId = wakeupAthkarSound,
        onUpdateWakeupAthkarSound = { appPreferences.setWakeupAthkarSound(it) },
        sleepAthkarSoundEnabled = sleepAthkarSoundEnabled,
        onToggleSleepAthkarSound = {
            appPreferences.setSleepAthkarSoundEnabled(it)
            if (!it) {
                smartVoiceManager.stopAthkarAlertSound()
                managers.prayerNotificationManager.cancelAthkarNotification(PrayerNotificationManager.NOTIFICATION_ID_SLEEP_ATHKAR)
            }
        },
        sleepAthkarSoundId = sleepAthkarSound,
        onUpdateSleepAthkarSound = { appPreferences.setSleepAthkarSound(it) },
        isAthkarAlertPlaying = isAthkarAlertPlaying,
        activeAthkarAlertSoundId = activeAthkarAlertSoundId,
        onPlayAthkarAlertTest = { soundId ->
            val customAudio = adhanAudiosList.find { it.id == soundId }
            val customUrl = customAudio?.audioUrl?.takeIf {
                soundId.startsWith("custom_snd_") || !it.startsWith("android.resource://")
            }
            smartVoiceManager.playAthkarAlertSound(soundId, customUrl)
        },
        onStopAthkarAlert = {
            smartVoiceManager.stopAthkarAlertSound()
            managers.prayerNotificationManager.cancelAthkarNotification(PrayerNotificationManager.NOTIFICATION_ID_WAKEUP_ATHKAR)
            managers.prayerNotificationManager.cancelAthkarNotification(PrayerNotificationManager.NOTIFICATION_ID_SLEEP_ATHKAR)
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
        fridaySectionContent = {
            com.example.ui.components.FridayRemindersSection(
                prayerTimes = prayerTimes,
                selectedCity = selectedCity,
                digitType = digitType,
                timeFormat = timeFormat,
                adhanAudiosList = adhanAudiosList,
                isAnyAudioPlaying = playbackState.isPlaying || isAdhanReminderPlaying || isAthkarAlertPlaying,
                fridayFirstAdhan = fridayFirstAdhan,
                fridayFirstTimeMode = fridayFirstTimeMode,
                fridayFirstMinutesBefore = fridayFirstAdhanMins,
                fridayFirstMinutesAfterDhuhr = fridayFirstAdhanMinsAfterDhuhr,
                fridayFirstAdhanTime = fridayFirstAdhanTime,
                fridayFirstAdhanSoundId = fridayFirstAdhanSound,
                fridaySecondAdhan = fridaySecondAdhan,
                fridaySecondAdhanMinutes = fridaySecondAdhanMins,
                fridaySecondAdhanSoundId = fridaySecondAdhanSound,
                fridaySoundOnly = fridaySoundOnly,
                fridayPreDuaEnabled = fridayPreDuaEnabled,
                fridayPreDuaMinutesBefore = fridayPreDuaMinsBefore,
                fridayPreDuaText = fridayPreDuaText,
                fridayPreDuaSoundId = fridayPreDuaSoundId,
                fridayIqamaEnabled = fridayIqamaEnabled,
                fridayIqamaMinutesAfter = fridayIqamaMinsAfter,
                fridayIqamaText = fridayIqamaText,
                fridayIqamaSoundId = fridayIqamaSoundId,
                fridayPostAthkarEnabled = fridayPostAthkarEnabled,
                fridayPostAthkarDelayMinutes = fridayPostAthkarDelayMins,
                fridayPostAthkarText = fridayPostAthkarText,
                fridayPostAthkarSoundEnabled = fridayPostAthkarSoundEnabled,
                fridayPostAthkarSoundId = fridayPostAthkarSoundId,
                fridaySalawatEnabled = fridaySalawatEnabled,
                fridaySalawatMode = fridaySalawatMode,
                fridaySalawatMinutesAfterFirst = fridaySalawatMinsAfterFirst,
                fridaySalawatTime = fridaySalawatTime,
                onUpdateFridaySettings = { first, second, soundOnly ->
                    appPreferences.setFridaySettings(first, second, soundOnly)
                },
                onUpdateFridayFirstTimeConfig = { mode, exactTime, minsAfterDhuhr ->
                    appPreferences.setFridayFirstTimeConfig(mode, exactTime, minsAfterDhuhr)
                },
                onUpdateFridayMinutes = { first, second ->
                    appPreferences.setFridayMinutes(first, second)
                },
                onUpdateFridayFirstSound = { appPreferences.setFridayFirstAdhanSound(it) },
                onUpdateFridaySecondSound = { appPreferences.setFridaySecondAdhanSound(it) },
                onUpdateFridayPreDua = { en, mins, text, soundId ->
                    appPreferences.setFridayPreDuaSettings(en, mins, text, soundId)
                },
                onUpdateFridayIqama = { en, mins, text, soundId ->
                    appPreferences.setFridayIqamaSettings(en, mins, text, soundId)
                },
                onUpdateFridayPostAthkar = { en, mins, text, soundEn, soundId ->
                    appPreferences.setFridayPostAthkarSettings(en, mins, text, soundEn, soundId)
                },
                onUpdateFridaySalawatSettings = { enabled, mode, minsAfter, exactTime ->
                    appPreferences.setFridaySalawatSettings(enabled, mode, minsAfter, exactTime)
                },
                onPlaySoundPreview = { soundId ->
                    val customUrl = adhanAudiosList.find { it.id == soundId }?.audioUrl?.takeIf {
                        soundId.startsWith("custom_snd_") || !it.startsWith("android.resource://")
                    }
                    smartVoiceManager.playAdhanReminderSound(soundId, customUrl)
                },
                onStopSoundPreview = {
                    smartVoiceManager.stopAdhanReminderSound()
                    smartVoiceManager.stopAthkarAlertSound()
                    audioPlayerManager.stopAudio()
                }
            )
        },
        headerTitle = editableAppTexts.adhanHeaderTitle,
        onBack = { onNavigateSubScreen(null) },
        modifier = modifier
    )
}

@Composable
internal fun DispatchAlertsAndRemindersScreen(
    currentSubScreen: SubScreen,
    managers: AppManagers,
    triggerCenterNotification: () -> Unit,
    initialAlertsTab: Int,
    focusedDailyType: DailyInspirationType? = null,
    focusedDailyItemId: String? = null,
    dailyFocusNonce: Long = 0L,
    onConsumeDailyFocus: () -> Unit = {},
    onNavigateSubScreen: (SubScreen?) -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appPreferences = managers.appPreferences
    val customContentManager = managers.customContentManager
    val smartVoiceManager = managers.smartVoiceManager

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
    val surahReminders by appPreferences.surahReminders.collectAsStateWithLifecycle()
    val adhanAudiosList by customContentManager.adhanAudios.collectAsStateWithLifecycle()

    val context = androidx.compose.ui.platform.LocalContext.current
    val rescheduleAlarms = {
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }
    val playAlertSound: (String) -> Unit = { soundId ->
        val normalized = AlertSoundsCatalog.normalizeSoundId(soundId, "raw_adhan_fajr_afasy")
        if (normalized != "vibrate_only" && normalized != AlertSoundsCatalog.SILENT_SOUND_ID) {
            val customAudio = adhanAudiosList.find { it.id == normalized }
            val customUrl = customAudio?.audioUrl?.takeIf { normalized.startsWith("custom_snd_") }
            smartVoiceManager.playAdhanReminderSound(normalized, customUrl)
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
        focusedDailyType = focusedDailyType,
        focusedDailyItemId = focusedDailyItemId,
        dailyFocusNonce = dailyFocusNonce,
        onConsumeDailyFocus = onConsumeDailyFocus,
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
                DailyInspirationType.AYAH -> appPreferences.setDailyInspirationSettings(ayahEnabled = enabled)
                DailyInspirationType.QUOTE -> appPreferences.setDailyInspirationSettings(quoteEnabled = enabled)
                DailyInspirationType.WISDOM -> appPreferences.setDailyInspirationSettings(wisdomEnabled = enabled)
                DailyInspirationType.HADITH -> appPreferences.setDailyInspirationSettings(hadithEnabled = enabled)
            }
        },
        onUpdateDailyNotificationTime = { time -> appPreferences.setDailyInspirationSettings(time = time) },
        onUpdateDailyTypeTime = { type, time -> appPreferences.setDailyInspirationTypeTime(type.id, time) },
        onSendDailyTestNotification = { type ->
            val item = DailyInspirationDataset.getTodayItem(type)
            managers.prayerNotificationManager.showDailyInspirationNotification(
                notificationId = ReminderDeepLink.NOTIFICATION_ID_DAILY_BASE + type.ordinal,
                title = "${type.titleAr}: ${item.titleAr}",
                body = ReminderDeepLink.formatFullDailyBody(item, digitType),
                type = type,
                itemId = item.id
            )
        },
        onSpeakDailyText = { smartVoiceManager.speakDhikr(it) },
        onStopDailySpeaking = { smartVoiceManager.stop() },
        specialOccasions = specialOccasions,
        adhanAudiosList = adhanAudiosList,
        onUpsertSpecialOccasion = {
            appPreferences.alertsStore.upsertSpecialOccasion(it)
            rescheduleAlarms()
        },
        onDeleteSpecialOccasion = {
            appPreferences.alertsStore.deleteSpecialOccasion(it)
            rescheduleAlarms()
        },
        onResetSpecialOccasions = {
            appPreferences.alertsStore.resetSpecialOccasions()
            rescheduleAlarms()
        },
        surahReminders = surahReminders,
        onUpsertSurahReminder = {
            appPreferences.surahRemindersStore.upsertReminder(it)
            rescheduleAlarms()
        },
        onToggleSurahReminder = { id, enabled ->
            appPreferences.surahRemindersStore.toggleReminder(id, enabled)
            rescheduleAlarms()
        },
        onDeleteSurahReminder = {
            appPreferences.surahRemindersStore.deleteReminder(it)
            rescheduleAlarms()
        },
        onResetSurahReminders = {
            appPreferences.surahRemindersStore.resetToDefaults()
            rescheduleAlarms()
        },
        modifier = modifier
    )
}
