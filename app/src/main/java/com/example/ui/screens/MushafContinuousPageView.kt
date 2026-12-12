package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.Ayah
import com.example.data.models.ReaderFontsCatalog
import com.example.data.models.Surah
import com.example.data.services.DigitFormatter
import com.example.ui.components.FontSelectorBottomSheet
import com.example.ui.components.ReaderFontAndZoomToolbar
import com.example.ui.theme.GoldAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MushafContinuousPageView(
    surah: Surah,
    allSurahs: List<Surah>,
    loadedAyahs: List<Ayah>,
    isLoadingAyahs: Boolean,
    onLoadNextSurahAyahs: suspend (Int) -> List<Ayah>,
    currentFontSize: Int,
    selectedFontId: String = ReaderFontsCatalog.DEFAULT_FONT_ID,
    readerFontFamily: FontFamily = FontFamily.Default,
    onSelectFontId: (String) -> Unit = {},
    digitType: String = "western",
    listState: LazyListState,
    onBack: () -> Unit,
    onSelectSurah: (Surah) -> Unit,
    onIncreaseFontSize: () -> Unit,
    onDecreaseFontSize: () -> Unit,
    onSwitchToOptionOneCards: () -> Unit,
    onOpenKhatmDua: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showFontSheet by remember { mutableStateOf(false) }
    var isLightPaper by remember { mutableStateOf(false) }

    val nextSurah = remember(surah.number, allSurahs) {
        allSurahs.find { it.number == surah.number + 1 }
    }
    var nextSurahAyahs by remember(nextSurah?.number) { mutableStateOf<List<Ayah>>(emptyList()) }

    LaunchedEffect(nextSurah?.number) {
        nextSurahAyahs = if (nextSurah != null) {
            onLoadNextSurahAyahs(nextSurah.number)
        } else {
            emptyList()
        }
    }

    val bgColor = if (isLightPaper) Color(0xFFF6EFE0) else Color(0xFF0A0A0A)
    val bannerBg = if (isLightPaper) Color(0xFFEADEC4) else Color(0xFF141818)
    val primaryText = if (isLightPaper) Color(0xFF1D170E) else Color.White
    val gold = Color(0xFFD4AF37)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(bgColor)
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("mushaf_continuous_page_view")
        ) {
            // Top bar matching screenshots (Back arrow, Surah Title + السورة رقم X, Settings gear)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp).testTag("mushaf_continuous_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "رجوع",
                        tint = primaryText
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = surah.nameAr,
                        color = primaryText,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = DigitFormatter.format("السورة رقم ${surah.number}", digitType),
                        color = primaryText.copy(alpha = 0.65f),
                        fontSize = 12.sp
                    )
                }

                IconButton(
                    onClick = { showSettingsSheet = true },
                    modifier = Modifier.size(48.dp).testTag("mushaf_continuous_settings_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "إعدادات عرض المصحف",
                        tint = primaryText
                    )
                }
            }

            ReaderFontAndZoomToolbar(
                selectedFontId = selectedFontId,
                fontSizeDelta = currentFontSize - 22,
                fontSizeBadgeText = DigitFormatter.format(currentFontSize, digitType),
                onOpenFontSheet = { showFontSheet = true },
                onIncreaseFont = onIncreaseFontSize,
                onDecreaseFont = onDecreaseFontSize,
                onOpenVoiceSheet = null,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
            )

            if (isLoadingAyahs) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = gold)
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Current Surah Plaque Banner
                    item("banner_${surah.number}") {
                        ContinuousSurahBanner(
                            surahName = surah.nameAr,
                            bannerBg = bannerBg,
                            goldColor = gold,
                            textColor = primaryText
                        )
                    }

                    // Basmalah before Surah (except Al-Fatihah where it's Ayah 1, and At-Tawbah 9)
                    if (surah.number != 1 && surah.number != 9) {
                        item("basmalah_${surah.number}") {
                            Text(
                                text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ",
                                color = primaryText,
                                fontFamily = readerFontFamily,
                                fontSize = (currentFontSize + 2).sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            )
                        }
                    }

                    // Continuous Flowing Ayahs Block
                    item("continuous_text_${surah.number}") {
                        ContinuousFlowingQuranText(
                            ayahs = loadedAyahs,
                            fontSizeSp = currentFontSize,
                            fontFamily = readerFontFamily,
                            digitType = digitType,
                            textColor = primaryText,
                            goldColor = gold,
                            centered = surah.number == 1
                        )
                    }

                    // Seamless Continuation of Next Surah directly below (e.g. البقرة under الفاتحة)
                    if (nextSurah != null && nextSurahAyahs.isNotEmpty()) {
                        item("next_banner_${nextSurah.number}") {
                            Spacer(modifier = Modifier.height(10.dp))
                            ContinuousSurahBanner(
                                surahName = nextSurah.nameAr,
                                bannerBg = bannerBg,
                                goldColor = gold,
                                textColor = primaryText,
                                modifier = Modifier.clickable { onSelectSurah(nextSurah) }
                            )
                        }
                        if (nextSurah.number != 9) {
                            item("next_basmalah_${nextSurah.number}") {
                                Text(
                                    text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ",
                                    color = primaryText,
                                    fontFamily = readerFontFamily,
                                    fontSize = (currentFontSize + 2).sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                )
                            }
                        }
                        item("next_continuous_text_${nextSurah.number}") {
                            val previewAyahs = nextSurahAyahs.take(18)
                            ContinuousFlowingQuranText(
                                ayahs = previewAyahs,
                                fontSizeSp = currentFontSize,
                                fontFamily = readerFontFamily,
                                digitType = digitType,
                                textColor = primaryText,
                                goldColor = gold,
                                centered = false
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = { onSelectSurah(nextSurah) },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                border = BorderStroke(1.dp, gold.copy(alpha = 0.55f)),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = "فتح سورة ${nextSurah.nameAr} كاملة",
                                    color = gold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else if (surah.number == 114) {
                        item("khatm_cta") {
                            Button(
                                onClick = onOpenKhatmDua,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = gold),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("دعاء ختم القرآن الكريم", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    item("bottom_pad") { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }
    }

    if (showSettingsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "خيارات المصحف الشريف",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("حجم الخط (${DigitFormatter.format(currentFontSize, digitType)})", fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = onDecreaseFontSize) { Text("أ-") }
                            OutlinedButton(onClick = onIncreaseFontSize) { Text("أ+") }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ورق المصحف النهاري الدافئ", fontWeight = FontWeight.SemiBold)
                        Switch(checked = isLightPaper, onCheckedChange = { isLightPaper = it })
                    }

                    Button(
                        onClick = {
                            showSettingsSheet = false
                            onSwitchToOptionOneCards()
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("التبديل إلى الخيار 1 (عرض الآيات والتفسير والترجمة)", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                }
            }
        }
    }

    if (showFontSheet) {
        FontSelectorBottomSheet(
            selectedFontId = selectedFontId,
            onSelectFont = { onSelectFontId(it) },
            onDismiss = { showFontSheet = false }
        )
    }
}

@Composable
private fun ContinuousSurahBanner(
    surahName: String,
    bannerBg: Color,
    goldColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bannerBg)
            .border(1.5.dp, goldColor.copy(alpha = 0.75f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cy = size.height / 2f
            val r = 10.dp.toPx()
            drawCircle(color = goldColor.copy(alpha = 0.4f), radius = r, center = Offset(24.dp.toPx(), cy), style = Stroke(1.5.dp.toPx()))
            drawCircle(color = goldColor.copy(alpha = 0.4f), radius = r, center = Offset(size.width - 24.dp.toPx(), cy), style = Stroke(1.5.dp.toPx()))
        }
        Text(
            text = "سُورَةُ $surahName",
            color = textColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ContinuousFlowingQuranText(
    ayahs: List<Ayah>,
    fontSizeSp: Int,
    fontFamily: FontFamily,
    digitType: String,
    textColor: Color,
    goldColor: Color,
    centered: Boolean
) {
    val annotated = remember(ayahs, digitType, textColor, goldColor) {
        buildAnnotatedString {
            ayahs.forEachIndexed { idx, ayah ->
                append(ayah.textAr.trim())
                append(" ")
                val numStr = DigitFormatter.format(ayah.numberInSurah, digitType)
                withStyle(
                    SpanStyle(
                        color = goldColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = (fontSizeSp - 2).coerceAtLeast(14).sp
                    )
                ) {
                    append("\u06DD$numStr")
                }
                if (idx < ayahs.lastIndex) {
                    append("  ")
                }
            }
        }
    }

    Text(
        text = annotated,
        color = textColor,
        fontFamily = fontFamily,
        fontSize = fontSizeSp.sp,
        lineHeight = (fontSizeSp * 1.9f).sp,
        textAlign = if (centered) TextAlign.Center else TextAlign.Justify,
        modifier = Modifier.fillMaxWidth()
    )
}
