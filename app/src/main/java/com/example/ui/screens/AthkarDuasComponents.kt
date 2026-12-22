package com.example.ui.screens

import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.DhikrItem
import com.example.data.services.DigitFormatter
import com.example.ui.components.Image1CardActionHeader
import com.example.ui.components.Image1CardSurface
import com.example.ui.components.ScreenshotListPillRow
import com.example.ui.components.ScreenshotRowAccentBlue
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

@Composable
internal fun AthkarSanctuaryHeader(
    selectedSide: AthkarMainSide,
    isReaderView: Boolean,
    searchQuery: String,
    digitType: String,
    completedCount: Int,
    totalCount: Int,
    onSelectSide: (AthkarMainSide) -> Unit,
    onSearchChange: (String) -> Unit,
    onResetVisibleCounts: () -> Unit,
    onBackClick: () -> Unit,
    stickyToolbarContent: (@Composable () -> Unit)? = null
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    var isSearchExpanded by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.22f),
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Compact Top Navigation & Tab Row (Streamlined per Image 3)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f))
                        .testTag("athkar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (selectedSide != AthkarMainSide.HAJJ_UMRAH) {
                    IconButton(
                        onClick = {
                            isSearchExpanded = !isSearchExpanded
                            if (!isSearchExpanded && searchQuery.isNotEmpty()) {
                                onSearchChange("")
                            }
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSearchExpanded || searchQuery.isNotBlank())
                                    GoldAccent.copy(alpha = 0.22f)
                                else
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                            )
                            .testTag("athkar_toggle_search_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "بحث في الأذكار",
                            tint = GoldAccent
                        )
                    }
                }

                if (selectedSide != AthkarMainSide.HAJJ_UMRAH && (isReaderView || searchQuery.isNotBlank())) {
                    IconButton(
                        onClick = onResetVisibleCounts,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.15f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RestartAlt,
                            contentDescription = "إعادة ضبط العداد",
                            tint = GoldAccent
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = selectedSide.titleAr,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // 4-Tab Segmented Sanctuary Bar (الأذكار / الأدعية / حصن المسلم / الحج والعمرة)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    AthkarMainSide.entries.forEach { side ->
                        val isSelected = selectedSide == side
                        val sideIcon: ImageVector = when (side) {
                            AthkarMainSide.ATHKAR -> Icons.Filled.AutoAwesome
                            AthkarMainSide.DUAS -> Icons.Filled.VolunteerActivism
                            AthkarMainSide.HISN_MUSLIM -> Icons.Filled.MenuBook
                            AthkarMainSide.HAJJ_UMRAH -> Icons.Filled.Mosque
                        }
                        val shortLabel = when (side) {
                            AthkarMainSide.HAJJ_UMRAH -> "الحج"
                            else -> side.titleAr
                        }
                        Surface(
                            onClick = { onSelectSide(side) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            border = if (isSelected) BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)) else null,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("athkar_main_side_${side.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 3.dp, vertical = 5.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = sideIcon,
                                    contentDescription = side.titleAr,
                                    tint = if (isSelected) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = shortLabel,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (selectedSide != AthkarMainSide.HAJJ_UMRAH && (isSearchExpanded || searchQuery.isNotBlank())) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    placeholder = {
                        Text(
                            text = "ابحث عن ذكر أو دعاء أو مصدر...",
                            fontSize = 12.5.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "بحث",
                            tint = GoldAccent
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                onSearchChange("")
                                isSearchExpanded = false
                            },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(Icons.Filled.Clear, contentDescription = "إغلاق البحث")
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            }

            // Image-3 Toolbar shown across Athkar, Duas, AND Hajj & Umrah
            stickyToolbarContent?.invoke()
        }
    }
}

@Composable
internal fun AthkarCategoryHubCard(
    category: AthkarSubCategory,
    itemCount: Int,
    completedCount: Int,
    isSelected: Boolean,
    digitType: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAllDone = itemCount > 0 && completedCount >= itemCount
    val progress = if (itemCount > 0) (completedCount.toFloat() / itemCount).coerceIn(0f, 1f) else 0f

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isSelected || isAllDone) 1.3.dp else 1.dp,
            color = when {
                isAllDone -> EmeraldLight.copy(alpha = 0.7f)
                isSelected -> GoldAccent.copy(alpha = 0.7f)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .testTag("athkar_cat_${category.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "فتح القسم",
                tint = if (isAllDone) EmeraldLight else GoldAccent,
                modifier = Modifier.size(18.dp)
            )

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = category.titleAr,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .width(78.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (isAllDone) EmeraldLight else GoldAccent,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Text(
                        text = DigitFormatter.format("$completedCount / $itemCount", digitType),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isAllDone) EmeraldLight else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = (if (isAllDone) EmeraldLight else MaterialTheme.colorScheme.primary).copy(alpha = 0.16f),
                border = BorderStroke(1.dp, (if (isAllDone) EmeraldLight else GoldAccent).copy(alpha = 0.45f)),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = category.icon,
                        fontSize = 20.sp
                    )
                }
            }
        }
    }
}

