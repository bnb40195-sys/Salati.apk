package com.example.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.WidgetCustomConfig
import com.example.data.models.CityLocation
import com.example.data.models.DayPrayerTimes
import com.example.data.models.HijriDate
import com.example.data.models.PrayerType
import com.example.widget.PrayerAppWidgetProvider
import java.text.SimpleDateFormat
import java.util.*

private data class WidgetThemePreset(
    val id: String,
    val labelAr: String,
    val bgHex: Long,
    val accentHex: Long,
    val textPrimaryHex: Long,
    val textSecondaryHex: Long
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetsPreviewScreen(
    selectedCity: CityLocation,
    prayerTimes: DayPrayerTimes?,
    hijriDate: HijriDate,
    initialConfig: WidgetCustomConfig = WidgetCustomConfig(),
    temperatureDisplay: String = "24°C",
    onSaveFullConfig: (WidgetCustomConfig) -> Unit = {},
    onResetConfig: () -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var config by remember(initialConfig) { mutableStateOf(initialConfig) }
    var customDhikrInput by remember(initialConfig) { mutableStateOf(initialConfig.dhikrText) }
    var customCityInput by remember(initialConfig) { mutableStateOf(initialConfig.customCityLabel) }
    var showPinInstructionsDialog by remember { mutableStateOf(false) }

    fun saveAndBroadcast(updated: WidgetCustomConfig, showToast: Boolean = false) {
        config = updated
        onSaveFullConfig(updated)
        PrayerAppWidgetProvider.updateAllWidgets(context)
        if (showToast) {
            Toast.makeText(context, "تم حفظ التعديلات وتحديث الويدجت بنجاح!", Toast.LENGTH_SHORT).show()
        }
    }

    val scale = config.fontScale.coerceIn(0.8f, 1.3f)
    val alphaFactor = config.bgAlphaPercent.coerceIn(20, 100) / 100f
    val cornerDp = config.cardCornerDp.coerceIn(0, 32)
    val bgTopColor = Color(config.bgColorHex).copy(alpha = alphaFactor)
    val bgBottomColor = Color(
        red = (Color(config.bgColorHex).red * 0.65f),
        green = (Color(config.bgColorHex).green * 0.65f),
        blue = (Color(config.bgColorHex).blue * 0.65f),
        alpha = alphaFactor
    )
    val cardBackgroundBrush = Brush.verticalGradient(listOf(bgTopColor, bgBottomColor))

    val accentColor = Color(config.accentHex)
    val primaryTextColor = Color(config.textPrimaryHex)
    val secondaryTextColor = Color(config.textSecondaryHex)
    val greenSunriseColor = Color(0xFF4ADE80)

    val effectiveTimeFormat = when (config.clockFormatOverride) {
        "12h" -> "12h"
        "24h" -> "24h"
        else -> "24h"
    }
    val timeFormatter = remember(effectiveTimeFormat) {
        if (effectiveTimeFormat == "12h") SimpleDateFormat("hh:mm a", Locale("ar"))
        else SimpleDateFormat("HH:mm", Locale.getDefault())
    }
    val clockFormatter = remember(effectiveTimeFormat) {
        if (effectiveTimeFormat == "12h") SimpleDateFormat("hh:mm", Locale.getDefault())
        else SimpleDateFormat("HH:mm", Locale.getDefault())
    }
    val gregorianDateFormatter = remember { SimpleDateFormat("d MMMM yyyy", Locale("ar")) }

    val currentTimeMillis = System.currentTimeMillis()
    val gregorianDateStr = remember(currentTimeMillis) { gregorianDateFormatter.format(Date(currentTimeMillis)) }
    val currentClockStr = remember(currentTimeMillis, effectiveTimeFormat) { clockFormatter.format(Date(currentTimeMillis)) }

    val prayerList = remember(prayerTimes) {
        if (prayerTimes == null) emptyList()
        else listOf(
            PrayerType.FAJR to prayerTimes.fajr,
            PrayerType.SUNRISE to prayerTimes.sunrise,
            PrayerType.DHUHR to prayerTimes.dhuhr,
            PrayerType.ASR to prayerTimes.asr,
            PrayerType.MAGHRIB to prayerTimes.maghrib,
            PrayerType.ISHA to prayerTimes.isha
        )
    }

    val (nextPrayer, nextPrayerMillis) = remember(prayerList, currentTimeMillis) {
        val next = prayerList.firstOrNull { it.second > currentTimeMillis }
        if (next != null) next
        else PrayerType.FAJR to ((prayerList.firstOrNull()?.second ?: currentTimeMillis) + 86400000L)
    }

    val diffMinutes = remember(nextPrayerMillis, currentTimeMillis) {
        val diff = (nextPrayerMillis - currentTimeMillis).coerceAtLeast(0)
        (diff / (1000 * 60)).toInt()
    }
    val countdownDisplay = if (diffMinutes < 60) "$diffMinutes دقيقة" else "${diffMinutes / 60} س و ${diffMinutes % 60} د"
    val nextPrayerFormattedTime = timeFormatter.format(Date(nextPrayerMillis))
    val displayCityName = config.customCityLabel.trim().ifEmpty { "${selectedCity.nameAr}، ${selectedCity.countryAr}" }

    val themePresets = remember {
        listOf(
            WidgetThemePreset("forest", "طبيعة وغابات", 0xFF1A2819, 0xFFFFA040, 0xFFFFFFFF, 0xFFD1D5DB),
            WidgetThemePreset("emerald", "زمردي إسلامي", 0xFF0A231C, 0xFFE5A93C, 0xFFFFFFFF, 0xFFCBD5E1),
            WidgetThemePreset("amoled", "أسود AMOLED", 0xFF090B0E, 0xFFE5A93C, 0xFFFFFFFF, 0xFF94A3B8),
            WidgetThemePreset("navy", "أزرق ملكي", 0xFF0B192C, 0xFF60A5FA, 0xFFFFFFFF, 0xFFBFDBFE),
            WidgetThemePreset("gold_dark", "ليلي ذهبي", 0xFF23180A, 0xFFFBBF24, 0xFFFEF3C7, 0xFFFDE68A)
        )
    }

    LazyColumn(
        modifier = modifier
            .testTag("widgets_preview_screen")
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Screen Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("widgets_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "استوديو تعديل الويدجت الكامل",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "تحكم شامل في الألوان والشفافية والحواف والخطوط وعناصر الويدجت",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Live Interactive Widget Preview Card
        item {
            Text(
                text = "معاينة حية للويدجت (تنعكس مباشرة على ويدجت الشاشة):",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("prayer_widget_live_preview"),
                shape = RoundedCornerShape(cornerDp.dp),
                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.18f)),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(cardBackgroundBrush)
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(horizontalAlignment = Alignment.Start) {
                                if (config.showCountdown) {
                                    Text(
                                        text = countdownDisplay,
                                        fontSize = (24f * scale).sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = accentColor
                                    )
                                }
                                Text(
                                    text = "حتى ${nextPrayer.arName} @ $nextPrayerFormattedTime",
                                    fontSize = (13f * scale).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryTextColor
                                )
                                if (config.showLocation || config.showTemperature) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(top = 2.dp)
                                    ) {
                                        if (config.showLocation) {
                                            Text(
                                                text = displayCityName,
                                                fontSize = (11f * scale).sp,
                                                color = secondaryTextColor
                                            )
                                        }
                                        if (config.showTemperature) {
                                            Text(
                                                text = if (config.showLocation) "• $temperatureDisplay" else temperatureDisplay,
                                                fontSize = (11f * scale).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = accentColor
                                            )
                                        }
                                    }
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                if (config.showHijriDate) {
                                    Text(
                                        text = hijriDate.formattedAr,
                                        fontSize = (11f * scale).sp,
                                        color = secondaryTextColor
                                    )
                                }
                                if (config.showGregorianDate) {
                                    Text(
                                        text = gregorianDateStr,
                                        fontSize = (11f * scale).sp,
                                        color = secondaryTextColor.copy(alpha = 0.85f)
                                    )
                                }
                                if (config.showClock) {
                                    Text(
                                        text = currentClockStr,
                                        fontSize = (32f * scale).sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = primaryTextColor,
                                        letterSpacing = 1.sp
                                    )
                                }
                            }
                        }

                        if (config.showPrayersRow) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val prayerDisplayList = listOf(
                                    Triple(PrayerType.ISHA, "العشاء", prayerTimes?.let { timeFormatter.format(Date(it.isha)) } ?: "19:31"),
                                    Triple(PrayerType.MAGHRIB, "المغرب", prayerTimes?.let { timeFormatter.format(Date(it.maghrib)) } ?: "18:14"),
                                    Triple(PrayerType.ASR, "العصر", prayerTimes?.let { timeFormatter.format(Date(it.asr)) } ?: "15:47"),
                                    Triple(PrayerType.DHUHR, "الظهر", prayerTimes?.let { timeFormatter.format(Date(it.dhuhr)) } ?: "12:51"),
                                    Triple(PrayerType.SUNRISE, "الشروق", prayerTimes?.let { timeFormatter.format(Date(it.sunrise)) } ?: "06:22"),
                                    Triple(PrayerType.FAJR, "الفجر", prayerTimes?.let { timeFormatter.format(Date(it.fajr)) } ?: "05:06")
                                )

                                prayerDisplayList.forEach { (type, name, timeStr) ->
                                    val isNext = type == nextPrayer
                                    val isSunrise = type == PrayerType.SUNRISE
                                    val timeColor = when {
                                        isSunrise -> greenSunriseColor
                                        isNext -> accentColor
                                        else -> primaryTextColor
                                    }

                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = name,
                                            fontSize = (11.5f * scale).sp,
                                            color = if (isNext) accentColor else secondaryTextColor,
                                            fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = timeStr,
                                            fontSize = (12.5f * scale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = timeColor
                                        )
                                    }
                                }
                            }
                        }

                        if (config.showDhikr) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = config.dhikrText.ifBlank { "سبحان الله العظيم" },
                                fontSize = (13f * scale).sp,
                                fontWeight = FontWeight.Medium,
                                color = primaryTextColor.copy(alpha = 0.95f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // Action: Pin Widget to Home Screen
        item {
            Button(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        val appWidgetManager = context.getSystemService(AppWidgetManager::class.java)
                        val provider = ComponentName(context, PrayerAppWidgetProvider::class.java)
                        if (appWidgetManager.isRequestPinAppWidgetSupported) {
                            saveAndBroadcast(config, showToast = true)
                            appWidgetManager.requestPinAppWidget(provider, null, null)
                        } else {
                            showPinInstructionsDialog = true
                        }
                    } else {
                        showPinInstructionsDialog = true
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pin_widget_to_home_button")
            ) {
                Icon(Icons.Filled.AddCircleOutline, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "تثبيت الويدجت على الشاشة الرئيسية للهاتف",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
        }

        // 1. Quick Presets, Background Color, Transparency, Corner Radius & Font Scale
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "المظهر والخلفية والشفافية والحجم:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text("قوالب جاهزة:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(themePresets) { preset ->
                            val selected = config.theme == preset.id
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    saveAndBroadcast(
                                        config.copy(
                                            theme = preset.id,
                                            bgColorHex = preset.bgHex,
                                            accentHex = preset.accentHex,
                                            textPrimaryHex = preset.textPrimaryHex,
                                            textSecondaryHex = preset.textSecondaryHex
                                        )
                                    )
                                },
                                label = { Text(preset.labelAr, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                            )
                        }
                    }

                    Text("لون خلفية الويدجت:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val bgSwatches = listOf(
                        0xFF0A231C, 0xFF1A2819, 0xFF090B0E, 0xFF062B21,
                        0xFF0B192C, 0xFF23180A, 0xFF1F1630, 0xFF281219
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(bgSwatches) { hex ->
                            val isSelected = config.bgColorHex == hex
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) accentColor else Color.White.copy(alpha = 0.25f),
                                        shape = CircleShape
                                    )
                                    .clickable { saveAndBroadcast(config.copy(bgColorHex = hex)) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    // Opacity Slider
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("شفافية الخلفية:", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Text("${config.bgAlphaPercent}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = accentColor)
                        }
                        Slider(
                            value = config.bgAlphaPercent.toFloat(),
                            onValueChange = { config = config.copy(bgAlphaPercent = it.toInt()) },
                            onValueChangeFinished = { saveAndBroadcast(config) },
                            valueRange = 20f..100f
                        )
                    }

                    // Corner Radius Slider
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("استدارة الزوايا:", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Text("${config.cardCornerDp} dp", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = accentColor)
                        }
                        Slider(
                            value = config.cardCornerDp.toFloat(),
                            onValueChange = { config = config.copy(cardCornerDp = it.toInt()) },
                            onValueChangeFinished = { saveAndBroadcast(config) },
                            valueRange = 0f..32f
                        )
                    }

                    // Font Scale Slider
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("حجم الخط داخل الويدجت:", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Text("${String.format(Locale.US, "%.2f", config.fontScale)}x", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = accentColor)
                        }
                        Slider(
                            value = config.fontScale,
                            onValueChange = { config = config.copy(fontScale = it) },
                            onValueChangeFinished = { saveAndBroadcast(config) },
                            valueRange = 0.8f..1.3f
                        )
                    }
                }
            }
        }

        // 2. Accent & Text Colors
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "ألوان النصوص والعد التنازلي:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text("لون التمييز والعد التنازلي:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val accentSwatches = listOf(0xFFFFA040, 0xFFE5A93C, 0xFF10B981, 0xFF14B8A6, 0xFF60A5FA, 0xFFF472B6)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(accentSwatches) { hex ->
                            val isSelected = config.accentHex == hex
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(if (isSelected) 2.5.dp else 1.dp, Color.White, CircleShape)
                                    .clickable { saveAndBroadcast(config.copy(accentHex = hex)) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) Icon(Icons.Filled.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Text("لون النص الرئيسي والساعة:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val primaryTextSwatches = listOf(0xFFFFFFFF, 0xFFF8FAFC, 0xFFFEF3C7, 0xFFD1FAE5, 0xFFE0F2FE)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(primaryTextSwatches) { hex ->
                            val isSelected = config.textPrimaryHex == hex
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(if (isSelected) 2.5.dp else 1.dp, accentColor, CircleShape)
                                    .clickable { saveAndBroadcast(config.copy(textPrimaryHex = hex)) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) Icon(Icons.Filled.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Text("لون النصوص الثانوية والتواريخ:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val secondaryTextSwatches = listOf(0xFFCBD5E1, 0xFF94A3B8, 0xFFFDE68A, 0xFFA7F3D0, 0xFFBFDBFE)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(secondaryTextSwatches) { hex ->
                            val isSelected = config.textSecondaryHex == hex
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(if (isSelected) 2.5.dp else 1.dp, accentColor, CircleShape)
                                    .clickable { saveAndBroadcast(config.copy(textSecondaryHex = hex)) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) Icon(Icons.Filled.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // 3. Elements Visibility Toggles (All 8 items)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "إظهار وإخفاء عناصر الويدجت:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    WidgetToggleRow("العد التنازلي للصلاة القادمة", config.showCountdown) {
                        saveAndBroadcast(config.copy(showCountdown = it))
                    }
                    WidgetToggleRow("الساعة الرقمية الحية", config.showClock) {
                        saveAndBroadcast(config.copy(showClock = it))
                    }
                    WidgetToggleRow("التاريخ الهجري", config.showHijriDate) {
                        saveAndBroadcast(config.copy(showHijriDate = it))
                    }
                    WidgetToggleRow("التاريخ الميلادي", config.showGregorianDate) {
                        saveAndBroadcast(config.copy(showGregorianDate = it))
                    }
                    WidgetToggleRow("اسم المدينة والموقع", config.showLocation) {
                        saveAndBroadcast(config.copy(showLocation = it))
                    }
                    WidgetToggleRow("درجة الحرارة المباشرة ($temperatureDisplay)", config.showTemperature) {
                        saveAndBroadcast(config.copy(showTemperature = it))
                    }
                    WidgetToggleRow("شريط مواقيت الصلوات الست", config.showPrayersRow) {
                        saveAndBroadcast(config.copy(showPrayersRow = it))
                    }
                    WidgetToggleRow("الذكر المبارك أسفل الويدجت", config.showDhikr) {
                        saveAndBroadcast(config.copy(showDhikr = it))
                    }
                }
            }
        }

        // 4. Clock Format & Custom City Label
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "صيغة الوقت واسم المدينة على الويدجت:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("auto" to "حسب التطبيق", "12h" to "نظام 12 ساعة", "24h" to "نظام 24 ساعة").forEach { (key, label) ->
                            FilterChip(
                                selected = config.clockFormatOverride == key,
                                onClick = { saveAndBroadcast(config.copy(clockFormatOverride = key)) },
                                label = { Text(label, fontSize = 11.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = customCityInput,
                        onValueChange = {
                            customCityInput = it
                            config = config.copy(customCityLabel = it)
                        },
                        label = { Text("تسمية مخصصة للموقع (اتركه فارغاً للاسم التلقائي: ${selectedCity.nameAr})", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            IconButton(onClick = { saveAndBroadcast(config.copy(customCityLabel = customCityInput), showToast = true) }) {
                                Icon(Icons.Filled.Check, contentDescription = "حفظ اسم المدينة", tint = accentColor)
                            }
                        }
                    )
                }
            }
        }

        // 5. Dhikr Presets & Custom Text
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "الذكر المبارك أسفل الويدجت:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val presets = listOf(
                        "سبحان الله العظيم",
                        "أستغفر الله وأتوب إليه",
                        "لا إله إلا الله وحده لا شريك له",
                        "اللهم صلِّ وسلم على نبينا محمد",
                        "سبحان الله وبحمده سبحان الله العظيم",
                        "لا حول ولا قوة إلا بالله"
                    )

                    presets.chunked(2).forEach { rowPresets ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(vertical = 3.dp)
                        ) {
                            rowPresets.forEach { dhikrItem ->
                                val isSelected = config.dhikrText == dhikrItem
                                Surface(
                                    onClick = {
                                        customDhikrInput = dhikrItem
                                        saveAndBroadcast(config.copy(dhikrText = dhikrItem))
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) accentColor.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                                    border = if (isSelected) BorderStroke(1.dp, accentColor) else null,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = dhikrItem,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = customDhikrInput,
                        onValueChange = {
                            customDhikrInput = it
                            config = config.copy(dhikrText = it)
                        },
                        label = { Text("أو اكتب ذكراً مخصصاً", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            IconButton(onClick = { saveAndBroadcast(config.copy(dhikrText = customDhikrInput), showToast = true) }) {
                                Icon(Icons.Filled.Check, contentDescription = "حفظ الذكر", tint = accentColor)
                            }
                        },
                        singleLine = true
                    )
                }
            }
        }

        // Save & Reset Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = {
                        saveAndBroadcast(
                            config.copy(
                                dhikrText = customDhikrInput.ifBlank { "سبحان الله العظيم" },
                                customCityLabel = customCityInput.trim()
                            ),
                            showToast = true
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("save_widget_config_button")
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("حفظ وتطبيق على الويدجت", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = {
                        onResetConfig()
                        PrayerAppWidgetProvider.updateAllWidgets(context)
                        Toast.makeText(context, "تمت استعادة الإعدادات الافتراضية للويدجت", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("reset_widget_config_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("الافتراضي", fontSize = 12.sp)
                }
            }
        }
    }

    if (showPinInstructionsDialog) {
        AlertDialog(
            onDismissRequest = { showPinInstructionsDialog = false },
            title = {
                Text(
                    text = "طريقة إضافة الويدجت يدوياً إلى شاشة الهاتف",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("1. اخرج إلى الشاشة الرئيسية لهاتفك (Home Screen).", fontSize = 13.sp)
                    Text("2. اضغط مطولاً على أي مساحة فارغة في الشاشة الرئيسية.", fontSize = 13.sp)
                    Text("3. اختر \"التطبيقات المصغرة\" أو \"Widgets\".", fontSize = 13.sp)
                    Text("4. ابحث عن تطبيق \"ديني\" واختر ويدجت مواقيت الصلاة.", fontSize = 13.sp)
                    Text("5. اسحب الويدجت وضعه في المكان المناسب على شاشتك.", fontSize = 13.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showPinInstructionsDialog = false }) {
                    Text("حسناً فهمت", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun WidgetToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.5.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
