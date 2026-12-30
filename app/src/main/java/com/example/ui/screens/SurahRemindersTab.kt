package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.AlertSoundsCatalog
import com.example.data.local.IslamicDataset
import com.example.data.local.SurahReminder
import com.example.data.local.SurahRemindersDefaults
import com.example.data.models.AdhanAudioModel
import com.example.data.services.DigitFormatter
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent
import java.util.Calendar

@Composable
fun SurahRemindersTab(
    reminders: List<SurahReminder>,
    digitType: String,
    adhanAudiosList: List<AdhanAudioModel>,
    onToggleReminder: (SurahReminder, Boolean) -> Unit,
    onEditReminder: (SurahReminder) -> Unit,
    onDeleteReminder: (String) -> Unit,
    onAddReminder: () -> Unit,
    onResetReminders: () -> Unit,
    onPlaySound: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeCount = remember(reminders) { reminders.count { it.isEnabled } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
            .testTag("surah_reminders_tab"),
        contentPadding = PaddingValues(top = 10.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, EmeraldLight.copy(alpha = 0.45f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    EmeraldLight.copy(alpha = 0.16f),
                                    GoldAccent.copy(alpha = 0.10f)
                                )
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = EmeraldLight.copy(alpha = 0.2f),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Filled.MenuBook,
                                        contentDescription = "تنبيه السور",
                                        tint = EmeraldLight
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "تنبيه قراءة السور القرآنية",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = DigitFormatter.format(
                                        "مفعل $activeCount من أصل ${reminders.size} تنبيه • سورة الكهف كل جمعة وغيرها",
                                        digitType
                                    ),
                                    fontSize = 11.5.sp,
                                    color = GoldAccent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onAddReminder,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("add_surah_reminder_btn"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldLight,
                                    contentColor = Color.Black
                                )
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("إضافة تنبيه سورة", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onResetReminders,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("reset_surah_reminders_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    Icons.Filled.RestartAlt,
                                    contentDescription = "استعادة الافتراضي",
                                    modifier = Modifier.size(18.dp),
                                    tint = EmeraldLight
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("افتراضي", fontSize = 12.sp, color = EmeraldLight, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        if (reminders.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.MenuBook, contentDescription = null, tint = EmeraldLight, modifier = Modifier.size(34.dp))
                        Text("لا توجد تنبيهات سور مضافة حالياً", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("اضغط على «إضافة تنبيه سورة» لتفعيل تذكير سورة الكهف أو الملك وغيرها", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            items(reminders, key = { "surah_${it.id}" }) { item ->
                SurahReminderCard(
                    item = item,
                    digitType = digitType,
                    soundDisplayName = if (item.soundId.startsWith("custom_snd_") && item.soundName.isNotBlank()) {
                        item.soundName
                    } else {
                        AlertSoundsCatalog.resolveSoundName(item.soundId, adhanAudiosList)
                    },
                    onToggle = { enabled -> onToggleReminder(item, enabled) },
                    onEdit = { onEditReminder(item) },
                    onDelete = { onDeleteReminder(item.id) },
                    onPlaySound = { onPlaySound(item.soundId) }
                )
            }
        }
    }
}

@Composable
internal fun SurahReminderCard(
    item: SurahReminder,
    digitType: String,
    soundDisplayName: String,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onPlaySound: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("surah_reminder_card_${item.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(
            1.dp,
            if (item.isEnabled) EmeraldLight.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldLight.copy(alpha = 0.18f),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = DigitFormatter.format(item.surahNumber.toString(), digitType),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldLight
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "سورة ${item.surahNameAr} • ${item.titleAr}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.noteAr.isNotBlank()) {
                        Text(
                            text = item.noteAr,
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Switch(
                    checked = item.isEnabled,
                    onCheckedChange = onToggle,
                    modifier = Modifier.testTag("surah_reminder_switch_${item.id}")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = GoldAccent.copy(alpha = 0.18f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(13.dp))
                        Text(
                            text = DigitFormatter.format(item.formatScheduleLabelAr(), digitType),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = EmeraldLight.copy(alpha = 0.18f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, tint = EmeraldLight, modifier = Modifier.size(13.dp))
                        Text(
                            text = DigitFormatter.format(item.time, digitType),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldLight
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isSilent = item.soundId == AlertSoundsCatalog.SILENT_SOUND_ID || item.soundId == "vibrate_only"
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clickable(enabled = !isSilent, onClick = onPlaySound)
                        .testTag("surah_replay_sound_${item.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isSilent) Icons.Filled.NotificationsOff else Icons.Filled.Replay,
                        contentDescription = if (isSilent) "تنبيه صامت بدون صوت" else "إعادة تشغيل الصوت",
                        tint = if (isSilent) MaterialTheme.colorScheme.onSurfaceVariant else GoldAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = soundDisplayName,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSilent) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("surah_edit_btn_${item.id}")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = "تعديل التنبيه", tint = EmeraldLight)
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("surah_delete_btn_${item.id}")
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "حذف التنبيه", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahReminderEditorDialog(
    initial: SurahReminder,
    digitType: String,
    onDismiss: () -> Unit,
    onSave: (SurahReminder) -> Unit,
    onOpenSoundPicker: (currentSoundId: String, onPicked: (String, String) -> Unit) -> Unit,
    onPreviewSound: (String) -> Unit
) {
    var surahNumber by remember(initial) { mutableIntStateOf(initial.surahNumber.coerceIn(1, 114)) }
    var surahNameAr by remember(initial) { mutableStateOf(initial.surahNameAr) }
    var titleAr by remember(initial) { mutableStateOf(initial.titleAr) }
    var noteAr by remember(initial) { mutableStateOf(initial.noteAr) }
    var repeatDays by remember(initial) { mutableStateOf(initial.repeatDays) }
    var selectedDateMillis by remember(initial) { mutableStateOf(initial.dateMillis) }
    var dateLabelAr by remember(initial) { mutableStateOf(initial.dateLabelAr) }
    var time by remember(initial) { mutableStateOf(initial.time) }
    var soundId by remember(initial) { mutableStateOf(initial.soundId) }
    var soundName by remember(initial) { mutableStateOf(initial.soundName) }
    var isEnabled by remember(initial) { mutableStateOf(initial.isEnabled) }

    var showSurahPicker by remember { mutableStateOf(false) }
    var showTimeDialog by remember { mutableStateOf(false) }
    var showDatePickerDialog by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, EmeraldLight.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initial.titleAr.isBlank()) "إضافة تنبيه سورة جديد" else "تعديل تنبيه السورة",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldLight
                    )
                    Switch(checked = isEnabled, onCheckedChange = { isEnabled = it })
                }

                // Surah selector button
                OutlinedButton(
                    onClick = { showSurahPicker = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("surah_picker_open_btn")
                ) {
                    Icon(Icons.Filled.MenuBook, contentDescription = null, tint = EmeraldLight, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = DigitFormatter.format("السورة المختارة: سورة $surahNameAr ($surahNumber)", digitType),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedTextField(
                    value = titleAr,
                    onValueChange = { titleAr = it },
                    label = { Text("عنوان التنبيه") },
                    placeholder = { Text("مثال: قراءة سورة الكهف") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("surah_title_input")
                )

                OutlinedTextField(
                    value = noteAr,
                    onValueChange = { noteAr = it },
                    label = { Text("ملاحظة أو فضل السورة (اختياري)") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                // Day of week selector
                Text("أيام التكرار:", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val isDailySelected = repeatDays.isEmpty() || repeatDays.size >= 7
                    FilterChip(
                        selected = isDailySelected,
                        onClick = { repeatDays = emptySet() },
                        label = { Text("كل يوم", fontSize = 11.5.sp) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("surah_day_daily")
                    )
                    SurahRemindersDefaults.weekDaysOrdered.forEach { (calDay, dayLabel) ->
                        val selected = !isDailySelected && calDay in repeatDays
                        FilterChip(
                            selected = selected,
                            onClick = {
                                repeatDays = if (isDailySelected) {
                                    setOf(calDay)
                                } else {
                                    val next = repeatDays.toMutableSet()
                                    if (calDay in next) next.remove(calDay) else next.add(calDay)
                                    next
                                }
                            },
                            label = { Text(dayLabel, fontSize = 11.5.sp) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("surah_day_$calDay")
                        )
                    }
                }

                // Optional Calendar day picker button
                Surface(
                    onClick = { showDatePickerDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    border = BorderStroke(
                        1.dp,
                        if (selectedDateMillis != null) EmeraldLight else GoldAccent.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("surah_calendar_picker_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = "اختيار يوم التنبيه من التقويم",
                                tint = EmeraldLight
                            )
                            Column {
                                Text(
                                    text = if (selectedDateMillis != null) "يوم التنبيه المحدد من التقويم" else "يوم محدد من التقويم (اختياري)",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldLight
                                )
                                Text(
                                    text = DigitFormatter.format(
                                        dateLabelAr.ifBlank { "اضغط لفتح التقويم أو اتركه على أيام التكرار" },
                                        digitType
                                    ),
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (selectedDateMillis != null) {
                            IconButton(
                                onClick = {
                                    selectedDateMillis = null
                                    dateLabelAr = ""
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("surah_calendar_clear_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "إزالة التاريخ المحدد",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Time picker button
                OutlinedButton(
                    onClick = { showTimeDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("surah_time_pick_btn")
                ) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = DigitFormatter.format("وقت التنبيه: $time", digitType),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Sound selector (default silent) + quick mute chip
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val isSilent = soundId == AlertSoundsCatalog.SILENT_SOUND_ID
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("صوت التنبيه:", fontSize = 10.5.sp, color = GoldAccent, fontWeight = FontWeight.Bold)
                                Text(
                                    text = soundName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (!isSilent && soundId != "vibrate_only") {
                                IconButton(onClick = { onPreviewSound(soundId) }) {
                                    Icon(Icons.Filled.Replay, contentDescription = "إعادة تشغيل الصوت", tint = GoldAccent)
                                }
                            }
                            TextButton(
                                onClick = {
                                    onOpenSoundPicker(soundId) { pickedId, pickedName ->
                                        soundId = pickedId
                                        soundName = pickedName
                                    }
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("تغيير", fontWeight = FontWeight.Bold)
                            }
                        }
                        FilterChip(
                            selected = isSilent,
                            onClick = {
                                if (isSilent) {
                                    onOpenSoundPicker(soundId) { pickedId, pickedName ->
                                        soundId = pickedId
                                        soundName = pickedName
                                    }
                                } else {
                                    soundId = AlertSoundsCatalog.SILENT_SOUND_ID
                                    soundName = AlertSoundsCatalog.SILENT_SOUND_NAME
                                }
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Filled.NotificationsOff,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("بدون صوت (صامت)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("surah_silent_toggle_chip")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Text("إلغاء")
                    }
                    Button(
                        onClick = {
                            onSave(
                                initial.copy(
                                    surahNumber = surahNumber,
                                    surahNameAr = surahNameAr,
                                    titleAr = titleAr.trim().ifBlank { "قراءة سورة $surahNameAr" },
                                    noteAr = noteAr.trim(),
                                    repeatDays = repeatDays,
                                    time = DigitFormatter.format(time, "western"),
                                    soundId = soundId,
                                    soundName = soundName,
                                    isEnabled = isEnabled,
                                    dateMillis = selectedDateMillis,
                                    dateLabelAr = if (selectedDateMillis != null) dateLabelAr else ""
                                )
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldLight, contentColor = Color.Black),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("surah_save_btn")
                    ) {
                        Text("حفظ التنبيه", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showDatePickerDialog) {
        val initialUtcMillis = remember(selectedDateMillis) {
            val base = selectedDateMillis ?: System.currentTimeMillis()
            localMillisToUtcPickerMillis(base)
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialUtcMillis
        )
        val previewLabel = remember(datePickerState.selectedDateMillis, digitType) {
            datePickerState.selectedDateMillis?.let { utcMs ->
                DigitFormatter.format(formatOccasionCalendarDate(utcMs).second, digitType)
            } ?: "اختر يوماً من التقويم"
        }

        DatePickerDialog(
            onDismissRequest = { showDatePickerDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val pickedUtc = datePickerState.selectedDateMillis
                        if (pickedUtc != null) {
                            val (localMs, label) = formatOccasionCalendarDate(pickedUtc)
                            selectedDateMillis = localMs
                            dateLabelAr = label
                        }
                        showDatePickerDialog = false
                    },
                    modifier = Modifier.testTag("surah_date_picker_confirm")
                ) {
                    Text("اعتماد التاريخ", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDatePickerDialog = false },
                    modifier = Modifier.testTag("surah_date_picker_cancel")
                ) {
                    Text("إلغاء")
                }
            },
            modifier = Modifier.testTag("surah_date_picker_dialog")
        ) {
            DatePicker(
                state = datePickerState,
                title = {
                    Text(
                        text = "اختيار يوم تنبيه السورة",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 24.dp, end = 12.dp, top = 16.dp)
                    )
                },
                headline = {
                    Text(
                        text = previewLabel,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = EmeraldLight,
                        modifier = Modifier.padding(start = 24.dp, end = 12.dp, bottom = 12.dp)
                    )
                },
                showModeToggle = true
            )
        }
    }

    if (showTimeDialog) {
        SimpleTimeEditDialog(
            title = "اختيار وقت تنبيه سورة $surahNameAr",
            initialTime = time,
            digitType = digitType,
            onDismiss = { showTimeDialog = false },
            onConfirm = { picked ->
                time = DigitFormatter.format(picked, "western")
                showTimeDialog = false
            }
        )
    }

    if (showSurahPicker) {
        var searchQuery by remember { mutableStateOf("") }
        val filteredSurahs = remember(searchQuery) {
            val q = searchQuery.trim()
            if (q.isEmpty()) IslamicDataset.surahs
            else IslamicDataset.surahs.filter {
                it.nameAr.contains(q) || it.nameEn.contains(q, ignoreCase = true) || it.number.toString() == q
            }
        }
        AlertDialog(
            onDismissRequest = { showSurahPicker = false },
            title = { Text("اختر السورة القرآنية", fontWeight = FontWeight.Bold, color = EmeraldLight) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("ابحث باسم السورة أو رقمها") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(filteredSurahs, key = { it.number }) { surah ->
                            val isSelected = surah.number == surahNumber
                            Surface(
                                onClick = {
                                    surahNumber = surah.number
                                    surahNameAr = surah.nameAr
                                    if (titleAr.isBlank() || titleAr.startsWith("قراءة سورة ")) {
                                        titleAr = "قراءة سورة ${surah.nameAr}"
                                    }
                                    showSurahPicker = false
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) EmeraldLight.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = DigitFormatter.format("${surah.number}. سورة ${surah.nameAr}", digitType),
                                        fontSize = 13.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                    Text(
                                        text = DigitFormatter.format("${surah.versesCount} آية", digitType),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSurahPicker = false }) { Text("إغلاق") }
            }
        )
    }
}
