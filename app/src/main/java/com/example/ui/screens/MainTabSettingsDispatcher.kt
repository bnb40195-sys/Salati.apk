package com.example.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.SubScreen
import com.example.data.models.AppManagers
import com.example.data.models.CityLocation
import com.example.data.services.WeatherInfo
import com.example.ui.components.AppTab
import kotlinx.coroutines.launch

@Composable
internal fun MainSettingsTab(
    managers: AppManagers,
    selectedCity: CityLocation,
    weatherInfo: WeatherInfo,
    isDarkTheme: Boolean,
    isGpsDetecting: Boolean,
    settingsInitialTab: Int,
    onDetectGpsLocation: () -> Unit,
    triggerCenterNotification: () -> Unit,
    onUpdateInitialAthkarCat: (String) -> Unit,
    onNavigateTab: (AppTab) -> Unit,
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
        initialTab = settingsInitialTab,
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
        salawatSoundType = salawatSoundType,
        onUpdateSalawatSoundType = { appPreferences.setSalawatSoundType(it) },
        onLogoutAccount = { appPreferences.logoutAccount() },
        activeColorPalette = activeColorPalette,
        savedColorPalettes = savedColorPalettes,
        onApplyColorPalette = {
            appPreferences.applyColorPalette(it)
            appPreferences.setAppBackgroundTheme("emerald")
            appPreferences.clearAppCustomBgPath()
        },
        onSaveCustomColorPalette = { palette, applyNow ->
            appPreferences.saveCustomColorPalette(palette, applyNow)
            if (applyNow) {
                appPreferences.setAppBackgroundTheme("emerald")
                appPreferences.clearAppCustomBgPath()
            }
        },
        onDeleteCustomColorPalette = { appPreferences.deleteCustomColorPalette(it) },
        onResetColorPalettes = {
            appPreferences.resetColorPalettes()
            appPreferences.setAppBackgroundTheme("emerald")
            appPreferences.clearAppCustomBgPath()
        },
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
