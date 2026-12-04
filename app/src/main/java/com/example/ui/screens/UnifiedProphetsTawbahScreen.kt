package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppPreferences
import com.example.data.local.IslamicStoryEntry
import com.example.data.local.ProphetMiraclesData
import com.example.data.local.QuranStoriesData
import com.example.data.local.SahabaStoriesData
import com.example.data.models.ProphetStory
import com.example.data.models.ReaderPlayableItem
import com.example.data.models.TawbahStory
import com.example.data.models.toProphetReaderItems
import com.example.data.models.toStoryReaderItems
import com.example.data.services.BackgroundReaderController
import com.example.data.services.DigitFormatter
import com.example.ui.components.UnifiedContentReaderScreen
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

@Composable
fun UnifiedProphetsTawbahScreen(
    prophets: List<ProphetStory>,
    tawbahStories: List<TawbahStory>,
    sahabaStories: List<IslamicStoryEntry> = SahabaStoriesData.sahabaStories,
    quranStories: List<IslamicStoryEntry> = QuranStoriesData.quranStories,
    initialTab: Int = 0,
    digitType: String = "western",
    onBack: () -> Unit,
    onOpenDrawer: () -> Unit = {},
    onOpenCreatorStudio: () -> Unit = {},
    onSpeakText: (String) -> Unit = {},
    onStopSpeaking: () -> Unit = {},
    onAddProphetStory: ((String, String, String, String, String, String) -> Unit)? = null,
    onDeleteProphetStory: ((String) -> Unit)? = null,
    onAddTawbahStory: ((String, String, String, String, String) -> Unit)? = null,
    onDeleteTawbahStory: ((String) -> Unit)? = null,
    appPreferences: AppPreferences? = null,
    readerController: BackgroundReaderController? = null,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab.coerceIn(0, 3)) }
    var prophetsSubMode by remember { mutableStateOf(0) } // 0 = القصص, 1 = كل المعجزات
    var searchQuery by remember { mutableStateOf("") }
    var selectedProphet by remember { mutableStateOf<ProphetStory?>(null) }
    var selectedStory by remember { mutableStateOf<IslamicStoryEntry?>(null) }
    var selectedStoryTab by remember { mutableStateOf(2) } // 1 = التوبة, 2 = الصحابة, 3 = القرآن
    var directPlayerQueue by remember { mutableStateOf<List<ReaderPlayableItem>?>(null) }

    if (directPlayerQueue != null && appPreferences != null && readerController != null) {
        UnifiedContentReaderScreen(
            items = directPlayerQueue!!,
            initialIndex = 0,
            digitType = digitType,
            appPreferences = appPreferences,
            readerController = readerController,
            onBack = { directPlayerQueue = null },
            modifier = modifier
        )
        return
    }

    BackHandler {
        when {
            selectedProphet != null -> {
                onStopSpeaking()
                selectedProphet = null
            }
            selectedStory != null -> {
                onStopSpeaking()
                selectedStory = null
            }
            else -> onBack()
        }
    }

    val allMiracles = ProphetMiraclesData.allProphetMiracles

    val filteredProphets = remember(prophets, searchQuery) {
        if (searchQuery.isBlank()) prophets
        else prophets.filter {
            val miraclesText = ProphetMiraclesData.getMiraclesForProphet(it.id)
                ?.miraclesList?.joinToString(" ") ?: it.miraclesAr
            it.nameAr.contains(searchQuery, ignoreCase = true) ||
                it.titleAr.contains(searchQuery, ignoreCase = true) ||
                it.summaryAr.contains(searchQuery, ignoreCase = true) ||
                it.fullStoryAr.contains(searchQuery, ignoreCase = true) ||
                it.keyLessons.contains(searchQuery, ignoreCase = true) ||
                miraclesText.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredMiracles = remember(allMiracles, searchQuery) {
        if (searchQuery.isBlank()) allMiracles
        else allMiracles.filter { m ->
            m.prophetNameAr.contains(searchQuery, ignoreCase = true) ||
                m.titleAr.contains(searchQuery, ignoreCase = true) ||
                m.quranEvidenceAr.contains(searchQuery, ignoreCase = true) ||
                m.miraclesList.any { it.contains(searchQuery, ignoreCase = true) }
        }
    }

    val filteredTawbah = remember(tawbahStories, searchQuery) {
        if (searchQuery.isBlank()) tawbahStories
        else tawbahStories.filter {
            it.titleAr.contains(searchQuery, ignoreCase = true) ||
                it.personAr.contains(searchQuery, ignoreCase = true) ||
                it.detailsAr.contains(searchQuery, ignoreCase = true) ||
                it.moralLesson.contains(searchQuery, ignoreCase = true)
        }
    }

    val tawbahAsEntries = remember(filteredTawbah) {
        filteredTawbah.map { it.toIslamicStoryEntry() }
    }
    val allTawbahAsEntries = remember(tawbahStories) {
        tawbahStories.map { it.toIslamicStoryEntry() }
    }

    val filteredSahaba = remember(sahabaStories, searchQuery) {
        if (searchQuery.isBlank()) sahabaStories
        else sahabaStories.filter {
            it.titleAr.contains(searchQuery, ignoreCase = true) ||
                it.categoryTagAr.contains(searchQuery, ignoreCase = true) ||
                it.summaryAr.contains(searchQuery, ignoreCase = true) ||
                it.fullStoryAr.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredQuran = remember(quranStories, searchQuery) {
        if (searchQuery.isBlank()) quranStories
        else quranStories.filter {
            it.titleAr.contains(searchQuery, ignoreCase = true) ||
                it.categoryTagAr.contains(searchQuery, ignoreCase = true) ||
                it.summaryAr.contains(searchQuery, ignoreCase = true) ||
                it.fullStoryAr.contains(searchQuery, ignoreCase = true)
        }
    }

    if (selectedProphet != null) {
        val currentProphet = selectedProphet!!
        val activeList = filteredProphets.ifEmpty { prophets }
        val currentIdx = activeList.indexOfFirst { it.id == currentProphet.id }.coerceAtLeast(0)
        ProphetStoryReaderView(
            prophet = currentProphet,
            prophetIndex = currentIdx,
            totalCount = activeList.size,
            digitType = digitType,
            onSpeakText = onSpeakText,
            onStopSpeaking = onStopSpeaking,
            onPreviousProphet = if (currentIdx > 0) ({ selectedProphet = activeList[currentIdx - 1] }) else null,
            onNextProphet = if (currentIdx < activeList.lastIndex) ({ selectedProphet = activeList[currentIdx + 1] }) else null,
            onBackToList = { selectedProphet = null },
            allProphets = activeList,
            appPreferences = appPreferences,
            readerController = readerController,
            modifier = modifier
        )
        return
    }

    if (selectedStory != null) {
        val currentStory = selectedStory!!
        val activeList = when (selectedStoryTab) {
            1 -> tawbahAsEntries.ifEmpty { allTawbahAsEntries }
            2 -> filteredSahaba.ifEmpty { sahabaStories }
            else -> filteredQuran.ifEmpty { quranStories }
        }
        val sectionTitle = when (selectedStoryTab) {
            1 -> "قصص التوبة"
            2 -> "قصص الصحابة"
            else -> "قصص القرآن"
        }
        val currentIdx = activeList.indexOfFirst { it.id == currentStory.id }.coerceAtLeast(0)
        StoryReaderView(
            story = currentStory,
            sectionTitle = sectionTitle,
            storyIndex = currentIdx,
            totalCount = activeList.size,
            digitType = digitType,
            onSpeakText = onSpeakText,
            onStopSpeaking = onStopSpeaking,
            onPreviousStory = if (currentIdx > 0) ({ selectedStory = activeList[currentIdx - 1] }) else null,
            onNextStory = if (currentIdx < activeList.lastIndex) ({ selectedStory = activeList[currentIdx + 1] }) else null,
            onBackToList = { selectedStory = null },
            allStories = activeList,
            appPreferences = appPreferences,
            readerController = readerController,
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("unified_prophets_tawbah_screen")
    ) {
        // Redesigned Emerald-Gold Islamic Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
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
                            .testTag("stories_open_drawer_button")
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
                            .testTag("back_button")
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
                        val badgeLabel = when {
                            selectedTab == 0 && prophetsSubMode == 1 -> "دلائل النبوة والمعجزات"
                            selectedTab == 0 -> "سير أنبياء الله ورسله"
                            selectedTab == 1 -> "الرجوع والإنابة إلى الله"
                            selectedTab == 2 -> "سير الأصحاب الكرام"
                            else -> "قصص الذكر الحكيم"
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = GoldAccent.copy(alpha = 0.16f),
                            border = BorderStroke(0.6.dp, GoldAccent.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = badgeLabel,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        val headerTitle = when {
                            selectedTab == 0 && prophetsSubMode == 1 -> "معجزات الأنبياء"
                            selectedTab == 0 -> "قصص الأنبياء"
                            selectedTab == 1 -> "قصص التوبة"
                            selectedTab == 2 -> "قصص الصحابة"
                            else -> "قصص القرآن"
                        }
                        Text(
                            text = headerTitle,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = DigitFormatter.format(
                                "الأنبياء (${prophets.size}) • التوبة (${tawbahStories.size}) • الصحابة (${sahabaStories.size}) • القرآن (${quranStories.size})",
                                digitType
                            ),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 4-Tab Unified ScrollableTabRow
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 6.dp,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    contentColor = GoldAccent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.testTag("stories_tab_prophets"),
                        text = {
                            Text(
                                DigitFormatter.format("قصص الأنبياء (${filteredProphets.size})", digitType),
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        },
                        icon = { Icon(Icons.Filled.AutoStories, contentDescription = null, modifier = Modifier.size(17.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.testTag("stories_tab_tawbah"),
                        text = {
                            Text(
                                DigitFormatter.format("قصص التوبة (${filteredTawbah.size})", digitType),
                                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        },
                        icon = { Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(17.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        modifier = Modifier.testTag("stories_tab_sahaba"),
                        text = {
                            Text(
                                DigitFormatter.format("قصص الصحابة (${filteredSahaba.size})", digitType),
                                fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        },
                        icon = { Icon(Icons.Filled.Groups, contentDescription = null, modifier = Modifier.size(17.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        modifier = Modifier.testTag("stories_tab_quran"),
                        text = {
                            Text(
                                DigitFormatter.format("قصص القرآن (${filteredQuran.size})", digitType),
                                fontWeight = if (selectedTab == 3) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        },
                        icon = { Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(17.dp)) }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Search Field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            when (selectedTab) {
                                0 -> "ابحث عن نبي، معجزة، أو درس..."
                                1 -> "ابحث عن قصة توبة أو عبرة..."
                                2 -> "ابحث في قصص الصحابة رضي الله عنهم..."
                                else -> "ابحث في قصص القرآن الكريم..."
                            },
                            fontSize = 12.sp
                        )
                    },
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
                        .testTag("stories_search_field"),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )
            }
        }

        HorizontalDivider(color = GoldAccent.copy(alpha = 0.2f), thickness = 1.dp)

        if (appPreferences != null && readerController != null) {
            val activeItems = when (selectedTab) {
                0 -> filteredProphets.toProphetReaderItems()
                1 -> tawbahAsEntries.toStoryReaderItems("قصص التوبة")
                2 -> filteredSahaba.toStoryReaderItems("قصص الصحابة")
                else -> filteredQuran.toStoryReaderItems("قصص القرآن")
            }
            if (activeItems.isNotEmpty()) {
                Surface(
                    onClick = {
                        readerController.openQueue(activeItems, 0, autoPlay = true)
                        directPlayerQueue = activeItems
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFA05944),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .heightIn(min = 44.dp)
                        .testTag("stories_open_unified_player_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "تشغيل القسم في المشغل الصوتي بالخلفيات (حمد الدريهم)",
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Tab Content
        when (selectedTab) {
            0 -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = prophetsSubMode == 0,
                            onClick = { prophetsSubMode = 0 },
                            label = {
                                Text(
                                    DigitFormatter.format("قصص الأنبياء (${filteredProphets.size})", digitType),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Filled.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("prophets_mode_stories")
                        )
                        FilterChip(
                            selected = prophetsSubMode == 1,
                            onClick = { prophetsSubMode = 1 },
                            label = {
                                Text(
                                    DigitFormatter.format("كل معجزات الأنبياء (${filteredMiracles.size})", digitType),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("prophets_mode_miracles")
                        )
                    }

                    if (prophetsSubMode == 0) {
                        ProphetStoryButtonsList(
                            prophets = filteredProphets,
                            digitType = digitType,
                            onProphetClick = { selectedProphet = it }
                        )
                    } else {
                        ProphetMiraclesListView(
                            miracles = filteredMiracles,
                            digitType = digitType,
                            onSpeakText = onSpeakText,
                            onStopSpeaking = onStopSpeaking
                        )
                    }
                }
            }

            1 -> {
                TawbahStoryButtonsList(
                    tawbahStories = filteredTawbah,
                    digitType = digitType,
                    onStoryClick = { t ->
                        selectedStoryTab = 1
                        selectedStory = t.toIslamicStoryEntry()
                    }
                )
            }

            2 -> {
                StyledStoryCardsList(
                    stories = filteredSahaba,
                    tagPrefix = "sahaba_story_card",
                    accentColor = EmeraldLight,
                    digitType = digitType,
                    onStoryClick = { entry ->
                        selectedStoryTab = 2
                        selectedStory = entry
                    }
                )
            }

            else -> {
                StyledStoryCardsList(
                    stories = filteredQuran,
                    tagPrefix = "quran_story_card",
                    accentColor = GoldAccent,
                    digitType = digitType,
                    onStoryClick = { entry ->
                        selectedStoryTab = 3
                        selectedStory = entry
                    }
                )
            }
        }
    }
}

private fun TawbahStory.toIslamicStoryEntry(): IslamicStoryEntry {
    return IslamicStoryEntry(
        id = id,
        titleAr = titleAr,
        categoryTagAr = personAr.ifBlank { "قصة توبة" },
        summaryAr = moralLesson.ifBlank { "عبرة عظيمة في التوبة والإنابة إلى الله" },
        fullStoryAr = detailsAr,
        lessonsAr = moralLesson.ifBlank { "باب التوبة مفتوح دائماً لمن أخلص النية وصدق في الرجوع إلى الله." },
        sourceAr = sourceAr.ifBlank { "قصص التوبة والمواعظ" }
    )
}

@Composable
private fun ProphetStoryButtonsList(
    prophets: List<ProphetStory>,
    digitType: String,
    onProphetClick: (ProphetStory) -> Unit
) {
    if (prophets.isEmpty()) {
        EmptyStoriesPlaceholder()
        return
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        itemsIndexed(prophets, key = { _, p -> p.id }) { index, p ->
            val richMiraclesCount = remember(p.id, p.miraclesAr) {
                ProphetMiraclesData.getMiraclesForProphet(p.id)?.miraclesList?.size
                    ?: p.miraclesAr.split("،", "\n").count { it.isNotBlank() }
            }
            val badge = if (richMiraclesCount > 0) {
                DigitFormatter.format("${p.titleAr} • $richMiraclesCount معجزات", digitType)
            } else {
                p.titleAr
            }
            IslamicStoryButtonCard(
                orderNumber = index + 1,
                title = p.nameAr,
                badgeText = badge,
                subtitle = p.summaryAr,
                accentColor = GoldAccent,
                digitType = digitType,
                testTag = "prophet_story_card_${p.id}",
                onClick = { onProphetClick(p) }
            )
        }
    }
}

@Composable
private fun TawbahStoryButtonsList(
    tawbahStories: List<TawbahStory>,
    digitType: String,
    onStoryClick: (TawbahStory) -> Unit
) {
    if (tawbahStories.isEmpty()) {
        EmptyStoriesPlaceholder()
        return
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        itemsIndexed(tawbahStories, key = { _, t -> t.id }) { index, t ->
            IslamicStoryButtonCard(
                orderNumber = index + 1,
                title = t.titleAr,
                badgeText = t.personAr.ifBlank { "التوبة النصوح" },
                subtitle = t.moralLesson.ifBlank { t.detailsAr },
                accentColor = Color(0xFF34D399),
                digitType = digitType,
                testTag = "tawbah_story_card_${t.id}",
                onClick = { onStoryClick(t) }
            )
        }
    }
}

@Composable
private fun StyledStoryCardsList(
    stories: List<IslamicStoryEntry>,
    tagPrefix: String,
    accentColor: Color,
    digitType: String,
    onStoryClick: (IslamicStoryEntry) -> Unit
) {
    if (stories.isEmpty()) {
        EmptyStoriesPlaceholder()
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        itemsIndexed(stories, key = { _, s -> s.id }) { index, story ->
            IslamicStoryButtonCard(
                orderNumber = index + 1,
                title = story.titleAr,
                badgeText = story.categoryTagAr,
                subtitle = story.summaryAr,
                accentColor = accentColor,
                digitType = digitType,
                testTag = "${tagPrefix}_${story.id}",
                onClick = { onStoryClick(story) }
            )
        }
    }
}

@Composable
private fun IslamicStoryButtonCard(
    orderNumber: Int,
    title: String,
    badgeText: String,
    subtitle: String,
    accentColor: Color,
    digitType: String,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.34f)),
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
                    .defaultMinSize(minHeight = 76.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Open-Reader Circular Button
                Box(
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "فتح $title",
                        tint = accentColor,
                        modifier = Modifier.size(19.dp)
                    )
                }

                // Title, Category Badge, and Preview Subtitle
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (badgeText.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = accentColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = DigitFormatter.format(badgeText, digitType),
                                color = accentColor,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = DigitFormatter.format(title, digitType),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End,
                        lineHeight = 22.sp
                    )

                    if (subtitle.isNotBlank()) {
                        Text(
                            text = DigitFormatter.format(subtitle, digitType),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.5.sp,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Right Numbered Medallion
                Box(
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = DigitFormatter.format(orderNumber.toString().padStart(2, '0'), digitType),
                        color = accentColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                // Right Gradient Accent Strip
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .fillMaxHeight()
                        .background(
                            Brush.verticalGradient(listOf(accentColor, GoldAccent))
                        )
                )
            }
        }
    }
}

@Composable
private fun EmptyStoriesPlaceholder() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "لا توجد قصص مطابقة لنتيجة البحث",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
