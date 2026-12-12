package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppPreferences
import com.example.data.local.IslamicStoryEntry
import com.example.data.local.ProphetMiraclesData
import com.example.data.local.QuranStoriesData
import com.example.data.local.SahabaStoriesData
import com.example.data.models.ProphetStory
import com.example.data.models.ReaderBackgroundsCatalog
import com.example.data.models.ReaderContentDomain
import com.example.data.models.ReaderFontsCatalog
import com.example.data.models.ReaderPlayableItem
import com.example.data.models.ReaderVoicesCatalog
import com.example.data.models.TawbahStory
import com.example.data.models.toProphetReaderItems
import com.example.data.models.toStoryReaderItems
import com.example.data.services.BackgroundReaderController
import com.example.data.services.BackgroundReaderUiState
import com.example.data.services.DigitFormatter
import com.example.ui.components.FontSelectorBottomSheet
import com.example.ui.components.ReaderFontAndZoomToolbar
import com.example.ui.components.ScreenshotListPillRow
import com.example.ui.components.ScreenshotRowAccentBlue
import com.example.ui.components.UnifiedContentReaderScreen
import com.example.ui.components.VoiceSelectorBottomSheet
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
    var searchQuery by remember { mutableStateOf("") }
    var selectedProphet by remember { mutableStateOf<ProphetStory?>(null) }
    var selectedStory by remember { mutableStateOf<IslamicStoryEntry?>(null) }
    var selectedStoryTab by remember { mutableStateOf(2) } // 1 = التوبة, 2 = الصحابة, 3 = القرآن
    var directPlayerQueue by remember { mutableStateOf<Pair<List<ReaderPlayableItem>, Int>?>(null) }
    var showVoiceSheet by remember { mutableStateOf(false) }
    var showFontSheet by remember { mutableStateOf(false) }

    var localFontId by remember { mutableStateOf(ReaderFontsCatalog.DEFAULT_FONT_ID) }
    var localFontDelta by remember { mutableIntStateOf(0) }
    var localBgId by remember { mutableStateOf(ReaderBackgroundsCatalog.DEFAULT_BACKGROUND_ID) }
    var fallbackPlayingItemId by remember { mutableStateOf<String?>(null) }

    val prefFontId by (appPreferences?.readerFontFamily ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(ReaderFontsCatalog.DEFAULT_FONT_ID)
    }).collectAsStateWithLifecycle()
    val prefFontDelta by (appPreferences?.readerFontSizeDelta ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(0)
    }).collectAsStateWithLifecycle()
    val prefBgId by (appPreferences?.readerBackgroundId ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(ReaderBackgroundsCatalog.DEFAULT_BACKGROUND_ID)
    }).collectAsStateWithLifecycle()
    val selectedVoiceId by (appPreferences?.readerVoiceId ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(ReaderVoicesCatalog.DEFAULT_VOICE_ID)
    }).collectAsStateWithLifecycle()
    val playbackState by (readerController?.state ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(BackgroundReaderUiState())
    }).collectAsStateWithLifecycle()

    val effectiveFontId = if (appPreferences != null) prefFontId else localFontId
    val effectiveFontDelta = if (appPreferences != null) prefFontDelta else localFontDelta
    val effectiveBgId = if (appPreferences != null) prefBgId else localBgId
    val readerFontFamily = remember(effectiveFontId) { ReaderFontsCatalog.resolveFontFamily(effectiveFontId) }
    val activeVoice = remember(selectedVoiceId) {
        ReaderVoicesCatalog.resolveEffectiveVoiceForItem(
            voiceId = selectedVoiceId,
            item = ReaderPlayableItem(
                id = "stories_probe",
                domain = ReaderContentDomain.STORIES,
                categoryTitleAr = "قصص الأنبياء",
                textAr = ""
            )
        )
    }

    if (directPlayerQueue != null && appPreferences != null && readerController != null) {
        val (queue, startIdx) = directPlayerQueue!!
        UnifiedContentReaderScreen(
            items = queue,
            initialIndex = startIdx.coerceIn(0, (queue.size - 1).coerceAtLeast(0)),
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

    val filteredProphets = remember(prophets, searchQuery) {
        if (searchQuery.isBlank()) prophets
        else prophets.filter {
            val miracleEntry = ProphetMiraclesData.getMiraclesForProphet(it.id)
            val miraclesText = miracleEntry?.miraclesList?.joinToString(" ") ?: it.miraclesAr
            val evidenceText = miracleEntry?.quranEvidenceAr ?: ""
            it.nameAr.contains(searchQuery, ignoreCase = true) ||
                it.titleAr.contains(searchQuery, ignoreCase = true) ||
                it.summaryAr.contains(searchQuery, ignoreCase = true) ||
                it.fullStoryAr.contains(searchQuery, ignoreCase = true) ||
                it.keyLessons.contains(searchQuery, ignoreCase = true) ||
                miraclesText.contains(searchQuery, ignoreCase = true) ||
                evidenceText.contains(searchQuery, ignoreCase = true)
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

    val toggleImage3And4: () -> Unit = {
        val nextBg = if (effectiveBgId == "emerald_lantern") "sunset_lavender" else "emerald_lantern"
        if (appPreferences != null) {
            appPreferences.setReaderBackgroundId(nextBg)
        } else {
            localBgId = nextBg
        }
    }

    val increaseFont: () -> Unit = {
        if (appPreferences != null) {
            appPreferences.setReaderFontSizeDelta(effectiveFontDelta + 2)
        } else {
            localFontDelta = (localFontDelta + 2).coerceIn(-4, 12)
        }
    }

    val decreaseFont: () -> Unit = {
        if (appPreferences != null) {
            appPreferences.setReaderFontSizeDelta(effectiveFontDelta - 2)
        } else {
            localFontDelta = (localFontDelta - 2).coerceIn(-4, 12)
        }
    }

    val launchFullscreenQueue: (List<ReaderPlayableItem>, Int) -> Unit = { queue, idx ->
        if (queue.isNotEmpty() && appPreferences != null && readerController != null) {
            onStopSpeaking()
            fallbackPlayingItemId = null
            val safeIdx = idx.coerceIn(0, queue.lastIndex)
            appPreferences.setReaderImmersiveMode(true)
            readerController.openQueue(queue, safeIdx, autoPlay = true)
            directPlayerQueue = queue to safeIdx
        }
    }

    val playPauseQueueItem: (List<ReaderPlayableItem>, Int, String) -> Unit = { queue, idx, fallbackSpeech ->
        val item = queue.getOrNull(idx)
        if (item != null) {
            if (readerController != null) {
                onStopSpeaking()
                fallbackPlayingItemId = null
                val state = readerController.state.value
                if (state.isPlaying && state.currentItem?.id == item.id) {
                    readerController.pause()
                } else {
                    readerController.openQueue(queue, idx.coerceIn(0, queue.lastIndex), autoPlay = true)
                }
            } else {
                if (fallbackPlayingItemId == item.id) {
                    onStopSpeaking()
                    fallbackPlayingItemId = null
                } else {
                    fallbackPlayingItemId = item.id
                    onSpeakText(fallbackSpeech)
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF101012))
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
                        val badgeLabel = when (selectedTab) {
                            0 -> "السير والمعجزات المؤيدة من الله"
                            1 -> "الرجوع والإنابة إلى الله"
                            2 -> "سير الأصحاب الكرام"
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
                        val headerTitle = when (selectedTab) {
                            0 -> "قصص ومعجزات الأنبياء"
                            1 -> "قصص التوبة"
                            2 -> "قصص الصحابة"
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
                                "الأنبياء والمعجزات (${prophets.size}) • التوبة (${tawbahStories.size}) • الصحابة (${sahabaStories.size}) • القرآن (${quranStories.size})",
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

                // 4-Tab Unified ScrollableTabRow (Prophets Stories & Miracles unified in Tab 0)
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
                                DigitFormatter.format("قصص ومعجزات الأنبياء (${filteredProphets.size})", digitType),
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
                                0 -> "ابحث عن نبي، قصة، معجزة، أو شاهد قرآني..."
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

                Spacer(modifier = Modifier.height(8.dp))

                ReaderFontAndZoomToolbar(
                    selectedFontId = effectiveFontId,
                    fontSizeDelta = effectiveFontDelta,
                    activeVoiceNameAr = activeVoice.shortChipNameAr,
                    onOpenFontSheet = { showFontSheet = true },
                    onIncreaseFont = increaseFont,
                    onDecreaseFont = decreaseFont,
                    onOpenVoiceSheet = if (appPreferences != null) ({ showVoiceSheet = true }) else null
                )
            }
        }

        HorizontalDivider(color = GoldAccent.copy(alpha = 0.2f), thickness = 1.dp)

        val activePlayingId = if (playbackState.isPlaying) {
            playbackState.currentItem?.id
        } else {
            fallbackPlayingItemId
        }

        // Tab Content
        when (selectedTab) {
            0 -> {
                val prophetQueue = remember(filteredProphets) { filteredProphets.toProphetReaderItems() }
                UnifiedProphetsWithMiraclesList(
                    prophets = filteredProphets,
                    readerQueue = prophetQueue,
                    digitType = digitType,
                    selectedFontId = effectiveFontId,
                    fontFamily = readerFontFamily,
                    fontSizeDelta = effectiveFontDelta,
                    activeVoiceNameAr = activeVoice.shortChipNameAr,
                    activeBackgroundId = effectiveBgId,
                    activePlayingItemId = activePlayingId,
                    showFullscreenBanner = appPreferences != null && readerController != null,
                    onToggleImage3And4 = toggleImage3And4,
                    onLaunchFullscreenQueue = launchFullscreenQueue,
                    onPlayPauseItem = playPauseQueueItem,
                    onOpenFontSheet = { showFontSheet = true },
                    onIncreaseFont = increaseFont,
                    onDecreaseFont = decreaseFont,
                    onOpenVoiceSheet = { showVoiceSheet = true },
                    onProphetClick = { selectedProphet = it }
                )
            }

            1 -> {
                val tawbahQueue = remember(tawbahAsEntries) {
                    tawbahAsEntries.toStoryReaderItems("قصص التوبة")
                }
                UnifiedStoryEntriesList(
                    entries = tawbahAsEntries,
                    readerQueue = tawbahQueue,
                    bannerTitleAr = "استمع لقصص التوبة كاملة",
                    tagPrefix = "tawbah_story_card",
                    accentColor = Color(0xFF34D399),
                    digitType = digitType,
                    selectedFontId = effectiveFontId,
                    fontFamily = readerFontFamily,
                    fontSizeDelta = effectiveFontDelta,
                    activeVoiceNameAr = activeVoice.shortChipNameAr,
                    activeBackgroundId = effectiveBgId,
                    activePlayingItemId = activePlayingId,
                    showFullscreenBanner = appPreferences != null && readerController != null,
                    onToggleImage3And4 = toggleImage3And4,
                    onLaunchFullscreenQueue = launchFullscreenQueue,
                    onPlayPauseItem = playPauseQueueItem,
                    onOpenFontSheet = { showFontSheet = true },
                    onIncreaseFont = increaseFont,
                    onDecreaseFont = decreaseFont,
                    onOpenVoiceSheet = { showVoiceSheet = true },
                    onStoryClick = { entry ->
                        selectedStoryTab = 1
                        selectedStory = entry
                    }
                )
            }

            2 -> {
                val sahabaQueue = remember(filteredSahaba) {
                    filteredSahaba.toStoryReaderItems("قصص الصحابة")
                }
                UnifiedStoryEntriesList(
                    entries = filteredSahaba,
                    readerQueue = sahabaQueue,
                    bannerTitleAr = "استمع لقصص الصحابة الكرام",
                    tagPrefix = "sahaba_story_card",
                    accentColor = EmeraldLight,
                    digitType = digitType,
                    selectedFontId = effectiveFontId,
                    fontFamily = readerFontFamily,
                    fontSizeDelta = effectiveFontDelta,
                    activeVoiceNameAr = activeVoice.shortChipNameAr,
                    activeBackgroundId = effectiveBgId,
                    activePlayingItemId = activePlayingId,
                    showFullscreenBanner = appPreferences != null && readerController != null,
                    onToggleImage3And4 = toggleImage3And4,
                    onLaunchFullscreenQueue = launchFullscreenQueue,
                    onPlayPauseItem = playPauseQueueItem,
                    onOpenFontSheet = { showFontSheet = true },
                    onIncreaseFont = increaseFont,
                    onDecreaseFont = decreaseFont,
                    onOpenVoiceSheet = { showVoiceSheet = true },
                    onStoryClick = { entry ->
                        selectedStoryTab = 2
                        selectedStory = entry
                    }
                )
            }

            else -> {
                val quranQueue = remember(filteredQuran) {
                    filteredQuran.toStoryReaderItems("قصص القرآن")
                }
                UnifiedStoryEntriesList(
                    entries = filteredQuran,
                    readerQueue = quranQueue,
                    bannerTitleAr = "استمع لقصص القرآن الكريم",
                    tagPrefix = "quran_story_card",
                    accentColor = GoldAccent,
                    digitType = digitType,
                    selectedFontId = effectiveFontId,
                    fontFamily = readerFontFamily,
                    fontSizeDelta = effectiveFontDelta,
                    activeVoiceNameAr = activeVoice.shortChipNameAr,
                    activeBackgroundId = effectiveBgId,
                    activePlayingItemId = activePlayingId,
                    showFullscreenBanner = appPreferences != null && readerController != null,
                    onToggleImage3And4 = toggleImage3And4,
                    onLaunchFullscreenQueue = launchFullscreenQueue,
                    onPlayPauseItem = playPauseQueueItem,
                    onOpenFontSheet = { showFontSheet = true },
                    onIncreaseFont = increaseFont,
                    onDecreaseFont = decreaseFont,
                    onOpenVoiceSheet = { showVoiceSheet = true },
                    onStoryClick = { entry ->
                        selectedStoryTab = 3
                        selectedStory = entry
                    }
                )
            }
        }
    }

    if (showVoiceSheet && appPreferences != null) {
        VoiceSelectorBottomSheet(
            selectedVoiceId = activeVoice.id,
            playbackSpeed = playbackState.playbackSpeed,
            backgroundPlayEnabled = playbackState.backgroundPlayEnabled,
            digitType = digitType,
            domain = ReaderContentDomain.STORIES,
            isQuranContent = false,
            onSelectVoice = { id ->
                if (readerController != null) readerController.setVoice(id)
                else appPreferences.setReaderVoiceId(id)
            },
            onSelectSpeed = { s ->
                readerController?.setSpeed(s)
            },
            onToggleBackgroundPlay = { enabled ->
                readerController?.setBackgroundPlayEnabled(enabled)
            },
            onDismiss = { showVoiceSheet = false }
        )
    }

    if (showFontSheet) {
        FontSelectorBottomSheet(
            selectedFontId = effectiveFontId,
            onSelectFont = { fontId ->
                if (appPreferences != null) {
                    appPreferences.setReaderFontFamily(fontId)
                } else {
                    localFontId = fontId
                }
            },
            onDismiss = { showFontSheet = false }
        )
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
private fun UnifiedProphetsWithMiraclesList(
    prophets: List<ProphetStory>,
    readerQueue: List<ReaderPlayableItem>,
    digitType: String,
    selectedFontId: String,
    fontFamily: FontFamily,
    fontSizeDelta: Int,
    activeVoiceNameAr: String,
    activeBackgroundId: String,
    activePlayingItemId: String?,
    showFullscreenBanner: Boolean,
    onToggleImage3And4: () -> Unit,
    onLaunchFullscreenQueue: (List<ReaderPlayableItem>, Int) -> Unit,
    onPlayPauseItem: (List<ReaderPlayableItem>, Int, String) -> Unit,
    onOpenFontSheet: () -> Unit,
    onIncreaseFont: () -> Unit,
    onDecreaseFont: () -> Unit,
    onOpenVoiceSheet: () -> Unit,
    onProphetClick: (ProphetStory) -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var copiedProphetId by remember { mutableStateOf<String?>(null) }

    if (prophets.isEmpty()) {
        EmptyStoriesPlaceholder()
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        itemsIndexed(prophets, key = { _, p -> p.id }) { _, p ->
            val richMiracleEntry = remember(p.id) {
                ProphetMiraclesData.getMiraclesForProphet(p.id)
            }
            val miracleBullets = remember(p.id, p.miraclesAr, richMiracleEntry) {
                richMiracleEntry?.miraclesList
                    ?: p.miraclesAr.split("،", "\n").map { it.trim() }.filter { it.isNotBlank() }
            }
            val isPlayingThis = activePlayingItemId == "prophet_${p.id}"

            ScreenshotListPillRow(
                titleAr = DigitFormatter.format(p.nameAr, digitType),
                subtitleAr = DigitFormatter.format(
                    if (miracleBullets.isNotEmpty()) "${p.titleAr} • ${miracleBullets.size} معجزات"
                    else p.titleAr,
                    digitType
                ),
                accentColor = ScreenshotRowAccentBlue,
                isHighlighted = isPlayingThis,
                onClick = { onProphetClick(p) },
                modifier = Modifier.testTag("prophet_story_card_${p.id}")
            )
        }
    }
}

@Composable
private fun UnifiedStoryEntriesList(
    entries: List<IslamicStoryEntry>,
    readerQueue: List<ReaderPlayableItem>,
    bannerTitleAr: String,
    tagPrefix: String,
    accentColor: Color,
    digitType: String,
    selectedFontId: String,
    fontFamily: FontFamily,
    fontSizeDelta: Int,
    activeVoiceNameAr: String,
    activeBackgroundId: String,
    activePlayingItemId: String?,
    showFullscreenBanner: Boolean,
    onToggleImage3And4: () -> Unit,
    onLaunchFullscreenQueue: (List<ReaderPlayableItem>, Int) -> Unit,
    onPlayPauseItem: (List<ReaderPlayableItem>, Int, String) -> Unit,
    onOpenFontSheet: () -> Unit,
    onIncreaseFont: () -> Unit,
    onDecreaseFont: () -> Unit,
    onOpenVoiceSheet: () -> Unit,
    onStoryClick: (IslamicStoryEntry) -> Unit
) {
    if (entries.isEmpty()) {
        EmptyStoriesPlaceholder()
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        itemsIndexed(entries, key = { _, s -> s.id }) { _, story ->
            val isPlayingThis = activePlayingItemId == "story_${story.id}"

            ScreenshotListPillRow(
                titleAr = DigitFormatter.format(story.titleAr, digitType),
                subtitleAr = DigitFormatter.format(
                    story.categoryTagAr.ifBlank { story.sourceAr },
                    digitType
                ),
                accentColor = accentColor,
                isHighlighted = isPlayingThis,
                onClick = { onStoryClick(story) },
                modifier = Modifier.testTag("${tagPrefix}_${story.id}")
            )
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
