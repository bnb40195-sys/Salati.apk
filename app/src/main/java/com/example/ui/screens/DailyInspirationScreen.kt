package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DailyInspirationDataset
import com.example.data.local.DailyInspirationType
import com.example.data.services.DigitFormatter
import com.example.ui.components.DailyInspirationDetailDialog
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

private data class DailyReminderCardMeta(
    val type: DailyInspirationType,
    val titleAr: String,
    val subtitleAr: String,
    val icon: ImageVector,
    val accentColor: Color
)

@Composable
fun DailyInspirationScreen(
    digitType: String = "western",
    ayahEnabled: Boolean = true,
    quoteEnabled: Boolean = true,
    wisdomEnabled: Boolean = true,
    hadithEnabled: Boolean = true,
    notificationTime: String,
    ayahTime: String = notificationTime,
    quoteTime: String = notificationTime,
    wisdomTime: String = notificationTime,
    hadithTime: String = notificationTime,
    onToggleTypeNotification: (DailyInspirationType, Boolean) -> Unit = { _, _ -> },
    onUpdateNotificationTime: (String) -> Unit,
    onUpdateTypeTime: (DailyInspirationType, String) -> Unit = { _, t -> onUpdateNotificationTime(t) },
    onSendTestNotification: (DailyInspirationType) -> Unit = {},
    onSpeakText: (String) -> Unit = {},
    onStopSpeaking: () -> Unit = {},
    onBack: () -> Unit = {},
    showHeader: Boolean = true,
    focusedType: DailyInspirationType? = null,
    focusedItemId: String? = null,
    focusNonce: Long = 0L,
    onConsumeFocus: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (showHeader) {
        BackHandler(onBack = onBack)
    }

    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var editingType by remember { mutableStateOf<DailyInspirationType?>(null) }
    var manualHourInput by remember { mutableStateOf("08") }
    var manualMinInput by remember { mutableStateOf("00") }
    var activeDetailType by remember { mutableStateOf<DailyInspirationType?>(null) }
    var activeDetailItemId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(focusNonce, focusedType, focusedItemId) {
        if (focusNonce > 0L && focusedType != null) {
            activeDetailType = focusedType
            activeDetailItemId = focusedItemId
            onConsumeFocus()
        }
    }

    val timeOptions = remember { listOf("06:00", "08:00", "12:00", "16:30", "20:00") }

    val reminderMetas = remember {
        listOf(
            DailyReminderCardMeta(
                type = DailyInspirationType.AYAH,
                titleAr = "آية اليوم",
                subtitleAr = "إشعار يومي تلقائي بآية قرآنية مختارة",
                icon = Icons.Filled.MenuBook,
                accentColor = EmeraldLight
            ),
            DailyReminderCardMeta(
                type = DailyInspirationType.HADITH,
                titleAr = "حديث اليوم",
                subtitleAr = "إشعار يومي تلقائي بحديث نبوي شريف",
                icon = Icons.Filled.Mosque,
                accentColor = GoldAccent
            ),
            DailyReminderCardMeta(
                type = DailyInspirationType.QUOTE,
                titleAr = "مقولة اليوم",
                subtitleAr = "إشعار يومي تلقائي بمقولة إيمانية ملهمة",
                icon = Icons.Filled.FormatQuote,
                accentColor = Color(0xFF38BDF8)
            ),
            DailyReminderCardMeta(
                type = DailyInspirationType.WISDOM,
                titleAr = "حكمة اليوم",
                subtitleAr = "إشعار يومي تلقائي بحكمة وموعظة نافعة",
                icon = Icons.Filled.Lightbulb,
                accentColor = Color(0xFFF59E0B)
            )
        )
    }

    fun getCurrentTimeForType(type: DailyInspirationType): String = when (type) {
        DailyInspirationType.AYAH -> ayahTime
        DailyInspirationType.HADITH -> hadithTime
        DailyInspirationType.QUOTE -> quoteTime
        DailyInspirationType.WISDOM -> wisdomTime
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .then(
                    if (showHeader) Modifier.statusBarsPadding().navigationBarsPadding()
                    else Modifier
                )
                .testTag("daily_inspiration_screen")
        ) {
            if (showHeader) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.background)
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = {
                            onStopSpeaking()
                            onBack()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("daily_inspiration_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع",
                            tint = GoldAccent
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "التذكير اليومي التلقائي",
                            color = GoldAccent,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "تخصيص وقت مستقل لكل تذكير تلقائي",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.size(48.dp))
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Automatic status banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.2.dp, EmeraldLight.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = EmeraldLight.copy(alpha = 0.18f),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = "التذكير اليومي التلقائي",
                                    tint = EmeraldLight
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "توقيت مستقل لكل تذكير يومي",
                                color = EmeraldLight,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "تعمل التذكيرات الأربعة تلقائياً كل يوم، ويمكنك ضبط وقت كل تذكير أو الضغط على أي بطاقة لعرض النص والمصدر والفائدة كاملة.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }

                if (feedbackMessage != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = feedbackMessage ?: "",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // 4 Independent Time Cards — one per reminder type
                reminderMetas.forEach { meta ->
                    val currentTypeTime = getCurrentTimeForType(meta.type)
                    val todayItem = remember(meta.type) { DailyInspirationDataset.getTodayItem(meta.type) }
                    val openFullDetail = {
                        activeDetailType = meta.type
                        activeDetailItemId = todayItem.id
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("daily_type_card_${meta.type.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.2.dp, meta.accentColor.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = openFullDetail)
                                    .padding(vertical = 2.dp),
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
                                        color = meta.accentColor.copy(alpha = 0.16f),
                                        modifier = Modifier.size(42.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = meta.icon,
                                                contentDescription = meta.titleAr,
                                                tint = meta.accentColor,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = meta.titleAr,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = meta.subtitleAr,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = meta.accentColor.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, meta.accentColor.copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AccessTime,
                                            contentDescription = null,
                                            tint = meta.accentColor,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = DigitFormatter.format(currentTypeTime, digitType),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = meta.accentColor
                                        )
                                    }
                                }
                            }

                            // Clickable preview of today's content — opens full dialog
                            Surface(
                                onClick = openFullDetail,
                                shape = RoundedCornerShape(12.dp),
                                color = meta.accentColor.copy(alpha = 0.09f),
                                border = BorderStroke(1.dp, meta.accentColor.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("daily_open_full_${meta.type.id}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = DigitFormatter.format(todayItem.titleAr, digitType),
                                            color = meta.accentColor,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "عرض كامل",
                                            color = meta.accentColor,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Text(
                                        text = DigitFormatter.format(todayItem.textAr, digitType),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 12.5.sp,
                                        lineHeight = 19.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = DigitFormatter.format(todayItem.referenceAr, digitType),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Quick time presets + Manual custom time button for THIS type
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                timeOptions.forEach { t ->
                                    val isSel = currentTypeTime == t
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                onUpdateTypeTime(meta.type, t)
                                                feedbackMessage = "تم تحديد وقت ${meta.titleAr}: ${DigitFormatter.format(t, digitType)}"
                                            }
                                            .testTag("daily_time_${meta.type.id}_$t"),
                                        color = if (isSel) meta.accentColor else MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                            Text(
                                                text = DigitFormatter.format(t, digitType),
                                                color = if (isSel) Color.Black else MaterialTheme.colorScheme.onSurface,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        val parts = currentTypeTime.split(":")
                                        manualHourInput = DigitFormatter.format(parts.getOrNull(0) ?: "08", "western")
                                        manualMinInput = DigitFormatter.format(parts.getOrNull(1) ?: "00", "western")
                                        editingType = meta.type
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    border = BorderStroke(1.dp, meta.accentColor.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("daily_manual_time_${meta.type.id}_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = "تخصيص وقت ${meta.titleAr}",
                                        tint = meta.accentColor,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "مخصص",
                                        color = meta.accentColor,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val activeEditingMeta = editingType?.let { t -> reminderMetas.find { it.type == t } }
    if (editingType != null && activeEditingMeta != null) {
        AlertDialog(
            onDismissRequest = { editingType = null },
            title = {
                Text(
                    text = "تخصيص وقت: ${activeEditingMeta.titleAr}",
                    fontWeight = FontWeight.Bold,
                    color = activeEditingMeta.accentColor
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = DigitFormatter.format("اكتب الساعة (00-23) والدقيقة (00-59):", digitType),
                        fontSize = 12.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = manualHourInput,
                            onValueChange = { raw ->
                                manualHourInput = DigitFormatter.format(raw, "western").filter { it.isDigit() }.take(2)
                            },
                            label = { Text("الساعة") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .width(86.dp)
                                .testTag("daily_manual_hour_input"),
                            singleLine = true
                        )
                        Text(text = " : ", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = manualMinInput,
                            onValueChange = { raw ->
                                manualMinInput = DigitFormatter.format(raw, "western").filter { it.isDigit() }.take(2)
                            },
                            label = { Text("الدقيقة") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .width(86.dp)
                                .testTag("daily_manual_minute_input"),
                            singleLine = true
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val hInt = (manualHourInput.toIntOrNull() ?: 8).coerceIn(0, 23)
                        val mInt = (manualMinInput.toIntOrNull() ?: 0).coerceIn(0, 59)
                        val formatted = "${hInt.toString().padStart(2, '0')}:${mInt.toString().padStart(2, '0')}"
                        val targetType = editingType!!
                        onUpdateTypeTime(targetType, formatted)
                        feedbackMessage = "تم حفظ وقت ${activeEditingMeta.titleAr}: ${DigitFormatter.format(formatted, digitType)}"
                        editingType = null
                    },
                    modifier = Modifier.testTag("daily_manual_time_save_btn")
                ) {
                    Text("حفظ التوقيت")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingType = null }) {
                    Text("إلغاء")
                }
            }
        )
    }

    val detailType = activeDetailType
    if (detailType != null) {
        DailyInspirationDetailDialog(
            type = detailType,
            initialItemId = activeDetailItemId,
            digitType = digitType,
            onSpeakText = onSpeakText,
            onStopSpeaking = onStopSpeaking,
            onDismiss = {
                activeDetailType = null
                activeDetailItemId = null
            }
        )
    }
}
