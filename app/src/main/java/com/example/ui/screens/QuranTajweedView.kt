package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.*
import com.example.data.services.DigitFormatter
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

private const val TAJWEED_DEFAULT_FONT_SP = 15
private const val TAJWEED_MIN_FONT_SP = 12
private const val TAJWEED_MAX_FONT_SP = 28

@Composable
fun QuranTajweedView(
    digitType: String = "western",
    savedFontSize: Int = TAJWEED_DEFAULT_FONT_SP,
    onUpdateFontSize: (Int) -> Unit = {},
    onSpeakText: (String) -> Unit = {},
    onStopSpeaking: () -> Unit = {},
    isSpeaking: Boolean = false,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: الأحكام، 1: العلامات، 2: المعلومات، 3: الاختبارات
    var searchQuery by remember { mutableStateOf("") }
    var selectedRuleCategory by remember { mutableStateOf<TajweedRuleCategory?>(null) }
    var selectedMarkCategory by remember { mutableStateOf<TajweedMarkCategory?>(null) }
    var expandedRuleId by remember { mutableStateOf<String?>(TajweedData.rules.firstOrNull()?.id) }
    var fontSizeSp by remember(savedFontSize) {
        mutableIntStateOf(savedFontSize.coerceIn(TAJWEED_MIN_FONT_SP, TAJWEED_MAX_FONT_SP))
    }
    val fontScale = fontSizeSp / TAJWEED_DEFAULT_FONT_SP.toFloat()

    fun updateFont(next: Int) {
        val clamped = next.coerceIn(TAJWEED_MIN_FONT_SP, TAJWEED_MAX_FONT_SP)
        fontSizeSp = clamped
        onUpdateFontSize(clamped)
    }

    val filteredRules = remember(searchQuery, selectedRuleCategory) {
        TajweedData.rules.filter { rule ->
            val matchCat = selectedRuleCategory == null || rule.category == selectedRuleCategory
            val q = searchQuery.trim()
            val matchQuery = q.isEmpty() ||
                rule.titleAr.contains(q, ignoreCase = true) ||
                rule.lettersAr.contains(q, ignoreCase = true) ||
                rule.definitionAr.contains(q, ignoreCase = true) ||
                rule.conditions.any { it.contains(q, ignoreCase = true) } ||
                rule.examples.any { it.textAr.contains(q, ignoreCase = true) }
            matchCat && matchQuery
        }
    }

    val filteredMarks = remember(searchQuery, selectedMarkCategory) {
        TajweedData.marks.filter { mark ->
            val matchCat = selectedMarkCategory == null || mark.category == selectedMarkCategory
            val q = searchQuery.trim()
            val matchQuery = q.isEmpty() ||
                mark.titleAr.contains(q, ignoreCase = true) ||
                mark.symbol.contains(q, ignoreCase = true) ||
                mark.rulingBadgeAr.contains(q, ignoreCase = true) ||
                mark.meaningAr.contains(q, ignoreCase = true)
            matchCat && matchQuery
        }
    }

    val filteredTopics = remember(searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) TajweedData.infoTopics
        else TajweedData.infoTopics.filter { topic ->
            topic.titleAr.contains(q, ignoreCase = true) ||
                topic.summaryAr.contains(q, ignoreCase = true) ||
                topic.badgeAr.contains(q, ignoreCase = true) ||
                topic.points.any { it.contains(q, ignoreCase = true) }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .testTag("quran_tajweed_screen")
        ) {
            // Header with Font Zoom In/Out Controls
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (isSpeaking) onStopSpeaking()
                                onBack()
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("tajweed_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "رجوع",
                                tint = GoldAccent
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تعلم التجويد",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = DigitFormatter.format(
                                    "${TajweedData.rules.size} حكماً • ${TajweedData.marks.size} علامة • ${TajweedData.quizQuestions.size} سؤالاً",
                                    digitType
                                ),
                                fontSize = 10.5.sp,
                                color = EmeraldLight,
                                maxLines = 1
                            )
                        }

                        // Compact Font Zoom Controls (A- / Size / A+) with 48dp touch targets
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.45f)),
                            modifier = Modifier.testTag("tajweed_font_zoom_bar")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { updateFont(fontSizeSp - 2) },
                                    enabled = fontSizeSp > TAJWEED_MIN_FONT_SP,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("tajweed_font_zoom_out")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.TextDecrease,
                                        contentDescription = "تصغير الخط",
                                        tint = if (fontSizeSp > TAJWEED_MIN_FONT_SP) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = DigitFormatter.format("$fontSizeSp", digitType),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .clickable { updateFont(TAJWEED_DEFAULT_FONT_SP) }
                                        .padding(horizontal = 2.dp)
                                        .testTag("tajweed_font_size_label")
                                )
                                IconButton(
                                    onClick = { updateFont(fontSizeSp + 2) },
                                    enabled = fontSizeSp < TAJWEED_MAX_FONT_SP,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("tajweed_font_zoom_in")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.TextIncrease,
                                        contentDescription = "تكبير الخط",
                                        tint = if (fontSizeSp < TAJWEED_MAX_FONT_SP) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        if (isSpeaking) {
                            IconButton(
                                onClick = onStopSpeaking,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.StopCircle,
                                    contentDescription = "إيقاف القراءة",
                                    tint = GoldAccent
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        contentColor = GoldAccent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                    ) {
                        listOf("الأحكام", "العلامات", "المعلومات", "الاختبارات").forEachIndexed { idx, label ->
                            Tab(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                modifier = Modifier.testTag("tajweed_tab_$idx"),
                                text = {
                                    Text(
                                        text = label,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // Search bar on tabs 0, 1, 2
            if (selectedTab != 3) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = when (selectedTab) {
                                0 -> "ابحث في الأحكام، الشروط، الحروف أو الأمثلة..."
                                1 -> "ابحث عن علامة وقف أو ضبط..."
                                else -> "ابحث في معلومات وأصول التجويد..."
                            },
                            fontSize = (12.5f * fontScale).coerceAtMost(17f).sp
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = "بحث", tint = EmeraldLight)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "مسح")
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("tajweed_search_input")
                )
            }

            when (selectedTab) {
                0 -> TajweedRulesTab(
                    rules = filteredRules,
                    selectedCategory = selectedRuleCategory,
                    expandedRuleId = expandedRuleId,
                    fontScale = fontScale,
                    onSelectCategory = { selectedRuleCategory = it },
                    onToggleExpand = { id -> expandedRuleId = if (expandedRuleId == id) null else id },
                    onSpeak = onSpeakText
                )

                1 -> TajweedMarksTab(
                    marks = filteredMarks,
                    selectedCategory = selectedMarkCategory,
                    fontScale = fontScale,
                    onSelectCategory = { selectedMarkCategory = it },
                    onSpeak = onSpeakText
                )

                2 -> TajweedInfoTab(
                    topics = filteredTopics,
                    fontScale = fontScale,
                    onSpeak = onSpeakText
                )

                3 -> TajweedQuizTab(
                    digitType = digitType,
                    fontScale = fontScale
                )
            }
        }
    }
}