@Composable
internal fun AthkarDhikrCard(
    dhikr: DhikrItem,
    currentCount: Int,
    isCopied: Boolean,
    digitType: String,
    vibrator: Vibrator?,
    onIncrement: (Int) -> Unit,
    onReset: () -> Unit,
    onSpeak: () -> Unit,
    onCopy: () -> Unit,
    fontFamily: FontFamily = FontFamily.Default,
    fontSizeDelta: Int = 0,
    isPlaying: Boolean = false,
    onShare: (() -> Unit)? = null
) {
    val isDone = currentCount >= dhikr.targetCount

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dhikr_card_${dhikr.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDone)
                Color(0xFF102A22)
            else
                Image1CardSurface
        ),
        border = BorderStroke(
            1.1.dp,
            when {
                isPlaying -> EmeraldLight.copy(alpha = 0.78f)
                isDone -> EmeraldLight.copy(alpha = 0.65f)
                else -> Color.White.copy(alpha = 0.14f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image1CardActionHeader(
                        isPlaying = isPlaying,
                        isCopied = isCopied,
                        onPlayPause = onSpeak,
                        onShare = { onShare?.invoke() ?: onCopy() },
                        onCopy = onCopy,
                        trailingBadgeText = if (isDone) "تم الإكمال ✓" else DigitFormatter.format("التكرار: ${dhikr.targetCount}", digitType)
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.04f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = DigitFormatter.format(dhikr.textAr, digitType),
                            fontFamily = fontFamily,
                            fontSize = (18 + fontSizeDelta).coerceIn(13, 30).sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            lineHeight = (31 + fontSizeDelta).coerceIn(22, 46).sp,
                            textAlign = TextAlign.End,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }

                    if (dhikr.benefitAr.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.05f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = DigitFormatter.format(
                                    if (dhikr.sourceAr.isNotBlank()) "${dhikr.benefitAr} • [${dhikr.sourceAr}]"
                                    else dhikr.benefitAr,
                                    digitType
                                ),
                                fontFamily = fontFamily,
                                fontSize = (12 + (fontSizeDelta / 2)).coerceIn(11, 20).sp,
                                lineHeight = (19 + (fontSizeDelta / 2)).coerceIn(17, 30).sp,
                                color = Color.White.copy(alpha = 0.78f),
                                textAlign = TextAlign.End,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                if (currentCount < dhikr.targetCount) {
                                    val next = currentCount + 1
                                    onIncrement(next)
                                    try {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                            val duration = if (next >= dhikr.targetCount) 150L else 40L
                                            vibrator?.vibrate(
                                                VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE)
                                            )
                                        } else {
                                            @Suppress("DEPRECATION")
                                            vibrator?.vibrate(40)
                                        }
                                    } catch (_: Exception) {
                                    }
                                }
                            },
                            enabled = !isDone,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDone) EmeraldLight else MaterialTheme.colorScheme.primary
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("count_dhikr_${dhikr.id}")
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Filled.Check else Icons.Filled.TouchApp,
                                contentDescription = null,
                                tint = if (isDone) Color.Black else GoldAccent,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isDone) "تمت القراءة" else DigitFormatter.format("سبّح (${dhikr.targetCount - currentCount})", digitType),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDone) Color.Black else Color.White
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (currentCount > 0) {
                                IconButton(onClick = onReset, modifier = Modifier.size(36.dp)) {
                                    Icon(
                                        imageVector = Icons.Filled.RotateLeft,
                                        contentDescription = "تصفير",
                                        tint = Color.White.copy(alpha = 0.75f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = DigitFormatter.format(
                                    "المتبقي: ${dhikr.targetCount - currentCount} • المنجز: $currentCount",
                                    digitType
                                ),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDone) EmeraldLight else Color.White.copy(alpha = 0.72f)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .fillMaxHeight()
                        .background(
                            Brush.verticalGradient(
                                if (isDone) listOf(EmeraldLight, GoldAccent)
                                else listOf(GoldAccent, MaterialTheme.colorScheme.primary)
                            )
                        )
                )
            }
        }
    }
}
