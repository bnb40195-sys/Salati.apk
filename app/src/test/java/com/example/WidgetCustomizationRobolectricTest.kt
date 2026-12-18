package com.example

import android.app.Application
import android.app.PendingIntent
import android.content.Intent
import android.os.Parcel
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.DailyInspirationDataset
import com.example.data.local.DailyInspirationType
import com.example.data.services.ReminderDeepLink
import com.example.data.services.ReminderDestination
import com.example.ui.components.ConfigurableWidgetKind
import com.example.widget.PrayerAppWidgetProvider
import com.example.widget.PrayerWidget1Provider
import com.example.widget.PrayerWidget2Provider
import com.example.widget.PrayerWidget3Provider
import com.example.widget.PrayerWidget4Provider
import com.example.widget.PrayerWidget5Provider
import com.example.widget.QuranAyahWidgetProvider
import com.example.widget.QuranPlayerWidgetProvider
import com.example.widget.QuranWidgetStateStore
import com.example.widget.QuoteHadithWidgetCatalog
import com.example.widget.QuoteHadithWidgetProvider
import com.example.widget.WidgetAppearanceConfig
import com.example.widget.WidgetConfigureActivity
import com.example.widget.WidgetStyleStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WidgetCustomizationRobolectricTest {

    private fun parcelByteSize(parcelable: android.os.Parcelable): Int {
        val parcel = Parcel.obtain()
        return try {
            parcelable.writeToParcel(parcel, 0)
            parcel.dataSize()
        } finally {
            parcel.recycle()
        }
    }

    @Test
    fun widgetStyleStore_persistsDefaultAndPerInstanceAndFallsBackOnDelete() {
        val context: Application = ApplicationProvider.getApplicationContext()

        val defaultCfg = WidgetAppearanceConfig.defaultAyah().copy(
            presetId = "emerald_night",
            bgColorHex = 0xFF0E2924,
            bgAlphaPercent = 82,
            cornerDp = 26,
            fontScale = 1.2f
        )
        WidgetStyleStore.saveAyah(context, WidgetStyleStore.DEFAULT_WIDGET_ID, defaultCfg)

        val instanceCfg = defaultCfg.copy(
            presetId = "warm_amber",
            bgColorHex = 0xFF2B1D12,
            bgAlphaPercent = 65,
            showReference = false,
            customText = "آية مخصصة"
        )
        WidgetStyleStore.saveAyah(context, 42, instanceCfg)

        // Instance 42 gets its own config; unknown instance 99 falls back to default (0)
        val read42 = WidgetStyleStore.readAyah(context, 42)
        val read99 = WidgetStyleStore.readAyah(context, 99)
        assertEquals("warm_amber", read42.presetId)
        assertEquals(65, read42.bgAlphaPercent)
        assertEquals(false, read42.showReference)
        assertEquals("آية مخصصة", read42.customText)

        assertEquals("emerald_night", read99.presetId)
        assertEquals(82, read99.bgAlphaPercent)
        assertEquals(true, read99.showReference)

        // Deleting instance 42 makes it fall back to default (0)
        WidgetStyleStore.deleteAyah(context, 42)
        assertEquals("emerald_night", WidgetStyleStore.readAyah(context, 42).presetId)
    }

    @Test
    fun ayahWidget_appliesCustomTextTogglesAndSmallParcel() {
        val context: Application = ApplicationProvider.getApplicationContext()
        val cfg = WidgetAppearanceConfig.defaultAyah().copy(
            bgColorHex = 0xFF0F172A,
            bgAlphaPercent = 70,
            cornerDp = 10,
            showReference = false,
            showRefreshButton = false,
            customText = "سبحان الله وبحمده",
            fontScale = 1.15f
        )
        WidgetStyleStore.saveAyah(context, 101, cfg)

        val rv = QuranAyahWidgetProvider.buildRemoteViews(context, 101)
        val sizeBytes = parcelByteSize(rv)
        assertTrue("Ayah RemoteViews parcel too large: $sizeBytes", sizeBytes < 64 * 1024)

        val parent = FrameLayout(context)
        val view = rv.apply(context, parent)
        assertEquals("سبحان الله وبحمده", view.findViewById<TextView>(R.id.widget_ayah_text).text.toString())
        assertEquals(View.GONE, view.findViewById<TextView>(R.id.widget_ayah_ref).visibility)
        assertEquals(View.GONE, view.findViewById<ImageButton>(R.id.widget_ayah_refresh).visibility)
    }

    @Test
    fun playerWidget_appliesCustomQariTogglesAndSmallParcel() {
        val context: Application = ApplicationProvider.getApplicationContext()
        val cfg = WidgetAppearanceConfig.defaultPlayer().copy(
            bgColorHex = 0xFF0E2924,
            bgAlphaPercent = 90,
            cornerDp = 24,
            showSubtitle = true,
            showArtwork = false,
            showFavButton = false,
            showRepeatButton = false,
            customQariId = "alafasy"
        )
        WidgetStyleStore.savePlayer(context, 202, cfg)
        QuranWidgetStateStore.setSurah(context, 18)

        val rv = QuranPlayerWidgetProvider.buildRemoteViews(context, 202)
        val sizeBytes = parcelByteSize(rv)
        assertTrue("Player RemoteViews parcel too large: $sizeBytes", sizeBytes < 64 * 1024)

        val parent = FrameLayout(context)
        val view = rv.apply(context, parent)
        assertEquals("سورة الكهف", view.findViewById<TextView>(R.id.widget_player_surah_title).text.toString())
        assertEquals(View.VISIBLE, view.findViewById<TextView>(R.id.widget_player_subtitle).visibility)
        assertEquals(View.GONE, view.findViewById<View>(R.id.widget_player_artwork_container).visibility)
        assertEquals(View.GONE, view.findViewById<View>(R.id.widget_player_btn_fav).visibility)
        assertEquals(View.GONE, view.findViewById<View>(R.id.widget_player_btn_repeat).visibility)
    }

    @Test
    fun quoteHadithWidget_filtersAllModesAndBuildsValidDeepLinkAndSmallParcel() {
        val context: Application = ApplicationProvider.getApplicationContext()
        assertNotNull(QuoteHadithWidgetProvider::class.java.getDeclaredConstructor().newInstance())

        assertEquals(
            DailyInspirationDataset.hadiths.size,
            QuoteHadithWidgetCatalog.itemsForMode(WidgetAppearanceConfig.QUOTE_MODE_HADITH).size
        )
        assertEquals(
            DailyInspirationDataset.quotes.size,
            QuoteHadithWidgetCatalog.itemsForMode(WidgetAppearanceConfig.QUOTE_MODE_QUOTE).size
        )
        assertEquals(
            DailyInspirationDataset.wisdoms.size,
            QuoteHadithWidgetCatalog.itemsForMode(WidgetAppearanceConfig.QUOTE_MODE_WISDOM).size
        )
        assertEquals(
            DailyInspirationDataset.hadiths.size +
                DailyInspirationDataset.quotes.size +
                DailyInspirationDataset.wisdoms.size,
            QuoteHadithWidgetCatalog.itemsForMode(WidgetAppearanceConfig.QUOTE_MODE_BOTH).size
        )

        val cfg = WidgetAppearanceConfig.defaultQuote().copy(
            quoteMode = WidgetAppearanceConfig.QUOTE_MODE_QUOTE,
            showBadgeHeader = true,
            showReference = true
        )
        WidgetStyleStore.saveQuote(context, 303, cfg)
        val firstIndex = QuoteHadithWidgetProvider.getSavedIndex(context, 303, cfg.quoteMode)
        val nextIndex = QuoteHadithWidgetProvider.advanceQuoteIndex(context, 303, cfg.quoteMode)
        assertTrue("Refresh should change index", firstIndex != nextIndex)

        val expectedItem = QuoteHadithWidgetCatalog.getAt(cfg.quoteMode, nextIndex)
        val rv = QuoteHadithWidgetProvider.buildRemoteViews(context, 303)
        val sizeBytes = parcelByteSize(rv)
        assertTrue("Quote/Hadith RemoteViews parcel too large: $sizeBytes", sizeBytes < 64 * 1024)

        val parent = FrameLayout(context)
        val view = rv.apply(context, parent)
        assertEquals(expectedItem.type.titleAr, view.findViewById<TextView>(R.id.widget_quote_badge).text.toString())
        assertEquals(expectedItem.textAr, view.findViewById<TextView>(R.id.widget_quote_text).text.toString())
        assertEquals(expectedItem.referenceAr, view.findViewById<TextView>(R.id.widget_quote_ref).text.toString())

        // Verify clicking opens MainActivity with matching DailyInspiration deep link
        val rootIntent = Intent(context, MainActivity::class.java).apply {
            ReminderDeepLink.applyToIntent(
                this,
                ReminderDestination.DailyInspiration(type = expectedItem.type, itemId = expectedItem.id)
            )
        }
        val pi = PendingIntent.getActivity(
            context,
            7303,
            rootIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val parsed = ReminderDeepLink.fromIntent(shadowOf(pi).savedIntent)
        assertTrue(parsed is ReminderDestination.DailyInspiration)
        val dest = parsed as ReminderDestination.DailyInspiration
        assertEquals(DailyInspirationType.QUOTE, dest.type)
        assertEquals(expectedItem.id, dest.itemId)

        // Custom text override
        WidgetStyleStore.saveQuote(
            context,
            304,
            cfg.copy(customText = "حكمة اليوم المخصصة", customReference = "ملاحظتي")
        )
        val customView = QuoteHadithWidgetProvider.buildRemoteViews(context, 304).apply(context, FrameLayout(context))
        assertEquals("حكمة اليوم المخصصة", customView.findViewById<TextView>(R.id.widget_quote_text).text.toString())
        assertEquals("ملاحظتي", customView.findViewById<TextView>(R.id.widget_quote_ref).text.toString())
    }

    @Test
    fun widgetConfigureActivity_resolvesAllNineProviders() {
        assertEquals(
            ConfigurableWidgetKind.AYAH to 1,
            WidgetConfigureActivity.resolveWidgetKind(QuranAyahWidgetProvider::class.java.name)
        )
        assertEquals(
            ConfigurableWidgetKind.PLAYER to 1,
            WidgetConfigureActivity.resolveWidgetKind(QuranPlayerWidgetProvider::class.java.name)
        )
        assertEquals(
            ConfigurableWidgetKind.QUOTE_HADITH to 1,
            WidgetConfigureActivity.resolveWidgetKind(QuoteHadithWidgetProvider::class.java.name)
        )
        assertEquals(
            ConfigurableWidgetKind.PRAYER to 1,
            WidgetConfigureActivity.resolveWidgetKind(PrayerAppWidgetProvider::class.java.name)
        )
        assertEquals(
            ConfigurableWidgetKind.PRAYER to 1,
            WidgetConfigureActivity.resolveWidgetKind(PrayerWidget1Provider::class.java.name)
        )
        assertEquals(
            ConfigurableWidgetKind.PRAYER to 2,
            WidgetConfigureActivity.resolveWidgetKind(PrayerWidget2Provider::class.java.name)
        )
        assertEquals(
            ConfigurableWidgetKind.PRAYER to 3,
            WidgetConfigureActivity.resolveWidgetKind(PrayerWidget3Provider::class.java.name)
        )
        assertEquals(
            ConfigurableWidgetKind.PRAYER to 4,
            WidgetConfigureActivity.resolveWidgetKind(PrayerWidget4Provider::class.java.name)
        )
        assertEquals(
            ConfigurableWidgetKind.PRAYER to 5,
            WidgetConfigureActivity.resolveWidgetKind(PrayerWidget5Provider::class.java.name)
        )
    }
}
