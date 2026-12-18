package com.example

import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.DailyInspirationDataset
import com.example.data.local.DailyInspirationType
import com.example.data.local.ExtendedAthkarDataset
import com.example.data.local.FullAthkarDataset
import com.example.data.services.PrayerNotificationManager
import com.example.data.services.ReminderAlarmReceiver
import com.example.data.services.ReminderDeepLink
import com.example.data.services.ReminderDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ReminderDeepLinkRobolectricTest {

    private fun appContext(): Application = ApplicationProvider.getApplicationContext()

    @Test
    fun roundTrip_allAthkarCategoriesAndDatasetNonEmpty() {
        val allAdhkar = FullAthkarDataset.allAdhkar + ExtendedAthkarDataset.additionalAdhkar
        val categories = listOf(
            ReminderDeepLink.CATEGORY_MORNING,
            ReminderDeepLink.CATEGORY_EVENING,
            ReminderDeepLink.CATEGORY_WAKEUP,
            ReminderDeepLink.CATEGORY_SLEEP,
            ReminderDeepLink.CATEGORY_POST_PRAYER
        )
        categories.forEach { cat ->
            val intent = Intent(appContext(), MainActivity::class.java)
            ReminderDeepLink.applyToIntent(intent, ReminderDestination.Athkar(cat))
            val decoded = ReminderDeepLink.fromIntent(intent)
            assertTrue("Expected Athkar destination for $cat", decoded is ReminderDestination.Athkar)
            assertEquals(cat, (decoded as ReminderDestination.Athkar).categoryId)
            assertTrue(
                "Expected non-empty adhkar items for category $cat",
                allAdhkar.any { it.category == cat }
            )
            ReminderDeepLink.clearFromIntent(intent)
            assertNull(ReminderDeepLink.fromIntent(intent))
        }
    }

    @Test
    fun roundTrip_allDailyInspirationTypesAndItemId() {
        DailyInspirationType.entries.forEach { type ->
            val item = DailyInspirationDataset.getListForType(type).last()
            val intent = Intent(appContext(), MainActivity::class.java)
            ReminderDeepLink.applyToIntent(
                intent,
                ReminderDestination.DailyInspiration(type = type, itemId = item.id)
            )
            val decoded = ReminderDeepLink.fromIntent(intent)
            assertTrue("Expected DailyInspiration destination for $type", decoded is ReminderDestination.DailyInspiration)
            val daily = decoded as ReminderDestination.DailyInspiration
            assertEquals(type, daily.type)
            assertEquals(item.id, daily.itemId)

            val fullBody = ReminderDeepLink.formatFullDailyBody(item, "western")
            assertTrue("Body should include main text", fullBody.contains(item.textAr.trim()))
            assertTrue("Body should include reference", fullBody.contains(item.referenceAr.trim()))
            assertTrue("Body should include reflection", fullBody.contains(item.reflectionAr.trim()))
        }
    }

    @Test
    fun nonAthkarNotificationIds_doNotMapToAthkar() {
        assertNull(ReminderDeepLink.athkarCategoryForNotificationId(2300)) // Iqamah Fajr
        assertNull(ReminderDeepLink.athkarCategoryForNotificationId(2304)) // Iqamah Isha
        assertNull(ReminderDeepLink.athkarCategoryForNotificationId(2400)) // Special occasion
        assertNull(ReminderDeepLink.athkarCategoryForNotificationId(2600)) // Creator phone reminder
        assertNull(ReminderDeepLink.athkarCategoryForNotificationId(PrayerNotificationManager.NOTIFICATION_ID_ADHAN_REMINDER))
    }

    @Test
    fun notificationManager_postsAthkarNotificationsWithDeepLinks() {
        val ctx = appContext()
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val shadowNm = Shadows.shadowOf(nm)
        nm.cancelAll()
        val manager = PrayerNotificationManager(ctx)

        val cases = listOf(
            ReminderDeepLink.NOTIFICATION_ID_MORNING_ATHKAR to ReminderDeepLink.CATEGORY_MORNING,
            ReminderDeepLink.NOTIFICATION_ID_EVENING_ATHKAR to ReminderDeepLink.CATEGORY_EVENING,
            PrayerNotificationManager.NOTIFICATION_ID_WAKEUP_ATHKAR to ReminderDeepLink.CATEGORY_WAKEUP,
            PrayerNotificationManager.NOTIFICATION_ID_SLEEP_ATHKAR to ReminderDeepLink.CATEGORY_SLEEP,
            2200 to ReminderDeepLink.CATEGORY_POST_PRAYER
        )
        cases.forEach { (notifId, expectedCat) ->
            manager.showAthkarReminderNotification(
                notificationId = notifId,
                title = "تذكير $expectedCat",
                body = "نص $expectedCat"
            )
            val posted: Notification? = shadowNm.getNotification(notifId)
            assertNotNull("Expected notification $notifId", posted)
            val savedIntent = Shadows.shadowOf(posted!!.contentIntent).savedIntent
            val dest = ReminderDeepLink.fromIntent(savedIntent) as? ReminderDestination.Athkar
            assertNotNull("Expected Athkar deep link for $notifId", dest)
            assertEquals(expectedCat, dest!!.categoryId)
        }
    }

    @Test
    fun notificationManager_postsDailyInspirationWithItemAndFullBigText() {
        val ctx = appContext()
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val shadowNm = Shadows.shadowOf(nm)
        nm.cancelAll()
        val manager = PrayerNotificationManager(ctx)

        val hadith = DailyInspirationDataset.hadiths[2]
        val notifId = ReminderDeepLink.NOTIFICATION_ID_DAILY_BASE + DailyInspirationType.HADITH.ordinal
        val body = ReminderDeepLink.formatFullDailyBody(hadith, "western")
        manager.showDailyInspirationNotification(
            notificationId = notifId,
            title = "${DailyInspirationType.HADITH.titleAr}: ${hadith.titleAr}",
            body = body,
            type = DailyInspirationType.HADITH,
            itemId = hadith.id
        )

        val posted = shadowNm.getNotification(notifId)
        assertNotNull(posted)
        val savedIntent = Shadows.shadowOf(posted!!.contentIntent).savedIntent
        val dest = ReminderDeepLink.fromIntent(savedIntent) as? ReminderDestination.DailyInspiration
        assertNotNull(dest)
        assertEquals(DailyInspirationType.HADITH, dest!!.type)
        assertEquals(hadith.id, dest.itemId)
        val bigText = posted.extras.getCharSequence(NotificationCompat.EXTRA_BIG_TEXT)?.toString().orEmpty()
        assertTrue(bigText.contains(hadith.reflectionAr))
    }

    @Test
    fun alarmReceiver_forwardsDeepLinkExtrasToPostedNotifications() {
        val ctx = appContext()
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val shadowNm = Shadows.shadowOf(nm)
        nm.cancelAll()
        ctx.getSharedPreferences("deeni_notif_guard", Context.MODE_PRIVATE).edit().clear().commit()

        val receiver = ReminderAlarmReceiver()

        // 1. Sleep athkar alarm
        val sleepIntent = Intent(ctx, ReminderAlarmReceiver::class.java).apply {
            putExtra(ReminderAlarmReceiver.EXTRA_GUARD_KEY, "test_sleep_guard")
            putExtra(ReminderAlarmReceiver.EXTRA_CHANNEL_KIND, ReminderAlarmReceiver.KIND_ATHKAR)
            putExtra(ReminderAlarmReceiver.EXTRA_NOTIFICATION_ID, PrayerNotificationManager.NOTIFICATION_ID_SLEEP_ATHKAR)
            putExtra(ReminderAlarmReceiver.EXTRA_TITLE, "تذكير أذكار النوم")
            putExtra(ReminderAlarmReceiver.EXTRA_BODY, "باسمك ربي وضعت جنبي")
            putExtra(ReminderAlarmReceiver.EXTRA_ATHKAR_CATEGORY, ReminderDeepLink.CATEGORY_SLEEP)
        }
        receiver.onReceive(ctx, sleepIntent)
        val sleepPosted = shadowNm.getNotification(PrayerNotificationManager.NOTIFICATION_ID_SLEEP_ATHKAR)
        assertNotNull(sleepPosted)
        val sleepDest = ReminderDeepLink.fromIntent(Shadows.shadowOf(sleepPosted!!.contentIntent).savedIntent)
        assertEquals(ReminderDeepLink.CATEGORY_SLEEP, (sleepDest as ReminderDestination.Athkar).categoryId)

        // 2. Daily ayah alarm
        val ayah = DailyInspirationDataset.ayahs[4]
        val ayahNotifId = ReminderDeepLink.NOTIFICATION_ID_DAILY_BASE + DailyInspirationType.AYAH.ordinal
        val ayahIntent = Intent(ctx, ReminderAlarmReceiver::class.java).apply {
            putExtra(ReminderAlarmReceiver.EXTRA_GUARD_KEY, "test_ayah_guard")
            putExtra(ReminderAlarmReceiver.EXTRA_CHANNEL_KIND, ReminderAlarmReceiver.KIND_DAILY_INSPIRATION)
            putExtra(ReminderAlarmReceiver.EXTRA_NOTIFICATION_ID, ayahNotifId)
            putExtra(ReminderAlarmReceiver.EXTRA_TITLE, "آية اليوم: ${ayah.titleAr}")
            putExtra(ReminderAlarmReceiver.EXTRA_BODY, ReminderDeepLink.formatFullDailyBody(ayah, "western"))
            putExtra(ReminderAlarmReceiver.EXTRA_DAILY_TYPE_ID, DailyInspirationType.AYAH.id)
            putExtra(ReminderAlarmReceiver.EXTRA_DAILY_ITEM_ID, ayah.id)
        }
        receiver.onReceive(ctx, ayahIntent)
        val ayahPosted = shadowNm.getNotification(ayahNotifId)
        assertNotNull(ayahPosted)
        val ayahDest = ReminderDeepLink.fromIntent(Shadows.shadowOf(ayahPosted!!.contentIntent).savedIntent)
        assertEquals(DailyInspirationType.AYAH, (ayahDest as ReminderDestination.DailyInspiration).type)
        assertEquals(ayah.id, ayahDest.itemId)

        // 3. Iqamah alarm must NOT map to athkar
        val iqamaIntent = Intent(ctx, ReminderAlarmReceiver::class.java).apply {
            putExtra(ReminderAlarmReceiver.EXTRA_GUARD_KEY, "test_iqama_guard")
            putExtra(ReminderAlarmReceiver.EXTRA_CHANNEL_KIND, ReminderAlarmReceiver.KIND_POST_ADHAN)
            putExtra(ReminderAlarmReceiver.EXTRA_NOTIFICATION_ID, 2300)
            putExtra(ReminderAlarmReceiver.EXTRA_TITLE, "إقامة الفجر")
            putExtra(ReminderAlarmReceiver.EXTRA_BODY, "حان وقت الإقامة")
        }
        receiver.onReceive(ctx, iqamaIntent)
        val iqamaPosted = shadowNm.getNotification(2300)
        assertNotNull(iqamaPosted)
        assertNull(ReminderDeepLink.fromIntent(Shadows.shadowOf(iqamaPosted!!.contentIntent).savedIntent))
    }
}
