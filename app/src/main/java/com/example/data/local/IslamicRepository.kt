package com.example.data.local

import android.content.Context
import com.example.data.models.*
import com.example.data.services.CalculationMethod
import com.example.data.services.JuristicMethod
import com.example.data.services.PrayerTimeCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.InputStream
import java.util.Date
import java.util.concurrent.TimeUnit

class IslamicRepository(private val context: Context? = null) {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    companion object {
        @Volatile
        private var cachedFullQuran: Map<Int, List<Ayah>>? = null
        private val cacheLock = Any()

        @Volatile
        private var cachedSuhaimServer: String? = null
    }

    fun getPresetCities(): List<CityLocation> = IslamicDataset.cities

    fun getSurahs(): List<Surah> = IslamicDataset.surahs

    fun getQaris(): List<Qari> = IslamicDataset.qaris

    fun getRiwayahs(): List<QuranRiwayah> = QuranRiwayahsDataset.riwayahs

    fun getQarisForRiwayah(riwayahId: String): List<Qari> = QuranRiwayahsDataset.getRecitersForRiwayah(riwayahId)

    suspend fun resolveQariSurahAudioUrl(qari: Qari, surahNumber: Int): String = withContext(Dispatchers.IO) {
        val rawUrl = qari.serverUrl.trim()
        if (rawUrl.endsWith(".mp3", ignoreCase = true)) {
            return@withContext rawUrl
        }
        val formattedNum = String.format(java.util.Locale.US, "%03d", surahNumber)
        val isSuhaim = qari.id == "abdelaziz_suhaim" ||
            qari.nameAr.contains("سحيم") ||
            qari.nameEn.contains("suhaim", ignoreCase = true) ||
            qari.nameEn.contains("sheim", ignoreCase = true)

        val baseServer = if (isSuhaim) {
            resolveLiveSuhaimServer() ?: rawUrl
        } else {
            rawUrl
        }
        val normalizedBase = if (baseServer.endsWith("/")) baseServer else "$baseServer/"
        "${normalizedBase}$formattedNum.mp3"
    }

    suspend fun resolveSmartRecitationAudioUrl(
        qari: Qari,
        surahNumber: Int,
        ayahNumber: Int
    ): String {
        val rawUrl = qari.serverUrl.trim()
        if (rawUrl.endsWith(".mp3", ignoreCase = true)) {
            return rawUrl
        }
        val surah3 = String.format(java.util.Locale.US, "%03d", surahNumber)
        val ayah3 = String.format(java.util.Locale.US, "%03d", ayahNumber)
        if (rawUrl.contains("everyayah.com", ignoreCase = true)) {
            val base = if (rawUrl.endsWith("/")) rawUrl else "$rawUrl/"
            return "$base$surah3$ayah3.mp3"
        }
        val everyAyahBase = QuranRiwayahsDataset.getEveryAyahBaseUrl(qari.id)
        if (everyAyahBase != null) {
            return "$everyAyahBase$surah3$ayah3.mp3"
        }
        return resolveQariSurahAudioUrl(qari, surahNumber)
    }

    private fun resolveLiveSuhaimServer(): String? {
        cachedSuhaimServer?.let { return it }
        return try {
            val request = Request.Builder()
                .url("https://www.mp3quran.net/api/v3/reciters?language=ar")
                .build()
            val response = httpClient.newCall(request).execute()
            if (!response.isSuccessful) return null
            val body = response.body?.string() ?: return null
            val reciters = JSONObject(body).optJSONArray("reciters") ?: return null
            for (i in 0 until reciters.length()) {
                val reciter = reciters.optJSONObject(i) ?: continue
                val name = reciter.optString("name", "")
                if (name.contains("سحيم")) {
                    val moshaf = reciter.optJSONArray("moshaf")?.optJSONObject(0) ?: continue
                    val server = moshaf.optString("server", "").trim()
                    if (server.isNotBlank()) {
                        val normalized = if (server.endsWith("/")) server else "$server/"
                        cachedSuhaimServer = normalized
                        return normalized
                    }
                }
            }
            null
        } catch (_: Exception) {
            null
        }
    }

