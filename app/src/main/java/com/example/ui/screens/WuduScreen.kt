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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.*
import com.example.data.models.ReaderFontsCatalog
import com.example.data.services.DigitFormatter
import com.example.ui.components.ArticleDetailSection
import com.example.ui.components.FullScreenArticleModalReader
import com.example.ui.components.WuduVideoGuidePlayer
import com.example.ui.components.wuduStepIcon
import com.example.ui.theme.GoldAccent

private val WuduBgDark = Color(0xFF071112)
private val WuduCardBg = Color(0xFF0D1D1E)
private val WuduAqua = Color(0xFF39C5BB)
private val WuduGoldLight = Color(0xFFECD283)
private val WuduTextPrimary = Color(0xFFF3F6F4)
private val WuduTextMuted = Color(0xFFA8B9B7)

/**
 * Full Wudu (الوضوء) screen embedded inside Islamic Info (قسم المعلومات الإسلامي)
 * containing an interactive/customizable video guide plus conditions, pillars, sunnahs,
 * rulings, nullifiers, and duas.
 */
@Composable
fun WuduScreen(
    digitType: String = "western",
    externalSearchQuery: String = "",
    fontFamily: FontFamily? = null,
    fontSizeDelta: Int = 0,
    onIncreaseFont: () -> Unit = {},
    onDecreaseFont: () -> Unit = {},
    onSpeakText: (String) -> Unit = {},
    onStopSpeaking: () -> Unit = {},
    appPreferences: AppPreferences? = null,
    embeddedInIslamicInfo: Boolean = true,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val customVideoPath by (appPreferences?.wuduCustomVideoPath ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow("")
    }).collectAsStateWithLifecycle()

    val effectiveFontFamily = fontFamily ?: remember { ReaderFontsCatalog.resolveFontFamily(ReaderFontsCatalog.DEFAULT_FONT_ID) }
    val steps by (appPreferences?.wuduMethodSteps ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(WuduData.methodSteps)
    }).collectAsStateWithLifecycle()
    val allItems by (appPreferences?.wuduKnowledgeItems ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(WuduData.knowledgeItems)
    }).collectAsStateWithLifecycle()

    var selectedFilter by remember { mutableStateOf<WuduSectionType?>(null) } // null = الكل
    var activeVideoStepIndex by remember { mutableIntStateOf(0) }
    var selectedItem by remember { mutableStateOf<WuduKnowledgeItem?>(null) }

    val filteredSteps = remember(steps, externalSearchQuery) {
        if (externalSearchQuery.isBlank()) steps
        else steps.filter {
            it.titleAr.contains(externalSearchQuery, ignoreCase = true) ||
                it.instructionAr.contains(externalSearchQuery, ignoreCase = true) ||
                it.tipAr.contains(externalSearchQuery, ignoreCase = true)
        }
    }

    val filteredKnowledge = remember(allItems, selectedFilter, externalSearchQuery) {
        allItems.filter { item ->
            val sectionMatch = selectedFilter == null || item.section == selectedFilter
            val queryMatch = externalSearchQuery.isBlank() ||
                item.titleAr.contains(externalSearchQuery, ignoreCase = true) ||
                item.summaryAr.contains(externalSearchQuery, ignoreCase = true) ||
                item.detailsAr.contains(externalSearchQuery, ignoreCase = true) ||
                item.evidenceAr.contains(externalSearchQuery, ignoreCase = true)
            sectionMatch && queryMatch
        }
    }

    BackHandler(enabled = !embeddedInIslamicInfo || selectedItem != null) {
        if (selectedItem != null) {
            onStopSpeaking()
            selectedItem = null
        } else {
            onBack()
        }
    }

    if (selectedItem != null) {
        val current = selectedItem!!
        val activeList = filteredKnowledge.ifEmpty { allItems }
        val idx = activeList.indexOfFirst { it.id == current.id }.coerceAtLeast(0)
        FullScreenArticleModalReader(
            titleAr = current.titleAr,
            subtitleAr = "${current.section.titleAr} • ${current.badgeAr}",
            badgeAr = current.section.titleAr,
            bodyAr = current.summaryAr,
            sections = listOf(
                ArticleDetailSection("الشرح والتفصيل الفقهي", current.detailsAr),
                ArticleDetailSection("الدليل من الكتاب والسنة", current.evidenceAr, highlightAccent = true)
            ),
            sharePayload = "${current.titleAr}\n${current.summaryAr}\n\n${current.detailsAr}\n\n${current.evidenceAr}",
            digitType = digitType,
            fontFamily = effectiveFontFamily,
            fontSizeDelta = fontSizeDelta,
            isPlaying = false,
            onPlayPause = { onSpeakText("${current.titleAr}. ${current.summaryAr}. ${current.detailsAr}") },
            onIncreaseFont = onIncreaseFont,
            onDecreaseFont = onDecreaseFont,
            onPrevious = if (idx > 0) ({ selectedItem = activeList[idx - 1] }) else null,
            onNext = if (idx < activeList.lastIndex) ({ selectedItem = activeList[idx + 1] }) else null,
            previousLabel = "السابق",
            nextLabel = "التالي",
            onLaunchAudioPlayer = null,
            onBack = { selectedItem = null },
            testTagPrefix = "wudu_item"
        )
        return
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A1B1C), WuduBgDark, Color(0xFF060E0F))
                )
            )
            .testTag("wudu_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 44.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Wudu Method Video Player (built-in animated guide OR custom MP4 from Creator Studio)
            item(key = "wudu_video_hero") {
                WuduVideoGuidePlayer(
                    steps = steps,
                    activeStepIndex = activeVideoStepIndex,
                    onSelectStepIndex = { activeVideoStepIndex = it },
                    customVideoPath = customVideoPath,
                    digitType = digitType,
                    onSpeakText = onSpeakText
                )
            }

            // 2. Quranic Ayah Banner
            item(key = "wudu_quran_banner") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = WuduCardBg,
                    border = BorderStroke(0.9.dp, GoldAccent.copy(alpha = 0.38f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = WuduData.WUDU_VERSE_AR,
                            fontFamily = effectiveFontFamily,
                            fontSize = (14 + (fontSizeDelta / 2)).coerceIn(12, 22).sp,
                            lineHeight = (24 + fontSizeDelta).coerceIn(20, 34).sp,
                            fontWeight = FontWeight.Bold,
                            color = WuduTextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = DigitFormatter.format(WuduData.WUDU_VERSE_REF_AR, digitType),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = WuduGoldLight
                        )
                    }
                }
            }

            // 3. Filter Pills
            item(key = "wudu_filter_chips") {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WuduFilterPill(
                            title = "الكل",
                            selected = selectedFilter == null,
                            onClick = { selectedFilter = null },
                            modifier = Modifier.testTag("wudu_filter_all")
                        )
                        WuduSectionType.entries.forEach { sec ->
                            val count = if (sec == WuduSectionType.METHOD) steps.size else allItems.count { it.section == sec }
                            WuduFilterPill(
                                title = DigitFormatter.format("${sec.titleAr} ($count)", digitType),
                                selected = selectedFilter == sec,
                                onClick = { selectedFilter = sec },
                                modifier = Modifier.testTag("wudu_filter_${sec.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // 4. Ordered Wudu Method Steps (interactive — tapping jumps the video guide!)
            if ((selectedFilter == null || selectedFilter == WuduSectionType.METHOD) && filteredSteps.isNotEmpty()) {
                item(key = "wudu_method_header") {
                    WuduSectionHeading(
                        title = "خطوات وطريقة الوضوء بالترتيب",
                        subtitle = "اضغط على أي خطوة لتشغيلها فوراً في العرض المرئي أعلاه",
                        accent = WuduAqua
                    )
                }
                itemsIndexed(filteredSteps, key = { _, s -> s.id }) { _, step ->
                    val globalIdx = steps.indexOfFirst { it.id == step.id }.coerceAtLeast(0)
                    WuduMethodStepCard(
                        step = step,
                        isActiveInPlayer = globalIdx == activeVideoStepIndex,
                        digitType = digitType,
                        fontFamily = effectiveFontFamily,
                        onClick = { activeVideoStepIndex = globalIdx }
                    )
                }
            }

            // 5. Grouped Fiqh Sections (Conditions, Pillars, Sunnahs, Rulings, Nullifiers, Duas)
            if (selectedFilter != WuduSectionType.METHOD) {
                val sectionsToShow = if (selectedFilter == null) {
                    WuduSectionType.entries.filter { it != WuduSectionType.METHOD }
                } else {
                    listOf(selectedFilter!!)
                }

                sectionsToShow.forEach { section ->
                    val sectionItems = filteredKnowledge.filter { it.section == section }
                    if (sectionItems.isNotEmpty()) {
                        item(key = "wudu_sec_header_${section.name}") {
                            WuduSectionHeading(
                                title = when (section) {
                                    WuduSectionType.CONDITIONS -> "شروط صحة الوضوء"
                                    WuduSectionType.PILLARS -> "أركان وفرائض الوضوء"
                                    WuduSectionType.SUNNAHS -> "سنن وآداب الوضوء"
                                    WuduSectionType.RULINGS -> "أحكام الوضوء والمسح والتيمم"
                                    WuduSectionType.NULLIFIERS -> "نواقض الوضوء"
                                    WuduSectionType.DUAS -> "أدعية قبل وبعد الوضوء"
                                    WuduSectionType.METHOD -> "طريقة الوضوء"
                                },
                                subtitle = "اضغط لقراءة التفصيل الفقهي والدليل من الكتاب والسنة",
                                accent = when (section) {
                                    WuduSectionType.CONDITIONS -> WuduAqua
                                    WuduSectionType.PILLARS -> GoldAccent
                                    WuduSectionType.NULLIFIERS -> Color(0xFFF28B82)
                                    WuduSectionType.DUAS -> WuduGoldLight
                                    else -> Color(0xFF66D9B8)
                                }
                            )
                        }
                        itemsIndexed(sectionItems, key = { _, item -> item.id }) { _, item ->
                            WuduKnowledgeCard(
                                item = item,
                                digitType = digitType,
                                fontFamily = effectiveFontFamily,
                                onClick = { selectedItem = item }
                            )
                        }
                    }
                }
            }

            if (externalSearchQuery.isNotBlank() && filteredSteps.isEmpty() && filteredKnowledge.isEmpty()) {
                item(key = "wudu_empty_search") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "لا توجد نتائج مطابقة للبحث في قسم الوضوء",
                            fontSize = 13.5.sp,
                            color = WuduTextMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WuduFilterPill(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = if (selected) WuduAqua else WuduCardBg,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) WuduAqua else WuduAqua.copy(alpha = 0.28f)
        ),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
                color = if (selected) WuduBgDark else WuduTextPrimary
            )
        }
    }
}

