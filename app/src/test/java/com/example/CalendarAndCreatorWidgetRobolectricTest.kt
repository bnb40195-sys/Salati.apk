package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AlertsPreferencesStore
import com.example.data.local.AppPreferences
import com.example.data.local.SpecialOccasionAlarm
import com.example.ui.screens.formatOccasionCalendarDate
import com.example.ui.screens.localMillisToUtcPickerMillis
import com.example.widget.CreatorCustomWidget
import com.example.widget.CreatorCustomWidgetStore
import com.example.widget.PrayerWidget1Provider
import com.example.widget.QuranAyahWidgetProvider
import com.example.widget.QuranPlayerWidgetProvider
import com.example.widget.QuoteHadithWidgetProvider
import com.example.widget.WidgetAppearanceConfig
import com.example.widget.WidgetStyleStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CalendarAndCreatorWidgetRobolectricTest {

    @Test
    fun occasionDateMillis_roundTripsThroughAlertsStoreAndCalendarFormatter() {
        val context: Application = ApplicationProvider.getApplicationContext()
        val prefs = context.getSharedPreferences("test_alerts_calendar_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().apply()

        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2026, Calendar.DECEMBER, 25, 0, 0, 0)
        }
        val (localMillis, formattedLabel) = formatOccasionCalendarDate(utcCal.timeInMillis)
        assertTrue("Formatted date label should include Hijri marker", formattedLabel.contains("هـ"))
        assertTrue("Formatted date label should include year 2026", formattedLabel.contains("2026"))

        val backToUtc = localMillisToUtcPickerMillis(localMillis)
        val checkUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = backToUtc }
        assertEquals(2026, checkUtc.get(Calendar.YEAR))
        assertEquals(Calendar.DECEMBER, checkUtc.get(Calendar.MONTH))
        assertEquals(25, checkUtc.get(Calendar.DAY_OF_MONTH))

        val store = AlertsPreferencesStore(prefs)
        val alarm = SpecialOccasionAlarm(
            id = "occ_cal_test",
            titleAr = "تنبيه اختباري",
            subtitleAr = "وصف",
            dateDescAr = formattedLabel,
            badgeAr = "تاريخ محدد",
            time = "07:30",
            dateMillis = localMillis
        )
        store.upsertSpecialOccasion(alarm)

        // Reload fresh instance from SharedPreferences to verify JSON persistence
        val reloaded = AlertsPreferencesStore(prefs).specialOccasions.value.first { it.id == "occ_cal_test" }
        assertEquals(localMillis, reloaded.dateMillis)
        assertEquals(formattedLabel, reloaded.dateDescAr)

        // Clearing dateMillis persists null cleanly
        store.upsertSpecialOccasion(reloaded.copy(dateMillis = null))
        val cleared = AlertsPreferencesStore(prefs).specialOccasions.value.first { it.id == "occ_cal_test" }
        assertNull(cleared.dateMillis)
    }

    @Test
    fun creatorCustomWidgetStore_supportsCrudTemplatesAndRealWidgetApplication() {
        val context: Application = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("deeni_creator_widgets", Context.MODE_PRIVATE).edit().clear().apply()

        assertTrue(CreatorCustomWidgetStore.isTemplateActive(context, 3))
        CreatorCustomWidgetStore.setTemplateActive(context, 3, false)
        assertFalse(CreatorCustomWidgetStore.isTemplateActive(context, 3))

        val quoteWidget = CreatorCustomWidget(
            id = "cw_test_quote",
            titleAr = "ويدجت حكمة الصباح",
            subtitleAr = "مضاف من صانع التطبيق",
            kind = CreatorCustomWidget.KIND_QUOTE_HADITH,
            quoteMode = WidgetAppearanceConfig.QUOTE_MODE_WISDOM,
            customText = "النية الصادقة تبارك العمل",
            customReference = "حكمة يومية",
            bgColorHex = 0xFF0F172A,
            bgAlphaPercent = 85,
            cornerDp = 24,
            fontScale = 1.1f
        )
        val afterAdd = CreatorCustomWidgetStore.upsert(context, quoteWidget)
        assertEquals(1, afterAdd.size)
        assertEquals("ويدجت حكمة الصباح", afterAdd.first().titleAr)

        val targetQuote = CreatorCustomWidgetStore.applyToRealWidget(context, quoteWidget)
        assertEquals(QuoteHadithWidgetProvider::class.java, targetQuote.providerClass)
        val appliedQuoteCfg = WidgetStyleStore.readQuote(context, WidgetStyleStore.DEFAULT_WIDGET_ID)
        assertEquals("النية الصادقة تبارك العمل", appliedQuoteCfg.customText)
        assertEquals(WidgetAppearanceConfig.QUOTE_MODE_WISDOM, appliedQuoteCfg.quoteMode)
        assertEquals(85, appliedQuoteCfg.bgAlphaPercent)

        val ayahWidget = quoteWidget.copy(
            id = "cw_test_ayah",
            titleAr = "ويدجت آيتي",
            kind = CreatorCustomWidget.KIND_AYAH,
            customText = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا"
        )
        assertEquals(
            QuranAyahWidgetProvider::class.java,
            CreatorCustomWidgetStore.applyToRealWidget(context, ayahWidget).providerClass
        )
        assertEquals(
            "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا",
            WidgetStyleStore.readAyah(context, WidgetStyleStore.DEFAULT_WIDGET_ID).customText
        )

        val playerWidget = quoteWidget.copy(
            id = "cw_test_player",
            titleAr = "ويدجت المشغل",
            kind = CreatorCustomWidget.KIND_PLAYER
        )
        assertEquals(
            QuranPlayerWidgetProvider::class.java,
            CreatorCustomWidgetStore.applyToRealWidget(context, playerWidget).providerClass
        )

        val prayerWidget = quoteWidget.copy(
            id = "cw_test_prayer",
            titleAr = "ويدجت المواقيت",
            kind = CreatorCustomWidget.KIND_PRAYER,
            customText = "أستغفر الله العظيم"
        )
        assertEquals(
            PrayerWidget1Provider::class.java,
            CreatorCustomWidgetStore.applyToRealWidget(context, prayerWidget).providerClass
        )
        assertEquals("أستغفر الله العظيم", AppPreferences(context).getWidgetConfigForSlot(1).dhikrText)

        // Toggle & Delete
        val afterToggle = CreatorCustomWidgetStore.toggleEnabled(context, "cw_test_quote", false)
        assertFalse(afterToggle.first().isEnabled)
        val afterDelete = CreatorCustomWidgetStore.delete(context, "cw_test_quote")
        assertTrue(afterDelete.isEmpty())
    }
}
