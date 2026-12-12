package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.data.models.ReaderFontOption
import com.example.data.models.ReaderFontsCatalog
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

val CardActionPlayTerracotta = Color(0xFF2B2D33)
val Image1CardSurface = Color(0xFF1B1B1D)
val Image2BannerSurface = Color(0xFF18181A)
val Image2BannerBorder = Color.White.copy(alpha = 0.16f)

/**
 * Compact Font Family ("نوع الخط") and Zoom ("A+" / "A-") bar modeled after Image 1,
 * with an optional Voice Selector pill when applicable.
 */
@Composable
fun ReaderFontAndZoomToolbar(
    selectedFontId: String,
    fontSizeDelta: Int,
    activeVoiceNameAr: String = "",
    onOpenFontSheet: () -> Unit,
    onIncreaseFont: () -> Unit,
    onDecreaseFont: () -> Unit,
    onOpenVoiceSheet: (() -> Unit)? = null,
    fontSizeBadgeText: String? = null,
    modifier: Modifier = Modifier
) {
    val activeFontOption = remember(selectedFontId) {
        ReaderFontsCatalog.getFontOptionOrDefault(selectedFontId)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF17191D),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        modifier = modifier.fillMaxWidth()
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left cluster: A- and A+ buttons
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Surface(
                        onClick = onDecreaseFont,
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                        modifier = Modifier
                            .heightIn(min = 42.dp)
                            .testTag("toolbar_font_decrease")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 11.dp)) {
                            Text("A-", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    Surface(
                        onClick = onIncreaseFont,
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                        modifier = Modifier
                            .heightIn(min = 42.dp)
                            .testTag("toolbar_font_increase")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 11.dp)) {
                            Text("A+", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    val badge = fontSizeBadgeText ?: if (fontSizeDelta != 0) {
                        if (fontSizeDelta > 0) "+$fontSizeDelta" else "$fontSizeDelta"
                    } else null
                    if (!badge.isNullOrBlank()) {
                        Text(
                            text = badge,
                            fontSize = 10.5.sp,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Middle + Right: Font Type Pill & Optional Active Voice Pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Surface(
                        onClick = onOpenFontSheet,
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .heightIn(min = 42.dp)
                            .testTag("toolbar_font_family_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TextFields,
                                contentDescription = "نوع الخط",
                                tint = GoldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "نوع الخط: ${activeFontOption.titleAr.replace("الخط ", "").replace("خط ", "")}",
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (onOpenVoiceSheet != null) {
                        Surface(
                            onClick = onOpenVoiceSheet,
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                            modifier = Modifier
                                .heightIn(min = 42.dp)
                                .testTag("toolbar_voice_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RecordVoiceOver,
                                    contentDescription = "تغيير الصوت",
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                if (activeVoiceNameAr.isNotBlank()) {
                                    Text(
                                        text = activeVoiceNameAr,
                                        color = Color.White,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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

/**
 * Card header action strip modeled after Image 1:
 * Rounded-square terracotta Play/Pause button on the right, paired with Share ("مشاركة")
 * and Copy ("نسخ") dark pills, plus an optional trailing badge/counter.
 */
@Composable
fun Image1CardActionHeader(
    isPlaying: Boolean,
    isCopied: Boolean,
    onPlayPause: () -> Unit,
    onShare: () -> Unit,
    onCopy: () -> Unit,
    trailingBadgeText: String? = null,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!trailingBadgeText.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                    ) {
                        Text(
                            text = trailingBadgeText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                        )
                    }
                }

                // Copy pill ("نسخ")
                Surface(
                    onClick = onCopy,
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF28282B),
                    border = BorderStroke(
                        1.dp,
                        if (isCopied) EmeraldLight.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.14f)
                    ),
                    modifier = Modifier.heightIn(min = 42.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isCopied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                            contentDescription = "نسخ",
                            tint = if (isCopied) EmeraldLight else Color.White.copy(alpha = 0.88f),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isCopied) "تم النسخ ✓" else "نسخ",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCopied) EmeraldLight else Color.White
                        )
                    }
                }

                // Share pill ("مشاركة")
                Surface(
                    onClick = onShare,
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF28282B),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier.heightIn(min = 42.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "مشاركة",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "مشاركة",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            // Rounded-square Neutral Play/Pause button on the right
            Surface(
                onClick = onPlayPause,
                shape = RoundedCornerShape(12.dp),
                color = CardActionPlayTerracotta,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "إيقاف مؤقت" else "استماع",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FontSelectorBottomSheet(
    selectedFontId: String,
    onSelectFont: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF17181C),
        contentColor = Color.White,
        dragHandle = { BottomSheetDefaults.DragHandle(color = GoldAccent.copy(alpha = 0.6f)) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = Color.White.copy(alpha = 0.7f))
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "اختيار نوع الخط",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "اختر خط القراءة المفضل لجميع النصوص والأذكار والقصص",
                        fontSize = 11.sp,
                        color = GoldAccent
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ReaderFontsCatalog.presets, key = { it.id }) { option: ReaderFontOption ->
                    val isSelected = option.id == selectedFontId
                    val previewFamily = remember(option.id) { ReaderFontsCatalog.resolveFontFamily(option.id) }
                    Surface(
                        onClick = {
                            onSelectFont(option.id)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) Color.White.copy(alpha = 0.14f) else Color(0xFF22242A),
                        border = BorderStroke(
                            1.1.dp,
                            if (isSelected) GoldAccent.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.1f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("font_option_${option.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isSelected) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "محدد", tint = GoldAccent, modifier = Modifier.size(20.dp))
                                } else {
                                    Spacer(modifier = Modifier.size(20.dp))
                                }
                                Text(
                                    text = option.titleAr,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Text(
                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ • أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
                                fontFamily = previewFamily,
                                fontSize = 15.sp,
                                color = Color.White.copy(alpha = 0.92f),
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = option.subtitleAr,
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.65f),
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

val ScreenshotRowBackground = Color(0xFF18181A)
val ScreenshotRowAccentBlue = Color(0xFF4C9EEB)

/**
 * Sleek dark pill row modeled directly after the user's attached screenshot:
 * - Dark obsidian rounded surface (#18181A)
 * - Vibrant sky-blue vertical edge bar (#4C9EEB) on the visual RIGHT side
 * - Centered bold white Arabic title + optional concise metadata subtitle
 * - Dark circular left-pointing arrow button on the visual LEFT side
 */
@Composable
fun ScreenshotListPillRow(
    titleAr: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitleAr: String? = null,
    accentColor: Color = ScreenshotRowAccentBlue,
    isHighlighted: Boolean = false
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = ScreenshotRowBackground,
        border = if (isHighlighted) BorderStroke(1.2.dp, accentColor.copy(alpha = 0.85f)) else BorderStroke(0.6.dp, Color.White.copy(alpha = 0.06f)),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Visual LEFT: dark circular back-arrow button
                Box(
                    modifier = Modifier
                        .padding(start = 14.dp, top = 12.dp, bottom = 12.dp)
                        .size(34.dp)
                        .background(Color(0xFF070709), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "فتح $titleAr",
                        tint = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Center: Bold white title + optional concise subtitle
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = titleAr,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitleAr.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitleAr,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.62f),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Visual RIGHT: crisp vertical sky-blue accent bar
                Box(
                    modifier = Modifier
                        .width(8.dp)
                        .fillMaxHeight()
                        .background(accentColor)
                )
            }
        }
    }
}