    fun getTranslationEditions(): List<QuranTranslationEdition> = QuranTranslationsDataset.editions

    fun getAdhanList() = IslamicDataset.adhanList

    fun getProphets(): List<ProphetStory> = FullChroniclesData.completeProphetStories

    fun getTawbahStories(): List<TawbahStory> = IslamicDataset54.stories30

    fun getCapitals(): List<CapitalInfo> = IslamicDataset54.capitals54

    fun getBattles(): List<BattleInfo> = FullChroniclesData.fullGhazwatList

    fun getMajorConquests(): List<BattleInfo> = FullChroniclesData.majorConquests

    fun getMajorSaraya(): List<BattleInfo> = FullChroniclesData.majorSaraya

    fun getInventions(): List<InventionInfo> = IslamicKnowledgeData.inventions

    fun getQAs(): List<IslamicQA> = QuestionsDataset.religiousQuestions
    fun getGeneralQAs(): List<GeneralQA> = QuestionsDataset.generalQuestions

    fun getOnThisDayEvents(): List<OnThisDayItem> = OnThisDayDataset.getCollectionForOffset(0).events
    fun getOnThisDayCollections(): List<DayEventsCollection> = OnThisDayDataset.collections
    fun getSunnahHadiths(): List<Hadith> = SunnahDataset.hadiths

    fun getKhatmQuranDuaSections(): List<KhatmDuaSection> = QuranKhatmDuaDataset.sections
    fun getKhatmQuranDuaFullText(): String = QuranKhatmDuaDataset.getFullText()

    private fun openQuranAssetStream(): InputStream? {
        try {
            context?.assets?.open("quran_uthmani.json")?.let { return it }
        } catch (_: Exception) {}
        try {
            IslamicRepository::class.java.classLoader?.getResourceAsStream("assets/quran_uthmani.json")?.let { return it }
        } catch (_: Exception) {}
        try {
            IslamicRepository::class.java.classLoader?.getResourceAsStream("quran_uthmani.json")?.let { return it }
        } catch (_: Exception) {}
        return null
    }

