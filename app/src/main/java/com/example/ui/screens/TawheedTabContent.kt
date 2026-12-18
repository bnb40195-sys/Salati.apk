package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.*
import com.example.data.models.ReaderPlayableItem
import com.example.data.models.toIslamNullifierReaderItems
import com.example.data.models.toTawheedConditionReaderItems
import com.example.data.models.toTawheedDivisionReaderItems
import com.example.data.services.BackgroundReaderController
import com.example.data.services.DigitFormatter
import com.example.ui.components.ArticleDetailSection
import com.example.ui.components.FullScreenArticleModalReader
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

private val TawheedObsidianTop = Color(0xFF071014)
private val TawheedObsidianMid = Color(0xFF0B181A)
private val TawheedObsidianBottom = Color(0xFF060C0F)
private val TawheedCardSurface = Color(0xFF0E1D20)
private val TawheedConditionBoxBg = Color(0xFF091416)
private val TawheedAmberSurface = Color(0xFF17120D)
private val TawheedAmberBorder = Color(0xFFB45309)
private val TawheedAmberTitle = Color(0xFFFBBF24)
private val TawheedChampagne = Color(0xFFFDE68A)

@Composable
fun TawheedTabContent(
    searchQuery: String,
    digitType: String,
    fontFamily: FontFamily,
    fontSizeDelta: Int,
    activePlayingItemId: String?,
    isAudioPlaying: Boolean,
    onIncreaseFont: () -> Unit,
    onDecreaseFont: () -> Unit,
    onLaunchQueue: (List<ReaderPlayableItem>, Int) -> Unit,
    onSpeakText: (String) -> Unit,
    appPreferences: AppPreferences?,
    readerController: BackgroundReaderController?,
    intro: TawheedIntroInfo = TawheedData.intro,
    divisions: List<TawheedDivisionEntry> = TawheedData.divisions,
    conditions: List<TawheedConditionEntry> = TawheedData.conditions,
    nullifiers: List<IslamNullifierEntry> = TawheedData.nullifiers,
    modifier: Modifier = Modifier
) {
    var filterTab by remember { mutableIntStateOf(0) } // 0=الكل, 1=أقسام التوحيد, 2=شروط لا إله إلا الله, 3=نواقض الإسلام
    var showIntroReader by remember { mutableStateOf(false) }
    var selectedDivision by remember { mutableStateOf<TawheedDivisionEntry?>(null) }
    var selectedCondition by remember { mutableStateOf<TawheedConditionEntry?>(null) }
    var selectedNullifier by remember { mutableStateOf<IslamNullifierEntry?>(null) }

    val filteredDivisions = remember(divisions, searchQuery) {
        if (searchQuery.isBlank()) divisions
        else divisions.filter {
            it.titleAr.contains(searchQuery, ignoreCase = true) ||
                it.summaryAr.contains(searchQuery, ignoreCase = true) ||
                it.detailedExplanationAr.contains(searchQuery, ignoreCase = true) ||
                it.quranAndHadithEvidenceAr.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredConditions = remember(conditions, searchQuery) {
        if (searchQuery.isBlank()) conditions
        else conditions.filter {
            it.titleAr.contains(searchQuery, ignoreCase = true) ||
                it.oppositeAr.contains(searchQuery, ignoreCase = true) ||
                it.detailedExplanationAr.contains(searchQuery, ignoreCase = true) ||
                it.quranAndHadithEvidenceAr.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredNullifiers = remember(nullifiers, searchQuery) {
        if (searchQuery.isBlank()) nullifiers
        else nullifiers.filter {
            it.titleAr.contains(searchQuery, ignoreCase = true) ||
                it.summaryAr.contains(searchQuery, ignoreCase = true) ||
                it.detailedExplanationAr.contains(searchQuery, ignoreCase = true) ||
                it.quranAndHadithEvidenceAr.contains(searchQuery, ignoreCase = true)
        }
    }

    val conditionPairs = remember(filteredConditions) { filteredConditions.chunked(2) }

    BackHandler(enabled = showIntroReader || selectedDivision != null || selectedCondition != null || selectedNullifier != null) {
        when {
            selectedNullifier != null -> selectedNullifier = null
            selectedCondition != null -> selectedCondition = null
            selectedDivision != null -> selectedDivision = null
            showIntroReader -> showIntroReader = false
        }
    }

    if (showIntroReader) {
        val sharePayload = "${intro.titleAr}\n\n${intro.summaryAr}\n\n${intro.pillarsOfShahadahAr}\n\n${intro.quranAndHadithAr}"
        FullScreenArticleModalReader(
            titleAr = intro.titleAr,
            subtitleAr = intro.badgeAr,
            badgeAr = "أساس الدين",
            bodyAr = intro.summaryAr,
            sections = listOf(
                ArticleDetailSection("ركنا شهادة «لا إله إلا الله»", intro.pillarsOfShahadahAr, highlightAccent = true),
                ArticleDetailSection("الأدلة من القرآن والسنة", intro.quranAndHadithAr, highlightAccent = true),
                ArticleDetailSection("فضائل كلمة التوحيد وثمراتها", intro.virtuesAndFruitsAr)
            ),
            sharePayload = sharePayload,
            digitType = digitType,
            fontFamily = fontFamily,
            fontSizeDelta = fontSizeDelta,
            isPlaying = false,
            onPlayPause = { onSpeakText(sharePayload) },
            onIncreaseFont = onIncreaseFont,
            onDecreaseFont = onDecreaseFont,
            onBack = { showIntroReader = false },
            testTagPrefix = "tawheed_intro"
        )
        return
    }

    if (selectedDivision != null) {
        val current = selectedDivision!!
        val activeList = filteredDivisions.ifEmpty { divisions }
        val idx = activeList.indexOfFirst { it.id == current.id }.coerceAtLeast(0)
        val queue = remember(activeList) { activeList.toTawheedDivisionReaderItems() }
        val isPlayingThis = isAudioPlaying && activePlayingItemId == "tawheed_div_${current.id}"

        FullScreenArticleModalReader(
            titleAr = current.titleAr,
            subtitleAr = DigitFormatter.format("القسم ${idx + 1} من ${activeList.size}", digitType),
            badgeAr = "أقسام التوحيد",
            bodyAr = current.summaryAr,
            sections = listOf(
                ArticleDetailSection("الأدلة من القرآن الكريم والسنة", current.quranAndHadithEvidenceAr, highlightAccent = true),
                ArticleDetailSection("التفصيل والبيان العقدي", current.detailedExplanationAr),
                ArticleDetailSection("الثمرة والتطبيق الإيماني", current.practicalApplicationAr, highlightAccent = true)
            ),
            sharePayload = queue.getOrNull(idx)?.sharePayload ?: current.summaryAr,
            digitType = digitType,
            fontFamily = fontFamily,
            fontSizeDelta = fontSizeDelta,
            isPlaying = isPlayingThis,
            onPlayPause = {
                if (readerController != null && queue.isNotEmpty()) {
                    if (isPlayingThis) readerController.pause()
                    else readerController.openQueue(queue, idx, autoPlay = true)
                } else {
                    onSpeakText("${current.titleAr}. ${current.summaryAr}. ${current.detailedExplanationAr}")
                }
            },
            onIncreaseFont = onIncreaseFont,
            onDecreaseFont = onDecreaseFont,
            onPrevious = if (idx > 0) ({ selectedDivision = activeList[idx - 1] }) else null,
            onNext = if (idx < activeList.lastIndex) ({ selectedDivision = activeList[idx + 1] }) else null,
            previousLabel = "القسم السابق",
            nextLabel = "القسم التالي",
            onLaunchAudioPlayer = null,
            onBack = { selectedDivision = null },
            testTagPrefix = "tawheed_div"
        )
        return
    }

    if (selectedCondition != null) {
        val current = selectedCondition!!
        val activeList = filteredConditions.ifEmpty { conditions }
        val idx = activeList.indexOfFirst { it.id == current.id }.coerceAtLeast(0)
        val queue = remember(activeList) { activeList.toTawheedConditionReaderItems() }
        val isPlayingThis = isAudioPlaying && activePlayingItemId == "tawheed_cond_${current.id}"

        FullScreenArticleModalReader(
            titleAr = "${current.titleAr} — ${current.oppositeAr}",
            subtitleAr = DigitFormatter.format("الشرط ${current.orderNumber} من ${conditions.size}", digitType),
            badgeAr = "شروط لا إله إلا الله",
            bodyAr = current.detailedExplanationAr,
            sections = listOf(
                ArticleDetailSection("الدليل من الكتاب والسنة", current.quranAndHadithEvidenceAr, highlightAccent = true)
            ),
            sharePayload = queue.getOrNull(idx)?.sharePayload ?: current.detailedExplanationAr,
            digitType = digitType,
            fontFamily = fontFamily,
            fontSizeDelta = fontSizeDelta,
            isPlaying = isPlayingThis,
            onPlayPause = {
                if (readerController != null && queue.isNotEmpty()) {
                    if (isPlayingThis) readerController.pause()
                    else readerController.openQueue(queue, idx, autoPlay = true)
                } else {
                    onSpeakText("${current.titleAr}. ${current.oppositeAr}. ${current.detailedExplanationAr}")
                }
            },
            onIncreaseFont = onIncreaseFont,
            onDecreaseFont = onDecreaseFont,
            onPrevious = if (idx > 0) ({ selectedCondition = activeList[idx - 1] }) else null,
            onNext = if (idx < activeList.lastIndex) ({ selectedCondition = activeList[idx + 1] }) else null,
            previousLabel = "الشرط السابق",
            nextLabel = "الشرط التالي",
            onLaunchAudioPlayer = null,
            onBack = { selectedCondition = null },
            testTagPrefix = "tawheed_cond"
        )
        return
    }

    if (selectedNullifier != null) {
        val current = selectedNullifier!!
        val activeList = filteredNullifiers.ifEmpty { nullifiers }
        val idx = activeList.indexOfFirst { it.id == current.id }.coerceAtLeast(0)
        val queue = remember(activeList) { activeList.toIslamNullifierReaderItems() }
        val isPlayingThis = isAudioPlaying && activePlayingItemId == "tawheed_null_${current.id}"

        FullScreenArticleModalReader(
            titleAr = DigitFormatter.format(current.titleAr, digitType),
            subtitleAr = DigitFormatter.format("الناقض ${current.orderNumber} من ${nullifiers.size}", digitType),
            badgeAr = "نواقض الإسلام",
            bodyAr = current.summaryAr,
            sections = listOf(
                ArticleDetailSection("الأدلة من القرآن الكريم والسنة", current.quranAndHadithEvidenceAr, highlightAccent = true),
                ArticleDetailSection("التفصيل والتحذير الشرعي", current.detailedExplanationAr),
                ArticleDetailSection("الوقاية والثبات على التوحيد", current.preventionAr, highlightAccent = true)
            ),
            sharePayload = queue.getOrNull(idx)?.sharePayload ?: current.summaryAr,
            digitType = digitType,
            fontFamily = fontFamily,
            fontSizeDelta = fontSizeDelta,
            isPlaying = isPlayingThis,
            onPlayPause = {
                if (readerController != null && queue.isNotEmpty()) {
                    if (isPlayingThis) readerController.pause()
                    else readerController.openQueue(queue, idx, autoPlay = true)
                } else {
                    onSpeakText("${current.titleAr}. ${current.summaryAr}. ${current.detailedExplanationAr}")
                }
            },
            onIncreaseFont = onIncreaseFont,
            onDecreaseFont = onDecreaseFont,
            onPrevious = if (idx > 0) ({ selectedNullifier = activeList[idx - 1] }) else null,
            onNext = if (idx < activeList.lastIndex) ({ selectedNullifier = activeList[idx + 1] }) else null,
            previousLabel = "الناقض السابق",
            nextLabel = "الناقض التالي",
            onLaunchAudioPlayer = null,
            onBack = { selectedNullifier = null },
            testTagPrefix = "tawheed_null"
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(TawheedObsidianTop, TawheedObsidianMid, TawheedObsidianBottom)
                )
            )
            .testTag("tawheed_tab_content")
    ) {
        // Sub-filter strip inside Tawheed section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TawheedFilterPill(
                label = "العرض الكامل",
                selected = filterTab == 0,
                accentColor = GoldAccent,
                onClick = { filterTab = 0 },
                modifier = Modifier.testTag("tawheed_filter_all")
            )
            TawheedFilterPill(
                label = DigitFormatter.format("أقسام التوحيد (${divisions.size})", digitType),
                selected = filterTab == 1,
                accentColor = EmeraldLight,
                onClick = { filterTab = 1 },
                modifier = Modifier.testTag("tawheed_filter_divisions")
            )
            TawheedFilterPill(
                label = DigitFormatter.format("شروط لا إله إلا الله (${conditions.size})", digitType),
                selected = filterTab == 2,
                accentColor = Color(0xFF38BDF8),
                onClick = { filterTab = 2 },
                modifier = Modifier.testTag("tawheed_filter_conditions")
            )
            TawheedFilterPill(
                label = DigitFormatter.format("نواقض الإسلام (${nullifiers.size})", digitType),
                selected = filterTab == 3,
                accentColor = TawheedAmberTitle,
                onClick = { filterTab = 3 },
                modifier = Modifier.testTag("tawheed_filter_nullifiers")
            )
        }

        val showEmpty = when (filterTab) {
            1 -> filteredDivisions.isEmpty()
            2 -> filteredConditions.isEmpty()
            3 -> filteredNullifiers.isEmpty()
            else -> searchQuery.isNotBlank() &&
                filteredDivisions.isEmpty() &&
                filteredConditions.isEmpty() &&
                filteredNullifiers.isEmpty()
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(top = 6.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Hero "لا إله إلا الله" Sanctuary Card (Redesigned Emerald-Gold Celestial style)
            if ((filterTab == 0 || filterTab == 1) && searchQuery.isBlank()) {
                item(key = "tawheed_hero_card") {
                    TawheedHeroCard(
                        intro = intro,
                        fontFamily = fontFamily,
                        fontSizeDelta = fontSizeDelta,
                        onClick = { showIntroReader = true }
                    )
                }
            }

            // 2. Three Divisions of Tawheed
            if ((filterTab == 0 || filterTab == 1) && filteredDivisions.isNotEmpty()) {
                item(key = "tawheed_divisions_header") {
                    TawheedSectionBanner(
                        titleAr = "أقسام التوحيد الثلاثة",
                        underlineColor = EmeraldLight,
                        icon = Icons.Filled.AutoAwesome
                    )
                }
                itemsIndexed(filteredDivisions, key = { _, d -> d.id }) { idx, division ->
                    TawheedDivisionJewelCard(
                        division = division,
                        orderNumber = idx + 1,
                        digitType = digitType,
                        fontFamily = fontFamily,
                        fontSizeDelta = fontSizeDelta,
                        isPlaying = isAudioPlaying && activePlayingItemId == "tawheed_div_${division.id}",
                        onClick = { selectedDivision = division }
                    )
                }
            }

            // 3. Conditions of "لا إله إلا الله" (2-column redesigned sanctuary grid)
            if ((filterTab == 0 || filterTab == 2) && filteredConditions.isNotEmpty()) {
                item(key = "tawheed_conditions_header") {
                    TawheedSectionBanner(
                        titleAr = "شروط \"لا إله إلا الله\"",
                        underlineColor = TawheedChampagne,
                        icon = Icons.Filled.Verified
                    )
                }

                item(key = "tawheed_conditions_grid_shell") {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = TawheedConditionBoxBg,
                        border = BorderStroke(1.2.dp, TawheedChampagne.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            conditionPairs.forEach { pair ->
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        pair.forEach { cond ->
                                            TawheedConditionTile(
                                                condition = cond,
                                                digitType = digitType,
                                                fontFamily = fontFamily,
                                                fontSizeDelta = fontSizeDelta,
                                                isPlaying = isAudioPlaying && activePlayingItemId == "tawheed_cond_${cond.id}",
                                                onClick = { selectedCondition = cond },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Nullifiers of Islam (نواقض الإسلام العشرة - Burnished Amber & Obsidian Shield cards)
            if ((filterTab == 0 || filterTab == 3) && filteredNullifiers.isNotEmpty()) {
                item(key = "tawheed_nullifiers_header") {
                    TawheedSectionBanner(
                        titleAr = "نواقض الإسلام",
                        underlineColor = TawheedAmberTitle,
                        icon = Icons.Filled.Shield
                    )
                }
                itemsIndexed(filteredNullifiers, key = { _, n -> n.id }) { _, item ->
                    IslamNullifierJewelCard(
                        item = item,
                        digitType = digitType,
                        fontFamily = fontFamily,
                        fontSizeDelta = fontSizeDelta,
                        isPlaying = isAudioPlaying && activePlayingItemId == "tawheed_null_${item.id}",
                        onClick = { selectedNullifier = item }
                    )
                }
            }

            if (showEmpty) {
                item(key = "tawheed_empty_search") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "لا توجد نتائج مطابقة في قسم التوحيد",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TawheedFilterPill(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accentColor.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, if (selected) accentColor else Color.White.copy(alpha = 0.14f)),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (selected) Color.White else Color.White.copy(alpha = 0.78f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TawheedHeroCard(
    intro: TawheedIntroInfo,
    fontFamily: FontFamily,
    fontSizeDelta: Int,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.6.dp, TawheedChampagne.copy(alpha = 0.68f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tawheed_hero_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF103F3A),
                            Color(0xFF0A2424),
                            Color(0xFF091416)
                        )
                    )
                )
                .padding(horizontal = 20.dp, vertical = 22.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = TawheedChampagne.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, TawheedChampagne.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = intro.badgeAr,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TawheedChampagne
                        )
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Text(
                    text = intro.titleAr,
                    fontFamily = fontFamily,
                    fontSize = (32 + fontSizeDelta).coerceIn(26, 44).sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(46.dp)
                            .height(1.5.dp)
                            .background(Brush.horizontalGradient(listOf(Color.Transparent, GoldAccent)))
                    )
                    Icon(
                        imageVector = Icons.Filled.BrightnessHigh,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(14.dp)
                    )
                    Box(
                        modifier = Modifier
                            .width(46.dp)
                            .height(1.5.dp)
                            .background(Brush.horizontalGradient(listOf(GoldAccent, Color.Transparent)))
                    )
                }

                Text(
                    text = intro.summaryAr,
                    fontFamily = fontFamily,
                    fontSize = (15.5f + fontSizeDelta * 0.75f).coerceIn(13f, 25f).sp,
                    lineHeight = (26 + fontSizeDelta).coerceIn(22, 38).sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFE6F4F1),
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = GoldAccent.copy(alpha = 0.14f),
                    border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "فتح شرح لا إله إلا الله",
                            tint = GoldAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "اضغط لبيان ركني الشهادة والأدلة الشرعية",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TawheedChampagne
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TawheedSectionBanner(
    titleAr: String,
    underlineColor: Color,
    icon: ImageVector
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = titleAr,
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(underlineColor.copy(alpha = 0.18f))
                    .border(1.dp, underlineColor.copy(alpha = 0.55f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = underlineColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Box(
            modifier = Modifier
                .width(136.dp)
                .height(2.5.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, underlineColor, Color.Transparent)
                    )
                )
        )
    }
}

@Composable
private fun TawheedDivisionJewelCard(
    division: TawheedDivisionEntry,
    orderNumber: Int,
    digitType: String,
    fontFamily: FontFamily,
    fontSizeDelta: Int,
    isPlaying: Boolean,
    onClick: () -> Unit
) {
    val accent = Color(division.accentHex)
    val icon = when (division.iconType) {
        TawheedDivisionIconType.RUBUBIYYAH_GLOBE -> Icons.Filled.Public
        TawheedDivisionIconType.ULUHIYYAH_HANDS -> Icons.Filled.VolunteerActivism
        TawheedDivisionIconType.ASMA_QURAN -> Icons.Filled.MenuBook
    }
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(
            width = if (isPlaying) 1.8.dp else 1.1.dp,
            color = if (isPlaying) GoldAccent else accent.copy(alpha = 0.48f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tawheed_division_card_${division.id}")
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFF091416),
                                TawheedCardSurface,
                                accent.copy(alpha = 0.16f)
                            )
                        )
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .padding(start = 14.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = division.titleAr,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 14.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = accent.copy(alpha = 0.16f),
                            border = BorderStroke(0.7.dp, accent.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = DigitFormatter.format("القسم $orderNumber", digitType),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = DigitFormatter.format(division.titleAr, digitType),
                            fontFamily = fontFamily,
                            fontSize = (19.5f + fontSizeDelta * 0.7f).coerceIn(17f, 28f).sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.End
                        )
                    }

                    Text(
                        text = DigitFormatter.format(division.summaryAr, digitType),
                        fontFamily = fontFamily,
                        fontSize = (14f + fontSizeDelta * 0.55f).coerceIn(12f, 22f).sp,
                        lineHeight = (22 + fontSizeDelta).coerceIn(19, 32).sp,
                        color = Color(0xFFD6E6E2),
                        textAlign = TextAlign.End
                    )
                }

                Box(
                    modifier = Modifier
                        .padding(end = 14.dp)
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(accent.copy(alpha = 0.18f))
                        .border(1.2.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = division.titleAr,
                        tint = accent,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .width(5.dp)
                        .fillMaxHeight()
                        .background(Brush.verticalGradient(listOf(GoldAccent, accent)))
                )
            }
        }
    }
}

@Composable
private fun TawheedConditionTile(
    condition: TawheedConditionEntry,
    digitType: String,
    fontFamily: FontFamily,
    fontSizeDelta: Int,
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(condition.accentHex)
    val icon = when (condition.iconType) {
        TawheedConditionIconType.KNOWLEDGE_ILM -> Icons.Filled.Psychology
        TawheedConditionIconType.CERTAINTY_YAQEEN -> Icons.Filled.CheckCircle
        TawheedConditionIconType.SINCERITY_IKHLAS -> Icons.Filled.Favorite
        TawheedConditionIconType.TRUTHFULNESS_SIDQ -> Icons.Filled.Handshake
        TawheedConditionIconType.LOVE_MAHABBAH -> Icons.Filled.FavoriteBorder
        TawheedConditionIconType.SUBMISSION_INQIYAD -> Icons.Filled.ThumbUp
        TawheedConditionIconType.ACCEPTANCE_QABOOL -> Icons.Filled.DoneAll
        TawheedConditionIconType.DISBELIEF_IN_TAGHUT -> Icons.Filled.Block
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(
            width = if (isPlaying) 1.5.dp else 1.dp,
            color = if (isPlaying) GoldAccent else accent.copy(alpha = 0.45f)
        ),
        modifier = modifier
            .defaultMinSize(minHeight = 136.dp)
            .testTag("tawheed_condition_card_${condition.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            accent.copy(alpha = 0.14f),
                            Color(0xFF0E1E20),
                            Color(0xFF0A1416)
                        )
                    )
                )
                .padding(horizontal = 10.dp, vertical = 12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.22f),
                border = BorderStroke(0.8.dp, accent.copy(alpha = 0.55f)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .size(24.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = DigitFormatter.format("${condition.orderNumber}", digitType),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.18f))
                        .border(1.dp, accent.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = condition.titleAr,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Text(
                    text = condition.titleAr,
                    fontFamily = fontFamily,
                    fontSize = (16f + fontSizeDelta * 0.55f).coerceIn(14f, 24f).sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = condition.oppositeAr,
                    fontFamily = fontFamily,
                    fontSize = (12f + fontSizeDelta * 0.4f).coerceIn(11f, 18f).sp,
                    color = TawheedChampagne.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun IslamNullifierJewelCard(
    item: IslamNullifierEntry,
    digitType: String,
    fontFamily: FontFamily,
    fontSizeDelta: Int,
    isPlaying: Boolean,
    onClick: () -> Unit
) {
    val icon = when (item.iconType) {
        NullifierIconType.SHIRK -> Icons.Filled.Dangerous
        NullifierIconType.INTERMEDIARIES -> Icons.Filled.Groups
        NullifierIconType.NOT_DECLARING_KUFR -> Icons.Filled.PersonOff
        NullifierIconType.TAGHUT_RULING -> Icons.Filled.Gavel
        NullifierIconType.HATRED_OF_DEEN -> Icons.Filled.HeartBroken
        NullifierIconType.MOCKERY -> Icons.Filled.MoodBad
        NullifierIconType.MAGIC -> Icons.Filled.AutoFixHigh
        NullifierIconType.SUPPORTING_DISBELIEVERS -> Icons.Filled.FrontHand
        NullifierIconType.LEAVING_SHARIAH -> Icons.Filled.MeetingRoom
        NullifierIconType.TURNING_AWAY -> Icons.Filled.HearingDisabled
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPlaying) Color(0xFF261C12) else TawheedAmberSurface
        ),
        border = BorderStroke(
            width = if (isPlaying) 1.6.dp else 1.dp,
            color = if (isPlaying) GoldAccent else TawheedAmberBorder.copy(alpha = 0.65f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tawheed_nullifier_card_${item.id}")
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .defaultMinSize(minHeight = 84.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(TawheedAmberTitle.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "تفاصيل ${item.titleAr}",
                        tint = TawheedAmberTitle.copy(alpha = 0.9f),
                        modifier = Modifier.size(16.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = DigitFormatter.format(item.titleAr, digitType),
                        fontFamily = fontFamily,
                        fontSize = (16.5f + fontSizeDelta * 0.55f).coerceIn(14f, 25f).sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TawheedAmberTitle,
                        textAlign = TextAlign.End
                    )
                    Text(
                        text = DigitFormatter.format(item.summaryAr, digitType),
                        fontFamily = fontFamily,
                        fontSize = (13.5f + fontSizeDelta * 0.5f).coerceIn(12f, 22f).sp,
                        color = Color(0xFFF3EFE6),
                        textAlign = TextAlign.End
                    )
                }

                Box(
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(TawheedAmberTitle.copy(alpha = 0.16f))
                        .border(1.dp, TawheedAmberTitle.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = item.titleAr,
                        tint = TawheedAmberTitle,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .width(5.dp)
                        .fillMaxHeight()
                        .background(Brush.verticalGradient(listOf(TawheedAmberTitle, TawheedAmberBorder)))
                )
            }
        }
    }
}
