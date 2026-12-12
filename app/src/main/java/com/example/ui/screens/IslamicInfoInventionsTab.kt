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
import com.example.data.models.InventionInfo
import com.example.data.models.ReaderPlayableItem
import com.example.data.models.toInventionReaderItems
import com.example.data.services.DigitFormatter
import com.example.ui.components.Image1CardActionHeader
import com.example.ui.components.Image1CardSurface
import com.example.ui.components.ReaderFontAndZoomToolbar
import com.example.ui.components.ScreenshotListPillRow
import com.example.ui.components.ScreenshotRowAccentBlue
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

@Composable
internal fun IslamicInfoInventionsTab(
    inventions: List<InventionInfo>,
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
    onPlayPauseItem: (List<ReaderPlayableItem>, Int, InventionInfo) -> Unit,
    onOpenFontSheet: () -> Unit,
    onIncreaseFont: () -> Unit,
    onDecreaseFont: () -> Unit,
    onOpenVoiceSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var selectedField by remember { mutableStateOf("الكل") }
    var selectedInvention by remember { mutableStateOf<InventionInfo?>(null) }
    var copiedId by remember { mutableStateOf<String?>(null) }

    val fieldChips = remember(inventions) {
        listOf("الكل") + inventions.map { it.fieldAr }.distinct()
    }

    val filteredInventions = remember(inventions, searchQuery, selectedField) {
        inventions.filter { inv ->
            val fieldMatch = selectedField == "الكل" || inv.fieldAr == selectedField
            val queryMatch = searchQuery.isBlank() ||
                inv.nameAr.contains(searchQuery, ignoreCase = true) ||
                inv.inventorAr.contains(searchQuery, ignoreCase = true) ||
                inv.howItWorksAr.contains(searchQuery, ignoreCase = true) ||
                inv.impactAr.contains(searchQuery, ignoreCase = true)
            fieldMatch && queryMatch
        }
    }

    val readerQueue = remember(filteredInventions) {
        filteredInventions.toInventionReaderItems()
    }

    selectedInvention?.let { inv ->
        BackHandler { selectedInvention = null }
        val invIdx = filteredInventions.indexOfFirst { it.id == inv.id }.coerceAtLeast(0)
        val isPlayingThis = isAudioPlaying && activePlayingItemId == "invention_${inv.id}"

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
                    onClick = { onLaunchFullscreenQueue(readerQueue, invIdx) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f))
                ) {
                    Icon(Icons.Filled.MenuBook, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("المشغل الكامل", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                }

                TextButton(onClick = { selectedInvention = null }) {
                    Text("قائمة الاختراعات", color = ScreenshotRowAccentBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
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
                        isCopied = copiedId == inv.id,
                        onPlayPause = { onPlayPauseItem(readerQueue, invIdx, inv) },
                        onShare = {
                            val shareText = readerQueue.getOrNull(invIdx)?.sharePayload ?: inv.howItWorksAr
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, DigitFormatter.format(shareText, digitType))
                            }
                            context.startActivity(Intent.createChooser(intent, "مشاركة"))
                        },
                        onCopy = {
                            val copyText = readerQueue.getOrNull(invIdx)?.sharePayload ?: inv.howItWorksAr
                            clipboardManager.setText(AnnotatedString(DigitFormatter.format(copyText, digitType)))
                            copiedId = inv.id
                        },
                        trailingBadgeText = inv.fieldAr
                    )

                    Text(
                        text = inv.nameAr,
                        fontFamily = fontFamily,
                        fontSize = (20 + (fontSizeDelta / 2)).coerceIn(16, 28).sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GoldAccent,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = DigitFormatter.format("المبتكر: ${inv.inventorAr} • ${inv.placeAndEraAr}", digitType),
                        fontFamily = fontFamily,
                        fontSize = (13 + (fontSizeDelta / 3)).coerceIn(11, 19).sp,
                        color = Color.White.copy(alpha = 0.78f),
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )

                    HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

                    Text(
                        text = "كيف يعمل والأساس العلمي:",
                        fontFamily = fontFamily,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldLight,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = DigitFormatter.format(inv.howItWorksAr, digitType),
                        fontFamily = fontFamily,
                        fontSize = (16 + fontSizeDelta).coerceIn(13, 28).sp,
                        lineHeight = (27 + fontSizeDelta).coerceIn(21, 44).sp,
                        color = Color.White,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldLight.copy(alpha = 0.12f),
                        border = BorderStroke(0.8.dp, EmeraldLight.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "الأثر العالمي والحضاري:",
                                fontFamily = fontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldLight
                            )
                            Text(
                                text = DigitFormatter.format(inv.impactAr, digitType),
                                fontFamily = fontFamily,
                                fontSize = (14 + fontSizeDelta).coerceIn(12, 26).sp,
                                lineHeight = (24 + fontSizeDelta).coerceIn(20, 40).sp,
                                color = Color.White.copy(alpha = 0.92f),
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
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
                items(fieldChips) { field ->
                    val isSelected = selectedField == field
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedField = field },
                        label = { Text(field, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) }
                    )
                }
            }
        }

        if (filteredInventions.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "لا توجد اختراعات مطابقة للبحث",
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
                    item(key = "inventions_banner_toolbar") {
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

                itemsIndexed(filteredInventions, key = { _, inv -> inv.id }) { _, inv ->
                    val isPlayingThis = isAudioPlaying && activePlayingItemId == "invention_${inv.id}"
                    ScreenshotListPillRow(
                        titleAr = inv.nameAr,
                        subtitleAr = DigitFormatter.format("${inv.inventorAr} • ${inv.fieldAr}", digitType),
                        isHighlighted = isPlayingThis,
                        onClick = { selectedInvention = inv },
                        modifier = Modifier.testTag("invention_card_${inv.id}")
                    )
                }
            }
        }
    }
}
