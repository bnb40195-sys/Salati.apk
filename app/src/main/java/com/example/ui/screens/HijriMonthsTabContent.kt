package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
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
import com.example.data.local.AppPreferences
import com.example.data.local.HijriGuideTopic
import com.example.data.local.HijriMonthEntry
import com.example.data.local.HijriMonthsData
import com.example.data.models.ReaderPlayableItem
import com.example.data.models.toHijriGuideReaderItems
import com.example.data.models.toHijriMonthReaderItems
import com.example.data.services.BackgroundReaderController
import com.example.data.services.DigitFormatter
import com.example.ui.components.ArticleDetailSection
import com.example.ui.components.FullScreenArticleModalReader
import com.example.ui.components.ScreenshotRowAccentBlue
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

@Composable
fun HijriMonthsTabContent(
    searchQuery: String,
    digitType: String,
    fontFamily: FontFamily,
    fontSizeDelta: Int,
    activePlayingItemId: String?,
    isAudioPlaying: Boolean,
    onSelectGuide: (HijriGuideTopic) -> Unit,
    onSelectMonth: (HijriMonthEntry) -> Unit,
    guides: List<HijriGuideTopic> = HijriMonthsData.guideTopics,
    months: List<HijriMonthEntry> = HijriMonthsData.months,
    modifier: Modifier = Modifier
) {

    val filteredGuides = remember(guides, searchQuery) {
        if (searchQuery.isBlank()) guides
        else guides.filter {
            it.titleAr.contains(searchQuery, ignoreCase = true) ||
                it.badgeAr.contains(searchQuery, ignoreCase = true) ||
                it.bodyAr.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredMonths = remember(months, searchQuery) {
        if (searchQuery.isBlank()) months
        else months.filter { m ->
            m.nameAr.contains(searchQuery, ignoreCase = true) ||
                m.subtitleAr.contains(searchQuery, ignoreCase = true) ||
                m.definitionAndEtymologyAr.contains(searchQuery, ignoreCase = true) ||
                m.conditionsAndRulingsAr.contains(searchQuery, ignoreCase = true) ||
                m.virtuesAndBenefitsAr.contains(searchQuery, ignoreCase = true) ||
                m.quranAndHadithEvidenceAr.contains(searchQuery, ignoreCase = true) ||
                m.historicalEventsAr.contains(searchQuery, ignoreCase = true) ||
                (m.isSacredMonth && (searchQuery.contains("حرام") || searchQuery.contains("الحرم")))
        }
    }

    if (filteredGuides.isEmpty() && filteredMonths.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "لا توجد نتائج مطابقة في الأشهر الهجرية",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
            .testTag("hijri_months_list"),
        contentPadding = PaddingValues(top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "hijri_sacred_banner") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0E2920)),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = GoldAccent.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "الأشهر الحرم الأربعة",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = DigitFormatter.format(
                            "﴿إِنَّ عِدَّةَ الشُّهُورِ عِندَ اللَّهِ اثْنَا عَشَرَ شَهْرًا فِي كِتَابِ اللَّهِ يَوْمَ خَلَقَ السَّمَاوَاتِ وَالْأَرْضَ مِنْهَا أَرْبَعَةٌ حُرُمٌ﴾ — ذو القعدة، ذو الحجة، المحرم، ورجب الفرد.",
                            digitType
                        ),
                        fontFamily = fontFamily,
                        fontSize = (12.5f + fontSizeDelta * 0.65f).coerceIn(11f, 22f).sp,
                        lineHeight = (20 + fontSizeDelta).coerceIn(18, 32).sp,
                        color = Color.White.copy(alpha = 0.94f),
                        textAlign = TextAlign.End
                    )
                }
            }
        }

        if (filteredGuides.isNotEmpty()) {
            item(key = "hijri_guides_header") {
                HijriSectionDividerHeader(
                    titleAr = "القواعد الكلية: التعريف، الشروط، الأحكام، والفوائد",
                    countLabelAr = DigitFormatter.format("${filteredGuides.size} محاور", digitType)
                )
            }

            itemsIndexed(filteredGuides, key = { _, g -> g.id }) { _, guide ->
                val isPlayingThis = isAudioPlaying && activePlayingItemId == "hijri_guide_${guide.id}"
                HijriGuideTopicCard(
                    guide = guide,
                    fontFamily = fontFamily,
                    fontSizeDelta = fontSizeDelta,
                    isHighlighted = isPlayingThis,
                    onClick = { onSelectGuide(guide) }
                )
            }
        }

        if (filteredMonths.isNotEmpty()) {
            item(key = "hijri_months_header") {
                HijriSectionDividerHeader(
                    titleAr = "الأشهر الهجرية الإثنا عشر بالتفصيل",
                    countLabelAr = DigitFormatter.format("${filteredMonths.size} شهراً", digitType)
                )
            }

            itemsIndexed(filteredMonths, key = { _, m -> m.id }) { _, month ->
                val isPlayingThis = isAudioPlaying && activePlayingItemId == "hijri_month_${month.id}"
                HijriMonthCard(
                    month = month,
                    digitType = digitType,
                    fontFamily = fontFamily,
                    fontSizeDelta = fontSizeDelta,
                    isHighlighted = isPlayingThis,
                    onClick = { onSelectMonth(month) }
                )
            }
        }
    }
}

