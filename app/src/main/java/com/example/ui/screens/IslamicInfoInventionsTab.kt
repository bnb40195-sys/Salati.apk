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
import com.example.ui.components.ArticleDetailSection
import com.example.ui.components.FullScreenArticleModalReader
import com.example.ui.components.ReaderZoomBar
import com.example.ui.components.ScreenshotListPillRow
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
        val invIdx = filteredInventions.indexOfFirst { it.id == inv.id }.coerceAtLeast(0)
        val isPlayingThis = isAudioPlaying && activePlayingItemId == "invention_${inv.id}"
        val shareText = readerQueue.getOrNull(invIdx)?.sharePayload
            ?: "${inv.nameAr}\nالمبتكر: ${inv.inventorAr}\n\n${inv.howItWorksAr}\n\nالأثر العالمي: ${inv.impactAr}"

        FullScreenArticleModalReader(
            titleAr = inv.nameAr,
            subtitleAr = "المبتكر: ${inv.inventorAr} • ${inv.placeAndEraAr}",
            badgeAr = inv.fieldAr,
            bodyAr = inv.howItWorksAr,
            sections = listOf(
                ArticleDetailSection("الأثر العالمي والحضاري", inv.impactAr, highlightAccent = true)
            ),
            sharePayload = shareText,
            digitType = digitType,
            fontFamily = fontFamily,
            fontSizeDelta = fontSizeDelta,
            isPlaying = isPlayingThis,
            onPlayPause = { onPlayPauseItem(readerQueue, invIdx, inv) },
            onIncreaseFont = onIncreaseFont,
            onDecreaseFont = onDecreaseFont,
            onPrevious = if (invIdx > 0) ({ selectedInvention = filteredInventions[invIdx - 1] }) else null,
            onNext = if (invIdx < filteredInventions.lastIndex) ({ selectedInvention = filteredInventions[invIdx + 1] }) else null,
            previousLabel = "الاختراع السابق",
            nextLabel = "الاختراع التالي",
            onLaunchAudioPlayer = null,
            onBack = { selectedInvention = null },
            testTagPrefix = "invention_${inv.id}"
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
