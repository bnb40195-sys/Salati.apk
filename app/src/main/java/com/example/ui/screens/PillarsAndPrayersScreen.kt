package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppPreferences
import com.example.data.local.AsmaulHusnaData
import com.example.data.local.AsmaulHusnaEntry
import com.example.data.local.HijriGuideTopic
import com.example.data.local.HijriMonthEntry
import com.example.data.local.HijriMonthsData
import com.example.data.local.IslamNullifierEntry
import com.example.data.local.IslamPillarEntry
import com.example.data.local.MajorSignEntry
import com.example.data.local.MinorSignEntry
import com.example.data.local.PillarsAndPrayersData
import com.example.data.local.PrayerDefinitionEntry
import com.example.data.local.RuqyahData
import com.example.data.local.RuqyahEntry
import com.example.data.local.SignsOfHourDataset
import com.example.data.local.TawheedConditionEntry
import com.example.data.local.TawheedData
import com.example.data.local.TawheedDivisionEntry
import com.example.data.local.TawheedIntroInfo
import com.example.data.local.YawmAlWaeedInfo
import com.example.data.models.BattleInfo
import com.example.data.models.CityLocation
import com.example.data.models.InventionInfo
import com.example.data.models.ReaderBackgroundsCatalog
import com.example.data.models.ReaderContentDomain
import com.example.data.models.ReaderFontsCatalog
import com.example.data.models.ReaderPlayableItem
import com.example.data.models.ReaderVoicesCatalog
import com.example.data.services.BackgroundReaderController
import com.example.data.services.BackgroundReaderUiState
import com.example.data.services.DigitFormatter
import com.example.data.services.WeatherService
import com.example.ui.components.FontSelectorBottomSheet
import com.example.ui.components.ReaderZoomBar
import com.example.ui.components.ScreenshotListPillRow
import com.example.ui.components.ScreenshotRowAccentBlue
import com.example.ui.components.UnifiedContentReaderScreen
import com.example.ui.components.VoiceSelectorBottomSheet
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

