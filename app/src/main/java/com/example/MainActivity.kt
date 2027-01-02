package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppPreferences
import com.example.data.local.CustomContentManager
import com.example.data.local.DailyInspirationType
import com.example.data.local.IslamicRepository
import com.example.data.models.*
import com.example.data.services.*
import com.example.ui.components.AppNavigationDrawer
import com.example.ui.components.AppTab
import com.example.ui.components.CitySelectionDialog
import com.example.ui.components.DrawerDestination
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date

enum class SubScreen {
    ADVANCED_SETTINGS,
    CREATOR_STUDIO,
    MONTHLY_CALENDAR,
    WIDGETS_STUDIO,
    PRAYER_ADJUSTMENT,
    ATHKAR_DUAS,
    SUNNAH_HADITH,
    UNIFIED_INVENTIONS_BATTLES,
    UNIFIED_PROPHETS_TAWBAH,
    UNIFIED_QUESTIONS,
    UNIFIED_QURAN_SUNNAH,
    UNIFIED_ADHAN_REMINDER,
    ALERTS_AND_REMINDERS,
    DAILY_INSPIRATION,
    HAJJ_UMRAH,
    WORLD_PRAYER_TIMES,
    PILLARS_AND_PRAYERS
}

class MainActivity : ComponentActivity() {

    private lateinit var appPreferences: AppPreferences
    private lateinit var repository: IslamicRepository
    private lateinit var customContentManager: CustomContentManager
    private lateinit var audioPlayerManager: AudioPlayerManager
    private lateinit var compassSensorManager: CompassSensorManager
    private lateinit var weatherService: WeatherService
    private lateinit var smartVoiceManager: SmartVoiceManager
    private lateinit var prayerNotificationManager: PrayerNotificationManager
    private lateinit var salawatReminderManager: SalawatReminderManager
    private lateinit var backgroundReaderController: BackgroundReaderController
    private lateinit var offlineAudioCacheManager: OfflineAudioCacheManager
    private val pendingOpenTab = mutableStateOf<String?>(null)
    private val pendingOpenSurahNumber = mutableStateOf<Int?>(null)
    private val pendingReminderDestination = mutableStateOf<ReminderDestination?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingOpenTab.value = intent?.getStringExtra(EXTRA_OPEN_TAB)
        pendingOpenSurahNumber.value = intent?.getIntExtra("extra_open_surah_number", 0)?.takeIf { it in 1..114 }
        pendingReminderDestination.value = ReminderDeepLink.fromIntent(intent)

        appPreferences = AppPreferences(applicationContext)
        repository = IslamicRepository(applicationContext)
        customContentManager = CustomContentManager(applicationContext)
        offlineAudioCacheManager = OfflineAudioCacheManager(applicationContext)
        audioPlayerManager = AudioPlayerManager(applicationContext)
        compassSensorManager = CompassSensorManager(applicationContext)
        weatherService = WeatherService(applicationContext, appPreferences)
        smartVoiceManager = SmartVoiceManager(applicationContext)
        audioPlayerManager.attachOfflineDependencies(offlineAudioCacheManager, smartVoiceManager)
        prayerNotificationManager = PrayerNotificationManager(applicationContext)
        salawatReminderManager = SalawatReminderManager(applicationContext, audioPlayerManager, smartVoiceManager, prayerNotificationManager)
        backgroundReaderController = BackgroundReaderController(
            context = applicationContext,
            appPreferences = appPreferences,
            smartVoiceManager = smartVoiceManager,
            audioPlayerManager = audioPlayerManager,
            offlineAudioCacheManager = offlineAudioCacheManager
        )
        AdhanReminderStopReceiver.onStopRequested = {
            com.example.data.services.AdhanAlertForegroundService.stop(applicationContext)
            smartVoiceManager.stopAdhanReminderSound()
            audioPlayerManager.stopAudio()
            prayerNotificationManager.cancelAdhanReminderNotification()
        }
        AdhanReminderStopReceiver.onAthkarStopRequested = {
            com.example.data.services.AdhanAlertForegroundService.stop(applicationContext)
            smartVoiceManager.stopAthkarAlertSound()
            audioPlayerManager.stopAudio()
            prayerNotificationManager.cancelAthkarNotification(PrayerNotificationManager.NOTIFICATION_ID_WAKEUP_ATHKAR)
            prayerNotificationManager.cancelAthkarNotification(PrayerNotificationManager.NOTIFICATION_ID_SLEEP_ATHKAR)
        }
        AdhanReminderStopReceiver.onReplayRequested = { soundId, soundUrl ->
            if (!com.example.data.services.AdhanAlertForegroundService.replay(applicationContext, soundId, soundUrl)) {
                smartVoiceManager.playAdhanReminderSound(
                    soundId = soundId,
                    customAudioUrl = soundUrl,
                    useAlarmUsage = true
                )
            }
        }

        val managers = AppManagers(
            appPreferences = appPreferences,
            repository = repository,
            customContentManager = customContentManager,
            audioPlayerManager = audioPlayerManager,
            compassSensorManager = compassSensorManager,
            weatherService = weatherService,
            smartVoiceManager = smartVoiceManager,
            prayerNotificationManager = prayerNotificationManager,
            salawatReminderManager = salawatReminderManager,
            backgroundReaderController = backgroundReaderController,
            offlineAudioCacheManager = offlineAudioCacheManager
        )

