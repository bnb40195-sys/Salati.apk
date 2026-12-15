package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.models.BattleInfo
import com.example.data.models.ReaderPlayableItem
import com.example.data.models.toBattleReaderItems
import com.example.data.services.DigitFormatter
import com.example.ui.components.Image1CardActionHeader
import com.example.ui.components.Image1CardSurface
import com.example.ui.components.ReaderZoomBar
import com.example.ui.components.ScreenshotListPillRow
import com.example.ui.components.ScreenshotRowAccentBlue
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

@Composable
internal fun IslamicInfoBattlesTab(
    battles: List<BattleInfo>,
    searchQuery: String,
    digitType: String,
    selectedFontId: String,
    fontFamily: FontFamily,
    fontSizeDelta: Int,
    activeVoiceNameAr: String,
    activeBackgroundId: String,
    activePlayingItemId: String?,
    isAudioPlaying: Boolean,
    showFilterChips: Boolean = false,
    showTopToolbar: Boolean = true,
    onToggleImage3And4: () -> Unit,
    onLaunchFullscreenQueue: (List<ReaderPlayableItem>, Int) -> Unit,
    onPlayPauseItem: (List<ReaderPlayableItem>, Int, BattleInfo) -> Unit,
    onOpenFontSheet: () -> Unit,
    onIncreaseFont: () -> Unit,
    onDecreaseFont: () -> Unit,
    onOpenVoiceSheet: () -> Unit,
    onOpenBattleFullScreen: ((BattleInfo, List<ReaderPlayableItem>, Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf("الكل") }
    var selectedBattle by remember { mutableStateOf<BattleInfo?>(null) }

    val filteredBattles = remember(battles, searchQuery, selectedFilter) {
        battles.filter { b ->
            val filterMatch = when (selectedFilter) {
                "الغزوات الكبرى" -> b.isMajor
                "الفتوحات" -> b.nameAr.contains("فتح")
                "السرايا" -> b.nameAr.contains("سرية")
                else -> true
            }
            val queryMatch = searchQuery.isBlank() ||
                b.nameAr.contains(searchQuery, ignoreCase = true) ||
                b.leaderMuslims.contains(searchQuery, ignoreCase = true) ||
                b.detailsAr.contains(searchQuery, ignoreCase = true) ||
                b.eventsAr.contains(searchQuery, ignoreCase = true)
            filterMatch && queryMatch
        }
    }

    val readerQueue = remember(filteredBattles) {
        filteredBattles.toBattleReaderItems()
    }

    selectedBattle?.let { b ->
        val battleIdx = filteredBattles.indexOfFirst { it.id == b.id }.coerceAtLeast(0)
        val isPlayingThis = isAudioPlaying && activePlayingItemId == "battle_${b.id}"
        BattleFullScreenReaderView(
            battle = b,
            digitType = digitType,
            selectedFontId = selectedFontId,
            fontFamily = fontFamily,
            fontSizeDelta = fontSizeDelta,
            activeVoiceNameAr = activeVoiceNameAr,
            isPlaying = isPlayingThis,
            sharePayload = readerQueue.getOrNull(battleIdx)?.sharePayload ?: b.detailsAr,
            onPlayPause = { onPlayPauseItem(readerQueue, battleIdx, b) },
            onLaunchFullscreenQueue = { onLaunchFullscreenQueue(readerQueue, battleIdx) },
            onOpenFontSheet = onOpenFontSheet,
            onIncreaseFont = onIncreaseFont,
            onDecreaseFont = onDecreaseFont,
            onOpenVoiceSheet = onOpenVoiceSheet,
            onBack = { selectedBattle = null },
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF101012))
    ) {
        if (showFilterChips) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listOf("الكل", "الغزوات الكبرى", "الفتوحات", "السرايا")) { f ->
                    val isSelected = selectedFilter == f
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedFilter = f },
                        label = { Text(f, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) }
                    )
                }
            }
        }

        if (filteredBattles.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "لا توجد غزوات مطابقة للبحث",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(filteredBattles, key = { idx, b -> b.id }) { idx, b ->
                    val isPlayingThis = isAudioPlaying && activePlayingItemId == "battle_${b.id}"
                    ScreenshotListPillRow(
                        titleAr = b.nameAr,
                        subtitleAr = DigitFormatter.format("${b.yearH} هـ • ${b.leaderMuslims}", digitType),
                        isHighlighted = isPlayingThis,
                        onClick = {
                            if (onOpenBattleFullScreen != null) {
                                onOpenBattleFullScreen(b, readerQueue, idx)
                            } else {
                                selectedBattle = b
                            }
                        },
                        modifier = Modifier.testTag("islamic_info_battle_card_${b.id}")
                    )
                }
            }
        }
    }
}

