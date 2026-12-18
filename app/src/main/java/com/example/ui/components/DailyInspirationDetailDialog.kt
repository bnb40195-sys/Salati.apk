package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.local.DailyInspirationDataset
import com.example.data.local.DailyInspirationType
import com.example.data.services.DigitFormatter
import com.example.data.services.ReminderDeepLink
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent
import kotlinx.coroutines.delay

@Composable
fun DailyInspirationDetailDialog(
    type: DailyInspirationType,
    initialItemId: String? = null,
    digitType: String = "western",
    onSpeakText: (String) -> Unit = {},
    onStopSpeaking: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val items = remember(type) { DailyInspirationDataset.getListForType(type) }
    val initialIndex = remember(type, initialItemId) {
        val byId = if (!initialItemId.isNullOrBlank()) items.indexOfFirst { it.id == initialItemId } else -1
        if (byId >= 0) {
            byId
        } else {
            val today = DailyInspirationDataset.getTodayItem(type)
            items.indexOfFirst { it.id == today.id }.coerceAtLeast(0)
        }
    }

    var currentIndex by remember(type, initialItemId) { mutableIntStateOf(initialIndex) }
    var isSpeaking by remember(type, initialItemId) { mutableStateOf(false) }
    var isCopied by remember { mutableStateOf(false) }

    val item = items.getOrNull(currentIndex) ?: DailyInspirationDataset.getTodayItem(type)
    val amiriFont = remember { FontFamily(Font(R.font.amiri)) }

    val accentColor: Color = when (type) {
        DailyInspirationType.AYAH -> EmeraldLight
        DailyInspirationType.HADITH -> GoldAccent
        DailyInspirationType.QUOTE -> MaterialTheme.colorScheme.tertiary
        DailyInspirationType.WISDOM -> MaterialTheme.colorScheme.secondary
    }
    val typeIcon: ImageVector = when (type) {
        DailyInspirationType.AYAH -> Icons.Filled.MenuBook
        DailyInspirationType.HADITH -> Icons.Filled.Mosque
        DailyInspirationType.QUOTE -> Icons.Filled.FormatQuote
        DailyInspirationType.WISDOM -> Icons.Filled.Lightbulb
    }
    val sourceLabel = when (type) {
        DailyInspirationType.AYAH -> "السورة والآية"
        DailyInspirationType.HADITH -> "التخريج والمصدر"
        DailyInspirationType.QUOTE -> "القائل"
        DailyInspirationType.WISDOM -> "التصنيف"
    }
    val reflectionLabel = when (type) {
        DailyInspirationType.AYAH -> "التدبر والفائدة"
        DailyInspirationType.HADITH -> "الفائدة من الحديث"
        DailyInspirationType.QUOTE -> "المعنى والفائدة"
        DailyInspirationType.WISDOM -> "العبرة والفائدة"
    }
    val usesScriptFont = type == DailyInspirationType.AYAH || type == DailyInspirationType.HADITH

    LaunchedEffect(isCopied) {
        if (isCopied) {
            delay(1800)
            isCopied = false
        }
    }

    DisposableEffect(Unit) {
        onDispose { onStopSpeaking() }
    }

    val fullFormattedText = remember(item, digitType) {
        buildString {
            append(type.titleAr)
            append(" — ")
            append(item.titleAr)
            append("\n\n")
            append(ReminderDeepLink.formatFullDailyBody(item, digitType))
        }
    }

    Dialog(
        onDismissRequest = {
            onStopSpeaking()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .widthIn(max = 560.dp)
                    .heightIn(max = 680.dp)
                    .testTag("daily_inspiration_detail_dialog"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.65f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = accentColor.copy(alpha = 0.16f),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = typeIcon,
                                        contentDescription = type.titleAr,
                                        tint = accentColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = type.titleAr,
                                    color = accentColor,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = DigitFormatter.format(
                                        "${currentIndex + 1} / ${items.size} • ${type.subtitleAr}",
                                        digitType
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                onStopSpeaking()
                                onDismiss()
                            },
                            modifier = Modifier.testTag("daily_detail_close_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "إغلاق",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Scrollable full content
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = DigitFormatter.format(item.titleAr, digitType),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Full primary text card
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = accentColor.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = DigitFormatter.format(item.textAr, digitType),
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = if (usesScriptFont) 21.sp else 17.sp,
                                lineHeight = if (usesScriptFont) 36.sp else 29.sp,
                                fontWeight = if (usesScriptFont) FontWeight.Medium else FontWeight.SemiBold,
                                fontFamily = if (usesScriptFont) amiriFont else MaterialTheme.typography.bodyLarge.fontFamily,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 20.dp)
                                    .testTag("daily_detail_text")
                            )
                        }

                        // Reference / source card
                        if (item.referenceAr.isNotBlank()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "$sourceLabel:",
                                        color = accentColor,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = DigitFormatter.format(item.referenceAr, digitType),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("daily_detail_reference")
                                    )
                                }
                            }
                        }

                        // Full reflection / explanation card
                        if (item.reflectionAr.isNotBlank()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .background(accentColor.copy(alpha = 0.16f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.AutoAwesome,
                                                contentDescription = null,
                                                tint = accentColor,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                        Text(
                                            text = reflectionLabel,
                                            color = accentColor,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = DigitFormatter.format(item.reflectionAr, digitType),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 14.sp,
                                        lineHeight = 23.sp,
                                        modifier = Modifier.testTag("daily_detail_reflection")
                                    )
                                }
                            }
                        }
                    }

                    // Listen / Copy / Share actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (isSpeaking) {
                                    onStopSpeaking()
                                    isSpeaking = false
                                } else {
                                    isSpeaking = true
                                    onSpeakText("${type.titleAr}. ${item.titleAr}. ${item.textAr}. ${item.referenceAr}. ${item.reflectionAr}")
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentColor,
                                contentColor = Color.Black
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .heightIn(min = 48.dp)
                                .testTag("daily_detail_speak_btn")
                        ) {
                            Icon(
                                imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                                contentDescription = if (isSpeaking) "إيقاف القراءة" else "استماع",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isSpeaking) "إيقاف" else "استماع",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        FilledTonalButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                clipboard?.setPrimaryClip(ClipData.newPlainText(type.titleAr, fullFormattedText))
                                isCopied = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("daily_detail_copy_btn")
                        ) {
                            Icon(
                                imageVector = if (isCopied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                contentDescription = "نسخ",
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isCopied) "تم النسخ" else "نسخ",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                val shareSubject = "${type.titleAr}: ${item.titleAr}"
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    setType("text/plain")
                                    putExtra(Intent.EXTRA_SUBJECT, shareSubject)
                                    putExtra(Intent.EXTRA_TEXT, fullFormattedText)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "مشاركة ${type.titleAr}"))
                            },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("daily_detail_share_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = "مشاركة",
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "مشاركة",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Previous / Next browse buttons
                    if (items.size > 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onStopSpeaking()
                                    isSpeaking = false
                                    currentIndex = (currentIndex - 1 + items.size) % items.size
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("daily_detail_prev_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "السابق",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("السابق", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    onStopSpeaking()
                                    isSpeaking = false
                                    currentIndex = (currentIndex + 1) % items.size
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("daily_detail_next_btn")
                            ) {
                                Text("التالي", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "التالي",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
