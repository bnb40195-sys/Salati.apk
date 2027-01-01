package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppPreferences
import com.example.data.services.ReminderAlarmScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
class FridayAndSalawatScheduleTest {

    private fun fridayDhuhrMillis(hour: Int = 12, minute: Int = 30): Pair<Long, TimeZone> {
        val zone = TimeZone.getTimeZone("GMT+03:00")
        val cal = Calendar.getInstance(zone).apply {
            set(2027, Calendar.JANUARY, 1, hour, minute, 0) // 2027-01-01 is Friday
            set(Calendar.MILLISECOND, 0)
        }
        assertEquals(Calendar.FRIDAY, cal.get(Calendar.DAY_OF_WEEK))
        return cal.timeInMillis to zone
    }

    @Test
    fun fridayFlow_exactFirstTime_preDuaBeforeFirst_secondAfterFirst_iqamaAfterSecond_salawatNotAutomatic() {
        val (dhuhrMillis, zone) = fridayDhuhrMillis(hour = 12, minute = 30)
        val result = ReminderAlarmScheduler.computeFridayScheduleTimes(
            dhuhrMillisOnFriday = dhuhrMillis,
            cityZone = zone,
            fridayFirstEnabled = true,
            fridayFirstTimeMode = "exact_time",
            fridayFirstMinutesBefore = 20,
            fridayFirstExactTime = "12:00",
            fridaySecondEnabled = true,
            fridaySecondMinutesAfterFirst = 5,
            preAdhanDuaEnabled = true,
            preAdhanDuaMinutesBefore = 10,
            iqamaEnabled = true,
            iqamaMinutesAfter = 10,
            fridaySalawatEnabled = false,
            fridaySalawatMode = "after_first",
            fridaySalawatMinutesAfterFirst = 5,
            fridaySalawatExactTime = "12:10"
        )

        fun hhmm(millis: Long): String {
            val c = Calendar.getInstance(zone).apply { timeInMillis = millis }
            return String.format("%02d:%02d", c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE))
        }

        assertNotNull(result.preAdhanDuaMillis)
        assertNotNull(result.firstAdhanMillis)
        assertNotNull(result.secondAdhanMillis)
        assertNotNull(result.iqamaMillis)
        assertNull("Friday Salawat must NOT run automatically when disabled", result.salawatMillis)

