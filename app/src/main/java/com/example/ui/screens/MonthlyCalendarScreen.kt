package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MoonPhaseInfo
import com.example.data.models.CityLocation
import com.example.data.models.DayPrayerTimes
import com.example.data.models.HijriEvent
import com.example.data.services.CalculationMethod
import com.example.data.services.DigitFormatter
import com.example.data.services.MoonPhaseCalculator
import com.example.data.services.PrayerTimeCalculator
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent
import java.text.SimpleDateFormat
import java.util.*

private data class CalendarDayCell(
    val dayOfMonth: Int,
    val date: Date,
    val hijriDay: Int,
    val hijriMonthName: String,
    val hijriYear: Int,
    val isToday: Boolean,
    val isCurrentMonth: Boolean,
    val isFriday: Boolean,
    val isWhiteDay: Boolean,
    val dayPrayerTimes: DayPrayerTimes?
)

@Composable
fun MonthlyCalendarScreen(
    selectedCity: CityLocation,
    monthPrayerTimes: List<DayPrayerTimes>,
    hijriEvents: List<HijriEvent>,
    digitType: String = "western",
    calcMethod: CalculationMethod = PrayerTimeCalculator.detectMethodForLocation(selectedCity),
    hijriCalendarType: String = "auto",
    hijriAdjustmentDays: Int = 0,
    fridayFirstAdhanEnabled: Boolean = true,
    fridayFirstTimeMode: String = "after_dhuhr",
    fridayFirstMinutesAfterDhuhr: Int = 0,
    fridayFirstAdhanTime: String = "12:00",
    onBack: () -> Unit,
    onOpenDrawer: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val moonPhase = remember { MoonPhaseCalculator.calculateMoonPhase(Date()) }
    var selectedTab by remember { mutableStateOf(0) } // 0: التقويم الهجري والميلادي, 1: مواقيت الشهر, 2: أطوار القمر والمناسبات

    val cityZone = remember(selectedCity.timezoneOffsetHours) {
        TimeZone.getTimeZone(PrayerTimeCalculator.formatGmtZoneId(selectedCity.timezoneOffsetHours))
    }
    val timeFormatter = remember { SimpleDateFormat("hh:mm", Locale.getDefault()) }
    val dayFormatter = remember { SimpleDateFormat("d MMM", Locale("ar")) }
    val fullDateFormatter = remember { SimpleDateFormat("EEEE, d MMMM yyyy", Locale("ar")) }

    // Month Navigation State (Default: Current month October 2026)
    var currentCalendar by remember {
        mutableStateOf(Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
        })
    }

    val currentYear = currentCalendar.get(Calendar.YEAR)
    val currentMonth = currentCalendar.get(Calendar.MONTH) // 0-based

    val gregorianMonthName = remember(currentMonth) {
        val months = listOf(
            "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
            "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
        )
        months.getOrElse(currentMonth) { "أكتوبر" }
    }

    // Mid-month Hijri info for header
    val midMonthHijri = remember(currentCalendar, selectedCity, calcMethod, hijriCalendarType, hijriAdjustmentDays) {
        val testCal = currentCalendar.clone() as Calendar
        testCal.set(Calendar.DAY_OF_MONTH, 15)
        PrayerTimeCalculator.getHijriDateForCity(
            date = testCal.time,
            city = selectedCity,
            method = calcMethod,
            hijriCalendarType = hijriCalendarType,
            adjustmentDays = hijriAdjustmentDays
        )
    }

    // Selected Day in Calendar
    var selectedDayCell by remember {
        mutableStateOf<CalendarDayCell?>(null)
    }

    // Build the grid days for the month
    val daysInMonthList = remember(currentCalendar, monthPrayerTimes, selectedCity, calcMethod, hijriCalendarType, hijriAdjustmentDays) {
        val cal = currentCalendar.clone() as Calendar
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // 1 = Sunday, 7 = Saturday
        val maxDaysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        val todayCal = Calendar.getInstance()
        val isSameYearAndMonth = (todayCal.get(Calendar.YEAR) == cal.get(Calendar.YEAR)) &&
                (todayCal.get(Calendar.MONTH) == cal.get(Calendar.MONTH))
        val todayDay = if (isSameYearAndMonth) todayCal.get(Calendar.DAY_OF_MONTH) else -1

        val list = mutableListOf<CalendarDayCell>()

        // Leading empty/offset days (Sunday as start of week in Arabic calendar)
        val leadingBlanks = (firstDayOfWeek - Calendar.SUNDAY + 7) % 7
        for (i in 0 until leadingBlanks) {
            val prevCal = cal.clone() as Calendar
            prevCal.add(Calendar.DAY_OF_MONTH, -(leadingBlanks - i))
            val hDate = PrayerTimeCalculator.getHijriDateForCity(
                date = prevCal.time,
                city = selectedCity,
                method = calcMethod,
                hijriCalendarType = hijriCalendarType,
                adjustmentDays = hijriAdjustmentDays
            )
            list.add(
                CalendarDayCell(
                    dayOfMonth = prevCal.get(Calendar.DAY_OF_MONTH),
                    date = prevCal.time,
                    hijriDay = hDate.day,
                    hijriMonthName = hDate.monthNameAr,
                    hijriYear = hDate.year,
                    isToday = false,
                    isCurrentMonth = false,
                    isFriday = prevCal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY,
                    isWhiteDay = hDate.day in 13..15,
                    dayPrayerTimes = null
                )
            )
        }

        // Days of current month
        for (day in 1..maxDaysInMonth) {
            val dayCal = cal.clone() as Calendar
            dayCal.set(Calendar.DAY_OF_MONTH, day)
            val dDate = dayCal.time
            val hDate = PrayerTimeCalculator.getHijriDateForCity(
                date = dDate,
                city = selectedCity,
                method = calcMethod,
                hijriCalendarType = hijriCalendarType,
                adjustmentDays = hijriAdjustmentDays
            )
            val isToday = day == todayDay
            val isFriday = dayCal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
            val isWhiteDay = hDate.day in 13..15

            val matchedPrayerTimes = monthPrayerTimes.find { pt ->
                val ptCal = Calendar.getInstance().apply { time = pt.date }
                ptCal.get(Calendar.DAY_OF_MONTH) == day && ptCal.get(Calendar.MONTH) == currentMonth
            }

            list.add(
                CalendarDayCell(
                    dayOfMonth = day,
                    date = dDate,
                    hijriDay = hDate.day,
                    hijriMonthName = hDate.monthNameAr,
                    hijriYear = hDate.year,
                    isToday = isToday,
                    isCurrentMonth = true,
                    isFriday = isFriday,
                    isWhiteDay = isWhiteDay,
                    dayPrayerTimes = matchedPrayerTimes
                )
            )
        }

        // Trailing next-month days so the final week row ALWAYS has 7 cells (never stretches)
        val remainder = list.size % 7
        if (remainder != 0) {
            val trailingCount = 7 - remainder
            val nextMonthCal = cal.clone() as Calendar
            nextMonthCal.add(Calendar.MONTH, 1)
            for (d in 1..trailingCount) {
                nextMonthCal.set(Calendar.DAY_OF_MONTH, d)
                val nDate = nextMonthCal.time
                val hDate = PrayerTimeCalculator.getHijriDateForCity(
                    date = nDate,
                    city = selectedCity,
                    method = calcMethod,
                    hijriCalendarType = hijriCalendarType,
                    adjustmentDays = hijriAdjustmentDays
                )
                list.add(
                    CalendarDayCell(
                        dayOfMonth = d,
                        date = nDate,
                        hijriDay = hDate.day,
                        hijriMonthName = hDate.monthNameAr,
                        hijriYear = hDate.year,
                        isToday = false,
                        isCurrentMonth = false,
                        isFriday = nextMonthCal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY,
                        isWhiteDay = hDate.day in 13..15,
                        dayPrayerTimes = null
                    )
                )
            }
        }

        list
    }

    // Automatically select today or day 25
    LaunchedEffect(daysInMonthList) {
        if (selectedDayCell == null) {
            selectedDayCell = daysInMonthList.find { it.isToday && it.isCurrentMonth }
                ?: daysInMonthList.find { it.dayOfMonth == 25 && it.isCurrentMonth }
                ?: daysInMonthList.firstOrNull { it.isCurrentMonth }
        }
    }

    Column(
        modifier = modifier
            .testTag("monthly_calendar_screen")
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onOpenDrawer, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Filled.Menu, contentDescription = "القائمة", tint = GoldAccent)
                    }
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "الرجوع")
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "التقويم الهجري والميلادي",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                        val syncLabel = if (hijriCalendarType == "auto") "تلقائي" else "تعديل ($hijriAdjustmentDays)"
                        Text(
                            text = "${selectedCity.nameAr} • ${calcMethod.titleAr} • $syncLabel",
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    contentColor = GoldAccent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(
                                "التقويم",
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.5.sp,
                                maxLines = 1
                            )
                        },
                        icon = { Icon(Icons.Filled.DateRange, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(
                                "مواقيت الشهر",
                                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.5.sp,
                                maxLines = 1
                            )
                        },
                        icon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = {
                            Text(
                                "القمر والمناسبات",
                                fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        },
                        icon = { Icon(Icons.Filled.NightsStay, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
            }
        }

        // TAB 0: التقويم الهجري والميلادي التفاعلي
        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 72.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Compact Month Navigation Bar
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    val newCal = currentCalendar.clone() as Calendar
                                    newCal.add(Calendar.MONTH, -1)
                                    currentCalendar = newCal
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.ChevronRight, contentDescription = "الشهر السابق", tint = GoldAccent)
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = DigitFormatter.format("$gregorianMonthName $currentYear م", digitType),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = DigitFormatter.format("${midMonthHijri.monthNameAr} ${midMonthHijri.year} هـ", digitType),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = GoldAccent
                                )
                            }

                            IconButton(
                                onClick = {
                                    val newCal = currentCalendar.clone() as Calendar
                                    newCal.add(Calendar.MONTH, 1)
                                    currentCalendar = newCal
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.ChevronLeft, contentDescription = "الشهر التالي", tint = GoldAccent)
                            }
                        }
                    }
                }

                // Compact Calendar Card (Weekdays + Clean 7-column Grid without blue/yellow boxes)
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            val weekDays = listOf("أحد", "إثنين", "ثلاثاء", "أربعاء", "خميس", "جمعة", "سبت")
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 4.dp),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                weekDays.forEach { day ->
                                    Text(
                                        text = day,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            HorizontalDivider(
                                thickness = 0.6.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                modifier = Modifier.padding(bottom = 4.dp)
                            )

                            // Guaranteed 7-column rows — compact height, no blue/yellow boxes
                            val chunkedDays = daysInMonthList.chunked(7)
                            chunkedDays.forEach { week ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    week.forEach { cell ->
                                        val isSelected = selectedDayCell?.date == cell.date
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                                .padding(2.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    when {
                                                        isSelected -> MaterialTheme.colorScheme.primary
                                                        else -> Color.Transparent
                                                    }
                                                )
                                                .then(
                                                    if (cell.isToday && !isSelected) Modifier.border(
                                                        1.2.dp,
                                                        EmeraldLight,
                                                        RoundedCornerShape(8.dp)
                                                    )
                                                    else Modifier
                                                )
                                                .clickable { selectedDayCell = cell },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                // Gregorian day
                                                Text(
                                                    text = DigitFormatter.format(cell.dayOfMonth, digitType),
                                                    fontSize = 12.5.sp,
                                                    lineHeight = 14.sp,
                                                    fontWeight = if (cell.isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = when {
                                                        isSelected -> MaterialTheme.colorScheme.onPrimary
                                                        !cell.isCurrentMonth -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)
                                                        cell.isToday -> EmeraldLight
                                                        else -> MaterialTheme.colorScheme.onSurface
                                                    }
                                                )
                                                // Hijri day
                                                Text(
                                                    text = DigitFormatter.format(cell.hijriDay, digitType),
                                                    fontSize = 9.sp,
                                                    lineHeight = 11.sp,
                                                    fontWeight = FontWeight.Normal,
                                                    color = when {
                                                        isSelected -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                                        !cell.isCurrentMonth -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                                                        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Compact Selected Day Details Card
                selectedDayCell?.let { cell ->
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                            border = BorderStroke(0.8.dp, EmeraldLight.copy(alpha = 0.35f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = DigitFormatter.format(fullDateFormatter.format(cell.date), digitType),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        val hijriPrefix = if (cell.isToday) "اليوم " else ""
                                        Text(
                                            text = DigitFormatter.format("$hijriPrefix${cell.hijriDay} ${cell.hijriMonthName} ${cell.hijriYear} هـ", digitType),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = EmeraldLight
                                        )
                                    }

                                    if (cell.isToday) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = EmeraldLight
                                        ) {
                                            Text(
                                                text = "اليوم",
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    } else if (cell.isWhiteDay) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(0.8.dp, EmeraldLight.copy(alpha = 0.45f))
                                        ) {
                                            Text(
                                                text = "الأيام البيض",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = EmeraldLight,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Prayer Times for this day
                                cell.dayPrayerTimes?.let { pt ->
                                    val (isFridaySlot, displayDhuhrMillis) = remember(
                                        pt.dhuhr,
                                        cityZone,
                                        fridayFirstAdhanEnabled,
                                        fridayFirstTimeMode,
                                        fridayFirstMinutesAfterDhuhr,
                                        fridayFirstAdhanTime
                                    ) {
                                        com.example.data.services.ReminderAlarmScheduler.resolveDisplayDhuhrOrFriday(
                                            dhuhrMillis = pt.dhuhr,
                                            cityZone = cityZone,
                                            fridayFirstEnabled = fridayFirstAdhanEnabled,
                                            fridayFirstTimeMode = fridayFirstTimeMode,
                                            fridayFirstMinutesAfterDhuhr = fridayFirstMinutesAfterDhuhr,
                                            fridayFirstExactTime = fridayFirstAdhanTime
                                        )
                                    }
                                    val dhuhrLabel = if (isFridaySlot) "جمعة" else "ظهر"
                                    Text(text = "مواقيت الصلاة لهذا اليوم:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        listOf(
                                            "فجر" to pt.fajr,
                                            "شروق" to pt.sunrise,
                                            dhuhrLabel to displayDhuhrMillis,
                                            "عصر" to pt.asr,
                                            "مغرب" to pt.maghrib,
                                            "عشاء" to pt.isha
                                        ).forEach { (name, time) ->
                                            val isFridayCol = isFridaySlot && name == "جمعة"
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = name,
                                                    fontSize = 10.sp,
                                                    fontWeight = if (isFridayCol) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isFridayCol) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = DigitFormatter.format(timeFormatter.format(Date(time)), digitType),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (name == "مغرب" || isFridayCol) GoldAccent else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // TAB 1: جدول مواقيت الصلاة للشهر
        if (selectedTab == 1) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                contentPadding = PaddingValues(top = 10.dp, bottom = 80.dp)
            ) {
                // Table Header Row
                item {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "اليوم", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1.2f), textAlign = TextAlign.Center)
                            Text(text = "فجر", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                            Text(text = "شروق", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                            Text(text = "ظهر", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                            Text(text = "عصر", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                            Text(text = "مغرب", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                            Text(text = "عشاء", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                        }
                    }
                }

                items(monthPrayerTimes) { pt ->
                    val (isFridaySlot, displayDhuhrMillis) = remember(
                        pt.dhuhr,
                        cityZone,
                        fridayFirstAdhanEnabled,
                        fridayFirstTimeMode,
                        fridayFirstMinutesAfterDhuhr,
                        fridayFirstAdhanTime
                    ) {
                        com.example.data.services.ReminderAlarmScheduler.resolveDisplayDhuhrOrFriday(
                            dhuhrMillis = pt.dhuhr,
                            cityZone = cityZone,
                            fridayFirstEnabled = fridayFirstAdhanEnabled,
                            fridayFirstTimeMode = fridayFirstTimeMode,
                            fridayFirstMinutesAfterDhuhr = fridayFirstMinutesAfterDhuhr,
                            fridayFirstExactTime = fridayFirstAdhanTime
                        )
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp, horizontal = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = DigitFormatter.format(dayFormatter.format(pt.date), digitType),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1.2f),
                                textAlign = TextAlign.Center
                            )
                            Text(text = DigitFormatter.format(timeFormatter.format(Date(pt.fajr)), digitType), fontSize = 10.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                            Text(text = DigitFormatter.format(timeFormatter.format(Date(pt.sunrise)), digitType), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (isFridaySlot) {
                                    Text(
                                        text = "جمعة",
                                        fontSize = 8.sp,
                                        lineHeight = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccent,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                Text(
                                    text = DigitFormatter.format(timeFormatter.format(Date(displayDhuhrMillis)), digitType),
                                    fontSize = 10.sp,
                                    fontWeight = if (isFridaySlot) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isFridaySlot) GoldAccent else MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Text(text = DigitFormatter.format(timeFormatter.format(Date(pt.asr)), digitType), fontSize = 10.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                            Text(text = DigitFormatter.format(timeFormatter.format(Date(pt.maghrib)), digitType), fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = GoldAccent, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                            Text(text = DigitFormatter.format(timeFormatter.format(Date(pt.isha)), digitType), fontSize = 10.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }

        // TAB 2: أطوار القمر والمناسبات الإسلامية
        if (selectedTab == 2) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp)
            ) {
                // Moon Phase Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "طور القمر ومنازل الهلال اليوم", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                            Spacer(modifier = Modifier.height(10.dp))

                            Text(text = moonPhase.iconEmoji, fontSize = 56.sp)
                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = moonPhase.phaseNameAr,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = "نسبة الإضاءة", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(text = DigitFormatter.format("${moonPhase.illuminationPercent}%", digitType), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EmeraldLight)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = "عمر القمر", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(text = DigitFormatter.format("${moonPhase.moonAgeDays} يوم", digitType), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                                }
                            }
                        }
                    }
                }

                // Islamic Occasions Header
                item {
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(text = "المناسبات الإسلامية الكبرى", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(8.dp))
                }

                items(hijriEvents) { event ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = event.titleAr, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text(text = event.descriptionAr, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = DigitFormatter.format("${event.hijriDay}/${event.hijriMonth}", digitType),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
