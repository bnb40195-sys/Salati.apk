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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.DhikrItem
import com.example.data.services.DigitFormatter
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
    onBackClick: () -> Unit
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val goldColor = GoldAccent

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.30f),
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .drawBehind {
                // Subtle Islamic geometric concentric sanctuary arcs
                val center = Offset(size.width * 0.14f, size.height * 0.28f)
                drawCircle(
                    color = goldColor.copy(alpha = 0.08f),
                    radius = 120.dp.toPx(),
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )
                drawCircle(
                    color = primaryColor.copy(alpha = 0.10f),
                    radius = 85.dp.toPx(),
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
                drawCircle(
                    color = goldColor.copy(alpha = 0.06f),
                    radius = 60.dp.toPx(),
                    center = Offset(size.width * 0.90f, size.height * 0.12f)
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(48.dp)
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

                    if (selectedSide != AthkarMainSide.HAJJ_UMRAH && (isReaderView || searchQuery.isNotBlank())) {
                        IconButton(
                            onClick = onResetVisibleCounts,
                            modifier = Modifier
                                .size(48.dp)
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
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = GoldAccent.copy(alpha = 0.16f),
                        border = BorderStroke(0.7.dp, GoldAccent.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = when (selectedSide) {
                                AthkarMainSide.HAJJ_UMRAH -> "مناسك البيت الحرام"
                                AthkarMainSide.DUAS -> "جوامع الدعاء المأثور"
                                AthkarMainSide.ATHKAR -> "حصن المسلم اليومي"
                            },
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "الأذكار والأدعية والحج والعمرة",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End
                    )
                    if (selectedSide != AthkarMainSide.HAJJ_UMRAH) {
                        val subtitle = if (isReaderView || searchQuery.isNotBlank()) {
                            "${selectedSide.titleAr} • المنجز: $completedCount / $totalCount"
                        } else {
                            "اختر القسم أو الفئة للبدء بالذكر والدعاء"
                        }
                        Text(
                            text = DigitFormatter.format(subtitle, digitType),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }

            // 3-Tab Segmented Sanctuary Bar (الأذكار / الأدعية وحسب الوقت / الحج والعمرة)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AthkarMainSide.entries.forEach { side ->
                        val isSelected = selectedSide == side
                        val sideIcon: ImageVector = when (side) {
                            AthkarMainSide.ATHKAR -> Icons.Filled.AutoAwesome
                            AthkarMainSide.DUAS -> Icons.Filled.VolunteerActivism
                            AthkarMainSide.HAJJ_UMRAH -> Icons.Filled.Mosque
                        }
                        Surface(
                            onClick = { onSelectSide(side) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            border = if (isSelected) BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)) else null,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("athkar_main_side_${side.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = sideIcon,
                                    contentDescription = null,
                                    tint = if (isSelected) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = side.titleAr,
                                    fontSize = 11.5.sp,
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

            if (selectedSide != AthkarMainSide.HAJJ_UMRAH) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp),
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
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchChange("") },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Filled.Clear, contentDescription = "مسح البحث")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            }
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
    val progress = if (itemCount > 0) completedCount.toFloat() / itemCount else 0f

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 114.dp)
            .testTag("athkar_cat_${category.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isAllDone -> EmeraldLight.copy(alpha = 0.10f)
                isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            1.1.dp,
            when {
                isAllDone -> EmeraldLight.copy(alpha = 0.65f)
                isSelected -> GoldAccent
                else -> GoldAccent.copy(alpha = 0.28f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.End
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isAllDone) EmeraldLight.copy(alpha = 0.16f) else GoldAccent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = if (isAllDone) "مكتمل ✓" else DigitFormatter.format("$itemCount", digitType),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isAllDone) EmeraldLight else GoldAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = category.icon, fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = category.titleAr,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = DigitFormatter.format("المنجز: $completedCount من $itemCount", digitType),
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (isAllDone) EmeraldLight else GoldAccent,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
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
    onCopy: () -> Unit
) {
    val isDone = currentCount >= dhikr.targetCount

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dhikr_card_${dhikr.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDone)
                EmeraldLight.copy(alpha = 0.08f)
            else
                MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.1.dp,
            if (isDone) EmeraldLight.copy(alpha = 0.65f) else GoldAccent.copy(alpha = 0.32f)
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (currentCount > 0) {
                                IconButton(
                                    onClick = onReset,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.RotateLeft,
                                        contentDescription = "تصفير",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = onSpeak,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VolumeUp,
                                    contentDescription = "استماع",
                                    tint = GoldAccent,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            IconButton(
                                onClick = onCopy,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = if (isCopied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                    contentDescription = "نسخ",
                                    tint = if (isCopied) EmeraldLight else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isDone) EmeraldLight.copy(alpha = 0.18f) else GoldAccent.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = if (isDone) "تم الإكمال ✓" else DigitFormatter.format("التكرار: ${dhikr.targetCount}", digitType),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDone) EmeraldLight else GoldAccent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = DigitFormatter.format(dhikr.textAr, digitType),
                            fontSize = 17.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 31.sp,
                            textAlign = TextAlign.End,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }

                    if (dhikr.benefitAr.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = DigitFormatter.format(
                                    if (dhikr.sourceAr.isNotBlank()) "${dhikr.benefitAr} • [${dhikr.sourceAr}]"
                                    else dhikr.benefitAr,
                                    digitType
                                ),
                                fontSize = 11.5.sp,
                                lineHeight = 18.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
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

                        Text(
                            text = DigitFormatter.format(
                                "المتبقي: ${dhikr.targetCount - currentCount} • المنجز: $currentCount",
                                digitType
                            ),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDone) EmeraldLight else MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
