package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.models.PrayerType
import com.example.data.models.toHadithReaderItems
import com.example.data.models.toPillarReaderItems
import com.example.data.models.toProphetReaderItems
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
        assertEquals("raw_adhan_complete", prefs.adhanReminderSoundId.value)

        prefs.setAdhanReminderSettings(true, "adhan_reminder_ayah")
        assertTrue(prefs.adhanReminderSoundEnabled.value)
        assertEquals("raw_pre_adhan_ayah_1", prefs.adhanReminderSoundId.value)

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
    fun `test custom content manager keeps only 15 bundled raw offline sounds`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = com.example.data.local.CustomContentManager(context)
        val audios = manager.adhanAudios.value
        assertEquals(15, audios.size)
        assertTrue(audios.all { it.id.startsWith("raw_") })
        assertTrue(audios.all { it.audioUrl.startsWith("android.resource://com.example/raw/") })
        assertTrue(audios.none { it.audioUrl.startsWith("https://") })
    }

    @Test
    fun `test wakeup and sleep athkar audio notification prefs and stop broadcast receiver`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = com.example.data.local.AppPreferences(context)

        assertTrue(prefs.wakeupAthkarSoundEnabled.value)
        assertEquals("raw_athkar_wakeup", prefs.wakeupAthkarSound.value)
        assertTrue(prefs.sleepAthkarSoundEnabled.value)
        assertEquals("raw_adhan_fajr_khashi", prefs.sleepAthkarSound.value)

        prefs.setWakeupAthkarSoundEnabled(false)
        prefs.setWakeupAthkarSound("raw_adhan_complete")
        prefs.setSleepAthkarSoundEnabled(false)
        prefs.setSleepAthkarSound("raw_salawat_muhammad")

        assertEquals(false, prefs.wakeupAthkarSoundEnabled.value)
        assertEquals("raw_adhan_complete", prefs.wakeupAthkarSound.value)
        assertEquals(false, prefs.sleepAthkarSoundEnabled.value)
        assertEquals("raw_salawat_muhammad", prefs.sleepAthkarSound.value)

        var athkarStopped = false
        com.example.data.services.AdhanReminderStopReceiver.onAthkarStopRequested = { athkarStopped = true }
        val receiver = com.example.data.services.AdhanReminderStopReceiver()
        val intent = android.content.Intent(com.example.data.services.PrayerNotificationManager.ACTION_STOP_ATHKAR_ALERT).apply {
            putExtra(
                com.example.data.services.PrayerNotificationManager.EXTRA_NOTIFICATION_ID,
                com.example.data.services.PrayerNotificationManager.NOTIFICATION_ID_WAKEUP_ATHKAR
            )
        }
        receiver.onReceive(context, intent)
        assertTrue(athkarStopped)
        com.example.data.services.AdhanReminderStopReceiver.onAthkarStopRequested = null
    }

    @Test
    fun `test background reader controller builds playable segments for sunnah stories and islamic info`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = com.example.data.local.AppPreferences(context)
        val audioMgr = com.example.data.services.AudioPlayerManager(context)
        val voiceMgr = com.example.data.services.SmartVoiceManager(context)
        val controller = com.example.data.services.BackgroundReaderController(
            context = context,
            appPreferences = prefs,
            smartVoiceManager = voiceMgr,
            audioPlayerManager = audioMgr
        )

        val hadiths = com.example.data.local.IslamicRepository().getSunnahHadiths().take(2)
        val hadithItems = hadiths.toHadithReaderItems()
        controller.openQueue(hadithItems, startIndex = 0, autoPlay = false)
        val stHadith = controller.state.value
        assertEquals(com.example.data.models.ReaderContentDomain.ISLAMIC_INFO, stHadith.domain)
        assertTrue(stHadith.segments.isNotEmpty())
        assertTrue(stHadith.segments.any { it.contains(hadiths.first().textAr.take(20)) })

        val prophetItems = com.example.data.local.FullChroniclesData.completeProphetStories.take(1).toProphetReaderItems()
        controller.openQueue(prophetItems, startIndex = 0, autoPlay = false)
        assertTrue(controller.state.value.segments.isNotEmpty())
        assertEquals(com.example.data.models.ReaderContentDomain.STORIES, controller.state.value.domain)

        val pillarItems = com.example.data.local.PillarsAndPrayersData.islamPillars.take(1).toPillarReaderItems("أركان الإسلام")
        controller.openQueue(pillarItems, startIndex = 0, autoPlay = false)
        assertTrue(controller.state.value.segments.isNotEmpty())
        assertEquals(com.example.data.models.ReaderContentDomain.ISLAMIC_INFO, controller.state.value.domain)

        voiceMgr.release()
        audioMgr.release()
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

    @Test
    fun `test creator studio phone reminders add update toggle delete and sound update persistence`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = com.example.data.local.CustomContentManager(context)

        manager.addCreatorReminder(
            titleAr = "تذكير الاستغفار",
            messageAr = "أستغفر الله العظيم وأتوب إليه",
            timeHHmm = "14:30",
            soundNameAr = "ملف صوتي من الهاتف",
            audioUrl = "/data/user/0/com.aistudio.deeni.app/files/custom_audio/snd_test.mp3"
        )
        val created = manager.creatorReminders.value.firstOrNull { it.titleAr == "تذكير الاستغفار" }
        org.junit.Assert.assertNotNull(created)
        assertEquals("14:30", created?.timeHHmm)
        assertEquals(true, created?.isEnabled)

        manager.toggleCreatorReminder(created!!.id, false)
        assertEquals(false, manager.creatorReminders.value.first { it.id == created.id }.isEnabled)

        manager.updateCreatorReminder(
            id = created.id,
            titleAr = "تذكير الضحى",
            messageAr = "وقت صلاة الضحى",
            timeHHmm = "09:15",
            soundNameAr = "صوت معدّل",
            audioUrl = "/data/user/0/com.aistudio.deeni.app/files/custom_audio/snd_updated.mp3",
            isEnabled = true
        )
        val updated = manager.creatorReminders.value.first { it.id == created.id }
        assertEquals("تذكير الضحى", updated.titleAr)
        assertEquals("09:15", updated.timeHHmm)
        assertEquals(true, updated.isEnabled)

        val reloadedManager = com.example.data.local.CustomContentManager(context)
        assertTrue(reloadedManager.creatorReminders.value.any { it.id == created.id && it.titleAr == "تذكير الضحى" })

        manager.deleteCreatorReminder(created.id)
        org.junit.Assert.assertFalse(manager.creatorReminders.value.any { it.id == created.id })

        manager.updateSound(
            id = "raw_salawat_muhammad",
            name = "صلاة على النبي معدلة",
            description = "وصف معدل لصوت الصلاة على النبي",
            audioUrl = "/data/user/0/com.aistudio.deeni.app/files/custom_audio/snd_salawat.mp3",
            category = "salawat"
        )
        val editedSound = manager.adhanAudios.value.first { it.id == "raw_salawat_muhammad" }
        assertEquals("صلاة على النبي معدلة", editedSound.nameAr)
        assertEquals("/data/user/0/com.aistudio.deeni.app/files/custom_audio/snd_salawat.mp3", editedSound.audioUrl)
    }

    @Test
    fun `test home hero banner preferences default kaaba presets and custom file path`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = com.example.data.local.AppPreferences(context)

        assertEquals("kaaba", prefs.homeHeroBannerType.value)
        assertEquals("", prefs.homeHeroCustomPath.value)

        prefs.setHomeHeroBannerType("nabawi")
        assertEquals("nabawi", prefs.homeHeroBannerType.value)

        prefs.setHomeHeroBannerType("aqsa")
        assertEquals("aqsa", prefs.homeHeroBannerType.value)

        prefs.setHomeHeroBannerType("invalid_preset")
        assertEquals("kaaba", prefs.homeHeroBannerType.value)

        prefs.setHomeHeroCustomPath("/tmp/custom_mosque.jpg")
        assertEquals("/tmp/custom_mosque.jpg", prefs.homeHeroCustomPath.value)
        assertEquals("custom_file", prefs.homeHeroBannerType.value)
    }
}
