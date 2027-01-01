package com.example.ui.components

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AlertSoundsCatalog
import com.example.data.models.AdhanAudioModel
import com.example.data.models.CityLocation
import com.example.data.models.DayPrayerTimes
import com.example.data.services.DigitFormatter
import com.example.data.services.PrayerTimeCalculator
import com.example.data.services.ReminderAlarmScheduler
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private enum class FridaySoundTarget {
    FIRST_ADHAN, PRE_DUA, SECOND_ADHAN, IQAMA, POST_ATHKAR
}

private enum class FridayTextTarget {
    PRE_DUA, IQAMA, POST_ATHKAR
}

@Composable
fun FridayRemindersSection(
    prayerTimes: DayPrayerTimes?,
    selectedCity: CityLocation,
    digitType: String,
    timeFormat: String,
    adhanAudiosList: List<AdhanAudioModel>,
    isAnyAudioPlaying: Boolean,
    fridayFirstAdhan: Boolean,
    fridayFirstTimeMode: String,
    fridayFirstMinutesBefore: Int,
    fridayFirstMinutesAfterDhuhr: Int,
    fridayFirstAdhanTime: String,
    fridayFirstAdhanSoundId: String,
    fridaySecondAdhan: Boolean,
    fridaySecondAdhanMinutes: Int,
    fridaySecondAdhanSoundId: String,
    fridaySoundOnly: Boolean,
    fridayPreDuaEnabled: Boolean,
    fridayPreDuaMinutesBefore: Int,
    fridayPreDuaText: String,
    fridayPreDuaSoundId: String,
    fridayIqamaEnabled: Boolean,
    fridayIqamaMinutesAfter: Int,
    fridayIqamaText: String,
    fridayIqamaSoundId: String,
    fridayPostAthkarEnabled: Boolean,
    fridayPostAthkarDelayMinutes: Int,
    fridayPostAthkarText: String,
    fridayPostAthkarSoundEnabled: Boolean,
    fridayPostAthkarSoundId: String,
    fridaySalawatEnabled: Boolean,
    fridaySalawatMode: String,
    fridaySalawatMinutesAfterFirst: Int,
    fridaySalawatTime: String,
    onUpdateFridaySettings: (Boolean, Boolean, Boolean) -> Unit,
    onUpdateFridayFirstTimeConfig: (String, String, Int) -> Unit,
    onUpdateFridayMinutes: (Int, Int) -> Unit,
    onUpdateFridayFirstSound: (String) -> Unit,
    onUpdateFridaySecondSound: (String) -> Unit,
    onUpdateFridayPreDua: (Boolean, Int, String, String) -> Unit,
    onUpdateFridayIqama: (Boolean, Int, String, String) -> Unit,
    onUpdateFridayPostAthkar: (Boolean, Int, String, Boolean, String) -> Unit,
    onUpdateFridaySalawatSettings: (Boolean, String, Int, String) -> Unit,
    onPlaySoundPreview: (String) -> Unit,
    onStopSoundPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var soundPickerTarget by remember { mutableStateOf<FridaySoundTarget?>(null) }
    var textEditTarget by remember { mutableStateOf<FridayTextTarget?>(null) }

    val fridayActive = fridayFirstAdhan || fridaySecondAdhan
    val activeCount = listOf(
        fridayFirstAdhan,
        fridayPreDuaEnabled && fridayFirstAdhan,
        fridaySecondAdhan,
        fridayIqamaEnabled && fridayActive,
        fridayPostAthkarEnabled && fridayActive
    ).count { it }

    val cityZone = remember(selectedCity.timezoneOffsetHours) {
        TimeZone.getTimeZone(PrayerTimeCalculator.formatGmtZoneId(selectedCity.timezoneOffsetHours))
    }
    val timeFmt = remember(timeFormat, cityZone) {
        (if (timeFormat == "24h") SimpleDateFormat("HH:mm", Locale.US)
        else SimpleDateFormat("hh:mm a", Locale("ar"))).apply { timeZone = cityZone }
    }
    val referenceDhuhrMillis = remember(prayerTimes?.dhuhr, cityZone) {
        prayerTimes?.dhuhr ?: Calendar.getInstance(cityZone).apply {
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 20)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val schedulePreview = remember(
        referenceDhuhrMillis, cityZone,
        fridayFirstAdhan, fridayFirstTimeMode, fridayFirstMinutesBefore, fridayFirstMinutesAfterDhuhr, fridayFirstAdhanTime,
        fridaySecondAdhan, fridaySecondAdhanMinutes,
        fridayPreDuaEnabled, fridayPreDuaMinutesBefore,
        fridayIqamaEnabled, fridayIqamaMinutesAfter,
        fridayPostAthkarEnabled, fridayPostAthkarDelayMinutes,
        fridaySalawatEnabled, fridaySalawatMode, fridaySalawatMinutesAfterFirst, fridaySalawatTime
    ) {
        ReminderAlarmScheduler.computeFridayScheduleTimes(
            dhuhrMillisOnFriday = referenceDhuhrMillis,
            cityZone = cityZone,
            fridayFirstEnabled = fridayFirstAdhan,
            fridayFirstTimeMode = fridayFirstTimeMode,
            fridayFirstMinutesBefore = fridayFirstMinutesBefore,
            fridayFirstMinutesAfterDhuhr = fridayFirstMinutesAfterDhuhr,
            fridayFirstExactTime = fridayFirstAdhanTime,
            fridaySecondEnabled = fridaySecondAdhan,
            fridaySecondMinutesAfterFirst = fridaySecondAdhanMinutes,
            preAdhanDuaEnabled = fridayPreDuaEnabled,
            preAdhanDuaMinutesBefore = fridayPreDuaMinutesBefore,
            iqamaEnabled = fridayIqamaEnabled,
            iqamaMinutesAfter = fridayIqamaMinutesAfter,
            postAthkarEnabled = fridayPostAthkarEnabled,
            postAthkarDelayMinutes = fridayPostAthkarDelayMinutes,
            fridaySalawatEnabled = fridaySalawatEnabled,
            fridaySalawatMode = fridaySalawatMode,
            fridaySalawatMinutesAfterFirst = fridaySalawatMinutesAfterFirst,
            fridaySalawatExactTime = fridaySalawatTime
        )
    }

    fun fmtClock(millis: Long): String = DigitFormatter.format(timeFmt.format(Date(millis)), digitType)

    fun openTimePicker(currentHHmm: String, onPicked: (String) -> Unit) {
        val parts = DigitFormatter.format(currentHHmm, "western").split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 12
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        TimePickerDialog(
            context,
            { _, pickedH, pickedM ->
                onPicked(String.format(Locale.US, "%02d:%02d", pickedH, pickedM))
            },
            h,
            m,
            timeFormat == "24h"
        ).show()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("friday_section_list"),
        contentPadding = PaddingValues(top = 12.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Master status + Dhuhr Friday-only suppression notice
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("friday_master_status_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (fridayActive) EmeraldLight.copy(alpha = 0.12f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                border = BorderStroke(1.dp, if (fridayActive) EmeraldLight.copy(alpha = 0.5f) else GoldAccent.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Mosque, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(22.dp))
                            Column {
                                Text(
                                    text = "تذكيرات يوم الجمعة المبارك",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "النشط الآن: ${DigitFormatter.format(activeCount.toString(), digitType)} تذكيرات مخصصة للجمعة",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (isAnyAudioPlaying) {
                            FilledTonalIconButton(
                                onClick = onStopSoundPreview,
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("friday_stop_audio_btn")
                            ) {
                                Icon(Icons.Filled.Stop, contentDescription = "إيقاف الصوت", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                if (fridayActive) Icons.Filled.Verified else Icons.Filled.Info,
                                contentDescription = null,
                                tint = if (fridayActive) EmeraldLight else GoldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (fridayActive) {
                                    "توقفت جميع تذكيرات الظهر (الدعاء، الأذان، الإقامة، وأذكار ما بعد الصلاة) يوم الجمعة فقط، وتعمل كالمعتاد من السبت إلى الخميس."
                                } else {
                                    "فعّل الأذان الأول أو الثاني للجمعة لإيقاف جميع تذكيرات الظهر يوم الجمعة فقط تلقائياً."
                                },
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // 2. Live Friday Timeline Preview
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("friday_timeline_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.28f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "تسلسل الجمعة القادم (${fmtClock(referenceDhuhrMillis)} موعد الظهر)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )
                    val steps = buildList {
                        schedulePreview.preAdhanDuaMillis?.let { add("دعاء قبل الأذان" to fmtClock(it)) }
                        schedulePreview.firstAdhanMillis?.let { add("الأذان الأول" to fmtClock(it)) }
                        schedulePreview.secondAdhanMillis?.let { add("الأذان الثاني" to fmtClock(it)) }
                        schedulePreview.iqamaMillis?.let { add("إقامة الجمعة" to fmtClock(it)) }
                        schedulePreview.postAthkarMillis?.let { add("أذكار بعد الصلاة" to fmtClock(it)) }
                    }
                    if (steps.isEmpty()) {
                        Text(
                            text = "لا توجد تذكيرات جمعة مفعّلة حالياً.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            steps.forEachIndexed { idx, (label, clock) ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (label.contains("الأذان")) GoldAccent.copy(alpha = 0.16f)
                                    else EmeraldLight.copy(alpha = 0.14f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (label.contains("الأذان")) GoldAccent.copy(alpha = 0.4f)
                                        else EmeraldLight.copy(alpha = 0.35f)
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                        Text(clock, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                                    }
                                }
                                if (idx < steps.lastIndex) {
                                    Icon(
                                        Icons.Filled.ArrowBack,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Friday First Adhan Card (supports AFTER Dhuhr, BEFORE Dhuhr, or Exact Time)
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("friday_first_adhan_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("الأذان الأول للجمعة", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            val desc = when (fridayFirstTimeMode) {
                                "exact_time" -> "وقت محدد: ${DigitFormatter.format(fridayFirstAdhanTime, digitType)}"
                                else -> if (fridayFirstMinutesAfterDhuhr == 0) "عند دخول وقت الظهر مباشرة"
                                else "بعد أذان الظهر بـ ${DigitFormatter.format(fridayFirstMinutesAfterDhuhr.toString(), digitType)} دقيقة"
                            }
                            Text(desc, fontSize = 11.sp, color = GoldAccent)
                        }
                        Switch(
                            checked = fridayFirstAdhan,
                            onCheckedChange = { onUpdateFridaySettings(it, fridaySecondAdhan, fridaySoundOnly) },
                            modifier = Modifier.testTag("friday_first_switch")
                        )
                    }
                    if (fridayFirstAdhan) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                "after_dhuhr" to "بعد الظهر",
                                "exact_time" to "وقت محدد"
                            ).forEach { (modeKey, modeLabel) ->
                                FridayChoiceChip(
                                    label = modeLabel,
                                    selected = if (modeKey == "exact_time") fridayFirstTimeMode == "exact_time" else fridayFirstTimeMode != "exact_time",
                                    activeColor = GoldAccent,
                                    onClick = { onUpdateFridayFirstTimeConfig(modeKey, fridayFirstAdhanTime, fridayFirstMinutesAfterDhuhr) },
                                    modifier = Modifier.weight(1f).testTag("friday_first_mode_$modeKey")
                                )
                            }
                        }
                        if (fridayFirstTimeMode == "exact_time") {
                            OutlinedButton(
                                onClick = {
                                    openTimePicker(fridayFirstAdhanTime) { picked ->
                                        onUpdateFridayFirstTimeConfig("exact_time", picked, fridayFirstMinutesAfterDhuhr)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("friday_first_exact_time_btn"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تغيير الوقت: ${DigitFormatter.format(fridayFirstAdhanTime, digitType)}", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            FridayMinuteChipRow(
                                options = listOf(0 to "عند الظهر", 5 to "5 د", 10 to "10 د", 15 to "15 د", 20 to "20 د", 30 to "30 د"),
                                selectedValue = fridayFirstMinutesAfterDhuhr,
                                digitType = digitType,
                                activeColor = EmeraldLight,
                                onSelect = { mins -> onUpdateFridayFirstTimeConfig("after_dhuhr", fridayFirstAdhanTime, mins) }
                            )
                            FridayMinuteStepper(
                                valueText = if (fridayFirstMinutesAfterDhuhr == 0) "عند الظهر (0 د)"
                                else "بعد الظهر بـ ${DigitFormatter.format(fridayFirstMinutesAfterDhuhr.toString(), digitType)} د",
                                onDecrement = {
                                    onUpdateFridayFirstTimeConfig("after_dhuhr", fridayFirstAdhanTime, (fridayFirstMinutesAfterDhuhr - 1).coerceAtLeast(0))
                                },
                                onIncrement = {
                                    onUpdateFridayFirstTimeConfig("after_dhuhr", fridayFirstAdhanTime, (fridayFirstMinutesAfterDhuhr + 1).coerceAtMost(120))
                                },
                                testTagPrefix = "friday_first_after_dhuhr"
                            )
                        }
                        FridaySoundRow(
                            soundName = AlertSoundsCatalog.resolveSoundName(fridayFirstAdhanSoundId, adhanAudiosList),
                            onPick = { soundPickerTarget = FridaySoundTarget.FIRST_ADHAN },
                            onPlay = { onPlaySoundPreview(fridayFirstAdhanSoundId) },
                            testTagPrefix = "friday_first_sound"
                        )
                    }
                }
            }
        }

        // 4. Dedicated Pre-Adhan Dua for Friday First Adhan ONLY
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("friday_pre_dua_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, EmeraldLight.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("دعاء قبل الأذان", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                "قبل الأذان بـ ${DigitFormatter.format(fridayPreDuaMinutesBefore.toString(), digitType)} دقيقة",
                                fontSize = 11.sp,
                                color = EmeraldLight
                            )
                        }
                        Switch(
                            checked = fridayPreDuaEnabled,
                            onCheckedChange = { onUpdateFridayPreDua(it, fridayPreDuaMinutesBefore, fridayPreDuaText, fridayPreDuaSoundId) },
                            modifier = Modifier.testTag("friday_pre_dua_switch")
                        )
                    }
                    if (fridayPreDuaEnabled) {
                        FridayMinuteChipRow(
                            options = listOf(5 to "5 د", 10 to "10 د", 15 to "15 د", 20 to "20 د", 30 to "30 د"),
                            selectedValue = fridayPreDuaMinutesBefore,
                            digitType = digitType,
                            activeColor = EmeraldLight,
                            onSelect = { mins -> onUpdateFridayPreDua(true, mins, fridayPreDuaText, fridayPreDuaSoundId) }
                        )
                        FridayMinuteStepper(
                            valueText = "قبل الأذان بـ ${DigitFormatter.format(fridayPreDuaMinutesBefore.toString(), digitType)} د",
                            onDecrement = { onUpdateFridayPreDua(true, (fridayPreDuaMinutesBefore - 1).coerceAtLeast(1), fridayPreDuaText, fridayPreDuaSoundId) },
                            onIncrement = { onUpdateFridayPreDua(true, (fridayPreDuaMinutesBefore + 1).coerceAtMost(60), fridayPreDuaText, fridayPreDuaSoundId) },
                            testTagPrefix = "friday_pre_dua"
                        )
                        FridayEditableTextRow(
                            label = "نص الدعاء:",
                            text = fridayPreDuaText,
                            onEdit = { textEditTarget = FridayTextTarget.PRE_DUA },
                            testTag = "friday_pre_dua_edit_text_btn"
                        )
                        FridaySoundRow(
                            soundName = AlertSoundsCatalog.resolveSoundName(fridayPreDuaSoundId, adhanAudiosList),
                            onPick = { soundPickerTarget = FridaySoundTarget.PRE_DUA },
                            onPlay = { onPlaySoundPreview(fridayPreDuaSoundId) },
                            testTagPrefix = "friday_pre_dua_sound"
                        )
                    }
                }
            }
        }

        // 5. Friday Second Adhan Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("friday_second_adhan_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("الأذان الثاني للجمعة", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                text = if (fridaySecondAdhanMinutes == 0 || !fridayFirstAdhan) "عند وقت الظهر / صعود الإمام إلى المنبر"
                                else "بعد الأذان الأول بـ ${DigitFormatter.format(fridaySecondAdhanMinutes.toString(), digitType)} دقيقة",
                                fontSize = 11.sp,
                                color = GoldAccent
                            )
                        }
                        Switch(
                            checked = fridaySecondAdhan,
                            onCheckedChange = { onUpdateFridaySettings(fridayFirstAdhan, it, fridaySoundOnly) },
                            modifier = Modifier.testTag("friday_second_switch")
                        )
                    }
                    if (fridaySecondAdhan) {
                        FridayMinuteChipRow(
                            options = listOf(0 to "المنبر", 5 to "5 د", 10 to "10 د", 15 to "15 د", 20 to "20 د", 30 to "30 د"),
                            selectedValue = fridaySecondAdhanMinutes,
                            digitType = digitType,
                            activeColor = GoldAccent,
                            onSelect = { mins -> onUpdateFridayMinutes(fridayFirstMinutesBefore, mins) }
                        )
                        FridayMinuteStepper(
                            valueText = if (fridaySecondAdhanMinutes == 0) "عند المنبر (0 د)"
                            else "بعد الأول بـ ${DigitFormatter.format(fridaySecondAdhanMinutes.toString(), digitType)} د",
                            onDecrement = { onUpdateFridayMinutes(fridayFirstMinutesBefore, (fridaySecondAdhanMinutes - 1).coerceAtLeast(0)) },
                            onIncrement = { onUpdateFridayMinutes(fridayFirstMinutesBefore, (fridaySecondAdhanMinutes + 1).coerceAtMost(120)) },
                            testTagPrefix = "friday_second_after_first"
                        )
                        FridaySoundRow(
                            soundName = AlertSoundsCatalog.resolveSoundName(fridaySecondAdhanSoundId, adhanAudiosList),
                            onPick = { soundPickerTarget = FridaySoundTarget.SECOND_ADHAN },
                            onPlay = { onPlaySoundPreview(fridaySecondAdhanSoundId) },
                            testTagPrefix = "friday_second_sound"
                        )
                    }
                }
            }
        }

        // 6. Dedicated Friday Iqama (after Second Adhan)
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("friday_iqama_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, EmeraldLight.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("تذكير الإقامة", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                "بعد الأذان بـ ${DigitFormatter.format(fridayIqamaMinutesAfter.toString(), digitType)} دقيقة",
                                fontSize = 11.sp,
                                color = EmeraldLight
                            )
                        }
                        Switch(
                            checked = fridayIqamaEnabled,
                            onCheckedChange = { onUpdateFridayIqama(it, fridayIqamaMinutesAfter, fridayIqamaText, fridayIqamaSoundId) },
                            modifier = Modifier.testTag("friday_iqama_switch")
                        )
                    }
                    if (fridayIqamaEnabled) {
                        FridayMinuteChipRow(
                            options = listOf(5 to "5 د", 10 to "10 د", 15 to "15 د", 20 to "20 د", 30 to "30 د"),
                            selectedValue = fridayIqamaMinutesAfter,
                            digitType = digitType,
                            activeColor = EmeraldLight,
                            onSelect = { mins -> onUpdateFridayIqama(true, mins, fridayIqamaText, fridayIqamaSoundId) }
                        )
                        FridayMinuteStepper(
                            valueText = "بعد الأذان بـ ${DigitFormatter.format(fridayIqamaMinutesAfter.toString(), digitType)} د",
                            onDecrement = { onUpdateFridayIqama(true, (fridayIqamaMinutesAfter - 1).coerceAtLeast(1), fridayIqamaText, fridayIqamaSoundId) },
                            onIncrement = { onUpdateFridayIqama(true, (fridayIqamaMinutesAfter + 1).coerceAtMost(60), fridayIqamaText, fridayIqamaSoundId) },
                            testTagPrefix = "friday_iqama"
                        )
                        FridayEditableTextRow(
                            label = "نص إضافي للإقامة:",
                            text = fridayIqamaText.ifBlank { "حان وقت إقامة صلاة الجمعة المباركة" },
                            onEdit = { textEditTarget = FridayTextTarget.IQAMA },
                            testTag = "friday_iqama_edit_text_btn"
                        )
                        FridaySoundRow(
                            soundName = AlertSoundsCatalog.resolveSoundName(fridayIqamaSoundId, adhanAudiosList),
                            onPick = { soundPickerTarget = FridaySoundTarget.IQAMA },
                            onPlay = { onPlaySoundPreview(fridayIqamaSoundId) },
                            testTagPrefix = "friday_iqama_sound"
                        )
                    }
                }
            }
        }

        // 7. Dedicated Friday Post-Prayer Athkar (after Second Adhan, fires ONCE)
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("friday_post_athkar_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, EmeraldLight.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("أذكار ما بعد صلاة الجمعة", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                "مرة واحدة بعد الصلاة بـ ${DigitFormatter.format(fridayPostAthkarDelayMinutes.toString(), digitType)} دقيقة",
                                fontSize = 11.sp,
                                color = EmeraldLight
                            )
                        }
                        Switch(
                            checked = fridayPostAthkarEnabled,
                            onCheckedChange = {
                                onUpdateFridayPostAthkar(it, fridayPostAthkarDelayMinutes, fridayPostAthkarText, fridayPostAthkarSoundEnabled, fridayPostAthkarSoundId)
                            },
                            modifier = Modifier.testTag("friday_post_athkar_switch")
                        )
                    }
                    if (fridayPostAthkarEnabled) {
                        FridayMinuteChipRow(
                            options = listOf(5 to "5 د", 10 to "10 د", 15 to "15 د", 20 to "20 د", 30 to "30 د"),
                            selectedValue = fridayPostAthkarDelayMinutes,
                            digitType = digitType,
                            activeColor = EmeraldLight,
                            onSelect = { mins ->
                                onUpdateFridayPostAthkar(true, mins, fridayPostAthkarText, fridayPostAthkarSoundEnabled, fridayPostAthkarSoundId)
                            }
                        )
                        FridayMinuteStepper(
                            valueText = "بعد الصلاة بـ ${DigitFormatter.format(fridayPostAthkarDelayMinutes.toString(), digitType)} د",
                            onDecrement = {
                                onUpdateFridayPostAthkar(true, (fridayPostAthkarDelayMinutes - 1).coerceAtLeast(1), fridayPostAthkarText, fridayPostAthkarSoundEnabled, fridayPostAthkarSoundId)
                            },
                            onIncrement = {
                                onUpdateFridayPostAthkar(true, (fridayPostAthkarDelayMinutes + 1).coerceAtMost(60), fridayPostAthkarText, fridayPostAthkarSoundEnabled, fridayPostAthkarSoundId)
                            },
                            testTagPrefix = "friday_post_athkar"
                        )
                        FridayEditableTextRow(
                            label = "نص الأذكار:",
                            text = fridayPostAthkarText,
                            onEdit = { textEditTarget = FridayTextTarget.POST_ATHKAR },
                            testTag = "friday_post_athkar_edit_text_btn"
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("تشغيل صوت مع أذكار الجمعة", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                            Switch(
                                checked = fridayPostAthkarSoundEnabled,
                                onCheckedChange = {
                                    onUpdateFridayPostAthkar(true, fridayPostAthkarDelayMinutes, fridayPostAthkarText, it, fridayPostAthkarSoundId)
                                },
                                modifier = Modifier.testTag("friday_post_athkar_sound_switch")
                            )
                        }
                        if (fridayPostAthkarSoundEnabled) {
                            FridaySoundRow(
                                soundName = AlertSoundsCatalog.resolveSoundName(fridayPostAthkarSoundId, adhanAudiosList),
                                onPick = { soundPickerTarget = FridaySoundTarget.POST_ATHKAR },
                                onPlay = { onPlaySoundPreview(fridayPostAthkarSoundId) },
                                testTagPrefix = "friday_post_athkar_sound"
                            )
                        }
                    }
                }
            }
        }

    }

    // Sound picker dialog
    soundPickerTarget?.let { target ->
        val currentId = when (target) {
            FridaySoundTarget.FIRST_ADHAN -> fridayFirstAdhanSoundId
            FridaySoundTarget.PRE_DUA -> fridayPreDuaSoundId
            FridaySoundTarget.SECOND_ADHAN -> fridaySecondAdhanSoundId
            FridaySoundTarget.IQAMA -> fridayIqamaSoundId
            FridaySoundTarget.POST_ATHKAR -> fridayPostAthkarSoundId
        }
        val dialogTitle = when (target) {
            FridaySoundTarget.FIRST_ADHAN -> "اختر صوت الأذان الأول للجمعة"
            FridaySoundTarget.PRE_DUA -> "اختر صوت دعاء قبل الأذان"
            FridaySoundTarget.SECOND_ADHAN -> "اختر صوت الأذان الثاني للجمعة"
            FridaySoundTarget.IQAMA -> "اختر صوت إقامة الجمعة"
            FridaySoundTarget.POST_ATHKAR -> "اختر صوت أذكار بعد صلاة الجمعة"
        }
        val soundChoices = remember(adhanAudiosList) {
            val builtIn = AlertSoundsCatalog.builtInAlertSounds.map { it.id to it.titleAr }
            val custom = adhanAudiosList.filter { it.id.startsWith("custom_snd_") }.map { it.id to it.nameAr }
            builtIn + custom + listOf("vibrate_only" to "اهتزاز لطيف فقط")
        }
        AlertDialog(
            onDismissRequest = { soundPickerTarget = null },
            title = { Text(dialogTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp) },
            text = {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(soundChoices) { (id, title) ->
                        val isSelected = id == currentId
                        Surface(
                            onClick = {
                                when (target) {
                                    FridaySoundTarget.FIRST_ADHAN -> onUpdateFridayFirstSound(id)
                                    FridaySoundTarget.PRE_DUA -> onUpdateFridayPreDua(fridayPreDuaEnabled, fridayPreDuaMinutesBefore, fridayPreDuaText, id)
                                    FridaySoundTarget.SECOND_ADHAN -> onUpdateFridaySecondSound(id)
                                    FridaySoundTarget.IQAMA -> onUpdateFridayIqama(fridayIqamaEnabled, fridayIqamaMinutesAfter, fridayIqamaText, id)
                                    FridaySoundTarget.POST_ATHKAR -> onUpdateFridayPostAthkar(fridayPostAthkarEnabled, fridayPostAthkarDelayMinutes, fridayPostAthkarText, fridayPostAthkarSoundEnabled, id)
                                }
                                soundPickerTarget = null
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) EmeraldLight.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            border = BorderStroke(1.dp, if (isSelected) EmeraldLight else Color.Transparent),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(title, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                if (isSelected) {
                                    Icon(Icons.Filled.Check, contentDescription = null, tint = EmeraldLight, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { soundPickerTarget = null }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("إغلاق")
                }
            }
        )
    }

    // Editable text dialog
    textEditTarget?.let { target ->
        val initialText = when (target) {
            FridayTextTarget.PRE_DUA -> fridayPreDuaText
            FridayTextTarget.IQAMA -> fridayIqamaText
            FridayTextTarget.POST_ATHKAR -> fridayPostAthkarText
        }
        val title = when (target) {
            FridayTextTarget.PRE_DUA -> "تعديل دعاء قبل الأذان"
            FridayTextTarget.IQAMA -> "تعديل نص إقامة الجمعة"
            FridayTextTarget.POST_ATHKAR -> "تعديل أذكار ما بعد صلاة الجمعة"
        }
        var draft by remember(target, initialText) { mutableStateOf(initialText) }
        AlertDialog(
            onDismissRequest = { textEditTarget = null },
            title = { Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp) },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.fillMaxWidth().testTag("friday_edit_text_field"),
                    minLines = 3,
                    maxLines = 6,
                    label = { Text("النص الظاهر في التنبيه") }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        when (target) {
                            FridayTextTarget.PRE_DUA -> onUpdateFridayPreDua(fridayPreDuaEnabled, fridayPreDuaMinutesBefore, draft.trim(), fridayPreDuaSoundId)
                            FridayTextTarget.IQAMA -> onUpdateFridayIqama(fridayIqamaEnabled, fridayIqamaMinutesAfter, draft.trim(), fridayIqamaSoundId)
                            FridayTextTarget.POST_ATHKAR -> onUpdateFridayPostAthkar(fridayPostAthkarEnabled, fridayPostAthkarDelayMinutes, draft.trim(), fridayPostAthkarSoundEnabled, fridayPostAthkarSoundId)
                        }
                        textEditTarget = null
                    },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("friday_edit_text_save_btn")
                ) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { textEditTarget = null }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
private fun FridayChoiceChip(
    label: String,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) activeColor else MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FridayMinuteChipRow(
    options: List<Pair<Int, String>>,
    selectedValue: Int,
    digitType: String,
    activeColor: Color,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEach { (mins, rawLabel) ->
            val selected = mins == selectedValue
            Surface(
                onClick = { onSelect(mins) },
                shape = RoundedCornerShape(10.dp),
                color = if (selected) activeColor else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.minimumInteractiveComponentSize().heightIn(min = 48.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                    Text(
                        text = DigitFormatter.format(rawLabel, digitType),
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun FridayMinuteStepper(
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    testTagPrefix: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilledTonalIconButton(
            onClick = onDecrement,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("${testTagPrefix}_minus_btn")
        ) {
            Icon(Icons.Filled.Remove, contentDescription = "إنقاص دقيقة")
        }
        Text(
            text = valueText,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        FilledTonalIconButton(
            onClick = onIncrement,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("${testTagPrefix}_plus_btn")
        ) {
            Icon(Icons.Filled.Add, contentDescription = "زيادة دقيقة")
        }
    }
}

@Composable
private fun FridayEditableTextRow(
    label: String,
    text: String,
    onEdit: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurface)
            }
            TextButton(onClick = onEdit, modifier = Modifier.heightIn(min = 48.dp).testTag(testTag)) {
                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("تعديل", fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun FridaySoundRow(
    soundName: String,
    onPick: () -> Unit,
    onPlay: () -> Unit,
    testTagPrefix: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            onClick = onPick,
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("${testTagPrefix}_pick_btn")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Filled.MusicNote, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                Text(
                    text = soundName,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        FilledTonalIconButton(
            onClick = onPlay,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("${testTagPrefix}_play_btn")
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = "معاينة الصوت", tint = EmeraldLight)
        }
    }
}
