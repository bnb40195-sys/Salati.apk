package com.example

import com.example.data.local.AsmaulHusnaData
import com.example.data.local.CountryCitiesCatalog
import com.example.data.local.DailyInspirationDataset
import com.example.data.local.DailyInspirationType
import com.example.data.local.ExtendedAthkarDataset
import com.example.data.local.HajjUmrahDataset
import com.example.data.local.IslamicDataset
import com.example.data.local.IslamicKnowledgeData
import com.example.data.local.PillarsAndPrayersData
import com.example.data.local.ProphetMiraclesData
import com.example.data.local.QuranStoriesData
import com.example.data.local.RuqyahData
import com.example.data.local.SahabaStoriesData
import com.example.data.local.WorldContinent
import com.example.data.local.WorldCountriesDataset
import com.example.data.models.*
import com.example.data.services.DigitFormatter
import com.example.data.services.PrayerTimeCalculator
import com.example.data.services.WeatherService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DeeniNewFeaturesTest {

    @Test
    fun sahabaStoriesDataset_contains44UniqueValidEntries() {
        val sahaba = SahabaStoriesData.sahabaStories
        assertEquals(44, sahaba.size)
        assertEquals(44, sahaba.map { it.id }.toSet().size)
        assertEquals(44, sahaba.map { it.titleAr }.toSet().size)
        assertEquals("أبو بكر الصديق", sahaba.first().titleAr)
        assertEquals("مصعب بن عمير - أول سفراء الاسلام.", sahaba.last().titleAr)
        assertTrue(sahaba.any { it.titleAr == "الطفيل بن عمرو الدوسري - الفطرة الراشدة" })
        assertTrue(sahaba.all {
            it.titleAr.isNotBlank() &&
                it.categoryTagAr.isNotBlank() &&
                it.summaryAr.isNotBlank() &&
                it.fullStoryAr.isNotBlank() &&
                it.lessonsAr.isNotBlank() &&
                it.sourceAr.isNotBlank()
        })
    }

    @Test
    fun quranStoriesDataset_contains24UniqueValidEntries() {
        val quran = QuranStoriesData.quranStories
        assertEquals(24, quran.size)
        assertEquals(24, quran.map { it.id }.toSet().size)
        assertEquals(24, quran.map { it.titleAr }.toSet().size)
        assertEquals("قصة اصحاب الكهف", quran.first().titleAr)
        assertEquals("قصة لقمان", quran.last().titleAr)
        assertTrue(quran.all {
            it.titleAr.isNotBlank() &&
                it.categoryTagAr.isNotBlank() &&
                it.summaryAr.isNotBlank() &&
                it.fullStoryAr.isNotBlank() &&
                it.lessonsAr.isNotBlank() &&
                it.sourceAr.isNotBlank()
        })
    }

    @Test
    fun worldCountriesDataset_has194UniqueSovereignCountriesAcross6Continents() {
        val countries = WorldCountriesDataset.countries
        assertEquals("Total countries must be exactly 194", 194, countries.size)

        val uniqueIds = countries.map { it.id }.toSet()
        assertEquals("Country IDs must be unique", 194, uniqueIds.size)

        val uniqueEnglishNames = countries.map { it.nameEn }.toSet()
        assertEquals("Country English names must be unique", 194, uniqueEnglishNames.size)

        assertEquals(47, countries.count { it.continent == WorldContinent.ASIA })
        assertEquals(54, countries.count { it.continent == WorldContinent.AFRICA })
        assertEquals(44, countries.count { it.continent == WorldContinent.EUROPE })
        assertEquals(23, countries.count { it.continent == WorldContinent.NORTH_AMERICA })
        assertEquals(12, countries.count { it.continent == WorldContinent.SOUTH_AMERICA })
        assertEquals(14, countries.count { it.continent == WorldContinent.OCEANIA })
        assertEquals(0, countries.count { it.continent == WorldContinent.ALL })
    }

    @Test
    fun worldCountries_calculatePrayerTimesValidForAll194Countries() {
        for (c in WorldCountriesDataset.countries) {
            val times = PrayerTimeCalculator.calculatePrayerTimes(
                latitude = c.latitude,
                longitude = c.longitude,
                method = c.calcMethod,
                cityName = c.capitalAr,
                countryName = c.nameAr,
                timeZoneId = c.timeZoneId
            )
            assertTrue("${c.nameEn}: fajr < sunrise", times.fajr < times.sunrise)
            assertTrue("${c.nameEn}: sunrise < dhuhr", times.sunrise < times.dhuhr)
            assertTrue("${c.nameEn}: dhuhr < asr", times.dhuhr < times.asr)
            assertTrue("${c.nameEn}: asr < maghrib", times.asr < times.maghrib)
            assertTrue("${c.nameEn}: maghrib < isha", times.maghrib < times.isha)

            val cityLoc = c.toCityLocation()
            assertEquals(c.capitalAr, cityLoc.nameAr)
            assertEquals(c.nameAr, cityLoc.countryAr)
        }
    }

    @Test
    fun worldCountries_computeOfflineWeatherValidForAllCountries() {
        val temps = WorldCountriesDataset.countries.map { c ->
            val info = WeatherService.computeOfflineWeatherEstimate(
                latitude = c.latitude,
                longitude = c.longitude,
                timeZoneId = c.timeZoneId
            )
            assertTrue(info.temperatureC in -10.0..52.0)
            assertTrue(info.conditionAr.isNotBlank())
            info.temperatureC
        }
        assertTrue("Countries across zones must produce distinct temperatures", temps.toSet().size > 5)
    }

    @Test
    fun hajjUmrahDataset_stepsChecklistAndDuasAreValid() {
        assertEquals(16, HajjUmrahDataset.hajjSteps.size)
        assertEquals(11, HajjUmrahDataset.umrahSteps.size)
        assertEquals(13, HajjUmrahDataset.packingChecklist.size)
        assertTrue(HajjUmrahDataset.ritualDuas.isNotEmpty())
        assertTrue(HajjUmrahDataset.hajjSteps.all { it.titleAr.isNotBlank() && it.descriptionAr.isNotBlank() && it.duaAr.isNotBlank() })
        assertTrue(HajjUmrahDataset.umrahSteps.all { it.titleAr.isNotBlank() && it.descriptionAr.isNotBlank() && it.duaAr.isNotBlank() })
    }

    @Test
    fun dailyInspirationDataset_all4TypesPopulatedAndTodayItemResolves() {
        for (type in DailyInspirationType.values()) {
            val list = DailyInspirationDataset.getListForType(type)
            assertTrue("${type.name} list should not be empty", list.isNotEmpty())
            val today = DailyInspirationDataset.getTodayItem(type)
            assertNotNull(today)
            assertEquals(type, today.type)
            assertTrue(today.textAr.isNotBlank())
            assertTrue(today.referenceAr.isNotBlank())
        }
    }

    @Test
    fun extendedAthkarDataset_sleepWakeupAndTimedCategoriesValid() {
        assertTrue(ExtendedAthkarDataset.sleepAdhkarList.isNotEmpty())
        assertTrue(ExtendedAthkarDataset.wakeupAdhkarList.isNotEmpty())
        assertEquals(12, ExtendedAthkarDataset.timedCategories.size)
        assertTrue(ExtendedAthkarDataset.additionalAdhkar.isNotEmpty())
        assertTrue(ExtendedAthkarDataset.structuredSections.isNotEmpty())
    }

    @Test
    fun digitFormatter_formatsWesternAndEasternCorrectly() {
        val sample = "الفجر ٠٥:٢٠ - شوط ١ من ٧ - 194 دولة"
        assertEquals("الفجر 05:20 - شوط 1 من 7 - 194 دولة", DigitFormatter.format(sample, "western"))
        assertEquals("الفجر ٠٥:٢٠ - شوط ١ من ٧ - ١٩٤ دولة", DigitFormatter.format(sample, "eastern"))
        assertEquals("1234567890", DigitFormatter.format("١٢٣٤٥٦٧٨٩٠", "western"))
        assertEquals("١٢٣٤٥٦٧٨٩٠", DigitFormatter.format("1234567890", "eastern"))
        assertFalse(DigitFormatter.format("1234", "western").contains('١'))
    }

    @Test
    fun pillarsAndPrayersData_has5PillarsAnd12PrayersAllValid() {
        val pillars = PillarsAndPrayersData.islamPillars
        assertEquals(5, pillars.size)
        assertEquals(5, pillars.map { it.id }.toSet().size)
        assertEquals("الشهادة", pillars.first().titleAr)
        assertEquals("الحج", pillars.last().titleAr)
        assertTrue(pillars.all {
            it.titleAr.isNotBlank() &&
                it.subtitleAr.isNotBlank() &&
                it.definitionAr.isNotBlank() &&
                it.evidenceAr.isNotBlank() &&
                it.conditionsAndPillarsAr.isNotBlank() &&
                it.practicalGuidanceAr.isNotBlank()
        })

        val prayers = PillarsAndPrayersData.prayerDefinitions
        assertEquals(12, prayers.size)
        assertEquals(12, prayers.map { it.id }.toSet().size)
        assertEquals("صلاة الفجر", prayers.first().titleAr)
        assertEquals("صلاة التراويح فى رمضان", prayers.last().titleAr)
        assertTrue(prayers.all {
            it.titleAr.isNotBlank() &&
                it.rulingAr.isNotBlank() &&
                it.rakaatAr.isNotBlank() &&
                it.timeAr.isNotBlank() &&
                it.definitionAndVirtueAr.isNotBlank() &&
                it.howToPerformAr.isNotBlank() &&
                it.specialSupplicationAr.isNotBlank() &&
                it.sourceAr.isNotBlank()
        })
    }

    @Test
    fun prophetMiraclesData_coversAll25ProphetsWithValidMiracles() {
        val miracles = ProphetMiraclesData.allProphetMiracles
        assertEquals(25, miracles.size)
        assertEquals(25, miracles.map { it.prophetId }.toSet().size)
        assertEquals("adam", miracles.first().prophetId)
        assertEquals("muhammad", miracles.last().prophetId)
        assertTrue(miracles.all {
            it.prophetNameAr.isNotBlank() &&
                it.titleAr.isNotBlank() &&
                it.miraclesList.isNotEmpty() &&
                it.miraclesList.all { m -> m.isNotBlank() } &&
                it.quranEvidenceAr.isNotBlank() &&
                it.lessonsAr.isNotBlank()
        })

        for (prophet in IslamicKnowledgeData.prophetStories) {
            val found = ProphetMiraclesData.getMiraclesForProphet(prophet.id)
            assertNotNull("Missing miracles entry for prophet ${prophet.id}", found)
        }
    }

    @Test
    fun countryCitiesCatalog_has54IslamicFullCitiesAnd140ForeignLimitedCities() {
        val all = CountryCitiesCatalog.allCountries
        val islamic = CountryCitiesCatalog.islamicCountries
        val foreign = CountryCitiesCatalog.foreignCountries

        assertEquals(194, all.size)
        assertEquals(54, islamic.size)
        assertEquals(140, foreign.size)

        for (country in islamic) {
            assertTrue(
                "Islamic country ${country.nameEn} should have full city list (>= 6), got ${country.cities.size}",
                country.cities.size >= 6
            )
            assertTrue(
                "getCitiesForCountry(${country.id}) mismatch",
                CountryCitiesCatalog.getCitiesForCountry(country.id).size == country.cities.size
            )
        }

        for (country in foreign) {
            assertTrue(
                "Foreign country ${country.nameEn} must have strictly 4 or 5 cities, got ${country.cities.size}",
                country.cities.size in 4..5
            )
            assertTrue(
                "getCitiesForCountry(${country.id}) mismatch",
                CountryCitiesCatalog.getCitiesForCountry(country.id).size in 4..5
            )
        }

        // Verify valid prayer times calculation on sample Islamic and foreign cities
        val sampleCities = listOfNotNull(
            CountryCitiesCatalog.getCitiesForCountry("sa").firstOrNull(),
            CountryCitiesCatalog.getCitiesForCountry("fr").firstOrNull()
        )
        assertEquals(2, sampleCities.size)
        for (city in sampleCities) {
            val times = PrayerTimeCalculator.calculatePrayerTimes(
                latitude = city.latitude,
                longitude = city.longitude,
                cityName = city.nameAr,
                countryName = city.countryAr
            )
            assertTrue(times.fajr < times.sunrise && times.sunrise < times.dhuhr && times.dhuhr < times.maghrib)
        }
    }

    @Test
    fun asmaulHusnaData_containsAll99UniqueNamesWithExplanations() {
        val names = AsmaulHusnaData.names
        assertEquals(99, names.size)
        assertEquals(99, names.map { it.id }.toSet().size)
        assertEquals(99, names.map { it.nameAr }.toSet().size)
        assertEquals((1..99).toList(), names.map { it.orderNumber })
        assertTrue(names.all {
            it.nameAr.isNotBlank() &&
                it.meaningAr.isNotBlank() &&
                it.explanationAr.isNotBlank() &&
                it.evidenceAr.isNotBlank() &&
                it.invocationBenefitAr.isNotBlank()
        })
    }

    @Test
    fun ruqyahData_containsValidCategorizedEntries() {
        val items = RuqyahData.items
        assertTrue(items.size >= 10)
        assertEquals(items.size, items.map { it.id }.toSet().size)
        assertTrue(items.all {
            it.titleAr.isNotBlank() &&
                it.categoryAr in RuqyahData.categories &&
                it.textAr.isNotBlank() &&
                it.repeatCount >= 1 &&
                it.explanationAndBenefitAr.isNotBlank() &&
                it.sourceAr.isNotBlank()
        })
    }

    @Test
    fun imanPillars_containsAll6UniqueValidPillars() {
        val imanPillars = PillarsAndPrayersData.imanPillars
        assertEquals(6, imanPillars.size)
        assertEquals(6, imanPillars.map { it.id }.toSet().size)
        assertEquals("الإيمان بالله تعالى", imanPillars.first().titleAr)
        assertEquals("الإيمان بالقدر خيره وشره", imanPillars.last().titleAr)
        assertTrue(imanPillars.all {
            it.titleAr.isNotBlank() &&
                it.subtitleAr.isNotBlank() &&
                it.definitionAr.isNotBlank() &&
                it.evidenceAr.isNotBlank() &&
                it.conditionsAndPillarsAr.isNotBlank() &&
                it.practicalGuidanceAr.isNotBlank()
        })
    }

    @Test
    fun alertSoundsCatalog_hasSpecialOccasionsAndFastingAlarms() {
        val occasions = com.example.data.local.AlertSoundsCatalog.getDefaultSpecialOccasions()
        assertEquals(7, occasions.size)
        assertEquals(7, occasions.map { it.id }.toSet().size)
        assertTrue(occasions.all {
            it.titleAr.isNotBlank() &&
                it.dateDescAr.isNotBlank() &&
                it.soundId.isNotBlank()
        })

        val fasting = com.example.data.local.AlertSoundsCatalog.getDefaultFastingAlarms()
        assertTrue(fasting.size >= 10)
        assertEquals(fasting.size, fasting.map { it.id }.toSet().size)
        val builtIn = com.example.data.local.AlertSoundsCatalog.builtInAlertSounds
        assertEquals(8, builtIn.size)
        assertTrue(builtIn.all { it.id.startsWith("raw_") })
        assertTrue(builtIn.none { it.id.startsWith("tts_") || it.id.startsWith("chime_") || it.id.startsWith("adhan_reminder_") })
        assertEquals("raw_adhan_complete", com.example.data.local.AlertSoundsCatalog.normalizeSoundId("adhan_reminder_makkah"))
        assertEquals("raw_adhan_fajr_afasy", com.example.data.local.AlertSoundsCatalog.normalizeSoundId("adhan_reminder_ayah"))
        assertEquals("raw_salawat_muhammad", com.example.data.local.AlertSoundsCatalog.normalizeSoundId("salawat_nabawi"))
        assertEquals("raw_athkar_wakeup", com.example.data.local.AlertSoundsCatalog.normalizeSoundId("athkar_morning_voice"))
    }

    @Test
    fun abdelazizSuhaim_removedFromAllDatasetsAndDefaultQaris() {
        val warshQaris = com.example.data.local.QuranRiwayahsDataset.getRecitersForRiwayah("warsh")
        assertTrue(
            "Abdulaziz Suhaim must be removed from Warsh reciters",
            warshQaris.none { it.id == "abdelaziz_suhaim" || it.nameAr.contains("عبد العزيز سحيم") }
        )

        val allDefault = com.example.data.local.QuranRiwayahsDataset.getAllDefaultQaris()
        assertTrue(
            "All default qaris must exclude Abdulaziz Suhaim",
            allDefault.none { it.id == "abdelaziz_suhaim" || it.nameAr.contains("عبد العزيز سحيم") }
        )
        assertEquals(allDefault.size, allDefault.map { it.id }.toSet().size)

        val islamicQaris = com.example.data.local.IslamicDataset.qaris
        assertTrue(
            "IslamicDataset.qaris must exclude Abdulaziz Suhaim",
            islamicQaris.none { it.id == "abdelaziz_suhaim" || it.nameAr.contains("عبد العزيز سحيم") }
        )
    }

    @Test
    fun adhanReminderStopConstants_areValidAndCallbackClearable() {
        assertEquals(1004, com.example.data.services.PrayerNotificationManager.NOTIFICATION_ID_ADHAN_REMINDER)
        assertEquals(
            "com.example.ACTION_STOP_ADHAN_REMINDER",
            com.example.data.services.PrayerNotificationManager.ACTION_STOP_ADHAN_REMINDER
        )
        var stopped = false
        com.example.data.services.AdhanReminderStopReceiver.onStopRequested = { stopped = true }
        com.example.data.services.AdhanReminderStopReceiver.onStopRequested?.invoke()
        assertTrue(stopped)
        com.example.data.services.AdhanReminderStopReceiver.onStopRequested = null
    }

    @Test
    fun readerVoicesCatalog_removesBadrAndAddsQuranOnlyReciters() {
        val defaultVoice = com.example.data.models.ReaderVoicesCatalog.getVoiceById(
            com.example.data.models.ReaderVoicesCatalog.DEFAULT_VOICE_ID
        )
        assertEquals("mishary_alafasy", defaultVoice.id)
        assertEquals("مشاري العفاسي", defaultVoice.shortChipNameAr)
        assertTrue(defaultVoice.nameAr.contains("العفاسي"))

        val voices = com.example.data.models.ReaderVoicesCatalog.voices
        assertTrue(voices.size >= 18)
        assertEquals(voices.size, voices.map { it.id }.toSet().size)
        assertTrue(voices.none { it.id == "hamad_durayhim" || it.nameAr.contains("حمد الدريهم") })
        assertTrue(voices.none { it.id == "badr_alnufais" || it.nameAr.contains("بدر النفيس") })
        assertTrue(voices.none { it.id.startsWith("narrator_") })
        assertTrue(voices.none { it.nameAr.contains("روبوت") || it.subtitleAr.contains("روبوت") })
        assertTrue(voices.any { it.everyAyahFolder != null })
        assertTrue(voices.none { it.id == "abdelaziz_suhaim" || it.nameAr.contains("عبد العزيز سحيم") })

        val quranOnlyIds = listOf(
            "hudhaify_quran",
            "sudais_quran",
            "husary_quran",
            "basit_quran",
            "shatri_quran",
            "juhany_quran",
            "muhammad_jibril_quran",
            "ali_jaber_quran",
            "tablawi_quran",
            "khalifa_tunaiji_quran",
            "abdullah_matroud_quran",
            "mahmoud_albanna_quran",
            "mustafa_ismail_quran",
            "akram_alaqmi_quran",
            "muhsin_qasim_quran"
        )
        quranOnlyIds.forEach { quranId ->
            val v = voices.find { it.id == quranId }
            assertNotNull("Expected Quran-only reciter $quranId", v)
            assertTrue("$quranId must support Quran", v?.supportsQuran == true)
            assertFalse("$quranId must ONLY be in Quran section", v?.supportsNonQuranContent ?: true)
        }

        val quranVoices = com.example.data.models.ReaderVoicesCatalog.voicesForContext(
            domain = null,
            isQuranContent = true
        )
        assertTrue(quranVoices.none { it.id == "badr_alnufais" })
        assertTrue(quranVoices.none { it.id == "abdelaziz_suhaim" })
        quranOnlyIds.forEach { quranId ->
            assertTrue("Quran context must include $quranId", quranVoices.any { it.id == quranId })
        }

        val effectiveForDeletedBadr = com.example.data.models.ReaderVoicesCatalog.resolveEffectiveVoiceForItem(
            voiceId = "badr_alnufais",
            item = com.example.data.models.ReaderPlayableItem(
                id = "quran_test",
                domain = com.example.data.models.ReaderContentDomain.ATHKAR,
                categoryTitleAr = "تلاوة",
                textAr = "قل هو الله أحد",
                surahNumber = 112,
                ayahNumbers = listOf(1)
            )
        )
        assertEquals("mishary_alafasy", effectiveForDeletedBadr.id)

        val infoVoices = com.example.data.models.ReaderVoicesCatalog.voicesForContext(
            domain = com.example.data.models.ReaderContentDomain.ISLAMIC_INFO,
            isQuranContent = false
        )
        assertTrue(infoVoices.none { it.id == "badr_alnufais" })
        assertTrue(infoVoices.none { it.id == "abdelaziz_suhaim" })
        quranOnlyIds.forEach { quranId ->
            assertTrue("Non-Quran info context must NOT include $quranId", infoVoices.none { it.id == quranId })
        }
        assertTrue(infoVoices.any { it.id == "ibrahim_jibreen" })
        assertTrue(infoVoices.any { it.id == "omar_alarabi" })
        assertTrue(infoVoices.any { it.id == "salah_budair" })
        assertTrue(infoVoices.any { it.id == "saud_shuraim_narration" })
        assertTrue(infoVoices.any { it.id == "ahmed_alajmi_narration" })
        assertTrue(infoVoices.any { it.id == "muhammad_ayyub_narration" })

        val storiesVoices = com.example.data.models.ReaderVoicesCatalog.voicesForContext(
            domain = com.example.data.models.ReaderContentDomain.STORIES,
            isQuranContent = false
        )
        assertTrue(storiesVoices.none { it.id == "badr_alnufais" })
        quranOnlyIds.forEach { quranId ->
            assertTrue("Stories context must NOT include $quranId", storiesVoices.none { it.id == quranId })
        }
        assertTrue(storiesVoices.any { it.id == "ahmed_alajmi_narration" })
        assertTrue(storiesVoices.any { it.id == "muhammad_ayyub_narration" })

        val expandedQariIds = listOf(
            "fares_abbad", "nasser_alqatami", "shuraim",
            "hudhaify", "shatri", "juhany", "saad_ghamdi", "muhammad_ayyub"
        )
        val allQaris = com.example.data.local.QuranRiwayahsDataset.getAllDefaultQaris()
        expandedQariIds.forEach { qId ->
            assertTrue("Expanded Qaris dataset must include $qId", allQaris.any { it.id == qId })
        }

        assertTrue(com.example.ui.screens.QuranHubSection.entries.none { it.name == "SMART_RECITATION" })
    }

    @Test
    fun readerBackgroundsAndFontsCatalog_containExpectedPresetsAndCustomPhoto() {
        val presets = com.example.data.models.ReaderBackgroundsCatalog.presets
        assertTrue(presets.size >= 8)
        assertEquals(presets.size, presets.map { it.id }.toSet().size)
        assertTrue(presets.any { it.id == "sunset_lavender" })
        assertTrue(presets.any { it.id == "emerald_lantern" })
        assertTrue(presets.any { it.id == "oled_black" })
        assertTrue(presets.any { it.id == "twilight_mosque" })
        assertTrue(presets.any { it.id == "starry_desert" })

        val custom = com.example.data.models.ReaderBackgroundsCatalog.getPresetOrDefault(
            com.example.data.models.ReaderBackgroundsCatalog.CUSTOM_PHOTO_ID
        )
        assertEquals(
            com.example.data.models.ReaderBackgroundType.CUSTOM_GALLERY_PHOTO,
            custom.type
        )

        val fontPresets = com.example.data.models.ReaderFontsCatalog.presets
        assertTrue(fontPresets.size >= 5)
        assertEquals(fontPresets.size, fontPresets.map { it.id }.toSet().size)
        assertTrue(fontPresets.any { it.id == "amiri" })
        assertTrue(fontPresets.any { it.id == "noto_naskh" })
        assertTrue(fontPresets.any { it.id == "cairo" })
        assertTrue(fontPresets.any { it.id == "tajawal" })
        assertTrue(fontPresets.any { it.id == "default" })
    }

    @Test
    fun arabicReaderFormatter_detectsDivineWordsSegmentsAndQuranMapping() {
        assertTrue(com.example.data.models.ArabicReaderFormatter.isDivineOrSacredWord("اللَّهُ"))
        assertTrue(com.example.data.models.ArabicReaderFormatter.isDivineOrSacredWord("إِلَٰهَ") || com.example.data.models.ArabicReaderFormatter.isDivineOrSacredWord("إِلَهَ"))
        assertTrue(com.example.data.models.ArabicReaderFormatter.isDivineOrSacredWord("الْحَيُّ"))
        assertTrue(com.example.data.models.ArabicReaderFormatter.isDivineOrSacredWord("الْعَلِيُّ"))

        val sampleAyah = "اللَّهُ لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ"
        val spans = com.example.data.models.ArabicReaderFormatter.computeWordSpans(sampleAyah)
        assertTrue(spans.any { it.isDivineKeyword && it.text.contains("اللَّهُ") })
        assertTrue(spans.any { it.isDivineKeyword && it.text.contains("الْحَيُّ") })

        val mapping = com.example.data.models.ArabicReaderFormatter.detectQuranicAyahMapping(sampleAyah)
        assertEquals(2 to listOf(255), mapping)

        val ikhlasMap = com.example.data.models.ArabicReaderFormatter.detectQuranicAyahMapping("قُلْ هُوَ اللَّهُ أَحَدٌ")
        assertEquals(112 to listOf(1, 2, 3, 4), ikhlasMap)

        val longStory = (1..30).joinToString(" ") { "كلمة_طويلة_$it." }
        val segs = com.example.data.models.ArabicReaderFormatter.splitIntoPlayableSegments(longStory, maxChars = 120)
        assertTrue(segs.size >= 2)
        assertTrue(segs.all { it.length <= 120 })
    }

    @Test
    fun readerDomainMappers_mapAthkarProphetsBattlesAndIslamicInfoProperly() {
        val athkarMapped = com.example.data.local.FullAthkarDataset.morningAdhkar.take(3).toReaderPlayableItems(
            categoryTitleAr = "أذكار الصباح",
            domain = com.example.data.models.ReaderContentDomain.ATHKAR
        )
        assertEquals(3, athkarMapped.size)
        assertTrue(athkarMapped.all { it.domain == com.example.data.models.ReaderContentDomain.ATHKAR })

        val prophetsMapped = com.example.data.local.FullChroniclesData.completeProphetStories.take(4).toProphetReaderItems()
        assertEquals(4, prophetsMapped.size)
        assertTrue(prophetsMapped.all { it.domain == com.example.data.models.ReaderContentDomain.STORIES && it.textAr.isNotBlank() })
        assertTrue(prophetsMapped.any { item -> item.extraSections.any { it.first.contains("المعجزات") } })
        assertTrue(prophetsMapped.any { item -> item.extraSections.any { it.first.contains("الشواهد القرآنية") } })

        val sahabaMapped = SahabaStoriesData.sahabaStories.take(2).toStoryReaderItems("قصص الصحابة")
        assertEquals(2, sahabaMapped.size)

        val pillarsMapped = PillarsAndPrayersData.islamPillars.toPillarReaderItems("أركان الإسلام")
        assertEquals(5, pillarsMapped.size)
        assertTrue(pillarsMapped.all { it.extraSections.isNotEmpty() })

        val prayersMapped = PillarsAndPrayersData.prayerDefinitions.toPrayerDefReaderItems()
        assertTrue(prayersMapped.isNotEmpty())
        assertTrue(prayersMapped.all { it.extraSections.isNotEmpty() })

        val asmaMapped = AsmaulHusnaData.names.take(5).toAsmaReaderItems()
        assertEquals(5, asmaMapped.size)

        val ruqyahMapped = RuqyahData.items.take(4).toRuqyahReaderItems()
        assertEquals(4, ruqyahMapped.size)
        assertTrue(ruqyahMapped.all { it.domain == com.example.data.models.ReaderContentDomain.ISLAMIC_INFO })

        val battlesSample = com.example.data.local.IslamicKnowledgeData.battles.take(3)
        val battlesMapped = battlesSample.toBattleReaderItems()
        assertEquals(3, battlesMapped.size)
        assertTrue(battlesMapped.all { it.domain == com.example.data.models.ReaderContentDomain.ISLAMIC_INFO && it.textAr.isNotBlank() })
        assertTrue(battlesMapped.any { item -> item.extraSections.isNotEmpty() })

        val hadithsSample = com.example.data.local.IslamicRepository().getSunnahHadiths().take(5)
        val hadithMapped = hadithsSample.toHadithReaderItems()
        assertEquals(5, hadithMapped.size)
        assertTrue(hadithMapped.all { it.domain == com.example.data.models.ReaderContentDomain.ISLAMIC_INFO && it.textAr.isNotBlank() })
        assertTrue(hadithMapped.any { item -> item.extraSections.any { it.first.contains("الشرح") } })

        val inventionsSample = com.example.data.local.IslamicKnowledgeData.inventions.take(4)
        val inventionsMapped = inventionsSample.toInventionReaderItems()
        assertEquals(4, inventionsMapped.size)
        assertTrue(inventionsMapped.all { it.domain == com.example.data.models.ReaderContentDomain.ISLAMIC_INFO && it.textAr.isNotBlank() })
        assertTrue(inventionsMapped.any { item -> item.extraSections.isNotEmpty() })

        assertEquals(
            "custom_snd_12345678",
            com.example.data.local.AlertSoundsCatalog.normalizeSoundId("custom_snd_12345678")
        )
    }

    @Test
    fun offlineWeather_variesDynamicallyAcrossHoursMinutesAndSeasons() {
        val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("Asia/Riyadh")).apply {
            set(2026, java.util.Calendar.JULY, 15, 5, 15, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val dawnInfo = WeatherService.computeOfflineWeatherEstimate(
            latitude = 24.7136,
            longitude = 46.6753,
            timeZoneId = "Asia/Riyadh",
            nowMillis = cal.timeInMillis
        )

        cal.set(java.util.Calendar.HOUR_OF_DAY, 8)
        cal.set(java.util.Calendar.MINUTE, 10)
        val morningA = WeatherService.computeOfflineWeatherEstimate(
            latitude = 24.7136,
            longitude = 46.6753,
            timeZoneId = "Asia/Riyadh",
            nowMillis = cal.timeInMillis
        )

        cal.set(java.util.Calendar.MINUTE, 50)
        val morningB = WeatherService.computeOfflineWeatherEstimate(
            latitude = 24.7136,
            longitude = 46.6753,
            timeZoneId = "Asia/Riyadh",
            nowMillis = cal.timeInMillis
        )

        cal.set(java.util.Calendar.HOUR_OF_DAY, 14)
        cal.set(java.util.Calendar.MINUTE, 45)
        val afternoonInfo = WeatherService.computeOfflineWeatherEstimate(
            latitude = 24.7136,
            longitude = 46.6753,
            timeZoneId = "Asia/Riyadh",
            nowMillis = cal.timeInMillis
        )

        cal.set(2026, java.util.Calendar.JANUARY, 15, 14, 45, 0)
        val winterAfternoon = WeatherService.computeOfflineWeatherEstimate(
            latitude = 24.7136,
            longitude = 46.6753,
            timeZoneId = "Asia/Riyadh",
            nowMillis = cal.timeInMillis
        )

        assertTrue(
            "Afternoon temperature (${afternoonInfo.temperatureC}) must significantly exceed dawn (${dawnInfo.temperatureC})",
            afternoonInfo.temperatureC > dawnInfo.temperatureC + 3.0
        )
        assertTrue(
            "Minute-by-minute temperature should progress from 08:10 (${morningA.temperatureC}) to 08:50 (${morningB.temperatureC})",
            morningB.temperatureC > morningA.temperatureC
        )
        assertTrue(
            "July temperature (${afternoonInfo.temperatureC}) must exceed January (${winterAfternoon.temperatureC})",
            afternoonInfo.temperatureC > winterAfternoon.temperatureC + 5.0
        )
        assertTrue(dawnInfo.temperatureC in -10.0..52.0)
        assertTrue(afternoonInfo.temperatureC in -10.0..52.0)
    }

    @Test
    fun offlineWeather_interpolatesSavedHourlyForecastLinearly() {
        val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("Asia/Riyadh")).apply {
            set(2026, java.util.Calendar.JULY, 15, 12, 30, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val interp = WeatherService.interpolateHourlyArrays(
            times = listOf("2026-07-15T12:00", "2026-07-15T13:00"),
            temps = listOf(20.0, 24.0),
            hums = listOf(50, 70),
            codes = listOf(0, 2),
            winds = listOf(10.0, 18.0),
            tzId = "Asia/Riyadh",
            latitude = 24.7136,
            longitude = 46.6753,
            nowMillis = cal.timeInMillis
        )
        assertNotNull(interp)
        assertEquals(22.0, interp!!.temperatureC, 0.1)
        assertEquals(60, interp.humidityPercent)
        assertEquals(14.0, interp.windSpeedKmh, 0.1)
    }

    @Test
    fun offlineAudioCacheManager_formatsNamesAndParsesUrlsProperly() {
        assertEquals("001.mp3", com.example.data.services.OfflineAudioCacheManager.surahFileName(1))
        assertEquals("114.mp3", com.example.data.services.OfflineAudioCacheManager.surahFileName(114))
        assertEquals("002255.mp3", com.example.data.services.OfflineAudioCacheManager.ayahFileName(2, 255))

        val parsed = com.example.data.services.OfflineAudioCacheManager.parseEveryAyahUrl(
            "https://everyayah.com/data/Alafasy_128kbps/002255.mp3"
        )
        assertNotNull(parsed)
        assertEquals("Alafasy_128kbps", parsed?.first)
        assertEquals(2, parsed?.second)
        assertEquals(255, parsed?.third)

        assertEquals("0 م.ب", com.example.data.services.OfflineAudioCacheManager.formatStorageSize(0L))
        assertTrue(com.example.data.services.OfflineAudioCacheManager.formatStorageSize(2_500_000L).contains("م.ب"))
    }
}

