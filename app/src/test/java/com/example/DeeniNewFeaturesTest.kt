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
import com.example.data.services.CalculationMethod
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
        assertEquals(15, builtIn.size)
        assertTrue(builtIn.all { it.id.startsWith("raw_") })
        assertTrue(builtIn.none { it.id.startsWith("tts_") || it.id.startsWith("chime_") || it.id.startsWith("adhan_reminder_") })
        assertEquals("raw_adhan_complete", com.example.data.local.AlertSoundsCatalog.normalizeSoundId("adhan_reminder_makkah"))
        assertEquals("raw_pre_adhan_ayah_1", com.example.data.local.AlertSoundsCatalog.normalizeSoundId("adhan_reminder_ayah"))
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
    fun readerVoicesCatalog_separatesQuranRecitersFromOfflineRobot() {
        val defaultVoice = com.example.data.models.ReaderVoicesCatalog.getVoiceById(
            com.example.data.models.ReaderVoicesCatalog.DEFAULT_VOICE_ID
        )
        assertEquals("mishary_alafasy", defaultVoice.id)
        assertEquals("مشاري العفاسي", defaultVoice.shortChipNameAr)
        assertTrue(defaultVoice.nameAr.contains("العفاسي"))

        val robotVoice = com.example.data.models.ReaderVoicesCatalog.getVoiceById(
            com.example.data.models.ReaderVoicesCatalog.DEFAULT_NON_QURAN_VOICE_ID
        )
        assertEquals("offline_robot", robotVoice.id)
        assertEquals("روبوت", robotVoice.shortChipNameAr)
        assertFalse(robotVoice.supportsQuran)
        assertTrue(robotVoice.supportsNonQuranContent)

        val voices = com.example.data.models.ReaderVoicesCatalog.voices
        assertTrue(voices.size >= 18)
        assertEquals(voices.size, voices.map { it.id }.toSet().size)
        assertTrue(voices.none { it.id == "hamad_durayhim" || it.nameAr.contains("حمد الدريهم") })
        assertTrue(voices.none { it.id == "badr_alnufais" || it.nameAr.contains("بدر النفيس") })
        assertTrue(voices.none { it.id.startsWith("narrator_") })
        assertTrue(voices.none { it.id == "abdelaziz_suhaim" || it.nameAr.contains("عبد العزيز سحيم") })
        assertTrue(voices.any { it.everyAyahFolder != null })

        val quranOnlyIds = listOf(
            "mishary_alafasy",
            "yasser_dosari",
            "maher_muaiqly",
            "saad_ghamdi",
            "minshawi",
            "nasser_qatami",
            "fares_abbad",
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
        assertTrue(quranVoices.none { it.id == "offline_robot" })
        assertTrue(quranVoices.none { it.id == "badr_alnufais" })
        assertTrue(quranVoices.none { it.id == "abdelaziz_suhaim" })
        quranOnlyIds.forEach { quranId ->
            assertTrue("Quran context must include $quranId", quranVoices.any { it.id == quranId })
        }

        val effectiveForQuranWithRobot = com.example.data.models.ReaderVoicesCatalog.resolveEffectiveVoiceForItem(
            voiceId = "offline_robot",
            item = com.example.data.models.ReaderPlayableItem(
                id = "quran_test",
                domain = com.example.data.models.ReaderContentDomain.ATHKAR,
                categoryTitleAr = "تلاوة",
                textAr = "قل هو الله أحد",
                surahNumber = 112,
                ayahNumbers = listOf(1)
            )
        )
        assertEquals("mishary_alafasy", effectiveForQuranWithRobot.id)

        val nonQuranInfoItem = com.example.data.models.ReaderPlayableItem(
            id = "info_test",
            domain = com.example.data.models.ReaderContentDomain.ISLAMIC_INFO,
            categoryTitleAr = "معلومات إسلامية",
            textAr = "أركان الإسلام خمسة"
        )
        val effectiveForInfo = com.example.data.models.ReaderVoicesCatalog.resolveEffectiveVoiceForItem(
            voiceId = "mishary_alafasy",
            item = nonQuranInfoItem
        )
        assertEquals("offline_robot", effectiveForInfo.id)

        val infoVoices = com.example.data.models.ReaderVoicesCatalog.voicesForContext(
            domain = com.example.data.models.ReaderContentDomain.ISLAMIC_INFO,
            isQuranContent = false
        )
        assertEquals(listOf("offline_robot"), infoVoices.map { it.id })

        val storiesVoices = com.example.data.models.ReaderVoicesCatalog.voicesForContext(
            domain = com.example.data.models.ReaderContentDomain.STORIES,
            isQuranContent = false
        )
        assertEquals(listOf("offline_robot"), storiesVoices.map { it.id })

        val athkarVoices = com.example.data.models.ReaderVoicesCatalog.voicesForContext(
            domain = com.example.data.models.ReaderContentDomain.ATHKAR,
            isQuranContent = false
        )
        assertEquals(listOf("offline_robot"), athkarVoices.map { it.id })

        val allQaris = com.example.data.local.QuranRiwayahsDataset.getAllDefaultQaris()
        assertTrue(
            "Default Qaris dataset must include Sheikh Yasser Al-Dosari",
            allQaris.any { it.id == "yasser_dossari" || it.nameAr.contains("ياسر الدوسري") }
        )

        val expandedQariIds = listOf(
            "fares_abbad", "nasser_alqatami", "shuraim",
            "hudhaify", "shatri", "juhany", "saad_ghamdi", "muhammad_ayyub", "yasser_dossari"
        )
        expandedQariIds.forEach { qId ->
            assertTrue("Expanded Qaris dataset must include $qId", allQaris.any { it.id == qId })
        }

        assertTrue(com.example.ui.screens.QuranHubSection.entries.none { it.name == "SMART_RECITATION" })
    }

    @Test
    fun regionalHijriCalendar_syncsWithCalculationMethodAndCityTimezone() {
        assertEquals(0, PrayerTimeCalculator.regionalHijriOffsetDays(CalculationMethod.UMM_AL_QURA, "Saudi Arabia"))
        assertEquals(-1, PrayerTimeCalculator.regionalHijriOffsetDays(CalculationMethod.MAGHREB_ARAB, "Morocco"))
        assertEquals(-1, PrayerTimeCalculator.regionalHijriOffsetDays(CalculationMethod.MASHREQ_EGYPT, "مصر"))
        assertEquals("GMT+03:00", PrayerTimeCalculator.formatGmtZoneId(3.0))
        assertEquals("GMT+05:30", PrayerTimeCalculator.formatGmtZoneId(5.5))

        val riyadh = CityLocation(
            nameAr = "الرياض",
            nameEn = "Riyadh",
            countryAr = "السعودية",
            countryEn = "Saudi Arabia",
            latitude = 24.7136,
            longitude = 46.6753,
            timezoneOffsetHours = 3.0
        )
        val casablanca = CityLocation(
            nameAr = "الدار البيضاء",
            nameEn = "Casablanca",
            countryAr = "المغرب",
            countryEn = "Morocco",
            latitude = 33.5731,
            longitude = -7.5898,
            timezoneOffsetHours = 1.0
        )

        val fixedDate = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            set(2026, java.util.Calendar.MAY, 15, 12, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.time

        val riyadhAuto = PrayerTimeCalculator.getHijriDateForCity(
            date = fixedDate,
            city = riyadh,
            method = CalculationMethod.UMM_AL_QURA,
            hijriCalendarType = "auto",
            adjustmentDays = 0
        )
        val casablancaAuto = PrayerTimeCalculator.getHijriDateForCity(
            date = fixedDate,
            city = casablanca,
            method = CalculationMethod.MAGHREB_ARAB,
            hijriCalendarType = "auto",
            adjustmentDays = 0
        )
        val casablancaManualZero = PrayerTimeCalculator.getHijriDateForCity(
            date = fixedDate,
            city = casablanca,
            method = CalculationMethod.MAGHREB_ARAB,
            hijriCalendarType = "manual",
            adjustmentDays = 0
        )

        assertEquals(riyadhAuto.day, casablancaManualZero.day)
        assertTrue(
            "Regional Maghreb crescent offset should shift date relative to Umm Al-Qura",
            casablancaAuto.day != riyadhAuto.day || casablancaAuto.month != riyadhAuto.month
        )

        val dec15_2026 = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            set(2026, java.util.Calendar.DECEMBER, 15, 12, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.time
        val dec15UmmAlQura = PrayerTimeCalculator.getHijriDateForCity(
            date = dec15_2026,
            city = riyadh,
            method = CalculationMethod.UMM_AL_QURA,
            hijriCalendarType = "auto",
            adjustmentDays = 0
        )
        assertEquals(6, dec15UmmAlQura.day)
        assertEquals(7, dec15UmmAlQura.month)
        assertEquals(1448, dec15UmmAlQura.year)
        assertEquals("6 رجب 1448 هـ", dec15UmmAlQura.formattedAr)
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

    @Test
    fun signsOfHourDataset_hasYawmAlWaeed12Minor9MajorAndValidMappers() {
        val yawm = com.example.data.local.SignsOfHourDataset.yawmAlWaeed
        assertEquals("يوم الوعيد", yawm.titleAr)
        assertTrue(yawm.primaryAyahAr.contains("الرَّاجِفَةُ"))
        assertTrue(yawm.hadithTextAr.isNotBlank())
        assertTrue(yawm.tafsirAndPreparationAr.isNotBlank())

        val minor = com.example.data.local.SignsOfHourDataset.minorSigns
        assertEquals(12, minor.size)
        assertEquals(12, minor.map { it.id }.toSet().size)
        assertEquals((1..12).toList(), minor.map { it.orderNumber })
        assertTrue(minor.any { it.isHighlighted && it.titleAr.contains("الهرج") })
        assertTrue(minor.all {
            it.titleAr.isNotBlank() &&
                it.statusBadgeAr.isNotBlank() &&
                it.summaryAr.isNotBlank() &&
                it.hadithTextAr.isNotBlank() &&
                it.hadithSourceAr.isNotBlank() &&
                it.explanationAr.isNotBlank() &&
                it.lessonsAr.isNotBlank()
        })

        val major = com.example.data.local.SignsOfHourDataset.majorSigns
        assertEquals(9, major.size)
        assertEquals(9, major.map { it.id }.toSet().size)
        assertEquals((1..9).toList(), major.map { it.orderNumber })
        assertTrue(major.any { it.isCrimsonTitle && it.titleAr == "المسيح الدجال" })
        assertTrue(major.all {
            it.badgeAr.isNotBlank() &&
                it.titleAr.isNotBlank() &&
                it.summaryAr.isNotBlank() &&
                it.hadithTextAr.isNotBlank() &&
                it.hadithSourceAr.isNotBlank() &&
                it.explanationAr.isNotBlank() &&
                it.protectionAndLessonsAr.isNotBlank()
        })

        val minorMapped = minor.toMinorSignReaderItems()
        assertEquals(12, minorMapped.size)
        assertTrue(minorMapped.all { it.extraSections.isNotEmpty() && it.sharePayload.isNotBlank() })

        val majorMapped = major.toMajorSignReaderItems()
        assertEquals(9, majorMapped.size)
        assertTrue(majorMapped.all { it.extraSections.isNotEmpty() && it.sharePayload.isNotBlank() })
    }

    @Test
    fun hijriMonthsData_has4Guides12OrderedMonths4SacredMonthsAndValidMappers() {
        val guides = com.example.data.local.HijriMonthsData.guideTopics
        assertEquals(4, guides.size)
        assertEquals(4, guides.map { it.id }.toSet().size)
        assertTrue(guides.all { it.titleAr.isNotBlank() && it.badgeAr.isNotBlank() && it.bodyAr.isNotBlank() })

        val months = com.example.data.local.HijriMonthsData.months
        assertEquals(12, months.size)
        assertEquals(12, months.map { it.id }.toSet().size)
        assertEquals((1..12).toList(), months.map { it.orderNumber })

        val sacredOrders = months.filter { it.isSacredMonth }.map { it.orderNumber }
        assertEquals(listOf(1, 7, 11, 12), sacredOrders)

        assertTrue(months.all {
            it.nameAr.isNotBlank() &&
                it.subtitleAr.isNotBlank() &&
                it.definitionAndEtymologyAr.isNotBlank() &&
                it.conditionsAndRulingsAr.isNotBlank() &&
                it.virtuesAndBenefitsAr.isNotBlank() &&
                it.quranAndHadithEvidenceAr.isNotBlank() &&
                it.historicalEventsAr.isNotBlank()
        })

        val guidesMapped = guides.toHijriGuideReaderItems()
        assertEquals(4, guidesMapped.size)
        assertTrue(guidesMapped.all { it.id.startsWith("hijri_guide_") && it.textAr.isNotBlank() })

        val monthsMapped = months.toHijriMonthReaderItems()
        assertEquals(12, monthsMapped.size)
        assertTrue(monthsMapped.all { it.id.startsWith("hijri_month_") && it.extraSections.size == 4 })
    }

    @Test
    fun reminderAlarmScheduler_parsesWesternAndEasternTimesAndComputesNextTrigger() {
        assertEquals(420, com.example.data.services.ReminderAlarmScheduler.parseTimeMinutes("07:00"))
        assertEquals(1350, com.example.data.services.ReminderAlarmScheduler.parseTimeMinutes("22:30"))
        assertEquals(420, com.example.data.services.ReminderAlarmScheduler.parseTimeMinutes("٠٧:٠٠"))
        assertEquals(null, com.example.data.services.ReminderAlarmScheduler.parseTimeMinutes("25:00"))
        assertEquals(null, com.example.data.services.ReminderAlarmScheduler.parseTimeMinutes("invalid"))

        val now = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.DECEMBER, 13, 10, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis

        val laterToday = com.example.data.services.ReminderAlarmScheduler.nextTriggerMillisForDailyTime("18:30", now)
        assertNotNull(laterToday)
        assertTrue(laterToday!! > now)

        val nextDay = com.example.data.services.ReminderAlarmScheduler.nextTriggerMillisForDailyTime("06:15", now)
        assertNotNull(nextDay)
        assertTrue(nextDay!! > now + 12 * 3_600_000L)
    }

    @Test
    fun tawheedData_containsIntro3Divisions8Conditions10NullifiersAndValidMappers() {
        val intro = com.example.data.local.TawheedData.intro
        assertEquals("لا إله إلا الله", intro.titleAr)
        assertTrue(intro.summaryAr.contains("كلمة التقوى"))
        assertTrue(intro.pillarsOfShahadahAr.isNotBlank() && intro.quranAndHadithAr.isNotBlank())

        val divisions = com.example.data.local.TawheedData.divisions
        assertEquals(3, divisions.size)
        assertEquals(3, divisions.map { it.id }.toSet().size)
        assertEquals(listOf("توحيد الربوبية", "توحيد الألوهية", "الأسماء والصفات"), divisions.map { it.titleAr })
        assertTrue(divisions.all { it.summaryAr.isNotBlank() && it.quranAndHadithEvidenceAr.isNotBlank() && it.detailedExplanationAr.isNotBlank() })

        val conditions = com.example.data.local.TawheedData.conditions
        assertEquals(8, conditions.size)
        assertEquals(8, conditions.map { it.id }.toSet().size)
        assertEquals((1..8).toList(), conditions.map { it.orderNumber })
        assertTrue(conditions.any { it.titleAr == "العلم" && it.oppositeAr == "المنافي للجهل" })
        assertTrue(conditions.any { it.titleAr == "الكفر بالطاغوت" })

        val nullifiers = com.example.data.local.TawheedData.nullifiers
        assertEquals(10, nullifiers.size)
        assertEquals(10, nullifiers.map { it.id }.toSet().size)
        assertEquals((1..10).toList(), nullifiers.map { it.orderNumber })
        assertTrue(nullifiers.first().titleAr.contains("الشرك في عبادة الله"))
        assertTrue(nullifiers.last().titleAr.contains("الإعراض عن دين الله"))
        assertTrue(nullifiers.all { it.summaryAr.isNotBlank() && it.quranAndHadithEvidenceAr.isNotBlank() && it.detailedExplanationAr.isNotBlank() })

        val divMapped = divisions.toTawheedDivisionReaderItems()
        val condMapped = conditions.toTawheedConditionReaderItems()
        val nullMapped = nullifiers.toIslamNullifierReaderItems()
        assertEquals(3, divMapped.size)
        assertEquals(8, condMapped.size)
        assertEquals(10, nullMapped.size)
        assertTrue(divMapped.all { it.extraSections.isNotEmpty() && it.sharePayload.isNotBlank() })
        assertTrue(condMapped.all { it.extraSections.isNotEmpty() && it.sharePayload.isNotBlank() })
        assertTrue(nullMapped.all { it.extraSections.isNotEmpty() && it.sharePayload.isNotBlank() })
    }

    @Test
    fun majorSignVideoRawRes_mapsAll9VisualTypesToUniqueRawResources() {
        val types = com.example.data.local.MajorSignVisualType.values().toList()
        assertEquals(9, types.size)
        val rawIds = types.map { com.example.ui.components.majorSignVideoRawRes(it) }
        assertTrue(rawIds.all { it != 0 })
        assertEquals(9, rawIds.toSet().size)

        val drawableIds = types.map { com.example.ui.components.majorSignDrawableRes(it) }
        assertTrue(drawableIds.all { it != 0 })
        assertEquals(9, drawableIds.toSet().size)
    }

    @Test
    fun customSignMediaSerializer_roundTripsValidEntriesAndIgnoresCorruptData() {
        val sample = mapOf(
            "dajjal" to com.example.data.local.CustomSignMedia(path = "/data/user/0/app/files/signs_media/dajjal.jpg", isVideo = false),
            "smoke" to com.example.data.local.CustomSignMedia(path = "/data/user/0/app/files/signs_media/smoke.mp4", isVideo = true)
        )
        val encoded = com.example.data.local.CustomSignMediaSerializer.encodeMap(sample)
        val decoded = com.example.data.local.CustomSignMediaSerializer.decodeMap(encoded)

        assertEquals(2, decoded.size)
        assertEquals(sample["dajjal"], decoded["dajjal"])
        assertEquals(sample["smoke"], decoded["smoke"])

        assertTrue(com.example.data.local.CustomSignMediaSerializer.decodeMap(null).isEmpty())
        assertTrue(com.example.data.local.CustomSignMediaSerializer.decodeMap("").isEmpty())
        assertTrue(com.example.data.local.CustomSignMediaSerializer.decodeMap("not-json").isEmpty())

        val defaults = com.example.data.services.PlaybackState()
        assertEquals(1.0f, defaults.playbackSpeed, 0.001f)
        assertFalse(defaults.isLooping)
        assertEquals(0, defaults.surahNumber)
    }

    @Test
    fun quranAudioFallbackUrls_resolveCleanlyForPopularReciters() {
        val qaris = com.example.data.local.QuranRiwayahsDataset.getAllDefaultQaris()
        val alafasy = qaris.first { it.id == "alafasy" }
        val dosari = qaris.first { it.id == "yasser_dossari" }

        val alafasyMirrors = com.example.data.local.QuranRiwayahsDataset.getFallbackSurahUrls(alafasy, 1)
        assertTrue(alafasyMirrors.any { it.contains("download.quranicaudio.com") && it.endsWith("/001.mp3") })
        assertTrue(alafasyMirrors.any { it.contains("cdn.islamic.network") && it.endsWith("/1.mp3") })

        val dosariMirrors = com.example.data.local.QuranRiwayahsDataset.getFallbackSurahUrls(dosari, 112)
        assertTrue(dosariMirrors.any { it.contains("download.quranicaudio.com") && it.endsWith("/112.mp3") })
        assertNotNull(com.example.data.local.QuranRiwayahsDataset.getEveryAyahBaseUrl(dosari.id))
    }

    @Test
    fun quranSyncEngine_resolvesStudioTimingsWordSegmentsAndOpeningBasmalah() {
        val sampleAyahs = listOf(
            Ayah(1, "ذَٰلِكَ ٱلْكِتَٰبُ لَا رَيْبَ ۛ فِيهِ ۛ هُدًۭى لِّلْمُتَّقِينَ", "", ""),
            Ayah(2, "ٱلَّذِينَ يُؤْمِنُونَ بِٱلْغَيْبِ وَيُقِيمُونَ ٱلصَّلَوٰةَ", "", "")
        )
        val timings = listOf(
            com.example.data.services.VerseTiming(
                verseNumber = 1,
                timestampFromMs = 5000,
                timestampToMs = 12000,
                segments = listOf(
                    com.example.data.services.WordSegment(1, 5000, 6200),
                    com.example.data.services.WordSegment(2, 6200, 7600),
                    com.example.data.services.WordSegment(5, 9200, 10200)
                )
            ),
            com.example.data.services.VerseTiming(
                verseNumber = 2,
                timestampFromMs = 12000,
                timestampToMs = 20000
            )
        )

        // Before timestampFromMs in Surah 2 -> opening Basmalah with active word span
        val basmalahSnap = com.example.data.services.QuranSyncEngine.resolveSyncSnapshot(
            surahNumber = 2,
            ayahs = sampleAyahs,
            positionMs = 2400,
            durationMs = 20000,
            verseTimings = timings
        )
        assertTrue(basmalahSnap.isBasmalah)
        assertEquals(com.example.data.services.QuranSyncEngine.BASMALAH_TEXT, basmalahSnap.displayText)
        assertTrue(basmalahSnap.activeWordStart >= 0 && basmalahSnap.activeWordEnd > basmalahSnap.activeWordStart)

        // Inside Ayah 1 at 9500ms -> segment 5 ("فِيهِ", skipping standalone waqf mark ۛ)
        val ayah1Word5 = com.example.data.services.QuranSyncEngine.resolveSyncSnapshot(
            surahNumber = 2,
            ayahs = sampleAyahs,
            positionMs = 9500,
            durationMs = 20000,
            verseTimings = timings
        )
        assertFalse(ayah1Word5.isBasmalah)
        assertEquals(0, ayah1Word5.ayahIndex)
        val highlightedWord = ayah1Word5.displayText.substring(ayah1Word5.activeWordStart, ayah1Word5.activeWordEnd)
        assertEquals("فِيهِ", highlightedWord)

        // Surah 9 (At-Tawbah) NEVER inserts opening Basmalah
        val tawbahStart = com.example.data.services.QuranSyncEngine.resolveSyncSnapshot(
            surahNumber = 9,
            ayahs = sampleAyahs,
            positionMs = 1000,
            durationMs = 20000
        )
        assertFalse(tawbahStart.isBasmalah)
        assertEquals(0, tawbahStart.ayahIndex)
    }

    @Test
    fun quranSyncEngine_supportsDirectPerAyahAndPhoneticWeights() {
        val sampleAyahs = listOf(
            Ayah(1, "قُلْ هُوَ ٱللَّهُ أَحَدٌ", "", ""),
            Ayah(
                2,
                "ٱللَّهُ ٱلصَّمَدُ لَمْ يَلِدْ وَلَمْ يُولَدْ وَلَمْ يَكُن لَّهُۥ كُفُوًا أَحَدٌ",
                "",
                ""
            )
        )

        // Direct per-ayah mode (EveryAyah) selects Ayah 2 and highlights an active word
        val directSnap = com.example.data.services.QuranSyncEngine.resolveSyncSnapshot(
            surahNumber = 112,
            ayahs = sampleAyahs,
            positionMs = 2500,
            durationMs = 5000,
            activeAyahNumber = 2,
            ayahPositionMs = 2500,
            ayahDurationMs = 5000
        )
        assertEquals(1, directSnap.ayahIndex)
        assertEquals(sampleAyahs[1].textAr, directSnap.displayText)
        assertTrue(directSnap.activeWordStart >= 0 && directSnap.activeWordEnd > directSnap.activeWordStart)

        // Phonetic weight gives longer Ayah significantly more timeline share than short Ayah
        val shortW = com.example.data.services.QuranSyncEngine.computePhoneticWeight(sampleAyahs[0].textAr)
        val longW = com.example.data.services.QuranSyncEngine.computePhoneticWeight(sampleAyahs[1].textAr)
        assertTrue("Expected long ayah weight ($longW) > 2x short ayah weight ($shortW)", longW > shortW * 2.0f)
    }
}



