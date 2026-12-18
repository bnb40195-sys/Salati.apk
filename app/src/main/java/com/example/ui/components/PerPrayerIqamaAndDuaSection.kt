package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AlertSoundsCatalog
import com.example.data.local.PerPrayerAlertStore
import com.example.data.local.PrayerIqamaConfig
import com.example.data.local.PrayerPreAdhanDuaConfig
import com.example.data.models.AdhanAudioModel
import com.example.data.models.PrayerType
import com.example.data.services.AudioFileImportHelper
import com.example.data.services.DigitFormatter
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PerPrayerInlineSummaryCard(
    titleAr: String,
    accentColor: Color,
    entries: List<Triple<PrayerType, Boolean, String>>,
    buttonLabelAr: String,
    buttonTestTag: String,
    digitType: String,
    onOpenCustomizer: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = titleAr,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                entries.forEach { (prayer, enabled, label) ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (enabled) accentColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            0.6.dp,
                            if (enabled) accentColor.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = prayer.arName,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = DigitFormatter.format(if (enabled) label else "متوقف", digitType),
                                fontSize = 10.sp,
                                color = if (enabled) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            OutlinedButton(
                onClick = onOpenCustomizer,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag(buttonTestTag)
            ) {
                Icon(Icons.Filled.Tune, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = buttonLabelAr,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            }
        }
    }
}

