package com.example.ui.screens

import android.content.Intent
import android.os.Vibrator
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppPreferences
import com.example.data.models.DhikrItem
import com.example.data.models.ReaderContentDomain
import com.example.data.models.ReaderFontsCatalog
import com.example.data.models.ReaderVoicesCatalog
import com.example.data.models.toReaderPlayableItems
import com.example.data.services.BackgroundReaderController
import com.example.data.services.BackgroundReaderUiState
import com.example.data.services.DigitFormatter
import com.example.data.services.SmartVoiceManager
import com.example.ui.components.FontSelectorBottomSheet
import com.example.ui.components.ReaderZoomBar
import com.example.ui.components.UnifiedContentReaderScreen
import com.example.ui.components.VoiceSelectorBottomSheet
import com.example.data.local.HisnMuslimRepository
import com.example.data.models.HisnChapter
import com.example.data.services.AudioPlayerManager
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

enum class AthkarMainSide(val titleAr: String, val icon: String) {
    ATHKAR("الأذكار", "📿"),
    DUAS("الأدعية", "🤲"),
    HISN_MUSLIM("حصن المسلم", "🏰"),
    HAJJ_UMRAH("الحج والعمرة", "🕋")
}

data class AthkarSubCategory(
    val id: String,
    val titleAr: String,
    val icon: String,
    val side: AthkarMainSide
)

