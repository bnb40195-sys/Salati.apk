package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppPreferences
import com.example.data.models.BattleInfo
import com.example.data.models.InventionInfo
import com.example.data.models.ReaderBackgroundsCatalog
import com.example.data.models.ReaderContentDomain
import com.example.data.models.ReaderFontsCatalog
import com.example.data.models.ReaderPlayableItem
import com.example.data.models.ReaderVoicesCatalog
import com.example.data.services.BackgroundReaderController
import com.example.data.services.BackgroundReaderUiState
import com.example.data.services.DigitFormatter
import com.example.ui.components.FontSelectorBottomSheet
import com.example.ui.components.ReaderZoomBar
import com.example.ui.components.ScreenshotListPillRow
import com.example.ui.components.UnifiedContentReaderScreen
import com.example.ui.components.VoiceSelectorBottomSheet
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

@Composable
fun UnifiedInventionsBattlesScreen(
    battles: List<BattleInfo>,
    majorConquests: List<BattleInfo> = emptyList(),
    majorSaraya: List<BattleInfo> = emptyList(),
    inventions: List<InventionInfo>,
    initialTab: Int = 0,
    digitType: String = "western",
    appPreferences: AppPreferences? = null,
    readerController: BackgroundReaderController? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var directPlayerQueue by remember { mutableStateOf<Pair<List<ReaderPlayableItem>, Int>?>(null) }
    var selectedFullBattle by remember { mutableStateOf<Triple<BattleInfo, List<ReaderPlayableItem>, Int>?>(null) }
    var showVoiceSheet by remember { mutableStateOf(false) }
    var showFontSheet by remember { mutableStateOf(false) }

    var localFontId by remember { mutableStateOf(ReaderFontsCatalog.DEFAULT_FONT_ID) }
    var localFontDelta by remember { mutableIntStateOf(0) }

    val prefFontId by (appPreferences?.readerFontFamily ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(ReaderFontsCatalog.DEFAULT_FONT_ID)
    }).collectAsStateWithLifecycle()
    val prefFontDelta by (appPreferences?.readerFontSizeDelta ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(0)
    }).collectAsStateWithLifecycle()
    val selectedFontId = if (appPreferences != null) prefFontId else localFontId
    val fontSizeDelta = if (appPreferences != null) prefFontDelta else localFontDelta
    val readerFontFamily = remember(selectedFontId) { ReaderFontsCatalog.resolveFontFamily(selectedFontId) }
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

    if (selectedFullBattle != null) {
        val (battle, battleQueue, battleIdx) = selectedFullBattle!!
        val isPlayingThis = playbackState.isPlaying && playbackState.currentItem?.id == "battle_${battle.id}"
        BattleFullScreenReaderView(
            battle = battle,
            digitType = digitType,
            selectedFontId = selectedFontId,
            fontFamily = readerFontFamily,
            fontSizeDelta = fontSizeDelta,
            activeVoiceNameAr = activeVoice.shortChipNameAr,
            isPlaying = isPlayingThis,
            sharePayload = battleQueue.getOrNull(battleIdx)?.sharePayload ?: battle.detailsAr,
            onPlayPause = {
                if (readerController != null) {
                    if (isPlayingThis) readerController.pause()
                    else readerController.openQueue(battleQueue, battleIdx, autoPlay = true)
                }
            },
            onLaunchFullscreenQueue = {},
            onOpenFontSheet = { showFontSheet = true },
            onIncreaseFont = {
                if (appPreferences != null) appPreferences.setReaderFontSizeDelta(fontSizeDelta + 2)
                else localFontDelta = (localFontDelta + 2).coerceIn(-4, 12)
            },
            onDecreaseFont = {
                if (appPreferences != null) appPreferences.setReaderFontSizeDelta(fontSizeDelta - 2)
                else localFontDelta = (localFontDelta - 2).coerceIn(-4, 12)
            },
            onOpenVoiceSheet = if (appPreferences != null) ({ showVoiceSheet = true }) else null,
            onBack = { selectedFullBattle = null },
            modifier = modifier
        )
        if (showVoiceSheet && appPreferences != null) {
            VoiceSelectorBottomSheet(
                selectedVoiceId = activeVoice.id,
                playbackSpeed = playbackState.playbackSpeed,
                backgroundPlayEnabled = playbackState.backgroundPlayEnabled,
                digitType = digitType,
                domain = ReaderContentDomain.ISLAMIC_INFO,
                isQuranContent = false,
                onSelectVoice = { readerController?.setVoice(it) ?: appPreferences.setReaderVoiceId(it) },
                onSelectSpeed = { readerController?.setSpeed(it) },
                onToggleBackgroundPlay = { readerController?.setBackgroundPlayEnabled(it) },
                onDismiss = { showVoiceSheet = false }
            )
        }
        if (showFontSheet) {
            FontSelectorBottomSheet(
                selectedFontId = selectedFontId,
                onSelectFont = { fontId ->
                    if (appPreferences != null) appPreferences.setReaderFontFamily(fontId)
                    else localFontId = fontId
                },
                onDismiss = { showFontSheet = false }
            )
        }
        return
    }

    androidx.activity.compose.BackHandler(onBack = onBack)

    var selectedTab by remember { mutableStateOf(initialTab) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedBattleFilter by remember { mutableStateOf("الكل") }
    var selectedInventionField by remember { mutableStateOf("الكل") }

    val allBattlesCombined = remember(battles, majorConquests, majorSaraya) {
        val list = mutableListOf<BattleInfo>()
        list.addAll(battles)
        majorConquests.forEach { c -> if (list.none { it.id == c.id }) list.add(c) }
        majorSaraya.forEach { s -> if (list.none { it.id == s.id }) list.add(s) }
        list
    }

    val inventionFields = remember(inventions) {
        listOf("الكل") + inventions.map { it.fieldAr }.distinct()
    }

    val filteredBattles = remember(allBattlesCombined, searchQuery, selectedBattleFilter) {
        allBattlesCombined.filter { b ->
            val matchesFilter = when (selectedBattleFilter) {
                "الغزوات الكبرى" -> b.isMajor
                "الفتوحات" -> b.nameAr.contains("فتح")
                "السرايا" -> b.nameAr.contains("سرية")
                else -> true
            }
            val matchesQuery = searchQuery.isBlank() ||
                    b.nameAr.contains(searchQuery, ignoreCase = true) ||
                    b.leaderMuslims.contains(searchQuery, ignoreCase = true) ||
                    b.detailsAr.contains(searchQuery, ignoreCase = true) ||
                    b.eventsAr.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    val filteredInventions = remember(inventions, searchQuery, selectedInventionField) {
        inventions.filter { inv ->
            val matchesField = selectedInventionField == "الكل" || inv.fieldAr == selectedInventionField
            val matchesQuery = searchQuery.isBlank() ||
                    inv.nameAr.contains(searchQuery, ignoreCase = true) ||
                    inv.inventorAr.contains(searchQuery, ignoreCase = true) ||
                    inv.howItWorksAr.contains(searchQuery, ignoreCase = true) ||
                    inv.impactAr.contains(searchQuery, ignoreCase = true)
            matchesField && matchesQuery
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF101012))
            .testTag("unified_inventions_battles_screen")
    ) {
        // Clean dark top header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp
        ) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("back_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "الرجوع",
                            tint = GoldAccent
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = if (selectedTab == 0) "غزوات الإسلام" else "إختراعات المسلمين",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = "تاريخ البطولات والفتوحات وإنجازات الحضارة الإسلامية",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.78f),
                            textAlign = TextAlign.End
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Unified Two Tabs
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Black.copy(alpha = 0.28f),
                    contentColor = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(
                                "الغزوات والمعارك (${filteredBattles.size})",
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        },
                        icon = {
                            Icon(Icons.Filled.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(
                                "إختراعات المسلمين (${filteredInventions.size})",
                                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        },
                        icon = {
                            Icon(Icons.Filled.Science, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Search field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            if (selectedTab == 0) "ابحث عن غزوة، قائد، أو معركة..." else "ابحث عن اختراع، عالم، أو مجال...",
                            fontSize = 12.sp
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = GoldAccent)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Clear, contentDescription = "مسح")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }
        }

        // Tab Content
        if (selectedTab == 0) {
            if (appPreferences != null && readerController != null) {
                IslamicInfoBattlesTab(
                    battles = filteredBattles,
                    searchQuery = "",
                    digitType = digitType,
                    selectedFontId = selectedFontId,
                    fontFamily = readerFontFamily,
                    fontSizeDelta = fontSizeDelta,
                    activeVoiceNameAr = activeVoice.shortChipNameAr,
                    activeBackgroundId = selectedBgId,
                    activePlayingItemId = playbackState.currentItem?.id,
                    isAudioPlaying = playbackState.isPlaying,
                    showFilterChips = false,
                    showTopToolbar = false,
                    onToggleImage3And4 = {
                        val nextBg = if (selectedBgId == "emerald_lantern") "sunset_lavender" else "emerald_lantern"
                        appPreferences.setReaderBackgroundId(nextBg)
                    },
                    onLaunchFullscreenQueue = { queue, idx ->
                        if (queue.isNotEmpty()) {
                            appPreferences.setReaderImmersiveMode(true)
                            readerController.openQueue(queue, idx, autoPlay = true)
                            directPlayerQueue = queue to idx
                        }
                    },
                    onPlayPauseItem = { queue, idx, battle ->
                        val isPlayingThis = playbackState.isPlaying && playbackState.currentItem?.id == "battle_${battle.id}"
                        if (isPlayingThis) {
                            readerController.pause()
                        } else {
                            readerController.openQueue(queue, idx, autoPlay = true)
                        }
                    },
                    onOpenFontSheet = { showFontSheet = true },
                    onIncreaseFont = { appPreferences.setReaderFontSizeDelta(fontSizeDelta + 2) },
                    onDecreaseFont = { appPreferences.setReaderFontSizeDelta(fontSizeDelta - 2) },
                    onOpenVoiceSheet = { showVoiceSheet = true },
                    onOpenBattleFullScreen = { battle, queue, idx ->
                        selectedFullBattle = Triple(battle, queue, idx)
                    },
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                items(filteredBattles, key = { it.id }) { b ->
                    var isExpanded by remember { mutableStateOf(false) }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ScreenshotListPillRow(
                            titleAr = b.nameAr,
                            subtitleAr = DigitFormatter.format("${b.yearH} هـ • ${b.leaderMuslims}", digitType),
                            onClick = {
                                val fallbackItem = ReaderPlayableItem(
                                    id = "battle_${b.id}",
                                    domain = ReaderContentDomain.ISLAMIC_INFO,
                                    categoryTitleAr = "غزوات النبي ﷺ",
                                    titleAr = b.nameAr,
                                    textAr = b.detailsAr,
                                    sharePayload = "${b.nameAr}\n\n${b.detailsAr}\n\n${b.eventsAr}\n\n${b.lessonsAr}"
                                )
                                selectedFullBattle = Triple(b, listOf(fallbackItem), 0)
                            },
                            modifier = Modifier.testTag("islamic_info_battle_card_${b.id}")
                        )
                        AnimatedVisibility(visible = isExpanded) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF1C1C20),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = b.detailsAr,
                                        fontFamily = readerFontFamily,
                                        fontSize = (13 + fontSizeDelta).coerceIn(11, 24).sp,
                                        color = Color.White,
                                        lineHeight = (20 + fontSizeDelta).coerceIn(18, 34).sp
                                    )
                                    if (b.eventsAr.isNotBlank()) {
                                        Text(
                                            text = b.eventsAr,
                                            fontFamily = readerFontFamily,
                                            fontSize = (12.5f + fontSizeDelta).coerceIn(11f, 24f).sp,
                                            color = Color.White.copy(alpha = 0.85f),
                                            lineHeight = (19 + fontSizeDelta).coerceIn(17, 32).sp
                                        )
                                    }
                                    if (b.lessonsAr.isNotBlank()) {
                                        Text(
                                            text = b.lessonsAr,
                                            fontFamily = readerFontFamily,
                                            fontSize = (12 + fontSizeDelta).coerceIn(10, 22).sp,
                                            color = GoldAccent,
                                            lineHeight = (18 + fontSizeDelta).coerceIn(16, 30).sp
                                        )
                                    }
                                    Text(text = "النتيجة: ${b.resultAr}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldLight)
                                }
                            }
                        }
                    }
                }
            }
            }
        } else {
            if (appPreferences != null && readerController != null) {
                IslamicInfoInventionsTab(
                    inventions = filteredInventions,
                    searchQuery = "",
                    digitType = digitType,
                    selectedFontId = selectedFontId,
                    fontFamily = readerFontFamily,
                    fontSizeDelta = fontSizeDelta,
                    activeVoiceNameAr = activeVoice.shortChipNameAr,
                    activeBackgroundId = selectedBgId,
                    activePlayingItemId = playbackState.currentItem?.id,
                    isAudioPlaying = playbackState.isPlaying,
                    showFilterChips = false,
                    showTopToolbar = false,
                    onToggleImage3And4 = {
                        val nextBg = if (selectedBgId == "emerald_lantern") "sunset_lavender" else "emerald_lantern"
                        appPreferences.setReaderBackgroundId(nextBg)
                    },
                    onLaunchFullscreenQueue = { queue, idx ->
                        if (queue.isNotEmpty()) {
                            appPreferences.setReaderImmersiveMode(true)
                            readerController.openQueue(queue, idx, autoPlay = true)
                            directPlayerQueue = queue to idx
                        }
                    },
                    onPlayPauseItem = { queue, idx, inv ->
                        val isPlayingThis = playbackState.isPlaying && playbackState.currentItem?.id == "invention_${inv.id}"
                        if (isPlayingThis) {
                            readerController.pause()
                        } else {
                            readerController.openQueue(queue, idx, autoPlay = true)
                        }
                    },
                    onOpenFontSheet = { showFontSheet = true },
                    onIncreaseFont = { appPreferences.setReaderFontSizeDelta(fontSizeDelta + 2) },
                    onDecreaseFont = { appPreferences.setReaderFontSizeDelta(fontSizeDelta - 2) },
                    onOpenVoiceSheet = { showVoiceSheet = true },
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredInventions, key = { it.id }) { inv ->
                        var expandedInv by remember { mutableStateOf(false) }
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ScreenshotListPillRow(
                                titleAr = inv.nameAr,
                                subtitleAr = "${inv.inventorAr} • ${inv.fieldAr}",
                                onClick = { expandedInv = !expandedInv },
                                modifier = Modifier.testTag("invention_card_${inv.id}")
                            )
                            AnimatedVisibility(visible = expandedInv) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFF1C1C20),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = inv.howItWorksAr,
                                            fontFamily = readerFontFamily,
                                            fontSize = (13 + fontSizeDelta).coerceIn(11, 24).sp,
                                            color = Color.White,
                                            lineHeight = (20 + fontSizeDelta).coerceIn(18, 34).sp
                                        )
                                        Text(
                                            text = inv.impactAr,
                                            fontFamily = readerFontFamily,
                                            fontSize = (12 + fontSizeDelta).coerceIn(10, 22).sp,
                                            color = EmeraldLight
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showVoiceSheet && appPreferences != null) {
        VoiceSelectorBottomSheet(
            selectedVoiceId = activeVoice.id,
            playbackSpeed = playbackState.playbackSpeed,
            backgroundPlayEnabled = playbackState.backgroundPlayEnabled,
            digitType = digitType,
            domain = ReaderContentDomain.ISLAMIC_INFO,
            isQuranContent = false,
            onSelectVoice = { voiceId ->
                if (readerController != null) readerController.setVoice(voiceId)
                else appPreferences.setReaderVoiceId(voiceId)
            },
            onSelectSpeed = { readerController?.setSpeed(it) },
            onToggleBackgroundPlay = { readerController?.setBackgroundPlayEnabled(it) },
            onDismiss = { showVoiceSheet = false }
        )
    }

    if (showFontSheet) {
        FontSelectorBottomSheet(
            selectedFontId = selectedFontId,
            onSelectFont = { fontId ->
                if (appPreferences != null) appPreferences.setReaderFontFamily(fontId)
                else localFontId = fontId
            },
            onDismiss = { showFontSheet = false }
        )
    }
}