        assertEquals("11:50", hhmm(result.preAdhanDuaMillis!!))
        assertEquals("12:00", hhmm(result.firstAdhanMillis!!))
        assertEquals("12:05", hhmm(result.secondAdhanMillis!!))
        assertEquals("12:15", hhmm(result.iqamaMillis!!))
    }

    @Test
    fun fridayFlow_legacyBeforeDhuhrFallsBackToAfterDhuhr_andSalawatAlwaysRemoved() {
        val (dhuhrMillis, zone) = fridayDhuhrMillis(hour = 12, minute = 20)
        val result = ReminderAlarmScheduler.computeFridayScheduleTimes(
            dhuhrMillisOnFriday = dhuhrMillis,
            cityZone = zone,
            fridayFirstEnabled = true,
            fridayFirstTimeMode = "before_dhuhr",
            fridayFirstMinutesBefore = 20,
            fridayFirstMinutesAfterDhuhr = 10,
            fridayFirstExactTime = "11:00",
            fridaySecondEnabled = true,
            fridaySecondMinutesAfterFirst = 10,
            preAdhanDuaEnabled = true,
            preAdhanDuaMinutesBefore = 10,
            iqamaEnabled = true,
            iqamaMinutesAfter = 15,
            fridaySalawatEnabled = true,
            fridaySalawatMode = "exact_time",
            fridaySalawatMinutesAfterFirst = 5,
            fridaySalawatExactTime = "12:07"
        )

        fun hhmm(millis: Long): String {
            val c = Calendar.getInstance(zone).apply { timeInMillis = millis }
            return String.format("%02d:%02d", c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE))
        }

        assertEquals("12:20", hhmm(result.preAdhanDuaMillis!!))
        assertEquals("12:30", hhmm(result.firstAdhanMillis!!))
        assertNull("Friday Salawat must always be null (removed from Friday section)", result.salawatMillis)
        assertEquals("12:40", hhmm(result.secondAdhanMillis!!))
        assertEquals("12:55", hhmm(result.iqamaMillis!!))
    }

    @Test
    fun appPreferences_persistsFridayAndEnforcesIntervalSalawatAndNoBeforeDhuhr() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val prefs = AppPreferences(context)

        assertFalse("Friday Salawat should default to disabled (non-automatic)", prefs.fridaySalawatEnabled.value)

        prefs.setFridayFirstTimeConfig("before_dhuhr", "12:05", minutesAfterDhuhr = 8)
        assertEquals("Legacy before_dhuhr must coerce to after_dhuhr", "after_dhuhr", prefs.fridayFirstTimeMode.value)
        assertEquals(8, prefs.fridayFirstAdhanMinutesAfterDhuhr.value)

        prefs.setFridayFirstTimeConfig("exact_time", "12:05")
        prefs.setFridayMinutes(firstMinBefore = 25, secondMin = 5)
        prefs.setFridaySalawatSettings(enabled = true, mode = "exact_time", minutesAfterFirst = 7, exactTime = "12:08")
        prefs.setSalawatSettings(enabled = true, mode = "time", intervalMinutes = 15)
        prefs.setSalawatTime("14:30")

        val reloaded = AppPreferences(context)
        assertEquals("exact_time", reloaded.fridayFirstTimeMode.value)
        assertEquals("12:05", reloaded.fridayFirstAdhanTime.value)
        assertEquals(25, reloaded.fridayFirstAdhanMinutesBefore.value)
        assertEquals(5, reloaded.fridaySecondAdhanMinutes.value)
        assertEquals("interval", reloaded.salawatMode.value)
    }

    @Test
    fun postPrayerAthkar_schedulesExactlyOneAlarmPerPrayer() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val prefs = AppPreferences(context)
        prefs.setPostPrayerAthkarSettings(enabled = true, time = "05:00")
        prefs.setFridaySettings(first = true, second = true, soundOnly = false)
        prefs.setFridayPostAthkarSettings(enabled = true, delayMinutes = 10)
        val alarmManager = context.getSystemService(android.content.Context.ALARM_SERVICE) as android.app.AlarmManager
        val shadowAlarmManager = org.robolectric.Shadows.shadowOf(alarmManager)
        shadowAlarmManager.scheduledAlarms.clear()

        ReminderAlarmScheduler.rescheduleFromPreferences(context)

        val dailyPostPrayerAlarms = shadowAlarmManager.scheduledAlarms.filter { alarm ->
            val saved = org.robolectric.Shadows.shadowOf(alarm.operation).savedIntent
            val guardKey = saved?.getStringExtra(com.example.data.services.ReminderAlarmReceiver.EXTRA_GUARD_KEY).orEmpty()
            guardKey.startsWith("sched_post_prayer_athkar_")
        }
        val fridayPostPrayerAlarms = shadowAlarmManager.scheduledAlarms.filter { alarm ->
            val saved = org.robolectric.Shadows.shadowOf(alarm.operation).savedIntent
            val guardKey = saved?.getStringExtra(com.example.data.services.ReminderAlarmReceiver.EXTRA_GUARD_KEY).orEmpty()
            guardKey.startsWith("sched_friday_post_athkar_")
        }
        assertTrue(
            "Daily post-prayer athkar must fire ONCE per prayer (4 when next Dhuhr is Friday, 5 when next Dhuhr is Sat–Thu)",
            dailyPostPrayerAlarms.size in 4..5
        )
        assertEquals("Exactly 1 Friday post-prayer athkar alarm should be scheduled", 1, fridayPostPrayerAlarms.size)
        (dailyPostPrayerAlarms + fridayPostPrayerAlarms).forEach { alarm ->
            val title = org.robolectric.Shadows.shadowOf(alarm.operation).savedIntent
                ?.getStringExtra(com.example.data.services.ReminderAlarmReceiver.EXTRA_TITLE).orEmpty()
            assertFalse("Should not contain gradual step counter (1/4)", title.contains("(1/4)"))
            assertFalse("Should not contain gradual label", title.contains("تدريجي"))
        }
    }

    @Test
    fun fridayFlow_afterDhuhrMode_computesDedicatedPreDuaSecondIqamaAndPostAthkar() {
        val (dhuhrMillis, zone) = fridayDhuhrMillis(hour = 12, minute = 20)
        val result = ReminderAlarmScheduler.computeFridayScheduleTimes(
            dhuhrMillisOnFriday = dhuhrMillis,
            cityZone = zone,
            fridayFirstEnabled = true,
            fridayFirstTimeMode = "after_dhuhr",
            fridayFirstMinutesBefore = 20,
            fridayFirstMinutesAfterDhuhr = 10,
            fridayFirstExactTime = "11:00",
            fridaySecondEnabled = true,
            fridaySecondMinutesAfterFirst = 5,
            preAdhanDuaEnabled = true,
            preAdhanDuaMinutesBefore = 10,
            iqamaEnabled = true,
            iqamaMinutesAfter = 10,
            postAthkarEnabled = true,
            postAthkarDelayMinutes = 15,
            fridaySalawatEnabled = false,
            fridaySalawatMode = "after_first",
            fridaySalawatMinutesAfterFirst = 5,
            fridaySalawatExactTime = "12:10"
        )

        fun hhmm(millis: Long): String {
            val c = Calendar.getInstance(zone).apply { timeInMillis = millis }
            return String.format("%02d:%02d", c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE))
        }

        assertEquals("12:20", hhmm(result.preAdhanDuaMillis!!))
        assertEquals("12:30", hhmm(result.firstAdhanMillis!!))
        assertEquals("12:35", hhmm(result.secondAdhanMillis!!))
        assertEquals("12:45", hhmm(result.iqamaMillis!!))
        assertEquals("12:50", hhmm(result.postAthkarMillis!!))
        assertNull("Friday Salawat must stay OFF unless explicitly enabled", result.salawatMillis)
    }

    @Test
    fun appPreferences_persistsDedicatedFridayRemindersAndAfterDhuhr() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val prefs = AppPreferences(context)

        prefs.setFridayFirstTimeConfig("after_dhuhr", "12:00", minutesAfterDhuhr = 15)
        prefs.setFridayPreDuaSettings(enabled = true, minutesBefore = 12, text = "دعاء الجمعة الأول", soundId = "raw_adhan_fajr_afasy")
        prefs.setFridayIqamaSettings(enabled = true, minutesAfter = 8, text = "أقيموا صفوفكم", soundId = "raw_adhan_fajr_khashi")
        prefs.setFridayPostAthkarSettings(
            enabled = true,
            delayMinutes = 18,
            text = "أذكار الجمعة الخاصة",
            soundEnabled = true,
            soundId = "raw_athkar_after_prayer_alafasy"
        )

        val reloaded = AppPreferences(context)
        assertEquals("after_dhuhr", reloaded.fridayFirstTimeMode.value)
        assertEquals(15, reloaded.fridayFirstAdhanMinutesAfterDhuhr.value)
        assertTrue(reloaded.fridayPreDuaEnabled.value)
        assertEquals(12, reloaded.fridayPreDuaMinutesBefore.value)
        assertEquals("دعاء الجمعة الأول", reloaded.fridayPreDuaText.value)
        assertTrue(reloaded.fridayIqamaEnabled.value)
        assertEquals(8, reloaded.fridayIqamaMinutesAfter.value)
        assertEquals("أقيموا صفوفكم", reloaded.fridayIqamaText.value)
        assertTrue(reloaded.fridayPostAthkarEnabled.value)
        assertEquals(18, reloaded.fridayPostAthkarDelayMinutes.value)
        assertEquals("أذكار الجمعة الخاصة", reloaded.fridayPostAthkarText.value)
        assertTrue(reloaded.fridayPostAthkarSoundEnabled.value)
    }

    @Test
    fun fridayRemindersActive_suppressesAllFourDhuhrAlarmsOnFridayOnly() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val prefs = AppPreferences(context)
        val zone = TimeZone.getTimeZone("GMT+03:00")
        val nowMillis = System.currentTimeMillis()
        val cal = Calendar.getInstance(zone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 20)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            while (get(Calendar.DAY_OF_WEEK) != Calendar.FRIDAY || timeInMillis <= nowMillis + 2 * 3_600_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        assertEquals(Calendar.FRIDAY, cal.get(Calendar.DAY_OF_WEEK))
        val dhuhrMillis = cal.timeInMillis
        val city = com.example.data.models.CityLocation("مكة", "Makkah", "السعودية", "KSA", 21.4225, 39.8262, 3.0)
        val prayerTimes = com.example.data.models.DayPrayerTimes(
            fajr = dhuhrMillis - 7 * 3_600_000L,
            sunrise = dhuhrMillis - 5 * 3_600_000L,
            dhuhr = dhuhrMillis,
            asr = dhuhrMillis + 3 * 3_600_000L,
            maghrib = dhuhrMillis + 6 * 3_600_000L,
            isha = dhuhrMillis + 7 * 3_600_000L + 30 * 60_000L,
            date = java.util.Date(dhuhrMillis),
            cityName = city.nameAr,
            countryName = city.countryAr
        )
        prefs.setCity(city)
        prefs.setFridaySettings(first = true, second = true, soundOnly = false)
        prefs.setFridayFirstTimeConfig("after_dhuhr", "12:20", minutesAfterDhuhr = 10)
        prefs.setFridayPreDuaSettings(enabled = true, minutesBefore = 10)
        prefs.setFridayIqamaSettings(enabled = true, minutesAfter = 10)
        prefs.setFridayPostAthkarSettings(enabled = true, delayMinutes = 15)
        prefs.setPostPrayerAthkarSettings(enabled = true, time = "05:00")

        val alarmManager = context.getSystemService(android.content.Context.ALARM_SERVICE) as android.app.AlarmManager
        val shadowAlarmManager = org.robolectric.Shadows.shadowOf(alarmManager)
        shadowAlarmManager.scheduledAlarms.clear()

        ReminderAlarmScheduler.scheduleAllUpcomingAlarms(
            context = context,
            city = city,
            prayerTimes = prayerTimes,
            digitType = "western",
            timeFormat = "24h",
            preAdhanEnabled = true,
            preAdhanMins = 10,
            prePrayerDuaCustomText = "دعاء الظهر",
            atAdhanEnabled = true,
            adhanFullScreenMode = false,
            iqamaEnabled = true,
            iqamaMinsAfter = 10,
            postPrayerAthkarEnabled = true,
            postPrayerDelayMins = 10,
            postPrayerCustomText = "أذكار الظهر",
            morningAthkarEnabled = false,
            morningAthkarTime = "06:00",
            morningAthkarText = "",
            eveningAthkarEnabled = false,
            eveningAthkarTime = "18:00",
            eveningAthkarText = "",
            wakeupAthkarEnabled = false,
            wakeupAthkarTime = "05:00",
            wakeupAthkarText = "",
            sleepAthkarEnabled = false,
            sleepAthkarTime = "22:00",
            sleepAthkarText = "",
            dailyAyahEnabled = false,
            dailyAyahTime = "08:00",
            dailyHadithEnabled = false,
            dailyHadithTime = "10:00",
            dailyQuoteEnabled = false,
            dailyQuoteTime = "14:00",
            dailyWisdomEnabled = false,
            dailyWisdomTime = "20:00",
            fridayFirstAdhanEnabled = true,
            fridayFirstTimeMode = "after_dhuhr",
            fridayFirstAdhanMinutesAfterDhuhr = 10,
            fridaySecondAdhanEnabled = true,
            fridaySecondAdhanMinutes = 5,
            fridayPreDuaEnabled = true,
            fridayPreDuaMinutesBefore = 10,
            fridayIqamaEnabled = true,
            fridayIqamaMinutesAfter = 10,
            fridayPostAthkarEnabled = true,
            fridayPostAthkarDelayMinutes = 15
        )

        val guardKeys = shadowAlarmManager.scheduledAlarms.map { alarm ->
            org.robolectric.Shadows.shadowOf(alarm.operation).savedIntent
                ?.getStringExtra(com.example.data.services.ReminderAlarmReceiver.EXTRA_GUARD_KEY).orEmpty()
        }

        // All 4 Dhuhr reminders must be suppressed on Friday (2027-01-01)
        assertFalse("Dhuhr pre-adhan must be suppressed on Friday", guardKeys.any { it.startsWith("sched_adhan_rem_DHUHR_") })
        assertFalse("Dhuhr at-adhan must be suppressed on Friday", guardKeys.any { it.startsWith("sched_at_adhan_DHUHR_") })
        assertFalse("Dhuhr iqama must be suppressed on Friday", guardKeys.any { it.startsWith("sched_iqama_DHUHR_") })
        assertFalse("Dhuhr post-prayer athkar must be suppressed on Friday", guardKeys.any { it.startsWith("sched_post_prayer_athkar_DHUHR_") })

        // Dedicated Friday reminders must be scheduled
        assertTrue("Friday pre-dua must be scheduled", guardKeys.any { it.startsWith("sched_friday_pre_dua_") })
        assertTrue("Friday first adhan must be scheduled", guardKeys.any { it.startsWith("sched_friday_first_") })
        assertTrue("Friday second adhan must be scheduled", guardKeys.any { it.startsWith("sched_friday_second_") })
        assertTrue("Friday iqama must be scheduled", guardKeys.any { it.startsWith("sched_friday_iqama_") })
        assertTrue("Friday post-prayer athkar must be scheduled", guardKeys.any { it.startsWith("sched_friday_post_athkar_") })
    }

    @Test
    fun salawatInterval_clampsMinimumAndPreventsEveryMinuteTrigger() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val prefs = AppPreferences(context)

        prefs.setSalawatInterval(1)
        assertEquals("Minimum interval must be 5 minutes, not 1 minute", 5, prefs.salawatIntervalMinutes.value)

        prefs.setSalawatInterval(10)
        val startMs = 1_700_000_000_000L
        com.example.data.services.SalawatReminderManager.markSalawatTriggered(context, startMs)

        assertFalse(
            "Must NOT fire again after 1 minute when 10 minutes is selected",
            com.example.data.services.SalawatReminderManager.canFireIntervalSalawat(context, 10, startMs + 60_000L)
        )
        assertFalse(
            "Must NOT fire again after 5 minutes when 10 minutes is selected",
            com.example.data.services.SalawatReminderManager.canFireIntervalSalawat(context, 10, startMs + 5 * 60_000L)
        )
        assertTrue(
            "Must fire once the selected 10 minutes have elapsed",
            com.example.data.services.SalawatReminderManager.canFireIntervalSalawat(context, 10, startMs + 10 * 60_000L)
        )
    }

    @Test
    fun resolveDisplayDhuhrOrFriday_replacesDhuhrSlotOnFridayOnly() {
        val (friDhuhr, zone) = fridayDhuhrMillis(hour = 12, minute = 20)
        val (isFri, friDisplayMillis) = ReminderAlarmScheduler.resolveDisplayDhuhrOrFriday(
            dhuhrMillis = friDhuhr,
            cityZone = zone,
            fridayFirstEnabled = true,
            fridayFirstTimeMode = "after_dhuhr",
            fridayFirstMinutesAfterDhuhr = 15,
            fridayFirstExactTime = "12:00"
        )
        assertTrue("Friday Dhuhr slot should be flagged as Friday", isFri)
        assertEquals(friDhuhr + 15 * 60_000L, friDisplayMillis)

        val (isFriExact, friExactMillis) = ReminderAlarmScheduler.resolveDisplayDhuhrOrFriday(
            dhuhrMillis = friDhuhr,
            cityZone = zone,
            fridayFirstEnabled = true,
            fridayFirstTimeMode = "exact_time",
            fridayFirstMinutesAfterDhuhr = 15,
            fridayFirstExactTime = "11:55"
        )
        assertTrue(isFriExact)
        val c = Calendar.getInstance(zone).apply { timeInMillis = friExactMillis }
        assertEquals(11, c.get(Calendar.HOUR_OF_DAY))
        assertEquals(55, c.get(Calendar.MINUTE))

        // Saturday through Thursday must keep regular Dhuhr unchanged
        for (dayOffset in 1..6) {
            val otherDayMillis = friDhuhr + dayOffset * 24 * 3_600_000L
            val (isOtherFri, otherDisplayMillis) = ReminderAlarmScheduler.resolveDisplayDhuhrOrFriday(
                dhuhrMillis = otherDayMillis,
                cityZone = zone,
                fridayFirstEnabled = true,
                fridayFirstTimeMode = "after_dhuhr",
                fridayFirstMinutesAfterDhuhr = 15,
                fridayFirstExactTime = "11:55"
            )
            assertFalse("Day offset $dayOffset should not be Friday", isOtherFri)
            assertEquals(otherDayMillis, otherDisplayMillis)
        }
    }

    @Test
    fun dhuhrPreDuaAndIqama_areSuppressedOnFridayEvenWhenFridayRemindersAreDisabled() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val zone = TimeZone.getTimeZone("GMT+03:00")
        val nowMillis = System.currentTimeMillis()
        val cal = Calendar.getInstance(zone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 20)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            while (get(Calendar.DAY_OF_WEEK) != Calendar.FRIDAY || timeInMillis <= nowMillis + 2 * 3_600_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        val dhuhrMillis = cal.timeInMillis
        val city = com.example.data.models.CityLocation("مكة", "Makkah", "السعودية", "KSA", 21.4225, 39.8262, 3.0)
        val prayerTimes = com.example.data.models.DayPrayerTimes(
            fajr = dhuhrMillis - 7 * 3_600_000L,
            sunrise = dhuhrMillis - 5 * 3_600_000L,
            dhuhr = dhuhrMillis,
            asr = dhuhrMillis + 3 * 3_600_000L,
            maghrib = dhuhrMillis + 6 * 3_600_000L,
            isha = dhuhrMillis + 7 * 3_600_000L + 30 * 60_000L,
            date = java.util.Date(dhuhrMillis),
            cityName = city.nameAr,
            countryName = city.countryAr
        )

        val alarmManager = context.getSystemService(android.content.Context.ALARM_SERVICE) as android.app.AlarmManager
        val shadowAlarmManager = org.robolectric.Shadows.shadowOf(alarmManager)
        shadowAlarmManager.scheduledAlarms.clear()

        ReminderAlarmScheduler.scheduleAllUpcomingAlarms(
            context = context,
            city = city,
            prayerTimes = prayerTimes,
            digitType = "western",
            timeFormat = "24h",
            preAdhanEnabled = true,
            preAdhanMins = 10,
            prePrayerDuaCustomText = "دعاء الظهر",
            atAdhanEnabled = true,
            adhanFullScreenMode = false,
            iqamaEnabled = true,
            iqamaMinsAfter = 10,
            postPrayerAthkarEnabled = true,
            postPrayerDelayMins = 10,
            postPrayerCustomText = "أذكار الظهر",
            morningAthkarEnabled = false,
            morningAthkarTime = "06:00",
            morningAthkarText = "",
            eveningAthkarEnabled = false,
            eveningAthkarTime = "18:00",
            eveningAthkarText = "",
            wakeupAthkarEnabled = false,
            wakeupAthkarTime = "05:00",
            wakeupAthkarText = "",
            sleepAthkarEnabled = false,
            sleepAthkarTime = "22:00",
            sleepAthkarText = "",
            dailyAyahEnabled = false,
            dailyAyahTime = "08:00",
            dailyHadithEnabled = false,
            dailyHadithTime = "10:00",
            dailyQuoteEnabled = false,
            dailyQuoteTime = "14:00",
            dailyWisdomEnabled = false,
            dailyWisdomTime = "20:00",
            fridayFirstAdhanEnabled = false,
            fridaySecondAdhanEnabled = false,
            fridayPreDuaEnabled = false,
            fridayIqamaEnabled = false,
            fridayPostAthkarEnabled = false
        )

        val guardKeys = shadowAlarmManager.scheduledAlarms.map { alarm ->
            org.robolectric.Shadows.shadowOf(alarm.operation).savedIntent
                ?.getStringExtra(com.example.data.services.ReminderAlarmReceiver.EXTRA_GUARD_KEY).orEmpty()
        }

        assertFalse("Dhuhr pre-Adhan dua MUST be suppressed on Friday even when Friday reminders are OFF", guardKeys.any { it.startsWith("sched_adhan_rem_DHUHR_") })
        assertFalse("Dhuhr Iqama MUST be suppressed on Friday even when Friday reminders are OFF", guardKeys.any { it.startsWith("sched_iqama_DHUHR_") })
        assertFalse("Friday Salawat MUST never be scheduled", guardKeys.any { it.startsWith("sched_friday_salawat_") })
    }
}