@Composable
fun AthkarDuasScreen(
    adhkarList: List<DhikrItem>,
    initialCategory: String = "post_prayer",
    openCategoryDirectly: Boolean = false,
    categoryOpenNonce: Long = 0L,
    digitType: String = "western",
    hajjReadSteps: Set<Int> = emptySet(),
    umrahReadSteps: Set<Int> = emptySet(),
    lastHajjStep: Int = 1,
    lastUmrahStep: Int = 1,
    lastGuideType: String = "umrah",
    onMarkHajjStepRead: (Int) -> Unit = {},
    onMarkUmrahStepRead: (Int) -> Unit = {},
    onSpeakDhikr: (String) -> Unit = {},
    onStopSpeaking: () -> Unit = {},
    onBack: () -> Unit,
    appPreferences: AppPreferences? = null,
    readerController: BackgroundReaderController? = null,
    smartVoiceManager: SmartVoiceManager? = null,
    audioPlayerManager: AudioPlayerManager? = null,
    modifier: Modifier = Modifier
) {
    val allSubCategories = remember {
        listOf(
            // الأذكار
            AthkarSubCategory("post_prayer", "بعد الصلاة والأذان", "🕌", AthkarMainSide.ATHKAR),
            AthkarSubCategory("morning", "أذكار الصباح", "☀️", AthkarMainSide.ATHKAR),
            AthkarSubCategory("evening", "أذكار المساء", "🌙", AthkarMainSide.ATHKAR),
            AthkarSubCategory("sleep_adhkar", "أذكار النوم", "🛌", AthkarMainSide.ATHKAR),
            AthkarSubCategory("wakeup_adhkar", "أذكار الاستيقاظ", "🌅", AthkarMainSide.ATHKAR),
            AthkarSubCategory("adhan_adhkar", "أذكار الآذان", "📢", AthkarMainSide.ATHKAR),
            AthkarSubCategory("wudu_toilet", "الخلاء والوضوء", "🚿", AthkarMainSide.ATHKAR),
            AthkarSubCategory("home_mosque", "المنزل والمسجد", "🏠", AthkarMainSide.ATHKAR),
            AthkarSubCategory("prayer_pillars", "الصلاة والاستخارة والوتر", "🧎", AthkarMainSide.ATHKAR),
            AthkarSubCategory("food_travel_daily", "الطعام والسفر والمطر", "🍽️", AthkarMainSide.ATHKAR),
            AthkarSubCategory("sleep", "النوم والاستيقاظ (مجمعة)", "🛏️", AthkarMainSide.ATHKAR),
            AthkarSubCategory("mosque_wudu", "المسجد والوضوء (مجمعة)", "🕌", AthkarMainSide.ATHKAR),
            AthkarSubCategory("travel_home", "السفر والمنزل (مجمعة)", "🚗", AthkarMainSide.ATHKAR),
            AthkarSubCategory("salawat", "الصلاة على النبي ﷺ", "💚", AthkarMainSide.ATHKAR),
            AthkarSubCategory("tasbih_istighfar", "تسبيح واستغفار جامع", "📿", AthkarMainSide.ATHKAR),

            // الأدعية
            AthkarSubCategory("duas", "أدعية قرآنية جامعة", "📖", AthkarMainSide.DUAS),
            AthkarSubCategory("prophetic", "أدعية نبوية شريفة", "🕊️", AthkarMainSide.DUAS),
            AthkarSubCategory("distress_relief", "تفريج الهم والكرب", "🤲", AthkarMainSide.DUAS),
            AthkarSubCategory("healing_ruqyah", "الشفاء والرقية الشرعية", "🌿", AthkarMainSide.DUAS),
            AthkarSubCategory("parents_family", "الوالدين والذرية والبركة", "👨‍👩‍👧‍👦", AthkarMainSide.DUAS),
            AthkarSubCategory("forgiveness_repentance", "التوبة والاستغفار", "💫", AthkarMainSide.DUAS),
            AthkarSubCategory("friday_night", "يوم الجمعة وقيام الليل", "🌙", AthkarMainSide.DUAS)
        )
    }

    val initialFound = allSubCategories.find { it.id == initialCategory }
    var selectedSide by remember(initialCategory, categoryOpenNonce) {
        mutableStateOf(
            when (initialCategory) {
                "hajj_umrah" -> AthkarMainSide.HAJJ_UMRAH
                "hisn_muslim" -> AthkarMainSide.HISN_MUSLIM
                else -> initialFound?.side ?: AthkarMainSide.ATHKAR
            }
        )
    }
    var selectedCategoryId by remember(initialCategory, categoryOpenNonce) {
        mutableStateOf(initialFound?.id ?: "post_prayer")
    }
    var isReaderView by remember(initialCategory, categoryOpenNonce) {
        mutableStateOf(
            (openCategoryDirectly && initialFound != null && initialCategory != "hajj_umrah") ||
                (initialCategory != "post_prayer" &&
                    initialCategory != "hajj_umrah" &&
                    initialFound != null)
        )
    }
    var showCardsListView by remember { mutableStateOf(true) }
    var selectedReaderIndex by remember { mutableStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(categoryOpenNonce, initialCategory) {
        if (categoryOpenNonce > 0L) {
            val target = allSubCategories.find { it.id == initialCategory }
            if (target != null && initialCategory != "hajj_umrah") {
                selectedSide = target.side
                selectedCategoryId = target.id
                searchQuery = ""
                selectedReaderIndex = 0
                showCardsListView = true
                isReaderView = true
            }
        }
    }
    var showVoiceSheet by remember { mutableStateOf(false) }
    var showFontSheet by remember { mutableStateOf(false) }

    val countsMap = remember { mutableStateMapOf<String, Int>() }
    val context = LocalContext.current
    val vibrator = remember { context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as? Vibrator }
    val clipboardManager = LocalClipboardManager.current
    var copiedDhikrId by remember { mutableStateOf<String?>(null) }
    val hisnRepository = remember(context) { HisnMuslimRepository(context) }
    var selectedHisnChapter by remember { mutableStateOf<HisnChapter?>(null) }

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
    val selectedVoiceId by (appPreferences?.readerVoiceId ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(ReaderVoicesCatalog.DEFAULT_NON_QURAN_VOICE_ID)
    }).collectAsStateWithLifecycle()
    val playbackState by (readerController?.state ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(BackgroundReaderUiState())
    }).collectAsStateWithLifecycle()
    val activeVoice = remember(selectedVoiceId) {
        ReaderVoicesCatalog.getVoiceById(ReaderVoicesCatalog.DEFAULT_NON_QURAN_VOICE_ID)
    }

    val athkarCategories = remember(allSubCategories) {
        allSubCategories.filter { it.side == AthkarMainSide.ATHKAR }
    }
    val duasCategories = remember(allSubCategories) {
        allSubCategories.filter { it.side == AthkarMainSide.DUAS }
    }
    val currentSideCategories = remember(selectedSide, athkarCategories, duasCategories) {
        when (selectedSide) {
            AthkarMainSide.ATHKAR -> athkarCategories
            AthkarMainSide.DUAS -> duasCategories
            AthkarMainSide.HISN_MUSLIM, AthkarMainSide.HAJJ_UMRAH -> emptyList()
        }
    }

    LaunchedEffect(selectedSide) {
        if (selectedSide != AthkarMainSide.HAJJ_UMRAH &&
            selectedSide != AthkarMainSide.HISN_MUSLIM &&
            currentSideCategories.none { it.id == selectedCategoryId }
        ) {
            selectedCategoryId = currentSideCategories.firstOrNull()?.id ?: "post_prayer"
        }
    }

    val filteredList = remember(
        adhkarList,
        selectedCategoryId,
        searchQuery,
        selectedSide
    ) {
        when {
            selectedSide == AthkarMainSide.HAJJ_UMRAH || selectedSide == AthkarMainSide.HISN_MUSLIM -> emptyList()
            searchQuery.isNotBlank() -> {
                val q = searchQuery.trim()
                adhkarList.filter { it.textAr.contains(q) || it.benefitAr.contains(q) || it.sourceAr.contains(q) }
            }
            else -> {
                adhkarList.filter { it.category == selectedCategoryId }
            }
        }
    }

    val totalInCat = filteredList.size
    val completedInCat = filteredList.count { (countsMap[it.id] ?: 0) >= it.targetCount }

    val activeDomain = if (selectedSide == AthkarMainSide.DUAS) {
        ReaderContentDomain.DUAS
    } else {
        ReaderContentDomain.ATHKAR
    }
    val activeCategoryTitle = currentSideCategories.find { it.id == selectedCategoryId }?.titleAr
        ?: selectedSide.titleAr

    val useUnifiedSheetPlayer =
        isReaderView &&
            searchQuery.isBlank() &&
            selectedSide != AthkarMainSide.HAJJ_UMRAH &&
            selectedSide != AthkarMainSide.HISN_MUSLIM &&
            !showCardsListView &&
            appPreferences != null &&
            readerController != null &&
            filteredList.isNotEmpty()

    if (useUnifiedSheetPlayer && appPreferences != null && readerController != null) {
        val playableItems = remember(filteredList, activeCategoryTitle, activeDomain) {
            filteredList.toReaderPlayableItems(
                categoryTitleAr = activeCategoryTitle,
                domain = activeDomain
            )
        }
        UnifiedContentReaderScreen(
            items = playableItems,
            initialIndex = selectedReaderIndex.coerceIn(0, (playableItems.size - 1).coerceAtLeast(0)),
            digitType = digitType,
            appPreferences = appPreferences,
            readerController = readerController,
            onOpenListView = { showCardsListView = true },
            onBack = {
                onStopSpeaking()
                showCardsListView = false
                isReaderView = false
            },
            modifier = modifier
        )
        return
    }

    BackHandler(enabled = isReaderView && searchQuery.isBlank() && selectedSide != AthkarMainSide.HAJJ_UMRAH) {
        onStopSpeaking()
        showCardsListView = true
        isReaderView = false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("athkar_duas_screen")
    ) {
        AthkarSanctuaryHeader(
            selectedSide = selectedSide,
            isReaderView = isReaderView,
            searchQuery = searchQuery,
            digitType = digitType,
            completedCount = completedInCat,
            totalCount = totalInCat,
            onSelectSide = { side ->
                onStopSpeaking()
                audioPlayerManager?.stopAudio()
                selectedSide = side
                if (side != AthkarMainSide.HISN_MUSLIM) selectedHisnChapter = null
                isReaderView = false
            },
            onSearchChange = { searchQuery = it },
            onResetVisibleCounts = {
                if (selectedSide == AthkarMainSide.HISN_MUSLIM) {
                    val ch = selectedHisnChapter
                    if (ch != null) {
                        hisnRepository.getOfflineEntries(ch.id).forEach { countsMap[it.id] = 0 }
                    }
                } else {
                    filteredList.forEach { countsMap[it.id] = 0 }
                }
            },
            onBackClick = {
                onStopSpeaking()
                audioPlayerManager?.stopAudio()
                if (selectedSide == AthkarMainSide.HISN_MUSLIM && selectedHisnChapter != null) {
                    selectedHisnChapter = null
                } else if (isReaderView && searchQuery.isBlank() && selectedSide != AthkarMainSide.HAJJ_UMRAH) {
                    showCardsListView = true
                    isReaderView = false
                } else {
                    onBack()
                }
            },
            stickyToolbarContent = {
                ReaderZoomBar(
                    fontSizeDelta = fontSizeDelta,
                    onIncreaseFont = {
                        if (appPreferences != null) appPreferences.setReaderFontSizeDelta(fontSizeDelta + 2)
                        else localFontDelta = (localFontDelta + 2).coerceIn(-4, 12)
                    },
                    onDecreaseFont = {
                        if (appPreferences != null) appPreferences.setReaderFontSizeDelta(fontSizeDelta - 2)
                        else localFontDelta = (localFontDelta - 2).coerceIn(-4, 12)
                    }
                )
            }
        )

        HorizontalDivider(color = GoldAccent.copy(alpha = 0.22f), thickness = 1.dp)

        when {
            selectedSide == AthkarMainSide.HISN_MUSLIM -> {
                HisnMuslimBrowserView(
                    repository = hisnRepository,
                    searchQuery = searchQuery,
                    digitType = digitType,
                    fontFamily = readerFontFamily,
                    fontSizeDelta = fontSizeDelta,
                    vibrator = vibrator,
                    countsMap = countsMap,
                    selectedChapter = selectedHisnChapter,
                    onSelectChapter = { selectedHisnChapter = it },
                    onSpeakText = onSpeakDhikr,
                    onStopSpeaking = onStopSpeaking,
                    audioPlayerManager = audioPlayerManager,
                    modifier = Modifier.weight(1f)
                )
            }

            selectedSide == AthkarMainSide.HAJJ_UMRAH -> {
                HajjUmrahScreen(
                    digitType = digitType,
                    hajjReadSteps = hajjReadSteps,
                    umrahReadSteps = umrahReadSteps,
                    lastHajjStep = lastHajjStep,
                    lastUmrahStep = lastUmrahStep,
                    lastGuideType = lastGuideType,
                    onMarkHajjStepRead = onMarkHajjStepRead,
                    onMarkUmrahStepRead = onMarkUmrahStepRead,
                    onSpeakText = onSpeakDhikr,
                    onStopSpeaking = onStopSpeaking,
                    onBack = { selectedSide = AthkarMainSide.ATHKAR },
                    showHeader = false,
                    fontFamily = readerFontFamily,
                    fontSizeDelta = fontSizeDelta,
                    modifier = Modifier.weight(1f)
                )
            }

            // Global Search View (immediate results across all adhkar & duas)
            searchQuery.isNotBlank() -> {
            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "لا توجد نتائج مطابقة لبحثك في ${selectedSide.titleAr}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    contentPadding = PaddingValues(top = 10.dp, bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredList, key = { it.id }) { dhikr ->
                        AthkarDhikrCard(
                            dhikr = dhikr,
                            currentCount = countsMap[dhikr.id] ?: 0,
                            isCopied = copiedDhikrId == dhikr.id,
                            digitType = digitType,
                            vibrator = vibrator,
                            onIncrement = { next -> countsMap[dhikr.id] = next },
                            onReset = { countsMap[dhikr.id] = 0 },
                            onSpeak = {
                                if (appPreferences != null && readerController != null) {
                                    val searchItems = filteredList.toReaderPlayableItems(
                                        categoryTitleAr = "نتائج البحث",
                                        domain = activeDomain
                                    )
                                    val idx = filteredList.indexOfFirst { it.id == dhikr.id }.coerceAtLeast(0)
                                    readerController.openQueue(searchItems, idx, autoPlay = true)
                                } else {
                                    onSpeakDhikr(dhikr.textAr)
                                }
                            },
                            onCopy = {
                                clipboardManager.setText(AnnotatedString(dhikr.textAr))
                                copiedDhikrId = dhikr.id
                            },
                            fontFamily = readerFontFamily,
                            fontSizeDelta = fontSizeDelta,
                            isPlaying = playbackState.isPlaying && playbackState.currentItem?.id == "dhikr_${dhikr.id}",
                            onShare = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, DigitFormatter.format(dhikr.textAr, digitType))
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "مشاركة"))
                            }
                        )
                    }
                }
            }
            }

            // Material 3 Emerald/Gold Category Directory
            !isReaderView -> {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "hisn_muslim_shortcut_banner") {
                        Surface(
                            onClick = {
                                onStopSpeaking()
                                selectedHisnChapter = null
                                selectedSide = AthkarMainSide.HISN_MUSLIM
                                isReaderView = false
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .testTag("open_hisn_muslim_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = GoldAccent
                                ) {
                                    Text(
                                        text = "فتح الكتاب",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.Black,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(
                                        text = "حصن المسلم الكامل (١٣٢ باباً)",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "كل أذكار وأدعية الكتاب والموقع الرسمي مع الصوت",
                                        fontSize = 11.sp,
                                        color = EmeraldLight,
                                        textAlign = TextAlign.End
                                    )
                                }
                            }
                        }
                    }

                    item {
                        val sectionHeaderTitle = if (selectedSide == AthkarMainSide.DUAS) {
                            "أقسام الأدعية المأثورة (${duasCategories.size})"
                        } else {
                            "أقسام الأذكار اليومية (${athkarCategories.size})"
                        }
                        Text(
                            text = DigitFormatter.format(sectionHeaderTitle, digitType),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 2.dp)
                        )
                    }

                    items(currentSideCategories, key = { it.id }) { cat ->
                        val matching = adhkarList.filter { it.category == cat.id }
                        val completedInSub = matching.count { (countsMap[it.id] ?: 0) >= it.targetCount }
                        AthkarCategoryHubCard(
                            category = cat,
                            itemCount = matching.size,
                            completedCount = completedInSub,
                            isSelected = selectedCategoryId == cat.id,
                            digitType = digitType,
                            onClick = {
                                onStopSpeaking()
                                selectedCategoryId = cat.id
                                selectedReaderIndex = 0
                                showCardsListView = true
                                isReaderView = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item { Spacer(modifier = Modifier.height(72.dp)) }
                }
            }

            // Focused Reader & Tasbeeh View
            else -> Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val activeTitle = currentSideCategories.find { it.id == selectedCategoryId }?.titleAr ?: selectedSide.titleAr
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(top = 10.dp, bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (selectedCategoryId == "morning" || selectedCategoryId == "evening") {
                    item(key = "athkar_audio_recitation_$selectedCategoryId") {
                        AthkarAudioRecitationCard(
                            categoryId = selectedCategoryId,
                            smartVoiceManager = smartVoiceManager,
                            onStopOtherAudio = { readerController?.pause() }
                        )
                    }
                }

                if (appPreferences != null && readerController != null && filteredList.isNotEmpty()) {
                    item(key = "athkar_full_player_banner") {
                        Surface(
                            onClick = {
                                onStopSpeaking()
                                val playableItems = filteredList.toReaderPlayableItems(
                                    categoryTitleAr = activeTitle,
                                    domain = activeDomain
                                )
                                readerController.openQueue(playableItems, selectedReaderIndex.coerceIn(0, playableItems.lastIndex), autoPlay = true)
                                showCardsListView = false
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                            border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("athkar_open_full_player_btn")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = GoldAccent
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = null,
                                            tint = Color.Black,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "المشغل الكامل",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.Black
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 10.dp),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(
                                        text = activeTitle,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "تشغيل والاستماع في المشغل الصوتي المتكامل بالخلفيات",
                                        fontSize = 11.sp,
                                        color = GoldAccent
                                    )
                                }
                            }
                        }
                    }
                }

                items(filteredList, key = { it.id }) { dhikr ->
                    val isPlayingThis = playbackState.isPlaying && playbackState.currentItem?.id == "dhikr_${dhikr.id}"
                    AthkarDhikrCard(
                        dhikr = dhikr,
                        currentCount = countsMap[dhikr.id] ?: 0,
                        isCopied = copiedDhikrId == dhikr.id,
                        digitType = digitType,
                        vibrator = vibrator,
                        onIncrement = { next -> countsMap[dhikr.id] = next },
                        onReset = { countsMap[dhikr.id] = 0 },
                        onSpeak = {
                            if (appPreferences != null && readerController != null) {
                                if (isPlayingThis) {
                                    readerController.pause()
                                } else {
                                    val idx = filteredList.indexOfFirst { it.id == dhikr.id }.coerceAtLeast(0)
                                    selectedReaderIndex = idx
                                    val playableItems = filteredList.toReaderPlayableItems(
                                        categoryTitleAr = activeCategoryTitle,
                                        domain = activeDomain
                                    )
                                    readerController.openQueue(playableItems, idx, autoPlay = true)
                                }
                            } else {
                                onSpeakDhikr(dhikr.textAr)
                            }
                        },
                        onCopy = {
                            val clipText = buildString {
                                append(dhikr.textAr)
                                if (dhikr.benefitAr.isNotBlank()) append("\n\n").append(dhikr.benefitAr)
                            }
                            clipboardManager.setText(AnnotatedString(DigitFormatter.format(clipText, digitType)))
                            copiedDhikrId = dhikr.id
                        },
                        fontFamily = readerFontFamily,
                        fontSizeDelta = fontSizeDelta,
                        isPlaying = isPlayingThis,
                        onShare = {
                            val shareText = buildString {
                                append(dhikr.textAr)
                                if (dhikr.benefitAr.isNotBlank()) append("\n\n").append(dhikr.benefitAr)
                            }
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, DigitFormatter.format(shareText, digitType))
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "مشاركة"))
                        }
                    )
                }
            }
        }
        }
    }

    if (showVoiceSheet) {
        VoiceSelectorBottomSheet(
            selectedVoiceId = ReaderVoicesCatalog.DEFAULT_NON_QURAN_VOICE_ID,
            playbackSpeed = playbackState.playbackSpeed,
            backgroundPlayEnabled = playbackState.backgroundPlayEnabled,
            digitType = digitType,
            domain = activeDomain,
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
}
