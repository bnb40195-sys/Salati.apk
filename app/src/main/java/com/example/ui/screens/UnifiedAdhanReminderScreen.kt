package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import kotlinx.coroutines.launch
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.FullScreenAdhanActivity
import com.example.data.local.AppPreferences
import com.example.data.models.AdhanAudioModel
import com.example.data.models.DayPrayerTimes
import com.example.data.models.PrayerType
import com.example.data.services.DigitFormatter
import com.example.data.services.PlaybackState
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnifiedAdhanReminderScreen(
    prayerTimes: DayPrayerTimes?,
    playbackState: PlaybackState,
    selectedMuadhinId: String,
    adhanAudiosList: List<AdhanAudioModel>,
    onSelectMuadhin: (String) -> Unit,
    onTestAudio: (String, String) -> Unit,
    onTogglePlayPause: () -> Unit,
    onStopAudio: () -> Unit,
    fridayFirstAdhan: Boolean,
    fridaySecondAdhan: Boolean,
    fridaySoundOnly: Boolean,
    onUpdateFridaySettings: (Boolean, Boolean, Boolean) -> Unit,
    fridayFirstAdhanSoundId: String = "raw_adhan_nasser_qatami",
    fridaySecondAdhanSoundId: String = "raw_adhan_complete",
    onUpdateFridayFirstSound: (String) -> Unit = {},
    onUpdateFridaySecondSound: (String) -> Unit = {},
    prePrayerBigMessage: Boolean,
    prePrayerMinutesBefore: Int,
    prePrayerSoundType: String,
    onUpdatePrePrayerSettings: (Boolean, Int, String) -> Unit,
    iqamaReminderEnabled: Boolean,
    iqamaMinutesAfter: Int,
    iqamaSoundType: String,
    onUpdateIqamaSettings: (Boolean, Int, String) -> Unit,
    morningAthkarReminder: Boolean,
    morningAthkarTime: String,
    onUpdateMorningAthkar: (Boolean, String) -> Unit,
    morningAthkarSoundId: String = "raw_athkar_wakeup",
    onUpdateMorningAthkarSound: (String) -> Unit = {},
    eveningAthkarReminder: Boolean,
    eveningAthkarTime: String,
    onUpdateEveningAthkar: (Boolean, String) -> Unit,
    eveningAthkarSoundId: String = "raw_adhan_fajr_khashi",
    onUpdateEveningAthkarSound: (String) -> Unit = {},
    postPrayerAthkarReminder: Boolean = true,
    postPrayerAthkarTime: String = "05:00",
    onUpdatePostPrayerAthkar: (Boolean, String) -> Unit = { _, _ -> },
    postPrayerAthkarSoundId: String = "raw_athkar_wakeup",
    onUpdatePostPrayerAthkarSound: (String) -> Unit = {},
    salawatIntervalMinutes: Int,
    salawatSoundType: String,
    onUpdateSalawatSettings: (Int, String) -> Unit,
    onPlaySalawatTest: (String) -> Unit = {},
    fridayFirstAdhanMinutesBefore: Int = 20,
    fridaySecondAdhanMinutes: Int = 0,
    onUpdateFridayMinutes: (Int, Int) -> Unit = { _, _ -> },
    autoGpsLocation: Boolean = true,
    onToggleAutoGpsLocation: (Boolean) -> Unit = {},
    salawatCustomText: String = "اللهم صل وسلم على نبينا محمد ﷺ",
    onUpdateSalawatCustomText: (String) -> Unit = {},
    morningAthkarCustomText: String = "أصبحنا وأصبح الملك لله والحمد لله ولا إله إلا الله وحده لا شريك له",
    onUpdateMorningAthkarCustomText: (String) -> Unit = {},
    eveningAthkarCustomText: String = "أمسينا وأمسى الملك لله والحمد لله ولا إله إلا الله وحده لا شريك له",
    onUpdateEveningAthkarCustomText: (String) -> Unit = {},
    postPrayerCustomText: String = "أستغفر الله (3 مرات)، اللهم أنت السلام ومنك السلام",
    onUpdatePostPrayerCustomText: (String) -> Unit = {},
    prePrayerDuaCustomText: String = "اللهم إني أسألك الهدى والتقى والعفاف والغنى",
    onUpdatePrePrayerDuaCustomText: (String) -> Unit = {},
    fajrAdhanSound: String = "raw_adhan_fajr_afasy",
    dhuhrAdhanSound: String = "raw_adhan_complete",
    asrAdhanSound: String = "raw_adhan_complete",
    maghribAdhanSound: String = "raw_adhan_complete",
    ishaAdhanSound: String = "raw_adhan_complete",
    onUpdatePrayerAdhanSound: (PrayerType, String) -> Unit = { _, _ -> },
    morningAthkarSoundEnabled: Boolean = true,
    onToggleMorningAthkarSound: (Boolean) -> Unit = {},
    eveningAthkarSoundEnabled: Boolean = true,
    onToggleEveningAthkarSound: (Boolean) -> Unit = {},
    prayerOffsets: Map<PrayerType, Int>,
    onSetOffset: (PrayerType, Int) -> Unit,
    onResetOffsets: () -> Unit,
    onAddSound: (String, String, String, String) -> Unit,
    onAddCustomSalawatSound: (String, String, String) -> String = { name, desc, url ->
        onAddSound(name, desc, url, "salawat")
        "raw_salawat_muhammad"
    },
    onUpdateSound: (String, String, String, String, String) -> Unit = { _, _, _, _, _ -> },
    onDeleteSound: (String) -> Unit = {},
    onStopSalawatTest: () -> Unit = {},
    onOpenCreatorStudio: () -> Unit = {},
    isDeveloperUnlocked: Boolean = false,
    onSendCenterNotification: () -> Unit = {},
    onOpenDrawer: () -> Unit = {},
    postPrayerDelayMinutes: Int = 5,
    onUpdatePostPrayerDelayMinutes: (Int) -> Unit = {},
    adhanReminderSoundEnabled: Boolean = true,
    adhanReminderSoundId: String = "raw_adhan_fajr_afasy",
    onUpdateAdhanReminder: (Boolean, String) -> Unit = { _, _ -> },
    onPlayAdhanReminderTest: (String) -> Unit = {},
    isAdhanReminderPlaying: Boolean = false,
    activeAdhanReminderSoundId: String? = null,
    onStopAdhanReminder: () -> Unit = {},
    digitType: String = "western",
    adhanNotificationMode: String = "normal",
    onUpdateAdhanNotificationMode: (String) -> Unit = {},
    onTestAdhanWindowMode: () -> Unit = {},
    sleepAthkarReminder: Boolean = true,
    sleepAthkarTime: String = "22:00",
    onUpdateSleepAthkar: (Boolean, String) -> Unit = { _, _ -> },
    sleepAthkarCustomText: String = "باسمك ربي وضعت جنبي وبك أرفعه، اللهم قني عذابك يوم تبعث عبادك",
    onUpdateSleepAthkarCustomText: (String) -> Unit = {},
    wakeupAthkarReminder: Boolean = true,
    wakeupAthkarTime: String = "05:30",
    onUpdateWakeupAthkar: (Boolean, String) -> Unit = { _, _ -> },
    wakeupAthkarCustomText: String = "الحمد لله الذي أحيانا بعد ما أماتنا وإليه النشور",
    onUpdateWakeupAthkarCustomText: (String) -> Unit = {},
    wakeupAthkarSoundEnabled: Boolean = true,
    onToggleWakeupAthkarSound: (Boolean) -> Unit = {},
    wakeupAthkarSoundId: String = "raw_athkar_wakeup",
    onUpdateWakeupAthkarSound: (String) -> Unit = {},
    sleepAthkarSoundEnabled: Boolean = true,
    onToggleSleepAthkarSound: (Boolean) -> Unit = {},
    sleepAthkarSoundId: String = "raw_adhan_fajr_khashi",
    onUpdateSleepAthkarSound: (String) -> Unit = {},
    isAthkarAlertPlaying: Boolean = false,
    activeAthkarAlertSoundId: String? = null,
    onPlayAthkarAlertTest: (String) -> Unit = {},
    onStopAthkarAlert: () -> Unit = {},
    headerTitle: String = "الأذان والتنبيهات",
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) }

    // Dialog for picking prayer adhan sound
    var showPrayerSoundDialog by remember { mutableStateOf(false) }
    var selectedPrayerForSoundDialog by remember { mutableStateOf(PrayerType.FAJR) }

    // Dialogs for picking Friday Adhan sounds
    var showFridayFirstSoundPicker by remember { mutableStateOf(false) }
    var showFridaySecondSoundPicker by remember { mutableStateOf(false) }

    // Dialogs for picking Morning, Evening, Wakeup, Sleep, and Pre-Prayer reminder sounds
    var showMorningSoundPicker by remember { mutableStateOf(false) }
    var showEveningSoundPicker by remember { mutableStateOf(false) }
    var showWakeupSoundPicker by remember { mutableStateOf(false) }
    var showSleepSoundPicker by remember { mutableStateOf(false) }
    var showPostPrayerSoundPicker by remember { mutableStateOf(false) }
    var showPrePrayerSoundPicker by remember { mutableStateOf(false) }

    // Dialog for picking custom morning/evening/post-prayer athkar time
    var showMorningTimeDialog by remember { mutableStateOf(false) }
    var morningHourInput by remember { mutableStateOf(morningAthkarTime.split(":").getOrNull(0) ?: "06") }
    var morningMinInput by remember { mutableStateOf(morningAthkarTime.split(":").getOrNull(1) ?: "00") }

    var showEveningTimeDialog by remember { mutableStateOf(false) }
    var eveningHourInput by remember { mutableStateOf(eveningAthkarTime.split(":").getOrNull(0) ?: "15") }
    var eveningMinInput by remember { mutableStateOf(eveningAthkarTime.split(":").getOrNull(1) ?: "00") }

    var showPostPrayerTimeDialog by remember { mutableStateOf(false) }
    var postPrayerHourInput by remember { mutableStateOf(postPrayerAthkarTime.split(":").getOrNull(0) ?: "05") }
    var postPrayerMinInput by remember { mutableStateOf(postPrayerAthkarTime.split(":").getOrNull(1) ?: "00") }

    var showWakeupTimeDialog by remember { mutableStateOf(false) }
    var wakeupHourInput by remember { mutableStateOf(wakeupAthkarTime.split(":").getOrNull(0) ?: "05") }
    var wakeupMinInput by remember { mutableStateOf(wakeupAthkarTime.split(":").getOrNull(1) ?: "30") }

    var showSleepTimeDialog by remember { mutableStateOf(false) }
    var sleepHourInput by remember { mutableStateOf(sleepAthkarTime.split(":").getOrNull(0) ?: "22") }
    var sleepMinInput by remember { mutableStateOf(sleepAthkarTime.split(":").getOrNull(1) ?: "00") }

    var showFullAthkarDialog by remember { mutableStateOf(false) }

    // Dialogs for picking Dua & Iqama sounds per prayer
    var showDuaSoundPicker by remember { mutableStateOf(false) }
    var showIqamaSoundPicker by remember { mutableStateOf(false) }
    var selectedPrayerForSoundModal by remember { mutableStateOf("الفجر") }
    var activeHorizontalPrayerIndex by remember { mutableStateOf(0) }
    val coroutineScope = rememberCoroutineScope()
    val horizontalPrayerListState = rememberLazyListState()

    var localFridayFirstMins by remember(fridayFirstAdhanMinutesBefore) { mutableStateOf(fridayFirstAdhanMinutesBefore) }
    var localFridaySecondMins by remember(fridaySecondAdhanMinutes) { mutableStateOf(fridaySecondAdhanMinutes) }

    // Text customization dialog states
    var showDuaTextDialog by remember { mutableStateOf(false) }
    var currentPrayerForDuaText by remember { mutableStateOf("الفجر") }
    var customDuaInput by remember { mutableStateOf("") }

    var showSalawatTextDialog by remember { mutableStateOf(false) }
    var salawatTextInput by remember { mutableStateOf(salawatCustomText) }

    var showMorningTextDialog by remember { mutableStateOf(false) }
    var morningTextInput by remember { mutableStateOf(morningAthkarCustomText) }

    var showEveningTextDialog by remember { mutableStateOf(false) }
    var eveningTextInput by remember { mutableStateOf(eveningAthkarCustomText) }

    var showPostPrayerTextDialog by remember { mutableStateOf(false) }
    var postPrayerTextInput by remember(postPrayerCustomText) { mutableStateOf(postPrayerCustomText) }

    var showWakeupTextDialog by remember { mutableStateOf(false) }
    var wakeupTextInput by remember(wakeupAthkarCustomText) { mutableStateOf(wakeupAthkarCustomText) }

    var showSleepTextDialog by remember { mutableStateOf(false) }
    var sleepTextInput by remember(sleepAthkarCustomText) { mutableStateOf(sleepAthkarCustomText) }

    var editingSalawatSound by remember { mutableStateOf<AdhanAudioModel?>(null) }
    var editSalawatSoundName by remember { mutableStateOf("") }
    var editSalawatSoundDesc by remember { mutableStateOf("") }
    var editSalawatSoundUrl by remember { mutableStateOf("") }

    // Per-prayer timing configurations (الفجر 5د، الظهر 10د، الإقامة، وتذكير قبل الصلاة)
    var prayerScheduleMap by remember {
        mutableStateOf(
            mapOf(
                "الفجر" to PrayerScheduleItem("الفجر", preMinutes = 10, preEnabled = true, iqamaMinutes = 20, iqamaEnabled = true, postAthkarMinutes = 5, postAthkarEnabled = true, duaSoundId = "raw_athkar_wakeup", iqamaSoundId = "raw_adhan_complete"),
                "الظهر" to PrayerScheduleItem("الظهر", preMinutes = 5, preEnabled = true, iqamaMinutes = 15, iqamaEnabled = true, postAthkarMinutes = 10, postAthkarEnabled = true, duaSoundId = "raw_adhan_fajr_afasy", iqamaSoundId = "raw_adhan_fajr_khashi"),
                "العصر" to PrayerScheduleItem("العصر", preMinutes = 5, preEnabled = true, iqamaMinutes = 15, iqamaEnabled = true, postAthkarMinutes = 10, postAthkarEnabled = true, duaSoundId = "raw_adhan_fajr_afasy", iqamaSoundId = "raw_adhan_fajr_khashi"),
                "المغرب" to PrayerScheduleItem("المغرب", preMinutes = 5, preEnabled = true, iqamaMinutes = 10, iqamaEnabled = true, postAthkarMinutes = 5, postAthkarEnabled = true, duaSoundId = "raw_athkar_wakeup", iqamaSoundId = "raw_adhan_fajr_khashi"),
                "العشاء" to PrayerScheduleItem("العشاء", preMinutes = 5, preEnabled = true, iqamaMinutes = 15, iqamaEnabled = true, postAthkarMinutes = 10, postAthkarEnabled = true, duaSoundId = "raw_salawat_muhammad", iqamaSoundId = "raw_adhan_complete")
            )
        )
    }

    androidx.activity.compose.BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .testTag("unified_adhan_reminder_screen")
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Filled.Menu, contentDescription = "القائمة الجانبية", tint = GoldAccent)
                    }

                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "الرجوع", tint = MaterialTheme.colorScheme.onSurface)
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = headerTitle,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = "أصوات المؤذنين وتذكيرات الإقامة والصلوات والأذكار",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.End
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Unified Scrollable Tab Row
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 0.dp,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    contentColor = GoldAccent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("الأذان والجمعة", fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal, fontSize = 12.sp) },
                        icon = { Icon(Icons.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("تذكير بالأوقات الأخرى", fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal, fontSize = 12.sp) },
                        icon = { Icon(Icons.Filled.Alarm, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("دقائق المواقيت", fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal, fontSize = 12.sp) },
                        icon = { Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
            }
        }

        // TAB 0: الأذان والمؤذنون
        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Playback Banner if playing
                if (playbackState.isPlaying || isAdhanReminderPlaying) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("adhan_tab0_active_playback_banner"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = EmeraldLight.copy(alpha = 0.2f)),
                            border = BorderStroke(1.dp, EmeraldLight)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = EmeraldLight)
                                    Column {
                                        Text(
                                            text = if (isAdhanReminderPlaying) "تذكير الأذان يعمل الآن"
                                            else playbackState.currentTitle.ifEmpty { "صوت الأذان يعمل الآن" },
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (isAdhanReminderPlaying) "اضغط إيقاف لإنهاء صوت التذكير" else "صوت ندي خاشع",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                FilledTonalButton(
                                    onClick = {
                                        onStopAudio()
                                        onStopAdhanReminder()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer,
                                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("adhan_tab0_stop_playback_button")
                                ) {
                                    Icon(Icons.Filled.Stop, contentDescription = "إيقاف", modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("إيقاف", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // (Add Adhan / Download Offline / GPS controls moved cleanly to Prayer Sound Dialog & Settings)

                // Per-prayer Adhan Sound Customization (الفجر، الظهر، العصر، المغرب، العشاء)
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "تخصيص صوت الأذان لكل صلاة (الفجر، الظهر، العصر، المغرب، العشاء) 🕌",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccent
                                    )
                                    Text(
                                        text = "إمكانية تعيين مؤذن وصوت مختلف لكل صلاة مع الاستماع المباشر",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(Icons.Filled.Tune, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(20.dp))
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                            val prayersList = listOf(
                                Triple(PrayerType.FAJR, "أذان الفجر 🌅", fajrAdhanSound),
                                Triple(PrayerType.DHUHR, "أذان الظهر ☀️", dhuhrAdhanSound),
                                Triple(PrayerType.ASR, "أذان العصر 🌤️", asrAdhanSound),
                                Triple(PrayerType.MAGHRIB, "أذان المغرب 🌇", maghribAdhanSound),
                                Triple(PrayerType.ISHA, "أذان العشاء 🌙", ishaAdhanSound)
                            )

                            prayersList.forEach { (pType, pName, soundId) ->
                                val isDefaultMode = soundId.isBlank() || soundId == "default"
                                val effectiveId = if (isDefaultMode) selectedMuadhinId else soundId
                                val curAudio = adhanAudiosList.find { it.id == effectiveId }
                                    ?: adhanAudiosList.find { it.id == selectedMuadhinId }
                                    ?: adhanAudiosList.firstOrNull()

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = pName, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = if (isDefaultMode) "افتراضي (${curAudio?.nameAr ?: "المؤذن الرئيسي"})"
                                                else "المؤذن: ${curAudio?.nameAr ?: "أذان الحرم المكي"}",
                                                fontSize = 11.sp,
                                                color = GoldAccent
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (curAudio != null) {
                                                IconButton(
                                                    onClick = { onTestAudio(curAudio.audioUrl, "${pName} - ${curAudio.nameAr}") },
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .testTag("prayer_preview_sound_btn_${pType.name}")
                                                ) {
                                                    val isThisPlaying = playbackState.isPlaying && playbackState.currentTitle.contains(pName)
                                                    Icon(
                                                        imageVector = if (isThisPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                                        contentDescription = "استماع",
                                                        tint = GoldAccent
                                                    )
                                                }
                                            }
                                            FilledTonalButton(
                                                onClick = {
                                                    selectedPrayerForSoundDialog = pType
                                                    showPrayerSoundDialog = true
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier
                                                    .heightIn(min = 40.dp)
                                                    .testTag("prayer_edit_sound_btn_${pType.name}")
                                            ) {
                                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(13.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("تعديل الصوت 🎵", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Friday Adhans with sound and timing selectors
                item {
                    val firstAdhanAudio = adhanAudiosList.find { it.id == fridayFirstAdhanSoundId }
                        ?: adhanAudiosList.find { it.category == "friday" }
                        ?: adhanAudiosList.firstOrNull()
                    val secondAdhanAudio = adhanAudiosList.find { it.id == fridaySecondAdhanSoundId }
                        ?: adhanAudiosList.find { it.category == "adhan" }
                        ?: adhanAudiosList.firstOrNull()

                    Spacer(modifier = Modifier.height(6.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = "إعدادات أذان يوم الجمعة المبارك", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                                    Text(text = "تخصيص الوقت وتغيير أصوات الأذان الأول والثاني", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Icon(Icons.Filled.Mosque, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(22.dp))
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(10.dp))

                            // Friday First Adhan
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("الأذان الأول ليوم الجمعة (تنبيه السعي)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text("يُرفع قبل صلاة الجمعة بـ $localFridayFirstMins دقيقة لتنبيه المصلين", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(
                                    checked = fridayFirstAdhan,
                                    onCheckedChange = { onUpdateFridaySettings(it, fridaySecondAdhan, fridaySoundOnly) }
                                )
                            }

                            if (fridayFirstAdhan) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "تعديل وقت الأذان الأول (قبل صلاة الجمعة):",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf(5 to "5د", 10 to "10د", 15 to "15د", 20 to "20د", 25 to "25د", 30 to "30د").forEach { (mins, lbl) ->
                                        val isSelected = localFridayFirstMins == mins
                                        Surface(
                                            onClick = {
                                                localFridayFirstMins = mins
                                                onUpdateFridayMinutes(mins, localFridaySecondMins)
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSelected) GoldAccent else MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = lbl,
                                                fontSize = 10.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = "صوت الأذان الأول المعتمد:", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                            Text(
                                                text = firstAdhanAudio?.nameAr ?: "أذان الجمعة الأول",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            if (firstAdhanAudio != null) {
                                                IconButton(
                                                    onClick = { onTestAudio(firstAdhanAudio.audioUrl, firstAdhanAudio.nameAr) },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (playbackState.isPlaying && playbackState.currentTitle == firstAdhanAudio.nameAr) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                                                        contentDescription = "استماع",
                                                        tint = GoldAccent,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            FilledTonalButton(
                                                onClick = { showFridayFirstSoundPicker = true },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("تعديل الصوت", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(10.dp))

                            // Friday Second Adhan
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("الأذان الثاني ليوم الجمعة (صعود المنبر)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = if (localFridaySecondMins == 0) "يُرفع مباشرة عند صعود الإمام إلى المنبر" else "يُرفع بعد الأذان الأول بـ $localFridaySecondMins دقيقة",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = fridaySecondAdhan,
                                    onCheckedChange = { onUpdateFridaySettings(fridayFirstAdhan, it, fridaySoundOnly) }
                                )
                            }

                            if (fridaySecondAdhan) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "تعديل وقت موعد الأذان الثاني:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf(0 to "عند المنبر", 10 to "بعد 10د", 15 to "بعد 15د", 20 to "بعد 20د", 30 to "بعد 30د").forEach { (mins, lbl) ->
                                        val isSelected = localFridaySecondMins == mins
                                        Surface(
                                            onClick = {
                                                localFridaySecondMins = mins
                                                onUpdateFridayMinutes(localFridayFirstMins, mins)
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSelected) EmeraldLight else MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = lbl,
                                                fontSize = 10.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = EmeraldLight.copy(alpha = 0.15f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = "صوت الأذان الثاني المعتمد:", fontSize = 11.sp, color = EmeraldLight)
                                            Text(
                                                text = secondAdhanAudio?.nameAr ?: "أذان الحرم المكي الشريف",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            if (secondAdhanAudio != null) {
                                                IconButton(
                                                    onClick = { onTestAudio(secondAdhanAudio.audioUrl, secondAdhanAudio.nameAr) },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (playbackState.isPlaying && playbackState.currentTitle == secondAdhanAudio.nameAr) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                                                        contentDescription = "استماع",
                                                        tint = GoldAccent,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            FilledTonalButton(
                                                onClick = { showFridaySecondSoundPicker = true },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("تعديل الصوت", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ==========================================
        // TAB 1: تذكير بالأوقات الأخرى
        // ==========================================
        if (selectedTab == 1) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Tab 1 starts directly with active playback banner or Sound Experience card

                // Active Adhan Reminder Playback Banner in Tab 1
                if (isAdhanReminderPlaying || isAthkarAlertPlaying || playbackState.isPlaying) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("adhan_reminder_active_banner"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.28f)),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        Icons.Filled.GraphicEq,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                    Column {
                                        Text(
                                            text = when {
                                                isAdhanReminderPlaying -> "تذكير الأذان يعمل الآن"
                                                isAthkarAlertPlaying -> "إشعار الأذكار الصوتي يعمل الآن"
                                                else -> playbackState.currentTitle.ifEmpty { "التنبيه الصوتي يعمل الآن" }
                                            },
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "يمكنك إيقاف الصوت فوراً بالضغط على إيقاف",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Button(
                                    onClick = {
                                        onStopAdhanReminder()
                                        onStopAthkarAlert()
                                        onStopAudio()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error,
                                        contentColor = MaterialTheme.colorScheme.onError
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("adhan_reminder_banner_stop_button")
                                ) {
                                    Icon(Icons.Filled.Stop, contentDescription = "إيقاف الصوت", modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("إيقاف", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // 0. تجربة الأصوات (أصوات تذكير الأذان والتنبيهات والأذان والإقامة)
                item {
                    var soundCategoryFilter by remember { mutableStateOf("all") } // "all", "alerts", "adhan"
                    var selectedPreviewAudioId by remember { mutableStateOf<String?>(null) }
                    val isAnySoundPlaying = isAdhanReminderPlaying || isAthkarAlertPlaying || playbackState.isPlaying

                    val alertSounds = remember { com.example.data.local.AlertSoundsCatalog.builtInAlertSounds }
                    val customOnlyAudios = remember(adhanAudiosList) {
                        adhanAudiosList.filter { it.id.startsWith("custom_snd_") }
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("adhan_reminder_sound_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        Icons.Filled.NotificationsActive,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "تجربة الأصوات",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant
                                            ) {
                                                Text(
                                                    text = when {
                                                        isAnySoundPlaying -> "يعمل الآن"
                                                        adhanReminderSoundEnabled -> "مفعّل"
                                                        else -> "متوقف"
                                                    },
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "تجربة جميع أصوات الأذان والتذكير والتنبيهات مع التشغيل والإيقاف",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = adhanReminderSoundEnabled,
                                    onCheckedChange = { enabled ->
                                        onUpdateAdhanReminder(enabled, adhanReminderSoundId)
                                        if (!enabled) {
                                            onStopAdhanReminder()
                                        }
                                    },
                                    modifier = Modifier.testTag("adhan_reminder_sound_switch")
                                )
                            }

                            // Primary Uncolored Play & Stop controls for تجربة الأصوات
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val selectedAudio = adhanAudiosList.find { it.id == selectedPreviewAudioId }
                                        if (selectedAudio != null) {
                                            onStopAdhanReminder()
                                            onTestAudio(selectedAudio.audioUrl, selectedAudio.nameAr)
                                        } else {
                                            if (!adhanReminderSoundEnabled) {
                                                onUpdateAdhanReminder(true, adhanReminderSoundId)
                                            }
                                            onStopAudio()
                                            onPlayAdhanReminderTest(adhanReminderSoundId)
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("adhan_reminder_play_button")
                                ) {
                                    Icon(
                                        imageVector = if (isAnySoundPlaying) Icons.Filled.GraphicEq else Icons.Filled.PlayArrow,
                                        contentDescription = "تشغيل الصوت",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isAnySoundPlaying) "إعادة التشغيل" else "تشغيل الصوت",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        onStopAdhanReminder()
                                        onStopAudio()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Color.Transparent,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("adhan_reminder_stop_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Stop,
                                        contentDescription = "إيقاف الصوت",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "إيقاف الصوت",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Category filter chips (uncolored neutral style)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    "all" to "الكل (${alertSounds.size + customOnlyAudios.size})",
                                    "alerts" to "التنبيهات (${alertSounds.size})",
                                    "adhan" to "الأذان (${adhanAudiosList.size})"
                                ).forEach { (catId, label) ->
                                    val selectedChip = soundCategoryFilter == catId
                                    Surface(
                                        onClick = { soundCategoryFilter = catId },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selectedChip) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selectedChip) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = DigitFormatter.format(label, digitType),
                                            fontSize = 10.5.sp,
                                            fontWeight = if (selectedChip) FontWeight.Bold else FontWeight.Normal,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                        )
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (soundCategoryFilter == "all" || soundCategoryFilter == "alerts") {
                                    alertSounds.forEach { soundOption ->
                                        val sId = soundOption.id
                                        val sLabel = soundOption.titleAr
                                        val isSelected = selectedPreviewAudioId == null && adhanReminderSoundId == sId
                                        val isThisPlaying = isAdhanReminderPlaying && activeAdhanReminderSoundId == sId
                                        Surface(
                                            onClick = {
                                                selectedPreviewAudioId = null
                                                onUpdateAdhanReminder(true, sId)
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isSelected) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                            border = BorderStroke(
                                                1.dp,
                                                if (isSelected || isThisPlaying) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("adhan_reminder_sound_option_$sId")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    RadioButton(
                                                        selected = isSelected,
                                                        onClick = {
                                                            selectedPreviewAudioId = null
                                                            onUpdateAdhanReminder(true, sId)
                                                        }
                                                    )
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = sLabel,
                                                            fontSize = 12.sp,
                                                            fontWeight = if (isSelected || isThisPlaying) FontWeight.Bold else FontWeight.Normal,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                        Text(
                                                            text = soundOption.descriptionAr,
                                                            fontSize = 10.sp,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                                IconButton(
                                                    onClick = {
                                                        if (isThisPlaying) {
                                                            onStopAdhanReminder()
                                                        } else {
                                                            selectedPreviewAudioId = null
                                                            onStopAudio()
                                                            onPlayAdhanReminderTest(sId)
                                                        }
                                                    },
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .testTag("adhan_reminder_option_play_stop_$sId")
                                                ) {
                                                    Icon(
                                                        imageVector = if (isThisPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                                        contentDescription = if (isThisPlaying) "إيقاف" else "تشغيل",
                                                        tint = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                if (soundCategoryFilter == "all" || soundCategoryFilter == "adhan") {
                                    val displayedAdhanAudios = if (soundCategoryFilter == "all") customOnlyAudios else adhanAudiosList
                                    displayedAdhanAudios.forEach { audioItem ->
                                        val isSelected = selectedPreviewAudioId == audioItem.id
                                        val isThisPlaying = playbackState.isPlaying && playbackState.currentTitle == audioItem.nameAr
                                        Surface(
                                            onClick = { selectedPreviewAudioId = audioItem.id },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isSelected) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                            border = BorderStroke(
                                                1.dp,
                                                if (isSelected || isThisPlaying) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("sound_tester_audio_${audioItem.id}")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    RadioButton(
                                                        selected = isSelected,
                                                        onClick = { selectedPreviewAudioId = audioItem.id }
                                                    )
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = audioItem.nameAr,
                                                            fontSize = 12.sp,
                                                            fontWeight = if (isSelected || isThisPlaying) FontWeight.Bold else FontWeight.Normal,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        if (audioItem.descriptionAr.isNotBlank()) {
                                                            Text(
                                                                text = audioItem.descriptionAr,
                                                                fontSize = 10.sp,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                }
                                                IconButton(
                                                    onClick = {
                                                        if (isThisPlaying) {
                                                            onStopAudio()
                                                        } else {
                                                            selectedPreviewAudioId = audioItem.id
                                                            onStopAdhanReminder()
                                                            onTestAudio(audioItem.audioUrl, audioItem.nameAr)
                                                        }
                                                    },
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .testTag("sound_tester_play_stop_${audioItem.id}")
                                                ) {
                                                    Icon(
                                                        imageVector = if (isThisPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                                        contentDescription = if (isThisPlaying) "إيقاف" else "تشغيل",
                                                        tint = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 1. تذكير الصلاة على النبي ﷺ دورياً (كل 5 إلى 30 دقيقة + تعديل النص + تعديل الصوت)
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.Favorite, contentDescription = null, tint = EmeraldLight, modifier = Modifier.size(22.dp))
                                    Column {
                                        Text(
                                            text = "تذكير الصلاة على النبي ﷺ",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldLight
                                        )
                                        Text(
                                            text = "تنبيه دوري مع إمكانية تعديل النص والصوت والوقت",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    FilledTonalButton(
                                        onClick = { onPlaySalawatTest(salawatSoundType) },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp), tint = EmeraldLight)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("تجربة", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    IconButton(
                                        onClick = { onStopSalawatTest() },
                                        modifier = Modifier.size(34.dp).testTag("unified_stop_salawat_btn")
                                    ) {
                                        Icon(Icons.Filled.StopCircle, contentDescription = "إيقاف الصوت", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }

                            // Interval chips (كل 5 دقائق حتى 30 دقيقة)
                            Text(text = DigitFormatter.format("تكرار التنبيه كل (من 5 إلى 30 دقيقة):", digitType), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(5, 10, 15, 20, 25, 30).forEach { mins ->
                                    val isSelected = salawatIntervalMinutes == mins
                                    Surface(
                                        onClick = { onUpdateSalawatSettings(mins, salawatSoundType) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isSelected) EmeraldLight else MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = DigitFormatter.format("$mins د", digitType),
                                            fontSize = 10.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            // Custom Text Card with Edit Button
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = EmeraldLight.copy(alpha = 0.1f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = "النص المقروء للتذكير:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldLight)
                                        OutlinedButton(
                                            onClick = {
                                                salawatTextInput = salawatCustomText
                                                showSalawatTextDialog = true
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(13.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("تعديل النص ✍️", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Text(
                                        text = salawatCustomText,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            // Sound Selection & Editing (Built-in + Creator Studio sounds)
                            Text(text = "اختر صوت التنبيه أو عدّله:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            val salawatVoiceOptions = listOf(
                                Triple("raw_salawat_muhammad", "صلِّ على محمد ﷺ", "تنبيه الصلاة على النبي محمد ﷺ بدون نت"),
                                Triple("raw_adhan_fajr_khashi", "أذان فجر خاشع", "نداء هادئ وخاشع للتذكير بالصلاة على النبي ﷺ"),
                                Triple("raw_adhan_complete", "الأذان الكامل", "تسجيل الأذان الكامل بدون نت"),
                                Triple("vibrate_only", "اهتزاز لطيف فقط", "تنبيه صامت باهتزاز لطيف دون صوت")
                            )
                            val builtInSalawatIds = setOf("raw_salawat_muhammad", "raw_adhan_fajr_khashi", "raw_adhan_complete")
                            val studioSalawatAudios = remember(adhanAudiosList) {
                                adhanAudiosList.filter { (!it.isPreset || it.category == "salawat") && it.id !in builtInSalawatIds }
                                    .distinctBy { it.id }
                            }

                            salawatVoiceOptions.forEach { (soundKey, defaultTitle, defaultDesc) ->
                                val isSelected = salawatSoundType == soundKey
                                val storedModel = adhanAudiosList.find { it.id == soundKey }
                                val soundTitle = storedModel?.nameAr?.takeIf { it.isNotBlank() } ?: defaultTitle
                                val soundDesc = storedModel?.descriptionAr?.takeIf { it.isNotBlank() } ?: defaultDesc
                                Surface(
                                    onClick = { onUpdateSalawatSettings(salawatIntervalMinutes, soundKey) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) EmeraldLight.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    border = if (isSelected) BorderStroke(1.dp, EmeraldLight) else null,
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = { onUpdateSalawatSettings(salawatIntervalMinutes, soundKey) },
                                                colors = RadioButtonDefaults.colors(selectedColor = EmeraldLight)
                                            )
                                            Column {
                                                Text(text = soundTitle, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                                                Text(text = soundDesc, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (soundKey != "vibrate_only") {
                                                IconButton(
                                                    onClick = {
                                                        val target = storedModel ?: AdhanAudioModel(
                                                            id = soundKey,
                                                            nameAr = soundTitle,
                                                            descriptionAr = soundDesc,
                                                            audioUrl = "android.resource://com.example/raw/${soundKey.removePrefix("raw_")}",
                                                            category = "salawat",
                                                            isPreset = true
                                                        )
                                                        editingSalawatSound = target
                                                        editSalawatSoundName = target.nameAr
                                                        editSalawatSoundDesc = target.descriptionAr
                                                        editSalawatSoundUrl = target.audioUrl
                                                    },
                                                    modifier = Modifier.size(34.dp).testTag("unified_edit_salawat_$soundKey")
                                                ) {
                                                    Icon(Icons.Filled.Edit, contentDescription = "تعديل الصوت", tint = GoldAccent, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                            IconButton(onClick = { onPlaySalawatTest(soundKey) }, modifier = Modifier.size(32.dp)) {
                                                Icon(Icons.Filled.VolumeUp, contentDescription = "استماع", tint = EmeraldLight, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }

                            studioSalawatAudios.forEach { customAudio ->
                                val isSelected = salawatSoundType == customAudio.id
                                Surface(
                                    onClick = { onUpdateSalawatSettings(salawatIntervalMinutes, customAudio.id) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) EmeraldLight.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = if (isSelected) BorderStroke(1.dp, EmeraldLight) else null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp)
                                        .testTag("unified_salawat_custom_${customAudio.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = { onUpdateSalawatSettings(salawatIntervalMinutes, customAudio.id) },
                                                colors = RadioButtonDefaults.colors(selectedColor = EmeraldLight)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = customAudio.nameAr,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = customAudio.descriptionAr.ifBlank { "صوت مضاف من قسم صانع التطبيق" },
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = {
                                                    editingSalawatSound = customAudio
                                                    editSalawatSoundName = customAudio.nameAr
                                                    editSalawatSoundDesc = customAudio.descriptionAr
                                                    editSalawatSoundUrl = customAudio.audioUrl
                                                },
                                                modifier = Modifier.size(34.dp).testTag("unified_edit_salawat_${customAudio.id}")
                                            ) {
                                                Icon(Icons.Filled.Edit, contentDescription = "تعديل الصوت", tint = GoldAccent, modifier = Modifier.size(16.dp))
                                            }
                                            IconButton(onClick = { onPlaySalawatTest(customAudio.id) }, modifier = Modifier.size(34.dp)) {
                                                Icon(Icons.Filled.VolumeUp, contentDescription = "استماع", tint = EmeraldLight, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. تذكير بعد الأذان (الإقامة) - حسب كل صلاة وتعديل الوقت والصوت
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "تذكير بعد الأذان (الإقامة)",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = DigitFormatter.format("تنبيه بعد الأذان بـ $iqamaMinutesAfter دقيقة", digitType),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = iqamaReminderEnabled,
                                    onCheckedChange = { onUpdateIqamaSettings(it, iqamaMinutesAfter, iqamaSoundType) }
                                )
                            }

                            if (iqamaReminderEnabled) {
                                Text(text = DigitFormatter.format("تعديل وقت الإقامة بعد الأذان (من 5 إلى 30 دقيقة):", digitType), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf(5, 10, 15, 20, 25, 30).forEach { mins ->
                                        val isSelected = iqamaMinutesAfter == mins
                                        Surface(
                                            onClick = { onUpdateIqamaSettings(true, mins, iqamaSoundType) },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = DigitFormatter.format("$mins د", digitType),
                                                fontSize = 10.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                // Sound Picker button
                                val currentIqamaAudio = adhanAudiosList.find { it.id == iqamaSoundType }
                                    ?: adhanAudiosList.find { it.category == "iqama" }
                                    ?: adhanAudiosList.firstOrNull()

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = "صوت الإقامة المعتمد:", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                            Text(text = currentIqamaAudio?.nameAr ?: "صوت الإقامة", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            if (currentIqamaAudio != null) {
                                                IconButton(
                                                    onClick = { onTestAudio(currentIqamaAudio.audioUrl, currentIqamaAudio.nameAr) },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Icon(Icons.Filled.VolumeUp, contentDescription = "استماع", tint = MaterialTheme.colorScheme.primary)
                                                }
                                            }
                                            FilledTonalButton(
                                                onClick = {
                                                    selectedPrayerForSoundModal = "عام"
                                                    showIqamaSoundPicker = true
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(13.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("تعديل الصوت", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. تذكير قبل الصلاة (الدعاء) - تعديل الوقت (5-30د) + النص + الصوت
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "تذكير قبل الصلاة (الدعاء والتنبيه)",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccent
                                    )
                                    Text(
                                        text = DigitFormatter.format("تنبيه قبل الأذان بـ $prePrayerMinutesBefore دقيقة بالدعاء المبارك", digitType),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = prePrayerBigMessage,
                                    onCheckedChange = { onUpdatePrePrayerSettings(it, prePrayerMinutesBefore, prePrayerSoundType) }
                                )
                            }

                            if (prePrayerBigMessage) {
                                Text(text = DigitFormatter.format("تعديل وقت الدعاء قبل الأذان (من 5 إلى 30 دقيقة):", digitType), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf(5, 10, 15, 20, 25, 30).forEach { mins ->
                                        val isSelected = prePrayerMinutesBefore == mins
                                        Surface(
                                            onClick = { onUpdatePrePrayerSettings(true, mins, prePrayerSoundType) },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSelected) GoldAccent else MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = DigitFormatter.format("$mins د", digitType),
                                                fontSize = 10.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                // Editable Dua Text Box
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = GoldAccent.copy(alpha = 0.1f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = "نص دعاء وتنبيه قبل الصلاة:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                                            OutlinedButton(
                                                onClick = {
                                                    currentPrayerForDuaText = "عام"
                                                    customDuaInput = prePrayerDuaCustomText
                                                    showDuaTextDialog = true
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(13.dp), tint = GoldAccent)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("تعديل النص ✍️", fontSize = 10.sp, color = GoldAccent, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Text(
                                            text = prePrayerDuaCustomText,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                // Sound Picker button
                                val currentDuaAudio = adhanAudiosList.find { it.id == prePrayerSoundType }
                                    ?: adhanAudiosList.find { it.category == "dua" }
                                    ?: adhanAudiosList.firstOrNull()

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = GoldAccent.copy(alpha = 0.15f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = "صوت الدعاء المعتمد:", fontSize = 11.sp, color = GoldAccent)
                                            Text(text = currentDuaAudio?.nameAr ?: "دعاء وتنبيه", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            if (currentDuaAudio != null) {
                                                IconButton(
                                                    onClick = { onTestAudio(currentDuaAudio.audioUrl, currentDuaAudio.nameAr) },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Icon(Icons.Filled.VolumeUp, contentDescription = "استماع", tint = GoldAccent)
                                                }
                                            }
                                            FilledTonalButton(
                                                onClick = {
                                                    selectedPrayerForSoundModal = "عام"
                                                    showDuaSoundPicker = true
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(13.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("تعديل الصوت", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. تذكير أذكار ما بعد الصلاة (على شكل نص صامت بدون صوت + تعديل الوقت 5-30د + تعديل النص)
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, EmeraldLight.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "تذكير أذكار بعد الصلاة (بالنص)",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldLight
                                    )
                                    Text(
                                        text = DigitFormatter.format("تنبيه بالنص صامت بدون صوت بعد الصلاة بـ $postPrayerDelayMinutes دقيقة", digitType),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = postPrayerAthkarReminder,
                                    onCheckedChange = { onUpdatePostPrayerAthkar(it, postPrayerAthkarTime) }
                                )
                            }

                            if (postPrayerAthkarReminder) {
                                // Silent Notification Badge
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = EmeraldLight.copy(alpha = 0.15f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Filled.VolumeOff, contentDescription = null, tint = EmeraldLight, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = "تذكير بالنص صامت بدون صوت (يظهر في الإشعارات وعلى الشاشة)",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = EmeraldLight
                                        )
                                    }
                                }

                                Text(text = DigitFormatter.format("تعديل وقت الظهور بعد الصلاة (من 5 إلى 30 دقيقة):", digitType), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf(5, 10, 15, 20, 25, 30).forEach { mins ->
                                        val isSelected = postPrayerDelayMinutes == mins
                                        Surface(
                                            onClick = { onUpdatePostPrayerDelayMinutes(mins) },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSelected) EmeraldLight else MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = DigitFormatter.format("$mins د", digitType),
                                                fontSize = 10.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                // Editable Post-Prayer Athkar Text
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = "النص المقروء لأذكار بعد الصلاة:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldLight)
                                            OutlinedButton(
                                                onClick = {
                                                    postPrayerTextInput = postPrayerCustomText
                                                    showPostPrayerTextDialog = true
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(13.dp), tint = EmeraldLight)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("تعديل النص ✍️", fontSize = 10.sp, color = EmeraldLight, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Text(
                                            text = postPrayerCustomText,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                Button(
                                    onClick = { showFullAthkarDialog = true },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color.Black),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("عرض أذكار الصلاة كاملة 📜 (تذكير بالنص صامت)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // 5. تذكير أذكار الصباح (نص + صوت + تعديل الوقت 5-30د + تعديل النص + تعديل الصوت)
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "تذكير أذكار الصباح (نص + صوت)",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccent
                                    )
                                    Text(
                                        text = DigitFormatter.format("تنبيه بالصوت والنص في الموعد المحدد: $morningAthkarTime", digitType),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = morningAthkarReminder,
                                    onCheckedChange = { onUpdateMorningAthkar(it, morningAthkarTime) }
                                )
                            }

                            if (morningAthkarReminder) {
                                Text(text = DigitFormatter.format("أوقات مقترحة سريعة لأذكار الصباح (من 5 إلى 30 دقيقة بعد الشروق/الفجر):", digitType), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf("05:30" to "5د", "06:00" to "10د", "06:30" to "15د", "07:00" to "20د", "07:30" to "30د").forEach { (timeVal, lbl) ->
                                        val isSelected = morningAthkarTime == timeVal
                                        Surface(
                                            onClick = { onUpdateMorningAthkar(true, timeVal) },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSelected) GoldAccent else MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = DigitFormatter.format(lbl, digitType),
                                                fontSize = 10.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        val parts = morningAthkarTime.split(":")
                                        morningHourInput = DigitFormatter.format(parts.getOrNull(0) ?: "06", "western")
                                        morningMinInput = DigitFormatter.format(parts.getOrNull(1) ?: "00", "western")
                                        showMorningTimeDialog = true
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 42.dp)
                                        .testTag("morning_manual_time_btn")
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(15.dp), tint = GoldAccent)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = DigitFormatter.format("كتابة توقيت أذكار الصباح يدوياً ($morningAthkarTime)", digitType),
                                        fontSize = 11.sp,
                                        color = GoldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // Custom Morning Text Box
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = GoldAccent.copy(alpha = 0.1f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = "نص أذكار الصباح:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                                            OutlinedButton(
                                                onClick = {
                                                    morningTextInput = morningAthkarCustomText
                                                    showMorningTextDialog = true
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(13.dp), tint = GoldAccent)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("تعديل النص ✍️", fontSize = 10.sp, color = GoldAccent, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Text(
                                            text = morningAthkarCustomText,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                // Sound Notification Toggle Switch for Morning Athkar
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "تشغيل الإشعار الصوتي لأذكار الصباح",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (morningAthkarSoundEnabled) "مفعّل: تشغيل الصوت المعتمد مع الإشعار" else "صامت: تذكير بالنص فقط دون صوت",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Switch(
                                            checked = morningAthkarSoundEnabled,
                                            onCheckedChange = onToggleMorningAthkarSound
                                        )
                                    }
                                }

                                if (morningAthkarSoundEnabled) {
                                    // Sound Picker button
                                    val currentMorningAudio = adhanAudiosList.find { it.id == morningAthkarSoundId }
                                        ?: adhanAudiosList.find { it.category == "athkar" }
                                        ?: adhanAudiosList.firstOrNull()

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = GoldAccent.copy(alpha = 0.15f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(text = "صوت أذكار الصباح المعتمد:", fontSize = 11.sp, color = GoldAccent)
                                                Text(text = currentMorningAudio?.nameAr ?: "صوت أذكار الصباح", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                if (currentMorningAudio != null) {
                                                    IconButton(
                                                        onClick = { onTestAudio(currentMorningAudio.audioUrl, currentMorningAudio.nameAr) },
                                                        modifier = Modifier.size(32.dp)
                                                    ) {
                                                        Icon(Icons.Filled.VolumeUp, contentDescription = "استماع", tint = GoldAccent)
                                                    }
                                                }
                                                FilledTonalButton(
                                                    onClick = { showMorningSoundPicker = true },
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(13.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("تعديل الصوت", fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 6. تذكير أذكار المساء (نص + صوت + تعديل الوقت 5-30د + تعديل النص + تعديل الصوت)
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "تذكير أذكار المساء (نص + صوت)",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = DigitFormatter.format("تنبيه بالصوت والنص في الموعد المحدد: $eveningAthkarTime", digitType),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = eveningAthkarReminder,
                                    onCheckedChange = { onUpdateEveningAthkar(it, eveningAthkarTime) }
                                )
                            }

                            if (eveningAthkarReminder) {
                                Text(text = DigitFormatter.format("أوقات مقترحة سريعة لأذكار المساء (من 5 إلى 30 دقيقة بعد العصر):", digitType), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf("15:30" to "5د", "16:00" to "10د", "16:30" to "15د", "17:00" to "20د", "17:30" to "30د").forEach { (timeVal, lbl) ->
                                        val isSelected = eveningAthkarTime == timeVal
                                        Surface(
                                            onClick = { onUpdateEveningAthkar(true, timeVal) },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = DigitFormatter.format(lbl, digitType),
                                                fontSize = 10.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        val parts = eveningAthkarTime.split(":")
                                        eveningHourInput = DigitFormatter.format(parts.getOrNull(0) ?: "15", "western")
                                        eveningMinInput = DigitFormatter.format(parts.getOrNull(1) ?: "00", "western")
                                        showEveningTimeDialog = true
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 42.dp)
                                        .testTag("evening_manual_time_btn")
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = DigitFormatter.format("كتابة توقيت أذكار المساء يدوياً ($eveningAthkarTime)", digitType),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // Custom Evening Text Box
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = "نص أذكار المساء:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            OutlinedButton(
                                                onClick = {
                                                    eveningTextInput = eveningAthkarCustomText
                                                    showEveningTextDialog = true
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("تعديل النص ✍️", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Text(
                                            text = eveningAthkarCustomText,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                // Sound Notification Toggle Switch for Evening Athkar
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "تشغيل الإشعار الصوتي لأذكار المساء",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (eveningAthkarSoundEnabled) "مفعّل: تشغيل الصوت المعتمد مع الإشعار" else "صامت: تذكير بالنص فقط دون صوت",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Switch(
                                            checked = eveningAthkarSoundEnabled,
                                            onCheckedChange = onToggleEveningAthkarSound
                                        )
                                    }
                                }

                                if (eveningAthkarSoundEnabled) {
                                    // Sound Picker button
                                    val currentEveningAudio = adhanAudiosList.find { it.id == eveningAthkarSoundId }
                                        ?: adhanAudiosList.find { it.category == "athkar" }
                                        ?: adhanAudiosList.firstOrNull()

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(text = "صوت أذكار المساء المعتمد:", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                                Text(text = currentEveningAudio?.nameAr ?: "صوت أذكار المساء", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                if (currentEveningAudio != null) {
                                                    IconButton(
                                                        onClick = { onTestAudio(currentEveningAudio.audioUrl, currentEveningAudio.nameAr) },
                                                        modifier = Modifier.size(32.dp)
                                                    ) {
                                                        Icon(Icons.Filled.VolumeUp, contentDescription = "استماع", tint = MaterialTheme.colorScheme.primary)
                                                    }
                                                }
                                                FilledTonalButton(
                                                    onClick = { showEveningSoundPicker = true },
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(13.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("تعديل الصوت", fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 7. نافذة إشعار الأذان (عادي أو شاشة كاملة مع خيارات صورة متحركة أو فيديو)
                item {
                    val adhanContext = LocalContext.current
                    val adhanPrefs = remember(adhanContext) { AppPreferences(adhanContext) }
                    val visualMode by adhanPrefs.adhanWindowVisualMode.collectAsStateWithLifecycle()
                    val selectedScene by adhanPrefs.adhanWindowScene.collectAsStateWithLifecycle()

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("adhan_window_mode_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Fullscreen, contentDescription = null, tint = GoldAccent)
                                Column {
                                    Text(
                                        text = "نافذة إشعار الأذان",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccent
                                    )
                                    Text(
                                        text = "اختر طريقة ظهور تنبيه الأذان ونمط العرض (صورة متحركة أو فيديو)",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    "normal" to "نافذة إشعار عادية",
                                    "fullscreen" to "شاشة كاملة تملأ الهاتف"
                                ).forEach { (modeKey, modeTitle) ->
                                    val selected = adhanNotificationMode == modeKey
                                    Surface(
                                        onClick = { onUpdateAdhanNotificationMode(modeKey) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        border = BorderStroke(
                                            1.5.dp,
                                            if (selected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("adhan_mode_$modeKey")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            RadioButton(
                                                selected = selected,
                                                onClick = { onUpdateAdhanNotificationMode(modeKey) }
                                            )
                                            Text(
                                                text = modeTitle,
                                                fontSize = 11.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                            Text(
                                text = "خلفية ونمط شاشة الأذان",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    "animated" to "صورة متحركة",
                                    "video" to "فيديو",
                                    "static" to "صورة ثابتة"
                                ).forEach { (vMode, vTitle) ->
                                    val selected = visualMode == vMode
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            adhanPrefs.setAdhanWindowVisualMode(vMode)
                                            onUpdateAdhanNotificationMode("fullscreen")
                                        },
                                        label = {
                                            Text(
                                                text = vTitle,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("adhan_visual_mode_$vMode"),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = GoldAccent.copy(alpha = 0.2f),
                                            selectedLabelColor = GoldAccent
                                        )
                                    )
                                }
                            }

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(
                                    listOf(
                                        "minarets_sunset" to "مآذن الحرم",
                                        "twilight_mosque" to "مسجد الغسق",
                                        "kaaba_night" to "الكعبة المشرفة",
                                        "emerald_lantern" to "فانوس الزمرد"
                                    )
                                ) { (sceneKey, sceneTitle) ->
                                    val selected = selectedScene == sceneKey
                                    FilterChip(
                                        selected = selected,
                                        onClick = { adhanPrefs.setAdhanWindowScene(sceneKey) },
                                        label = { Text(sceneTitle, fontSize = 11.sp) },
                                        modifier = Modifier.testTag("adhan_scene_$sceneKey"),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                            selectedLabelColor = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onTestAdhanWindowMode,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("test_adhan_window_mode_button")
                                ) {
                                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("تجربة التنبيه", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = {
                                        val city = adhanPrefs.selectedCity.value.nameAr
                                        val intent = Intent(adhanContext, FullScreenAdhanActivity::class.java).apply {
                                            putExtra("prayer_name", "صلاة المغرب")
                                            putExtra("prayer_time", "18:15")
                                            putExtra("city_name", city)
                                        }
                                        adhanContext.startActivity(intent)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("open_adhan_visual_preview_btn")
                                ) {
                                    Icon(Icons.Filled.PlayCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("معاينة النافذة", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // 8. تذكير أذكار الاستيقاظ من النوم وأذكار النوم
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sleep_wakeup_athkar_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, EmeraldLight.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "أذكار الاستيقاظ من النوم وأذكار النوم",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldLight
                            )

                            // Wake-up Athkar
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "تذكير أذكار الاستيقاظ من النوم",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = DigitFormatter.format("موعد التذكير اليومي: $wakeupAthkarTime", digitType),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = wakeupAthkarReminder,
                                    onCheckedChange = { onUpdateWakeupAthkar(it, wakeupAthkarTime) }
                                )
                            }

                            if (wakeupAthkarReminder) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf("04:30", "05:00", "05:30", "06:00", "06:30").forEach { timeVal ->
                                        val isSelected = wakeupAthkarTime == timeVal
                                        Surface(
                                            onClick = { onUpdateWakeupAthkar(true, timeVal) },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSelected) GoldAccent else MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = DigitFormatter.format(timeVal, digitType),
                                                fontSize = 10.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        val parts = wakeupAthkarTime.split(":")
                                        wakeupHourInput = DigitFormatter.format(parts.getOrNull(0) ?: "05", "western")
                                        wakeupMinInput = DigitFormatter.format(parts.getOrNull(1) ?: "30", "western")
                                        showWakeupTimeDialog = true
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 42.dp)
                                        .testTag("wakeup_manual_time_btn")
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(15.dp), tint = GoldAccent)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = DigitFormatter.format("كتابة توقيت الاستيقاظ يدوياً ($wakeupAthkarTime)", digitType),
                                        fontSize = 11.sp,
                                        color = GoldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // Custom Wakeup Athkar Text Box
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = GoldAccent.copy(alpha = 0.1f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = "نص أذكار الاستيقاظ من النوم:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                                            OutlinedButton(
                                                onClick = {
                                                    wakeupTextInput = wakeupAthkarCustomText
                                                    showWakeupTextDialog = true
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier.testTag("edit_wakeup_text_btn")
                                            ) {
                                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(13.dp), tint = GoldAccent)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("تعديل النص ✍️", fontSize = 10.sp, color = GoldAccent, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Text(
                                            text = wakeupAthkarCustomText,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                // Sound Notification Toggle Switch for Wakeup Athkar
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "تشغيل الإشعار الصوتي لأذكار الاستيقاظ",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (wakeupAthkarSoundEnabled) "مفعّل: تشغيل الصوت مع الإشعار مع إمكانية الإلغاء" else "ملغى / صامت: تذكير بالنص فقط دون صوت",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Switch(
                                            checked = wakeupAthkarSoundEnabled,
                                            onCheckedChange = { enabled ->
                                                onToggleWakeupAthkarSound(enabled)
                                                if (!enabled) onStopAthkarAlert()
                                            },
                                            modifier = Modifier.testTag("wakeup_sound_switch")
                                        )
                                    }
                                }

                                if (wakeupAthkarSoundEnabled) {
                                    val currentWakeupAudio = adhanAudiosList.find { it.id == wakeupAthkarSoundId }
                                        ?: adhanAudiosList.find { it.id == "raw_athkar_wakeup" }
                                        ?: adhanAudiosList.firstOrNull()
                                    val isWakeupPlaying = isAthkarAlertPlaying && activeAthkarAlertSoundId == wakeupAthkarSoundId

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(text = "صوت أذكار الاستيقاظ المعتمد:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Text(
                                                        text = currentWakeupAudio?.nameAr
                                                            ?: com.example.data.local.AlertSoundsCatalog.resolveSoundName(wakeupAthkarSoundId, adhanAudiosList),
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                OutlinedButton(
                                                    onClick = { showWakeupSoundPicker = true },
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("wakeup_pick_sound_btn")
                                                ) {
                                                    Icon(Icons.Filled.Edit, contentDescription = "تعديل الصوت", modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("تعديل الصوت", fontSize = 11.sp)
                                                }
                                            }

                                            OutlinedButton(
                                                onClick = {
                                                    if (isWakeupPlaying) {
                                                        onStopAthkarAlert()
                                                    } else {
                                                        onPlayAthkarAlertTest(wakeupAthkarSoundId)
                                                    }
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .testTag("wakeup_play_stop_btn")
                                            ) {
                                                Icon(
                                                    if (isWakeupPlaying) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                                                    contentDescription = if (isWakeupPlaying) "إيقاف الصوت" else "تشغيل الصوت",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (isWakeupPlaying) "إيقاف الصوت" else "تشغيل وتجربة الصوت",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                            // Sleep Athkar
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "تذكير أذكار النوم",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = DigitFormatter.format("موعد التذكير اليومي: $sleepAthkarTime", digitType),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = sleepAthkarReminder,
                                    onCheckedChange = { onUpdateSleepAthkar(it, sleepAthkarTime) }
                                )
                            }

                            if (sleepAthkarReminder) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf("21:00", "21:30", "22:00", "22:30", "23:30").forEach { timeVal ->
                                        val isSelected = sleepAthkarTime == timeVal
                                        Surface(
                                            onClick = { onUpdateSleepAthkar(true, timeVal) },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSelected) EmeraldLight else MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = DigitFormatter.format(timeVal, digitType),
                                                fontSize = 10.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        val parts = sleepAthkarTime.split(":")
                                        sleepHourInput = DigitFormatter.format(parts.getOrNull(0) ?: "22", "western")
                                        sleepMinInput = DigitFormatter.format(parts.getOrNull(1) ?: "00", "western")
                                        showSleepTimeDialog = true
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 42.dp)
                                        .testTag("sleep_manual_time_btn")
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(15.dp), tint = EmeraldLight)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = DigitFormatter.format("كتابة توقيت أذكار النوم يدوياً ($sleepAthkarTime)", digitType),
                                        fontSize = 11.sp,
                                        color = EmeraldLight,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // Custom Sleep Athkar Text Box
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = EmeraldLight.copy(alpha = 0.1f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = "نص أذكار النوم:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldLight)
                                            OutlinedButton(
                                                onClick = {
                                                    sleepTextInput = sleepAthkarCustomText
                                                    showSleepTextDialog = true
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier.testTag("edit_sleep_text_btn")
                                            ) {
                                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(13.dp), tint = EmeraldLight)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("تعديل النص ✍️", fontSize = 10.sp, color = EmeraldLight, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Text(
                                            text = sleepAthkarCustomText,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                // Sound Notification Toggle Switch for Sleep Athkar
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "تشغيل الإشعار الصوتي لأذكار النوم",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (sleepAthkarSoundEnabled) "مفعّل: تشغيل الصوت مع الإشعار مع إمكانية الإلغاء" else "ملغى / صامت: تذكير بالنص فقط دون صوت",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Switch(
                                            checked = sleepAthkarSoundEnabled,
                                            onCheckedChange = { enabled ->
                                                onToggleSleepAthkarSound(enabled)
                                                if (!enabled) onStopAthkarAlert()
                                            },
                                            modifier = Modifier.testTag("sleep_sound_switch")
                                        )
                                    }
                                }

                                if (sleepAthkarSoundEnabled) {
                                    val currentSleepAudio = adhanAudiosList.find { it.id == sleepAthkarSoundId }
                                        ?: adhanAudiosList.find { it.id == "raw_adhan_fajr_khashi" }
                                        ?: adhanAudiosList.firstOrNull()
                                    val isSleepPlaying = isAthkarAlertPlaying && activeAthkarAlertSoundId == sleepAthkarSoundId

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(text = "صوت أذكار النوم المعتمد:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Text(
                                                        text = currentSleepAudio?.nameAr
                                                            ?: com.example.data.local.AlertSoundsCatalog.resolveSoundName(sleepAthkarSoundId, adhanAudiosList),
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                OutlinedButton(
                                                    onClick = { showSleepSoundPicker = true },
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("sleep_pick_sound_btn")
                                                ) {
                                                    Icon(Icons.Filled.Edit, contentDescription = "تعديل الصوت", modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("تعديل الصوت", fontSize = 11.sp)
                                                }
                                            }

                                            OutlinedButton(
                                                onClick = {
                                                    if (isSleepPlaying) {
                                                        onStopAthkarAlert()
                                                    } else {
                                                        onPlayAthkarAlertTest(sleepAthkarSoundId)
                                                    }
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .testTag("sleep_play_stop_btn")
                                            ) {
                                                Icon(
                                                    if (isSleepPlaying) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                                                    contentDescription = if (isSleepPlaying) "إيقاف الصوت" else "تشغيل الصوت",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (isSleepPlaying) "إيقاف الصوت" else "تشغيل وتجربة الصوت",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ==========================================
        // TAB 3: دقائق المواقيت (Prayer Time Adjustments)
        // ==========================================
        if (selectedTab == 2) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "تعديل دقائق كل صلاة يدوياً", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(text = "لضبط المواقيت بدقة حسب المسجد المحلي (+/- دقائق)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(onClick = onResetOffsets) {
                            Text("إعادة ضبط", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }

                items(PrayerType.values()) { prayer ->
                    val offset = prayerOffsets[prayer] ?: 0
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = prayer.arName, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (offset > 0) "+$offset دقيقة" else if (offset < 0) "$offset دقيقة" else "الموعد الرسمي",
                                    fontSize = 11.sp,
                                    color = if (offset != 0) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { onSetOffset(prayer, offset - 1) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Filled.Remove, contentDescription = "تقليل دقيقة")
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.widthIn(min = 40.dp)
                                ) {
                                    Text(
                                        text = "$offset",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }

                                IconButton(
                                    onClick = { onSetOffset(prayer, offset + 1) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "زيادة دقيقة")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ==========================================
    // DIALOGS
    // ==========================================

    // 2. Pick Sound Dialog for Friday First Adhan
    if (showFridayFirstSoundPicker) {
        AlertDialog(
            onDismissRequest = { showFridayFirstSoundPicker = false },
            title = {
                Text("اختر صوت الأذان الأول ليوم الجمعة", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = GoldAccent)
            },
            text = {
                val availableAudios = adhanAudiosList.filter { it.category == "friday" || it.category == "adhan" }
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 350.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(availableAudios) { audio ->
                        val isSelected = audio.id == fridayFirstAdhanSoundId
                        Card(
                            onClick = {
                                onUpdateFridayFirstSound(audio.id)
                                showFridayFirstSoundPicker = false
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                            ),
                            border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            onUpdateFridayFirstSound(audio.id)
                                            showFridayFirstSoundPicker = false
                                        }
                                    )
                                    Column {
                                        Text(text = audio.nameAr, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(text = audio.descriptionAr, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                IconButton(onClick = { onTestAudio(audio.audioUrl, audio.nameAr) }) {
                                    Icon(Icons.Filled.VolumeUp, contentDescription = "استماع", tint = GoldAccent)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFridayFirstSoundPicker = false }) {
                    Text("إغلاق")
                }
            }
        )
    }

    // 3. Pick Sound Dialog for Friday Second Adhan
    if (showFridaySecondSoundPicker) {
        AlertDialog(
            onDismissRequest = { showFridaySecondSoundPicker = false },
            title = {
                Text("اختر صوت الأذان الثاني ليوم الجمعة", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = GoldAccent)
            },
            text = {
                val availableAudios = adhanAudiosList.filter { it.category == "friday" || it.category == "adhan" }
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 350.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(availableAudios) { audio ->
                        val isSelected = audio.id == fridaySecondAdhanSoundId
                        Card(
                            onClick = {
                                onUpdateFridaySecondSound(audio.id)
                                showFridaySecondSoundPicker = false
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                            ),
                            border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            onUpdateFridaySecondSound(audio.id)
                                            showFridaySecondSoundPicker = false
                                        }
                                    )
                                    Column {
                                        Text(text = audio.nameAr, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(text = audio.descriptionAr, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                IconButton(onClick = { onTestAudio(audio.audioUrl, audio.nameAr) }) {
                                    Icon(Icons.Filled.VolumeUp, contentDescription = "استماع", tint = GoldAccent)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFridaySecondSoundPicker = false }) {
                    Text("إغلاق")
                }
            }
        )
    }

    // Morning Athkar Sound Picker Dialog
    if (showMorningSoundPicker) {
        AlertDialog(
            onDismissRequest = { showMorningSoundPicker = false },
            title = { Text("اختيار صوت أذكار الصباح", fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 340.dp)) {
                    val candidateSounds = adhanAudiosList.filter { it.category in listOf("athkar", "reminder", "adhan") }
                    items(candidateSounds, key = { it.id }) { audio ->
                        val isSelected = morningAthkarSoundId == audio.id
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    onUpdateMorningAthkarSound(audio.id)
                                    showMorningSoundPicker = false
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            onUpdateMorningAthkarSound(audio.id)
                                            showMorningSoundPicker = false
                                        }
                                    )
                                    Column {
                                        Text(text = audio.nameAr, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(text = audio.descriptionAr, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                IconButton(onClick = { onTestAudio(audio.audioUrl, audio.nameAr) }) {
                                    Icon(Icons.Filled.VolumeUp, contentDescription = "استماع", tint = GoldAccent)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMorningSoundPicker = false }) {
                    Text("إغلاق")
                }
            }
        )
    }

    // Evening Athkar Sound Picker Dialog
    if (showEveningSoundPicker) {
        AlertDialog(
            onDismissRequest = { showEveningSoundPicker = false },
            title = { Text("اختيار صوت أذكار المساء", fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 340.dp)) {
                    val candidateSounds = adhanAudiosList.filter { it.category in listOf("athkar", "reminder", "adhan") }
                    items(candidateSounds, key = { it.id }) { audio ->
                        val isSelected = eveningAthkarSoundId == audio.id
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    onUpdateEveningAthkarSound(audio.id)
                                    showEveningSoundPicker = false
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) GoldAccent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            onUpdateEveningAthkarSound(audio.id)
                                            showEveningSoundPicker = false
                                        }
                                    )
                                    Column {
                                        Text(text = audio.nameAr, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(text = audio.descriptionAr, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                IconButton(onClick = { onTestAudio(audio.audioUrl, audio.nameAr) }) {
                                    Icon(Icons.Filled.VolumeUp, contentDescription = "استماع", tint = GoldAccent)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showEveningSoundPicker = false }) {
                    Text("إغلاق")
                }
            }
        )
    }

    // Wakeup Athkar Sound Picker Dialog
    if (showWakeupSoundPicker) {
        AlertDialog(
            onDismissRequest = { showWakeupSoundPicker = false },
            title = { Text("اختيار صوت أذكار الاستيقاظ من النوم", fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 340.dp)) {
                    items(adhanAudiosList, key = { it.id }) { audio ->
                        val isSelected = wakeupAthkarSoundId == audio.id
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    onUpdateWakeupAthkarSound(audio.id)
                                    showWakeupSoundPicker = false
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            onUpdateWakeupAthkarSound(audio.id)
                                            showWakeupSoundPicker = false
                                        }
                                    )
                                    Column {
                                        Text(text = audio.nameAr, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(text = audio.descriptionAr, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                IconButton(onClick = { onTestAudio(audio.audioUrl, audio.nameAr) }) {
                                    Icon(Icons.Filled.VolumeUp, contentDescription = "استماع", tint = GoldAccent)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showWakeupSoundPicker = false }) {
                    Text("إغلاق")
                }
            }
        )
    }

    // Sleep Athkar Sound Picker Dialog
    if (showSleepSoundPicker) {
        AlertDialog(
            onDismissRequest = { showSleepSoundPicker = false },
            title = { Text("اختيار صوت أذكار النوم", fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 340.dp)) {
                    items(adhanAudiosList, key = { it.id }) { audio ->
                        val isSelected = sleepAthkarSoundId == audio.id
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    onUpdateSleepAthkarSound(audio.id)
                                    showSleepSoundPicker = false
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            onUpdateSleepAthkarSound(audio.id)
                                            showSleepSoundPicker = false
                                        }
                                    )
                                    Column {
                                        Text(text = audio.nameAr, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(text = audio.descriptionAr, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                IconButton(onClick = { onTestAudio(audio.audioUrl, audio.nameAr) }) {
                                    Icon(Icons.Filled.VolumeUp, contentDescription = "استماع", tint = GoldAccent)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSleepSoundPicker = false }) {
                    Text("إغلاق")
                }
            }
        )
    }

    // 3. Morning Athkar Time Dialog
    if (showMorningTimeDialog) {
        AlertDialog(
            onDismissRequest = { showMorningTimeDialog = false },
            title = { Text("تحديد وقت إشعار أذكار الصباح", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(DigitFormatter.format("حدد الساعة (00-23) والدقيقة (00-59):", digitType), fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = morningHourInput,
                            onValueChange = { raw ->
                                morningHourInput = DigitFormatter.format(raw, "western").filter { it.isDigit() }.take(2)
                            },
                            label = { Text("الساعة") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.width(84.dp).testTag("morning_hour_input"),
                            singleLine = true
                        )
                        Text(text = " : ", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = morningMinInput,
                            onValueChange = { raw ->
                                morningMinInput = DigitFormatter.format(raw, "western").filter { it.isDigit() }.take(2)
                            },
                            label = { Text("الدقيقة") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.width(84.dp).testTag("morning_min_input"),
                            singleLine = true
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val hInt = (morningHourInput.toIntOrNull() ?: 6).coerceIn(0, 23)
                        val mInt = (morningMinInput.toIntOrNull() ?: 0).coerceIn(0, 59)
                        val h = hInt.toString().padStart(2, '0')
                        val m = mInt.toString().padStart(2, '0')
                        onUpdateMorningAthkar(true, "$h:$m")
                        showMorningTimeDialog = false
                    }
                ) {
                    Text("حفظ التوقيت")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMorningTimeDialog = false }) { Text("إلغاء") }
            }
        )
    }

    // 4. Evening Athkar Time Dialog
    if (showEveningTimeDialog) {
        AlertDialog(
            onDismissRequest = { showEveningTimeDialog = false },
            title = { Text("تحديد وقت إشعار أذكار المساء", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(DigitFormatter.format("حدد الساعة (00-23) والدقيقة (00-59):", digitType), fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = eveningHourInput,
                            onValueChange = { raw ->
                                eveningHourInput = DigitFormatter.format(raw, "western").filter { it.isDigit() }.take(2)
                            },
                            label = { Text("الساعة") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.width(84.dp).testTag("evening_hour_input"),
                            singleLine = true
                        )
                        Text(text = " : ", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = eveningMinInput,
                            onValueChange = { raw ->
                                eveningMinInput = DigitFormatter.format(raw, "western").filter { it.isDigit() }.take(2)
                            },
                            label = { Text("الدقيقة") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.width(84.dp).testTag("evening_min_input"),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = {
                            eveningHourInput = "15"
                            eveningMinInput = "00"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(DigitFormatter.format("ضبط سريع على 15:00 (المقترح)", digitType), color = Color.Black, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val hInt = (eveningHourInput.toIntOrNull() ?: 15).coerceIn(0, 23)
                        val mInt = (eveningMinInput.toIntOrNull() ?: 0).coerceIn(0, 59)
                        val h = hInt.toString().padStart(2, '0')
                        val m = mInt.toString().padStart(2, '0')
                        onUpdateEveningAthkar(true, "$h:$m")
                        showEveningTimeDialog = false
                    }
                ) {
                    Text("حفظ التوقيت")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEveningTimeDialog = false }) { Text("إلغاء") }
            }
        )
    }

    // 4b. Wake-up Athkar Time Dialog
    if (showWakeupTimeDialog) {
        AlertDialog(
            onDismissRequest = { showWakeupTimeDialog = false },
            title = { Text("تحديد وقت أذكار الاستيقاظ من النوم", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(DigitFormatter.format("اكتب الساعة (00-23) والدقيقة (00-59):", digitType), fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = wakeupHourInput,
                            onValueChange = { raw ->
                                wakeupHourInput = DigitFormatter.format(raw, "western").filter { it.isDigit() }.take(2)
                            },
                            label = { Text("الساعة") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.width(84.dp).testTag("wakeup_hour_input"),
                            singleLine = true
                        )
                        Text(text = " : ", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = wakeupMinInput,
                            onValueChange = { raw ->
                                wakeupMinInput = DigitFormatter.format(raw, "western").filter { it.isDigit() }.take(2)
                            },
                            label = { Text("الدقيقة") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.width(84.dp).testTag("wakeup_min_input"),
                            singleLine = true
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val hInt = (wakeupHourInput.toIntOrNull() ?: 5).coerceIn(0, 23)
                        val mInt = (wakeupMinInput.toIntOrNull() ?: 30).coerceIn(0, 59)
                        val h = hInt.toString().padStart(2, '0')
                        val m = mInt.toString().padStart(2, '0')
                        onUpdateWakeupAthkar(true, "$h:$m")
                        showWakeupTimeDialog = false
                    }
                ) {
                    Text("حفظ التوقيت")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWakeupTimeDialog = false }) { Text("إلغاء") }
            }
        )
    }

    // 4c. Sleep Athkar Time Dialog
    if (showSleepTimeDialog) {
        AlertDialog(
            onDismissRequest = { showSleepTimeDialog = false },
            title = { Text("تحديد وقت أذكار النوم", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(DigitFormatter.format("اكتب الساعة (00-23) والدقيقة (00-59):", digitType), fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = sleepHourInput,
                            onValueChange = { raw ->
                                sleepHourInput = DigitFormatter.format(raw, "western").filter { it.isDigit() }.take(2)
                            },
                            label = { Text("الساعة") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.width(84.dp).testTag("sleep_hour_input"),
                            singleLine = true
                        )
                        Text(text = " : ", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = sleepMinInput,
                            onValueChange = { raw ->
                                sleepMinInput = DigitFormatter.format(raw, "western").filter { it.isDigit() }.take(2)
                            },
                            label = { Text("الدقيقة") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.width(84.dp).testTag("sleep_min_input"),
                            singleLine = true
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val hInt = (sleepHourInput.toIntOrNull() ?: 22).coerceIn(0, 23)
                        val mInt = (sleepMinInput.toIntOrNull() ?: 0).coerceIn(0, 59)
                        val h = hInt.toString().padStart(2, '0')
                        val m = mInt.toString().padStart(2, '0')
                        onUpdateSleepAthkar(true, "$h:$m")
                        showSleepTimeDialog = false
                    }
                ) {
                    Text("حفظ التوقيت")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSleepTimeDialog = false }) { Text("إلغاء") }
            }
        )
    }

    // Post-Prayer Athkar Sound Picker Dialog
    if (showPostPrayerSoundPicker) {
        AlertDialog(
            onDismissRequest = { showPostPrayerSoundPicker = false },
            title = { Text("اختيار صوت أذكار ما بعد الصلاة", fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 340.dp)) {
                    val candidateSounds = adhanAudiosList.filter { it.category in listOf("athkar", "reminder", "adhan") }
                    items(candidateSounds, key = { it.id }) { audio ->
                        val isSelected = postPrayerAthkarSoundId == audio.id
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    onUpdatePostPrayerAthkarSound(audio.id)
                                    showPostPrayerSoundPicker = false
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) EmeraldLight.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            onUpdatePostPrayerAthkarSound(audio.id)
                                            showPostPrayerSoundPicker = false
                                        }
                                    )
                                    Column {
                                        Text(text = audio.nameAr, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(text = audio.descriptionAr, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                IconButton(onClick = { onTestAudio(audio.audioUrl, audio.nameAr) }) {
                                    Icon(Icons.Filled.VolumeUp, contentDescription = "استماع", tint = GoldAccent)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPostPrayerSoundPicker = false }) {
                    Text("إغلاق")
                }
            }
        )
    }

    // 5. Post-Prayer Athkar Time Dialog
    if (showPostPrayerTimeDialog) {
        AlertDialog(
            onDismissRequest = { showPostPrayerTimeDialog = false },
            title = { Text("تحديد وقت إشعار أذكار بعد الصلاة", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("حدد الساعة والدقيقة (مثلاً 05:00 بعد الفجر):", fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = postPrayerHourInput,
                            onValueChange = { if (it.length <= 2) postPrayerHourInput = it },
                            label = { Text("الساعة") },
                            modifier = Modifier.width(80.dp),
                            singleLine = true
                        )
                        Text(text = " : ", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = postPrayerMinInput,
                            onValueChange = { if (it.length <= 2) postPrayerMinInput = it },
                            label = { Text("الدقيقة") },
                            modifier = Modifier.width(80.dp),
                            singleLine = true
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = {
                            postPrayerHourInput = "05"
                            postPrayerMinInput = "00"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("ضبط سريع على 05:00 صباحاً (المقترح)", color = Color.White, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val h = postPrayerHourInput.padStart(2, '0')
                        val m = postPrayerMinInput.padStart(2, '0')
                        onUpdatePostPrayerAthkar(true, "$h:$m")
                        showPostPrayerTimeDialog = false
                    }
                ) {
                    Text("حفظ التوقيت")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPostPrayerTimeDialog = false }) { Text("إلغاء") }
            }
        )
    }

    if (showFullAthkarDialog) {
        FullPostPrayerAthkarBigMessageDialog(
            digitType = digitType,
            onDismiss = { showFullAthkarDialog = false }
        )
    }

    // Modal: Choose sound for Pre-Prayer Dua
    if (showDuaSoundPicker) {
        var applyDuaToAll by remember { mutableStateOf(false) }
        val currentSoundId = prayerScheduleMap[selectedPrayerForSoundModal]?.duaSoundId ?: "raw_athkar_wakeup"
        val availableDuaAudios = adhanAudiosList.filter {
            it.category == "dua" || it.category == "reminder" || it.category == "athkar" || it.category == "adhan"
        }.ifEmpty { adhanAudiosList }

        AlertDialog(
            onDismissRequest = { showDuaSoundPicker = false },
            title = {
                Column {
                    Text(
                        text = "اختر صوت الدعاء والتنبيه لصلاة $selectedPrayerForSoundModal",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = GoldAccent
                    )
                    Text(
                        text = "يمكنك الاستماع للتسجيل وتعيينه للتنبيه قبل الأذان",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 340.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(availableDuaAudios) { audio ->
                            val isSelected = audio.id == currentSoundId
                            Card(
                                onClick = {
                                    if (applyDuaToAll) {
                                        prayerScheduleMap = prayerScheduleMap.mapValues { (_, item) ->
                                            item.copy(duaSoundId = audio.id)
                                        }
                                    } else {
                                        val cur = prayerScheduleMap[selectedPrayerForSoundModal] ?: PrayerScheduleItem(selectedPrayerForSoundModal)
                                        prayerScheduleMap = prayerScheduleMap + (selectedPrayerForSoundModal to cur.copy(duaSoundId = audio.id))
                                    }
                                    val curMins = prayerScheduleMap[selectedPrayerForSoundModal]?.preMinutes ?: 5
                                    onUpdatePrePrayerSettings(true, curMins, audio.id)
                                    showDuaSoundPicker = false
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) GoldAccent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
                                ),
                                border = if (isSelected) BorderStroke(1.5.dp, GoldAccent) else BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = {
                                                if (applyDuaToAll) {
                                                    prayerScheduleMap = prayerScheduleMap.mapValues { (_, item) ->
                                                        item.copy(duaSoundId = audio.id)
                                                    }
                                                } else {
                                                    val cur = prayerScheduleMap[selectedPrayerForSoundModal] ?: PrayerScheduleItem(selectedPrayerForSoundModal)
                                                    prayerScheduleMap = prayerScheduleMap + (selectedPrayerForSoundModal to cur.copy(duaSoundId = audio.id))
                                                }
                                                val curMins = prayerScheduleMap[selectedPrayerForSoundModal]?.preMinutes ?: 5
                                                onUpdatePrePrayerSettings(true, curMins, audio.id)
                                                showDuaSoundPicker = false
                                            },
                                            colors = RadioButtonDefaults.colors(selectedColor = GoldAccent)
                                        )
                                        Column {
                                            Text(text = audio.nameAr, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text(text = audio.descriptionAr, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    IconButton(onClick = { onTestAudio(audio.audioUrl, audio.nameAr) }) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = "استماع", tint = GoldAccent)
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { applyDuaToAll = !applyDuaToAll }
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(
                            checked = applyDuaToAll,
                            onCheckedChange = { applyDuaToAll = it },
                            colors = CheckboxDefaults.colors(checkedColor = GoldAccent)
                        )
                        Text(
                            text = "تطبيق هذا الصوت على جميع الصلوات الخمس",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDuaSoundPicker = false }) {
                    Text("إغلاق")
                }
            }
        )
    }

    // Modal: Choose sound for Iqama
    if (showIqamaSoundPicker) {
        var applyIqamaToAll by remember { mutableStateOf(false) }
        val currentSoundId = prayerScheduleMap[selectedPrayerForSoundModal]?.iqamaSoundId ?: "raw_adhan_fajr_khashi"
        val availableIqamaAudios = adhanAudiosList.filter {
            it.category == "iqama" || it.category == "reminder" || it.category == "adhan"
        }.ifEmpty { adhanAudiosList }

        AlertDialog(
            onDismissRequest = { showIqamaSoundPicker = false },
            title = {
                Column {
                    Text(
                        text = "اختر صوت الإقامة لصلاة $selectedPrayerForSoundModal",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "يمكنك الاستماع للتسجيل وتعيينه لصوت الإقامة بعد الأذان",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 340.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(availableIqamaAudios) { audio ->
                            val isSelected = audio.id == currentSoundId
                            Card(
                                onClick = {
                                    if (applyIqamaToAll) {
                                        prayerScheduleMap = prayerScheduleMap.mapValues { (_, item) ->
                                            item.copy(iqamaSoundId = audio.id)
                                        }
                                    } else {
                                        val cur = prayerScheduleMap[selectedPrayerForSoundModal] ?: PrayerScheduleItem(selectedPrayerForSoundModal)
                                        prayerScheduleMap = prayerScheduleMap + (selectedPrayerForSoundModal to cur.copy(iqamaSoundId = audio.id))
                                    }
                                    val curMins = prayerScheduleMap[selectedPrayerForSoundModal]?.iqamaMinutes ?: 15
                                    onUpdateIqamaSettings(true, curMins, audio.id)
                                    showIqamaSoundPicker = false
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                ),
                                border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = {
                                                if (applyIqamaToAll) {
                                                    prayerScheduleMap = prayerScheduleMap.mapValues { (_, item) ->
                                                        item.copy(iqamaSoundId = audio.id)
                                                    }
                                                } else {
                                                    val cur = prayerScheduleMap[selectedPrayerForSoundModal] ?: PrayerScheduleItem(selectedPrayerForSoundModal)
                                                    prayerScheduleMap = prayerScheduleMap + (selectedPrayerForSoundModal to cur.copy(iqamaSoundId = audio.id))
                                                }
                                                val curMins = prayerScheduleMap[selectedPrayerForSoundModal]?.iqamaMinutes ?: 15
                                                onUpdateIqamaSettings(true, curMins, audio.id)
                                                showIqamaSoundPicker = false
                                            },
                                            colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                                        )
                                        Column {
                                            Text(text = audio.nameAr, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text(text = audio.descriptionAr, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    IconButton(onClick = { onTestAudio(audio.audioUrl, audio.nameAr) }) {
                                        Icon(Icons.Filled.VolumeUp, contentDescription = "استماع", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { applyIqamaToAll = !applyIqamaToAll }
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(
                            checked = applyIqamaToAll,
                            onCheckedChange = { applyIqamaToAll = it },
                            colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                        )
                        Text(
                            text = "تطبيق هذا الصوت على جميع الصلوات الخمس",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showIqamaSoundPicker = false }) {
                    Text("إغلاق")
                }
            }
        )
    }

    // ==========================================
    // TEXT EDITING DIALOGS (Dua, Salawat, Athkar)
    // ==========================================

    // 1. Dua Text Dialog
    if (showDuaTextDialog) {
        AlertDialog(
            onDismissRequest = { showDuaTextDialog = false },
            title = {
                Text(
                    text = "تعديل نص دعاء وتنبيه قبل الصلاة ($currentPrayerForDuaText)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = GoldAccent
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "اكتب النص أو الدعاء الذي تود ظهوره في إشعار التذكير قبل الصلاة:",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = customDuaInput,
                        onValueChange = { customDuaInput = it },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
                        placeholder = { Text("مثال: اللهم إني أسألك الهدى والتقى والعفاف والغنى") },
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (currentPrayerForDuaText == "عام") {
                            onUpdatePrePrayerDuaCustomText(customDuaInput)
                        } else {
                            val cur = prayerScheduleMap[currentPrayerForDuaText] ?: PrayerScheduleItem(currentPrayerForDuaText)
                            prayerScheduleMap = prayerScheduleMap + (currentPrayerForDuaText to cur.copy(customDuaText = customDuaInput))
                        }
                        showDuaTextDialog = false
                    }
                ) {
                    Text("حفظ النص")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDuaTextDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // 2. Salawat Text Dialog
    if (showSalawatTextDialog) {
        AlertDialog(
            onDismissRequest = { showSalawatTextDialog = false },
            title = {
                Text(
                    text = "تعديل نص التذكير بالصلاة على النبي ﷺ",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = EmeraldLight
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "اكتب نص الصلاة على النبي ﷺ المفضل لديك للتنبيه الدوري:",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = salawatTextInput,
                        onValueChange = { salawatTextInput = it },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
                        placeholder = { Text("اللهم صل وسلم على نبينا محمد ﷺ") },
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateSalawatCustomText(salawatTextInput)
                        showSalawatTextDialog = false
                    }
                ) {
                    Text("حفظ النص")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSalawatTextDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // 3. Morning Athkar Text Dialog
    if (showMorningTextDialog) {
        AlertDialog(
            onDismissRequest = { showMorningTextDialog = false },
            title = {
                Text(
                    text = "تعديل نص أذكار الصباح",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = GoldAccent
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "اكتب نص الذكر أو التنبيه لأذكار الصباح:",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = morningTextInput,
                        onValueChange = { morningTextInput = it },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
                        placeholder = { Text("أصبحنا وأصبح الملك لله والحمد لله...") },
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateMorningAthkarCustomText(morningTextInput)
                        showMorningTextDialog = false
                    }
                ) {
                    Text("حفظ النص")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMorningTextDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // 4. Evening Athkar Text Dialog
    if (showEveningTextDialog) {
        AlertDialog(
            onDismissRequest = { showEveningTextDialog = false },
            title = {
                Text(
                    text = "تعديل نص أذكار المساء",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "اكتب نص الذكر أو التنبيه لأذكار المساء:",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = eveningTextInput,
                        onValueChange = { eveningTextInput = it },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
                        placeholder = { Text("أمسينا وأمسى الملك لله والحمد لله...") },
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateEveningAthkarCustomText(eveningTextInput)
                        showEveningTextDialog = false
                    }
                ) {
                    Text("حفظ النص")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEveningTextDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // 5. Post Prayer Athkar Text Dialog
    if (showPostPrayerTextDialog) {
        AlertDialog(
            onDismissRequest = { showPostPrayerTextDialog = false },
            title = {
                Text(
                    text = "تعديل نص أذكار ما بعد الصلاة ($currentPrayerForDuaText)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = EmeraldLight
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "اكتب نص الأذكار التي تود ظهورها بعد الصلاة (بالنص صامت بدون صوت):",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = postPrayerTextInput,
                        onValueChange = { postPrayerTextInput = it },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
                        placeholder = { Text(DigitFormatter.format("أستغفر الله (3 مرات)، اللهم أنت السلام ومنك السلام...", digitType)) },
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (currentPrayerForDuaText != "عام") {
                            val cur = prayerScheduleMap[currentPrayerForDuaText] ?: PrayerScheduleItem(currentPrayerForDuaText)
                            prayerScheduleMap = prayerScheduleMap + (currentPrayerForDuaText to cur.copy(customPostAthkarText = postPrayerTextInput))
                        }
                        onUpdatePostPrayerCustomText(postPrayerTextInput)
                        showPostPrayerTextDialog = false
                    }
                ) {
                    Text("حفظ النص")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPostPrayerTextDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // 6. Wake-up Athkar Text Dialog
    if (showWakeupTextDialog) {
        AlertDialog(
            onDismissRequest = { showWakeupTextDialog = false },
            title = {
                Text(
                    text = "تعديل نص أذكار الاستيقاظ من النوم",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = GoldAccent
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "اكتب نص الذكر الذي يظهر في تنبيه الاستيقاظ من النوم:",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = wakeupTextInput,
                        onValueChange = { wakeupTextInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 100.dp)
                            .testTag("wakeup_text_input"),
                        placeholder = { Text("الحمد لله الذي أحيانا بعد ما أماتنا وإليه النشور") },
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateWakeupAthkarCustomText(wakeupTextInput)
                        showWakeupTextDialog = false
                    },
                    modifier = Modifier.testTag("save_wakeup_text_btn")
                ) {
                    Text("حفظ النص")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWakeupTextDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // 7. Sleep Athkar Text Dialog
    if (showSleepTextDialog) {
        AlertDialog(
            onDismissRequest = { showSleepTextDialog = false },
            title = {
                Text(
                    text = "تعديل نص أذكار النوم",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = EmeraldLight
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "اكتب نص الذكر الذي يظهر في تنبيه أذكار النوم:",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = sleepTextInput,
                        onValueChange = { sleepTextInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 100.dp)
                            .testTag("sleep_text_input"),
                        placeholder = { Text("باسمك ربي وضعت جنبي وبك أرفعه...") },
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateSleepAthkarCustomText(sleepTextInput)
                        showSleepTextDialog = false
                    },
                    modifier = Modifier.testTag("save_sleep_text_btn")
                ) {
                    Text("حفظ النص")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSleepTextDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // Dialog for picking prayer-specific adhan sound
    if (showPrayerSoundDialog) {
        val prayerArName = when (selectedPrayerForSoundDialog) {
            PrayerType.FAJR -> "صلاة الفجر"
            PrayerType.DHUHR -> "صلاة الظهر"
            PrayerType.ASR -> "صلاة العصر"
            PrayerType.MAGHRIB -> "صلاة المغرب"
            PrayerType.ISHA -> "صلاة العشاء"
            else -> "الصلاة"
        }
        val currentSelectedSoundId = when (selectedPrayerForSoundDialog) {
            PrayerType.FAJR -> fajrAdhanSound
            PrayerType.DHUHR -> dhuhrAdhanSound
            PrayerType.ASR -> asrAdhanSound
            PrayerType.MAGHRIB -> maghribAdhanSound
            PrayerType.ISHA -> ishaAdhanSound
            else -> selectedMuadhinId
        }

        AlertDialog(
            onDismissRequest = { showPrayerSoundDialog = false },
            title = {
                Text(
                    text = "اختيار صوت أذان $prayerArName",
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp)) {
                        item(key = "default_muadhin_option") {
                            val isDefaultSel = currentSelectedSoundId == "default" || currentSelectedSoundId.isBlank()
                            val mainAudio = adhanAudiosList.find { it.id == selectedMuadhinId }
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable {
                                        onUpdatePrayerAdhanSound(selectedPrayerForSoundDialog, "default")
                                        showPrayerSoundDialog = false
                                    },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isDefaultSel) GoldAccent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
                                ),
                                border = if (isDefaultSel) BorderStroke(1.dp, GoldAccent) else null
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        RadioButton(
                                            selected = isDefaultSel,
                                            onClick = {
                                                onUpdatePrayerAdhanSound(selectedPrayerForSoundDialog, "default")
                                                showPrayerSoundDialog = false
                                            }
                                        )
                                        Column {
                                            Text(text = "الافتراضي (المؤذن الرئيسي المحدد)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = mainAudio?.nameAr ?: "المؤذن العام للتطبيق",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (mainAudio != null) {
                                        IconButton(onClick = { onTestAudio(mainAudio.audioUrl, mainAudio.nameAr) }) {
                                            Icon(Icons.Filled.VolumeUp, contentDescription = "استماع", tint = GoldAccent)
                                        }
                                    }
                                }
                            }
                        }

                        val availableAudios = adhanAudiosList.filter { it.category == "adhan" || it.category == "friday" || it.id.startsWith("custom_snd_") }
                        items(availableAudios, key = { it.id }) { audio ->
                            val isSelected = currentSelectedSoundId == audio.id
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable {
                                        onUpdatePrayerAdhanSound(selectedPrayerForSoundDialog, audio.id)
                                        showPrayerSoundDialog = false
                                    },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) GoldAccent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
                                ),
                                border = if (isSelected) BorderStroke(1.dp, GoldAccent) else null
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = {
                                                onUpdatePrayerAdhanSound(selectedPrayerForSoundDialog, audio.id)
                                                showPrayerSoundDialog = false
                                            }
                                        )
                                        Column {
                                            Text(text = audio.nameAr, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            Text(text = audio.descriptionAr, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    IconButton(onClick = { onTestAudio(audio.audioUrl, audio.nameAr) }) {
                                        Icon(Icons.Filled.VolumeUp, contentDescription = "استماع", tint = GoldAccent)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrayerSoundDialog = false }) {
                    Text("إغلاق")
                }
            }
        )
    }

    editingSalawatSound?.let { targetSound ->
        AlertDialog(
            onDismissRequest = { editingSalawatSound = null },
            title = { Text("تعديل صوت تذكير الصلاة على النبي ﷺ", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editSalawatSoundName,
                        onValueChange = { editSalawatSoundName = it },
                        label = { Text("اسم الصوت") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editSalawatSoundDesc,
                        onValueChange = { editSalawatSoundDesc = it },
                        label = { Text("وصف الصوت") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { onPlaySalawatTest(targetSound.id) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تجربة", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { onStopSalawatTest() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("إيقاف", fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!targetSound.isPreset) {
                        TextButton(
                            onClick = {
                                if (salawatSoundType == targetSound.id) {
                                    onUpdateSalawatSettings(salawatIntervalMinutes, "raw_salawat_muhammad")
                                }
                                onDeleteSound(targetSound.id)
                                editingSalawatSound = null
                            }
                        ) {
                            Text("حذف", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = {
                            onUpdateSound(
                                targetSound.id,
                                editSalawatSoundName.ifBlank { targetSound.nameAr },
                                editSalawatSoundDesc.ifBlank { targetSound.descriptionAr },
                                editSalawatSoundUrl.ifBlank { targetSound.audioUrl },
                                targetSound.category
                            )
                            editingSalawatSound = null
                        }
                    ) {
                        Text("حفظ التعديل")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { editingSalawatSound = null }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

data class PrayerScheduleItem(
    val prayerName: String,
    val preMinutes: Int = 5,
    val preEnabled: Boolean = true,
    val iqamaMinutes: Int = 15,
    val iqamaEnabled: Boolean = true,
    val postAthkarMinutes: Int = 5,
    val postAthkarEnabled: Boolean = true,
    val duaSoundId: String = "raw_adhan_fajr_afasy",
    val iqamaSoundId: String = "raw_adhan_fajr_khashi",
    val volume: Float = 0.85f,
    val selectedDays: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7),
    val customDuaText: String = "اللهم إني أسألك الهدى والتقى والعفاف والغنى",
    val customPostAthkarText: String = "أستغفر الله (3 مرات)، اللهم أنت السلام ومنك السلام، تباركت يا ذا الجلال والإكرام"
)