@Composable
fun PillarsAndPrayersScreen(
    initialTab: Int = 0,
    digitType: String = "western",
    islamPillars: List<IslamPillarEntry> = PillarsAndPrayersData.islamPillars,
    imanPillars: List<IslamPillarEntry> = PillarsAndPrayersData.imanPillars,
    prayerDefinitions: List<PrayerDefinitionEntry> = PillarsAndPrayersData.prayerDefinitions,
    ruqyahItems: List<RuqyahEntry> = RuqyahData.items,
    battles: List<BattleInfo> = emptyList(),
    majorConquests: List<BattleInfo> = emptyList(),
    majorSaraya: List<BattleInfo> = emptyList(),
    inventions: List<InventionInfo> = emptyList(),
    asmaulHusna: List<AsmaulHusnaEntry> = AsmaulHusnaData.names,
    hijriMonths: List<HijriMonthEntry> = HijriMonthsData.months,
    hijriGuides: List<HijriGuideTopic> = HijriMonthsData.guideTopics,
    tawheedIntro: TawheedIntroInfo = TawheedData.intro,
    tawheedDivisions: List<TawheedDivisionEntry> = TawheedData.divisions,
    tawheedConditions: List<TawheedConditionEntry> = TawheedData.conditions,
    islamNullifiers: List<IslamNullifierEntry> = TawheedData.nullifiers,
    yawmAlWaeed: YawmAlWaeedInfo = SignsOfHourDataset.yawmAlWaeed,
    minorSigns: List<MinorSignEntry> = SignsOfHourDataset.minorSigns,
    majorSigns: List<MajorSignEntry> = SignsOfHourDataset.majorSigns,
    selectedCity: CityLocation = CityLocation("مكة المكرمة", "Makkah", "السعودية", "Saudi Arabia", 21.4225, 39.8262, 3.0),
    timeFormat: String = "24h",
    weatherService: WeatherService? = null,
    onSpeakText: (String) -> Unit = {},
    onStopSpeaking: () -> Unit = {},
    onOpenDrawer: () -> Unit = {},
    onBack: () -> Unit,
    appPreferences: AppPreferences? = null,
    readerController: BackgroundReaderController? = null,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab.coerceIn(0, 11)) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedRuqyahCategory by remember { mutableStateOf(RuqyahData.categories.first()) }
    var selectedPillar by remember { mutableStateOf<IslamPillarEntry?>(null) }
    var selectedImanPillar by remember { mutableStateOf<IslamPillarEntry?>(null) }
    var selectedPrayer by remember { mutableStateOf<PrayerDefinitionEntry?>(null) }
    var selectedAsma by remember { mutableStateOf<AsmaulHusnaEntry?>(null) }
    var selectedRuqyah by remember { mutableStateOf<RuqyahEntry?>(null) }
    var selectedHijriGuide by remember { mutableStateOf<HijriGuideTopic?>(null) }
    var selectedHijriMonth by remember { mutableStateOf<HijriMonthEntry?>(null) }
    var selectedFullBattle by remember { mutableStateOf<Triple<BattleInfo, List<ReaderPlayableItem>, Int>?>(null) }
    var showVoiceSheet by remember { mutableStateOf(false) }
    var showFontSheet by remember { mutableStateOf(false) }

    var localFontId by remember { mutableStateOf(ReaderFontsCatalog.DEFAULT_FONT_ID) }
    var localFontDelta by remember { mutableIntStateOf(0) }

    val selectedFontId by (appPreferences?.readerFontFamily ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(ReaderFontsCatalog.DEFAULT_FONT_ID)
    }).collectAsStateWithLifecycle()
    val prefFontSizeDelta by (appPreferences?.readerFontSizeDelta ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(0)
    }).collectAsStateWithLifecycle()
    val effectiveFontId = if (appPreferences != null) selectedFontId else localFontId
    val fontSizeDelta = if (appPreferences != null) prefFontSizeDelta else localFontDelta
    val readerFontFamily = remember(effectiveFontId) { ReaderFontsCatalog.resolveFontFamily(effectiveFontId) }
    val selectedBgId by (appPreferences?.readerBackgroundId ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(ReaderBackgroundsCatalog.DEFAULT_BACKGROUND_ID)
    }).collectAsStateWithLifecycle()
    val selectedVoiceId by (appPreferences?.readerVoiceId ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(ReaderVoicesCatalog.DEFAULT_NON_QURAN_VOICE_ID)
    }).collectAsStateWithLifecycle()
    val playbackState by (readerController?.state ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(BackgroundReaderUiState())
    }).collectAsStateWithLifecycle()
    val activeVoice = remember(selectedVoiceId) {
        ReaderVoicesCatalog.getVoiceById(ReaderVoicesCatalog.DEFAULT_NON_QURAN_VOICE_ID)
    }
    val increaseFont: () -> Unit = {
        if (appPreferences != null) appPreferences.setReaderFontSizeDelta(fontSizeDelta + 2)
        else localFontDelta = (localFontDelta + 2).coerceIn(-4, 12)
    }
    val decreaseFont: () -> Unit = {
        if (appPreferences != null) appPreferences.setReaderFontSizeDelta(fontSizeDelta - 2)
        else localFontDelta = (localFontDelta - 2).coerceIn(-4, 12)
    }

    val allBattlesCombined = remember(battles, majorConquests, majorSaraya) {
        val combined = mutableListOf<BattleInfo>()
        combined.addAll(battles)
        majorConquests.forEach { c -> if (combined.none { it.id == c.id }) combined.add(c) }
        majorSaraya.forEach { s -> if (combined.none { it.id == s.id }) combined.add(s) }
        combined
    }

    val toggleImage3And4: () -> Unit = {
        val nextBg = if (selectedBgId == "emerald_lantern") "sunset_lavender" else "emerald_lantern"
        appPreferences?.setReaderBackgroundId(nextBg)
    }

    val launchFullscreenQueue: (List<ReaderPlayableItem>, Int) -> Unit = { _, _ -> }

    val pillars = islamPillars
    val imanList = imanPillars
    val prayers = prayerDefinitions
    val asmaList = asmaulHusna
    val ruqyahList = ruqyahItems

    val filteredPrayers = remember(prayers, searchQuery) {
        if (searchQuery.isBlank()) prayers
        else prayers.filter {
            it.titleAr.contains(searchQuery, ignoreCase = true) ||
                it.rulingAr.contains(searchQuery, ignoreCase = true) ||
                it.rakaatAr.contains(searchQuery, ignoreCase = true) ||
                it.definitionAndVirtueAr.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredAsma = remember(asmaList, searchQuery) {
        if (searchQuery.isBlank()) asmaList
        else asmaList.filter {
            it.nameAr.contains(searchQuery, ignoreCase = true) ||
                it.meaningAr.contains(searchQuery, ignoreCase = true) ||
                it.explanationAr.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredRuqyah = remember(ruqyahList, selectedRuqyahCategory, searchQuery) {
        ruqyahList.filter { item ->
            val catOk = selectedRuqyahCategory == "الكل" || item.categoryAr == selectedRuqyahCategory
            val qOk = searchQuery.isBlank() ||
                item.titleAr.contains(searchQuery, ignoreCase = true) ||
                item.textAr.contains(searchQuery, ignoreCase = true) ||
                item.explanationAndBenefitAr.contains(searchQuery, ignoreCase = true)
            catOk && qOk
        }
    }

    BackHandler {
        when {
            selectedPillar != null -> {
                onStopSpeaking()
                selectedPillar = null
            }
            selectedImanPillar != null -> {
                onStopSpeaking()
                selectedImanPillar = null
            }
            selectedPrayer != null -> {
                onStopSpeaking()
                selectedPrayer = null
            }
            selectedAsma != null -> {
                onStopSpeaking()
                selectedAsma = null
            }
            selectedRuqyah != null -> {
                onStopSpeaking()
                selectedRuqyah = null
            }
            selectedHijriGuide != null -> {
                onStopSpeaking()
                selectedHijriGuide = null
            }
            selectedHijriMonth != null -> {
                onStopSpeaking()
                selectedHijriMonth = null
            }
            selectedFullBattle != null -> {
                onStopSpeaking()
                selectedFullBattle = null
            }
            else -> onBack()
        }
    }

    if (selectedFullBattle != null) {
        val (battle, battleQueue, battleIdx) = selectedFullBattle!!
        val isPlayingThis = playbackState.isPlaying && playbackState.currentItem?.id == "battle_${battle.id}"
        BattleFullScreenReaderView(
            battle = battle,
            digitType = digitType,
            selectedFontId = effectiveFontId,
            fontFamily = readerFontFamily,
            fontSizeDelta = fontSizeDelta,
            activeVoiceNameAr = activeVoice.shortChipNameAr,
            isPlaying = isPlayingThis,
            sharePayload = battleQueue.getOrNull(battleIdx)?.sharePayload ?: battle.detailsAr,
            onPlayPause = {
                if (readerController != null) {
                    if (isPlayingThis) readerController.pause()
                    else readerController.openQueue(battleQueue, battleIdx, autoPlay = true)
                } else {
                    onSpeakText("${battle.nameAr}. ${battle.detailsAr}. ${battle.eventsAr}. ${battle.lessonsAr}")
                }
            },
            onLaunchFullscreenQueue = { launchFullscreenQueue(battleQueue, battleIdx) },
            onOpenFontSheet = { showFontSheet = true },
            onIncreaseFont = increaseFont,
            onDecreaseFont = decreaseFont,
            onOpenVoiceSheet = if (appPreferences != null) ({ showVoiceSheet = true }) else null,
            onBack = { selectedFullBattle = null },
            modifier = modifier
        )
        if (showVoiceSheet) {
            VoiceSelectorBottomSheet(
                selectedVoiceId = activeVoice.id,
                playbackSpeed = playbackState.playbackSpeed,
                backgroundPlayEnabled = playbackState.backgroundPlayEnabled,
                digitType = digitType,
                domain = ReaderContentDomain.ISLAMIC_INFO,
                isQuranContent = false,
                onSelectVoice = { voiceId ->
                    if (readerController != null) readerController.setVoice(voiceId)
                    else appPreferences?.setReaderVoiceId(voiceId)
                },
                onSelectSpeed = { readerController?.setSpeed(it) },
                onToggleBackgroundPlay = { readerController?.setBackgroundPlayEnabled(it) },
                onDismiss = { showVoiceSheet = false }
            )
        }
        if (showFontSheet) {
            FontSelectorBottomSheet(
                selectedFontId = effectiveFontId,
                onSelectFont = { fontId ->
                    if (appPreferences != null) appPreferences.setReaderFontFamily(fontId)
                    else localFontId = fontId
                },
                onDismiss = { showFontSheet = false }
            )
        }
        return
    }

    if (selectedPillar != null) {
        val current = selectedPillar!!
        val idx = pillars.indexOfFirst { it.id == current.id }.coerceAtLeast(0)
        PillarDetailReaderView(
            pillar = current,
            index = idx,
            totalCount = pillars.size,
            digitType = digitType,
            sectionTitle = "أركان الإسلام",
            onSpeakText = onSpeakText,
            onStopSpeaking = onStopSpeaking,
            onPrevious = if (idx > 0) ({ selectedPillar = pillars[idx - 1] }) else null,
            onNext = if (idx < pillars.lastIndex) ({ selectedPillar = pillars[idx + 1] }) else null,
            onBackToList = { selectedPillar = null },
            allPillars = pillars,
            appPreferences = appPreferences,
            readerController = readerController,
            modifier = modifier
        )
        return
    }

    if (selectedImanPillar != null) {
        val current = selectedImanPillar!!
        val idx = imanList.indexOfFirst { it.id == current.id }.coerceAtLeast(0)
        PillarDetailReaderView(
            pillar = current,
            index = idx,
            totalCount = imanList.size,
            digitType = digitType,
            sectionTitle = "أركان الإيمان",
            heroColor = Color(0xFF0A4D3C),
            onSpeakText = onSpeakText,
            onStopSpeaking = onStopSpeaking,
            onPrevious = if (idx > 0) ({ selectedImanPillar = imanList[idx - 1] }) else null,
            onNext = if (idx < imanList.lastIndex) ({ selectedImanPillar = imanList[idx + 1] }) else null,
            onBackToList = { selectedImanPillar = null },
            allPillars = imanList,
            appPreferences = appPreferences,
            readerController = readerController,
            modifier = modifier
        )
        return
    }

    if (selectedPrayer != null) {
        val current = selectedPrayer!!
        val activeList = filteredPrayers.ifEmpty { prayers }
        val idx = activeList.indexOfFirst { it.id == current.id }.coerceAtLeast(0)
        PrayerDetailReaderView(
            prayer = current,
            index = idx,
            totalCount = activeList.size,
            digitType = digitType,
            onSpeakText = onSpeakText,
            onStopSpeaking = onStopSpeaking,
            onPrevious = if (idx > 0) ({ selectedPrayer = activeList[idx - 1] }) else null,
            onNext = if (idx < activeList.lastIndex) ({ selectedPrayer = activeList[idx + 1] }) else null,
            onBackToList = { selectedPrayer = null },
            allPrayers = activeList,
            appPreferences = appPreferences,
            readerController = readerController,
            modifier = modifier
        )
        return
    }

    if (selectedAsma != null) {
        val current = selectedAsma!!
        val activeList = filteredAsma.ifEmpty { asmaList }
        val idx = activeList.indexOfFirst { it.id == current.id }.coerceAtLeast(0)
        AsmaulHusnaDetailReaderView(
            entry = current,
            index = idx,
            totalCount = asmaList.size,
            digitType = digitType,
            onSpeakText = onSpeakText,
            onStopSpeaking = onStopSpeaking,
            onPrevious = if (idx > 0) ({ selectedAsma = activeList[idx - 1] }) else null,
            onNext = if (idx < activeList.lastIndex) ({ selectedAsma = activeList[idx + 1] }) else null,
            onBackToList = { selectedAsma = null },
            allEntries = activeList,
            appPreferences = appPreferences,
            readerController = readerController,
            modifier = modifier
        )
        return
    }

    if (selectedRuqyah != null) {
        val current = selectedRuqyah!!
        val activeList = filteredRuqyah.ifEmpty { ruqyahList }
        val idx = activeList.indexOfFirst { it.id == current.id }.coerceAtLeast(0)
        RuqyahDetailReaderView(
            entry = current,
            index = idx,
            totalCount = activeList.size,
            digitType = digitType,
            onSpeakText = onSpeakText,
            onStopSpeaking = onStopSpeaking,
            onPrevious = if (idx > 0) ({ selectedRuqyah = activeList[idx - 1] }) else null,
            onNext = if (idx < activeList.lastIndex) ({ selectedRuqyah = activeList[idx + 1] }) else null,
            onBackToList = { selectedRuqyah = null },
            allEntries = activeList,
            appPreferences = appPreferences,
            readerController = readerController,
            modifier = modifier
        )
        return
    }

    if (selectedHijriGuide != null) {
        val current = selectedHijriGuide!!
        val guides = hijriGuides
        val idx = guides.indexOfFirst { it.id == current.id }.coerceAtLeast(0)
        val isPlayingThis = playbackState.isPlaying && playbackState.currentItem?.id == "hijri_guide_${current.id}"
        HijriGuideDetailReaderView(
            guide = current,
            index = idx,
            allGuides = guides,
            digitType = digitType,
            fontFamily = readerFontFamily,
            fontSizeDelta = fontSizeDelta,
            isPlaying = isPlayingThis,
            onIncreaseFont = increaseFont,
            onDecreaseFont = decreaseFont,
            onPrevious = if (idx > 0) ({ selectedHijriGuide = guides[idx - 1] }) else null,
            onNext = if (idx < guides.lastIndex) ({ selectedHijriGuide = guides[idx + 1] }) else null,
            onBackToList = { selectedHijriGuide = null },
            onLaunchQueue = launchFullscreenQueue,
            onSpeakText = onSpeakText,
            appPreferences = appPreferences,
            readerController = readerController
        )
        return
    }

    if (selectedHijriMonth != null) {
        val current = selectedHijriMonth!!
        val months = hijriMonths
        val idx = months.indexOfFirst { it.id == current.id }.coerceAtLeast(0)
        val isPlayingThis = playbackState.isPlaying && playbackState.currentItem?.id == "hijri_month_${current.id}"
        HijriMonthDetailReaderView(
            month = current,
            index = idx,
            allMonths = months,
            digitType = digitType,
            fontFamily = readerFontFamily,
            fontSizeDelta = fontSizeDelta,
            isPlaying = isPlayingThis,
            onIncreaseFont = increaseFont,
            onDecreaseFont = decreaseFont,
            onPrevious = if (idx > 0) ({ selectedHijriMonth = months[idx - 1] }) else null,
            onNext = if (idx < months.lastIndex) ({ selectedHijriMonth = months[idx + 1] }) else null,
            onBackToList = { selectedHijriMonth = null },
            onLaunchQueue = launchFullscreenQueue,
            onSpeakText = onSpeakText,
            appPreferences = appPreferences,
            readerController = readerController
        )
        return
    }

    val tabSubtitle = when (selectedTab) {
        0 -> "${pillars.size} أركان مع الأدلة والشروط"
        1 -> "${imanList.size} أركان للإيمان مع الأدلة والتفصيل"
        2 -> "${prayers.size} صلاة مفروضة ومسنونة بالتفصيل"
        3 -> "${asmaList.size} اسماً من أسماء الله الحسنى مع الشرح والأدلة"
        4 -> "${ruqyahList.size} آية ودعاء للرقية والتحصين الشرعي"
        5 -> "${allBattlesCombined.size} غزوة وفتح وسرية من التاريخ الإسلامي"
        6 -> "${inventions.size} اختراعاً وإنجازاً من الحضارة الإسلامية"
        7 -> "التعريف والشروط والأحكام والفوائد لـ ${hijriMonths.size} شهراً هجرياً"
        8 -> "معنى لا إله إلا الله، ${tawheedDivisions.size} أقسام للتوحيد، ${tawheedConditions.size} شروط، و${islamNullifiers.size} نواقض"
        9 -> "يوم الوعيد، ${minorSigns.size} علامة صغرى، و${majorSigns.size} علامات كبرى مع الأحاديث الصحيحة"
        11 -> "شروط الوضوء، أركانه، سننه، أحكامه، نواقضه، وفيديو طريقة الوضوء"
        else -> "مواقيت الصلاة لدول وعواصم العالم حسب القارات الست بتوقيتها المحلي"
    }

    val tabBadge = when (selectedTab) {
        0 -> "أركان الإسلام"
        1 -> "أركان الإيمان"
        2 -> "تعريف الصلوات"
        3 -> "الأسماء الحسنى"
        4 -> "الرقية والتحصين"
        5 -> "غزوات النبي ﷺ"
        6 -> "إختراعات المسلمين"
        7 -> "الأشهر الهجرية"
        8 -> "قسم التوحيد"
        9 -> "علامات الساعة"
        11 -> "قسم الوضوء"
        else -> "أوقات الصلاة العالمية"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF101012))
            .testTag("pillars_and_prayers_screen")
    ) {
        // Unified Emerald-Gold Header: قسم معلومات إسلامي
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.24f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.12f))
                            .testTag("pillars_open_drawer_button")
                    ) {
                        Icon(Icons.Filled.Menu, contentDescription = "القائمة الجانبية", tint = GoldAccent)
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                            .testTag("pillars_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "الرجوع",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 10.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = GoldAccent.copy(alpha = 0.16f),
                            border = BorderStroke(0.6.dp, GoldAccent.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = tabBadge,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "قسم معلومات إسلامي",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = DigitFormatter.format(tabSubtitle, digitType),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 4-Section Horizontal Segmented Pill Bar
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        InfoSegmentPill(
                            title = DigitFormatter.format("أركان الإسلام (${pillars.size})", digitType),
                            icon = Icons.Filled.Mosque,
                            isSelected = selectedTab == 0,
                            onClick = { selectedTab = 0; searchQuery = "" },
                            modifier = Modifier.testTag("tab_pillars_of_islam")
                        )
                        InfoSegmentPill(
                            title = DigitFormatter.format("أركان الإيمان (${imanList.size})", digitType),
                            icon = Icons.Filled.Verified,
                            isSelected = selectedTab == 1,
                            onClick = { selectedTab = 1; searchQuery = "" },
                            modifier = Modifier.testTag("tab_pillars_of_iman")
                        )
                        InfoSegmentPill(
                            title = DigitFormatter.format("الصلوات (${prayers.size})", digitType),
                            icon = Icons.Filled.MenuBook,
                            isSelected = selectedTab == 2,
                            onClick = { selectedTab = 2; searchQuery = "" },
                            modifier = Modifier.testTag("tab_prayer_definitions")
                        )
                        InfoSegmentPill(
                            title = "الوضوء",
                            icon = Icons.Filled.WaterDrop,
                            isSelected = selectedTab == 11,
                            onClick = { selectedTab = 11; searchQuery = "" },
                            modifier = Modifier.testTag("tab_wudu")
                        )
                        InfoSegmentPill(
                            title = DigitFormatter.format("أسماء الله الحسنى (${asmaList.size})", digitType),
                            icon = Icons.Filled.AutoAwesome,
                            isSelected = selectedTab == 3,
                            onClick = { selectedTab = 3; searchQuery = "" },
                            modifier = Modifier.testTag("tab_asmaul_husna")
                        )
                        InfoSegmentPill(
                            title = "الرقية الشرعية",
                            icon = Icons.Filled.HealthAndSafety,
                            isSelected = selectedTab == 4,
                            onClick = { selectedTab = 4; searchQuery = "" },
                            modifier = Modifier.testTag("tab_ruqyah_shariah")
                        )
                        InfoSegmentPill(
                            title = DigitFormatter.format("غزوات النبي (${allBattlesCombined.size})", digitType),
                            icon = Icons.Filled.Shield,
                            isSelected = selectedTab == 5,
                            onClick = { selectedTab = 5; searchQuery = "" },
                            modifier = Modifier.testTag("tab_prophetic_battles")
                        )
                        InfoSegmentPill(
                            title = DigitFormatter.format("إختراعات المسلمين (${inventions.size})", digitType),
                            icon = Icons.Filled.Science,
                            isSelected = selectedTab == 6,
                            onClick = { selectedTab = 6; searchQuery = "" },
                            modifier = Modifier.testTag("tab_muslim_inventions")
                        )
                        InfoSegmentPill(
                            title = DigitFormatter.format("الأشهر الهجرية (${hijriMonths.size})", digitType),
                            icon = Icons.Filled.CalendarMonth,
                            isSelected = selectedTab == 7,
                            onClick = { selectedTab = 7; searchQuery = "" },
                            modifier = Modifier.testTag("tab_hijri_months")
                        )
                        InfoSegmentPill(
                            title = "التوحيد ولا إله إلا الله",
                            icon = Icons.Filled.Stars,
                            isSelected = selectedTab == 8,
                            onClick = { selectedTab = 8; searchQuery = "" },
                            modifier = Modifier.testTag("tab_tawheed")
                        )
                        InfoSegmentPill(
                            title = "علامات الساعة",
                            icon = Icons.Filled.Warning,
                            isSelected = selectedTab == 9,
                            onClick = { selectedTab = 9; searchQuery = "" },
                            modifier = Modifier.testTag("tab_signs_of_hour")
                        )
                        InfoSegmentPill(
                            title = "أوقات الصلاة العالمية",
                            icon = Icons.Filled.Public,
                            isSelected = selectedTab == 10,
                            onClick = { selectedTab = 10; searchQuery = "" },
                            modifier = Modifier.testTag("tab_world_prayer_times")
                        )
                    }
                }

                if (selectedTab >= 2) {
                    Spacer(modifier = Modifier.height(10.dp))
                    val searchHint = when (selectedTab) {
                        2 -> "ابحث عن صلاة، حكمها، أو عدد ركعاتها..."
                        3 -> "ابحث في أسماء الله الحسنى ومعانيها..."
                        4 -> "ابحث في آيات وأدعية الرقية الشرعية..."
                        5 -> "ابحث عن غزوة، قائد، أو معركة..."
                        6 -> "ابحث عن اختراع، عالم مسلم، أو مجال..."
                        7 -> "ابحث في الأشهر الهجرية، شروطها، أحكامها، والأشهر الحرم..."
                        8 -> "ابحث في التوحيد، شروط لا إله إلا الله، ونواقض الإسلام..."
                        9 -> "ابحث في علامات الساعة والأحاديث النبوية..."
                        11 -> "ابحث في شروط الوضوء، أركانه، أحكامه، ونواقضه..."
                        else -> "ابحث عن دولة أو عاصمة..."
                    }
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(searchHint, fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = GoldAccent) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "مسح البحث")
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("islamic_info_search_field"),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )
                }
            }
        }

        HorizontalDivider(color = GoldAccent.copy(alpha = 0.2f), thickness = 1.dp)

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    contentPadding = PaddingValues(top = 14.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "حديث جبريل وبنيان الإسلام",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldAccent
                                )
                                Text(
                                    text = "«بُنِيَ الإِسْلَامُ عَلَى خَمْسٍ: شَهَادَةِ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَأَنَّ مُحَمَّدًا رَسُولُ اللَّهِ، وَإِقَامِ الصَّلَاةِ، وَإِيتَاءِ الزَّكَاةِ، وَالحَجِّ، وَصَوْمِ رَمَضَانَ»",
                                    fontFamily = readerFontFamily,
                                    fontSize = (13 + fontSizeDelta).coerceIn(11, 24).sp,
                                    lineHeight = (21 + fontSizeDelta).coerceIn(18, 34).sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }

                    itemsIndexed(pillars, key = { _, p -> p.id }) { _, pillar ->
                        val isPlayingThis = playbackState.isPlaying && playbackState.currentItem?.id == "pillar_${pillar.id}"
                        ScreenshotListPillRow(
                            titleAr = DigitFormatter.format("${pillar.orderNumber}. ${pillar.titleAr}", digitType),
                            subtitleAr = DigitFormatter.format(pillar.subtitleAr, digitType),
                            accentColor = ScreenshotRowAccentBlue,
                            isHighlighted = isPlayingThis,
                            onClick = { selectedPillar = pillar },
                            modifier = Modifier.testTag("pillar_card_${pillar.id}")
                        )
                    }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    contentPadding = PaddingValues(top = 14.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "أركان الإيمان الستة في حديث جبريل",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldAccent
                                )
                                Text(
                                    text = "«الإِيمَانُ أَنْ تُؤْمِنَ بِاللَّهِ، وَمَلَائِكَتِهِ، وَكُتُبِهِ، وَرُسُلِهِ، وَالْيَوْمِ الآخِرِ، وَتُؤْمِنَ بِالْقَدَرِ خَيْرِهِ وَشَرِّهِ»",
                                    fontFamily = readerFontFamily,
                                    fontSize = (13 + fontSizeDelta).coerceIn(11, 24).sp,
                                    lineHeight = (21 + fontSizeDelta).coerceIn(18, 34).sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }

                    itemsIndexed(imanList, key = { _, p -> p.id }) { _, pillar ->
                        val isPlayingThis = playbackState.isPlaying && playbackState.currentItem?.id == "pillar_${pillar.id}"
                        ScreenshotListPillRow(
                            titleAr = DigitFormatter.format("${pillar.orderNumber}. ${pillar.titleAr}", digitType),
                            subtitleAr = DigitFormatter.format(pillar.subtitleAr, digitType),
                            accentColor = ScreenshotRowAccentBlue,
                            isHighlighted = isPlayingThis,
                            onClick = { selectedImanPillar = pillar },
                            modifier = Modifier.testTag("iman_pillar_card_${pillar.id}")
                        )
                    }
                }
            }

            2 -> {
                if (filteredPrayers.isEmpty()) {
                    EmptyIslamicSearchBox("لا توجد صلوات مطابقة للبحث")
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        contentPadding = PaddingValues(top = 12.dp, bottom = 36.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(filteredPrayers, key = { _, pr -> pr.id }) { _, prayer ->
                            val isPlayingThis = playbackState.isPlaying && playbackState.currentItem?.id == "prayer_def_${prayer.id}"
                            ScreenshotListPillRow(
                                titleAr = DigitFormatter.format(prayer.titleAr, digitType),
                                subtitleAr = DigitFormatter.format("${prayer.rulingAr} • ${prayer.rakaatAr}", digitType),
                                accentColor = ScreenshotRowAccentBlue,
                                isHighlighted = isPlayingThis,
                                onClick = { selectedPrayer = prayer },
                                modifier = Modifier.testTag("prayer_def_card_${prayer.id}")
                            )
                        }
                    }
                }
            }

            3 -> {
                if (filteredAsma.isEmpty()) {
                    EmptyIslamicSearchBox("لا توجد أسماء مطابقة للبحث")
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        contentPadding = PaddingValues(top = 12.dp, bottom = 36.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "فضل إحصاء أسماء الله الحسنى",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccent
                                    )
                                    Text(
                                        text = DigitFormatter.format(
                                            "قال رسول الله ﷺ: «إِنَّ لِلَّهِ تِسْعَةً وَتِسْعِينَ اسْمًا مِائَةً إِلَّا وَاحِدًا، مَنْ أَحْصَاهَا دَخَلَ الْجَنَّةَ» — متفق عليه.",
                                            digitType
                                        ),
                                        fontFamily = readerFontFamily,
                                        fontSize = (12.5f + fontSizeDelta * 0.7f).coerceIn(11f, 22f).sp,
                                        lineHeight = (20 + fontSizeDelta).coerceIn(18, 32).sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.End
                                    )
                                }
                            }
                        }

                        itemsIndexed(filteredAsma, key = { _, it -> it.id }) { _, asma ->
                            val isPlayingThis = playbackState.isPlaying && playbackState.currentItem?.id == "asma_${asma.id}"
                            ScreenshotListPillRow(
                                titleAr = DigitFormatter.format("${asma.orderNumber}. ${asma.nameAr}", digitType),
                                subtitleAr = asma.meaningAr,
                                accentColor = ScreenshotRowAccentBlue,
                                isHighlighted = isPlayingThis,
                                onClick = { selectedAsma = asma },
                                modifier = Modifier.testTag("asma_card_${asma.id}")
                            )
                        }
                    }
                }
            }

            4 -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(RuqyahData.categories) { cat ->
                            val isSelected = selectedRuqyahCategory == cat
                            Surface(
                                onClick = { selectedRuqyahCategory = cat },
                                shape = RoundedCornerShape(18.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (isSelected) GoldAccent else Color.Transparent),
                                modifier = Modifier.heightIn(min = 40.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = cat,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    if (filteredRuqyah.isEmpty()) {
                        EmptyIslamicSearchBox("لا توجد نتائج مطابقة في الرقية الشرعية")
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            contentPadding = PaddingValues(top = 4.dp, bottom = 36.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            itemsIndexed(filteredRuqyah, key = { _, it -> it.id }) { _, ruqyah ->
                                val isPlayingThis = playbackState.isPlaying && playbackState.currentItem?.id == "ruqyah_${ruqyah.id}"
                                ScreenshotListPillRow(
                                    titleAr = ruqyah.titleAr,
                                    subtitleAr = DigitFormatter.format("${ruqyah.categoryAr} • ×${ruqyah.repeatCount}", digitType),
                                    accentColor = ScreenshotRowAccentBlue,
                                    isHighlighted = isPlayingThis,
                                    onClick = { selectedRuqyah = ruqyah },
                                    modifier = Modifier.testTag("ruqyah_card_${ruqyah.id}")
                                )
                            }
                        }
                    }
                }
            }

            5 -> {
                IslamicInfoBattlesTab(
                    battles = allBattlesCombined,
                    searchQuery = searchQuery,
                    digitType = digitType,
                    selectedFontId = effectiveFontId,
                    fontFamily = readerFontFamily,
                    fontSizeDelta = fontSizeDelta,
                    activeVoiceNameAr = activeVoice.shortChipNameAr,
                    activeBackgroundId = selectedBgId,
                    activePlayingItemId = playbackState.currentItem?.id,
                    isAudioPlaying = playbackState.isPlaying,
                    onToggleImage3And4 = toggleImage3And4,
                    onLaunchFullscreenQueue = launchFullscreenQueue,
                    onPlayPauseItem = { queue, idx, battle ->
                        if (readerController != null) {
                            val isPlayingThis = playbackState.isPlaying && playbackState.currentItem?.id == "battle_${battle.id}"
                            if (isPlayingThis) {
                                readerController.pause()
                            } else {
                                readerController.openQueue(queue, idx, autoPlay = true)
                            }
                        } else {
                            onSpeakText("${battle.nameAr}. ${battle.detailsAr}. ${battle.eventsAr}. ${battle.lessonsAr}")
                        }
                    },
                    onOpenFontSheet = { showFontSheet = true },
                    onIncreaseFont = increaseFont,
                    onDecreaseFont = decreaseFont,
                    onOpenVoiceSheet = { showVoiceSheet = true },
                    onOpenBattleFullScreen = { battle, queue, idx ->
                        selectedFullBattle = Triple(battle, queue, idx)
                    },
                    showFilterChips = false,
                    showTopToolbar = false,
                    modifier = Modifier.fillMaxSize()
                )
            }

            6 -> {
                IslamicInfoInventionsTab(
                    inventions = inventions,
                    searchQuery = searchQuery,
                    digitType = digitType,
                    selectedFontId = effectiveFontId,
                    fontFamily = readerFontFamily,
                    fontSizeDelta = fontSizeDelta,
                    activeVoiceNameAr = activeVoice.shortChipNameAr,
                    activeBackgroundId = selectedBgId,
                    activePlayingItemId = playbackState.currentItem?.id,
                    isAudioPlaying = playbackState.isPlaying,
                    onToggleImage3And4 = toggleImage3And4,
                    onLaunchFullscreenQueue = launchFullscreenQueue,
                    onPlayPauseItem = { queue, idx, inv ->
                        if (readerController != null) {
                            val isPlayingThis = playbackState.isPlaying && playbackState.currentItem?.id == "invention_${inv.id}"
                            if (isPlayingThis) {
                                readerController.pause()
                            } else {
                                readerController.openQueue(queue, idx, autoPlay = true)
                            }
                        } else {
                            onSpeakText("${inv.nameAr}. ${inv.inventorAr}. ${inv.howItWorksAr}. ${inv.impactAr}")
                        }
                    },
                    onOpenFontSheet = { showFontSheet = true },
                    onIncreaseFont = increaseFont,
                    onDecreaseFont = decreaseFont,
                    onOpenVoiceSheet = { showVoiceSheet = true },
                    showTopToolbar = false,
                    modifier = Modifier.fillMaxSize()
                )
            }

            7 -> {
                HijriMonthsTabContent(
                    searchQuery = searchQuery,
                    digitType = digitType,
                    fontFamily = readerFontFamily,
                    fontSizeDelta = fontSizeDelta,
                    activePlayingItemId = playbackState.currentItem?.id,
                    isAudioPlaying = playbackState.isPlaying,
                    onSelectGuide = { selectedHijriGuide = it },
                    onSelectMonth = { selectedHijriMonth = it },
                    guides = hijriGuides,
                    months = hijriMonths,
                    modifier = Modifier.fillMaxSize()
                )
            }

            8 -> {
                TawheedTabContent(
                    searchQuery = searchQuery,
                    digitType = digitType,
                    fontFamily = readerFontFamily,
                    fontSizeDelta = fontSizeDelta,
                    activePlayingItemId = playbackState.currentItem?.id,
                    isAudioPlaying = playbackState.isPlaying,
                    onIncreaseFont = increaseFont,
                    onDecreaseFont = decreaseFont,
                    onLaunchQueue = launchFullscreenQueue,
                    onSpeakText = onSpeakText,
                    appPreferences = appPreferences,
                    readerController = readerController,
                    intro = tawheedIntro,
                    divisions = tawheedDivisions,
                    conditions = tawheedConditions,
                    nullifiers = islamNullifiers,
                    modifier = Modifier.fillMaxSize()
                )
            }

            9 -> {
                SignsOfHourScreen(
                    digitType = digitType,
                    onSpeakText = onSpeakText,
                    onStopSpeaking = onStopSpeaking,
                    onOpenDrawer = onOpenDrawer,
                    onBack = onBack,
                    appPreferences = appPreferences,
                    readerController = readerController,
                    embeddedInIslamicInfo = true,
                    externalSearchQuery = searchQuery,
                    yawmAlWaeed = yawmAlWaeed,
                    minorSigns = minorSigns,
                    majorSigns = majorSigns,
                    modifier = Modifier.fillMaxSize()
                )
            }

            11 -> {
                WuduScreen(
                    digitType = digitType,
                    externalSearchQuery = searchQuery,
                    fontFamily = readerFontFamily,
                    fontSizeDelta = fontSizeDelta,
                    onIncreaseFont = increaseFont,
                    onDecreaseFont = decreaseFont,
                    onSpeakText = onSpeakText,
                    onStopSpeaking = onStopSpeaking,
                    appPreferences = appPreferences,
                    embeddedInIslamicInfo = true,
                    onBack = onBack,
                    modifier = Modifier.fillMaxSize()
                )
            }

            else -> {
                WorldPrayerTimesScreen(
                    selectedCity = selectedCity,
                    timeFormat = timeFormat,
                    digitType = digitType,
                    weatherService = weatherService,
                    onSelectCountryAsCity = {},
                    onBack = onBack,
                    embeddedInIslamicInfo = true,
                    externalSearchQuery = searchQuery,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    if (showVoiceSheet) {
        VoiceSelectorBottomSheet(
            selectedVoiceId = activeVoice.id,
            playbackSpeed = playbackState.playbackSpeed,
            backgroundPlayEnabled = playbackState.backgroundPlayEnabled,
            digitType = digitType,
            domain = ReaderContentDomain.ISLAMIC_INFO,
            isQuranContent = false,
            onSelectVoice = { voiceId ->
                if (readerController != null) {
                    readerController.setVoice(voiceId)
                } else {
                    appPreferences?.setReaderVoiceId(voiceId)
                }
            },
            onSelectSpeed = { readerController?.setSpeed(it) },
            onToggleBackgroundPlay = { readerController?.setBackgroundPlayEnabled(it) },
            onDismiss = { showVoiceSheet = false }
        )
    }

    if (showFontSheet) {
        FontSelectorBottomSheet(
            selectedFontId = effectiveFontId,
            onSelectFont = { fontId ->
                if (appPreferences != null) appPreferences.setReaderFontFamily(fontId)
                else localFontId = fontId
            },
            onDismiss = { showFontSheet = false }
        )
    }
}

@Composable
private fun EmptyIslamicSearchBox(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = message,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun InfoSegmentPill(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
        border = if (isSelected) BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)) else null,
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.5.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AsmaNameCard(
    entry: AsmaulHusnaEntry,
    digitType: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("asma_card_${entry.id}")
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .defaultMinSize(minHeight = 82.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(GoldAccent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "فتح شرح ${entry.nameAr}",
                        tint = GoldAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = entry.nameAr,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.End
                    )
                    Text(
                        text = entry.meaningAr,
                        color = GoldAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End
                    )
                    Text(
                        text = entry.explanationAr,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.5.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End
                    )
                }

                Box(
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                        .border(1.dp, GoldAccent.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = DigitFormatter.format(entry.orderNumber, digitType),
                        color = GoldAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .fillMaxHeight()
                        .background(Brush.verticalGradient(listOf(GoldAccent, EmeraldLight)))
                )
            }
        }
    }
}