    private fun loadFullQuranFromAsset(): Map<Int, List<Ayah>> {
        cachedFullQuran?.let { return it }
        synchronized(cacheLock) {
            cachedFullQuran?.let { return it }
            val map = HashMap<Int, List<Ayah>>(114)
            try {
                val stream = openQuranAssetStream() ?: return emptyMap()
                val jsonStr = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val root = JSONObject(jsonStr)
                val basmalahPrefix = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ "

                val keys = root.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val surahNum = key.toIntOrNull() ?: continue
                    val arr = root.getJSONArray(key)
                    val list = ArrayList<Ayah>(arr.length())
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val num = obj.getInt("n")
                        var text = obj.getString("t").replace("\uFEFF", "").trim()
                        if (surahNum != 1 && surahNum != 9 && num == 1 && text.startsWith(basmalahPrefix)) {
                            text = text.removePrefix(basmalahPrefix).trim()
                        }
                        val transMap = QuranTranslationsDataset.getTranslations(surahNum, num)
                        list.add(
                            Ayah(
                                numberInSurah = num,
                                textAr = text,
                                translationEn = transMap["en"] ?: "",
                                tafsirShort = QuranIrabAndTafsirDataset.getAyahTafsir(surahNum, num, ""),
                                irabShort = QuranIrabAndTafsirDataset.getAyahIrab(surahNum, num, text),
                                translationFr = transMap["fr"] ?: "",
                                translationUr = transMap["ur"] ?: "",
                                translationId = transMap["id"] ?: "",
                                translationTr = transMap["tr"] ?: "",
                                translationEs = transMap["es"] ?: ""
                            )
                        )
                    }
                    map[surahNum] = list
                }
                if (map.isNotEmpty()) {
                    cachedFullQuran = map
                }
            } catch (_: Exception) {
                // Fall back to curated dataset / network below
            }
            return map
        }
    }

    // Fetch surah ayahs (100% offline all 114 surahs from quran_uthmani.json, enriched with Tafsir, I'rab & Translations)
    suspend fun getSurahAyahs(surahNumber: Int): List<Ayah> = withContext(Dispatchers.IO) {
        val fullQuran = loadFullQuranFromAsset()
        val offlineCurated = QuranOfflineData.getOfflineSurahAyahs(surahNumber)
        val assetSurah = fullQuran[surahNumber]

        if (!assetSurah.isNullOrEmpty()) {
            // Merge curated EN translations/tafsir if available for those surahs while preserving complete authentic text
            val curatedByNum = offlineCurated?.associateBy { it.numberInSurah }
            return@withContext assetSurah.map { ayah ->
                val curated = curatedByNum?.get(ayah.numberInSurah)
                ayah.copy(
                    translationEn = curated?.translationEn?.takeIf { it.isNotBlank() } ?: ayah.translationEn,
                    tafsirShort = curated?.tafsirShort?.takeIf { it.isNotBlank() } ?: ayah.tafsirShort,
                    irabShort = curated?.irabShort?.takeIf { it.isNotBlank() } ?: ayah.irabShort
                )
            }
        }

        if (offlineCurated != null) {
            return@withContext offlineCurated.map { ayah ->
                val irab = if (ayah.irabShort.isNotBlank()) ayah.irabShort else QuranIrabAndTafsirDataset.getAyahIrab(surahNumber, ayah.numberInSurah, ayah.textAr)
                val tafsir = if (ayah.tafsirShort.isNotBlank()) ayah.tafsirShort else QuranIrabAndTafsirDataset.getAyahTafsir(surahNumber, ayah.numberInSurah, "")
                val transMap = QuranTranslationsDataset.getTranslations(surahNumber, ayah.numberInSurah)
                ayah.copy(
                    irabShort = irab,
                    tafsirShort = tafsir,
                    translationEn = if (ayah.translationEn.isNotBlank()) ayah.translationEn else (transMap["en"] ?: ""),
                    translationFr = transMap["fr"] ?: "",
                    translationUr = transMap["ur"] ?: "",
                    translationId = transMap["id"] ?: "",
                    translationTr = transMap["tr"] ?: "",
                    translationEs = transMap["es"] ?: ""
                )
            }
        }

        try {
            val url = "https://api.alquran.cloud/v1/surah/$surahNumber/editions/quran-uthmani,ar.muyassar,en.sahih"
            val request = Request.Builder().url(url).build()
            val response = httpClient.newCall(request).execute()
            if (response.isSuccessful) {
                val jsonStr = response.body?.string() ?: return@withContext getFallbackAyahs(surahNumber)
                val json = JSONObject(jsonStr)
                val data = json.getJSONArray("data")
                val arEdition = data.getJSONObject(0).getJSONArray("ayahs")
                val tafsirEdition = if (data.length() > 1) data.getJSONObject(1).getJSONArray("ayahs") else null
                val enEdition = if (data.length() > 2) data.getJSONObject(2).getJSONArray("ayahs") else null

                val result = mutableListOf<Ayah>()
                for (i in 0 until arEdition.length()) {
                    val arObj = arEdition.getJSONObject(i)
                    val textAr = arObj.getString("text")
                    val num = arObj.getInt("numberInSurah")
                    val tafsirAr = tafsirEdition?.optJSONObject(i)?.optString("text")
                        ?: QuranIrabAndTafsirDataset.getAyahTafsir(surahNumber, num, "")
                    val transEn = enEdition?.optJSONObject(i)?.optString("text") ?: ""
                    val irabAr = QuranIrabAndTafsirDataset.getAyahIrab(surahNumber, num, textAr)

                    val transMap = QuranTranslationsDataset.getTranslations(surahNumber, num)
                    result.add(
                        Ayah(
                            numberInSurah = num,
                            textAr = textAr,
                            translationEn = transEn.ifBlank { transMap["en"] ?: "" },
                            tafsirShort = tafsirAr,
                            irabShort = irabAr,
                            translationFr = transMap["fr"] ?: "",
                            translationUr = transMap["ur"] ?: "",
                            translationId = transMap["id"] ?: "",
                            translationTr = transMap["tr"] ?: "",
                            translationEs = transMap["es"] ?: ""
                        )
                    )
                }
                return@withContext result
            }
        } catch (_: Exception) {
            // ignore and fallback
        }
        return@withContext getFallbackAyahs(surahNumber)
    }

    suspend fun searchAyahsAcrossQuran(query: String, limit: Int = 60): List<Pair<Int, Ayah>> = withContext(Dispatchers.Default) {
        val q = query.trim()
        if (q.length < 2) return@withContext emptyList()
        val normalizedQ = stripArabicDiacritics(q)
        val fullQuran = loadFullQuranFromAsset()
        val matches = mutableListOf<Pair<Int, Ayah>>()

        if (fullQuran.isNotEmpty()) {
            for (sNum in 1..114) {
                val list = fullQuran[sNum] ?: continue
                for (ayah in list) {
                    if (ayah.textAr.contains(q) || stripArabicDiacritics(ayah.textAr).contains(normalizedQ)) {
                        matches.add(sNum to ayah)
                        if (matches.size >= limit) return@withContext matches
                    }
                }
            }
        } else {
            listOf(1, 2, 18, 36, 55, 56, 67, 108, 112, 113, 114).forEach { sNum ->
                QuranOfflineData.getOfflineSurahAyahs(sNum)?.forEach { ayah ->
                    if (ayah.textAr.contains(q) || stripArabicDiacritics(ayah.textAr).contains(normalizedQ)) {
                        matches.add(sNum to ayah)
                    }
                }
            }
        }
        matches
    }

    private fun stripArabicDiacritics(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val code = ch.code
            val isDiacritic = code in 0x064B..0x065F || code == 0x0670 || code in 0x06D6..0x06ED
            if (!isDiacritic) {
                val normalized = when (ch) {
                    'ٱ', 'أ', 'إ', 'آ' -> 'ا'
                    else -> ch
                }
                sb.append(normalized)
            }
        }
        return sb.toString()
    }

    private fun getFallbackAyahs(surahNumber: Int): List<Ayah> {
        val surah = IslamicDataset.surahs.find { it.number == surahNumber }
            ?: Surah(surahNumber, "سورة مباركة", "Surah", "", 7, "مكية", 1)
        return listOf(
            Ayah(1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "In the name of Allah, Most Gracious, Most Merciful."),
            Ayah(2, "تلاوة وقراءة سورة ${surah.nameAr} المباركة كاملة بفضل الله.", "Reading of Surah ${surah.nameEn}.")
        )
    }

    // 100% offline astronomical prayer times calculation by region
    fun getOfflinePrayerTimes(
        city: CityLocation,
        date: Date = Date(),
        method: CalculationMethod = PrayerTimeCalculator.detectMethodForLocation(city),
        juristic: JuristicMethod = JuristicMethod.SHAFI_STANDARD,
        offsets: Map<PrayerType, Int> = emptyMap()
    ): DayPrayerTimes {
        return PrayerTimeCalculator.calculatePrayerTimes(
            latitude = city.latitude,
            longitude = city.longitude,
            date = date,
            method = method,
            juristic = juristic,
            offsets = offsets,
            cityName = city.nameAr,
            countryName = city.countryAr
        )
    }

    suspend fun getLivePrayerTimes(
        city: CityLocation,
        date: Date = Date(),
        method: CalculationMethod = PrayerTimeCalculator.detectMethodForLocation(city),
        juristic: JuristicMethod = JuristicMethod.SHAFI_STANDARD,
        offsets: Map<PrayerType, Int> = emptyMap()
    ): DayPrayerTimes = withContext(Dispatchers.Default) {
        getOfflinePrayerTimes(
            city = city,
            date = date,
            method = method,
            juristic = juristic,
            offsets = offsets
        )
    }

    // Authentic Hadith collection
    fun getHadiths(): List<Hadith> = SunnahDataset.hadiths

    // Authentic Adhkar collection
    fun getAdhkar(): List<DhikrItem> = FullAthkarDataset.allAdhkar + ExtendedAthkarDataset.additionalAdhkar
    fun getPostPrayerAdhkar(): List<DhikrItem> = FullAthkarDataset.postPrayerAdhkar
    fun getMorningAdhkar(): List<DhikrItem> = FullAthkarDataset.morningAdhkar
    fun getEveningAdhkar(): List<DhikrItem> = FullAthkarDataset.eveningAdhkar
    fun getSleepAdhkar(): List<DhikrItem> = ExtendedAthkarDataset.sleepAdhkarList
    fun getWakeupAdhkar(): List<DhikrItem> = ExtendedAthkarDataset.wakeupAdhkarList
    fun getQuranicDuas(): List<DhikrItem> = FullAthkarDataset.quranicDuas
    fun getPropheticDuas(): List<DhikrItem> = FullAthkarDataset.propheticDuas

    // Islamic Calendar events
    fun getHijriEvents(): List<HijriEvent> = listOf(
        HijriEvent("رأس السنة الهجرية الجديدة", 1, 1, "بداية العام الهجري الجديد وهجرة المصطفى ﷺ", "holiday"),
        HijriEvent("يوم عاشوراء", 10, 1, "نجاة موسى عليه السلام وقومه من فرعون وصيامه سنة مؤكدة", "event"),
        HijriEvent("المولد النبوي الشريف", 12, 3, "مولد خير البرية ورحمة العالمين نبينا محمد ﷺ", "commemoration"),
        HijriEvent("ذكرى الإسراء والمعراج", 27, 7, "معجزة الإسراء من المسجد الحرام إلى الأقصى والعروج للسماوات وفرض الصلاة", "event"),
        HijriEvent("ليلة النصف من شعبان", 15, 8, "ليلة مباركة تحول فيها القبلة إلى الكعبة المشرفة", "event"),
        HijriEvent("غرة شهر رمضان المبارك", 1, 9, "بدء شهر الصيام والقيام والقرآن والرحمة والمغفرة", "holiday"),
        HijriEvent("غزوة بدر الكبرى (يوم الفرقان)", 17, 9, "أول نصر عظيم للإسلام والمسلمين", "event"),
        HijriEvent("فتح مكة الأعظم", 20, 9, "دخول النبي ﷺ مكة فاتحاً وتطهير البيت الحرام", "event"),
        HijriEvent("ليلة القدر المباركة", 27, 9, "خير من ألف شهر، تتنزل الملائكة والروح فيها", "event"),
        HijriEvent("عيد الفطر المبارك", 1, 10, "يوم الجائزة والفرح وإتمام فريضة الصيام وزكاة الفطر", "holiday"),
        HijriEvent("يوم عرفة المبارك", 9, 12, "أعظم أيام الدهر وصيامه يكفر سنتين ماضية ومستقبلة لغير الحاج", "event"),
        HijriEvent("عيد الأضحى المبارك", 10, 12, "يوم النحر وذكرى فداء إسماعيل عليه السلام وذبح الأضاحي", "holiday"),
        HijriEvent("أيام التشريق", 11, 12, "أيام أكل وشرب وذكر لله تعالى", "holiday")
    )
}