@Composable
internal fun BattleFullScreenReaderView(
    battle: BattleInfo,
    digitType: String,
    selectedFontId: String,
    fontFamily: FontFamily,
    fontSizeDelta: Int,
    activeVoiceNameAr: String,
    isPlaying: Boolean,
    sharePayload: String,
    onPlayPause: () -> Unit,
    onLaunchFullscreenQueue: () -> Unit,
    onOpenFontSheet: () -> Unit,
    onIncreaseFont: () -> Unit,
    onDecreaseFont: () -> Unit,
    onOpenVoiceSheet: (() -> Unit)? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var isCopied by remember(battle.id) { mutableStateOf(false) }

    fun copyBattle() {
        clipboardManager.setText(AnnotatedString(DigitFormatter.format(sharePayload, digitType)))
        isCopied = true
    }

    fun shareBattle() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, DigitFormatter.format(sharePayload, digitType))
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة ${battle.nameAr}"))
    }

    Dialog(
        onDismissRequest = onBack,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler(onBack = onBack)

        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFF0E1110))
                .testTag("battle_fullscreen_reader_${battle.id}")
        ) {
        // Merged Image 4 Top Action Bar (Deeni Dark Emerald & Gold Theme)
        Surface(
            color = Color(0xFF0F261F),
            tonalElevation = 4.dp,
            border = BorderStroke(0.5.dp, GoldAccent.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .testTag("battle_fullscreen_back_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "العودة",
                                    tint = Color.White
                                )
                            }

                            IconButton(
                                onClick = onDecreaseFont,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("battle_fullscreen_zoom_out_btn")
                            ) {
                                Text(
                                    text = "A-",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }

                            IconButton(
                                onClick = onIncreaseFont,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("battle_fullscreen_zoom_in_btn")
                            ) {
                                Text(
                                    text = "A+",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GoldAccent
                                )
                            }
                        }

                        Text(
                            text = battle.nameAr,
                            color = GoldAccent,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 6.dp, end = 4.dp)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Image1CardSurface,
                border = BorderStroke(1.dp, if (isPlaying) EmeraldLight else GoldAccent.copy(alpha = 0.24f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image1CardActionHeader(
                        isPlaying = isPlaying,
                        isCopied = isCopied,
                        onPlayPause = onPlayPause,
                        onShare = ::shareBattle,
                        onCopy = ::copyBattle,
                        trailingBadgeText = DigitFormatter.format("${battle.yearH} هـ", digitType)
                    )

                    Text(
                        text = battle.nameAr,
                        fontFamily = fontFamily,
                        fontSize = (22 + (fontSizeDelta / 2)).coerceIn(17, 30).sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GoldAccent,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "القائد: ${battle.leaderMuslims} • الأطراف: ${battle.sidesAr}",
                        fontFamily = fontFamily,
                        fontSize = (13.5f + (fontSizeDelta / 3f)).coerceIn(11f, 20f).sp,
                        color = Color.White.copy(alpha = 0.78f),
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )

                    HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

                    Text(
                        text = DigitFormatter.format(battle.detailsAr, digitType),
                        fontFamily = fontFamily,
                        fontSize = (16 + fontSizeDelta).coerceIn(13, 28).sp,
                        lineHeight = (27 + fontSizeDelta).coerceIn(21, 44).sp,
                        color = Color.White,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (battle.eventsAr.isNotBlank()) {
                        Text(
                            text = "سرد مجريات وأحداث المعركة:",
                            fontFamily = fontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldLight,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = DigitFormatter.format(battle.eventsAr, digitType),
                            fontFamily = fontFamily,
                            fontSize = (15.5f + fontSizeDelta).coerceIn(12f, 27f).sp,
                            lineHeight = (26 + fontSizeDelta).coerceIn(20, 42).sp,
                            color = Color.White.copy(alpha = 0.94f),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (battle.lessonsAr.isNotBlank()) {
                        Text(
                            text = "الدروس والعبر المستفادة:",
                            fontFamily = fontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = DigitFormatter.format(battle.lessonsAr, digitType),
                            fontFamily = fontFamily,
                            fontSize = (15 + fontSizeDelta).coerceIn(12, 26).sp,
                            lineHeight = (25 + fontSizeDelta).coerceIn(20, 40).sp,
                            color = Color.White.copy(alpha = 0.9f),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (battle.quranVerses.isNotBlank()) {
                        Text(
                            text = "الآيات القرآنية: ${battle.quranVerses}",
                            fontFamily = fontFamily,
                            fontSize = (14 + (fontSizeDelta / 2)).coerceIn(11, 22).sp,
                            color = Color(0xFF93C5FD),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Text(
                        text = "النتيجة: ${battle.resultAr}",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldLight,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
        }
    }
}
