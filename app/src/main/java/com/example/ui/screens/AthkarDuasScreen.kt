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
import com.example.ui.components.FontSelectorBottomSheet
import com.example.ui.components.ReaderFontAndZoomToolbar
import com.example.ui.components.UnifiedContentReaderScreen
import com.example.ui.components.VoiceSelectorBottomSheet
import com.example.ui.theme.GoldAccent

enum class AthkarMainSide(val titleAr: String, val icon: String) {
    ATHKAR("الأذكار", "📿"),
    DUAS("الأدعية", "🤲"),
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
    var selectedSide by remember(initialCategory) {
        mutableStateOf(
            when (initialCategory) {
                "hajj_umrah" -> AthkarMainSide.HAJJ_UMRAH
                else -> initialFound?.side ?: AthkarMainSide.ATHKAR
            }
        )
    }
    var selectedCategoryId by remember(initialCategory) {
        mutableStateOf(initialFound?.id ?: "post_prayer")
    }
    var isReaderView by remember(initialCategory) {
        mutableStateOf(
            initialCategory != "post_prayer" &&
                initialCategory != "hajj_umrah" &&
                initialFound != null
        )
    }
    var showCardsListView by remember { mutableStateOf(true) }
    var selectedReaderIndex by remember { mutableStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var showVoiceSheet by remember { mutableStateOf(false) }
    var showFontSheet by remember { mutableStateOf(false) }

    val countsMap = remember { mutableStateMapOf<String, Int>() }
    val context = LocalContext.current
    val vibrator = remember { context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as? Vibrator }
    val clipboardManager = LocalClipboardManager.current
    var copiedDhikrId by remember { mutableStateOf<String?>(null) }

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
        kotlinx.coroutines.flow.MutableStateFlow(ReaderVoicesCatalog.DEFAULT_VOICE_ID)
    }).collectAsStateWithLifecycle()
    val playbackState by (readerController?.state ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(BackgroundReaderUiState())
    }).collectAsStateWithLifecycle()
    val activeVoice = remember(selectedVoiceId) { ReaderVoicesCatalog.getVoiceById(selectedVoiceId) }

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
            AthkarMainSide.HAJJ_UMRAH -> emptyList()
        }
    }

    LaunchedEffect(selectedSide) {
        if (selectedSide != AthkarMainSide.HAJJ_UMRAH &&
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
            selectedSide == AthkarMainSide.HAJJ_UMRAH -> emptyList()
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
        showCardsListView = false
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
                selectedSide = side
                isReaderView = false
            },
            onSearchChange = { searchQuery = it },
            onResetVisibleCounts = { filteredList.forEach { countsMap[it.id] = 0 } },
            onBackClick = {
                onStopSpeaking()
                onBack()
            },
            stickyToolbarContent = if (selectedSide != AthkarMainSide.HAJJ_UMRAH) {
                {
                    ReaderFontAndZoomToolbar(
                        selectedFontId = effectiveFontId,
                        fontSizeDelta = fontSizeDelta,
                        activeVoiceNameAr = activeVoice.shortChipNameAr,
                        onOpenFontSheet = { showFontSheet = true },
                        onIncreaseFont = {
                            if (appPreferences != null) appPreferences.setReaderFontSizeDelta(fontSizeDelta + 2)
                            else localFontDelta = (localFontDelta + 2).coerceIn(-4, 12)
                        },
                        onDecreaseFont = {
                            if (appPreferences != null) appPreferences.setReaderFontSizeDelta(fontSizeDelta - 2)
                            else localFontDelta = (localFontDelta - 2).coerceIn(-4, 12)
                        },
                        onOpenVoiceSheet = if (appPreferences != null) ({ showVoiceSheet = true }) else null
                    )
                }
            } else null
        )

        HorizontalDivider(color = GoldAccent.copy(alpha = 0.22f), thickness = 1.dp)

        if (selectedSide == AthkarMainSide.HAJJ_UMRAH) {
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
                modifier = Modifier.weight(1f)
            )
            return@Column
        }

        // Global Search View (immediate results across all adhkar & duas)
        if (searchQuery.isNotBlank()) {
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
            return@Column
        }

        // Sleek Single-Column Screenshot-Styled Category Directory
        if (!isReaderView) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF101012)),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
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
                        color = Color.White,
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
            return@Column
        }

        // Focused Reader & Tasbeeh View
        Column(modifier = Modifier.fillMaxSize()) {
            // Reader Navigation Bar: "كل الفئات" back to Hub + Active Title
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            onStopSpeaking()
                            isReaderView = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
                        modifier = Modifier.heightIn(min = 42.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GridView,
                                contentDescription = "كل الفئات",
                                tint = GoldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "كل الفئات",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                val activeTitle = currentSideCategories.find { it.id == selectedCategoryId }?.titleAr ?: selectedSide.titleAr
                Text(
                    text = activeTitle,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp)
                )
            }

            // Quick Sibling Category Switcher Strip
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(currentSideCategories) { cat ->
                    val isSelected = selectedCategoryId == cat.id
                    Surface(
                        onClick = {
                            onStopSpeaking()
                            selectedCategoryId = cat.id
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.2.dp,
                            if (isSelected) GoldAccent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier
                            .heightIn(min = 42.dp)
                            .testTag("athkar_cat_${cat.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = cat.icon, fontSize = 13.sp)
                            Text(
                                text = cat.titleAr,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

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

    if (showVoiceSheet) {
        VoiceSelectorBottomSheet(
            selectedVoiceId = selectedVoiceId,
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
