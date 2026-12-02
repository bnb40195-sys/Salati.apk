package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DailyInspirationDataset
import com.example.data.local.DailyInspirationType
import com.example.data.services.DigitFormatter
import com.example.ui.theme.GoldAccent

@Composable
fun DailyInspirationScreen(
    digitType: String = "western",
    ayahEnabled: Boolean,
    quoteEnabled: Boolean,
    wisdomEnabled: Boolean,
    hadithEnabled: Boolean,
    notificationTime: String,
    ayahTime: String = notificationTime,
    quoteTime: String = notificationTime,
    wisdomTime: String = notificationTime,
    hadithTime: String = notificationTime,
    onToggleTypeNotification: (DailyInspirationType, Boolean) -> Unit,
    onUpdateNotificationTime: (String) -> Unit,
    onUpdateTypeTime: (DailyInspirationType, String) -> Unit = { _, t -> onUpdateNotificationTime(t) },
    onSendTestNotification: (DailyInspirationType) -> Unit,
    onSpeakText: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onBack: () -> Unit,
    showHeader: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (showHeader) {
        BackHandler(onBack = onBack)
    }

    val context = LocalContext.current
    var selectedType by remember { mutableStateOf(DailyInspirationType.AYAH) }
    var dayOffset by remember { mutableStateOf(0) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var showManualTimeDialog by remember { mutableStateOf(false) }
    var editingTypeForTime by remember { mutableStateOf<DailyInspirationType?>(null) }
    var manualHourInput by remember { mutableStateOf("08") }
    var manualMinInput by remember { mutableStateOf("00") }

    val itemsForType = remember(selectedType) { DailyInspirationDataset.getListForType(selectedType) }
    val currentItem = remember(selectedType, dayOffset) {
        DailyInspirationDataset.getTodayItem(selectedType, dayOffset)
    }

    val isEnabledForSelected = when (selectedType) {
        DailyInspirationType.AYAH -> ayahEnabled
        DailyInspirationType.QUOTE -> quoteEnabled
        DailyInspirationType.WISDOM -> wisdomEnabled
        DailyInspirationType.HADITH -> hadithEnabled
    }

    val timeOptions = remember { listOf("06:00", "08:00", "12:30", "17:00", "20:00", "22:00") }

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
                // Header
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
                            text = "قسم التذكير اليومي",
                            color = GoldAccent,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "آية ومقولة وحكمة وحديث كل يوم",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }

                    IconButton(
                        onClick = { onSendTestNotification(selectedType) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("daily_inspiration_quick_notify_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = "إرسال إشعار الآن",
                            tint = GoldAccent
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 4 Category Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DailyInspirationType.entries.forEach { type ->
                        val isSelected = selectedType == type
                        val typeEnabled = when (type) {
                            DailyInspirationType.AYAH -> ayahEnabled
                            DailyInspirationType.QUOTE -> quoteEnabled
                            DailyInspirationType.WISDOM -> wisdomEnabled
                            DailyInspirationType.HADITH -> hadithEnabled
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    selectedType = type
                                    dayOffset = 0
                                }
                                .testTag("daily_tab_${type.id}"),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) GoldAccent else GoldAccent.copy(alpha = 0.25f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = type.titleAr,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (typeEnabled) "إشعار مفعل" else "صامت",
                                    color = if (isSelected) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }

                // Today's Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = GoldAccent.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "${selectedType.titleAr} • ${currentItem.titleAr}",
                                    color = GoldAccent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Text(
                                text = DigitFormatter.format(
                                    "${((itemsForType.indexOf(currentItem) + 1))}/${itemsForType.size}",
                                    digitType
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = DigitFormatter.format(currentItem.textAr, digitType),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 20.sp,
                            lineHeight = 33.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        )

                        Text(
                            text = DigitFormatter.format(currentItem.referenceAr, digitType),
                            color = GoldAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.2f))
                        ) {
                            Text(
                                text = "الفائدة: ${DigitFormatter.format(currentItem.reflectionAr, digitType)}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            )
                        }

                        // Action Buttons Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { dayOffset -= 1 },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("daily_prev_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("السابق", fontSize = 12.sp)
                            }
                            Button(
                                onClick = { onSpeakText("${currentItem.textAr}. ${currentItem.reflectionAr}") },
                                modifier = Modifier
                                    .weight(1.2f)
                                    .heightIn(min = 48.dp)
                                    .testTag("daily_listen_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("استماع", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { dayOffset += 1 },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("daily_next_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("التالي", fontSize = 12.sp)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText(selectedType.titleAr, "${currentItem.textAr}\n${currentItem.referenceAr}"))
                                    feedbackMessage = "تم نسخ ${selectedType.titleAr}"
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("daily_copy_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("نسخ", fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "${selectedType.titleAr}:\n${currentItem.textAr}\n(${currentItem.referenceAr})\n\n${currentItem.reflectionAr}")
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "مشاركة ${selectedType.titleAr}"))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("daily_share_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("مشاركة", fontSize = 12.sp)
                            }
                        }
                    }
                }

                // Notification Preferences Section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Notifications, contentDescription = null, tint = GoldAccent)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "إشعارات التذكير اليومي",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "تفعيل وتجربة إشعارات الآية والمقولة والحكمة والحديث",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = GoldAccent.copy(alpha = 0.15f))

                        // Per-type toggles + manual time edit + instant test button
                        DailyInspirationType.entries.forEach { type ->
                            val enabled = when (type) {
                                DailyInspirationType.AYAH -> ayahEnabled
                                DailyInspirationType.QUOTE -> quoteEnabled
                                DailyInspirationType.WISDOM -> wisdomEnabled
                                DailyInspirationType.HADITH -> hadithEnabled
                            }
                            val typeTime = when (type) {
                                DailyInspirationType.AYAH -> ayahTime
                                DailyInspirationType.QUOTE -> quoteTime
                                DailyInspirationType.WISDOM -> wisdomTime
                                DailyInspirationType.HADITH -> hadithTime
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "إشعار ${type.titleAr}",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${type.subtitleAr} • ${DigitFormatter.format(typeTime, digitType)}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Surface(
                                        onClick = {
                                            val parts = typeTime.split(":")
                                            manualHourInput = DigitFormatter.format(parts.getOrNull(0) ?: "08", "western")
                                            manualMinInput = DigitFormatter.format(parts.getOrNull(1) ?: "00", "western")
                                            editingTypeForTime = type
                                            showManualTimeDialog = true
                                        },
                                        color = GoldAccent.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
                                        modifier = Modifier
                                            .heightIn(min = 36.dp)
                                            .testTag("edit_time_${type.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Edit,
                                                contentDescription = "تعديل وقت ${type.titleAr}",
                                                tint = GoldAccent,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = DigitFormatter.format(typeTime, digitType),
                                                color = GoldAccent,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    TextButton(
                                        onClick = {
                                            onSendTestNotification(type)
                                            feedbackMessage = "تم إرسال إشعار ${type.titleAr}"
                                        },
                                        modifier = Modifier.testTag("test_notif_${type.id}")
                                    ) {
                                        Text("تجربة", color = GoldAccent, fontSize = 12.sp)
                                    }
                                    Switch(
                                        checked = enabled,
                                        onCheckedChange = { onToggleTypeNotification(type, it) },
                                        modifier = Modifier.testTag("switch_notif_${type.id}")
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = GoldAccent.copy(alpha = 0.15f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "وقت التذكير اليومي المفضل (${DigitFormatter.format(notificationTime, digitType)})",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = {
                                    val parts = notificationTime.split(":")
                                    manualHourInput = DigitFormatter.format(parts.getOrNull(0) ?: "08", "western")
                                    manualMinInput = DigitFormatter.format(parts.getOrNull(1) ?: "00", "western")
                                    editingTypeForTime = null
                                    showManualTimeDialog = true
                                },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .testTag("daily_manual_time_all_btn")
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("كتابة توقيت يدوي", color = GoldAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            timeOptions.forEach { t ->
                                val isSel = notificationTime == t
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            onUpdateNotificationTime(t)
                                            feedbackMessage = "تم حفظ وقت الإشعار: ${DigitFormatter.format(t, digitType)}"
                                        }
                                        .testTag("daily_time_$t"),
                                    color = if (isSel) GoldAccent else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                        Text(
                                            text = DigitFormatter.format(t, digitType),
                                            color = if (isSel) Color.Black else MaterialTheme.colorScheme.onSurface,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                DailyInspirationType.entries.forEach { type ->
                                    val on = when (type) {
                                        DailyInspirationType.AYAH -> ayahEnabled
                                        DailyInspirationType.QUOTE -> quoteEnabled
                                        DailyInspirationType.WISDOM -> wisdomEnabled
                                        DailyInspirationType.HADITH -> hadithEnabled
                                    }
                                    if (on) onSendTestNotification(type)
                                }
                                feedbackMessage = "تم إرسال كافة التذكيرات المفعلة إلى شريط الإشعارات"
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("send_all_daily_notifications_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("إرسال جميع التذكيرات المفعلة الآن", fontWeight = FontWeight.Bold)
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
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    if (showManualTimeDialog) {
        val targetType = editingTypeForTime
        AlertDialog(
            onDismissRequest = { showManualTimeDialog = false },
            title = {
                Text(
                    text = if (targetType != null) "توقيت إشعار ${targetType.titleAr} يدوياً"
                    else "تحديد وقت التذكير اليومي يدوياً",
                    fontWeight = FontWeight.Bold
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
                                val cleaned = DigitFormatter.format(raw, "western").filter { it.isDigit() }.take(2)
                                manualHourInput = cleaned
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
                                val cleaned = DigitFormatter.format(raw, "western").filter { it.isDigit() }.take(2)
                                manualMinInput = cleaned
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
                        if (targetType != null) {
                            onUpdateTypeTime(targetType, formatted)
                            feedbackMessage = "تم حفظ وقت ${targetType.titleAr}: ${DigitFormatter.format(formatted, digitType)}"
                        } else {
                            onUpdateNotificationTime(formatted)
                            feedbackMessage = "تم حفظ وقت جميع التذكيرات: ${DigitFormatter.format(formatted, digitType)}"
                        }
                        showManualTimeDialog = false
                    },
                    modifier = Modifier.testTag("daily_manual_time_save_btn")
                ) {
                    Text("حفظ التوقيت")
                }
            },
            dismissButton = {
                TextButton(onClick = { showManualTimeDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}