@Composable
private fun HijriSectionDividerHeader(
    titleAr: String,
    countLabelAr: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = EmeraldLight.copy(alpha = 0.14f),
            border = BorderStroke(0.8.dp, EmeraldLight.copy(alpha = 0.4f))
        ) {
            Text(
                text = countLabelAr,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = EmeraldLight,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        Text(
            text = titleAr,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = GoldAccent,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun HijriGuideTopicCard(
    guide: HijriGuideTopic,
    fontFamily: FontFamily,
    fontSizeDelta: Int,
    isHighlighted: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isHighlighted) Color(0xFF12362B) else Color(0xFF171A19)
        ),
        border = BorderStroke(
            width = if (isHighlighted) 1.5.dp else 1.dp,
            color = if (isHighlighted) GoldAccent else EmeraldLight.copy(alpha = 0.32f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hijri_guide_card_${guide.id}")
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 72.dp)
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(EmeraldLight.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "فتح ${guide.titleAr}",
                        tint = EmeraldLight,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = GoldAccent.copy(alpha = 0.16f),
                        border = BorderStroke(0.6.dp, GoldAccent.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = guide.badgeAr,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = guide.titleAr,
                        fontFamily = fontFamily,
                        fontSize = (14.5f + fontSizeDelta * 0.5f).coerceIn(13f, 22f).sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.End
                    )
                    Text(
                        text = guide.bodyAr,
                        fontFamily = fontFamily,
                        fontSize = (12f + fontSizeDelta * 0.4f).coerceIn(11f, 18f).sp,
                        color = Color.White.copy(alpha = 0.75f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

@Composable
private fun HijriMonthCard(
    month: HijriMonthEntry,
    digitType: String,
    fontFamily: FontFamily,
    fontSizeDelta: Int,
    isHighlighted: Boolean,
    onClick: () -> Unit
) {
    val accentColor = if (month.isSacredMonth) GoldAccent else ScreenshotRowAccentBlue
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isHighlighted) Color(0xFF142A24) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isHighlighted) 1.6.dp else 1.dp,
            color = if (isHighlighted) GoldAccent else accentColor.copy(alpha = 0.35f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hijri_month_card_${month.id}")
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
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "فتح تفاصيل شهر ${month.nameAr}",
                        tint = accentColor,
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
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (month.isSacredMonth) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = GoldAccent.copy(alpha = 0.18f),
                                border = BorderStroke(0.7.dp, GoldAccent.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "شهر حرام",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldAccent,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = DigitFormatter.format(month.nameAr, digitType),
                            fontFamily = fontFamily,
                            fontSize = (16f + fontSizeDelta * 0.5f).coerceIn(14f, 24f).sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.End
                        )
                    }

                    Text(
                        text = DigitFormatter.format(month.subtitleAr, digitType),
                        fontFamily = fontFamily,
                        fontSize = (12f + fontSizeDelta * 0.4f).coerceIn(11f, 19f).sp,
                        color = accentColor,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End
                    )

                    Text(
                        text = DigitFormatter.format(month.definitionAndEtymologyAr, digitType),
                        fontFamily = fontFamily,
                        fontSize = (11.5f + fontSizeDelta * 0.35f).coerceIn(10.5f, 18f).sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                        .background(accentColor.copy(alpha = 0.14f))
                        .border(1.dp, accentColor.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = DigitFormatter.format(month.orderNumber, digitType),
                        color = accentColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .fillMaxHeight()
                        .background(
                            Brush.verticalGradient(
                                if (month.isSacredMonth) listOf(GoldAccent, EmeraldLight)
                                else listOf(ScreenshotRowAccentBlue, EmeraldLight)
                            )
                        )
                )
            }
        }
    }
}

@Composable
fun HijriGuideDetailReaderView(
    guide: HijriGuideTopic,
    index: Int,
    allGuides: List<HijriGuideTopic>,
    digitType: String,
    fontFamily: FontFamily,
    fontSizeDelta: Int,
    isPlaying: Boolean,
    onIncreaseFont: () -> Unit,
    onDecreaseFont: () -> Unit,
    onPrevious: (() -> Unit)?,
    onNext: (() -> Unit)?,
    onBackToList: () -> Unit,
    onLaunchQueue: (List<ReaderPlayableItem>, Int) -> Unit,
    onSpeakText: (String) -> Unit,
    appPreferences: AppPreferences?,
    readerController: BackgroundReaderController?
) {
    val queue = remember(allGuides) { allGuides.toHijriGuideReaderItems() }
    val sharePayload = remember(guide) { "${guide.titleAr}\n\n${guide.bodyAr}" }

    FullScreenArticleModalReader(
        titleAr = guide.titleAr,
        subtitleAr = DigitFormatter.format("المحور ${index + 1} من ${allGuides.size}", digitType),
        badgeAr = guide.badgeAr,
        bodyAr = guide.bodyAr,
        sections = emptyList(),
        sharePayload = sharePayload,
        digitType = digitType,
        fontFamily = fontFamily,
        fontSizeDelta = fontSizeDelta,
        isPlaying = isPlaying,
        onPlayPause = {
            if (readerController != null) {
                if (isPlaying) readerController.pause()
                else readerController.openQueue(queue, index, autoPlay = true)
            } else {
                onSpeakText(sharePayload)
            }
        },
        onIncreaseFont = onIncreaseFont,
        onDecreaseFont = onDecreaseFont,
        onPrevious = onPrevious,
        onNext = onNext,
        previousLabel = "المحور السابق",
        nextLabel = "المحور التالي",
        onLaunchAudioPlayer = null,
        onBack = onBackToList,
        testTagPrefix = "hijri_guide"
    )
}

@Composable
fun HijriMonthDetailReaderView(
    month: HijriMonthEntry,
    index: Int,
    allMonths: List<HijriMonthEntry>,
    digitType: String,
    fontFamily: FontFamily,
    fontSizeDelta: Int,
    isPlaying: Boolean,
    onIncreaseFont: () -> Unit,
    onDecreaseFont: () -> Unit,
    onPrevious: (() -> Unit)?,
    onNext: (() -> Unit)?,
    onBackToList: () -> Unit,
    onLaunchQueue: (List<ReaderPlayableItem>, Int) -> Unit,
    onSpeakText: (String) -> Unit,
    appPreferences: AppPreferences?,
    readerController: BackgroundReaderController?
) {
    val queue = remember(allMonths) { allMonths.toHijriMonthReaderItems() }
    val sections = remember(month) {
        buildList {
            if (month.conditionsAndRulingsAr.isNotBlank()) {
                add(
                    ArticleDetailSection(
                        headingAr = "الشروط والضوابط والأحكام الفقهية",
                        bodyAr = month.conditionsAndRulingsAr.trim()
                    )
                )
            }
            if (month.virtuesAndBenefitsAr.isNotBlank()) {
                add(
                    ArticleDetailSection(
                        headingAr = "الفضائل والفوائد الإيمانية",
                        bodyAr = month.virtuesAndBenefitsAr.trim(),
                        highlightAccent = true
                    )
                )
            }
            if (month.quranAndHadithEvidenceAr.isNotBlank()) {
                add(
                    ArticleDetailSection(
                        headingAr = "الأدلة من القرآن الكريم والسنة النبوية",
                        bodyAr = month.quranAndHadithEvidenceAr.trim(),
                        highlightAccent = true
                    )
                )
            }
            if (month.historicalEventsAr.isNotBlank()) {
                add(
                    ArticleDetailSection(
                        headingAr = "أبرز الأحداث والوقائع التاريخية",
                        bodyAr = month.historicalEventsAr.trim()
                    )
                )
            }
        }
    }
    val sharePayload = remember(queue, index, month) {
        queue.getOrNull(index)?.sharePayload ?: "${month.nameAr}\n\n${month.definitionAndEtymologyAr}"
    }
    val badge = if (month.isSacredMonth) {
        DigitFormatter.format("الشهر ${month.orderNumber} • شهر حرام", digitType)
    } else {
        DigitFormatter.format("الشهر ${month.orderNumber} من 12", digitType)
    }

    FullScreenArticleModalReader(
        titleAr = DigitFormatter.format(month.nameAr, digitType),
        subtitleAr = DigitFormatter.format(month.subtitleAr, digitType),
        badgeAr = badge,
        bodyAr = month.definitionAndEtymologyAr,
        sections = sections,
        sharePayload = sharePayload,
        digitType = digitType,
        fontFamily = fontFamily,
        fontSizeDelta = fontSizeDelta,
        isPlaying = isPlaying,
        onPlayPause = {
            if (readerController != null) {
                if (isPlaying) readerController.pause()
                else readerController.openQueue(queue, index, autoPlay = true)
            } else {
                onSpeakText(sharePayload)
            }
        },
        onIncreaseFont = onIncreaseFont,
        onDecreaseFont = onDecreaseFont,
        onPrevious = onPrevious,
        onNext = onNext,
        previousLabel = "الشهر السابق",
        nextLabel = "الشهر التالي",
        onLaunchAudioPlayer = null,
        onBack = onBackToList,
        testTagPrefix = "hijri_month"
    )
}
