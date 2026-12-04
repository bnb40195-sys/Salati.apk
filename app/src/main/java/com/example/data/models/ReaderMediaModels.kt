package com.example.data.models

enum class ReaderContentDomain(val titleAr: String) {
    ATHKAR("الأذكار"),
    DUAS("الأدعية"),
    STORIES("القصص الإسلامية"),
    ISLAMIC_INFO("معلومات إسلامية")
}

data class ReaderPlayableItem(
    val id: String,
    val domain: ReaderContentDomain,
    val categoryTitleAr: String,
    val openingBannerAr: String = "",
    val titleAr: String = "",
    val textAr: String,
    val citationAr: String = "",
    val virtueOrNoteAr: String = "",
    val targetRepeat: Int = 1,
    val surahNumber: Int? = null,
    val ayahNumbers: List<Int> = emptyList(),
    val sharePayload: String = textAr
)

data class ReaderVoiceProfile(
    val id: String,
    val nameAr: String,
    val shortChipNameAr: String,
    val subtitleAr: String,
    val categoryAr: String,
    val ttsPitch: Float,
    val ttsRateMultiplier: Float,
    val everyAyahFolder: String? = null,
    val preferDistinctSystemVoiceIndex: Int = 0
)

object ReaderVoicesCatalog {
    const val DEFAULT_VOICE_ID = "hamad_durayhim"

    val voices: List<ReaderVoiceProfile> = listOf(
        ReaderVoiceProfile(
            id = "hamad_durayhim",
            nameAr = "الشيخ حمد الدريهم",
            shortChipNameAr = "حمد الدريهم",
            subtitleAr = "صوت حصن المسلم والأذكار (هادئ ورصين)",
            categoryAr = "أصوات الأذكار والرقية",
            ttsPitch = 0.90f,
            ttsRateMultiplier = 0.86f,
            everyAyahFolder = null,
            preferDistinctSystemVoiceIndex = 0
        ),
        ReaderVoiceProfile(
            id = "mishary_alafasy",
            nameAr = "الشيخ مشاري راشد العفاسي",
            shortChipNameAr = "مشاري العفاسي",
            subtitleAr = "أذكار ورقية مع تلاوة حية للآيات",
            categoryAr = "أصوات القراء",
            ttsPitch = 0.95f,
            ttsRateMultiplier = 0.88f,
            everyAyahFolder = "Alafasy_128kbps",
            preferDistinctSystemVoiceIndex = 1
        ),
        ReaderVoiceProfile(
            id = "yasser_dosari",
            nameAr = "الشيخ ياسر الدوسري",
            shortChipNameAr = "ياسر الدوسري",
            subtitleAr = "نبرة خاشعة عميقة وتلاوة متميزة",
            categoryAr = "أصوات القراء",
            ttsPitch = 0.85f,
            ttsRateMultiplier = 0.84f,
            everyAyahFolder = "Yasser_Ad-Dussary_128kbps",
            preferDistinctSystemVoiceIndex = 2
        ),
        ReaderVoiceProfile(
            id = "maher_muaiqly",
            nameAr = "الشيخ ماهر المعيقلي",
            shortChipNameAr = "ماهر المعيقلي",
            subtitleAr = "أداء ندي مطمئن من الحرم المكي",
            categoryAr = "أصوات القراء",
            ttsPitch = 0.93f,
            ttsRateMultiplier = 0.87f,
            everyAyahFolder = "MaherAlMuaiqly128kbps",
            preferDistinctSystemVoiceIndex = 3
        ),
        ReaderVoiceProfile(
            id = "saad_ghamdi",
            nameAr = "الشيخ سعد الغامدي",
            shortChipNameAr = "سعد الغامدي",
            subtitleAr = "إلقاء متأنٍ واضح المخارج",
            categoryAr = "أصوات القراء",
            ttsPitch = 0.92f,
            ttsRateMultiplier = 0.86f,
            everyAyahFolder = "Saad_Al-Ghamdi_128kbps",
            preferDistinctSystemVoiceIndex = 4
        ),
        ReaderVoiceProfile(
            id = "minshawi",
            nameAr = "الشيخ محمد صديق المنشاوي",
            shortChipNameAr = "المنشاوي",
            subtitleAr = "مدرسة الخشوع والأصالة القرآنية",
            categoryAr = "أصوات القراء",
            ttsPitch = 0.88f,
            ttsRateMultiplier = 0.80f,
            everyAyahFolder = "Minshawy_Murattal_128kbps",
            preferDistinctSystemVoiceIndex = 0
        ),
        ReaderVoiceProfile(
            id = "nasser_qatami",
            nameAr = "الشيخ ناصر القطامي",
            shortChipNameAr = "ناصر القطامي",
            subtitleAr = "قراءة مؤثرة للرقية والأدعية والآيات",
            categoryAr = "أصوات القراء",
            ttsPitch = 0.91f,
            ttsRateMultiplier = 0.85f,
            everyAyahFolder = "Nasser_Alqatami_128kbps",
            preferDistinctSystemVoiceIndex = 1
        ),
        ReaderVoiceProfile(
            id = "fares_abbad",
            nameAr = "الشيخ فارس عباد",
            shortChipNameAr = "فارس عباد",
            subtitleAr = "أذكار وتحـصين بنبرة قوية متزنة",
            categoryAr = "أصوات القراء",
            ttsPitch = 0.87f,
            ttsRateMultiplier = 0.85f,
            everyAyahFolder = "Fares_Abbad_64kbps",
            preferDistinctSystemVoiceIndex = 2
        ),
        ReaderVoiceProfile(
            id = "abdelaziz_suhaim",
            nameAr = "الشيخ عبد العزيز سحيم",
            shortChipNameAr = "عبد العزيز سحيم",
            subtitleAr = "أداء عذب هادئ للقلب والروح",
            categoryAr = "أصوات القراء",
            ttsPitch = 0.94f,
            ttsRateMultiplier = 0.83f,
            everyAyahFolder = null,
            preferDistinctSystemVoiceIndex = 3
        ),
        ReaderVoiceProfile(
            id = "narrator_eloquent",
            nameAr = "الراوي الفصيح (للشروحات والقصص)",
            shortChipNameAr = "الراوي الفصيح",
            subtitleAr = "مثالي لسرد القصص والمعلومات الإسلامية",
            categoryAr = "أصوات السرد والشرح",
            ttsPitch = 0.97f,
            ttsRateMultiplier = 0.94f,
            everyAyahFolder = null,
            preferDistinctSystemVoiceIndex = 4
        ),
        ReaderVoiceProfile(
            id = "narrator_calm",
            nameAr = "الصوت الخاشع البطيء",
            shortChipNameAr = "الصوت الخاشع",
            subtitleAr = "إيقاع متمهل للتأمل والتدبر",
            categoryAr = "أصوات السرد والشرح",
            ttsPitch = 0.84f,
            ttsRateMultiplier = 0.76f,
            everyAyahFolder = null,
            preferDistinctSystemVoiceIndex = 0
        ),
        ReaderVoiceProfile(
            id = "narrator_fast",
            nameAr = "القارئ السريع للمراجعة",
            shortChipNameAr = "القارئ السريع",
            subtitleAr = "سرد واضح سريع للأذكار والقصص الطويلة",
            categoryAr = "أصوات السرد والشرح",
            ttsPitch = 1.02f,
            ttsRateMultiplier = 1.12f,
            everyAyahFolder = null,
            preferDistinctSystemVoiceIndex = 1
        )
    )

