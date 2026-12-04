package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.AlertSoundsCatalog
import com.example.data.local.SpecialOccasionAlarm
import com.example.data.models.AdhanAudioModel
import com.example.data.services.DigitFormatter
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

@Composable
fun SpecialOccasionsEditableTab(
    occasions: List<SpecialOccasionAlarm>,
    digitType: String,
    onToggleOccasion: (SpecialOccasionAlarm, Boolean) -> Unit,
    onEditOccasion: (SpecialOccasionAlarm) -> Unit,
    onDeleteOccasion: (String) -> Unit,
    onAddOccasion: () -> Unit,
    onResetOccasions: () -> Unit,
    onPlaySound: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeOccasionsCount = remember(occasions) { occasions.count { it.isEnabled } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
            .testTag("special_occasions_editable_tab"),
        contentPadding = PaddingValues(top = 10.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    EmeraldLight.copy(alpha = 0.14f),
                                    GoldAccent.copy(alpha = 0.12f)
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
                                color = GoldAccent.copy(alpha = 0.2f),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Filled.Festival,
                                        contentDescription = "المناسبات والأعياد",
                                        tint = GoldAccent
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "المناسبات والأعياد",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = DigitFormatter.format(
                                        "مفعل $activeOccasionsCount من أصل ${occasions.size} مناسبة • يمكنك التعديل والإضافة والحذف",
                                        digitType
                                    ),
                                    fontSize = 11.5.sp,
                                    color = EmeraldLight,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onAddOccasion,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("add_special_occasion_btn"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color.Black)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("إضافة مناسبة", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onResetOccasions,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("reset_special_occasions_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.RestartAlt, contentDescription = "استعادة الافتراضي", modifier = Modifier.size(18.dp), tint = GoldAccent)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("افتراضي", fontSize = 12.sp, color = GoldAccent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        if (occasions.isEmpty()) {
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
                        Icon(Icons.Filled.EventBusy, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(34.dp))
                        Text("لا توجد مناسبات مضافة حالياً", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("اضغط على «إضافة مناسبة» لإضافة منبه جديد", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            items(occasions, key = { "occ_${it.id}" }) { item ->
                OccasionAlarmCard(
                    item = item,
                    digitType = digitType,
                    onToggle = { enabled -> onToggleOccasion(item, enabled) },
                    onEdit = { onEditOccasion(item) },
                    onDelete = { onDeleteOccasion(item.id) },
                    onPlaySound = { onPlaySound(item.soundId) }
                )
            }
        }
    }
}

@Composable
private fun OccasionAlarmCard(
    item: SpecialOccasionAlarm,
    digitType: String,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onPlaySound: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("occasion_card_${item.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(
            1.dp,
            if (item.isEnabled) GoldAccent.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = GoldAccent.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = item.badgeAr,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldLight.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = DigitFormatter.format(item.time, digitType),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldLight,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = DigitFormatter.format(item.titleAr, digitType),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = DigitFormatter.format(item.subtitleAr, digitType),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "الموعد: ${DigitFormatter.format(item.dateDescAr, digitType)}",
                        fontSize = 11.sp,
                        color = Color(0xFF38BDF8),
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Switch(
                    checked = item.isEnabled,
                    onCheckedChange = onToggle,
                    modifier = Modifier.testTag("occasion_switch_${item.id}")
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onPlaySound,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Filled.VolumeUp, contentDescription = "تجربة الصوت", tint = GoldAccent)
                    }
                    Text(
                        text = "الصوت: ${item.soundName}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedButton(
                        onClick = onEdit,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("edit_occasion_${item.id}")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("تعديل", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("delete_occasion_${item.id}")
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف المناسبة", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
fun SimpleTimeEditDialog(
    title: String,
    initialTime: String,
    digitType: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val parts = initialTime.split(":")
    var hourInput by remember(initialTime) { mutableStateOf(DigitFormatter.format(parts.getOrNull(0) ?: "08", "western")) }
    var minuteInput by remember(initialTime) { mutableStateOf(DigitFormatter.format(parts.getOrNull(1) ?: "00", "western")) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GoldAccent) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(DigitFormatter.format("أدخل الساعة (00-23) والدقيقة (00-59):", digitType), fontSize = 12.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = hourInput,
                        onValueChange = { hourInput = DigitFormatter.format(it, "western").filter { c -> c.isDigit() }.take(2) },
                        label = { Text("الساعة") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.width(88.dp)
                    )
                    Text(" : ", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = minuteInput,
                        onValueChange = { minuteInput = DigitFormatter.format(it, "western").filter { c -> c.isDigit() }.take(2) },
                        label = { Text("الدقيقة") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.width(88.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val h = (hourInput.toIntOrNull() ?: 8).coerceIn(0, 23).toString().padStart(2, '0')
                    val m = (minuteInput.toIntOrNull() ?: 0).coerceIn(0, 59).toString().padStart(2, '0')
                    onConfirm("$h:$m")
                }
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun AlertSoundPickerDialog(
    title: String,
    currentSoundId: String,
    adhanAudiosList: List<AdhanAudioModel>,
    onDismiss: () -> Unit,
    onSelectSound: (String, String) -> Unit,
    onPreviewSound: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = GoldAccent) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(AlertSoundsCatalog.builtInAlertSounds, key = { it.id }) { preset ->
                    val selected = currentSoundId == preset.id
                    Surface(
                        onClick = { onSelectSound(preset.id, preset.titleAr) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) GoldAccent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, if (selected) GoldAccent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                RadioButton(
                                    selected = selected,
                                    onClick = { onSelectSound(preset.id, preset.titleAr) }
                                )
                                Column {
                                    Text(preset.titleAr, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(preset.descriptionAr, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            IconButton(
                                onClick = { onPreviewSound(preset.id) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Filled.VolumeUp, contentDescription = "تجربة الصوت", tint = GoldAccent)
                            }
                        }
                    }
                }

                if (adhanAudiosList.isNotEmpty()) {
                    item {
                        Text(
                            text = "أصوات الأذان والمخصص",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldLight,
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                        )
                    }
                    items(adhanAudiosList, key = { "audio_${it.id}" }) { audio ->
                        val selected = currentSoundId == audio.id
                        Surface(
                            onClick = { onSelectSound(audio.id, audio.nameAr) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) EmeraldLight.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, if (selected) EmeraldLight else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    RadioButton(
                                        selected = selected,
                                        onClick = { onSelectSound(audio.id, audio.nameAr) }
                                    )
                                    Column {
                                        Text(audio.nameAr, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(audio.descriptionAr, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                IconButton(
                                    onClick = { onPreviewSound(audio.id) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Filled.VolumeUp, contentDescription = "تجربة الصوت", tint = EmeraldLight)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("إغلاق") }
        }
    )
}

@Composable
fun SpecialOccasionEditorDialog(
    initial: SpecialOccasionAlarm,
    digitType: String,
    onDismiss: () -> Unit,
    onSave: (SpecialOccasionAlarm) -> Unit,
    onOpenSoundPicker: (SpecialOccasionAlarm, (String, String) -> Unit) -> Unit,
    onPreviewSound: (String) -> Unit
) {
    var titleAr by remember(initial) { mutableStateOf(initial.titleAr) }
    var subtitleAr by remember(initial) { mutableStateOf(initial.subtitleAr) }
    var dateDescAr by remember(initial) { mutableStateOf(initial.dateDescAr) }
    var badgeAr by remember(initial) { mutableStateOf(initial.badgeAr) }
    var time by remember(initial) { mutableStateOf(initial.time) }
    var soundId by remember(initial) { mutableStateOf(initial.soundId) }
    var soundName by remember(initial) { mutableStateOf(initial.soundName) }
    var isEnabled by remember(initial) { mutableStateOf(initial.isEnabled) }
    var showTimeDialog by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .padding(vertical = 12.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "تعديل منبه المناسبة",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent
                )
                OutlinedTextField(
                    value = titleAr,
                    onValueChange = { titleAr = it },
                    label = { Text("عنوان المناسبة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitleAr,
                    onValueChange = { subtitleAr = it },
                    label = { Text("الوصف والفضل") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dateDescAr,
                        onValueChange = { dateDescAr = it },
                        label = { Text("الموعد الهجري / الأسبوعي") },
                        singleLine = true,
                        modifier = Modifier.weight(1.3f)
                    )
                    OutlinedTextField(
                        value = badgeAr,
                        onValueChange = { badgeAr = it },
                        label = { Text("التصنيف") },
                        singleLine = true,
                        modifier = Modifier.weight(0.9f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { showTimeDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(DigitFormatter.format("الوقت: $time", digitType), fontSize = 12.sp)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("تفعيل", fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Switch(checked = isEnabled, onCheckedChange = { isEnabled = it })
                    }
                }

                Surface(
                    onClick = {
                        onOpenSoundPicker(
                            initial.copy(soundId = soundId, soundName = soundName)
                        ) { newId, newName ->
                            soundId = newId
                            soundName = newName
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("صوت التنبيه:", fontSize = 11.sp, color = GoldAccent)
                            Text(soundName, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { onPreviewSound(soundId) }) {
                            Icon(Icons.Filled.VolumeUp, contentDescription = "تجربة الصوت", tint = GoldAccent)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("إلغاء") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSave(
                                initial.copy(
                                    titleAr = titleAr.trim().ifBlank { "مناسبة إسلامية" },
                                    subtitleAr = subtitleAr.trim(),
                                    dateDescAr = dateDescAr.trim(),
                                    badgeAr = badgeAr.trim().ifBlank { "مناسبة" },
                                    time = time,
                                    soundId = soundId,
                                    soundName = soundName,
                                    isEnabled = isEnabled
                                )
                            )
                        }
                    ) {
                        Text("حفظ التعديلات", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showTimeDialog) {
        SimpleTimeEditDialog(
            title = "تحديد وقت التنبيه",
            initialTime = time,
            digitType = digitType,
            onDismiss = { showTimeDialog = false },
            onConfirm = { newTime ->
                time = newTime
                showTimeDialog = false
            }
        )
    }
}
