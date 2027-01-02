package com.example

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AlertSoundsCatalog
import com.example.data.local.AppPreferences
import com.example.data.services.PrayerNotificationManager
import com.example.data.services.ReminderAlarmReceiver
import com.example.data.services.ReminderAlarmScheduler
import com.example.data.services.ReminderBootReceiver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BackgroundAdhanAndBootRobolectricTest {

    @Test
    fun appPreferences_defaultsToFullscreenAdhanAndEnableAllTurnsEverythingOn() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("deeni_prefs", Context.MODE_PRIVATE).edit().clear().commit()

        val prefs = AppPreferences(context)
        assertEquals("fullscreen", prefs.adhanNotificationMode.value)

        prefs.setAdhanNotificationMode("normal")
        prefs.enableAllBackgroundAlerts()

        assertEquals("fullscreen", prefs.adhanNotificationMode.value)
        assertTrue(prefs.ongoingPrayerNotification.value)
        assertTrue(prefs.atAdhanSoundEnabled.value)
        assertTrue(prefs.preAdhanSoundEnabled.value)
        assertTrue(prefs.adhanReminderSoundEnabled.value)
        assertTrue(prefs.iqamaReminderEnabled.value)
        assertTrue(prefs.postPrayerAthkarEnabled.value)
        assertTrue(prefs.postPrayerAthkarReminder.value)
        assertTrue(prefs.postPrayerAudioEnabled.value)
        prefs.setPostPrayerAthkarSettings(false, "05:00")
        assertTrue(!prefs.postPrayerAthkarEnabled.value && !prefs.postPrayerAthkarReminder.value)
        prefs.setPostPrayerAthkarSettings(true, "05:00")
        assertTrue(prefs.postPrayerAthkarEnabled.value && prefs.postPrayerAthkarReminder.value)
        assertTrue(prefs.morningAthkarReminder.value)
        assertTrue(prefs.eveningAthkarReminder.value)
        assertTrue(prefs.wakeupAthkarReminder.value)
        assertTrue(prefs.sleepAthkarReminder.value)
        assertTrue(prefs.dailyAyahReminderEnabled.value)
        assertTrue(prefs.dailyHadithReminderEnabled.value)
        assertTrue(prefs.dailyQuoteReminderEnabled.value)
        assertTrue(prefs.dailyWisdomReminderEnabled.value)
        assertTrue(prefs.salawatReminderEnabled.value)
    }

    @Test
    fun buildAdhanAlertNotification_containsBigMessageDuaFullScreenIntentAndThreeActions() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = PrayerNotificationManager(context)

        val notification = manager.buildAdhanAlertNotification(
            prayerName = "صلاة المغرب",
            prayerTime = "18:15",
            cityName = "مكة المكرمة",
            isFullScreenMode = true,
            muadhinName = "الشيخ مشاري العفاسي",
            soundId = "raw_adhan_complete",
            prayerTypeName = "MAGHRIB",
            audioStartedByService = true
        )

        assertEquals(Notification.CATEGORY_ALARM, notification.category)
        assertEquals(Notification.VISIBILITY_PUBLIC, notification.visibility)
        assertNotNull("Expected fullScreenIntent in fullscreen mode", notification.fullScreenIntent)

        val bigText = notification.extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
        val plainBigText = bigText.replace(Regex("[\\u064B-\\u065F\\u0670]"), "")
        assertTrue("Big text should include Takbeer", plainBigText.contains("الله أكبر"))
        assertTrue("Big text should include prayer name", plainBigText.contains("المغرب"))
        assertTrue("Big text should include city name", plainBigText.contains("مكة المكرمة"))
        assertTrue("Big text should include muadhin name", plainBigText.contains("مشاري"))
        assertTrue("Big text should include post-Adhan dua", plainBigText.contains("الدعوة التامة"))

        val actionTitles = notification.actions?.map { it.title?.toString().orEmpty() }.orEmpty()
        assertEquals(3, actionTitles.size)
        assertTrue(actionTitles.any { it.contains("شاشة الأذان") })
        assertTrue(actionTitles.any { it.contains("إعادة الأذان") })
        assertTrue(actionTitles.any { it.contains("إيقاف الأذان") })
    }

    @Test
    fun reminderBootReceiver_reschedulesAlarmsOnBootUpdateAndTimezoneChange() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAlarmManager = Shadows.shadowOf(alarmManager)
        val receiver = ReminderBootReceiver()

        PrayerNotificationManager(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val fullScreenChannel = nm.getNotificationChannel(PrayerNotificationManager.CHANNEL_ADHAN_FULLSCREEN)
        val silentChannel = nm.getNotificationChannel(PrayerNotificationManager.CHANNEL_SILENT_REMINDERS)
        assertNotNull("Expected dedicated full-screen Adhan channel", fullScreenChannel)
        assertNotNull("Expected dedicated silent reminders channel", silentChannel)
        assertEquals(NotificationManager.IMPORTANCE_HIGH, fullScreenChannel.importance)
        assertEquals(NotificationManager.IMPORTANCE_HIGH, silentChannel.importance)

        listOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_LOCKED_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIMEZONE_CHANGED,
            ReminderBootReceiver.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED
        ).forEach { action ->
            shadowAlarmManager.scheduledAlarms.clear()
            receiver.onReceive(context, Intent(action))
            assertTrue(
                "Expected alarms to be scheduled for $action",
                shadowAlarmManager.scheduledAlarms.isNotEmpty()
            )
        }
    }

    @Test
    fun rescheduleFromPreferences_schedulesPrayerAndSalawatAlarms() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAlarmManager = Shadows.shadowOf(alarmManager)
        shadowAlarmManager.scheduledAlarms.clear()

        val prefs = AppPreferences(context)
        prefs.enableAllBackgroundAlerts()
        ReminderAlarmScheduler.rescheduleFromPreferences(context)

        assertTrue(
            "Expected prayers, gradual post-prayer Athkar steps, occasions, Surah, and Salawat alarms scheduled",
            shadowAlarmManager.scheduledAlarms.size >= 25
        )
    }

    @Test
    fun reminderAlarmReceiver_handlesAtAdhanAndSalawatAndSetsGuardKeys() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val guardPrefs = context.getSharedPreferences("deeni_notif_guard", Context.MODE_PRIVATE)
        guardPrefs.edit().clear().commit()

        val receiver = ReminderAlarmReceiver()
        val adhanGuardKey = "test_at_adhan_guard"
        val salawatGuardKey = "test_salawat_guard"

        receiver.onReceive(
            context,
            Intent(context, ReminderAlarmReceiver::class.java).apply {
                putExtra(ReminderAlarmReceiver.EXTRA_CHANNEL_KIND, ReminderAlarmReceiver.KIND_AT_ADHAN)
                putExtra(ReminderAlarmReceiver.EXTRA_GUARD_KEY, adhanGuardKey)
                putExtra(ReminderAlarmReceiver.EXTRA_PRAYER_NAME, "صلاة العصر")
                putExtra(ReminderAlarmReceiver.EXTRA_PRAYER_TIME, "15:30")
                putExtra(ReminderAlarmReceiver.EXTRA_CITY_NAME, "المدينة المنورة")
                putExtra(ReminderAlarmReceiver.EXTRA_PRAYER_TYPE, "ASR")
                putExtra(ReminderAlarmReceiver.EXTRA_MUADHIN_NAME, "المؤذن")
                putExtra(ReminderAlarmReceiver.EXTRA_FULLSCREEN, true)
                putExtra(ReminderAlarmReceiver.EXTRA_SOUND_ID, "raw_adhan_complete")
            }
        )
        assertTrue(guardPrefs.getBoolean(adhanGuardKey, false))
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val shadowNm = Shadows.shadowOf(nm)
        assertNotNull(
            "Expected big Adhan notification to be posted immediately",
            shadowNm.getNotification(PrayerNotificationManager.NOTIFICATION_ID_ADHAN_FULLSCREEN)
        )

        receiver.onReceive(
            context,
            Intent(context, ReminderAlarmReceiver::class.java).apply {
                putExtra(ReminderAlarmReceiver.EXTRA_CHANNEL_KIND, ReminderAlarmReceiver.KIND_SALAWAT)
                putExtra(ReminderAlarmReceiver.EXTRA_GUARD_KEY, salawatGuardKey)
                putExtra(ReminderAlarmReceiver.EXTRA_NOTIFICATION_ID, PrayerNotificationManager.NOTIFICATION_ID_SALAWAT)
                putExtra(ReminderAlarmReceiver.EXTRA_TITLE, "الصلاة على النبي ﷺ")
                putExtra(ReminderAlarmReceiver.EXTRA_BODY, "اللهم صل وسلم على نبينا محمد ﷺ")
                putExtra(ReminderAlarmReceiver.EXTRA_SOUND_ID, "raw_salawat_muhammad")
                putExtra(ReminderAlarmReceiver.EXTRA_WITH_STOP_ACTION, true)
            }
        )
        assertTrue(guardPrefs.getBoolean(salawatGuardKey, false))

        val silentSurahGuardKey = "test_silent_surah_guard"
        receiver.onReceive(
            context,
            Intent(context, ReminderAlarmReceiver::class.java).apply {
                putExtra(ReminderAlarmReceiver.EXTRA_CHANNEL_KIND, ReminderAlarmReceiver.KIND_SURAH_REMINDER)
                putExtra(ReminderAlarmReceiver.EXTRA_GUARD_KEY, silentSurahGuardKey)
                putExtra(ReminderAlarmReceiver.EXTRA_NOTIFICATION_ID, PrayerNotificationManager.NOTIFICATION_ID_SURAH_BASE)
                putExtra(ReminderAlarmReceiver.EXTRA_TITLE, "سورة الكهف")
                putExtra(ReminderAlarmReceiver.EXTRA_BODY, "نورٌ لك ما بين الجمعتين")
                putExtra(ReminderAlarmReceiver.EXTRA_SOUND_ID, AlertSoundsCatalog.SILENT_SOUND_ID)
                putExtra(ReminderAlarmReceiver.EXTRA_SURAH_NUMBER, 18)
            }
        )
        assertTrue(guardPrefs.getBoolean(silentSurahGuardKey, false))
        val silentSurahNotif = shadowNm.getNotification(PrayerNotificationManager.NOTIFICATION_ID_SURAH_BASE)
        assertNotNull("Expected silent Surah notification to be posted", silentSurahNotif)
        assertTrue("Silent Surah notification should not have play/stop actions", silentSurahNotif.actions.isNullOrEmpty())

        val occasionGuardKey = "test_occasion_guard"
        receiver.onReceive(
            context,
            Intent(context, ReminderAlarmReceiver::class.java).apply {
                putExtra(ReminderAlarmReceiver.EXTRA_CHANNEL_KIND, ReminderAlarmReceiver.KIND_SPECIAL_OCCASION)
                putExtra(ReminderAlarmReceiver.EXTRA_GUARD_KEY, occasionGuardKey)
                putExtra(ReminderAlarmReceiver.EXTRA_NOTIFICATION_ID, 2401)
                putExtra(ReminderAlarmReceiver.EXTRA_TITLE, "صيام يوم عرفة")
                putExtra(ReminderAlarmReceiver.EXTRA_BODY, "9 ذو الحجة")
                putExtra(ReminderAlarmReceiver.EXTRA_SOUND_ID, AlertSoundsCatalog.SILENT_SOUND_ID)
            }
        )
        assertTrue(guardPrefs.getBoolean(occasionGuardKey, false))
        assertNotNull(shadowNm.getNotification(2401))
    }

    @Test
    fun resolveSyncedStepIndex_spansEntireFullAdhanDuration() {
        val steps = com.example.data.services.AdhanTextCatalog.getAdhanPhraseSteps(isFajr = false)
        val fullDurationMs = 315_252L // adhan_complete.ogg duration (~5m 15s)

        assertEquals(0, resolveSyncedStepIndex(0L, fullDurationMs, steps))
        val midStep = resolveSyncedStepIndex(fullDurationMs / 2L, fullDurationMs, steps)
        assertTrue("Midpoint should land in middle phrases, got $midStep", midStep in 2 until steps.lastIndex)
        assertEquals(steps.lastIndex, resolveSyncedStepIndex(fullDurationMs, fullDurationMs, steps))
        assertEquals(steps.lastIndex, resolveSyncedStepIndex(fullDurationMs + 5_000L, fullDurationMs, steps))
    }

    @Test
    fun buildAdhanAlertNotification_suppressesFullScreenIntentAfterCompletion() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = PrayerNotificationManager(context)

        val finishedNotif = manager.buildAdhanAlertNotification(
            prayerName = "صلاة الظهر",
            prayerTime = "12:15",
            cityName = "مكة المكرمة",
            isFullScreenMode = true,
            muadhinName = "الأذان الكامل",
            soundId = "raw_adhan_complete",
            prayerTypeName = "DHUHR",
            audioStartedByService = false,
            allowFullScreenIntent = false
        )

        assertTrue(
            "Expected fullScreenIntent to be omitted after Adhan finishes",
            finishedNotif.fullScreenIntent == null
        )
    }
}