@Composable
private fun TajweedRulesTab(
    rules: List<TajweedRule>,
    selectedCategory: TajweedRuleCategory?,
    expandedRuleId: String?,
    fontScale: Float,
    onSelectCategory: (TajweedRuleCategory?) -> Unit,
    onToggleExpand: (String) -> Unit,
    onSpeak: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { onSelectCategory(null) },
                    label = { Text("الكل", fontSize = 11.5.sp) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
            }
            items(TajweedRuleCategory.entries) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { onSelectCategory(if (selectedCategory == category) null else category) },
                    label = { Text(category.labelAr, fontSize = 11.5.sp) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
            }
        }

        if (rules.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "لا توجد أحكام مطابقة للبحث",
                    fontSize = (14f * fontScale).sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(rules, key = { it.id }) { rule ->
                    TajweedRuleCard(
                        rule = rule,
                        expanded = expandedRuleId == rule.id,
                        fontScale = fontScale,
                        onToggle = { onToggleExpand(rule.id) },
                        onSpeak = {
                            val condSpeech = if (rule.conditions.isNotEmpty()) {
                                " الشروط: ${rule.conditions.joinToString(". ")}."
                            } else ""
                            onSpeak("${rule.titleAr}. الحكم: ${rule.rulingAr}. الحروف: ${rule.lettersAr}. ${rule.definitionAr}.$condSpeech كيفية النطق: ${rule.howToPronounceAr}")
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TajweedRuleCard(
    rule: TajweedRule,
    expanded: Boolean,
    fontScale: Float,
    onToggle: () -> Unit,
    onSpeak: () -> Unit
) {
    val accent = Color(rule.accentHex)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tajweed_rule_${rule.id}")
            .clickable { onToggle() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(if (expanded) 1.4.dp else 0.9.dp, accent.copy(alpha = if (expanded) 0.7f else 0.3f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(accent)
                        )
                        Text(
                            text = rule.titleAr,
                            fontSize = (15f * fontScale).sp,
                            lineHeight = (22f * fontScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = rule.category.labelAr,
                            fontSize = (11f * fontScale).coerceAtMost(16f).sp,
                            color = accent,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (rule.rulingAr.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = GoldAccent.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "الحكم: ${rule.rulingAr}",
                                    fontSize = (10f * fontScale).coerceAtMost(14f).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldAccent,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "طي" else "توسيع",
                    tint = accent
                )
            }

            // Key badges: letters + duration
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.14f),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(
                        text = "الحروف: ${rule.lettersAr}",
                        fontSize = (10.5f * fontScale).coerceAtMost(15f).sp,
                        lineHeight = (16f * fontScale).coerceAtMost(22f).sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = rule.durationAr,
                        fontSize = (10.5f * fontScale).coerceAtMost(15f).sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = accent.copy(alpha = 0.2f))

                    Text(
                        text = "التعريف:",
                        fontSize = (12f * fontScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )
                    Text(
                        text = rule.definitionAr,
                        fontSize = (13f * fontScale).sp,
                        lineHeight = (22f * fontScale).sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (rule.conditions.isNotEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "الشروط والضوابط:",
                                    fontSize = (12f * fontScale).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldLight
                                )
                                rule.conditions.forEach { cond ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            text = "✓",
                                            fontSize = (12f * fontScale).sp,
                                            color = EmeraldLight,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = cond,
                                            fontSize = (12.5f * fontScale).sp,
                                            lineHeight = (20f * fontScale).sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        text = "كيفية النطق والأداء:",
                        fontSize = (12f * fontScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldLight
                    )
                    Text(
                        text = rule.howToPronounceAr,
                        fontSize = (13f * fontScale).sp,
                        lineHeight = (22f * fontScale).sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f)
                    )

                    Text(
                        text = "أمثلة قرآنية:",
                        fontSize = (12f * fontScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    rule.examples.forEach { ex ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = BorderStroke(0.6.dp, accent.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ex.textAr,
                                        fontSize = (16f * fontScale).sp,
                                        lineHeight = (26f * fontScale).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccent
                                    )
                                    if (ex.noteAr.isNotBlank()) {
                                        Text(
                                            text = ex.noteAr,
                                            fontSize = (11f * fontScale).sp,
                                            lineHeight = (17f * fontScale).sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    text = ex.surahRefAr,
                                    fontSize = (10.5f * fontScale).coerceAtMost(15f).sp,
                                    color = EmeraldLight,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        OutlinedButton(
                            onClick = onSpeak,
                            modifier = Modifier.minimumInteractiveComponentSize(),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, accent)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VolumeUp,
                                contentDescription = "استماع للشرح",
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("استماع للشرح", fontSize = 11.5.sp, color = accent)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TajweedMarksTab(
    marks: List<TajweedMark>,
    selectedCategory: TajweedMarkCategory?,
    fontScale: Float,
    onSelectCategory: (TajweedMarkCategory?) -> Unit,
    onSpeak: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { onSelectCategory(null) },
                    label = { Text("جميع العلامات", fontSize = 11.5.sp) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
            }
            items(TajweedMarkCategory.entries) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { onSelectCategory(if (selectedCategory == category) null else category) },
                    label = { Text(category.labelAr, fontSize = 11.5.sp) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
            }
        }

        if (marks.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "لا توجد علامات مطابقة للبحث",
                    fontSize = (14f * fontScale).sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(marks, key = { it.id }) { mark ->
                    TajweedMarkCard(
                        mark = mark,
                        fontScale = fontScale,
                        onSpeak = {
                            onSpeak("${mark.titleAr}. ${mark.rulingBadgeAr}. ${mark.meaningAr}. ${mark.actionTipAr}")
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TajweedMarkCard(
    mark: TajweedMark,
    fontScale: Float,
    onSpeak: () -> Unit
) {
    val accent = Color(mark.accentHex)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tajweed_mark_${mark.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.9.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accent.copy(alpha = 0.16f),
                    border = BorderStroke(1.2.dp, accent.copy(alpha = 0.6f)),
                    modifier = Modifier.size(58.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = mark.symbol,
                            fontSize = if (mark.symbol.length <= 2) 24.sp else 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = accent,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = mark.titleAr,
                        fontSize = (14.5f * fontScale).sp,
                        lineHeight = (21f * fontScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = accent.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = mark.rulingBadgeAr,
                                fontSize = (10f * fontScale).coerceAtMost(14f).sp,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = mark.category.labelAr,
                                fontSize = (10f * fontScale).coerceAtMost(14f).sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onSpeak,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Filled.VolumeUp,
                        contentDescription = "استماع لمعنى العلامة",
                        tint = accent,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Text(
                text = mark.meaningAr,
                fontSize = (12.5f * fontScale).sp,
                lineHeight = (21f * fontScale).sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f)
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = mark.quranicExampleAr,
                        fontSize = (14.5f * fontScale).sp,
                        lineHeight = (24f * fontScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )
                    Text(
                        text = "${mark.surahRefAr} • ${mark.actionTipAr}",
                        fontSize = (11f * fontScale).sp,
                        lineHeight = (18f * fontScale).sp,
                        color = EmeraldLight
                    )
                }
            }
        }
    }
}

@Composable
private fun TajweedInfoTab(
    topics: List<TajweedInfoTopic>,
    fontScale: Float,
    onSpeak: (String) -> Unit
) {
    if (topics.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                "لا توجد معلومات مطابقة للبحث",
                fontSize = (14f * fontScale).sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(topics, key = { it.id }) { topic ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tajweed_info_${topic.id}"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, EmeraldLight.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = EmeraldLight.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = topic.badgeAr,
                                    fontSize = (10f * fontScale).coerceAtMost(14f).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldLight,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = topic.titleAr,
                                fontSize = (14.5f * fontScale).sp,
                                lineHeight = (22f * fontScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = { onSpeak("${topic.titleAr}. ${topic.summaryAr}. ${topic.points.joinToString(". ")}") },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Filled.VolumeUp, contentDescription = "استماع", tint = EmeraldLight)
                        }
                    }

                    Text(
                        text = topic.summaryAr,
                        fontSize = (12.5f * fontScale).sp,
                        lineHeight = (21f * fontScale).sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    topic.points.forEach { pt ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                "•",
                                fontSize = (13f * fontScale).sp,
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = pt,
                                fontSize = (12.5f * fontScale).sp,
                                lineHeight = (21f * fontScale).sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TajweedQuizTab(
    digitType: String,
    fontScale: Float
) {
    var selectedCategory by remember { mutableStateOf(TajweedQuizCategory.ALL) }
    val questions = remember(selectedCategory) {
        if (selectedCategory == TajweedQuizCategory.ALL) TajweedData.quizQuestions
        else TajweedData.quizQuestions.filter { it.category == selectedCategory }
    }
    var quizIndex by remember(selectedCategory) { mutableIntStateOf(0) }
    var selectedAnswer by remember(selectedCategory) { mutableStateOf<Int?>(null) }
    var score by remember(selectedCategory) { mutableIntStateOf(0) }
    var quizFinished by remember(selectedCategory) { mutableStateOf(false) }

    val currentQuestion = questions.getOrNull(quizIndex)

    Column(modifier = Modifier.fillMaxSize()) {
        // Quiz Category Filter Chips
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(TajweedQuizCategory.entries) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.labelAr, fontSize = 11.5.sp) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("tajweed_quiz_cat_${cat.name.lowercase()}")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tajweed_quiz_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "اختبر نفسك في التجويد",
                                fontSize = (15.5f * fontScale).sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = GoldAccent
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = EmeraldLight.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = DigitFormatter.format("النتيجة: $score/${questions.size}", digitType),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldLight,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        if (questions.isNotEmpty() && !quizFinished) {
                            val progress = ((quizIndex + if (selectedAnswer != null) 1 else 0).toFloat() / questions.size).coerceIn(0f, 1f)
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = EmeraldLight,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }

                        if (quizFinished || currentQuestion == null) {
                            val pct = if (questions.isNotEmpty()) (score * 100) / questions.size else 0
                            val feedback = when {
                                pct >= 90 -> "ما شاء الله! إتقان ممتاز لأحكام التجويد"
                                pct >= 70 -> "أحسنت! مستوى جيد جداً مع مراجعة بسيطة"
                                else -> "بداية موفقة! راجع الأحكام والشروط وأعد المحاولة"
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (pct >= 70) Icons.Filled.EmojiEvents else Icons.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = DigitFormatter.format("نتيجتك: $score من ${questions.size} ($pct%)", digitType),
                                    fontSize = (17f * fontScale).sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EmeraldLight
                                )
                                Text(
                                    text = feedback,
                                    fontSize = (13f * fontScale).sp,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = {
                                        quizIndex = 0
                                        selectedAnswer = null
                                        score = 0
                                        quizFinished = false
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("tajweed_quiz_restart_btn")
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("إعادة الاختبار")
                                }
                            }
                        } else {
                            Text(
                                text = DigitFormatter.format("سؤال ${quizIndex + 1} من ${questions.size}: ${currentQuestion.questionAr}", digitType),
                                fontSize = (14f * fontScale).sp,
                                lineHeight = (23f * fontScale).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            currentQuestion.options.forEachIndexed { idx, opt ->
                                val isChosen = selectedAnswer == idx
                                val isCorrect = idx == currentQuestion.correctIndex
                                val borderColor = when {
                                    selectedAnswer == null -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                    isCorrect -> EmeraldLight
                                    isChosen && !isCorrect -> Color(0xFFEF4444)
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                }
                                val bgColor = when {
                                    selectedAnswer == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    isCorrect -> EmeraldLight.copy(alpha = 0.16f)
                                    isChosen && !isCorrect -> Color(0xFFEF4444).copy(alpha = 0.14f)
                                    else -> Color.Transparent
                                }

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .clickable(enabled = selectedAnswer == null) {
                                            selectedAnswer = idx
                                            if (idx == currentQuestion.correctIndex) score++
                                        }
                                        .testTag("tajweed_quiz_opt_$idx"),
                                    shape = RoundedCornerShape(10.dp),
                                    color = bgColor,
                                    border = BorderStroke(1.dp, borderColor)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = opt,
                                            fontSize = (13f * fontScale).sp,
                                            lineHeight = (20f * fontScale).sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (selectedAnswer != null && (isCorrect || isChosen)) {
                                            Icon(
                                                imageVector = if (isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                                                contentDescription = if (isCorrect) "إجابة صحيحة" else "إجابة خاطئة",
                                                tint = if (isCorrect) EmeraldLight else Color(0xFFEF4444),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            if (selectedAnswer != null) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = EmeraldLight.copy(alpha = 0.1f),
                                    border = BorderStroke(0.8.dp, EmeraldLight.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = currentQuestion.explanationAr,
                                        fontSize = (12f * fontScale).sp,
                                        lineHeight = (20f * fontScale).sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Button(
                                        onClick = {
                                            if (quizIndex + 1 < questions.size) {
                                                quizIndex++
                                                selectedAnswer = null
                                            } else {
                                                quizFinished = true
                                            }
                                        },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("tajweed_quiz_next_btn")
                                    ) {
                                        Text(if (quizIndex + 1 < questions.size) "السؤال التالي" else "عرض النتيجة")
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