@Composable
private fun WuduSectionHeading(
    title: String,
    subtitle: String,
    accent: Color
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(34.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(accent)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = WuduTextPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = WuduTextMuted
                )
            }
        }
    }
}

@Composable
private fun WuduMethodStepCard(
    step: WuduMethodStep,
    isActiveInPlayer: Boolean,
    digitType: String,
    fontFamily: FontFamily,
    onClick: () -> Unit
) {
    val accent = if (step.isPillar) GoldAccent else WuduAqua
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (isActiveInPlayer) Color(0xFF132D2E) else WuduCardBg,
        border = BorderStroke(
            width = if (isActiveInPlayer) 1.5.dp else 0.9.dp,
            color = if (isActiveInPlayer) WuduAqua else accent.copy(alpha = 0.28f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wudu_step_card_${step.stepNumber}")
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f))
                        .border(1.2.dp, accent.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = wuduStepIcon(step.visualKey),
                        contentDescription = step.titleAr,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = DigitFormatter.format("${step.stepNumber}. ${step.titleAr}", digitType),
                            fontFamily = fontFamily,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = WuduTextPrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = accent.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = DigitFormatter.format("×${step.repeatCount}", digitType),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Text(
                        text = step.instructionAr,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = WuduTextMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    imageVector = if (isActiveInPlayer) Icons.Filled.PlayCircleFilled else Icons.Filled.PlayArrow,
                    contentDescription = "عرض الخطوة",
                    tint = if (isActiveInPlayer) WuduAqua else accent.copy(alpha = 0.75f),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun WuduKnowledgeCard(
    item: WuduKnowledgeItem,
    digitType: String,
    fontFamily: FontFamily,
    onClick: () -> Unit
) {
    val accent = when (item.section) {
        WuduSectionType.CONDITIONS -> WuduAqua
        WuduSectionType.PILLARS -> GoldAccent
        WuduSectionType.NULLIFIERS -> Color(0xFFF28B82)
        WuduSectionType.DUAS -> WuduGoldLight
        else -> Color(0xFF66D9B8)
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = WuduCardBg,
        border = BorderStroke(0.9.dp, accent.copy(alpha = if (item.isEssential) 0.45f else 0.24f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wudu_item_card_${item.id}")
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.14f))
                        .border(1.dp, accent.copy(alpha = 0.50f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = DigitFormatter.format(item.orderNumber.toString(), digitType),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = accent
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = item.titleAr,
                            fontFamily = fontFamily,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = WuduTextPrimary,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = accent.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = item.badgeAr,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = item.summaryAr,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = WuduTextMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "عرض التفاصيل",
                    tint = accent.copy(alpha = 0.8f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