@Composable
private fun RuqyahItemCard(
    entry: RuqyahEntry,
    digitType: String,
    onSpeak: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, EmeraldLight.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ruqyah_card_${entry.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onSpeak, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Filled.VolumeUp, contentDescription = "استماع للرقية", tint = GoldAccent, modifier = Modifier.size(18.dp))
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = GoldAccent.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = DigitFormatter.format("×${entry.repeatCount}", digitType),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = EmeraldLight.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = entry.categoryAr,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldLight,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = entry.titleAr,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = entry.textAr,
                fontSize = 13.sp,
                lineHeight = 22.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = EmeraldLight, modifier = Modifier.size(14.dp))
                    Text("قراءة كاملة وتفصيل", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldLight)
                }
                Text(
                    text = entry.sourceAr,
                    fontSize = 10.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PillarJewelCard(
    pillar: IslamPillarEntry,
    digitType: String,
    onClick: () -> Unit
) {
    val gradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFF0A332A), Color(0xFF0E4D3E), Color(0xFF13644F))
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 102.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("pillar_card_${pillar.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.48f))
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(gradient)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GoldAccent.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "فتح ${pillar.titleAr}",
                            tint = GoldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(text = "التفاصيل", color = GoldAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = pillar.titleAr, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Surface(shape = RoundedCornerShape(8.dp), color = GoldAccent, contentColor = Color(0xFF0A261E)) {
                            Text(
                                text = DigitFormatter.format("الركن ${pillar.orderNumber}", digitType),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = DigitFormatter.format(pillar.subtitleAr, digitType),
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.End,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f))
                        .border(1.5.dp, GoldAccent.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    PillarIllustrationIcon(pillarId = pillar.id, modifier = Modifier.size(46.dp))
                }
            }
        }
    }
}

