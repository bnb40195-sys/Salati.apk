package com.example

import android.app.AlarmManager
import android.app.Notification
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppPreferences
import com.example.data.models.PrayerType
import com.example.data.services.AdhanTextCatalog
import com.example.data.services.CalculationMethod
import com.example.data.services.PrayerNotificationManager
import com.example.data.services.PrayerTimeCalculator
import com.example.data.services.ReminderAlarmReceiver
import com.example.data.services.ReminderAlarmScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PrayerAccuracyAndWrittenAdhanRobolectricTest {

    private fun dateFor(year: Int, month: Int, day: Int, zoneId: String): java.util.Date {
        return Calendar.getInstance(TimeZone.getTimeZone(zoneId)).apply {
            clear()
            set(year, month - 1, day, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
    }

    private fun localHourMinute(epochMillis: Long, zoneId: String): Double {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(zoneId)).apply { timeInMillis = epochMillis }
        return cal.get(Calendar.HOUR_OF_DAY) + (cal.get(Calendar.MINUTE) / 60.0)
    }

    @Test
    fun makkahAndCairoAndHonolulu_produceAccurateLocalTimesAndStrictOrder() {
        // Makkah on 2026-03-20 (Vernal Equinox, GMT+03:00):
        // Dhuhr ~12:28, Fajr ~05:13, Sunrise ~06:28, Maghrib ~18:34, Isha = Maghrib + 90m (~20:04)
        val makkah = PrayerTimeCalculator.calculatePrayerTimes(
            latitude = 21.4225,
            longitude = 39.8262,
            date = dateFor(2026, 3, 20, "GMT+03:00"),
            method = CalculationMethod.UMM_AL_QURA,
            timeZoneId = "GMT+03:00"
        )
        assertTrue(makkah.fajr < makkah.sunrise && makkah.sunrise < makkah.dhuhr)
        assertTrue(makkah.dhuhr < makkah.asr && makkah.asr < makkah.maghrib && makkah.maghrib < makkah.isha)
        val makkahFajr = localHourMinute(makkah.fajr, "GMT+03:00")
        val makkahDhuhr = localHourMinute(makkah.dhuhr, "GMT+03:00")
        val makkahMaghrib = localHourMinute(makkah.maghrib, "GMT+03:00")
        val makkahIsha = localHourMinute(makkah.isha, "GMT+03:00")
        assertTrue("Makkah Fajr=$makkahFajr", makkahFajr in 5.0..5.45)
        assertTrue("Makkah Dhuhr=$makkahDhuhr", makkahDhuhr in 12.35..12.6)
        assertTrue("Makkah Maghrib=$makkahMaghrib", makkahMaghrib in 18.4..18.7)
        assertTrue("Makkah Isha=$makkahIsha", makkahIsha in 19.9..20.2)

        // Honolulu on 2026-06-21 (GMT-10:00) ensures negative offset never wraps to wrong calendar day
        val honolulu = PrayerTimeCalculator.calculatePrayerTimes(
            latitude = 21.3069,
            longitude = -157.8583,
            date = dateFor(2026, 6, 21, "GMT-10:00"),
            method = CalculationMethod.NORTH_AMERICA,
            timeZoneId = "GMT-10:00"
        )
        assertTrue(honolulu.fajr < honolulu.sunrise && honolulu.sunrise < honolulu.dhuhr)
        assertTrue(honolulu.dhuhr < honolulu.asr && honolulu.asr < honolulu.maghrib && honolulu.maghrib < honolulu.isha)
        val honDhuhr = localHourMinute(honolulu.dhuhr, "GMT-10:00")
        assertTrue("Honolulu Dhuhr=$honDhuhr", honDhuhr in 12.25..12.8)
    }

    @Test
    fun equinoxAndSolsticeDates_haveNoEquationOfTime24HourWrapBug() {
        val dates = listOf(
            Triple(2026, 3, 20),
            Triple(2026, 6, 21),
            Triple(2026, 9, 22),
            Triple(2026, 12, 25),
            Triple(2026, 12, 31)
        )
        dates.forEach { (y, m, d) ->
            val times = PrayerTimeCalculator.calculatePrayerTimes(
                latitude = 33.5731,
                longitude = -7.5898,
                date = dateFor(y, m, d, "GMT+01:00"),
                method = CalculationMethod.MAGHREB_ARAB,
                timeZoneId = "GMT+01:00"
            )
            val dhuhrHour = localHourMinute(times.dhuhr, "GMT+01:00")
            assertTrue("Casablanca Dhuhr on $y-$m-$d was $dhuhrHour", dhuhrHour in 13.0..14.0)
            assertTrue(times.fajr < times.sunrise && times.sunrise < times.dhuhr)
            assertTrue(times.dhuhr < times.asr && times.asr < times.maghrib && times.maghrib < times.isha)
        }
    }

    @Test
    fun highLatitudeSummer_usesAngleBasedNightFractionWithoutCollapse() {
        val oslo = PrayerTimeCalculator.calculatePrayerTimes(
            latitude = 59.9139,
            longitude = 10.7522,
            date = dateFor(2026, 6, 21, "GMT+02:00"),
            method = CalculationMethod.MUSLIM_WORLD_LEAGUE,
            timeZoneId = "GMT+02:00"
        )
        assertTrue(oslo.fajr < oslo.sunrise && oslo.sunrise < oslo.dhuhr)
        assertTrue(oslo.dhuhr < oslo.asr && oslo.asr < oslo.maghrib && oslo.maghrib < oslo.isha)
        val nightGapFajrMin = (oslo.sunrise - oslo.fajr) / 60_000L
        val nightGapIshaMin = (oslo.isha - oslo.maghrib) / 60_000L
        assertTrue("Expected non-collapsed Fajr gap, got $nightGapFajrMin min", nightGapFajrMin in 45..240)
        assertTrue("Expected non-collapsed Isha gap, got $nightGapIshaMin min", nightGapIshaMin in 45..240)
    }

    @Test
    fun ummAlQura_ramadanUses120MinIshaAndNonRamadanUses90Min() {
        // 2026-02-25 falls inside Ramadan 1447 AH; 2026-04-15 is outside Ramadan
        val ramadanDate = dateFor(2026, 2, 25, "GMT+03:00")
        assertEquals(9, PrayerTimeCalculator.getHijriDate(ramadanDate, 0, "GMT+03:00").month)
        val ramadanTimes = PrayerTimeCalculator.calculatePrayerTimes(
            latitude = 21.4225,
            longitude = 39.8262,
            date = ramadanDate,
            method = CalculationMethod.UMM_AL_QURA,
            timeZoneId = "GMT+03:00"
        )
        assertEquals(120L, (ramadanTimes.isha - ramadanTimes.maghrib) / 60_000L)

        val shawwalDate = dateFor(2026, 4, 15, "GMT+03:00")
        assertTrue(PrayerTimeCalculator.getHijriDate(shawwalDate, 0, "GMT+03:00").month != 9)
        val normalTimes = PrayerTimeCalculator.calculatePrayerTimes(
            latitude = 21.4225,
            longitude = 39.8262,
            date = shawwalDate,
            method = CalculationMethod.UMM_AL_QURA,
            timeZoneId = "GMT+03:00"
        )
        assertEquals(90L, (normalTimes.isha - normalTimes.maghrib) / 60_000L)
    }

    @Test
    fun buildAdhanAlertNotification_containsCompleteWrittenAdhanAndFajrTathweebOnlyForFajr() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = PrayerNotificationManager(context)

        val fajrNotif = manager.buildAdhanAlertNotification(
            prayerName = "الفجر",
            prayerTime = "04:55",
            cityName = "المدينة المنورة",
            isFullScreenMode = true,
            muadhinName = "المؤذن",
            prayerTypeName = PrayerType.FAJR.name
        )
        val fajrBigText = fajrNotif.extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
        assertTrue(fajrBigText.contains("اللهُ أَكْبَرُ، اللهُ أَكْبَرُ"))
        assertTrue(fajrBigText.contains("أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللهُ"))
        assertTrue(fajrBigText.contains("حَيَّ عَلَى الصَّلَاةِ"))
        assertTrue(fajrBigText.contains("حَيَّ عَلَى الْفَلَاحِ"))
        assertTrue(fajrBigText.contains("الصَّلَاةُ خَيْرٌ مِنَ النَّوْمِ"))
        assertTrue(fajrBigText.contains("لَا إِلَهَ إِلَّا اللهُ"))
        assertTrue(fajrBigText.contains(AdhanTextCatalog.POST_ADHAN_DUA_AR))

        val maghribNotif = manager.buildAdhanAlertNotification(
            prayerName = "المغرب",
            prayerTime = "18:20",
            cityName = "المدينة المنورة",
            isFullScreenMode = true,
            muadhinName = "المؤذن",
            prayerTypeName = PrayerType.MAGHRIB.name
        )
        val maghribBigText = maghribNotif.extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
        assertTrue(maghribBigText.contains("اللهُ أَكْبَرُ، اللهُ أَكْبَرُ"))
        assertFalse(maghribBigText.contains("الصَّلَاةُ خَيْرٌ مِنَ النَّوْمِ"))
    }

    @Test
    fun preAdhanReminder_enabledByDefaultRestoredByEnableAllAndScheduledForAllPrayers() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("deeni_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        val prefs = AppPreferences(context)

        assertTrue(prefs.preAdhanSoundEnabled.value)
        assertTrue(prefs.adhanReminderSoundEnabled.value)
        assertTrue(prefs.prePrayerBigMessage.value)
        assertTrue(prefs.iqamaReminderEnabled.value)
        assertTrue(prefs.perPrayerPreAdhanDuas.value.values.all { it.enabled })
        assertTrue(prefs.perPrayerIqamaConfigs.value.values.all { it.enabled })

        // Disable one prayer's pre-Adhan dua & Iqama manually, then verify enableAllBackgroundAlerts restores all
        val fajrCfg = prefs.perPrayerPreAdhanDuas.value.getValue(PrayerType.FAJR)
        prefs.perPrayerAlertStore.setPreAdhanDuaConfig(PrayerType.FAJR, fajrCfg.copy(enabled = false))
        val fajrIqama = prefs.perPrayerIqamaConfigs.value.getValue(PrayerType.FAJR)
        prefs.perPrayerAlertStore.setIqamaConfig(PrayerType.FAJR, fajrIqama.copy(enabled = false))
        assertFalse(prefs.perPrayerPreAdhanDuas.value.getValue(PrayerType.FAJR).enabled)
        assertFalse(prefs.perPrayerIqamaConfigs.value.getValue(PrayerType.FAJR).enabled)

        prefs.enableAllBackgroundAlerts()
        assertTrue(prefs.perPrayerPreAdhanDuas.value.values.all { it.enabled })
        assertTrue(prefs.perPrayerIqamaConfigs.value.values.all { it.enabled })

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAlarmManager = Shadows.shadowOf(alarmManager)
        shadowAlarmManager.scheduledAlarms.clear()

        ReminderAlarmScheduler.rescheduleFromPreferences(context)
        val preAdhanAlarms = shadowAlarmManager.scheduledAlarms.filter { alarm ->
            val shadowPi = Shadows.shadowOf(alarm.operation)
            shadowPi.savedIntent?.getStringExtra(ReminderAlarmReceiver.EXTRA_CHANNEL_KIND) ==
                ReminderAlarmReceiver.KIND_PRE_ADHAN
        }
        val preGuardKeys = preAdhanAlarms.mapNotNull {
            Shadows.shadowOf(it.operation).savedIntent?.getStringExtra(ReminderAlarmReceiver.EXTRA_GUARD_KEY)
        }
        assertTrue("Expected Fajr/Asr/Maghrib/Isha pre-Adhan dua alarms", listOf("FAJR", "ASR", "MAGHRIB", "ISHA").all { p ->
            preGuardKeys.any { it.startsWith("sched_adhan_rem_${p}_") }
        })
        assertTrue(
            "Expected Dhuhr pre-Adhan dua on non-Friday or Friday First Adhan pre-Adhan dua when Friday reminder is active",
            preGuardKeys.any { it.startsWith("sched_adhan_rem_DHUHR_") } || preGuardKeys.any { it.startsWith("sched_friday_pre_dua_") }
        )
        assertTrue("Expected at least 5 pre-Adhan dua alarms", preAdhanAlarms.size >= 5)
        preAdhanAlarms.forEach { alarm ->
            val saved = Shadows.shadowOf(alarm.operation).savedIntent
            val title = saved?.getStringExtra(ReminderAlarmReceiver.EXTRA_TITLE).orEmpty()
            val body = saved?.getStringExtra(ReminderAlarmReceiver.EXTRA_BODY).orEmpty()
            assertTrue("Expected dua label in pre-Adhan title", title.contains("دعاء"))
            assertTrue("Expected written Takbeer in pre-Adhan reminder body", body.contains("اللهُ أَكْبَرُ"))
            assertTrue("Expected dua text in pre-Adhan body", body.contains("اللهم"))
        }

        val iqamaAlarms = shadowAlarmManager.scheduledAlarms.filter { alarm ->
            val shadowPi = Shadows.shadowOf(alarm.operation)
            shadowPi.savedIntent?.getStringExtra(ReminderAlarmReceiver.EXTRA_TITLE)?.contains("إقامة") == true
        }
        assertTrue("Expected at least 5 Iqama alarms (including Friday Iqama after Second Adhan)", iqamaAlarms.size >= 5)
    }

    @Test
    fun adhanPhraseSteps_includeTathweebOnlyForFajrAndEndWithDua() {
        val fajrSteps = AdhanTextCatalog.getAdhanPhraseSteps(isFajr = true)
        assertTrue(fajrSteps.any { it.isTathweeb && it.primaryLine.contains("الصَّلَاةُ خَيْرٌ") && it.secondaryLine.contains("مِنَ النَّوْمِ") })
        assertTrue(fajrSteps.last().isDua)
        assertTrue(fajrSteps.last().secondaryLine.contains(AdhanTextCatalog.POST_ADHAN_DUA_AR))

        val dhuhrSteps = AdhanTextCatalog.getAdhanPhraseSteps(isFajr = false)
        assertFalse(dhuhrSteps.any { it.isTathweeb })
        assertTrue(dhuhrSteps.last().isDua)
    }

    @Test
    fun adhanTextCustomizationAndAppBackgroundCatalog_persistAndClampCorrectly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("deeni_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        val prefs = AppPreferences(context)

        assertEquals("auto", prefs.adhanWindowScene.value)
        assertEquals(1.0f, prefs.adhanTextScale.value, 0.001f)
        assertEquals(0xFFFFFFFFL, prefs.adhanTextColorHex.value)
        assertEquals(0f, prefs.adhanTextOffsetX.value, 0.001f)
        assertEquals(0f, prefs.adhanTextOffsetY.value, 0.001f)

        prefs.setAdhanTextScale(2.5f)
        assertEquals(1.6f, prefs.adhanTextScale.value, 0.001f)
        prefs.setAdhanTextScale(0.2f)
        assertEquals(0.6f, prefs.adhanTextScale.value, 0.001f)

        prefs.setAdhanTextColorHex(0xFFF5C84CL)
        assertEquals(0xFFF5C84CL, prefs.adhanTextColorHex.value)

        prefs.setAdhanTextOffset(500f, -500f)
        assertEquals(160f, prefs.adhanTextOffsetX.value, 0.001f)
        assertEquals(-220f, prefs.adhanTextOffsetY.value, 0.001f)

        prefs.resetAdhanTextStyle()
        assertEquals(1.0f, prefs.adhanTextScale.value, 0.001f)
        assertEquals(0xFFFFFFFFL, prefs.adhanTextColorHex.value)
        assertEquals(0f, prefs.adhanTextOffsetX.value, 0.001f)
        assertEquals(0f, prefs.adhanTextOffsetY.value, 0.001f)

        assertEquals(null, com.example.ui.screens.AppBackgroundCatalog.resolveDrawable("emerald"))
        assertTrue(com.example.ui.screens.AppBackgroundCatalog.resolveDrawable("emerald_lantern") != null)
        assertTrue(com.example.ui.screens.AppBackgroundCatalog.resolveDrawable("kaaba_night") != null)
    }

    @Test
    fun fridayFirstAndSecondAdhanSteps_includeSalawatAndFridayVerse() {
        val firstSteps = AdhanTextCatalog.getAdhanPhraseSteps(
            isFajr = false,
            fridayStage = AdhanTextCatalog.TYPE_FRIDAY_FIRST
        )
        assertTrue(firstSteps.any { it.primaryLine.contains("الأذان الأول") && it.secondaryLine.contains("الجمعة") })
        assertTrue(firstSteps.any { it.primaryLine.contains("صلِّ على النبي") && it.secondaryLine == AdhanTextCatalog.FRIDAY_SALAWAT_REMINDER_AR })
        assertTrue(AdhanTextCatalog.isFridayFirstAdhan(AdhanTextCatalog.TYPE_FRIDAY_FIRST, "الجمعة"))
        assertTrue(AdhanTextCatalog.isFridaySecondAdhan(AdhanTextCatalog.TYPE_FRIDAY_SECOND, "الجمعة"))

        val secondSteps = AdhanTextCatalog.getAdhanPhraseSteps(
            isFajr = false,
            fridayStage = AdhanTextCatalog.TYPE_FRIDAY_SECOND
        )
        assertTrue(secondSteps.any { it.badgeAr.contains("فَاسْعَوْا إِلَىٰ ذِكْرِ اللَّهِ") })
    }

    @Test
    fun wakeupAthkar_containsCompleteSurahAlImranLastTenVerses() {
        val wu4 = com.example.data.local.ExtendedAthkarDataset.wakeupAdhkarList.find { it.id == "wu_4" }
        assertTrue("Expected wu_4 in ExtendedAthkarDataset", wu4 != null)
        val text = wu4!!.textAr
        assertTrue(text.contains("إِنَّ فِي خَلْقِ السَّمَاوَاتِ وَالْأَرْضِ"))
        assertTrue(text.contains("رَبَّنَا مَا خَلَقْتَ هَٰذَا بَاطِلًا"))
        assertTrue(text.contains("يَا أَيُّهَا الَّذِينَ آمَنُوا اصْبِرُوا وَصَابِرُوا وَرَابِطُوا"))
        assertTrue(text.contains("لَعَلَّكُمْ تُفْلِحُونَ"))
    }

    @Test
    fun customPhoneMediaAndAppBg_persistAndClearCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("deeni_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        val prefs = AppPreferences(context)

        assertEquals("", prefs.adhanCustomMediaPath.value)
        assertEquals("", prefs.adhanCustomMediaType.value)
        assertEquals("", prefs.appCustomBgPath.value)

        prefs.setAdhanCustomMedia("/tmp/adhan_anim.gif", "gif")
        assertEquals("/tmp/adhan_anim.gif", prefs.adhanCustomMediaPath.value)
        assertEquals("gif", prefs.adhanCustomMediaType.value)
        prefs.clearAdhanCustomMedia()
        assertEquals("", prefs.adhanCustomMediaPath.value)
        assertEquals("", prefs.adhanCustomMediaType.value)

        prefs.setAppCustomBgPath("/tmp/my_wall.jpg")
        assertEquals("/tmp/my_wall.jpg", prefs.appCustomBgPath.value)
        assertEquals(com.example.ui.screens.AppBackgroundCatalog.CUSTOM_PHONE_ID, prefs.appBackgroundTheme.value)
        prefs.clearAppCustomBgPath()
        assertEquals("", prefs.appCustomBgPath.value)
    }
}
