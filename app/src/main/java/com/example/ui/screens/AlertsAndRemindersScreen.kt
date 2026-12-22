package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.AlertSoundsCatalog
import com.example.data.local.DailyInspirationType
import com.example.data.local.SpecialOccasionAlarm
import com.example.data.local.SurahReminder
import com.example.data.local.SurahRemindersDefaults
import com.example.data.models.AdhanAudioModel
import com.example.data.services.DigitFormatter
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsAndRemindersScreen(
    onBack: () -> Unit,
    onOpenDrawer: () -> Unit = {},
    postPrayerDelayMinutes: Int = 5,
    onUpdatePostPrayerDelay: (Int) -> Unit = {},
    onSendCenterNotification: () -> Unit = {},
    onPlayTestSound: (String) -> Unit = {},
    digitType: String = "western",
    initialTab: Int = 0,
    focusedDailyType: DailyInspirationType? = null,
    focusedDailyItemId: String? = null,
    dailyFocusNonce: Long = 0L,
    onConsumeDailyFocus: () -> Unit = {},
    ayahEnabled: Boolean = true,
    quoteEnabled: Boolean = true,
    wisdomEnabled: Boolean = true,
    hadithEnabled: Boolean = true,
    dailyNotificationTime: String = "08:00",
    ayahTime: String = dailyNotificationTime,
    quoteTime: String = dailyNotificationTime,
    wisdomTime: String = dailyNotificationTime,
    hadithTime: String = dailyNotificationTime,
    onToggleDailyTypeNotification: (DailyInspirationType, Boolean) -> Unit = { _, _ -> },
    onUpdateDailyNotificationTime: (String) -> Unit = {},
    onUpdateDailyTypeTime: (DailyInspirationType, String) -> Unit = { _, _ -> },
    onSendDailyTestNotification: (DailyInspirationType) -> Unit = {},
    onSpeakDailyText: (String) -> Unit = {},
    onStopDailySpeaking: () -> Unit = {},
    specialOccasions: List<SpecialOccasionAlarm> = AlertSoundsCatalog.getDefaultSpecialOccasions(),
    adhanAudiosList: List<AdhanAudioModel> = emptyList(),
    onUpsertSpecialOccasion: (SpecialOccasionAlarm) -> Unit = {},
    onDeleteSpecialOccasion: (String) -> Unit = {},
    onResetSpecialOccasions: () -> Unit = {},
    surahReminders: List<SurahReminder> = SurahRemindersDefaults.getDefaults(),
    onUpsertSurahReminder: (SurahReminder) -> Unit = {},
    onToggleSurahReminder: (String, Boolean) -> Unit = { _, _ -> },
    onDeleteSurahReminder: (String) -> Unit = {},
    onResetSurahReminders: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler {
        onStopDailySpeaking()
        onBack()
    }

    val darkSlateBg = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surface,
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.background
        )
    )

    // Tabs: 0 = المناسبات والأعياد, 1 = التذكير اليومي, 2 = تنبيه السور
    var selectedTab by remember(initialTab, dailyFocusNonce) {
        mutableStateOf(
            if (dailyFocusNonce > 0L && focusedDailyType != null) 1
            else initialTab.coerceIn(0, 2)
        )
    }

    var editingOccasion by remember { mutableStateOf<SpecialOccasionAlarm?>(null) }
    var editingSurahReminder by remember { mutableStateOf<SurahReminder?>(null) }

    var soundPickerTitle by remember { mutableStateOf<String?>(null) }
    var soundPickerCurrentId by remember { mutableStateOf("raw_adhan_fajr_afasy") }
    var soundPickerCallback by remember { mutableStateOf<(String, String) -> Unit>({ _, _ -> }) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(darkSlateBg)
            .testTag("alerts_and_reminders_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "رجوع", tint = MaterialTheme.colorScheme.onBackground)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "قسم التنبيه والتذكير",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "المناسبات والأعياد والتذكير اليومي",
                        fontSize = 11.sp,
                        color = GoldAccent
                    )
                }

                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Filled.Menu, contentDescription = "القائمة", tint = MaterialTheme.colorScheme.onBackground)
                }
            }

            // Tabs Selector (3 Tabs: Occasions & Eids + Daily Reminder + Surah Reminders)
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = GoldAccent,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.testTag("alerts_tab_occasions"),
                    text = {
                        Text(
                            text = "المناسبات",
                            fontSize = 12.5.sp,
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1
                        )
                    },
                    icon = { Icon(Icons.Filled.Festival, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.testTag("alerts_tab_daily_inspiration"),
                    text = {
                        Text(
                            text = "التذكير اليومي",
                            fontSize = 12.5.sp,
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1
                        )
                    },
                    icon = { Icon(Icons.Filled.TipsAndUpdates, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    modifier = Modifier.testTag("alerts_tab_surah_reminders"),
                    text = {
                        Text(
                            text = "تنبيه السور",
                            fontSize = 12.5.sp,
                            fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1
                        )
                    },
                    icon = { Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }

            // CONTENT BODY
            when (selectedTab) {
                0 -> {
                    SpecialOccasionsEditableTab(
                        occasions = specialOccasions,
                        digitType = digitType,
                        onToggleOccasion = { item, enabled ->
                            onUpsertSpecialOccasion(item.copy(isEnabled = enabled))
                        },
                        onEditOccasion = { item -> editingOccasion = item },
                        onDeleteOccasion = onDeleteSpecialOccasion,
                        onAddOccasion = {
                            editingOccasion = SpecialOccasionAlarm(
                                id = "occ_${System.currentTimeMillis()}",
                                titleAr = "",
                                subtitleAr = "",
                                dateDescAr = "",
                                badgeAr = "مناسبة",
                                time = "06:00",
                                soundId = "raw_adhan_complete",
                                soundName = AlertSoundsCatalog.resolveSoundName("raw_adhan_complete", adhanAudiosList),
                                isEnabled = true
                            )
                        },
                        onResetOccasions = onResetSpecialOccasions,
                        onPlaySound = onPlayTestSound,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                1 -> {
                    DailyInspirationScreen(
                        digitType = digitType,
                        focusedType = focusedDailyType,
                        focusedItemId = focusedDailyItemId,
                        focusNonce = dailyFocusNonce,
                        onConsumeFocus = onConsumeDailyFocus,
                        ayahEnabled = ayahEnabled,
                        quoteEnabled = quoteEnabled,
                        wisdomEnabled = wisdomEnabled,
                        hadithEnabled = hadithEnabled,
                        notificationTime = dailyNotificationTime,
                        ayahTime = ayahTime,
                        quoteTime = quoteTime,
                        wisdomTime = wisdomTime,
                        hadithTime = hadithTime,
                        onToggleTypeNotification = onToggleDailyTypeNotification,
                        onUpdateNotificationTime = onUpdateDailyNotificationTime,
                        onUpdateTypeTime = onUpdateDailyTypeTime,
                        onSendTestNotification = onSendDailyTestNotification,
                        onSpeakText = onSpeakDailyText,
                        onStopSpeaking = onStopDailySpeaking,
                        onBack = {},
                        showHeader = false,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                2 -> {
                    SurahRemindersTab(
                        reminders = surahReminders,
                        digitType = digitType,
                        adhanAudiosList = adhanAudiosList,
                        onToggleReminder = { item, enabled ->
                            onToggleSurahReminder(item.id, enabled)
                        },
                        onEditReminder = { item -> editingSurahReminder = item },
                        onDeleteReminder = onDeleteSurahReminder,
                        onAddReminder = {
                            editingSurahReminder = SurahReminder(
                                id = "surah_${System.currentTimeMillis()}",
                                surahNumber = 18,
                                surahNameAr = "الكهف",
                                titleAr = "",
                                noteAr = "نورٌ لك ما بين الجمعتين",
                                repeatDays = setOf(java.util.Calendar.FRIDAY),
                                time = "10:00",
                                soundId = "raw_pre_adhan_ayah_1",
                                soundName = AlertSoundsCatalog.resolveSoundName("raw_pre_adhan_ayah_1", adhanAudiosList),
                                isEnabled = true
                            )
                        },
                        onResetReminders = onResetSurahReminders,
                        onPlaySound = onPlayTestSound,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // 1. DIALOG: Special Occasion Editor
        if (editingOccasion != null) {
            SpecialOccasionEditorDialog(
                initial = editingOccasion!!,
                digitType = digitType,
                onDismiss = { editingOccasion = null },
                onSave = { updated ->
                    onUpsertSpecialOccasion(updated)
                    editingOccasion = null
                },
                onOpenSoundPicker = { occ, onPicked ->
                    soundPickerTitle = "اختر صوت التنبيه"
                    soundPickerCurrentId = occ.soundId
                    soundPickerCallback = { sId, sName ->
                        onPicked(sId, sName)
                        soundPickerTitle = null
                    }
                },
                onPreviewSound = onPlayTestSound
            )
        }

        // 1b. DIALOG: Surah Reminder Editor
        if (editingSurahReminder != null) {
            SurahReminderEditorDialog(
                initial = editingSurahReminder!!,
                digitType = digitType,
                onDismiss = { editingSurahReminder = null },
                onSave = { updated ->
                    onUpsertSurahReminder(updated)
                    editingSurahReminder = null
                },
                onOpenSoundPicker = { currentId, onPicked ->
                    soundPickerTitle = "اختر صوت تنبيه السورة"
                    soundPickerCurrentId = currentId
                    soundPickerCallback = { sId, sName ->
                        onPicked(sId, sName)
                        soundPickerTitle = null
                    }
                },
                onPreviewSound = onPlayTestSound
            )
        }

        // 2. DIALOG: Sound Picker for Occasions & Surah Reminders
        if (soundPickerTitle != null) {
            AlertSoundPickerDialog(
                title = soundPickerTitle!!,
                currentSoundId = soundPickerCurrentId,
                adhanAudiosList = adhanAudiosList,
                onDismiss = { soundPickerTitle = null },
                onSelectSound = soundPickerCallback,
                onPreviewSound = onPlayTestSound
            )
        }
    }
}

// 5. Full Post-Prayer Athkar Big Message Dialog ("رسالة كبيرة في أذكار الصلاة كاملة بدون صوت")
@Composable
fun FullPostPrayerAthkarBigMessageDialog(
    digitType: String = "western",
    onDismiss: () -> Unit
) {
    var tasbihSubhan by remember { mutableStateOf(0) }
    var tasbihHamd by remember { mutableStateOf(0) }
    var tasbihAkbar by remember { mutableStateOf(0) }
    var isTammamDone by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.98f)
                .fillMaxHeight(0.92f),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            border = BorderStroke(1.5.dp, GoldAccent)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = Color.White)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.VolumeOff, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(18.dp))
                            Text(
                                text = "رسالة أذكار ما بعد الصلاة كاملة",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent
                            )
                        }
                        Text(
                            text = "تذكير صامت بدون صوت • الأذكار المأثورة الصحيحة عن النبي ﷺ",
                            fontSize = 10.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }

                Divider(color = GoldAccent.copy(alpha = 0.4f), thickness = 1.dp, modifier = Modifier.padding(vertical = 10.dp))

                // Scrollable Athkar List
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. الاستغفار
                    item {
                        AthkarItemCard(
                            title = DigitFormatter.format("1. الاستغفار بعد السلام مباشرة (ثلاثاً):", digitType),
                            text = "«أَسْتَغْفِرُ اللهَ، أَسْتَغْفِرُ اللهَ، أَسْتَغْفِرُ اللهَ»\n«اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الجَلَالِ وَالإِكْرَامِ»",
                            countDesc = "مرة واحدة"
                        )
                    }

                    // 2. التهليل والتوحيد
                    item {
                        AthkarItemCard(
                            title = DigitFormatter.format("2. التهليل والتوحيد:", digitType),
                            text = "«لَا إِلَهَ إِلَّا اللهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ المُلْكُ وَلَهُ الحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، اللَّهُمَّ لَا مَانِعَ لِمَا أَعْطَيْتَ، وَلَا مُعْطِيَ لِمَا مَنَعْتَ، وَلَا يَنْفَعُ ذَا الجَدِّ مِنْكَ الجَدُّ»\n\n«لَا إِلَهَ إِلَّا اللهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ المُلْكُ وَلَهُ الحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللهِ، لَا إِلَهَ إِلَّا اللهُ، وَلَا نَعْبُدُ إِلَّا إِيَّاهُ، لَهُ النِّعْمَةُ وَلَهُ الفَضْلُ وَلَهُ الثَّنَاءُ الحَسَنُ، لَا إِلَهَ إِلَّا اللهُ مُخْلِصِينَ لَهُ الدِّينَ وَلَوْ كَرِهَ الكَافِرُونَ»",
                            countDesc = "مرة واحدة بعد كل صلاة"
                        )
                    }

                    // 3. آية الكرسي
                    item {
                        AthkarItemCard(
                            title = DigitFormatter.format("3. آية الكرسي (من قرأها دبر كل صلاة لم يمنعه من دخول الجنة إلا أن يموت):", digitType),
                            text = "«اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ»",
                            countDesc = DigitFormatter.format("سورة البقرة • آية 255", digitType)
                        )
                    }

                    // 4. المعوذات
                    item {
                        AthkarItemCard(
                            title = DigitFormatter.format("4. المعوذات (الإخلاص، الفلق، الناس):", digitType),
                            text = "قراءة {قُلْ هُوَ اللَّهُ أَحَدٌ}، و{قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ}، و{قُلْ أَعُوذُ بِرَبِّ النَّاسِ}\nمرة بعد الظهر والعصر والعشاء، وثلاث مرات بعد الفجر والمغرب.",
                            countDesc = "سنة مؤكدة"
                        )
                    }

                    // 5. التسبيح والتحميد والتكبير التفاعلي (33 لكل منها)
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                            border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = DigitFormatter.format("5. التسبيح والتحميد والتكبير (33 مرة لكل منها):", digitType),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF38BDF8)
                                )

                                // Row of 3 interactive counters
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // SubhanAllah
                                    TasbihClickerColumn(
                                        title = "سُبْحَانَ اللهِ",
                                        count = tasbihSubhan,
                                        target = 33,
                                        digitType = digitType,
                                        onClick = { tasbihSubhan = (tasbihSubhan + 1).coerceAtMost(33) },
                                        color = EmeraldLight,
                                        modifier = Modifier.weight(1f)
                                    )

                                    // Alhamdulillah
                                    TasbihClickerColumn(
                                        title = "الحَمْدُ للهِ",
                                        count = tasbihHamd,
                                        target = 33,
                                        digitType = digitType,
                                        onClick = { tasbihHamd = (tasbihHamd + 1).coerceAtMost(33) },
                                        color = GoldAccent,
                                        modifier = Modifier.weight(1f)
                                    )

                                    // Allahu Akbar
                                    TasbihClickerColumn(
                                        title = "اللهُ أَكْبَرُ",
                                        count = tasbihAkbar,
                                        target = 33,
                                        digitType = digitType,
                                        onClick = { tasbihAkbar = (tasbihAkbar + 1).coerceAtMost(33) },
                                        color = Color(0xFF38BDF8),
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                // تمام المائة
                                Surface(
                                    onClick = { isTammamDone = !isTammamDone },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isTammamDone) EmeraldLight.copy(alpha = 0.2f) else Color(0xFF0F172A),
                                    border = BorderStroke(1.dp, if (isTammamDone) EmeraldLight else Color(0xFF475569)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Checkbox(
                                            checked = isTammamDone,
                                            onCheckedChange = { isTammamDone = it },
                                            colors = CheckboxDefaults.colors(checkedColor = EmeraldLight)
                                        )
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "تمام المائة (غُفرت خطاياه وإن كانت مثل زبد البحر):",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isTammamDone) EmeraldLight else Color.White
                                            )
                                            Text(
                                                text = "«لَا إِلَهَ إِلَّا اللهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ المُلْكُ وَلَهُ الحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ»",
                                                fontSize = 11.sp,
                                                color = Color(0xFFCBD5E1),
                                                textAlign = TextAlign.End
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 6. الأدعية المأثورة
                    item {
                        AthkarItemCard(
                            title = DigitFormatter.format("6. الأدعية المأثورة بعد السلام:", digitType),
                            text = "«اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ»\n\n«رَبِّ قِنِي عَذَابَكَ يَوْمَ تَبْعُثُ عِبَادَكَ»\n\n«اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا» (بعد صلاة الفجر)",
                            countDesc = "مستحب عظيم النفع"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Done Button
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color.Black),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("تمت قراءة الأذكار • جزاك الله خيراً", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun TasbihClickerColumn(
    title: String,
    count: Int,
    target: Int,
    digitType: String = "western",
    onClick: () -> Unit,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF0F172A),
        border = BorderStroke(1.dp, if (count >= target) color else Color(0xFF334155)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = DigitFormatter.format("$count / $target", digitType),
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (count >= target) color else Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                shape = CircleShape,
                color = color.copy(alpha = 0.2f),
                modifier = Modifier.size(24.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (count >= target) Icons.Filled.Check else Icons.Filled.Add,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AthkarItemCard(
    title: String,
    text: String,
    countDesc: String
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        border = BorderStroke(1.dp, Color(0xFF334155))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = GoldAccent.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = countDesc,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent,
                    textAlign = TextAlign.End
                )
            }

            Text(
                text = text,
                fontSize = 13.sp,
                color = Color.White,
                textAlign = TextAlign.End,
                lineHeight = 22.sp
            )
        }
    }
}
