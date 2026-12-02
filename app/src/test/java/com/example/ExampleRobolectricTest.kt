package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.models.PrayerType
import com.example.data.services.CalculationMethod
import com.example.data.services.PrayerTimeCalculator
import com.example.data.services.QiblaCalculator
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Date

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ديني", appName)
    }

    @Test
    fun `maker login and developer unlock require new password deeni`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = com.example.data.local.AppPreferences(context)

        val (oldPassOk, _) = prefs.signInUserAccount("bnb40195@sat", "صلاتي")
        org.junit.Assert.assertFalse(oldPassOk)
        org.junit.Assert.assertFalse(prefs.checkAndUnlockDeveloper("bnb40195@sat", "صلاتي"))

        val (newPassOk, err) = prefs.signInUserAccount("bnb40195@sat", "ديني")
        assertTrue(newPassOk)
        assertEquals(null, err)
        assertTrue(prefs.checkAndUnlockDeveloper("bnb40195@sat", "ديني"))
    }

    @Test
    fun `test offline prayer calculation for Mecca`() {
        val times = PrayerTimeCalculator.calculatePrayerTimes(
            latitude = 21.4225,
            longitude = 39.8262,
            date = Date(),
            method = CalculationMethod.UMM_AL_QURA
        )
        assertTrue(times.fajr < times.sunrise)
        assertTrue(times.sunrise < times.dhuhr)
        assertTrue(times.dhuhr < times.asr)
        assertTrue(times.asr < times.maghrib)
        assertTrue(times.maghrib < times.isha)
    }

    @Test
    fun `test qibla bearing to Mecca`() {
        // From Cairo (lat 30.04, lng 31.23) to Mecca is approximately ~136 degrees (SE)
        val bearing = QiblaCalculator.calculateQiblaBearing(30.0444, 31.2357)
        assertTrue(bearing in 130.0..145.0)

        // Distance from Cairo to Mecca is around ~1200-1350 km
        val distance = QiblaCalculator.calculateDistanceToKaabaKm(30.0444, 31.2357)
        assertTrue(distance in 1200.0..1350.0)
    }

    @Test
    fun `test offline regional calculation method detection across regions`() {
        assertEquals(
            CalculationMethod.UMM_AL_QURA,
            PrayerTimeCalculator.detectMethodForCoordinates(21.4225, 39.8262, "المملكة العربية السعودية")
        )
        assertEquals(
            CalculationMethod.MAGHREB_ARAB,
            PrayerTimeCalculator.detectMethodForCoordinates(36.7538, 3.0588, "الجزائر")
        )
        assertEquals(
            CalculationMethod.MASHREQ_EGYPT,
            PrayerTimeCalculator.detectMethodForCoordinates(30.0444, 31.2357, "مصر")
        )
        assertEquals(
            CalculationMethod.LEVANT_SHAM,
            PrayerTimeCalculator.detectMethodForCoordinates(31.7683, 35.2137, "فلسطين")
        )
        assertEquals(
            CalculationMethod.GULF_DUBAI,
            PrayerTimeCalculator.detectMethodForCoordinates(25.2048, 55.2708, "الإمارات")
        )
        assertEquals(
            CalculationMethod.BALKANS_TURKEY,
            PrayerTimeCalculator.detectMethodForCoordinates(41.0082, 28.9784, "تركيا")
        )
        assertEquals(
            CalculationMethod.CAUCASUS_CENTRAL_ASIA,
            PrayerTimeCalculator.detectMethodForCoordinates(41.2995, 69.2401)
        )
        assertEquals(
            CalculationMethod.KARACHI,
            PrayerTimeCalculator.detectMethodForCoordinates(24.8607, 67.0011)
        )
        assertEquals(
            CalculationMethod.EUROPE_UOIF,
            PrayerTimeCalculator.detectMethodForCoordinates(48.8566, 2.3522, "فرنسا")
        )
        assertEquals(
            CalculationMethod.NORTH_AMERICA,
            PrayerTimeCalculator.detectMethodForCoordinates(40.7128, -74.0060)
        )
        assertEquals(
            CalculationMethod.MUSLIM_WORLD_LEAGUE,
            PrayerTimeCalculator.detectMethodForCoordinates(-6.2088, 106.8456, "إندونيسيا")
        )
    }

    @Test
    fun `test changing city automatically updates regional calculation method offline`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = com.example.data.local.AppPreferences(context)

        prefs.setAutoRegionCalcMethod(true)
        prefs.setCity(
            com.example.data.models.CityLocation(
                nameAr = "الجزائر",
                nameEn = "Algiers",
                countryAr = "الجزائر",
                countryEn = "Algeria",
                latitude = 36.7538,
                longitude = 3.0588,
                timezoneOffsetHours = 1.0
            )
        )
        assertEquals(CalculationMethod.MAGHREB_ARAB, prefs.calculationMethod.value)

        prefs.setCity(
            com.example.data.models.CityLocation(
                nameAr = "القاهرة",
                nameEn = "Cairo",
                countryAr = "مصر",
                countryEn = "Egypt",
                latitude = 30.0444,
                longitude = 31.2357,
                timezoneOffsetHours = 2.0
            )
        )
        assertEquals(CalculationMethod.MASHREQ_EGYPT, prefs.calculationMethod.value)

        // Manual override turns off auto-region and preserves chosen method
        prefs.setCalculationMethod(CalculationMethod.EUROPE_UOIF)
        assertEquals(false, prefs.autoRegionCalcMethod.value)
        assertEquals(CalculationMethod.EUROPE_UOIF, prefs.calculationMethod.value)
    }

    @Test
    fun `test full 114 surah offline dataset and search and khatm dua`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = com.example.data.local.IslamicRepository(context)

        val surahs = repo.getSurahs()
        assertEquals(114, surahs.size)

        val fatihah = repo.getSurahAyahs(1)
        assertEquals(7, fatihah.size)

        val baqarah = repo.getSurahAyahs(2)
        assertEquals(286, baqarah.size)
        org.junit.Assert.assertFalse(baqarah.first().textAr.startsWith("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"))

        val nas = repo.getSurahAyahs(114)
        assertEquals(6, nas.size)

        val searchResults = repo.searchAyahsAcrossQuran("الكرسي", limit = 20)
        assertTrue(searchResults.isNotEmpty() || repo.searchAyahsAcrossQuran("الله", limit = 20).isNotEmpty())

        val khatmSections = com.example.data.local.QuranKhatmDuaDataset.sections
        assertTrue(khatmSections.isNotEmpty())
        assertTrue(com.example.data.local.QuranKhatmDuaDataset.getFullText().contains("اللَّهُمَّ ارْحَمْنَا بِالْقُرْآنِ"))
    }

    @Test
    fun `test place location resolver selects place and regional calculation method without coordinates`() {
        val (riyadh, riyadhMethod) = com.example.data.services.PlaceLocationResolver.resolveOffline(
            placeQuery = "الرياض",
            countryQuery = "السعودية"
        )
        assertEquals(CalculationMethod.UMM_AL_QURA, riyadhMethod)
        assertEquals("الرياض", riyadh.nameAr)

        val (paris, parisMethod) = com.example.data.services.PlaceLocationResolver.resolveOffline(
            placeQuery = "باريس",
            countryQuery = "فرنسا"
        )
        assertEquals(CalculationMethod.EUROPE_UOIF, parisMethod)
        assertTrue(paris.nameAr.isNotBlank())

        val (istanbul, turkeyMethod) = com.example.data.services.PlaceLocationResolver.resolveOffline(
            placeQuery = "Istanbul",
            countryQuery = "Turkey"
        )
        assertEquals(CalculationMethod.BALKANS_TURKEY, turkeyMethod)
        assertTrue(istanbul.countryAr.isNotBlank())
    }

    @Test
    fun `test color palettes editable texts and full widget config persistence`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = com.example.data.local.AppPreferences(context)

        val customPalette = com.example.ui.theme.AppColorPalette(
            id = "test_palette",
            nameAr = "أخضر ملكي",
            primaryHex = 0xFF1B5E20,
            accentHex = 0xFFD4AF37,
            backgroundHex = 0xFF0A1410,
            surfaceHex = 0xFF12241D,
            cardHex = 0xFF173026,
            textPrimaryHex = 0xFFF5F7F5,
            isCustom = true
        )
        prefs.saveCustomColorPalette(customPalette, applyNow = true)
        assertEquals("test_palette", prefs.activeColorPalette.value.id)
        assertTrue(prefs.savedColorPalettes.value.any { it.id == "test_palette" })

        val editedTexts = com.example.data.local.EditableAppTexts(
            appNameTitle = "ديني المخصص",
            homeNextPrayerLabel = "الصلاة التالية",
            homePrayersTitle = "جدول الصلوات",
            homeGreetingText = "اذكر الله يذكرك",
            qiblaTitleText = "بوصلة القبلة",
            adhanHeaderTitle = "أصوات الأذان"
        )
        prefs.updateEditableAppTexts(editedTexts)
        assertEquals("ديني المخصص", prefs.editableAppTexts.value.appNameTitle)
        assertEquals("بوصلة القبلة", prefs.editableAppTexts.value.qiblaTitleText)

        val widgetCfg = com.example.data.local.WidgetCustomConfig(
            theme = "navy",
            bgColorHex = 0xFF0B192C,
            bgAlphaPercent = 80,
            cardCornerDp = 24,
            accentHex = 0xFF60A5FA,
            fontScale = 1.15f,
            showTemperature = false,
            customCityLabel = "المدينة المنورة",
            dhikrText = "لا حول ولا قوة إلا بالله",
            clockFormatOverride = "24h"
        )
        prefs.saveFullWidgetConfig(widgetCfg)
        assertEquals(80, prefs.widgetConfig.value.bgAlphaPercent)
        assertEquals(24, prefs.widgetConfig.value.cardCornerDp)
        assertEquals("المدينة المنورة", prefs.widgetConfig.value.customCityLabel)
        assertEquals(false, prefs.widgetConfig.value.showTemperature)

        prefs.resetWidgetConfig()
        assertEquals(95, prefs.widgetConfig.value.bgAlphaPercent)
    }

    @Test
    fun `test custom content manager sections add edit reorder delete reset`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = com.example.data.local.CustomContentManager(context)

        val initialCount = manager.sections.value.size
        assertTrue(initialCount > 0)

        manager.addCustomSection("قسم جديد", "وصف القسم", "quran")
        val added = manager.sections.value.last()
        assertEquals("قسم جديد", added.titleAr)
        assertEquals("quran", added.routeKey)

        manager.updateSection(added.id, "قسم معدّل", "وصف معدّل", "qibla")
        val updated = manager.sections.value.first { it.id == added.id }
        assertEquals("قسم معدّل", updated.titleAr)
        assertEquals("qibla", updated.routeKey)

        val idxBefore = manager.sections.value.indexOfFirst { it.id == added.id }
        manager.moveSection(added.id, moveUp = true)
        val idxAfter = manager.sections.value.indexOfFirst { it.id == added.id }
        assertEquals(idxBefore - 1, idxAfter)

        manager.deleteSection(added.id)
        org.junit.Assert.assertFalse(manager.sections.value.any { it.id == added.id })
    }

    @Test
    fun `test 5 widget slots independent persistence add delete and reset`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = com.example.data.local.AppPreferences(context)

        val slot3Cfg = com.example.data.local.WidgetCustomConfig(
            theme = "emerald",
            showNextPrayer = false,
            showFajr = false,
            showIsha = true,
            customCityLabel = "جدة",
            dhikrText = "لا إله إلا الله",
            customExtraItems = listOf("أذكار المساء", "صيام الإثنين")
        )
        prefs.saveWidgetConfigForSlot(3, slot3Cfg)
        val loaded3 = prefs.getWidgetConfigForSlot(3)
        assertEquals("جدة", loaded3.customCityLabel)
        assertEquals(false, loaded3.showNextPrayer)
        assertEquals(false, loaded3.showFajr)
        assertEquals(true, loaded3.showIsha)
        assertEquals(2, loaded3.customExtraItems.size)
        assertTrue(loaded3.customExtraItems.contains("صيام الإثنين"))

        // Slot 5 stays independent
        val slot5Cfg = prefs.getWidgetConfigForSlot(5)
        assertTrue(slot5Cfg.showNextPrayer)
        assertTrue(slot5Cfg.showFajr)

        prefs.resetWidgetConfigForSlot(3)
        assertTrue(prefs.getWidgetConfigForSlot(3).showFajr)
        assertTrue(prefs.getWidgetConfigForSlot(3).customExtraItems.isEmpty())
    }

    @Test
    fun `test adhan reminder sound and weather online calibration persistence`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = com.example.data.local.AppPreferences(context)

        prefs.setAdhanReminderSettings(false, "adhan_reminder_makkah")
        assertEquals(false, prefs.adhanReminderSoundEnabled.value)
        assertEquals("adhan_reminder_makkah", prefs.adhanReminderSoundId.value)

        prefs.setAdhanReminderSettings(true, "adhan_reminder_ayah")
        assertTrue(prefs.adhanReminderSoundEnabled.value)
        assertEquals("adhan_reminder_ayah", prefs.adhanReminderSoundId.value)

        prefs.setWeatherOnlineEnabled(false)
        prefs.setTemperatureOffsetC(3)
        assertEquals(false, prefs.weatherOnlineEnabled.value)
        assertEquals(3, prefs.temperatureOffsetC.value)

        val weatherService = com.example.data.services.WeatherService(context, prefs)
        val offlineWeather = weatherService.computeOfflineWeather(21.4225, 39.8262)
        assertTrue(offlineWeather.conditionAr.isNotBlank())
        assertEquals(false, offlineWeather.isOnline)
    }

    @Test
    fun `test preset palettes include both dark and daylight light themes`() {
        val presets = com.example.ui.theme.PresetAppPalettes.presets
        assertTrue(presets.size >= 10)
        val hasLightPalette = presets.any {
            androidx.compose.ui.graphics.Color(it.backgroundHex).luminance() > 0.5f
        }
        val hasDarkPalette = presets.any {
            androidx.compose.ui.graphics.Color(it.backgroundHex).luminance() <= 0.5f
        }
        assertTrue(hasLightPalette)
        assertTrue(hasDarkPalette)
    }
}