@Composable
fun PerPrayerIqamaAndDuaTab(
    initialMode: Int = 0, // 0 = Iqamah, 1 = Pre-Adhan Dua
    iqamaConfigs: Map<PrayerType, PrayerIqamaConfig>,
    preAdhanConfigs: Map<PrayerType, PrayerPreAdhanDuaConfig>,
    adhanAudiosList: List<AdhanAudioModel>,
    digitType: String,
    onUpdateIqamaConfig: (PrayerType, PrayerIqamaConfig) -> Unit,
    onApplyIqamaToAll: (PrayerIqamaConfig) -> Unit,
    onResetIqamaConfigs: () -> Unit,
    onUpdatePreAdhanConfig: (PrayerType, PrayerPreAdhanDuaConfig) -> Unit,
    onApplyPreAdhanToAll: (PrayerPreAdhanDuaConfig) -> Unit,
    onResetPreAdhanConfigs: () -> Unit,
    onPlaySoundPreview: (String) -> Unit,
    onStopSoundPreview: () -> Unit,
    onImportCustomSound: (name: String, desc: String, path: String, category: String) -> String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var mode by remember(initialMode) { mutableIntStateOf(initialMode.coerceIn(0, 1)) }
    var selectedPrayer by remember { mutableStateOf(PrayerType.FAJR) }
    var showSoundPickerForMode by remember { mutableStateOf<Int?>(null) } // 0 = iqama, 1 = dua
    var isImportingAudio by remember { mutableStateOf(false) }

    val activeIqama = iqamaConfigs[selectedPrayer] ?: PrayerIqamaConfig(prayerKey = selectedPrayer.name)
    val activeDua = preAdhanConfigs[selectedPrayer] ?: PrayerPreAdhanDuaConfig(prayerKey = selectedPrayer.name)

    var iqamaTextDraft by remember(selectedPrayer, activeIqama.customTextAr) {
        mutableStateOf(activeIqama.customTextAr)
    }
    var duaTextDraft by remember(selectedPrayer, activeDua.duaTextAr) {
        mutableStateOf(activeDua.duaTextAr)
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        val targetMode = showSoundPickerForMode ?: mode
        if (uri != null) {
            isImportingAudio = true
            scope.launch {
                val imported = withContext(Dispatchers.IO) {
                    AudioFileImportHelper.importAudioToInternalStorage(context, uri)
                }
                isImportingAudio = false
                if (imported != null) {
                    val cat = if (targetMode == 0) "iqama" else "reminder"
                    val desc = if (targetMode == 0) "صوت إقامة مستورد من الهاتف" else "صوت دعاء قبل الأذان من الهاتف"
                    val newId = onImportCustomSound(imported.displayName, desc, imported.storedPathOrUri, cat)
                    if (targetMode == 0) {
                        onUpdateIqamaConfig(selectedPrayer, activeIqama.copy(soundId = newId, enabled = true))
                    } else {
                        onUpdatePreAdhanConfig(selectedPrayer, activeDua.copy(soundId = newId, enabled = true))
                    }
                    showSoundPickerForMode = null
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("per_prayer_iqama_dua_tab"),
        contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + Mode Switcher
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "تخصيص الإقامة ودعاء قبل الأذان لكل صلاة",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GoldAccent
                    )
                    Text(
                        text = "حدد الوقت والصوت والنص والتفعيل بشكل مستقل لكل صلاة من الصلوات الخمس",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ModeChip(
                            label = "الإقامة بعد الأذان",
                            selected = mode == 0,
                            accent = EmeraldLight,
                            onClick = { mode = 0 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("per_prayer_mode_iqama")
                        )
                        ModeChip(
                            label = "دعاء قبل الأذان",
                            selected = mode == 1,
                            accent = GoldAccent,
                            onClick = { mode = 1 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("per_prayer_mode_dua")
                        )
                    }
                }
            }
        }

        // 5-Prayer Selector Pills
        item {
            val accent = if (mode == 0) EmeraldLight else GoldAccent
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PerPrayerAlertStore.DAILY_PRAYERS.forEach { prayer ->
                    val isSelected = selectedPrayer == prayer
                    val enabled = if (mode == 0) {
                        iqamaConfigs[prayer]?.enabled ?: true
                    } else {
                        preAdhanConfigs[prayer]?.enabled ?: true
                    }
                    val mins = if (mode == 0) {
                        iqamaConfigs[prayer]?.minutesAfter ?: 15
                    } else {
                        preAdhanConfigs[prayer]?.minutesBefore ?: 10
                    }
                    Surface(
                        onClick = { selectedPrayer = prayer },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) accent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 0.8.dp,
                            color = if (isSelected) accent else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .heightIn(min = 56.dp)
                            .widthIn(min = 76.dp)
                            .testTag("per_prayer_pill_${prayer.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (enabled) accent else MaterialTheme.colorScheme.outline)
                                )
                                Text(
                                    text = prayer.arName,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = DigitFormatter.format(if (enabled) "$mins د" else "مغلق", digitType),
                                fontSize = 10.5.sp,
                                color = if (enabled) accent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Active Prayer Editor Card
        item {
            if (mode == 0) {
                PrayerIqamaEditorCard(
                    prayer = selectedPrayer,
                    config = activeIqama,
                    customTextDraft = iqamaTextDraft,
                    onCustomTextChange = { iqamaTextDraft = it },
                    soundName = resolveDisplaySoundName(activeIqama.soundId, adhanAudiosList),
                    digitType = digitType,
                    onToggleEnabled = { onUpdateIqamaConfig(selectedPrayer, activeIqama.copy(enabled = it)) },
                    onChangeMinutes = { mins ->
                        val clamped = mins.coerceIn(PerPrayerAlertStore.MIN_IQAMA_MINUTES, PerPrayerAlertStore.MAX_IQAMA_MINUTES)
                        onUpdateIqamaConfig(selectedPrayer, activeIqama.copy(minutesAfter = clamped))
                    },
                    onSaveCustomText = { onUpdateIqamaConfig(selectedPrayer, activeIqama.copy(customTextAr = iqamaTextDraft.trim())) },
                    onPickSound = { showSoundPickerForMode = 0 },
                    onPreviewSound = { onPlaySoundPreview(activeIqama.soundId) },
                    onApplyToAll = {
                        onApplyIqamaToAll(activeIqama.copy(customTextAr = iqamaTextDraft.trim()))
                    },
                    onResetAll = onResetIqamaConfigs
                )
            } else {
                PrayerPreAdhanDuaEditorCard(
                    prayer = selectedPrayer,
                    config = activeDua,
                    duaTextDraft = duaTextDraft,
                    onDuaTextChange = { duaTextDraft = it },
                    soundName = resolveDisplaySoundName(activeDua.soundId, adhanAudiosList),
                    digitType = digitType,
                    onToggleEnabled = { onUpdatePreAdhanConfig(selectedPrayer, activeDua.copy(enabled = it)) },
                    onChangeMinutes = { mins ->
                        val clamped = mins.coerceIn(PerPrayerAlertStore.MIN_PRE_ADHAN_MINUTES, PerPrayerAlertStore.MAX_PRE_ADHAN_MINUTES)
                        onUpdatePreAdhanConfig(selectedPrayer, activeDua.copy(minutesBefore = clamped))
                    },
                    onSaveDuaText = { onUpdatePreAdhanConfig(selectedPrayer, activeDua.copy(duaTextAr = duaTextDraft.trim())) },
                    onPickSound = { showSoundPickerForMode = 1 },
                    onPreviewSound = { onPlaySoundPreview(activeDua.soundId) },
                    onApplyToAll = {
                        onApplyPreAdhanToAll(activeDua.copy(duaTextAr = duaTextDraft.trim()))
                    },
                    onResetAll = onResetPreAdhanConfigs
                )
            }
        }
    }

    // Sound Picker Dialog (Built-in + Custom + Vibrate Only + Import from Phone)
    val pickerMode = showSoundPickerForMode
    if (pickerMode != null) {
        val accent = if (pickerMode == 0) EmeraldLight else GoldAccent
        val currentSoundId = if (pickerMode == 0) activeIqama.soundId else activeDua.soundId
        val customAudios = remember(adhanAudiosList) {
            adhanAudiosList.filter { it.id.startsWith("custom_snd_") || !it.isPreset }
        }
        AlertDialog(
            onDismissRequest = {
                onStopSoundPreview()
                showSoundPickerForMode = null
            },
            title = {
                Text(
                    text = if (pickerMode == 0) {
                        "صوت إقامة صلاة ${selectedPrayer.arName}"
                    } else {
                        "صوت دعاء قبل أذان ${selectedPrayer.arName}"
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                        enabled = !isImportingAudio,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("per_prayer_import_audio_btn")
                    ) {
                        Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isImportingAudio) "جاري استيراد الصوت..." else "استيراد صوت من الهاتف")
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item(key = "vibrate_only") {
                            SoundChoiceRow(
                                title = "اهتزاز فقط (صامت)",
                                subtitle = "إظهار الإشعار مع اهتزاز بدون تشغيل صوت",
                                selected = currentSoundId == "vibrate_only",
                                accent = accent,
                                showPlay = false,
                                onSelect = {
                                    onStopSoundPreview()
                                    if (pickerMode == 0) {
                                        onUpdateIqamaConfig(selectedPrayer, activeIqama.copy(soundId = "vibrate_only"))
                                    } else {
                                        onUpdatePreAdhanConfig(selectedPrayer, activeDua.copy(soundId = "vibrate_only"))
                                    }
                                    showSoundPickerForMode = null
                                },
                                onPlay = {}
                            )
                        }
                        items(AlertSoundsCatalog.builtInAlertSounds, key = { it.id }) { opt ->
                            SoundChoiceRow(
                                title = opt.titleAr,
                                subtitle = opt.descriptionAr,
                                selected = currentSoundId == opt.id,
                                accent = accent,
                                showPlay = true,
                                onSelect = {
                                    onStopSoundPreview()
                                    if (pickerMode == 0) {
                                        onUpdateIqamaConfig(selectedPrayer, activeIqama.copy(soundId = opt.id))
                                    } else {
                                        onUpdatePreAdhanConfig(selectedPrayer, activeDua.copy(soundId = opt.id))
                                    }
                                    showSoundPickerForMode = null
                                },
                                onPlay = { onPlaySoundPreview(opt.id) }
                            )
                        }
                        if (customAudios.isNotEmpty()) {
                            item(key = "custom_header") {
                                Text(
                                    text = "الأصوات المضافة والمستوردة",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accent,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                            items(customAudios, key = { it.id }) { audio ->
                                SoundChoiceRow(
                                    title = audio.nameAr,
                                    subtitle = audio.descriptionAr.ifBlank { "ملف صوتي مخصص" },
                                    selected = currentSoundId == audio.id,
                                    accent = accent,
                                    showPlay = true,
                                    onSelect = {
                                        onStopSoundPreview()
                                        if (pickerMode == 0) {
                                            onUpdateIqamaConfig(selectedPrayer, activeIqama.copy(soundId = audio.id))
                                        } else {
                                            onUpdatePreAdhanConfig(selectedPrayer, activeDua.copy(soundId = audio.id))
                                        }
                                        showSoundPickerForMode = null
                                    },
                                    onPlay = { onPlaySoundPreview(audio.id) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onStopSoundPreview()
                        showSoundPickerForMode = null
                    }
                ) { Text("إغلاق") }
            }
        )
    }
}

@Composable
private fun PrayerIqamaEditorCard(
    prayer: PrayerType,
    config: PrayerIqamaConfig,
    customTextDraft: String,
    onCustomTextChange: (String) -> Unit,
    soundName: String,
    digitType: String,
    onToggleEnabled: (Boolean) -> Unit,
    onChangeMinutes: (Int) -> Unit,
    onSaveCustomText: () -> Unit,
    onPickSound: () -> Unit,
    onPreviewSound: () -> Unit,
    onApplyToAll: () -> Unit,
    onResetAll: () -> Unit
) {
    val key = prayer.name.lowercase()
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, EmeraldLight.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "إقامة صلاة ${prayer.arName}",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldLight
                    )
                    Text(
                        text = DigitFormatter.format(
                            if (config.enabled) "التنبيه بعد الأذان بـ ${config.minutesAfter} دقيقة" else "إقامة ${prayer.arName} متوقفة",
                            digitType
                        ),
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = config.enabled,
                    onCheckedChange = onToggleEnabled,
                    modifier = Modifier.testTag("iqama_toggle_$key")
                )
            }

            MinutesStepperRow(
                label = "المدة بعد الأذان (دقيقة)",
                minutes = config.minutesAfter,
                min = PerPrayerAlertStore.MIN_IQAMA_MINUTES,
                max = PerPrayerAlertStore.MAX_IQAMA_MINUTES,
                presets = listOf(5, 10, 15, 20, 25, 30),
                accent = EmeraldLight,
                digitType = digitType,
                tagPrefix = "iqama_mins_$key",
                onChange = onChangeMinutes
            )

            SoundSelectorRow(
                label = "صوت الإقامة:",
                soundName = soundName,
                canPreview = config.soundId != "vibrate_only",
                accent = EmeraldLight,
                pickTag = "iqama_pick_sound_$key",
                onPreview = onPreviewSound,
                onPick = onPickSound
            )

            OutlinedTextField(
                value = customTextDraft,
                onValueChange = onCustomTextChange,
                label = { Text("نص إضافي اختياري لإشعار إقامة ${prayer.arName}", fontSize = 12.sp) },
                placeholder = { Text("مثال: قد قامت الصلاة — استعدوا للصف الأول", fontSize = 11.5.sp) },
                maxLines = 3,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("iqama_text_input_$key")
            )

            if (customTextDraft.trim() != config.customTextAr.trim()) {
                Button(
                    onClick = onSaveCustomText,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("iqama_save_text_$key")
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("حفظ نص إقامة ${prayer.arName}")
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onApplyToAll,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("iqama_apply_all_btn")
                ) {
                    Text("تطبيق على الكل", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onResetAll,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("iqama_reset_all_btn")
                ) {
                    Text("استعادة الافتراضي", fontSize = 11.5.sp)
                }
            }
        }
    }
}

@Composable
private fun PrayerPreAdhanDuaEditorCard(
    prayer: PrayerType,
    config: PrayerPreAdhanDuaConfig,
    duaTextDraft: String,
    onDuaTextChange: (String) -> Unit,
    soundName: String,
    digitType: String,
    onToggleEnabled: (Boolean) -> Unit,
    onChangeMinutes: (Int) -> Unit,
    onSaveDuaText: () -> Unit,
    onPickSound: () -> Unit,
    onPreviewSound: () -> Unit,
    onApplyToAll: () -> Unit,
    onResetAll: () -> Unit
) {
    val key = prayer.name.lowercase()
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "دعاء قبل أذان ${prayer.arName}",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GoldAccent
                    )
                    Text(
                        text = DigitFormatter.format(
                            if (config.enabled) "التنبيه قبل الأذان بـ ${config.minutesBefore} دقيقة" else "دعاء قبل أذان ${prayer.arName} متوقف",
                            digitType
                        ),
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = config.enabled,
                    onCheckedChange = onToggleEnabled,
                    modifier = Modifier.testTag("pre_dua_toggle_$key")
                )
            }

            MinutesStepperRow(
                label = "المدة قبل الأذان (دقيقة)",
                minutes = config.minutesBefore,
                min = PerPrayerAlertStore.MIN_PRE_ADHAN_MINUTES,
                max = PerPrayerAlertStore.MAX_PRE_ADHAN_MINUTES,
                presets = listOf(5, 10, 15, 20, 30, 45),
                accent = GoldAccent,
                digitType = digitType,
                tagPrefix = "pre_dua_mins_$key",
                onChange = onChangeMinutes
            )

            OutlinedTextField(
                value = duaTextDraft,
                onValueChange = onDuaTextChange,
                label = { Text("نص الدعاء قبل أذان ${prayer.arName}", fontSize = 12.sp) },
                minLines = 2,
                maxLines = 5,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pre_dua_text_input_$key")
            )

            if (duaTextDraft.trim() != config.duaTextAr.trim()) {
                Button(
                    onClick = onSaveDuaText,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("pre_dua_save_text_$key")
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("حفظ دعاء صلاة ${prayer.arName}")
                }
            }

            SoundSelectorRow(
                label = "صوت التنبيه:",
                soundName = soundName,
                canPreview = config.soundId != "vibrate_only",
                accent = GoldAccent,
                pickTag = "pre_dua_pick_sound_$key",
                onPreview = onPreviewSound,
                onPick = onPickSound
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onApplyToAll,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("pre_dua_apply_all_btn")
                ) {
                    Text("تطبيق على الكل", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onResetAll,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("pre_dua_reset_all_btn")
                ) {
                    Text("استعادة الافتراضي", fontSize = 11.5.sp)
                }
            }
        }
    }
}

@Composable
private fun ModeChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent else MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (selected) Color.Black else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MinutesStepperRow(
    label: String,
    minutes: Int,
    min: Int,
    max: Int,
    presets: List<Int>,
    accent: Color,
    digitType: String,
    tagPrefix: String,
    onChange: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { if (minutes > min) onChange(minutes - 1) },
                    enabled = minutes > min,
                    modifier = Modifier.testTag("${tagPrefix}_dec")
                ) {
                    Icon(Icons.Filled.RemoveCircleOutline, contentDescription = "إنقاص دقيقة", tint = accent)
                }
                Text(
                    text = DigitFormatter.format("$minutes دقيقة", digitType),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                IconButton(
                    onClick = { if (minutes < max) onChange(minutes + 1) },
                    enabled = minutes < max,
                    modifier = Modifier.testTag("${tagPrefix}_inc")
                ) {
                    Icon(Icons.Filled.AddCircleOutline, contentDescription = "زيادة دقيقة", tint = accent)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            presets.forEach { preset ->
                val isSelected = minutes == preset
                Surface(
                    onClick = { onChange(preset) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) accent else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("${tagPrefix}_preset_$preset")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = DigitFormatter.format("$preset د", digitType),
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SoundSelectorRow(
    label: String,
    soundName: String,
    canPreview: Boolean,
    accent: Color,
    pickTag: String,
    onPreview: () -> Unit,
    onPick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.12f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = label, fontSize = 10.5.sp, color = accent, fontWeight = FontWeight.Bold)
                Text(
                    text = soundName,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (canPreview) {
                IconButton(onClick = onPreview) {
                    Icon(Icons.Filled.VolumeUp, contentDescription = "تشغيل معاينة الصوت", tint = accent)
                }
            }
            FilledTonalButton(
                onClick = onPick,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag(pickTag)
            ) {
                Text("تغيير الصوت", fontSize = 11.5.sp)
            }
        }
    }
}

@Composable
private fun SoundChoiceRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    accent: Color,
    showPlay: Boolean,
    onSelect: () -> Unit,
    onPlay: () -> Unit
) {
    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = if (selected) BorderStroke(1.dp, accent) else null,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = selected, onClick = onSelect)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 10.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (showPlay) {
                IconButton(onClick = onPlay) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "استماع", tint = accent)
                }
            }
        }
    }
}

private fun resolveDisplaySoundName(soundId: String, adhanAudiosList: List<AdhanAudioModel>): String {
    if (soundId == "vibrate_only") return "اهتزاز فقط (صامت)"
    return AlertSoundsCatalog.resolveSoundName(soundId, adhanAudiosList)
}