@Composable
private fun PrayerArchCard(
    orderIndex: Int,
    prayer: PrayerDefinitionEntry,
    digitType: String,
    testTag: String,
    onClick: () -> Unit
) {
    val shortRuling = remember(prayer.rulingAr) { prayer.rulingAr.substringBefore(" (").trim() }
    val shortRakaat = remember(prayer.rakaatAr) { prayer.rakaatAr.substringBefore(" (").trim() }
    val isFard = shortRuling.contains("فرض")

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (isFard) GoldAccent.copy(alpha = 0.42f) else EmeraldLight.copy(alpha = 0.3f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .defaultMinSize(minHeight = 82.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (isFard) GoldAccent.copy(alpha = 0.15f) else EmeraldLight.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "فتح ${prayer.titleAr}",
                        tint = if (isFard) GoldAccent else EmeraldLight,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = DigitFormatter.format(prayer.titleAr, digitType),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                            Text(
                                text = DigitFormatter.format(shortRakaat, digitType),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isFard) GoldAccent.copy(alpha = 0.16f) else EmeraldLight.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = shortRuling,
                                color = if (isFard) GoldAccent else EmeraldLight,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = DigitFormatter.format(prayer.timeAr, digitType),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End
                    )
                }

                Box(
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (isFard) GoldAccent.copy(alpha = 0.14f) else EmeraldLight.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = DigitFormatter.format(orderIndex.toString().padStart(2, '0'), digitType),
                        color = if (isFard) GoldAccent else EmeraldLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .fillMaxHeight()
                        .background(
                            Brush.verticalGradient(
                                if (isFard) listOf(GoldAccent, EmeraldLight)
                                else listOf(EmeraldLight, MaterialTheme.colorScheme.primary)
                            )
                        )
                )
            }
        }
    }
}