    fun getVoiceById(id: String): ReaderVoiceProfile {
        return voices.find { it.id == id } ?: voices.first()
    }
}

enum class ReaderBackgroundType {
    SOLID_DARK,
    GRADIENT,
    DRAWABLE_IMAGE,
    CUSTOM_GALLERY_PHOTO
}

data class ReaderBackgroundPreset(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val type: ReaderBackgroundType,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val headerGlowColorHex: Long
)

object ReaderBackgroundsCatalog {
    const val DEFAULT_BACKGROUND_ID = "sunset_lavender"
    const val CUSTOM_PHOTO_ID = "custom_photo"

    val presets: List<ReaderBackgroundPreset> = listOf(
        ReaderBackgroundPreset(
            id = "sunset_lavender",
            titleAr = "مروج الغروب البنفسجي",
            subtitleAr = "خلفية طبيعية هادئة مع غروب الشمس",
            type = ReaderBackgroundType.DRAWABLE_IMAGE,
            primaryColorHex = 0xFF4A2559,
            secondaryColorHex = 0xFF1A0F24,
            headerGlowColorHex = 0xFF38F2DF
        ),
        ReaderBackgroundPreset(
            id = "oled_black",
            titleAr = "أسود ليلي صافي",
            subtitleAr = "تركيز كامل ومريح للعين في الظلام",
            type = ReaderBackgroundType.SOLID_DARK,
            primaryColorHex = 0xFF060606,
            secondaryColorHex = 0xFF0C0C0C,
            headerGlowColorHex = 0xFFFFFFFF
        ),
        ReaderBackgroundPreset(
            id = "terracotta_warm",
            titleAr = "السنديان الدافئ",
            subtitleAr = "ألوان تراثية دافئة لقراءة الأذكار",
            type = ReaderBackgroundType.GRADIENT,
            primaryColorHex = 0xFF7D3F31,
            secondaryColorHex = 0xFF161110,
            headerGlowColorHex = 0xFFFFD54F
        ),
        ReaderBackgroundPreset(
            id = "twilight_mosque",
            titleAr = "أقواس المسجد عند الغسق",
            subtitleAr = "إطلالة روحانية على صحن المسجد",
            type = ReaderBackgroundType.DRAWABLE_IMAGE,
            primaryColorHex = 0xFF182A4A,
            secondaryColorHex = 0xFF0B111E,
            headerGlowColorHex = 0xFFFFCA64
        ),
        ReaderBackgroundPreset(
            id = "starry_desert",
            titleAr = "ليلة النجوم والهلال",
            subtitleAr = "سماء صافية وهلال مضيء للسكينة",
            type = ReaderBackgroundType.DRAWABLE_IMAGE,
            primaryColorHex = 0xFF0B1C2C,
            secondaryColorHex = 0xFF060B12,
            headerGlowColorHex = 0xFF64E8D5
        ),
        ReaderBackgroundPreset(
            id = "kaaba_night",
            titleAr = "رحاب الكعبة المشرفة",
            subtitleAr = "أجواء البيت الحرام الروحانية",
            type = ReaderBackgroundType.DRAWABLE_IMAGE,
            primaryColorHex = 0xFF1C1712,
            secondaryColorHex = 0xFF0B0907,
            headerGlowColorHex = 0xFFF4CE6B
        ),
        ReaderBackgroundPreset(
            id = "emerald_night",
            titleAr = "الزمرد الإسلامي الهادئ",
            subtitleAr = "تدرج أخضر عميق مريح للقراءة",
            type = ReaderBackgroundType.GRADIENT,
            primaryColorHex = 0xFF093629,
            secondaryColorHex = 0xFF05130E,
            headerGlowColorHex = 0xFF4ADE80
        )
    )

