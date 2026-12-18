package com.example

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Parcel
import android.widget.FrameLayout
import android.widget.TextClock
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppPreferences
import com.example.data.local.WidgetCustomConfig
import com.example.data.services.PlaybackState
import com.example.widget.PrayerAppWidgetProvider
import com.example.widget.PrayerWidget1Provider
import com.example.widget.PrayerWidget2Provider
import com.example.widget.PrayerWidget3Provider
import com.example.widget.PrayerWidget4Provider
import com.example.widget.PrayerWidget5Provider
import com.example.widget.QuranAyahWidgetCatalog
import com.example.widget.QuranAyahWidgetProvider
import com.example.widget.QuranPlayerWidgetProvider
import com.example.widget.QuranWidgetStateStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WidgetsRobolectricTest {

    @Test
    fun `all 6 prayer widget providers instantiate via no-arg constructor`() {
        val classes = listOf(
            PrayerAppWidgetProvider::class.java to 1,
            PrayerWidget1Provider::class.java to 1,
            PrayerWidget2Provider::class.java to 2,
            PrayerWidget3Provider::class.java to 3,
            PrayerWidget4Provider::class.java to 4,
            PrayerWidget5Provider::class.java to 5
        )
        classes.forEach { (cls, expectedSlot) ->
            val instance = cls.getDeclaredConstructor().newInstance()
            assertEquals(expectedSlot, instance.slot)
        }
    }

    @Test
    fun `prayer widget RemoteViews applies cleanly for 12h and 24h without TextClock crash and stays under binder limit`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = AppPreferences(context)

        val configs = listOf(
            WidgetCustomConfig(clockFormatOverride = "24h", cardCornerDp = 0, bgAlphaPercent = 60, customCityLabel = "الرياض"),
            WidgetCustomConfig(clockFormatOverride = "12h", cardCornerDp = 12, bgAlphaPercent = 85, customCityLabel = "جدة"),
            WidgetCustomConfig(clockFormatOverride = "24h", cardCornerDp = 20, bgAlphaPercent = 95, customCityLabel = "مكة"),
            WidgetCustomConfig(clockFormatOverride = "12h", cardCornerDp = 30, bgAlphaPercent = 100, customCityLabel = "المدينة")
        )

        configs.forEachIndexed { idx, cfg ->
            val slot = idx + 1
            prefs.saveWidgetConfigForSlot(slot, cfg)
            val remoteViews = PrayerAppWidgetProvider.buildRemoteViews(context, slot)

            // Verify RemoteViews applies without throwing ReflectionAction / ActionException on TextClock or ImageView
            val applied = remoteViews.apply(context, FrameLayout(context))
            val clock = applied.findViewById<TextClock>(R.id.widget_tv_clock)
            assertNotNull(clock)
            val expectedPattern = if (cfg.clockFormatOverride == "24h") "HH:mm" else "hh:mm"
            assertEquals(expectedPattern, clock.format24Hour?.toString())
            assertEquals(expectedPattern, clock.format12Hour?.toString())

            val locationView = applied.findViewById<TextView>(R.id.widget_tv_location_temp)
            assertTrue(locationView.text.toString().contains(cfg.customCityLabel))

            // Verify Parcel payload is tiny (well below 1 MB Binder limit; previously >1.04 MB bitmap)
            val parcel = Parcel.obtain()
            try {
                remoteViews.writeToParcel(parcel, 0)
                val bytes = parcel.dataSize()
                assertTrue("Expected RemoteViews parcel < 64KB, got $bytes bytes", bytes < 64 * 1024)
            } finally {
                parcel.recycle()
            }
        }
    }

    @Test
    fun `quran ayah widget applies cleanly and refresh action advances verse`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val widgetId = 77
        val initialViews = QuranAyahWidgetProvider.buildRemoteViews(context, widgetId)
        val initialApplied = initialViews.apply(context, FrameLayout(context))
        val textView = initialApplied.findViewById<TextView>(R.id.widget_ayah_text)
        val refView = initialApplied.findViewById<TextView>(R.id.widget_ayah_ref)

        assertEquals(QuranAyahWidgetCatalog.entries.first().textAr, textView.text.toString())
        assertTrue(refView.text.toString().contains("فاطر"))

        val beforeIndex = QuranAyahWidgetProvider.getSavedIndex(context, widgetId)
        val provider = QuranAyahWidgetProvider()
        provider.onReceive(
            context,
            Intent(QuranAyahWidgetProvider.ACTION_REFRESH_AYAH).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
            }
        )
        val afterIndex = QuranAyahWidgetProvider.getSavedIndex(context, widgetId)
        assertNotEquals(beforeIndex, afterIndex)

        val updatedApplied = QuranAyahWidgetProvider.buildRemoteViews(context, widgetId)
            .apply(context, FrameLayout(context))
        assertEquals(
            QuranAyahWidgetCatalog.getAt(afterIndex).textAr,
            updatedApplied.findViewById<TextView>(R.id.widget_ayah_text).text.toString()
        )
    }

    @Test
    fun `quran player widget applies cleanly and handles favorite repeat and prev next wrap`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val provider = QuranPlayerWidgetProvider()

        val initial = QuranWidgetStateStore.read(context)
        assertEquals(36, initial.surahNumber)
        assertEquals("سورة يس", initial.surahTitleAr)
        assertFalse(initial.isFavorite)
        assertFalse(initial.isLooping)

        // Apply paused state RemoteViews
        val pausedApplied = QuranPlayerWidgetProvider.buildRemoteViews(context)
            .apply(context, FrameLayout(context))
        assertEquals("سورة يس", pausedApplied.findViewById<TextView>(R.id.widget_player_surah_title).text.toString())

        // Toggle favorite
        provider.onReceive(context, Intent(QuranPlayerWidgetProvider.ACTION_TOGGLE_FAVORITE))
        assertTrue(QuranWidgetStateStore.read(context).isFavorite)
        provider.onReceive(context, Intent(QuranPlayerWidgetProvider.ACTION_TOGGLE_FAVORITE))
        assertFalse(QuranWidgetStateStore.read(context).isFavorite)

        // Toggle repeat
        provider.onReceive(context, Intent(QuranPlayerWidgetProvider.ACTION_TOGGLE_REPEAT))
        assertTrue(QuranWidgetStateStore.read(context).isLooping)

        // Wrap next 114 -> 1 and prev 1 -> 114 (while paused)
        QuranWidgetStateStore.setSurah(context, 114)
        QuranWidgetStateStore.setPlaybackFlags(context, isPlaying = false, isBuffering = false)
        provider.onReceive(context, Intent(QuranPlayerWidgetProvider.ACTION_NEXT_SURAH))
        assertEquals(1, QuranWidgetStateStore.read(context).surahNumber)
        assertEquals("سورة الفاتحة", QuranWidgetStateStore.read(context).surahTitleAr)

        provider.onReceive(context, Intent(QuranPlayerWidgetProvider.ACTION_PREV_SURAH))
        assertEquals(114, QuranWidgetStateStore.read(context).surahNumber)

        // Sync from in-app PlaybackState and apply active RemoteViews
        QuranWidgetStateStore.syncFromPlaybackState(
            context,
            PlaybackState(
                isPlaying = true,
                surahNumber = 18,
                currentTitle = "سورة الكهف",
                currentSubtitle = "مشاري العفاسي • بدون نت ✓",
                isLooping = true
            )
        )
        val synced = QuranWidgetStateStore.read(context)
        assertEquals(18, synced.surahNumber)
        assertEquals("مشاري العفاسي", synced.qariNameAr)
        assertTrue(synced.isPlaying)
        assertTrue(synced.isLooping)

        val playingApplied = QuranPlayerWidgetProvider.buildRemoteViews(context)
            .apply(context, FrameLayout(context))
        assertEquals("سورة الكهف", playingApplied.findViewById<TextView>(R.id.widget_player_surah_title).text.toString())
        assertEquals("مشاري العفاسي", playingApplied.findViewById<TextView>(R.id.widget_player_subtitle).text.toString())
    }
}
