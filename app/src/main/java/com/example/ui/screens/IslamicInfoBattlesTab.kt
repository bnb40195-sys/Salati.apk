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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.BattleInfo
import com.example.data.models.ReaderPlayableItem
import com.example.data.models.toBattleReaderItems
import com.example.data.services.DigitFormatter
import com.example.ui.components.Image1CardActionHeader
import com.example.ui.components.Image1CardSurface
import com.example.ui.components.ReaderFontAndZoomToolbar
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
    showFilterChips: Boolean = true,
    showTopToolbar: Boolean = true,
    onToggleImage3And4: () -> Unit,
    onLaunchFullscreenQueue: (List<ReaderPlayableItem>, Int) -> Unit,
    onPlayPauseItem: (List<ReaderPlayableItem>, Int, BattleInfo) -> Unit,
    onOpenFontSheet: () -> Unit,
    onIncreaseFont: () -> Unit,
    onDecreaseFont: () -> Unit,
    onOpenVoiceSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var selectedFilter by remember { mutableStateOf("الكل") }
    var selectedBattle by remember { mutableStateOf<BattleInfo?>(null) }
    var copiedBattleId by remember { mutableStateOf<String?>(null) }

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
        BackHandler { selectedBattle = null }
        val battleIdx = filteredBattles.indexOfFirst { it.id == b.id }.coerceAtLeast(0)
        val isPlayingThis = isAudioPlaying && activePlayingItemId == "battle_${b.id}"

        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFF101012))
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { onLaunchFullscreenQueue(readerQueue, battleIdx) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f))
                ) {
                    Icon(Icons.Filled.MenuBook, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("المشغل الكامل", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                }

                TextButton(onClick = { selectedBattle = null }) {
                    Text("قائمة الغزوات", color = ScreenshotRowAccentBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "العودة للقائمة", tint = ScreenshotRowAccentBlue, modifier = Modifier.size(18.dp))
                }
            }

            ReaderFontAndZoomToolbar(
                selectedFontId = selectedFontId,
                fontSizeDelta = fontSizeDelta,
                activeVoiceNameAr = activeVoiceNameAr,
                onOpenFontSheet = onOpenFontSheet,
                onIncreaseFont = onIncreaseFont,
                onDecreaseFont = onDecreaseFont,
                onOpenVoiceSheet = onOpenVoiceSheet
            )

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Image1CardSurface,
                border = BorderStroke(1.dp, if (isPlayingThis) EmeraldLight else Color.White.copy(alpha = 0.14f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image1CardActionHeader(
                        isPlaying = isPlayingThis,
                        isCopied = copiedBattleId == b.id,
                        onPlayPause = { onPlayPauseItem(readerQueue, battleIdx, b) },
                        onShare = {
                            val shareText = readerQueue.getOrNull(battleIdx)?.sharePayload ?: b.detailsAr
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, DigitFormatter.format(shareText, digitType))
                            }
                            context.startActivity(Intent.createChooser(intent, "مشاركة"))
                        },
                        onCopy = {
                            val copyText = readerQueue.getOrNull(battleIdx)?.sharePayload ?: b.detailsAr
                            clipboardManager.setText(AnnotatedString(DigitFormatter.format(copyText, digitType)))
                            copiedBattleId = b.id
                        },
                        trailingBadgeText = DigitFormatter.format("${b.yearH} هـ", digitType)
                    )

                    Text(
                        text = b.nameAr,
                        fontFamily = fontFamily,
                        fontSize = (20 + (fontSizeDelta / 2)).coerceIn(16, 28).sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GoldAccent,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "القائد: ${b.leaderMuslims} • الأطراف: ${b.sidesAr}",
                        fontFamily = fontFamily,
                        fontSize = (13 + (fontSizeDelta / 3)).coerceIn(11, 19).sp,
                        color = Color.White.copy(alpha = 0.76f),
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )

                    HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

                    Text(
                        text = DigitFormatter.format(b.detailsAr, digitType),
                        fontFamily = fontFamily,
                        fontSize = (16 + fontSizeDelta).coerceIn(13, 28).sp,
                        lineHeight = (27 + fontSizeDelta).coerceIn(21, 44).sp,
                        color = Color.White,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (b.eventsAr.isNotBlank()) {
                        Text(
                            text = "سرد مجريات وأحداث المعركة:",
                            fontFamily = fontFamily,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldLight,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = DigitFormatter.format(b.eventsAr, digitType),
                            fontFamily = fontFamily,
                            fontSize = (15 + fontSizeDelta).coerceIn(12, 26).sp,
                            lineHeight = (25 + fontSizeDelta).coerceIn(20, 40).sp,
                            color = Color.White.copy(alpha = 0.92f),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (b.lessonsAr.isNotBlank()) {
                        Text(
                            text = "الدروس والعبر المستفادة:",
                            fontFamily = fontFamily,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = DigitFormatter.format(b.lessonsAr, digitType),
                            fontFamily = fontFamily,
                            fontSize = (15 + fontSizeDelta).coerceIn(12, 26).sp,
                            lineHeight = (25 + fontSizeDelta).coerceIn(20, 40).sp,
                            color = Color.White.copy(alpha = 0.88f),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (b.quranVerses.isNotBlank()) {
                        Text(
                            text = "الآيات القرآنية: ${b.quranVerses}",
                            fontFamily = fontFamily,
                            fontSize = (13.5f + (fontSizeDelta / 2f)).coerceIn(11f, 22f).sp,
                            color = Color(0xFF93C5FD),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Text(
                        text = "النتيجة: ${b.resultAr}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldLight,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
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
                if (showTopToolbar) {
                    item(key = "battles_banner_toolbar") {
                        ReaderFontAndZoomToolbar(
                            selectedFontId = selectedFontId,
                            fontSizeDelta = fontSizeDelta,
                            activeVoiceNameAr = activeVoiceNameAr,
                            onOpenFontSheet = onOpenFontSheet,
                            onIncreaseFont = onIncreaseFont,
                            onDecreaseFont = onDecreaseFont,
                            onOpenVoiceSheet = onOpenVoiceSheet
                        )
                    }
                }

                itemsIndexed(filteredBattles, key = { _, b -> b.id }) { _, b ->
                    val isPlayingThis = isAudioPlaying && activePlayingItemId == "battle_${b.id}"
                    ScreenshotListPillRow(
                        titleAr = b.nameAr,
                        subtitleAr = DigitFormatter.format("${b.yearH} هـ • ${b.leaderMuslims}", digitType),
                        isHighlighted = isPlayingThis,
                        onClick = { selectedBattle = b },
                        modifier = Modifier.testTag("islamic_info_battle_card_${b.id}")
                    )
                }
            }
        }
    }
}