    fun getPresetOrDefault(id: String): ReaderBackgroundPreset {
        if (id == CUSTOM_PHOTO_ID) {
            return ReaderBackgroundPreset(
                id = CUSTOM_PHOTO_ID,
                titleAr = "صورتي الخاصة",
                subtitleAr = "خلفية مختارة من المعرض",
                type = ReaderBackgroundType.CUSTOM_GALLERY_PHOTO,
                primaryColorHex = 0xFF1A1A1A,
                secondaryColorHex = 0xFF080808,
                headerGlowColorHex = 0xFF38F2DF
            )
        }
        return presets.find { it.id == id } ?: presets.first()
    }
}

data class ArabicWordSpan(
    val text: String,
    val start: Int,
    val end: Int,
    val isDivineKeyword: Boolean
)

object ArabicReaderFormatter {

    private val DIACRITICS_REGEX = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]")

    private val DIVINE_AND_SACRED_BASES = setOf(
        "الله", "لله", "بالله", "تالله", "والله", "فالله",
        "إله", "اله", "الاله", "رب", "ربنا", "ربي", "ربك", "ربكم", "ربه",
        "الرحمن", "الرحيم", "الحي", "القيوم", "العلي", "العظيم",
        "الملك", "القدوس", "السلام", "المؤمن", "المهيمن", "العزيز",
        "الجبار", "المتكبر", "الخالق", "البارئ", "المصور", "الغفار",
        "القهار", "الوهاب", "الرزاق", "الفتاح", "العليم", "القابض",
        "الباسط", "السميع", "البصير", "الحكم", "العدل", "اللطيف",
        "الخبير", "الحليم", "الغفور", "الشكور", "الكبير", "الحفيظ",
        "المقيت", "الحسيب", "الجليل", "الكريم", "الرقيب", "المجيب",
        "الواسع", "الحكيم", "الودود", "المجيد", "الباعث", "الشهيد",
        "الحق", "الوكيل", "القوي", "المتين", "الولي", "الحميد",
        "المحيي", "المميت", "الواجد", "الماجد", "الواحد", "الأحد",
        "الصمد", "القادر", "المقتدر", "الأول", "الآخر", "الظاهر",
        "الباطن", "المتعالي", "البر", "التواب", "المنتقم", "العفو",
        "الرؤوف", "ذو", "الجلال", "والإكرام", "الغني", "المغني",
        "المانع", "النافع", "النور", "الهادي", "البديع", "الباقي",
        "الوارث", "الرشيد", "الصبور", "يعلم", "محمد", "رسول", "النبي"
    )

    fun stripDiacritics(input: String): String {
        return input
            .replace(DIACRITICS_REGEX, "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .trim()
    }

    fun isDivineOrSacredWord(rawWord: String): Boolean {
        val cleaned = rawWord
            .replace(Regex("[،؛:.!?؟«»()\\[\\]﴿﴾۝۞\"']"), "")
            .trim()
        if (cleaned.isBlank()) return false
        val stripped = stripDiacritics(cleaned)
        if (stripped in DIVINE_AND_SACRED_BASES) return true
        val rawNoPunct = cleaned.replace(DIACRITICS_REGEX, "")
        return rawNoPunct == "إله" ||
            rawNoPunct == "الله" ||
            rawNoPunct == "لله" ||
            rawNoPunct == "بالله" ||
            rawNoPunct == "يا الله" ||
            rawNoPunct == "الإكرام" ||
            stripped == "الاكرام"
    }

    fun computeWordSpans(segment: String): List<ArabicWordSpan> {
        if (segment.isBlank()) return emptyList()
        val spans = mutableListOf<ArabicWordSpan>()
        val regex = Regex("\\S+")
        regex.findAll(segment).forEach { match ->
            val word = match.value
            spans.add(
                ArabicWordSpan(
                    text = word,
                    start = match.range.first,
                    end = match.range.last + 1,
                    isDivineKeyword = isDivineOrSacredWord(word)
                )
            )
        }
        return spans
    }

    fun splitIntoPlayableSegments(text: String, maxChars: Int = 210): List<String> {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return emptyList()
        if (cleaned.length <= maxChars) return listOf(cleaned)

        val paragraphs = cleaned.split(Regex("\\n+")).map { it.trim() }.filter { it.isNotEmpty() }
        val result = mutableListOf<String>()

        for (para in paragraphs) {
            if (para.length <= maxChars) {
                result.add(para)
                continue
            }
            val sentences = para.split(Regex("(?<=[.!؟؛۝])\\s+"))
            var current = StringBuilder()
            for (sentence in sentences) {
                if (current.isEmpty()) {
                    if (sentence.length <= maxChars) {
                        current.append(sentence)
                    } else {
                        splitLongSentenceByWords(sentence, maxChars).forEach { result.add(it) }
                    }
                } else if (current.length + 1 + sentence.length <= maxChars) {
                    current.append(" ").append(sentence)
                } else {
                    result.add(current.toString().trim())
                    current = StringBuilder()
                    if (sentence.length <= maxChars) {
                        current.append(sentence)
                    } else {
                        splitLongSentenceByWords(sentence, maxChars).forEach { result.add(it) }
                    }
                }
            }
            if (current.isNotEmpty()) {
                result.add(current.toString().trim())
            }
        }
        return result.ifEmpty { listOf(cleaned) }
    }

    private fun splitLongSentenceByWords(sentence: String, maxChars: Int): List<String> {
        val words = sentence.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.isEmpty()) return emptyList()
        val chunks = mutableListOf<String>()
        val buf = StringBuilder()
        for (word in words) {
            if (buf.isEmpty()) {
                buf.append(word)
            } else if (buf.length + 1 + word.length <= maxChars) {
                buf.append(" ").append(word)
            } else {
                chunks.add(buf.toString().trim())
                buf.clear()
                buf.append(word)
            }
        }
        if (buf.isNotEmpty()) chunks.add(buf.toString().trim())
        return chunks
    }

    fun detectQuranicAyahMapping(titleOrSourceOrText: String): Pair<Int, List<Int>>? {
        val normalized = stripDiacritics(titleOrSourceOrText)
        return when {
            normalized.contains("اية الكرسي") || normalized.contains("لا اله الا هو الحي القيوم") ->
                2 to listOf(255)
            normalized.contains("خواتيم البقرة") || normalized.contains("امن الرسول بما انزل اليه من ربه") ->
                2 to listOf(285, 286)
            normalized.contains("الفاتحة") || normalized.contains("الحمد لله رب العالمين الرحمن الرحيم") ->
                1 to (1..7).toList()
            normalized.contains("الاخلاص") || normalized.contains("قل هو الله احد") ->
                112 to (1..4).toList()
            normalized.contains("الفلق") || normalized.contains("قل اعوذ برب الفلق") ->
                113 to (1..5).toList()
            normalized.contains("الناس") || normalized.contains("قل اعوذ برب الناس") ->
                114 to (1..6).toList()
            else -> null
        }
    }

    fun cleanArabicForSpeech(text: String): String {
        return text
            .replace(Regex("[﴿﴾۝۞\\[\\]]"), " ")
            .replace(Regex("[0-9٠-٩]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