        setContent {
            val isDarkTheme by appPreferences.isDarkMode.collectAsStateWithLifecycle()
            val selectedCity by appPreferences.selectedCity.collectAsStateWithLifecycle()
            val calcMethod by appPreferences.calculationMethod.collectAsStateWithLifecycle()
            val juristicMethod by appPreferences.juristicMethod.collectAsStateWithLifecycle()
            val prayerOffsets by appPreferences.prayerOffsets.collectAsStateWithLifecycle()
            val weatherInfo by weatherService.weatherState.collectAsStateWithLifecycle()
            val hijriAdjustment by appPreferences.hijriAdjustmentDays.collectAsStateWithLifecycle()
            val hijriCalendarType by appPreferences.hijriCalendarType.collectAsStateWithLifecycle()
            val ongoingPrayerNotification by appPreferences.ongoingPrayerNotification.collectAsStateWithLifecycle()
            val timeFormat by appPreferences.timeFormat.collectAsStateWithLifecycle()
            val digitType by appPreferences.digitType.collectAsStateWithLifecycle()
            val prePrayerMinsBefore by appPreferences.prePrayerMinutesBefore.collectAsStateWithLifecycle()
            val isAccountAuthenticated by appPreferences.isAccountAuthenticated.collectAsStateWithLifecycle()
            val loginLocationNotifGateCompleted by appPreferences.loginLocationNotifGateCompleted.collectAsStateWithLifecycle()
            val isDeveloperUnlocked by appPreferences.isDeveloperUnlocked.collectAsStateWithLifecycle()
            val salawatReminderEnabled by appPreferences.salawatReminderEnabled.collectAsStateWithLifecycle()
            val salawatMode by appPreferences.salawatMode.collectAsStateWithLifecycle()
            val salawatInterval by appPreferences.salawatIntervalMinutes.collectAsStateWithLifecycle()
            val salawatTime by appPreferences.salawatTime.collectAsStateWithLifecycle()
            val salawatSoundType by appPreferences.salawatSoundType.collectAsStateWithLifecycle()
            val activeColorPalette by appPreferences.activeColorPalette.collectAsStateWithLifecycle()
            val editableAppTexts by appPreferences.editableAppTexts.collectAsStateWithLifecycle()
            val adhanNotificationMode by appPreferences.adhanNotificationMode.collectAsStateWithLifecycle()
            val dailyInspirationTime by appPreferences.dailyInspirationTime.collectAsStateWithLifecycle()
            val dailyAyahReminderEnabled by appPreferences.dailyAyahReminderEnabled.collectAsStateWithLifecycle()
            val dailyQuoteReminderEnabled by appPreferences.dailyQuoteReminderEnabled.collectAsStateWithLifecycle()
            val dailyWisdomReminderEnabled by appPreferences.dailyWisdomReminderEnabled.collectAsStateWithLifecycle()
            val dailyHadithReminderEnabled by appPreferences.dailyHadithReminderEnabled.collectAsStateWithLifecycle()
            val dailyAyahTime by appPreferences.dailyAyahTime.collectAsStateWithLifecycle()
            val dailyQuoteTime by appPreferences.dailyQuoteTime.collectAsStateWithLifecycle()
            val dailyWisdomTime by appPreferences.dailyWisdomTime.collectAsStateWithLifecycle()
            val dailyHadithTime by appPreferences.dailyHadithTime.collectAsStateWithLifecycle()
            val morningAthkarReminder by appPreferences.morningAthkarReminder.collectAsStateWithLifecycle()
            val morningAthkarTime by appPreferences.morningAthkarTime.collectAsStateWithLifecycle()
            val morningAthkarCustomText by appPreferences.morningAthkarCustomText.collectAsStateWithLifecycle()
            val morningAthkarSoundEnabled by appPreferences.morningAthkarSoundEnabled.collectAsStateWithLifecycle()
            val morningAthkarSound by appPreferences.morningAthkarSound.collectAsStateWithLifecycle()
            val eveningAthkarReminder by appPreferences.eveningAthkarReminder.collectAsStateWithLifecycle()
            val eveningAthkarTime by appPreferences.eveningAthkarTime.collectAsStateWithLifecycle()
            val eveningAthkarCustomText by appPreferences.eveningAthkarCustomText.collectAsStateWithLifecycle()
            val eveningAthkarSoundEnabled by appPreferences.eveningAthkarSoundEnabled.collectAsStateWithLifecycle()
            val eveningAthkarSound by appPreferences.eveningAthkarSound.collectAsStateWithLifecycle()
            val wakeupAthkarReminder by appPreferences.wakeupAthkarReminder.collectAsStateWithLifecycle()
            val wakeupAthkarTime by appPreferences.wakeupAthkarTime.collectAsStateWithLifecycle()
            val wakeupAthkarCustomText by appPreferences.wakeupAthkarCustomText.collectAsStateWithLifecycle()
            val wakeupAthkarSoundEnabled by appPreferences.wakeupAthkarSoundEnabled.collectAsStateWithLifecycle()
            val wakeupAthkarSound by appPreferences.wakeupAthkarSound.collectAsStateWithLifecycle()
            val sleepAthkarReminder by appPreferences.sleepAthkarReminder.collectAsStateWithLifecycle()
            val sleepAthkarTime by appPreferences.sleepAthkarTime.collectAsStateWithLifecycle()
            val sleepAthkarCustomText by appPreferences.sleepAthkarCustomText.collectAsStateWithLifecycle()
            val sleepAthkarSoundEnabled by appPreferences.sleepAthkarSoundEnabled.collectAsStateWithLifecycle()
            val sleepAthkarSound by appPreferences.sleepAthkarSound.collectAsStateWithLifecycle()
            val specialOccasions by appPreferences.specialOccasions.collectAsStateWithLifecycle()
            val surahReminders by appPreferences.surahReminders.collectAsStateWithLifecycle()
            val adhanAudiosList by customContentManager.adhanAudios.collectAsStateWithLifecycle()
            val creatorPhoneReminders by customContentManager.creatorReminders.collectAsStateWithLifecycle()
            val adhanReminderSoundEnabled by appPreferences.adhanReminderSoundEnabled.collectAsStateWithLifecycle()
            val adhanReminderSoundId by appPreferences.adhanReminderSoundId.collectAsStateWithLifecycle()
            val preAdhanSoundEnabled by appPreferences.preAdhanSoundEnabled.collectAsStateWithLifecycle()
            val atAdhanSoundEnabled by appPreferences.atAdhanSoundEnabled.collectAsStateWithLifecycle()
            val prePrayerBigMsg by appPreferences.prePrayerBigMessage.collectAsStateWithLifecycle()
            val prePrayerSoundType by appPreferences.prePrayerSoundType.collectAsStateWithLifecycle()
            val prePrayerDuaCustomText by appPreferences.prePrayerDuaCustomText.collectAsStateWithLifecycle()
            val iqamaReminderEnabled by appPreferences.iqamaReminderEnabled.collectAsStateWithLifecycle()
            val iqamaMinutesAfter by appPreferences.iqamaMinutesAfter.collectAsStateWithLifecycle()
            val iqamaSoundType by appPreferences.iqamaSoundType.collectAsStateWithLifecycle()
            val perPrayerIqamaConfigs by appPreferences.perPrayerIqamaConfigs.collectAsStateWithLifecycle()
            val perPrayerPreAdhanDuas by appPreferences.perPrayerPreAdhanDuas.collectAsStateWithLifecycle()
            val postPrayerAthkarEnabled by appPreferences.postPrayerAthkarEnabled.collectAsStateWithLifecycle()
            val postPrayerDelayMinutes by appPreferences.postPrayerDelayMinutes.collectAsStateWithLifecycle()
            val postPrayerCustomText by appPreferences.postPrayerCustomText.collectAsStateWithLifecycle()
            val postPrayerAudioEnabled by appPreferences.postPrayerAudioEnabled.collectAsStateWithLifecycle()
            val postPrayerAthkarSound by appPreferences.postPrayerAthkarSound.collectAsStateWithLifecycle()
            val selectedMuadhin by appPreferences.selectedMuadhin.collectAsStateWithLifecycle()
            val fajrAdhanSound by appPreferences.fajrAdhanSound.collectAsStateWithLifecycle()
            val dhuhrAdhanSound by appPreferences.dhuhrAdhanSound.collectAsStateWithLifecycle()
            val asrAdhanSound by appPreferences.asrAdhanSound.collectAsStateWithLifecycle()
            val maghribAdhanSound by appPreferences.maghribAdhanSound.collectAsStateWithLifecycle()
            val ishaAdhanSound by appPreferences.ishaAdhanSound.collectAsStateWithLifecycle()
            val fridayFirstAdhanEnabled by appPreferences.fridayFirstAdhan.collectAsStateWithLifecycle()
            val fridayFirstTimeMode by appPreferences.fridayFirstTimeMode.collectAsStateWithLifecycle()
            val fridayFirstAdhanMinutesAfterDhuhr by appPreferences.fridayFirstAdhanMinutesAfterDhuhr.collectAsStateWithLifecycle()
            val fridayFirstAdhanTime by appPreferences.fridayFirstAdhanTime.collectAsStateWithLifecycle()
            val fridaySecondAdhanEnabled by appPreferences.fridaySecondAdhan.collectAsStateWithLifecycle()
            val fridayFirstAdhanMinutesBefore by appPreferences.fridayFirstAdhanMinutesBefore.collectAsStateWithLifecycle()
            val fridaySecondAdhanMinutes by appPreferences.fridaySecondAdhanMinutes.collectAsStateWithLifecycle()
            val fridayFirstAdhanSound by appPreferences.fridayFirstAdhanSound.collectAsStateWithLifecycle()
            val fridaySecondAdhanSound by appPreferences.fridaySecondAdhanSound.collectAsStateWithLifecycle()
            val fridaySalawatEnabled by appPreferences.fridaySalawatEnabled.collectAsStateWithLifecycle()
            val fridaySalawatMode by appPreferences.fridaySalawatMode.collectAsStateWithLifecycle()
            val fridaySalawatMinutesAfterFirst by appPreferences.fridaySalawatMinutesAfterFirst.collectAsStateWithLifecycle()
            val fridaySalawatTime by appPreferences.fridaySalawatTime.collectAsStateWithLifecycle()
            val fridayPreDuaEnabled by appPreferences.fridayPreDuaEnabled.collectAsStateWithLifecycle()
            val fridayPreDuaMinutesBefore by appPreferences.fridayPreDuaMinutesBefore.collectAsStateWithLifecycle()
            val fridayPreDuaText by appPreferences.fridayPreDuaText.collectAsStateWithLifecycle()
            val fridayPreDuaSoundId by appPreferences.fridayPreDuaSoundId.collectAsStateWithLifecycle()
            val fridayIqamaEnabled by appPreferences.fridayIqamaEnabled.collectAsStateWithLifecycle()
            val fridayIqamaMinutesAfter by appPreferences.fridayIqamaMinutesAfter.collectAsStateWithLifecycle()
            val fridayIqamaText by appPreferences.fridayIqamaText.collectAsStateWithLifecycle()
            val fridayIqamaSoundId by appPreferences.fridayIqamaSoundId.collectAsStateWithLifecycle()
            val fridayPostAthkarEnabled by appPreferences.fridayPostAthkarEnabled.collectAsStateWithLifecycle()
            val fridayPostAthkarDelayMinutes by appPreferences.fridayPostAthkarDelayMinutes.collectAsStateWithLifecycle()
            val fridayPostAthkarText by appPreferences.fridayPostAthkarText.collectAsStateWithLifecycle()
            val fridayPostAthkarSoundEnabled by appPreferences.fridayPostAthkarSoundEnabled.collectAsStateWithLifecycle()
            val fridayPostAthkarSoundId by appPreferences.fridayPostAthkarSoundId.collectAsStateWithLifecycle()

            val scope = rememberCoroutineScope()
            var currentTab by remember { mutableStateOf(AppTab.HOME) }
            var currentSubScreen by remember { mutableStateOf<SubScreen?>(null) }
            var isDrawerOpen by remember { mutableStateOf(false) }
            var showCityDialog by remember { mutableStateOf(false) }
            var initialAthkarCat by remember { mutableStateOf("post_prayer") }
            var athkarOpenNonce by remember { mutableLongStateOf(0L) }
            var initialStoriesTab by remember { mutableStateOf(0) }
            var initialPillarsTab by remember { mutableStateOf(0) }
            var initialAlertsTab by remember { mutableStateOf(0) }
            var focusedDailyType by remember { mutableStateOf<DailyInspirationType?>(null) }
            var focusedDailyItemId by remember { mutableStateOf<String?>(null) }
            var dailyFocusNonce by remember { mutableLongStateOf(0L) }
            var settingsInitialTab by remember { mutableStateOf(0) }

            val openAthkarCategoryDirectly: (String) -> Unit = { categoryId ->
                initialAthkarCat = categoryId
                athkarOpenNonce = System.nanoTime()
                currentSubScreen = SubScreen.ATHKAR_DUAS
                isDrawerOpen = false
            }

            LaunchedEffect(pendingOpenTab.value, pendingOpenSurahNumber.value) {
                val target = pendingOpenTab.value
                val surahNum = pendingOpenSurahNumber.value
                if (surahNum != null && surahNum in 1..114) {
                    appPreferences.setLastRead(surahNum, 1)
                    currentTab = AppTab.QURAN
                    currentSubScreen = null
                    pendingOpenSurahNumber.value = null
                    intent?.removeExtra("extra_open_surah_number")
                }
                if (target != null) {
                    if (target == "QURAN") {
                        currentTab = AppTab.QURAN
                        currentSubScreen = null
                    }
                    pendingOpenTab.value = null
                }
            }

            LaunchedEffect(pendingReminderDestination.value, isAccountAuthenticated) {
                val dest = pendingReminderDestination.value
                if (dest != null && isAccountAuthenticated) {
                    when (dest) {
                        is ReminderDestination.Athkar -> {
                            initialAthkarCat = dest.categoryId
                            athkarOpenNonce = dest.nonce
                            currentSubScreen = SubScreen.ATHKAR_DUAS
                            isDrawerOpen = false
                        }
                        is ReminderDestination.DailyInspiration -> {
                            initialAlertsTab = 1
                            focusedDailyType = dest.type
                            focusedDailyItemId = dest.itemId
                            dailyFocusNonce = dest.nonce
                            currentSubScreen = SubScreen.ALERTS_AND_REMINDERS
                            isDrawerOpen = false
                        }
                    }
                    pendingReminderDestination.value = null
                    ReminderDeepLink.clearFromIntent(intent)
                }
            }

            LaunchedEffect(isAccountAuthenticated) {
                if (!isAccountAuthenticated) {
                    currentTab = AppTab.HOME
                    currentSubScreen = null
                    isDrawerOpen = false
                }
            }

            LaunchedEffect(adhanReminderSoundEnabled) {
                if (!adhanReminderSoundEnabled) {
                    smartVoiceManager.stopAdhanReminderSound()
                    prayerNotificationManager.cancelAdhanReminderNotification()
                }
            }

            LaunchedEffect(wakeupAthkarReminder, wakeupAthkarSoundEnabled) {
                if (!wakeupAthkarReminder || !wakeupAthkarSoundEnabled) {
                    if (smartVoiceManager.isAthkarAlertPlaying.value) {
                        smartVoiceManager.stopAthkarAlertSound()
                    }
                    prayerNotificationManager.cancelAthkarNotification(PrayerNotificationManager.NOTIFICATION_ID_WAKEUP_ATHKAR)
                }
            }

            LaunchedEffect(sleepAthkarReminder, sleepAthkarSoundEnabled) {
                if (!sleepAthkarReminder || !sleepAthkarSoundEnabled) {
                    if (smartVoiceManager.isAthkarAlertPlaying.value) {
                        smartVoiceManager.stopAthkarAlertSound()
                    }
                    prayerNotificationManager.cancelAthkarNotification(PrayerNotificationManager.NOTIFICATION_ID_SLEEP_ATHKAR)
                }
            }

            // 100% offline mathematical calculation by region
            var prayerTimes by remember {
                mutableStateOf<DayPrayerTimes?>(
                    PrayerTimeCalculator.calculatePrayerTimes(
                        latitude = selectedCity.latitude,
                        longitude = selectedCity.longitude,
                        method = calcMethod,
                        juristic = juristicMethod,
                        offsets = prayerOffsets,
                        cityName = selectedCity.nameAr,
                        countryName = selectedCity.countryAr,
                        timeZoneId = PrayerTimeCalculator.formatGmtZoneId(selectedCity.timezoneOffsetHours)
                    )
                )
            }

            val hijriDate = remember(selectedCity, calcMethod, hijriCalendarType, hijriAdjustment) {
                PrayerTimeCalculator.getHijriDateForCity(
                    date = Date(),
                    city = selectedCity,
                    method = calcMethod,
                    hijriCalendarType = hijriCalendarType,
                    adjustmentDays = hijriAdjustment
                )
            }

            val weatherOnlineEnabled by appPreferences.weatherOnlineEnabled.collectAsStateWithLifecycle()

            // Recalculate offline prayer times and refresh weather when city or settings change
            LaunchedEffect(selectedCity, calcMethod, juristicMethod, prayerOffsets, weatherOnlineEnabled) {
                prayerTimes = repository.getOfflinePrayerTimes(
                    city = selectedCity,
                    method = calcMethod,
                    juristic = juristicMethod,
                    offsets = prayerOffsets
                )
                weatherService.refreshWeather(selectedCity.latitude, selectedCity.longitude)
            }

            // Keep offline & online weather updating dynamically minute-by-minute
            LaunchedEffect(selectedCity, weatherOnlineEnabled, isAccountAuthenticated) {
                if (!isAccountAuthenticated) return@LaunchedEffect
                while (true) {
                    kotlinx.coroutines.delay(60_000L)
                    weatherService.refreshWeather(selectedCity.latitude, selectedCity.longitude)
                }
            }

            // Keep AlarmManager schedules synchronized for background notification delivery
            LaunchedEffect(
                isAccountAuthenticated,
                selectedCity, prayerTimes, digitType, timeFormat,
                adhanReminderSoundEnabled, preAdhanSoundEnabled, prePrayerBigMsg, prePrayerMinsBefore, prePrayerDuaCustomText,
                atAdhanSoundEnabled, adhanNotificationMode,
                iqamaReminderEnabled, iqamaMinutesAfter, iqamaSoundType, prePrayerSoundType,
                perPrayerIqamaConfigs, perPrayerPreAdhanDuas, adhanAudiosList,
                postPrayerAthkarEnabled, postPrayerDelayMinutes, postPrayerCustomText, postPrayerAudioEnabled, postPrayerAthkarSound,
                morningAthkarReminder, morningAthkarTime, morningAthkarCustomText, morningAthkarSoundEnabled, morningAthkarSound,
                eveningAthkarReminder, eveningAthkarTime, eveningAthkarCustomText, eveningAthkarSoundEnabled, eveningAthkarSound,
                wakeupAthkarReminder, wakeupAthkarTime, wakeupAthkarCustomText, wakeupAthkarSoundEnabled, wakeupAthkarSound,
                sleepAthkarReminder, sleepAthkarTime, sleepAthkarCustomText, sleepAthkarSoundEnabled, sleepAthkarSound,
                dailyAyahReminderEnabled, dailyAyahTime,
                dailyHadithReminderEnabled, dailyHadithTime,
                dailyQuoteReminderEnabled, dailyQuoteTime,
                dailyWisdomReminderEnabled, dailyWisdomTime,
                surahReminders, specialOccasions,
                selectedMuadhin, fajrAdhanSound, dhuhrAdhanSound, asrAdhanSound, maghribAdhanSound, ishaAdhanSound,
                salawatReminderEnabled, salawatMode, salawatInterval, salawatTime, salawatSoundType,
                fridayFirstAdhanEnabled, fridayFirstTimeMode, fridayFirstAdhanMinutesBefore, fridayFirstAdhanMinutesAfterDhuhr, fridayFirstAdhanTime, fridayFirstAdhanSound,
                fridaySecondAdhanEnabled, fridaySecondAdhanMinutes, fridaySecondAdhanSound,
                fridaySalawatEnabled, fridaySalawatMode, fridaySalawatMinutesAfterFirst, fridaySalawatTime,
                fridayPreDuaEnabled, fridayPreDuaMinutesBefore, fridayPreDuaText, fridayPreDuaSoundId,
                fridayIqamaEnabled, fridayIqamaMinutesAfter, fridayIqamaText, fridayIqamaSoundId,
                fridayPostAthkarEnabled, fridayPostAthkarDelayMinutes, fridayPostAthkarText, fridayPostAthkarSoundEnabled, fridayPostAthkarSoundId
            ) {
                ReminderAlarmScheduler.scheduleAllUpcomingAlarms(
                    context = applicationContext,
                    city = selectedCity,
                    prayerTimes = prayerTimes,
                    digitType = digitType,
                    timeFormat = timeFormat,
                    preAdhanEnabled = adhanReminderSoundEnabled || preAdhanSoundEnabled || prePrayerBigMsg,
                    preAdhanMins = prePrayerMinsBefore,
                    prePrayerDuaCustomText = prePrayerDuaCustomText,
                    atAdhanEnabled = atAdhanSoundEnabled,
                    adhanFullScreenMode = adhanNotificationMode == "fullscreen",
                    iqamaEnabled = iqamaReminderEnabled,
                    iqamaMinsAfter = iqamaMinutesAfter,
                    postPrayerAthkarEnabled = postPrayerAthkarEnabled,
                    postPrayerDelayMins = postPrayerDelayMinutes,
                    postPrayerCustomText = postPrayerCustomText,
                    morningAthkarEnabled = morningAthkarReminder,
                    morningAthkarTime = morningAthkarTime,
                    morningAthkarText = morningAthkarCustomText,
                    eveningAthkarEnabled = eveningAthkarReminder,
                    eveningAthkarTime = eveningAthkarTime,
                    eveningAthkarText = eveningAthkarCustomText,
                    wakeupAthkarEnabled = wakeupAthkarReminder,
                    wakeupAthkarTime = wakeupAthkarTime,
                    wakeupAthkarText = wakeupAthkarCustomText,
                    sleepAthkarEnabled = sleepAthkarReminder,
                    sleepAthkarTime = sleepAthkarTime,
                    sleepAthkarText = sleepAthkarCustomText,
                    dailyAyahEnabled = dailyAyahReminderEnabled,
                    dailyAyahTime = dailyAyahTime,
                    dailyHadithEnabled = dailyHadithReminderEnabled,
                    dailyHadithTime = dailyHadithTime,
                    dailyQuoteEnabled = dailyQuoteReminderEnabled,
                    dailyQuoteTime = dailyQuoteTime,
                    dailyWisdomEnabled = dailyWisdomReminderEnabled,
                    dailyWisdomTime = dailyWisdomTime,
                    perPrayerIqamaConfigs = perPrayerIqamaConfigs,
                    perPrayerPreAdhanDuas = perPrayerPreAdhanDuas,
                    defaultPreAdhanSoundId = if (adhanReminderSoundEnabled) adhanReminderSoundId else prePrayerSoundType,
                    defaultIqamaSoundId = iqamaSoundType,
                    soundUrlsById = adhanAudiosList.associate { it.id to it.audioUrl },
                    postPrayerAudioEnabled = postPrayerAudioEnabled,
                    postPrayerAthkarSoundId = postPrayerAthkarSound,
                    morningAthkarSoundEnabled = morningAthkarSoundEnabled,
                    morningAthkarSoundId = morningAthkarSound,
                    eveningAthkarSoundEnabled = eveningAthkarSoundEnabled,
                    eveningAthkarSoundId = eveningAthkarSound,
                    wakeupAthkarSoundEnabled = wakeupAthkarSoundEnabled,
                    wakeupAthkarSoundId = wakeupAthkarSound,
                    sleepAthkarSoundEnabled = sleepAthkarSoundEnabled,
                    sleepAthkarSoundId = sleepAthkarSound,
                    surahReminders = surahReminders,
                    specialOccasions = specialOccasions,
                    perPrayerAdhanSounds = mapOf(
                        PrayerType.FAJR to fajrAdhanSound,
                        PrayerType.DHUHR to dhuhrAdhanSound,
                        PrayerType.ASR to asrAdhanSound,
                        PrayerType.MAGHRIB to maghribAdhanSound,
                        PrayerType.ISHA to ishaAdhanSound
                    ),
                    defaultAdhanSoundId = selectedMuadhin,
                    salawatEnabled = salawatReminderEnabled,
                    salawatMode = salawatMode,
                    salawatIntervalMinutes = salawatInterval,
                    salawatTime = salawatTime,
                    salawatSoundId = salawatSoundType,
                    fridayFirstAdhanEnabled = fridayFirstAdhanEnabled,
                    fridayFirstTimeMode = fridayFirstTimeMode,
                    fridayFirstAdhanMinutesBefore = fridayFirstAdhanMinutesBefore,
                    fridayFirstAdhanMinutesAfterDhuhr = fridayFirstAdhanMinutesAfterDhuhr,
                    fridayFirstAdhanTime = fridayFirstAdhanTime,
                    fridayFirstAdhanSoundId = fridayFirstAdhanSound,
                    fridaySecondAdhanEnabled = fridaySecondAdhanEnabled,
                    fridaySecondAdhanMinutes = fridaySecondAdhanMinutes,
                    fridaySecondAdhanSoundId = fridaySecondAdhanSound,
                    fridaySalawatEnabled = fridaySalawatEnabled,
                    fridaySalawatMode = fridaySalawatMode,
                    fridaySalawatMinutesAfterFirst = fridaySalawatMinutesAfterFirst,
                    fridaySalawatTime = fridaySalawatTime,
                    fridayPreDuaEnabled = fridayPreDuaEnabled,
                    fridayPreDuaMinutesBefore = fridayPreDuaMinutesBefore,
                    fridayPreDuaText = fridayPreDuaText,
                    fridayPreDuaSoundId = fridayPreDuaSoundId,
                    fridayIqamaEnabled = fridayIqamaEnabled,
                    fridayIqamaMinutesAfter = fridayIqamaMinutesAfter,
                    fridayIqamaText = fridayIqamaText,
                    fridayIqamaSoundId = fridayIqamaSoundId,
                    fridayPostAthkarEnabled = fridayPostAthkarEnabled,
                    fridayPostAthkarDelayMinutes = fridayPostAthkarDelayMinutes,
                    fridayPostAthkarText = fridayPostAthkarText,
                    fridayPostAthkarSoundEnabled = fridayPostAthkarSoundEnabled,
                    fridayPostAthkarSoundId = fridayPostAthkarSoundId
                )
            }

            // Scheduled notifications check for Daily Inspiration, Pre/At/Post Adhan, Morning/Evening/Wakeup/Sleep Athkar, Special Occasions & Custom Reminders
            LaunchedEffect(
                isAccountAuthenticated,
                dailyInspirationTime,
                dailyAyahReminderEnabled, dailyQuoteReminderEnabled, dailyWisdomReminderEnabled, dailyHadithReminderEnabled,
                dailyAyahTime, dailyQuoteTime, dailyWisdomTime, dailyHadithTime,
                morningAthkarReminder, morningAthkarTime, morningAthkarCustomText, morningAthkarSoundEnabled, morningAthkarSound,
                eveningAthkarReminder, eveningAthkarTime, eveningAthkarCustomText, eveningAthkarSoundEnabled, eveningAthkarSound,
                wakeupAthkarReminder, wakeupAthkarTime, wakeupAthkarCustomText, wakeupAthkarSoundEnabled, wakeupAthkarSound,
                sleepAthkarReminder, sleepAthkarTime, sleepAthkarCustomText, sleepAthkarSoundEnabled, sleepAthkarSound,
                specialOccasions, hijriAdjustment, hijriCalendarType, calcMethod, digitType, timeFormat,
                prayerTimes, selectedCity,
                adhanReminderSoundEnabled, adhanReminderSoundId, preAdhanSoundEnabled, prePrayerBigMsg, prePrayerSoundType, prePrayerMinsBefore, prePrayerDuaCustomText,
                atAdhanSoundEnabled, adhanNotificationMode, fajrAdhanSound, dhuhrAdhanSound, asrAdhanSound, maghribAdhanSound, ishaAdhanSound,
                iqamaReminderEnabled, iqamaMinutesAfter, iqamaSoundType,
                perPrayerIqamaConfigs, perPrayerPreAdhanDuas, adhanAudiosList,
                postPrayerAthkarEnabled, postPrayerDelayMinutes, postPrayerCustomText, postPrayerAudioEnabled, postPrayerAthkarSound,
                creatorPhoneReminders, surahReminders,
                fridayFirstAdhanEnabled, fridayFirstTimeMode, fridayFirstAdhanMinutesBefore, fridayFirstAdhanMinutesAfterDhuhr, fridayFirstAdhanTime, fridayFirstAdhanSound,
                fridaySecondAdhanEnabled, fridaySecondAdhanMinutes, fridaySecondAdhanSound,
                fridaySalawatEnabled, fridaySalawatMode, fridaySalawatMinutesAfterFirst, fridaySalawatTime,
                fridayPreDuaEnabled, fridayPreDuaMinutesBefore, fridayPreDuaText, fridayPreDuaSoundId,
                fridayIqamaEnabled, fridayIqamaMinutesAfter, fridayIqamaText, fridayIqamaSoundId,
                fridayPostAthkarEnabled, fridayPostAthkarDelayMinutes, fridayPostAthkarText, fridayPostAthkarSoundEnabled, fridayPostAthkarSoundId,
                salawatSoundType
            ) {
                if (!isAccountAuthenticated) return@LaunchedEffect
                val guardPrefs = applicationContext.getSharedPreferences("deeni_notif_guard", android.content.Context.MODE_PRIVATE)
                val dayFmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                fun parseMins(hhmm: String): Int? {
                    val parts = DigitFormatter.format(hhmm, "western").split(":")
                    val h = parts.getOrNull(0)?.toIntOrNull() ?: return null
                    val m = parts.getOrNull(1)?.toIntOrNull() ?: return null
                    if (h !in 0..23 || m !in 0..59) return null
                    return h * 60 + m
                }
                fun resolveCustomUrl(soundId: String): String? {
                    val customAudio = adhanAudiosList.find { it.id == soundId }
                    return customAudio?.audioUrl?.takeIf {
                        soundId.startsWith("custom_snd_") || !it.startsWith("android.resource://")
                    }
                }
                fun playScheduledAlertSound(soundId: String, forAthkar: Boolean = false) {
                    val normalizedId = com.example.data.local.AlertSoundsCatalog.normalizeSoundId(
                        soundId,
                        if (forAthkar) "raw_athkar_wakeup" else "raw_adhan_fajr_afasy"
                    )
                    if (normalizedId == "vibrate_only" || normalizedId == "silent") return
                    val customUrl = resolveCustomUrl(normalizedId)
                    if (forAthkar) {
                        smartVoiceManager.playAthkarAlertSound(normalizedId, customUrl, useAlarmUsage = true)
                    } else {
                        smartVoiceManager.playAdhanReminderSound(normalizedId, customUrl, useAlarmUsage = true)
                    }
                }
                while (true) {
                    val cal = Calendar.getInstance()
                    val nowMins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
                    val todayKey = dayFmt.format(cal.time)
                    val hijriNow = PrayerTimeCalculator.getHijriDateForCity(
                        date = cal.time,
                        city = selectedCity,
                        method = calcMethod,
                        hijriCalendarType = hijriCalendarType,
                        adjustmentDays = hijriAdjustment
                    )
                    val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)

                    // 1. Automatic Daily Inspiration Reminder (each of the 4 types respects its toggle and custom time)
                    com.example.data.local.DailyInspirationType.entries.forEach { type ->
                        val typeEnabled = when (type) {
                            com.example.data.local.DailyInspirationType.AYAH -> dailyAyahReminderEnabled
                            com.example.data.local.DailyInspirationType.HADITH -> dailyHadithReminderEnabled
                            com.example.data.local.DailyInspirationType.QUOTE -> dailyQuoteReminderEnabled
                            com.example.data.local.DailyInspirationType.WISDOM -> dailyWisdomReminderEnabled
                        }
                        val typeTime = when (type) {
                            com.example.data.local.DailyInspirationType.AYAH -> dailyAyahTime
                            com.example.data.local.DailyInspirationType.HADITH -> dailyHadithTime
                            com.example.data.local.DailyInspirationType.QUOTE -> dailyQuoteTime
                            com.example.data.local.DailyInspirationType.WISDOM -> dailyWisdomTime
                        }
                        val typeTargetMins = parseMins(typeTime)
                        if (typeEnabled && typeTargetMins != null && nowMins in typeTargetMins..(typeTargetMins + 2)) {
                            val guardKey = "sched_daily_auto_${type.id}_${typeTime}_$todayKey"
                            if (!guardPrefs.getBoolean(guardKey, false)) {
                                val item = com.example.data.local.DailyInspirationDataset.getTodayItem(type)
                                prayerNotificationManager.showDailyInspirationNotification(
                                    notificationId = ReminderDeepLink.NOTIFICATION_ID_DAILY_BASE + type.ordinal,
                                    title = "${type.titleAr}: ${item.titleAr}",
                                    body = ReminderDeepLink.formatFullDailyBody(item, digitType),
                                    type = type,
                                    itemId = item.id
                                )
                                guardPrefs.edit().putBoolean(guardKey, true).apply()
                            }
                        }
                    }

                    // 2. Morning, Evening, Wakeup, and Sleep Athkar with custom editable texts and optional audio notifications
                    val athkarSchedules = listOf(
                        listOf("morning", morningAthkarReminder.toString(), morningAthkarTime, "تذكير أذكار الصباح ☀️", morningAthkarCustomText, "2101", morningAthkarSoundEnabled.toString(), morningAthkarSound),
                        listOf("evening", eveningAthkarReminder.toString(), eveningAthkarTime, "تذكير أذكار المساء 🌙", eveningAthkarCustomText, "2102", eveningAthkarSoundEnabled.toString(), eveningAthkarSound),
                        listOf("wakeup", wakeupAthkarReminder.toString(), wakeupAthkarTime, "تذكير أذكار الاستيقاظ 🌅", wakeupAthkarCustomText, PrayerNotificationManager.NOTIFICATION_ID_WAKEUP_ATHKAR.toString(), wakeupAthkarSoundEnabled.toString(), wakeupAthkarSound),
                        listOf("sleep", sleepAthkarReminder.toString(), sleepAthkarTime, "تذكير أذكار النوم 🌌", sleepAthkarCustomText, PrayerNotificationManager.NOTIFICATION_ID_SLEEP_ATHKAR.toString(), sleepAthkarSoundEnabled.toString(), sleepAthkarSound)
                    )
                    athkarSchedules.forEach { row ->
                        val id = row[0]
                        val enabled = row[1].toBoolean()
                        val targetTime = row[2]
                        val title = row[3]
                        val body = row[4]
                        val notifId = row[5].toInt()
                        val soundEnabled = row[6].toBoolean()
                        val soundId = row[7]
                        val targetMins = parseMins(targetTime)
                        val guardKey = "sched_athkar_${id}_${targetTime}_$todayKey"
                        if (enabled && targetMins != null && nowMins in targetMins..(targetMins + 2) && !guardPrefs.getBoolean(guardKey, false)) {
                            prayerNotificationManager.showAthkarReminderNotification(
                                notificationId = notifId,
                                title = title,
                                body = DigitFormatter.format(body, digitType),
                                withAudioStopAction = soundEnabled,
                                athkarCategoryId = ReminderDeepLink.athkarCategoryForNotificationId(notifId),
                                replaySoundId = if (soundEnabled) soundId else null,
                                replaySoundUrl = if (soundEnabled) resolveCustomUrl(soundId) else null
                            )
                            if (soundEnabled) {
                                playScheduledAlertSound(soundId, forAthkar = true)
                            }
                            guardPrefs.edit().putBoolean(guardKey, true).apply()
                        }
                    }

                    // 3. Special Occasions & Voluntary Fasting Alerts
                    specialOccasions.forEachIndexed { idx, occ ->
                        val pickedDateMillis = occ.dateMillis
                        val isOccasionToday = if (pickedDateMillis != null && pickedDateMillis > 0L) {
                            val pickedCal = Calendar.getInstance().apply { timeInMillis = pickedDateMillis }
                            pickedCal.get(Calendar.YEAR) == cal.get(Calendar.YEAR) &&
                                pickedCal.get(Calendar.MONTH) == cal.get(Calendar.MONTH) &&
                                pickedCal.get(Calendar.DAY_OF_MONTH) == cal.get(Calendar.DAY_OF_MONTH)
                        } else {
                            when (occ.id) {
                                "occ_white_days" -> hijriNow.day in setOf(13, 14, 15)
                                "occ_eid_fitr" -> hijriNow.month == 10 && hijriNow.day == 1
                                "occ_eid_adha" -> hijriNow.month == 12 && hijriNow.day == 10
                                "occ_arafah" -> hijriNow.month == 12 && hijriNow.day == 9
                                "occ_ashura" -> hijriNow.month == 1 && (hijriNow.day == 9 || hijriNow.day == 10)
                                "occ_mon_thu" -> dayOfWeek == Calendar.MONDAY || dayOfWeek == Calendar.THURSDAY
                                "occ_shawwal_six" -> hijriNow.month == 10 && hijriNow.day in 2..29
                                else -> true
                            }
                        }
                        val targetMins = parseMins(occ.time)
                        val guardKey = "sched_occ_${occ.id}_${occ.time}_$todayKey"
                        if (occ.isEnabled && isOccasionToday && targetMins != null && nowMins in targetMins..(targetMins + 2) && !guardPrefs.getBoolean(guardKey, false)) {
                            prayerNotificationManager.showSpecialOccasionNotification(
                                notificationId = 2400 + idx,
                                title = occ.titleAr,
                                body = DigitFormatter.format("${occ.subtitleAr} • ${occ.dateDescAr}", digitType),
                                replaySoundId = occ.soundId,
                                replaySoundUrl = resolveCustomUrl(occ.soundId)
                            )
                            playScheduledAlertSound(occ.soundId)
                            guardPrefs.edit().putBoolean(guardKey, true).apply()
                        }
                    }

                    // 4. Pre-Adhan (قبل الأذان), At-Adhan (عند الأذان), and Post-Adhan (بعد الأذان: الإقامة + أذكار ما بعد الصلاة)
                    val pt = prayerTimes
                    if (pt != null) {
                        val nowMillis = cal.timeInMillis
                        val remMins = prePrayerMinsBefore.coerceIn(1, 60)
                        val iqamaMins = iqamaMinutesAfter.coerceIn(1, 45)
                        val postDelay = postPrayerDelayMinutes.coerceIn(1, 60)
                        val preAdhanActive = adhanReminderSoundEnabled || preAdhanSoundEnabled || prePrayerBigMsg
                        val cityZone = java.util.TimeZone.getTimeZone(PrayerTimeCalculator.formatGmtZoneId(selectedCity.timezoneOffsetHours))
                        val timeFmt = (if (timeFormat == "24h") java.text.SimpleDateFormat("HH:mm", java.util.Locale.US)
                        else java.text.SimpleDateFormat("hh:mm a", java.util.Locale("ar"))).apply {
                            timeZone = cityZone
                        }

                        val dailyPrayers = listOf(
                            PrayerType.FAJR to pt.fajr,
                            PrayerType.DHUHR to pt.dhuhr,
                            PrayerType.ASR to pt.asr,
                            PrayerType.MAGHRIB to pt.maghrib,
                            PrayerType.ISHA to pt.isha
                        )

                        dailyPrayers.forEach { (pType, pMillis) ->
                            val pTimeFormatted = DigitFormatter.format(timeFmt.format(Date(pMillis)), digitType)

                            val isFridayDhuhr = (dayOfWeek == Calendar.FRIDAY && pType == PrayerType.DHUHR)
                            val fridayReminderActive = fridayFirstAdhanEnabled || fridaySecondAdhanEnabled
                            val suppressDhuhrOnFriday = isFridayDhuhr && fridayReminderActive

                            // 4a. تذكير قبل الأذان (مخصص لكل صلاة — يُوقف للظهر يوم الجمعة عند تفعيل تذكير الجمعة)
                            val preCfg = perPrayerPreAdhanDuas[pType]
                            val effectivePreActive = preCfg?.enabled ?: preAdhanActive
                            val effectivePreMins = (preCfg?.minutesBefore ?: remMins).coerceIn(1, 60)
                            val effectivePreText = (preCfg?.duaTextAr ?: prePrayerDuaCustomText).trim()
                            val effectivePreSound = preCfg?.soundId
                                ?: if (adhanReminderSoundEnabled) adhanReminderSoundId else prePrayerSoundType
                            // 4a. تذكير قبل الأذان (مخصص لكل صلاة — لا يعمل للظهر يوم الجمعة أبداً)
                            if (effectivePreActive && !isFridayDhuhr) {
                                val reminderAtMillis = pMillis - (effectivePreMins * 60_000L)
                                val guardKey = "sched_adhan_rem_${pType.name}_${effectivePreMins}_$todayKey"
                                if (nowMillis in reminderAtMillis..(reminderAtMillis + 90_000L) &&
                                    !guardPrefs.getBoolean(guardKey, false)
                                ) {
                                    val minsText = DigitFormatter.format(effectivePreMins.toString(), digitType)
                                    val duaSuffix = effectivePreText.takeIf { it.isNotEmpty() }?.let { "\n$it" }.orEmpty()
                                    prayerNotificationManager.showAdhanReminderNotification(
                                        title = "🔔 تذكير قبل الأذان • ${pType.arName}",
                                        message = "اللهُ أَكْبَرُ • اقترب موعد أذان ${pType.arName} بعد $minsText دقائق ($pTimeFormatted) في ${selectedCity.nameAr}$duaSuffix",
                                        replaySoundId = effectivePreSound,
                                        replaySoundUrl = resolveCustomUrl(effectivePreSound)
                                    )
                                    playScheduledAlertSound(effectivePreSound)
                                    guardPrefs.edit().putBoolean(guardKey, true).apply()
                                }
                            }

                            // 4b. تنبيه عند الأذان (يُوقف للظهر يوم الجمعة عند تفعيل تذكير الجمعة)
                            if (atAdhanSoundEnabled && !suppressDhuhrOnFriday) {
                                val guardKey = "sched_at_adhan_${pType.name}_$todayKey"
                                if (nowMillis in pMillis..(pMillis + 90_000L) &&
                                    !guardPrefs.getBoolean(guardKey, false)
                                ) {
                                    val prayerAdhanSound = when (pType) {
                                        PrayerType.FAJR -> fajrAdhanSound
                                        PrayerType.DHUHR -> dhuhrAdhanSound
                                        PrayerType.ASR -> asrAdhanSound
                                        PrayerType.MAGHRIB -> maghribAdhanSound
                                        PrayerType.ISHA -> ishaAdhanSound
                                        else -> selectedMuadhin
                                    }.let { if (it.isBlank() || it == "default") selectedMuadhin else it }
                                    val adhanUrl = resolveCustomUrl(prayerAdhanSound)
                                    val muadhinLabel = adhanAudiosList.find { it.id == prayerAdhanSound }?.nameAr.orEmpty()
                                    val isFull = adhanNotificationMode == "fullscreen"
                                    audioPlayerManager.stopAudio()
                                    smartVoiceManager.stop()
                                    val startedSvc = com.example.data.services.AdhanAlertForegroundService.startAdhan(
                                        context = applicationContext,
                                        prayerName = pType.arName,
                                        prayerTime = pTimeFormatted,
                                        cityName = selectedCity.nameAr,
                                        muadhinName = muadhinLabel,
                                        prayerTypeName = pType.name,
                                        isFullScreenMode = isFull,
                                        soundId = prayerAdhanSound,
                                        soundUrl = adhanUrl
                                    )
                                    if (!startedSvc) {
                                        prayerNotificationManager.showAdhanAlertNotification(
                                            prayerName = pType.arName,
                                            prayerTime = pTimeFormatted,
                                            cityName = selectedCity.nameAr,
                                            isFullScreenMode = isFull,
                                            muadhinName = muadhinLabel,
                                            soundId = prayerAdhanSound,
                                            soundUrl = adhanUrl,
                                            prayerTypeName = pType.name,
                                            audioStartedByService = false
                                        )
                                        if (!isFull) {
                                            playScheduledAlertSound(prayerAdhanSound)
                                        }
                                    }
                                    if (isFull) {
                                        com.example.data.services.AdhanAlertForegroundService.launchFullScreenActivity(
                                            context = this@MainActivity,
                                            prayerName = pType.arName,
                                            prayerTime = pTimeFormatted,
                                            cityName = selectedCity.nameAr,
                                            muadhinName = muadhinLabel,
                                            prayerTypeName = pType.name,
                                            soundId = prayerAdhanSound,
                                            soundUrl = adhanUrl,
                                            audioStartedByService = startedSvc
                                        )
                                    }
                                    guardPrefs.edit().putBoolean(guardKey, true).apply()
                                }
                            }

                            // 4b-Friday. سلسلة الجمعة الكاملة: دعاء قبل الأول → الأذان الأول → صلاة على النبي (اختياري) → الأذان الثاني → الإقامة
                            val iqamaCfg = perPrayerIqamaConfigs[pType]
                            val effectiveIqamaActive = iqamaCfg?.enabled ?: iqamaReminderEnabled
                            val effectiveIqamaMins = (iqamaCfg?.minutesAfter ?: iqamaMins).coerceIn(1, 45)
                            val effectiveIqamaSound = iqamaCfg?.soundId ?: iqamaSoundType
                            val effectiveIqamaCustom = iqamaCfg?.customTextAr.orEmpty().trim()
                            if (isFridayDhuhr && fridayReminderActive) {
                                val friPreMins = fridayPreDuaMinutesBefore.coerceIn(1, 60)
                                val friPreText = fridayPreDuaText.trim()
                                    .ifBlank { com.example.data.local.DEFAULT_PRE_ADHAN_DUA_TEXT }
                                val friPreSound = com.example.data.local.AlertSoundsCatalog.normalizeSoundId(
                                    fridayPreDuaSoundId,
                                    "raw_adhan_fajr_afasy"
                                )
                                val friIqamaMins = fridayIqamaMinutesAfter.coerceIn(1, 60)
                                val friIqamaCustom = fridayIqamaText.trim()
                                val friIqamaSound = com.example.data.local.AlertSoundsCatalog.normalizeSoundId(
                                    fridayIqamaSoundId,
                                    "raw_adhan_fajr_khashi"
                                )
                                val friPostMins = fridayPostAthkarDelayMinutes.coerceIn(1, 60)
                                val friPostText = fridayPostAthkarText.trim()
                                    .ifBlank { "أَسْتَغْفِرُ اللهَ (ثلاثاً) • اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ" }
                                val friPostSound = if (fridayPostAthkarSoundEnabled) {
                                    com.example.data.local.AlertSoundsCatalog.normalizeSoundId(
                                        fridayPostAthkarSoundId,
                                        "raw_athkar_after_prayer_alafasy"
                                    )
                                } else ""

                                val friTimes = ReminderAlarmScheduler.computeFridayScheduleTimes(
                                    dhuhrMillisOnFriday = pMillis,
                                    cityZone = cityZone,
                                    fridayFirstEnabled = fridayFirstAdhanEnabled,
                                    fridayFirstTimeMode = fridayFirstTimeMode,
                                    fridayFirstMinutesBefore = fridayFirstAdhanMinutesBefore,
                                    fridayFirstMinutesAfterDhuhr = fridayFirstAdhanMinutesAfterDhuhr,
                                    fridayFirstExactTime = fridayFirstAdhanTime,
                                    fridaySecondEnabled = fridaySecondAdhanEnabled,
                                    fridaySecondMinutesAfterFirst = fridaySecondAdhanMinutes,
                                    preAdhanDuaEnabled = fridayPreDuaEnabled,
                                    preAdhanDuaMinutesBefore = friPreMins,
                                    iqamaEnabled = fridayIqamaEnabled,
                                    iqamaMinutesAfter = friIqamaMins,
                                    postAthkarEnabled = fridayPostAthkarEnabled,
                                    postAthkarDelayMinutes = friPostMins,
                                    fridaySalawatEnabled = fridaySalawatEnabled,
                                    fridaySalawatMode = fridaySalawatMode,
                                    fridaySalawatMinutesAfterFirst = fridaySalawatMinutesAfterFirst,
                                    fridaySalawatExactTime = fridaySalawatTime
                                )

                                // دعاء قبل أذان الجمعة
                                friTimes.preAdhanDuaMillis?.let { friPreAt ->
                                    val preGuardKey = "sched_friday_pre_dua_$todayKey"
                                    if (nowMillis in friPreAt..(friPreAt + 90_000L) &&
                                        !guardPrefs.getBoolean(preGuardKey, false)
                                    ) {
                                        val minsText = DigitFormatter.format(friPreMins.toString(), digitType)
                                        val firstFmt = friTimes.firstAdhanMillis?.let {
                                            DigitFormatter.format(timeFmt.format(Date(it)), digitType)
                                        }.orEmpty()
                                        val duaSuffix = friPreText.takeIf { it.isNotEmpty() }?.let { "\n$it" }.orEmpty()
                                        prayerNotificationManager.showAdhanReminderNotification(
                                            title = "🔔 تذكير دعاء قبل الأذان • الجمعة",
                                            message = "اللهُ أَكْبَرُ • اقترب موعد أذان الجمعة بعد $minsText دقائق ($firstFmt) في ${selectedCity.nameAr}$duaSuffix",
                                            replaySoundId = friPreSound,
                                            replaySoundUrl = resolveCustomUrl(friPreSound)
                                        )
                                        playScheduledAlertSound(friPreSound)
                                        guardPrefs.edit().putBoolean(preGuardKey, true).apply()
                                    }
                                }

                                // الأذان الأول للجمعة (بدون تشغيل صلاة على النبي تلقائياً)
                                friTimes.firstAdhanMillis?.let { firstAtMillis ->
                                    val firstGuardKey = "sched_friday_first_$todayKey"
                                    if (nowMillis in firstAtMillis..(firstAtMillis + 90_000L) &&
                                        !guardPrefs.getBoolean(firstGuardKey, false)
                                    ) {
                                        val firstTimeFmt = DigitFormatter.format(timeFmt.format(Date(firstAtMillis)), digitType)
                                        val firstSound = com.example.data.local.AlertSoundsCatalog.normalizeSoundId(
                                            fridayFirstAdhanSound,
                                            "raw_adhan_nasser_qatami"
                                        )
                                        val firstUrl = resolveCustomUrl(firstSound)
                                        val firstMuadhinLabel = adhanAudiosList.find { it.id == firstSound }?.nameAr.orEmpty()
                                        val isFull = adhanNotificationMode == "fullscreen"
                                        audioPlayerManager.stopAudio()
                                        smartVoiceManager.stop()
                                        val startedSvc = com.example.data.services.AdhanAlertForegroundService.startAdhan(
                                            context = applicationContext,
                                            prayerName = "أذان الجمعة الأول",
                                            prayerTime = firstTimeFmt,
                                            cityName = selectedCity.nameAr,
                                            muadhinName = firstMuadhinLabel,
                                            prayerTypeName = com.example.data.services.AdhanTextCatalog.TYPE_FRIDAY_FIRST,
                                            isFullScreenMode = isFull,
                                            soundId = firstSound,
                                            soundUrl = firstUrl
                                        )
                                        if (!startedSvc) {
                                            prayerNotificationManager.showAdhanAlertNotification(
                                                prayerName = "أذان الجمعة الأول",
                                                prayerTime = firstTimeFmt,
                                                cityName = selectedCity.nameAr,
                                                isFullScreenMode = isFull,
                                                muadhinName = firstMuadhinLabel,
                                                soundId = firstSound,
                                                soundUrl = firstUrl,
                                                prayerTypeName = com.example.data.services.AdhanTextCatalog.TYPE_FRIDAY_FIRST,
                                                audioStartedByService = false
                                            )
                                            if (!isFull) {
                                                playScheduledAlertSound(firstSound)
                                            }
                                        }
                                        if (isFull) {
                                            com.example.data.services.AdhanAlertForegroundService.launchFullScreenActivity(
                                                context = this@MainActivity,
                                                prayerName = "أذان الجمعة الأول",
                                                prayerTime = firstTimeFmt,
                                                cityName = selectedCity.nameAr,
                                                muadhinName = firstMuadhinLabel,
                                                prayerTypeName = com.example.data.services.AdhanTextCatalog.TYPE_FRIDAY_FIRST,
                                                soundId = firstSound,
                                                soundUrl = firstUrl,
                                                audioStartedByService = startedSvc
                                            )
                                        }
                                        guardPrefs.edit().putBoolean(firstGuardKey, true).apply()
                                    }
                                }

                                // الأذان الثاني للجمعة (بعد الأذان الأول بالمدة المختارة)
                                friTimes.secondAdhanMillis?.let { secondAtMillis ->
                                    val secondGuardKey = "sched_friday_second_$todayKey"
                                    if (nowMillis in secondAtMillis..(secondAtMillis + 90_000L) &&
                                        !guardPrefs.getBoolean(secondGuardKey, false)
                                    ) {
                                        val secondTimeFmt = DigitFormatter.format(timeFmt.format(Date(secondAtMillis)), digitType)
                                        val secondSound = com.example.data.local.AlertSoundsCatalog.normalizeSoundId(
                                            fridaySecondAdhanSound,
                                            "raw_adhan_complete"
                                        )
                                        val secondUrl = resolveCustomUrl(secondSound)
                                        val secondMuadhinLabel = adhanAudiosList.find { it.id == secondSound }?.nameAr.orEmpty()
                                        val isFull = adhanNotificationMode == "fullscreen"
                                        audioPlayerManager.stopAudio()
                                        smartVoiceManager.stop()
                                        val startedSvc = com.example.data.services.AdhanAlertForegroundService.startAdhan(
                                            context = applicationContext,
                                            prayerName = "أذان الجمعة الثاني",
                                            prayerTime = secondTimeFmt,
                                            cityName = selectedCity.nameAr,
                                            muadhinName = secondMuadhinLabel,
                                            prayerTypeName = com.example.data.services.AdhanTextCatalog.TYPE_FRIDAY_SECOND,
                                            isFullScreenMode = isFull,
                                            soundId = secondSound,
                                            soundUrl = secondUrl
                                        )
                                        if (!startedSvc) {
                                            prayerNotificationManager.showAdhanAlertNotification(
                                                prayerName = "أذان الجمعة الثاني",
                                                prayerTime = secondTimeFmt,
                                                cityName = selectedCity.nameAr,
                                                isFullScreenMode = isFull,
                                                muadhinName = secondMuadhinLabel,
                                                soundId = secondSound,
                                                soundUrl = secondUrl,
                                                prayerTypeName = com.example.data.services.AdhanTextCatalog.TYPE_FRIDAY_SECOND,
                                                audioStartedByService = false
                                            )
                                            if (!isFull) {
                                                playScheduledAlertSound(secondSound)
                                            }
                                        }
                                        if (isFull) {
                                            com.example.data.services.AdhanAlertForegroundService.launchFullScreenActivity(
                                                context = this@MainActivity,
                                                prayerName = "أذان الجمعة الثاني",
                                                prayerTime = secondTimeFmt,
                                                cityName = selectedCity.nameAr,
                                                muadhinName = secondMuadhinLabel,
                                                prayerTypeName = com.example.data.services.AdhanTextCatalog.TYPE_FRIDAY_SECOND,
                                                soundId = secondSound,
                                                soundUrl = secondUrl,
                                                audioStartedByService = startedSvc
                                            )
                                        }
                                        guardPrefs.edit().putBoolean(secondGuardKey, true).apply()
                                    }
                                }

                                // الإقامة بعد الأذان الثاني للجمعة
                                friTimes.iqamaMillis?.let { friIqamaAt ->
                                    val friIqamaGuardKey = "sched_friday_iqama_$todayKey"
                                    if (nowMillis in friIqamaAt..(friIqamaAt + 90_000L) &&
                                        !guardPrefs.getBoolean(friIqamaGuardKey, false)
                                    ) {
                                        val minsText = DigitFormatter.format(friIqamaMins.toString(), digitType)
                                        val customSuffix = friIqamaCustom.takeIf { it.isNotEmpty() }?.let { "\n$it" }.orEmpty()
                                        prayerNotificationManager.showAthkarReminderNotification(
                                            notificationId = 2300 + PrayerType.DHUHR.ordinal,
                                            title = "🕌 تذكير بعد الأذان • إقامة الجمعة",
                                            body = "مضى $minsText دقائق على الأذان — حان وقت إقامة صلاة الجمعة$customSuffix",
                                            withAudioStopAction = friIqamaSound != "vibrate_only",
                                            replaySoundId = friIqamaSound,
                                            replaySoundUrl = resolveCustomUrl(friIqamaSound)
                                        )
                                        playScheduledAlertSound(friIqamaSound)
                                        guardPrefs.edit().putBoolean(friIqamaGuardKey, true).apply()
                                    }
                                }

                                // أذكار ما بعد صلاة الجمعة (مرة واحدة بعد الأذان الثاني)
                                friTimes.postAthkarMillis?.let { friPostAt ->
                                    val friPostGuardKey = "sched_friday_post_athkar_$todayKey"
                                    if (nowMillis in friPostAt..(friPostAt + 90_000L) &&
                                        !guardPrefs.getBoolean(friPostGuardKey, false)
                                    ) {
                                        val hasAudio = friPostSound.isNotBlank() &&
                                            friPostSound != "vibrate_only" &&
                                            friPostSound != com.example.data.local.AlertSoundsCatalog.SILENT_SOUND_ID
                                        prayerNotificationManager.showAthkarReminderNotification(
                                            notificationId = 2200 + PrayerType.DHUHR.ordinal,
                                            title = "📿 أذكار ما بعد صلاة الجمعة",
                                            body = DigitFormatter.format(friPostText, digitType),
                                            withAudioStopAction = hasAudio,
                                            athkarCategoryId = ReminderDeepLink.CATEGORY_POST_PRAYER,
                                            replaySoundId = if (hasAudio) friPostSound else null,
                                            replaySoundUrl = if (hasAudio) resolveCustomUrl(friPostSound) else null
                                        )
                                        if (hasAudio) {
                                            playScheduledAlertSound(friPostSound, forAthkar = true)
                                        }
                                        guardPrefs.edit().putBoolean(friPostGuardKey, true).apply()
                                    }
                                }
                            }

                            // 4c. تذكير بعد الأذان (الإقامة - مخصصة لكل صلاة — لا تعمل للظهر يوم الجمعة أبداً)
                            if (effectiveIqamaActive && !isFridayDhuhr) {
                                val iqamaAtMillis = pMillis + (effectiveIqamaMins * 60_000L)
                                val guardKey = "sched_iqama_${pType.name}_${effectiveIqamaMins}_$todayKey"
                                if (nowMillis in iqamaAtMillis..(iqamaAtMillis + 90_000L) &&
                                    !guardPrefs.getBoolean(guardKey, false)
                                ) {
                                    val minsText = DigitFormatter.format(effectiveIqamaMins.toString(), digitType)
                                    val customSuffix = effectiveIqamaCustom.takeIf { it.isNotEmpty() }?.let { "\n$it" }.orEmpty()
                                    prayerNotificationManager.showAthkarReminderNotification(
                                        notificationId = 2300 + pType.ordinal,
                                        title = "🕌 تذكير بعد الأذان • إقامة ${pType.arName}",
                                        body = "مضى $minsText دقائق على أذان ${pType.arName} — حان وقت الإقامة والصلاة$customSuffix",
                                        withAudioStopAction = effectiveIqamaSound != "vibrate_only",
                                        replaySoundId = effectiveIqamaSound,
                                        replaySoundUrl = resolveCustomUrl(effectiveIqamaSound)
                                    )
                                    playScheduledAlertSound(effectiveIqamaSound)
                                    guardPrefs.edit().putBoolean(guardKey, true).apply()
                                }
                            }

                            // 4d. تذكير بعد الأذان (أذكار ما بعد الصلاة — تُوقف للظهر يوم الجمعة عند تفعيل تذكير الجمعة)
                            if (postPrayerAthkarEnabled && !suppressDhuhrOnFriday) {
                                val postAtMillis = pMillis + (postDelay * 60_000L)
                                val guardKey = "sched_post_prayer_athkar_${pType.name}_${postDelay}_$todayKey"
                                if (nowMillis in postAtMillis..(postAtMillis + 90_000L) &&
                                    !guardPrefs.getBoolean(guardKey, false)
                                ) {
                                    prayerNotificationManager.showAthkarReminderNotification(
                                        notificationId = 2200 + pType.ordinal,
                                        title = "📿 أذكار ما بعد صلاة ${pType.arName}",
                                        body = DigitFormatter.format(postPrayerCustomText, digitType),
                                        withAudioStopAction = postPrayerAudioEnabled && postPrayerAthkarSound != "vibrate_only",
                                        athkarCategoryId = ReminderDeepLink.CATEGORY_POST_PRAYER,
                                        replaySoundId = if (postPrayerAudioEnabled) postPrayerAthkarSound else null,
                                        replaySoundUrl = if (postPrayerAudioEnabled) resolveCustomUrl(postPrayerAthkarSound) else null
                                    )
                                    if (postPrayerAudioEnabled) {
                                        playScheduledAlertSound(postPrayerAthkarSound, forAthkar = true)
                                    }
                                    guardPrefs.edit().putBoolean(guardKey, true).apply()
                                }
                            }
                        }
                    }

                    // 5. Creator Studio Phone Reminders (تذكيرات الهاتف المخصصة من صانع التطبيق)
                    creatorPhoneReminders.forEachIndexed { idx, rem ->
                        val targetMins = parseMins(rem.timeHHmm)
                        val guardKey = "sched_creator_rem_${rem.id}_${rem.timeHHmm}_$todayKey"
                        if (rem.isEnabled && targetMins != null && nowMins in targetMins..(targetMins + 2) &&
                            !guardPrefs.getBoolean(guardKey, false)
                        ) {
                            prayerNotificationManager.showAthkarReminderNotification(
                                notificationId = 2600 + idx,
                                title = rem.titleAr,
                                body = DigitFormatter.format(rem.messageAr, digitType),
                                withAudioStopAction = true
                            )
                            if (rem.audioUrl.isNotBlank()) {
                                audioPlayerManager.playAudio(
                                    url = rem.audioUrl,
                                    title = rem.titleAr,
                                    subtitle = rem.soundNameAr,
                                    onFallback = { smartVoiceManager.playAdhanReminderSound("raw_adhan_fajr_afasy") }
                                )
                            } else {
                                smartVoiceManager.playAdhanReminderSound("raw_adhan_fajr_afasy")
                            }
                            guardPrefs.edit().putBoolean(guardKey, true).apply()
                        }
                    }

                    // 6. Surah Reminders (سورة الكهف كل جمعة وغيرها)
                    surahReminders.forEachIndexed { idx, surahRem ->
                        val targetMins = parseMins(surahRem.time)
                        val guardKey = "sched_surah_${surahRem.id}_${surahRem.time}_$todayKey"
                        if (surahRem.isEnabled && surahRem.isDueOnDate(
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH),
                                cal.get(Calendar.DAY_OF_MONTH),
                                dayOfWeek
                            ) &&
                            targetMins != null && nowMins in targetMins..(targetMins + 2) &&
                            !guardPrefs.getBoolean(guardKey, false)
                        ) {
                            val bodyText = buildString {
                                append("حان موعد ${surahRem.titleAr} (سورة ${surahRem.surahNameAr})")
                                if (surahRem.noteAr.isNotBlank()) {
                                    append("\n").append(surahRem.noteAr)
                                }
                            }
                            prayerNotificationManager.showSurahReminderNotification(
                                notificationId = PrayerNotificationManager.NOTIFICATION_ID_SURAH_BASE + idx,
                                title = "📖 تنبيه السورة • سورة ${surahRem.surahNameAr}",
                                body = DigitFormatter.format(bodyText, digitType),
                                surahNumber = surahRem.surahNumber,
                                replaySoundId = surahRem.soundId,
                                replaySoundUrl = resolveCustomUrl(surahRem.soundId)
                            )
                            playScheduledAlertSound(surahRem.soundId, forAthkar = true)
                            guardPrefs.edit().putBoolean(guardKey, true).apply()
                        }
                    }

                    kotlinx.coroutines.delay(30_000L)
                }
            }

            val currentDrawerDestination = remember(currentTab, currentSubScreen) {
                when (currentSubScreen) {
                    SubScreen.UNIFIED_QURAN_SUNNAH, SubScreen.SUNNAH_HADITH -> DrawerDestination.QURAN_AND_SUNNAH
                    SubScreen.UNIFIED_ADHAN_REMINDER, SubScreen.PRAYER_ADJUSTMENT -> DrawerDestination.ADHAN_AND_REMINDER
                    SubScreen.ALERTS_AND_REMINDERS, SubScreen.DAILY_INSPIRATION -> DrawerDestination.PRAYER_REMINDER
                    SubScreen.CREATOR_STUDIO -> DrawerDestination.CREATOR_STUDIO
                    SubScreen.MONTHLY_CALENDAR -> DrawerDestination.CALENDAR
                    SubScreen.ATHKAR_DUAS, SubScreen.HAJJ_UMRAH -> DrawerDestination.ATHKAR_DUAS
                    SubScreen.UNIFIED_INVENTIONS_BATTLES -> DrawerDestination.INVENTIONS_AND_BATTLES
                    SubScreen.UNIFIED_PROPHETS_TAWBAH -> DrawerDestination.PROPHETS_AND_TAWBAH
                    SubScreen.WORLD_PRAYER_TIMES, SubScreen.PILLARS_AND_PRAYERS -> DrawerDestination.PILLARS_AND_PRAYERS
                    SubScreen.UNIFIED_QUESTIONS -> DrawerDestination.QUESTIONS_RELIGIOUS_AND_GENERAL
                    SubScreen.ADVANCED_SETTINGS, SubScreen.WIDGETS_STUDIO -> DrawerDestination.SETTINGS
                    null -> when (currentTab) {
                        AppTab.HOME -> DrawerDestination.HOME
                        AppTab.ADHAN -> DrawerDestination.ADHAN_AND_REMINDER
                        AppTab.ATHKAR_DUAS -> DrawerDestination.ATHKAR_DUAS
                        AppTab.QIBLA -> DrawerDestination.QIBLA
                        AppTab.QURAN -> DrawerDestination.QURAN_AND_SUNNAH
                        AppTab.SETTINGS -> DrawerDestination.SETTINGS
                    }
                }
            }

            // Start salawat interval timer strictly when enabled (daily exact-time mode removed)
            LaunchedEffect(salawatReminderEnabled, salawatInterval, salawatSoundType, adhanAudiosList) {
                val selectedCustom = adhanAudiosList.find { it.id == salawatSoundType }
                val customUrl = selectedCustom?.audioUrl?.takeIf {
                    salawatSoundType.startsWith("custom_snd_") || !it.startsWith("android.resource://")
                }
                salawatReminderManager.startSalawatTimer(
                    intervalMinutes = if (salawatReminderEnabled) salawatInterval else 0,
                    soundType = salawatSoundType,
                    customAudioUrl = customUrl,
                    customSoundName = selectedCustom?.nameAr
                )
            }

            val checkNotificationEnabled: () -> Boolean = {
                val postNotifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                } else {
                    true
                }
                postNotifGranted && NotificationManagerCompat.from(applicationContext).areNotificationsEnabled()
            }

            var isGpsDetecting by remember { mutableStateOf(false) }
            var hasLocationPermission by remember {
                mutableStateOf(LocationHelper.hasLocationPermission(applicationContext))
            }
            var isLocationServiceEnabled by remember {
                mutableStateOf(LocationHelper.isLocationServiceEnabled(applicationContext))
            }
            var hasNotificationPermission by remember {
                mutableStateOf(checkNotificationEnabled())
            }
            var hasAttemptedLocationPermission by remember { mutableStateOf(false) }
            var hasAttemptedNotificationPermission by remember { mutableStateOf(false) }

            val refreshLocationState: () -> Unit = {
                hasLocationPermission = LocationHelper.hasLocationPermission(applicationContext)
                isLocationServiceEnabled = LocationHelper.isLocationServiceEnabled(applicationContext)
                hasNotificationPermission = checkNotificationEnabled()
            }

            LaunchedEffect(isAccountAuthenticated, loginLocationNotifGateCompleted) {
                if (!isAccountAuthenticated || !loginLocationNotifGateCompleted) {
                    hasAttemptedLocationPermission = false
                    hasAttemptedNotificationPermission = false
                }
            }

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        refreshLocationState()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            val locationPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
            ) { permissions ->
                hasAttemptedLocationPermission = true
                val isGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                refreshLocationState()
                if (isGranted && appPreferences.autoGpsLocation.value) {
                    scope.launch {
                        isGpsDetecting = true
                        val loc = LocationHelper.getCurrentLocation(applicationContext)
                        if (loc != null) {
                            appPreferences.setCity(loc)
                            weatherService.refreshWeather(loc.latitude, loc.longitude)
                        }
                        isGpsDetecting = false
                    }
                }
            }

            val notificationPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
            ) {
                hasAttemptedNotificationPermission = true
                refreshLocationState()
            }

            val onRequestMandatoryLocationPermission: () -> Unit = {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    )
                )
            }

            val onOpenDeviceLocationSettings: () -> Unit = {
                try {
                    startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                } catch (_: Exception) {
                    startActivity(Intent(Settings.ACTION_SETTINGS))
                }
            }

            val onOpenAppPermissionSettings: () -> Unit = {
                try {
                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", packageName, null)
                    )
                    startActivity(intent)
                } catch (_: Exception) {
                    onOpenDeviceLocationSettings()
                }
            }

            val onOpenAppNotificationSettings: () -> Unit = {
                try {
                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                    }
                    startActivity(intent)
                } catch (_: Exception) {
                    onOpenAppPermissionSettings()
                }
            }

            val onRequestNotificationPermission: () -> Unit = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val runtimeGranted = ContextCompat.checkSelfPermission(
                        applicationContext,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!runtimeGranted &&
                        (!hasAttemptedNotificationPermission ||
                            ActivityCompat.shouldShowRequestPermissionRationale(this@MainActivity, Manifest.permission.POST_NOTIFICATIONS))
                    ) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        onOpenAppNotificationSettings()
                    }
                } else {
                    onOpenAppNotificationSettings()
                }
            }

            val onDetectGpsLocation: () -> Unit = {
                refreshLocationState()
                if (LocationHelper.hasLocationPermission(applicationContext)) {
                    scope.launch {
                        isGpsDetecting = true
                        val loc = LocationHelper.getCurrentLocation(applicationContext)
                        if (loc != null) {
                            appPreferences.setCity(loc)
                            appPreferences.setAutoGpsLocation(true)
                            com.example.widget.PrayerAppWidgetProvider.updateAllWidgets(applicationContext)
                            weatherService.refreshWeather(loc.latitude, loc.longitude)
                        }
                        isGpsDetecting = false
                    }
                } else {
                    onRequestMandatoryLocationPermission()
                }
            }

            // Enforce mandatory Location + Notifications ONLY on login, then persist completion
            LaunchedEffect(
                isAccountAuthenticated,
                loginLocationNotifGateCompleted,
                hasLocationPermission,
                isLocationServiceEnabled,
                hasNotificationPermission
            ) {
                if (!isAccountAuthenticated) {
                    weatherService.refreshWeather(selectedCity.latitude, selectedCity.longitude)
                    return@LaunchedEffect
                }
                if (!loginLocationNotifGateCompleted) {
                    if (!hasLocationPermission && !hasAttemptedLocationPermission) {
                        onRequestMandatoryLocationPermission()
                    } else if (hasLocationPermission && isLocationServiceEnabled && !hasNotificationPermission && !hasAttemptedNotificationPermission) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            hasAttemptedNotificationPermission = true
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    } else if (hasLocationPermission && isLocationServiceEnabled && hasNotificationPermission) {
                        appPreferences.setLoginLocationNotifGateCompleted(true)
                        appPreferences.setOngoingPrayerNotification(true)
                        if (appPreferences.autoGpsLocation.value) {
                            isGpsDetecting = true
                            var loc = LocationHelper.getCurrentLocation(applicationContext)
                            if (loc == null) {
                                kotlinx.coroutines.delay(1500)
                                loc = LocationHelper.getCurrentLocation(applicationContext)
                            }
                            isGpsDetecting = false
                            if (loc != null) {
                                appPreferences.setCity(loc)
                                appPreferences.setAutoGpsLocation(true)
                                com.example.widget.PrayerAppWidgetProvider.updateAllWidgets(applicationContext)
                                weatherService.refreshWeather(loc.latitude, loc.longitude)
                            } else {
                                weatherService.refreshWeather(selectedCity.latitude, selectedCity.longitude)
                            }
                        } else {
                            weatherService.refreshWeather(selectedCity.latitude, selectedCity.longitude)
                        }
                    }
                } else if (hasLocationPermission && isLocationServiceEnabled && appPreferences.autoGpsLocation.value) {
                    isGpsDetecting = true
                    var loc = LocationHelper.getCurrentLocation(applicationContext)
                    if (loc == null) {
                        kotlinx.coroutines.delay(1500)
                        loc = LocationHelper.getCurrentLocation(applicationContext)
                    }
                    isGpsDetecting = false
                    if (loc != null) {
                        appPreferences.setCity(loc)
                        appPreferences.setAutoGpsLocation(true)
                        com.example.widget.PrayerAppWidgetProvider.updateAllWidgets(applicationContext)
                        weatherService.refreshWeather(loc.latitude, loc.longitude)
                    } else {
                        weatherService.refreshWeather(selectedCity.latitude, selectedCity.longitude)
                    }
                } else {
                    weatherService.refreshWeather(selectedCity.latitude, selectedCity.longitude)
                }
            }

            // Status Bar Ongoing Notification
            LaunchedEffect(prayerTimes, weatherInfo, ongoingPrayerNotification, digitType, timeFormat, prePrayerMinsBefore) {
                if (ongoingPrayerNotification && prayerTimes != null) {
                    val now = System.currentTimeMillis()
                    val prayers = listOf(
                        PrayerType.FAJR to prayerTimes!!.fajr,
                        PrayerType.SUNRISE to prayerTimes!!.sunrise,
                        PrayerType.DHUHR to prayerTimes!!.dhuhr,
                        PrayerType.ASR to prayerTimes!!.asr,
                        PrayerType.MAGHRIB to prayerTimes!!.maghrib,
                        PrayerType.ISHA to prayerTimes!!.isha
                    )
                    val nextPair = prayers.firstOrNull { it.second > now }
                        ?: (PrayerType.FAJR to (prayerTimes!!.fajr + 86400000L))
                    val nextP = nextPair.first
                    val nextMillis = nextPair.second
                    val diffMinutes = ((nextMillis - now) / 60000).coerceAtLeast(0)

                    val timeFormatter = if (timeFormat == "24h") java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                    else java.text.SimpleDateFormat("hh:mm a", java.util.Locale("ar"))

                    val nextTimeFormatted = DigitFormatter.format(timeFormatter.format(Date(nextMillis)), digitType)
                    val countdownText = DigitFormatter.format("$diffMinutes دقيقة", digitType)
                    val prePrayerRemainingMins = (diffMinutes - prePrayerMinsBefore).coerceAtLeast(0)
                    val prePrayerCountdownText = if (prePrayerRemainingMins > 0) DigitFormatter.format("$prePrayerRemainingMins دقيقة", digitType) else "حان وقت الدعاء قبل الأذان"
                    val tempText = DigitFormatter.format(
                        String.format(java.util.Locale.US, "%.1f°م (%s)", weatherInfo.temperatureC, weatherInfo.conditionAr),
                        digitType
                    )

                    prayerNotificationManager.updateOngoingPrayerNotification(
                        cityName = selectedCity.nameAr,
                        nextPrayerName = nextP.arName,
                        nextPrayerTimeFormatted = nextTimeFormatted,
                        countdownText = countdownText,
                        prePrayerCountdownText = prePrayerCountdownText,
                        temperatureText = tempText,
                        enabled = ongoingPrayerNotification
                    )
                } else if (!ongoingPrayerNotification) {
                    prayerNotificationManager.cancelOngoingNotification()
                }
            }

            // Back navigation handling
            if (isDrawerOpen) {
                BackHandler {
                    isDrawerOpen = false
                }
            } else if (currentSubScreen != null) {
                BackHandler {
                    currentSubScreen = null
                }
            } else if (currentTab != AppTab.HOME) {
                BackHandler {
                    currentTab = AppTab.HOME
                }
            }

            val triggerCenterNotification: () -> Unit = {
                val now = System.currentTimeMillis()
                val prayers = if (prayerTimes != null) listOf(
                    PrayerType.FAJR to prayerTimes!!.fajr,
                    PrayerType.SUNRISE to prayerTimes!!.sunrise,
                    PrayerType.DHUHR to prayerTimes!!.dhuhr,
                    PrayerType.ASR to prayerTimes!!.asr,
                    PrayerType.MAGHRIB to prayerTimes!!.maghrib,
                    PrayerType.ISHA to prayerTimes!!.isha
                ) else emptyList()
                val nextPair = prayers.firstOrNull { it.second > now }
                    ?: if (prayerTimes != null) (PrayerType.FAJR to (prayerTimes!!.fajr + 86400000L)) else null
                val nextP = nextPair?.first?.arName ?: "الصلاة"
                val diffMinutes = if (nextPair != null) ((nextPair.second - now) / 60000).coerceAtLeast(0) else 0
                val countdownText = DigitFormatter.format("$diffMinutes دقيقة", digitType)
                val prePrayerRemainingMins = (diffMinutes - prePrayerMinsBefore).coerceAtLeast(0)
                val prePrayerCountdownText = if (prePrayerRemainingMins > 0) DigitFormatter.format("$prePrayerRemainingMins دقيقة", digitType) else "حان وقت الدعاء قبل الأذان"
                val tempText = DigitFormatter.format(
                    String.format(java.util.Locale.US, "%.1f°م (%s)", weatherInfo.temperatureC, weatherInfo.conditionAr),
                    digitType
                )

                prayerNotificationManager.postCenterNotification(
                    title = "مركز إشعارات ديني 🕌 • ${selectedCity.nameAr}",
                    message = "مواقيت الصلاة والتنبيهات المباشرة لمدينة ${selectedCity.nameAr}",
                    subText = "مركز الإشعارات • ديني",
                    prayerCountdown = "متبقي $countdownText على صلاة $nextP",
                    prePrayerCountdown = prePrayerCountdownText,
                    temperatureText = tempText
                )
            }

            val triggerAdhanWindowTest: () -> Unit = {
                val now = System.currentTimeMillis()
                val prayers = if (prayerTimes != null) listOf(
                    PrayerType.FAJR to prayerTimes!!.fajr,
                    PrayerType.DHUHR to prayerTimes!!.dhuhr,
                    PrayerType.ASR to prayerTimes!!.asr,
                    PrayerType.MAGHRIB to prayerTimes!!.maghrib,
                    PrayerType.ISHA to prayerTimes!!.isha
                ) else emptyList()
                val nextPair = prayers.firstOrNull { it.second > now }
                    ?: if (prayerTimes != null) (PrayerType.FAJR to (prayerTimes!!.fajr + 86400000L)) else null
                val nextPrayerType = nextPair?.first ?: PrayerType.DHUHR
                val nextPrayerName = nextPrayerType.arName
                val timeFmt = if (timeFormat == "24h") java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                else java.text.SimpleDateFormat("hh:mm a", java.util.Locale("ar"))
                val nextTimeFormatted = DigitFormatter.format(
                    timeFmt.format(Date(nextPair?.second ?: now)),
                    digitType
                )
                val resolvedSoundId = when (nextPrayerType) {
                    PrayerType.FAJR -> fajrAdhanSound
                    PrayerType.DHUHR -> dhuhrAdhanSound
                    PrayerType.ASR -> asrAdhanSound
                    PrayerType.MAGHRIB -> maghribAdhanSound
                    PrayerType.ISHA -> ishaAdhanSound
                    else -> selectedMuadhin
                }.let { if (it.isBlank() || it == "default") selectedMuadhin else it }
                val resolvedAudio = adhanAudiosList.find { it.id == resolvedSoundId }
                val resolvedUrl = resolvedAudio?.audioUrl?.takeIf {
                    resolvedSoundId.startsWith("custom_snd_") || !it.startsWith("android.resource://")
                }
                val resolvedMuadhin = resolvedAudio?.nameAr.orEmpty()
                val isFull = true
                audioPlayerManager.stopAudio()
                smartVoiceManager.stop()
                val startedByService = com.example.data.services.AdhanAlertForegroundService.startAdhan(
                    context = applicationContext,
                    prayerName = nextPrayerName,
                    prayerTime = nextTimeFormatted,
                    cityName = selectedCity.nameAr,
                    muadhinName = resolvedMuadhin,
                    prayerTypeName = nextPrayerType.name,
                    isFullScreenMode = isFull,
                    soundId = resolvedSoundId,
                    soundUrl = resolvedUrl
                )
                if (!startedByService) {
                    prayerNotificationManager.showAdhanAlertNotification(
                        prayerName = nextPrayerName,
                        prayerTime = nextTimeFormatted,
                        cityName = selectedCity.nameAr,
                        isFullScreenMode = isFull,
                        muadhinName = resolvedMuadhin,
                        soundId = resolvedSoundId,
                        soundUrl = resolvedUrl,
                        prayerTypeName = nextPrayerType.name,
                        audioStartedByService = false
                    )
                }
                com.example.data.services.AdhanAlertForegroundService.launchFullScreenActivity(
                    context = this@MainActivity,
                    prayerName = nextPrayerName,
                    prayerTime = nextTimeFormatted,
                    cityName = selectedCity.nameAr,
                    muadhinName = resolvedMuadhin,
                    prayerTypeName = nextPrayerType.name,
                    soundId = resolvedSoundId,
                    soundUrl = resolvedUrl,
                    audioStartedByService = startedByService
                )
            }

            val readerFontId by appPreferences.readerFontFamily.collectAsStateWithLifecycle()
            val appBgTheme by appPreferences.appBackgroundTheme.collectAsStateWithLifecycle()
            val appCustomBgPath by appPreferences.appCustomBgPath.collectAsStateWithLifecycle()
            val appCustomBgFile = remember(appCustomBgPath) {
                appCustomBgPath.takeIf { it.isNotBlank() }?.let { java.io.File(it) }?.takeIf { it.exists() && it.length() > 0L }
            }
            val appBgDrawable = remember(appBgTheme) {
                com.example.ui.screens.AppBackgroundCatalog.resolveDrawable(appBgTheme)
            }
            val hasCustomPhoneBg = appBgTheme == com.example.ui.screens.AppBackgroundCatalog.CUSTOM_PHONE_ID && appCustomBgFile != null
            val hasAnyAppBg = hasCustomPhoneBg || appBgDrawable != null
            val globalAppFontFamily = remember(readerFontId) {
                com.example.data.models.ReaderFontsCatalog.resolveFontFamily(readerFontId)
            }

            MyApplicationTheme(
                darkTheme = isDarkTheme,
                palette = activeColorPalette,
                fontFamily = globalAppFontFamily
            ) {
                CompositionLocalProvider(
                    com.example.ui.components.LocalOfflineAudioCacheManager provides offlineAudioCacheManager,
                    com.example.ui.components.LocalResolveQariSurahUrl provides { q, s ->
                        repository.resolveQariSurahAudioUrl(q, s)
                    }
                ) {
                if (!isAccountAuthenticated) {
                    AccountGateScreen(
                        digitType = digitType,
                        onSignIn = { email, password, chosenCity ->
                            val result = appPreferences.signInUserAccount(email, password)
                            if (result.first && chosenCity != null) {
                                appPreferences.setAutoGpsLocation(false)
                                appPreferences.setAutoRegionCalcMethod(true)
                                appPreferences.setCity(chosenCity)
                                com.example.data.local.CountryCitiesCatalog.allCountries
                                    .find { it.nameEn == chosenCity.countryEn }
                                    ?.let { appPreferences.setCalculationMethod(it.calcMethod) }
                                com.example.widget.PrayerAppWidgetProvider.updateAllWidgets(applicationContext)
                            }
                            result
                        },
                        onSignUp = { name, email, password, chosenCity ->
                            val result = appPreferences.registerUserAccount(name, email, password)
                            if (result.first && chosenCity != null) {
                                appPreferences.setAutoGpsLocation(false)
                                appPreferences.setAutoRegionCalcMethod(true)
                                appPreferences.setCity(chosenCity)
                                com.example.data.local.CountryCitiesCatalog.allCountries
                                    .find { it.nameEn == chosenCity.countryEn }
                                    ?.let { appPreferences.setCalculationMethod(it.calcMethod) }
                                com.example.widget.PrayerAppWidgetProvider.updateAllWidgets(applicationContext)
                            }
                            result
                        }
                    )
                } else if (!loginLocationNotifGateCompleted && (!hasLocationPermission || !isLocationServiceEnabled || !hasNotificationPermission)) {
                    LocationGateScreen(
                        hasLocationPermission = hasLocationPermission,
                        isLocationEnabled = isLocationServiceEnabled,
                        hasAttemptedPermission = hasAttemptedLocationPermission,
                        onRequestPermission = onRequestMandatoryLocationPermission,
                        onOpenDeviceLocationSettings = onOpenDeviceLocationSettings,
                        onOpenAppPermissionSettings = onOpenAppPermissionSettings,
                        hasNotificationPermission = hasNotificationPermission,
                        hasAttemptedNotificationPermission = hasAttemptedNotificationPermission,
                        onRequestNotificationPermission = onRequestNotificationPermission,
                        onOpenAppNotificationSettings = onOpenAppNotificationSettings
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (hasCustomPhoneBg) {
                            coil.compose.AsyncImage(
                                model = appCustomBgFile,
                                contentDescription = null,
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else if (appBgDrawable != null) {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(id = appBgDrawable),
                                contentDescription = null,
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        if (hasAnyAppBg) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        if (isDarkTheme) Color.Black.copy(alpha = 0.62f)
                                        else Color.White.copy(alpha = 0.72f)
                                    )
                            )
                        }
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            containerColor = if (hasAnyAppBg) Color.Transparent else MaterialTheme.colorScheme.background
                        ) { innerPadding ->
                        val screenModifier = Modifier.padding(innerPadding)

                        if (currentSubScreen != null) {
                            SubScreenDispatcher(
                                currentSubScreen = currentSubScreen!!,
                                managers = managers,
                                selectedCity = selectedCity,
                                prayerTimes = prayerTimes,
                                hijriDate = hijriDate,
                                weatherInfo = weatherInfo,
                                isDarkTheme = isDarkTheme,
                                isGpsDetecting = isGpsDetecting,
                                onDetectGpsLocation = onDetectGpsLocation,
                                triggerCenterNotification = triggerCenterNotification,
                                initialAthkarCat = initialAthkarCat,
                                athkarOpenNonce = athkarOpenNonce,
                                onUpdateInitialAthkarCat = { initialAthkarCat = it },
                                onOpenAthkarCategoryDirectly = openAthkarCategoryDirectly,
                                initialStoriesTab = initialStoriesTab,
                                initialPillarsTab = initialPillarsTab,
                                initialAlertsTab = initialAlertsTab,
                                focusedDailyType = focusedDailyType,
                                focusedDailyItemId = focusedDailyItemId,
                                dailyFocusNonce = dailyFocusNonce,
                                onConsumeDailyFocus = {
                                    focusedDailyType = null
                                    focusedDailyItemId = null
                                    dailyFocusNonce = 0L
                                },
                                onNavigateSubScreen = { next ->
                                    if (next != SubScreen.ATHKAR_DUAS) {
                                        athkarOpenNonce = 0L
                                    }
                                    if (next == null) {
                                        focusedDailyType = null
                                        focusedDailyItemId = null
                                        dailyFocusNonce = 0L
                                    }
                                    currentSubScreen = next
                                },
                                onOpenDrawer = { isDrawerOpen = true },
                                onOpenCitySelector = { showCityDialog = true },
                                onTestAdhanWindowMode = triggerAdhanWindowTest,
                                modifier = screenModifier
                            )
                        } else {
                            MainTabDispatcher(
                                currentTab = currentTab,
                                managers = managers,
                                selectedCity = selectedCity,
                                prayerTimes = prayerTimes,
                                hijriDate = hijriDate,
                                weatherInfo = weatherInfo,
                                isDarkTheme = isDarkTheme,
                                isGpsDetecting = isGpsDetecting,
                                onDetectGpsLocation = onDetectGpsLocation,
                                triggerCenterNotification = triggerCenterNotification,
                                initialAthkarCat = initialAthkarCat,
                                onUpdateInitialAthkarCat = { initialAthkarCat = it },
                                onOpenAthkarCategoryDirectly = openAthkarCategoryDirectly,
                                onUpdateInitialStoriesTab = { initialStoriesTab = it },
                                onUpdateInitialPillarsTab = { initialPillarsTab = it },
                                settingsInitialTab = settingsInitialTab,
                                onNavigateTab = { currentTab = it },
                                onNavigateSubScreen = { currentSubScreen = it },
                                onOpenDrawer = { isDrawerOpen = true },
                                onOpenCitySelector = { showCityDialog = true },
                                onTestAdhanWindowMode = triggerAdhanWindowTest,
                                modifier = screenModifier
                            )
                        }

                        if (showCityDialog) {
                            CitySelectionDialog(
                                cities = com.example.data.services.PlaceLocationResolver.extendedPlaces,
                                currentCity = selectedCity,
                                onSelectCity = { newCity ->
                                    appPreferences.setAutoRegionCalcMethod(true)
                                    appPreferences.setCity(newCity)
                                    com.example.widget.PrayerAppWidgetProvider.updateAllWidgets(applicationContext)
                                    showCityDialog = false
                                },
                                onDismiss = { showCityDialog = false }
                            )
                        }
                    }

                    // Slide Navigation Drawer Overlay
                    AppNavigationDrawer(
                        isOpen = isDrawerOpen,
                        currentDestination = currentDrawerDestination,
                        isDeveloperUnlocked = isDeveloperUnlocked,
                        appNameTitle = editableAppTexts.appNameTitle,
                        digitType = digitType,
                        onClose = { isDrawerOpen = false },
                        onNavigate = { dest ->
                            when (dest) {
                                DrawerDestination.HOME -> {
                                    currentTab = AppTab.HOME
                                    currentSubScreen = null
                                }
                                DrawerDestination.ADHAN_AND_REMINDER,
                                DrawerDestination.ADHAN -> {
                                    currentSubScreen = SubScreen.UNIFIED_ADHAN_REMINDER
                                }
                                DrawerDestination.PRAYER_REMINDER -> {
                                    initialAlertsTab = 0
                                    focusedDailyType = null
                                    focusedDailyItemId = null
                                    dailyFocusNonce = 0L
                                    currentSubScreen = SubScreen.ALERTS_AND_REMINDERS
                                }
                                DrawerDestination.DAILY_INSPIRATION -> {
                                    initialAlertsTab = 1
                                    focusedDailyType = null
                                    focusedDailyItemId = null
                                    dailyFocusNonce = 0L
                                    currentSubScreen = SubScreen.ALERTS_AND_REMINDERS
                                }
                                DrawerDestination.HAJJ_UMRAH -> {
                                    initialAthkarCat = "hajj_umrah"
                                    currentTab = AppTab.ATHKAR_DUAS
                                    currentSubScreen = null
                                }
                                DrawerDestination.WORLD_PRAYER_TIMES -> {
                                    initialPillarsTab = 10
                                    currentSubScreen = SubScreen.PILLARS_AND_PRAYERS
                                }
                                DrawerDestination.QIBLA -> {
                                    currentTab = AppTab.QIBLA
                                    currentSubScreen = null
                                }
                                DrawerDestination.QURAN_AND_SUNNAH -> {
                                    currentSubScreen = SubScreen.UNIFIED_QURAN_SUNNAH
                                }
                                DrawerDestination.CALENDAR -> {
                                    currentSubScreen = SubScreen.MONTHLY_CALENDAR
                                }
                                DrawerDestination.SETTINGS -> {
                                    settingsInitialTab = 0
                                    currentTab = AppTab.SETTINGS
                                    currentSubScreen = null
                                }
                                DrawerDestination.CREATOR_STUDIO -> {
                                    if (isDeveloperUnlocked) {
                                        currentSubScreen = SubScreen.CREATOR_STUDIO
                                    }
                                }
                                DrawerDestination.PROPHETS_AND_TAWBAH -> {
                                    initialStoriesTab = 0
                                    currentSubScreen = SubScreen.UNIFIED_PROPHETS_TAWBAH
                                }
                                DrawerDestination.PILLARS_AND_PRAYERS -> {
                                    initialPillarsTab = 0
                                    currentSubScreen = SubScreen.PILLARS_AND_PRAYERS
                                }
                                DrawerDestination.INVENTIONS_AND_BATTLES -> {
                                    currentSubScreen = SubScreen.UNIFIED_INVENTIONS_BATTLES
                                }
                                DrawerDestination.QUESTIONS_RELIGIOUS_AND_GENERAL -> {
                                    currentSubScreen = SubScreen.UNIFIED_QUESTIONS
                                }
                                DrawerDestination.ATHKAR_DUAS -> {
                                    initialAthkarCat = "post_prayer"
                                    athkarOpenNonce = 0L
                                    currentTab = AppTab.ATHKAR_DUAS
                                    currentSubScreen = null
                                }
                                DrawerDestination.TASBIH -> {
                                    initialAthkarCat = "tasbih_istighfar"
                                    currentTab = AppTab.ATHKAR_DUAS
                                    currentSubScreen = null
                                }
                            }
                        }
                    )
                    }
                }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        compassSensorManager.startListening()
    }

    override fun onPause() {
        super.onPause()
        compassSensorManager.stopListening()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(EXTRA_OPEN_TAB)?.let { pendingOpenTab.value = it }
        intent.getIntExtra("extra_open_surah_number", 0).takeIf { it in 1..114 }?.let {
            pendingOpenSurahNumber.value = it
        }
        ReminderDeepLink.fromIntent(intent)?.let { pendingReminderDestination.value = it }
    }

    override fun onDestroy() {
        super.onDestroy()
        AdhanReminderStopReceiver.onStopRequested = null
        AdhanReminderStopReceiver.onAthkarStopRequested = null
        AdhanReminderStopReceiver.onReplayRequested = null
        audioPlayerManager.release()
        smartVoiceManager.release()
        salawatReminderManager.stopSalawatTimer()
        if (!backgroundReaderController.state.value.isPlaying || !appPreferences.readerBackgroundPlayEnabled.value) {
            backgroundReaderController.release()
        }
    }

    companion object {
        const val EXTRA_OPEN_TAB = "extra_open_tab"
    }
}
