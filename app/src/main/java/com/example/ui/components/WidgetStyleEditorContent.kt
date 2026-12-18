package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.data.local.IslamicDataset
import com.example.data.local.WidgetCustomConfig
import com.example.widget.QuranAyahWidgetCatalog
import com.example.widget.QuranWidgetStateStore
import com.example.widget.QuoteHadithWidgetCatalog
import com.example.widget.WidgetAppearanceConfig
import com.example.widget.WidgetAppearancePresets
import com.example.widget.WidgetStyleStore
import kotlin.math.roundToInt

enum class ConfigurableWidgetKind {
    AYAH,
    PLAYER,
    QUOTE_HADITH,
    PRAYER
}

@Composable
fun WidgetStyleEditorContent(
    kind: ConfigurableWidgetKind,
    appearanceConfig: WidgetAppearanceConfig,
    onAppearanceChange: (WidgetAppearanceConfig) -> Unit,
    playerSurahNumber: Int = QuranWidgetStateStore.DEFAULT_SURAH_NUMBER,
    onPlayerSurahChange: (Int) -> Unit = {},
    prayerConfig: WidgetCustomConfig = WidgetCustomConfig(),
    onPrayerConfigChange: (WidgetCustomConfig) -> Unit = {},
    saveLabel: String = "حفظ وتطبيق",
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appIconBitmap = remember(context) {
        runCatching {
            context.packageManager.getApplicationIcon(context.applicationInfo)
                .toBitmap(width = 120, height = 120)
                .asImageBitmap()
        }.getOrNull()
    }
    var showSurahDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Live preview card
        when (kind) {
            ConfigurableWidgetKind.AYAH -> {
                AyahWidgetPreviewCard(
                    entry = remember { QuranAyahWidgetCatalog.getAt(0) },
                    config = appearanceConfig
                )
            }
            ConfigurableWidgetKind.PLAYER -> {
                val baseState = remember(playerSurahNumber, appearanceConfig.customQariId) {
                    QuranWidgetStateStore.read(context).copy(
                        surahNumber = playerSurahNumber.coerceIn(1, 114),
                        surahTitleAr = QuranWidgetStateStore.surahTitleFor(playerSurahNumber),
                        customQariId = appearanceConfig.customQariId
                    )
                }
                PlayerWidgetPreviewCard(
                    playerState = baseState,
                    config = appearanceConfig,
                    appIconBitmap = appIconBitmap
                )
            }
            ConfigurableWidgetKind.QUOTE_HADITH -> {
                val item = remember(appearanceConfig.quoteMode) {
                    QuoteHadithWidgetCatalog.getAt(appearanceConfig.quoteMode, 0)
                }
                QuoteHadithWidgetPreviewCard(item = item, config = appearanceConfig)
            }
            ConfigurableWidgetKind.PRAYER -> {
                PrayerMiniPreviewCard(config = prayerConfig)
            }
        }

        if (kind == ConfigurableWidgetKind.PRAYER) {
            PrayerWidgetEditorFields(
                config = prayerConfig,
                onChange = onPrayerConfigChange
            )
        } else {
            // Theme presets
            EditorSectionTitle("سمة الخلفية:")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WidgetAppearancePresets.all.forEach { preset ->
                    val selected = appearanceConfig.presetId == preset.id
                    FilterChip(
                        selected = selected,
                        onClick = {
                            onAppearanceChange(
                                appearanceConfig.copy(
                                    presetId = preset.id,
                                    bgColorHex = preset.bgColorHex,
                                    bgAlphaPercent = preset.bgAlphaPercent,
                                    textColorHex = preset.textColorHex,
                                    secondaryTextColorHex = preset.secondaryTextColorHex,
                                    accentColorHex = preset.accentColorHex
                                )
                            )
                        },
                        label = { Text(preset.labelAr, fontSize = 12.sp) },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(Color(preset.bgColorHex))
                                    .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("widget_preset_${preset.id}")
                    )
                }
            }

            // Text color swatches
            EditorSectionTitle("لون النص والأيقونات:")
            ColorSwatchRow(
                options = WidgetAppearancePresets.textColorOptions,
                selectedHex = appearanceConfig.textColorHex,
                tagPrefix = "widget_text_color",
                onSelect = { hex ->
                    val secondary = if (hex == 0xFF111827) 0xFF374151 else appearanceConfig.secondaryTextColorHex
                    onAppearanceChange(
                        appearanceConfig.copy(
                            textColorHex = hex,
                            secondaryTextColorHex = secondary
                        )
                    )
                }
            )

            // Accent color swatches
            EditorSectionTitle("لون التمييز:")
            ColorSwatchRow(
                options = WidgetAppearancePresets.accentColorOptions,
                selectedHex = appearanceConfig.accentColorHex,
                tagPrefix = "widget_accent_color",
                onSelect = { hex ->
                    onAppearanceChange(appearanceConfig.copy(accentColorHex = hex))
                }
            )

            // Sliders: Transparency, Corner radius, Font scale
            LabeledSlider(
                label = "الشفافية: ${appearanceConfig.bgAlphaPercent}%",
                value = appearanceConfig.bgAlphaPercent.toFloat(),
                range = 20f..100f,
                tag = "widget_alpha_slider",
                onValueChange = { onAppearanceChange(appearanceConfig.copy(bgAlphaPercent = it.roundToInt())) }
            )
            LabeledSlider(
                label = "استدارة الحواف: ${appearanceConfig.cornerDp}dp",
                value = appearanceConfig.cornerDp.toFloat(),
                range = 0f..32f,
                tag = "widget_corner_slider",
                onValueChange = { onAppearanceChange(appearanceConfig.copy(cornerDp = it.roundToInt())) }
            )
            LabeledSlider(
                label = "حجم الخط: ${(appearanceConfig.fontScale * 100).roundToInt()}%",
                value = appearanceConfig.fontScale,
                range = 0.8f..1.35f,
                tag = "widget_font_slider",
                onValueChange = { onAppearanceChange(appearanceConfig.copy(fontScale = it)) }
            )

            // Kind-specific controls
            when (kind) {
                ConfigurableWidgetKind.AYAH -> {
                    EditorSwitchRow(
                        label = "إظهار اسم السورة ورقم الآية",
                        checked = appearanceConfig.showReference,
                        tag = "widget_ayah_toggle_ref",
                        onCheckedChange = { onAppearanceChange(appearanceConfig.copy(showReference = it)) }
                    )
                    EditorSwitchRow(
                        label = "إظهار زر تحديث الآية",
                        checked = appearanceConfig.showRefreshButton,
                        tag = "widget_ayah_toggle_refresh",
                        onCheckedChange = { onAppearanceChange(appearanceConfig.copy(showRefreshButton = it)) }
                    )
                    OutlinedTextField(
                        value = appearanceConfig.customText,
                        onValueChange = { onAppearanceChange(appearanceConfig.copy(customText = it)) },
                        label = { Text("نص مخصص (اختياري)") },
                        placeholder = { Text("اتركه فارغاً للتبديل التلقائي بين الآيات") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("widget_ayah_custom_text")
                    )
                    OutlinedTextField(
                        value = appearanceConfig.customReference,
                        onValueChange = { onAppearanceChange(appearanceConfig.copy(customReference = it)) },
                        label = { Text("المصدر المخصص (اختياري)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("widget_ayah_custom_ref")
                    )
                }

                ConfigurableWidgetKind.QUOTE_HADITH -> {
                    EditorSectionTitle("نوع المحتوى:")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            WidgetAppearanceConfig.QUOTE_MODE_BOTH,
                            WidgetAppearanceConfig.QUOTE_MODE_HADITH,
                            WidgetAppearanceConfig.QUOTE_MODE_QUOTE,
                            WidgetAppearanceConfig.QUOTE_MODE_WISDOM
                        ).forEach { mode ->
                            FilterChip(
                                selected = appearanceConfig.quoteMode == mode,
                                onClick = { onAppearanceChange(appearanceConfig.copy(quoteMode = mode)) },
                                label = { Text(WidgetStyleStore.quoteModeLabelAr(mode), fontSize = 12.sp) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("widget_quote_mode_$mode")
                            )
                        }
                    }
                    EditorSwitchRow(
                        label = "إظهار عنوان القسم (حديث / مقولة)",
                        checked = appearanceConfig.showBadgeHeader,
                        tag = "widget_quote_toggle_badge",
                        onCheckedChange = { onAppearanceChange(appearanceConfig.copy(showBadgeHeader = it)) }
                    )
                    EditorSwitchRow(
                        label = "إظهار المصدر أو الراوي",
                        checked = appearanceConfig.showReference,
                        tag = "widget_quote_toggle_ref",
                        onCheckedChange = { onAppearanceChange(appearanceConfig.copy(showReference = it)) }
                    )
                    EditorSwitchRow(
                        label = "إظهار زر تحديث النص",
                        checked = appearanceConfig.showRefreshButton,
                        tag = "widget_quote_toggle_refresh",
                        onCheckedChange = { onAppearanceChange(appearanceConfig.copy(showRefreshButton = it)) }
                    )
                    OutlinedTextField(
                        value = appearanceConfig.customText,
                        onValueChange = { onAppearanceChange(appearanceConfig.copy(customText = it)) },
                        label = { Text("نص مخصص (اختياري)") },
                        placeholder = { Text("اتركه فارغاً للتبديل التلقائي") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("widget_quote_custom_text")
                    )
                    OutlinedTextField(
                        value = appearanceConfig.customReference,
                        onValueChange = { onAppearanceChange(appearanceConfig.copy(customReference = it)) },
                        label = { Text("المصدر المخصص (اختياري)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("widget_quote_custom_ref")
                    )
                }

                ConfigurableWidgetKind.PLAYER -> {
                    EditorSectionTitle("السورة الافتراضية:")
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = {
                                    onPlayerSurahChange(if (playerSurahNumber <= 1) 114 else playerSurahNumber - 1)
                                },
                                modifier = Modifier.testTag("widget_player_surah_prev")
                            ) {
                                Icon(Icons.Filled.ChevronRight, contentDescription = "السورة السابقة")
                            }
                            TextButton(
                                onClick = { showSurahDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("widget_player_surah_picker")
                            ) {
                                Text(
                                    text = "$playerSurahNumber. ${QuranWidgetStateStore.surahTitleFor(playerSurahNumber)}",
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = {
                                    onPlayerSurahChange(if (playerSurahNumber >= 114) 1 else playerSurahNumber + 1)
                                },
                                modifier = Modifier.testTag("widget_player_surah_next")
                            ) {
                                Icon(Icons.Filled.ChevronLeft, contentDescription = "السورة التالية")
                            }
                        }
                    }

                    EditorSectionTitle("القارئ:")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = appearanceConfig.customQariId.isBlank(),
                            onClick = { onAppearanceChange(appearanceConfig.copy(customQariId = "")) },
                            label = { Text("حسب التطبيق", fontSize = 12.sp) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("widget_qari_default")
                        )
                        IslamicDataset.qaris.take(8).forEach { qari ->
                            FilterChip(
                                selected = appearanceConfig.customQariId == qari.id,
                                onClick = { onAppearanceChange(appearanceConfig.copy(customQariId = qari.id)) },
                                label = { Text(qari.nameAr, fontSize = 12.sp, maxLines = 1) },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("widget_qari_${qari.id}")
                            )
                        }
                    }

                    EditorSwitchRow(
                        label = "إظهار اسم القارئ",
                        checked = appearanceConfig.showSubtitle,
                        tag = "widget_player_toggle_sub",
                        onCheckedChange = { onAppearanceChange(appearanceConfig.copy(showSubtitle = it)) }
                    )
                    EditorSwitchRow(
                        label = "إظهار أيقونة التطبيق",
                        checked = appearanceConfig.showArtwork,
                        tag = "widget_player_toggle_art",
                        onCheckedChange = { onAppearanceChange(appearanceConfig.copy(showArtwork = it)) }
                    )
                    EditorSwitchRow(
                        label = "إظهار زر المفضلة",
                        checked = appearanceConfig.showFavButton,
                        tag = "widget_player_toggle_fav",
                        onCheckedChange = { onAppearanceChange(appearanceConfig.copy(showFavButton = it)) }
                    )
                    EditorSwitchRow(
                        label = "إظهار زر التكرار",
                        checked = appearanceConfig.showRepeatButton,
                        tag = "widget_player_toggle_repeat",
                        onCheckedChange = { onAppearanceChange(appearanceConfig.copy(showRepeatButton = it)) }
                    )
                }

                ConfigurableWidgetKind.PRAYER -> Unit
            }

            // Reset button
            TextButton(
                onClick = {
                    val reset = when (kind) {
                        ConfigurableWidgetKind.AYAH -> WidgetAppearanceConfig.defaultAyah()
                        ConfigurableWidgetKind.PLAYER -> WidgetAppearanceConfig.defaultPlayer()
                        ConfigurableWidgetKind.QUOTE_HADITH -> WidgetAppearanceConfig.defaultQuote()
                        ConfigurableWidgetKind.PRAYER -> appearanceConfig
                    }
                    onAppearanceChange(reset)
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("widget_editor_reset")
            ) {
                Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("استعادة التصميم الافتراضي")
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("widget_editor_cancel")
            ) {
                Text("إلغاء")
            }
            Button(
                onClick = onSave,
                modifier = Modifier
                    .weight(1.4f)
                    .heightIn(min = 48.dp)
                    .testTag("widget_editor_save")
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(saveLabel, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showSurahDialog) {
        AlertDialog(
            onDismissRequest = { showSurahDialog = false },
            title = { Text("اختر السورة") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    IslamicDataset.surahs.forEach { surah ->
                        TextButton(
                            onClick = {
                                onPlayerSurahChange(surah.number)
                                showSurahDialog = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = "${surah.number}. سورة ${surah.nameAr}",
                                modifier = Modifier.fillMaxWidth(),
                                fontWeight = if (surah.number == playerSurahNumber) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSurahDialog = false }) { Text("إغلاق") }
            }
        )
    }
}

@Composable
private fun PrayerWidgetEditorFields(
    config: WidgetCustomConfig,
    onChange: (WidgetCustomConfig) -> Unit
) {
    EditorSectionTitle("سمة ويدجت المواقيت:")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        WidgetAppearancePresets.all.forEach { preset ->
            FilterChip(
                selected = config.theme == preset.id,
                onClick = {
                    onChange(
                        config.copy(
                            theme = preset.id,
                            bgColorHex = preset.bgColorHex,
                            bgAlphaPercent = preset.bgAlphaPercent,
                            textPrimaryHex = preset.textColorHex,
                            textSecondaryHex = preset.secondaryTextColorHex,
                            accentHex = preset.accentColorHex
                        )
                    )
                },
                label = { Text(preset.labelAr, fontSize = 12.sp) },
                modifier = Modifier.heightIn(min = 48.dp).testTag("prayer_preset_${preset.id}")
            )
        }
    }
    LabeledSlider(
        label = "الشفافية: ${config.bgAlphaPercent}%",
        value = config.bgAlphaPercent.toFloat(),
        range = 20f..100f,
        tag = "prayer_alpha_slider",
        onValueChange = { onChange(config.copy(bgAlphaPercent = it.roundToInt())) }
    )
    LabeledSlider(
        label = "استدارة الحواف: ${config.cardCornerDp}dp",
        value = config.cardCornerDp.toFloat(),
        range = 0f..32f,
        tag = "prayer_corner_slider",
        onValueChange = { onChange(config.copy(cardCornerDp = it.roundToInt())) }
    )
    LabeledSlider(
        label = "حجم الخط: ${(config.fontScale * 100).roundToInt()}%",
        value = config.fontScale,
        range = 0.8f..1.3f,
        tag = "prayer_font_slider",
        onValueChange = { onChange(config.copy(fontScale = it)) }
    )
    OutlinedTextField(
        value = config.customCityLabel,
        onValueChange = { onChange(config.copy(customCityLabel = it)) },
        label = { Text("اسم مدينة مخصص (اختياري)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("prayer_city_input")
    )
    OutlinedTextField(
        value = config.dhikrText,
        onValueChange = { onChange(config.copy(dhikrText = it)) },
        label = { Text("نص الذكر أسفل الويدجت") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("prayer_dhikr_input")
    )
    EditorSwitchRow("إظهار الساعة", config.showClock, "prayer_toggle_clock") { onChange(config.copy(showClock = it)) }
    EditorSwitchRow("إظهار الصلاة القادمة", config.showNextPrayer, "prayer_toggle_next") { onChange(config.copy(showNextPrayer = it)) }
    EditorSwitchRow("إظهار العد التنازلي", config.showCountdown, "prayer_toggle_countdown") { onChange(config.copy(showCountdown = it)) }
    EditorSwitchRow("إظهار التاريخ الهجري", config.showHijriDate, "prayer_toggle_hijri") { onChange(config.copy(showHijriDate = it)) }
    EditorSwitchRow("إظهار التاريخ الميلادي", config.showGregorianDate, "prayer_toggle_greg") { onChange(config.copy(showGregorianDate = it)) }
    EditorSwitchRow("إظهار الموقع", config.showLocation, "prayer_toggle_loc") { onChange(config.copy(showLocation = it)) }
    EditorSwitchRow("إظهار درجة الحرارة", config.showTemperature, "prayer_toggle_temp") { onChange(config.copy(showTemperature = it)) }
    EditorSwitchRow("إظهار صف مواقيت الصلوات", config.showPrayersRow, "prayer_toggle_row") { onChange(config.copy(showPrayersRow = it)) }
    EditorSwitchRow("إظهار الذكر بالأسفل", config.showDhikr, "prayer_toggle_dhikr") { onChange(config.copy(showDhikr = it)) }
}

@Composable
private fun EditorSectionTitle(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun ColorSwatchRow(
    options: List<Pair<String, Long>>,
    selectedHex: Long,
    tagPrefix: String,
    onSelect: (Long) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (label, hex) ->
            val selected = selectedHex == hex
            Surface(
                shape = CircleShape,
                color = Color(hex),
                border = BorderStroke(
                    width = if (selected) 3.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(38.dp)
                    .clickable { onSelect(hex) }
                    .testTag("${tagPrefix}_${label}")
            ) {
                if (selected) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = label,
                            tint = if (hex == 0xFF111827) Color.White else Color.Black,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    tag: String,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 12.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(tag)
        )
    }
}

@Composable
private fun EditorSwitchRow(
    label: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}
