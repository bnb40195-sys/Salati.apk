package com.example

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppPreferences
import com.example.data.local.IslamicRepository
import com.example.data.local.CustomContentManager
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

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
            smartVoiceManager.stopAdhanReminderSound()
            audioPlayerManager.stopAudio()
            prayerNotificationManager.cancelAdhanReminderNotification()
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
            val ongoingPrayerNotification by appPreferences.ongoingPrayerNotification.collectAsStateWithLifecycle()
            val timeFormat by appPreferences.timeFormat.collectAsStateWithLifecycle()
            val digitType by appPreferences.digitType.collectAsStateWithLifecycle()
            val prePrayerMinsBefore by appPreferences.prePrayerMinutesBefore.collectAsStateWithLifecycle()
            val isAccountAuthenticated by appPreferences.isAccountAuthenticated.collectAsStateWithLifecycle()
            val isDeveloperUnlocked by appPreferences.isDeveloperUnlocked.collectAsStateWithLifecycle()
            val salawatInterval by appPreferences.salawatIntervalMinutes.collectAsStateWithLifecycle()
            val salawatSoundType by appPreferences.salawatSoundType.collectAsStateWithLifecycle()
            val activeColorPalette by appPreferences.activeColorPalette.collectAsStateWithLifecycle()
            val editableAppTexts by appPreferences.editableAppTexts.collectAsStateWithLifecycle()
            val adhanNotificationMode by appPreferences.adhanNotificationMode.collectAsStateWithLifecycle()
            val dailyInspirationTime by appPreferences.dailyInspirationTime.collectAsStateWithLifecycle()
            val dailyAyahTime by appPreferences.dailyAyahTime.collectAsStateWithLifecycle()
            val dailyQuoteTime by appPreferences.dailyQuoteTime.collectAsStateWithLifecycle()
            val dailyWisdomTime by appPreferences.dailyWisdomTime.collectAsStateWithLifecycle()
            val dailyHadithTime by appPreferences.dailyHadithTime.collectAsStateWithLifecycle()
            val morningAthkarReminder by appPreferences.morningAthkarReminder.collectAsStateWithLifecycle()
            val morningAthkarTime by appPreferences.morningAthkarTime.collectAsStateWithLifecycle()
            val morningAthkarCustomText by appPreferences.morningAthkarCustomText.collectAsStateWithLifecycle()
            val eveningAthkarReminder by appPreferences.eveningAthkarReminder.collectAsStateWithLifecycle()
            val eveningAthkarTime by appPreferences.eveningAthkarTime.collectAsStateWithLifecycle()
            val eveningAthkarCustomText by appPreferences.eveningAthkarCustomText.collectAsStateWithLifecycle()
            val wakeupAthkarReminder by appPreferences.wakeupAthkarReminder.collectAsStateWithLifecycle()
            val wakeupAthkarTime by appPreferences.wakeupAthkarTime.collectAsStateWithLifecycle()
            val wakeupAthkarCustomText by appPreferences.wakeupAthkarCustomText.collectAsStateWithLifecycle()
            val sleepAthkarReminder by appPreferences.sleepAthkarReminder.collectAsStateWithLifecycle()
            val sleepAthkarTime by appPreferences.sleepAthkarTime.collectAsStateWithLifecycle()
            val sleepAthkarCustomText by appPreferences.sleepAthkarCustomText.collectAsStateWithLifecycle()
            val specialOccasions by appPreferences.specialOccasions.collectAsStateWithLifecycle()
            val adhanAudiosList by customContentManager.adhanAudios.collectAsStateWithLifecycle()
            val adhanReminderSoundEnabled by appPreferences.adhanReminderSoundEnabled.collectAsStateWithLifecycle()
            val adhanReminderSoundId by appPreferences.adhanReminderSoundId.collectAsStateWithLifecycle()

            val scope = rememberCoroutineScope()
            var currentTab by remember { mutableStateOf(AppTab.HOME) }
            var currentSubScreen by remember { mutableStateOf<SubScreen?>(null) }
            var isDrawerOpen by remember { mutableStateOf(false) }
            var showCityDialog by remember { mutableStateOf(false) }
            var initialAthkarCat by remember { mutableStateOf("post_prayer") }
            var initialStoriesTab by remember { mutableStateOf(0) }
            var initialPillarsTab by remember { mutableStateOf(0) }
            var initialAlertsTab by remember { mutableStateOf(0) }
            var settingsInitialTab by remember { mutableStateOf(0) }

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
                        countryName = selectedCity.countryAr
                    )
                )
            }

            val hijriDate = remember(selectedCity, hijriAdjustment) {
                PrayerTimeCalculator.getHijriDate(Date(), adjustmentDays = hijriAdjustment)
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

            // Scheduled notifications check for Automatic Daily Inspiration, Morning/Evening/Wakeup/Sleep Athkar, Special Occasions & Adhan Reminder
            LaunchedEffect(
                isAccountAuthenticated,
                dailyInspirationTime,
                dailyAyahTime, dailyQuoteTime, dailyWisdomTime, dailyHadithTime,
                morningAthkarReminder, morningAthkarTime, morningAthkarCustomText,
                eveningAthkarReminder, eveningAthkarTime, eveningAthkarCustomText,
                wakeupAthkarReminder, wakeupAthkarTime, wakeupAthkarCustomText,
                sleepAthkarReminder, sleepAthkarTime, sleepAthkarCustomText,
                specialOccasions, hijriAdjustment, digitType, timeFormat,
                prayerTimes, selectedCity, adhanReminderSoundEnabled, adhanReminderSoundId, prePrayerMinsBefore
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
                fun playScheduledAlertSound(soundId: String) {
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
                                audioPlayerManager.playAudio(customAudio.audioUrl, customAudio.nameAr, "تنبيه صوتي") {
                                    smartVoiceManager.playAdhanReminderSound("adhan_reminder_takbeer")
                                }
                            } else {
                                smartVoiceManager.playAdhanReminderSound("adhan_reminder_takbeer")
                            }
                        }
                    }
                }
                while (true) {
                    val cal = Calendar.getInstance()
                    val nowMins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
                    val todayKey = dayFmt.format(cal.time)
                    val hijriNow = PrayerTimeCalculator.getHijriDate(cal.time, adjustmentDays = hijriAdjustment)
                    val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)

                    // 1. Automatic Daily Reminder (each of the 4 types runs automatically at its own custom time)
                    com.example.data.local.DailyInspirationType.entries.forEach { type ->
                        val typeTime = when (type) {
                            com.example.data.local.DailyInspirationType.AYAH -> dailyAyahTime
                            com.example.data.local.DailyInspirationType.HADITH -> dailyHadithTime
                            com.example.data.local.DailyInspirationType.QUOTE -> dailyQuoteTime
                            com.example.data.local.DailyInspirationType.WISDOM -> dailyWisdomTime
                        }
                        val typeTargetMins = parseMins(typeTime)
                        if (typeTargetMins != null && nowMins in typeTargetMins..(typeTargetMins + 2)) {
                            val guardKey = "sched_daily_auto_${type.id}_${typeTime}_$todayKey"
                            if (!guardPrefs.getBoolean(guardKey, false)) {
                                val item = com.example.data.local.DailyInspirationDataset.getTodayItem(type)
                                prayerNotificationManager.showDailyInspirationNotification(
                                    notificationId = 2000 + type.ordinal,
                                    title = "${type.titleAr}: ${item.titleAr}",
                                    body = DigitFormatter.format("${item.textAr}\n— ${item.referenceAr}", digitType)
                                )
                                guardPrefs.edit().putBoolean(guardKey, true).apply()
                            }
                        }
                    }

                    // 2. Morning, Evening, Wakeup, and Sleep Athkar with custom editable texts
                    val athkarSchedules = listOf(
                        listOf("morning", morningAthkarReminder.toString(), morningAthkarTime, "تذكير أذكار الصباح ☀️", morningAthkarCustomText, "2101"),
                        listOf("evening", eveningAthkarReminder.toString(), eveningAthkarTime, "تذكير أذكار المساء 🌙", eveningAthkarCustomText, "2102"),
                        listOf("wakeup", wakeupAthkarReminder.toString(), wakeupAthkarTime, "تذكير أذكار الاستيقاظ 🌅", wakeupAthkarCustomText, "2103"),
                        listOf("sleep", sleepAthkarReminder.toString(), sleepAthkarTime, "تذكير أذكار النوم 🌌", sleepAthkarCustomText, "2104")
                    )
                    athkarSchedules.forEach { row ->
                        val id = row[0]
                        val enabled = row[1].toBoolean()
                        val targetTime = row[2]
                        val title = row[3]
                        val body = row[4]
                        val notifId = row[5].toInt()
                        val targetMins = parseMins(targetTime)
                        val guardKey = "sched_athkar_${id}_${targetTime}_$todayKey"
                        if (enabled && targetMins != null && nowMins in targetMins..(targetMins + 2) && !guardPrefs.getBoolean(guardKey, false)) {
                            prayerNotificationManager.showAthkarReminderNotification(
                                notificationId = notifId,
                                title = title,
                                body = DigitFormatter.format(body, digitType)
                            )
                            guardPrefs.edit().putBoolean(guardKey, true).apply()
                        }
                    }

                    // 3. Special Occasions & Voluntary Fasting Alerts
                    specialOccasions.forEachIndexed { idx, occ ->
                        val isOccasionToday = when (occ.id) {
                            "occ_white_days" -> hijriNow.day in setOf(13, 14, 15)
                            "occ_eid_fitr" -> hijriNow.month == 10 && hijriNow.day == 1
                            "occ_eid_adha" -> hijriNow.month == 12 && hijriNow.day == 10
                            "occ_arafah" -> hijriNow.month == 12 && hijriNow.day == 9
                            "occ_ashura" -> hijriNow.month == 1 && (hijriNow.day == 9 || hijriNow.day == 10)
                            "occ_mon_thu" -> dayOfWeek == Calendar.MONDAY || dayOfWeek == Calendar.THURSDAY
                            "occ_shawwal_six" -> hijriNow.month == 10 && hijriNow.day in 2..29
                            else -> true
                        }
                        val targetMins = parseMins(occ.time)
                        val guardKey = "sched_occ_${occ.id}_${occ.time}_$todayKey"
                        if (occ.isEnabled && isOccasionToday && targetMins != null && nowMins in targetMins..(targetMins + 2) && !guardPrefs.getBoolean(guardKey, false)) {
                            prayerNotificationManager.showAthkarReminderNotification(
                                notificationId = 2400 + idx,
                                title = occ.titleAr,
                                body = DigitFormatter.format("${occ.subtitleAr} • ${occ.dateDescAr}", digitType)
                            )
                            playScheduledAlertSound(occ.soundId)
                            guardPrefs.edit().putBoolean(guardKey, true).apply()
                        }
                    }

                    // 4. Adhan Reminder before each prayer time (تذكير الأذان)
                    val pt = prayerTimes
                    if (adhanReminderSoundEnabled && pt != null) {
                        val nowMillis = cal.timeInMillis
                        val remMins = prePrayerMinsBefore.coerceIn(1, 60)
                        val timeFmt = if (timeFormat == "24h") java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                        else java.text.SimpleDateFormat("hh:mm a", java.util.Locale("ar"))

                        listOf(
                            PrayerType.FAJR to pt.fajr,
                            PrayerType.DHUHR to pt.dhuhr,
                            PrayerType.ASR to pt.asr,
                            PrayerType.MAGHRIB to pt.maghrib,
                            PrayerType.ISHA to pt.isha
                        ).forEach { (pType, pMillis) ->
                            val reminderAtMillis = pMillis - (remMins * 60_000L)
                            val guardKey = "sched_adhan_rem_${pType.name}_${remMins}_$todayKey"
                            if (nowMillis in reminderAtMillis..(reminderAtMillis + 90_000L) &&
                                !guardPrefs.getBoolean(guardKey, false)
                            ) {
                                val pTimeFormatted = DigitFormatter.format(timeFmt.format(Date(pMillis)), digitType)
                                val minsText = DigitFormatter.format(remMins.toString(), digitType)
                                prayerNotificationManager.showAdhanReminderNotification(
                                    title = "🔔 تذكير الأذان • ${pType.arName}",
                                    message = "اقترب موعد أذان ${pType.arName} بعد $minsText دقائق ($pTimeFormatted) في ${selectedCity.nameAr}"
                                )
                                playScheduledAlertSound(adhanReminderSoundId)
                                guardPrefs.edit().putBoolean(guardKey, true).apply()
                            }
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
                    SubScreen.WORLD_PRAYER_TIMES -> DrawerDestination.WORLD_PRAYER_TIMES
                    SubScreen.UNIFIED_INVENTIONS_BATTLES -> DrawerDestination.INVENTIONS_AND_BATTLES
                    SubScreen.UNIFIED_PROPHETS_TAWBAH -> DrawerDestination.PROPHETS_AND_TAWBAH
                    SubScreen.PILLARS_AND_PRAYERS -> DrawerDestination.PILLARS_AND_PRAYERS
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

            // Start salawat timer based on preference
            LaunchedEffect(salawatInterval, salawatSoundType) {
                salawatReminderManager.startSalawatTimer(salawatInterval, salawatSoundType)
            }

            var isGpsDetecting by remember { mutableStateOf(false) }
            var hasLocationPermission by remember {
                mutableStateOf(LocationHelper.hasLocationPermission(applicationContext))
            }
            var isLocationServiceEnabled by remember {
                mutableStateOf(LocationHelper.isLocationServiceEnabled(applicationContext))
            }
            var hasAttemptedLocationPermission by remember { mutableStateOf(false) }

            val refreshLocationState: () -> Unit = {
                hasLocationPermission = LocationHelper.hasLocationPermission(applicationContext)
                isLocationServiceEnabled = LocationHelper.isLocationServiceEnabled(applicationContext)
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

            // On Startup or when Location becomes ready: prompt permission if missing, and detect real GPS city & weather when autoGpsLocation is enabled
            LaunchedEffect(hasLocationPermission, isLocationServiceEnabled, isAccountAuthenticated) {
                if (isAccountAuthenticated && !hasLocationPermission && !hasAttemptedLocationPermission) {
                    onRequestMandatoryLocationPermission()
                } else if (isAccountAuthenticated && hasLocationPermission && isLocationServiceEnabled && appPreferences.autoGpsLocation.value) {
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
                    val todayEvt = com.example.data.local.OnThisDayDataset.getEventsForPhoneToday().events.firstOrNull()?.titleAr
                        ?: "يوم مبارك عامر بالذكر والطاعات"

                    prayerNotificationManager.updateOngoingPrayerNotification(
                        cityName = selectedCity.nameAr,
                        nextPrayerName = nextP.arName,
                        nextPrayerTimeFormatted = nextTimeFormatted,
                        countdownText = countdownText,
                        prePrayerCountdownText = prePrayerCountdownText,
                        temperatureText = tempText,
                        todayEventText = todayEvt,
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
                val todayEvt = com.example.data.local.OnThisDayDataset.getEventsForPhoneToday().events.firstOrNull()?.titleAr
                    ?: "اليوم المبارك في التاريخ الإسلامي"

                prayerNotificationManager.postCenterNotification(
                    title = "مركز إشعارات ديني 🕌 • ${selectedCity.nameAr}",
                    message = "مواقيت الصلاة والتنبيهات المباشرة لمدينة ${selectedCity.nameAr}",
                    subText = "مركز الإشعارات • ديني",
                    prayerCountdown = "متبقي $countdownText على صلاة $nextP",
                    prePrayerCountdown = prePrayerCountdownText,
                    temperatureText = tempText,
                    todayEventText = todayEvt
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
                val nextPrayerName = nextPair?.first?.arName ?: "صلاة الظهر"
                val timeFmt = if (timeFormat == "24h") java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                else java.text.SimpleDateFormat("hh:mm a", java.util.Locale("ar"))
                val nextTimeFormatted = DigitFormatter.format(
                    timeFmt.format(Date(nextPair?.second ?: now)),
                    digitType
                )
                val isFull = adhanNotificationMode == "fullscreen"
                prayerNotificationManager.showAdhanAlertNotification(
                    prayerName = nextPrayerName,
                    prayerTime = nextTimeFormatted,
                    cityName = selectedCity.nameAr,
                    isFullScreenMode = isFull
                )
                if (isFull) {
                    val intent = Intent(this@MainActivity, FullScreenAdhanActivity::class.java).apply {
                        putExtra("prayer_name", nextPrayerName)
                        putExtra("prayer_time", nextTimeFormatted)
                        putExtra("city_name", selectedCity.nameAr)
                    }
                    startActivity(intent)
                }
            }

            MyApplicationTheme(darkTheme = isDarkTheme, palette = activeColorPalette) {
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
                } else if (!hasLocationPermission || !isLocationServiceEnabled) {
                    LocationGateScreen(
                        hasLocationPermission = hasLocationPermission,
                        isLocationEnabled = isLocationServiceEnabled,
                        hasAttemptedPermission = hasAttemptedLocationPermission,
                        onRequestPermission = onRequestMandatoryLocationPermission,
                        onOpenDeviceLocationSettings = onOpenDeviceLocationSettings,
                        onOpenAppPermissionSettings = onOpenAppPermissionSettings
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Scaffold(
                            modifier = Modifier.fillMaxSize()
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
                                onUpdateInitialAthkarCat = { initialAthkarCat = it },
                                initialStoriesTab = initialStoriesTab,
                                initialPillarsTab = initialPillarsTab,
                                initialAlertsTab = initialAlertsTab,
                                onNavigateSubScreen = { currentSubScreen = it },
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
                                    currentSubScreen = SubScreen.ALERTS_AND_REMINDERS
                                }
                                DrawerDestination.DAILY_INSPIRATION -> {
                                    initialAlertsTab = 1
                                    currentSubScreen = SubScreen.ALERTS_AND_REMINDERS
                                }
                                DrawerDestination.HAJJ_UMRAH -> {
                                    initialAthkarCat = "hajj_umrah"
                                    currentTab = AppTab.ATHKAR_DUAS
                                    currentSubScreen = null
                                }
                                DrawerDestination.WORLD_PRAYER_TIMES -> {
                                    currentSubScreen = SubScreen.WORLD_PRAYER_TIMES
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

    override fun onDestroy() {
        super.onDestroy()
        AdhanReminderStopReceiver.onStopRequested = null
        audioPlayerManager.release()
        smartVoiceManager.release()
        salawatReminderManager.stopSalawatTimer()
        if (!backgroundReaderController.state.value.isPlaying || !appPreferences.readerBackgroundPlayEnabled.value) {
            backgroundReaderController.release()
        }
    }
}
