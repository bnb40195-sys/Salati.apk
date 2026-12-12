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
    val sharePayload: String = textAr,
    val extraSections: List<Pair<String, String>> = emptyList()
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
    val preferDistinctSystemVoiceIndex: Int = 0,
    val supportsQuran: Boolean = true,
    val supportsNonQuranContent: Boolean = true
)

object ReaderVoicesCatalog {
    const val DEFAULT_VOICE_ID = "mishary_alafasy"

    val voices: List<ReaderVoiceProfile> = listOf(
        ReaderVoiceProfile(
            id = "mishary_alafasy",
            nameAr = "الشيخ مشاري راشد العفاسي",
            shortChipNameAr = "مشاري العفاسي",
            subtitleAr = "أذكار ورقية مع تلاوة حية للآيات",
            categoryAr = "أصوات القراء",
            ttsPitch = 0.95f,
            ttsRateMultiplier = 0.88f,
            everyAyahFolder = "Alafasy_128kbps",
            preferDistinctSystemVoiceIndex = 1,
            supportsQuran = true,
            supportsNonQuranContent = true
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
            preferDistinctSystemVoiceIndex = 2,
            supportsQuran = true,
            supportsNonQuranContent = true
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
            preferDistinctSystemVoiceIndex = 3,
            supportsQuran = true,
            supportsNonQuranContent = true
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
            preferDistinctSystemVoiceIndex = 4,
            supportsQuran = true,
            supportsNonQuranContent = true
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
            preferDistinctSystemVoiceIndex = 0,
            supportsQuran = true,
            supportsNonQuranContent = true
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
            preferDistinctSystemVoiceIndex = 1,
            supportsQuran = true,
            supportsNonQuranContent = true
        ),
        ReaderVoiceProfile(
            id = "fares_abbad",
            nameAr = "الشيخ فارس عباد",
            shortChipNameAr = "فارس عباد",
            subtitleAr = "أذكار وتحصين بنبرة قوية متزنة",
            categoryAr = "أصوات القراء",
            ttsPitch = 0.87f,
            ttsRateMultiplier = 0.85f,
            everyAyahFolder = "Fares_Abbad_64kbps",
            preferDistinctSystemVoiceIndex = 2,
            supportsQuran = true,
            supportsNonQuranContent = true
        ),
        ReaderVoiceProfile(
            id = "hudhaify_quran",
            nameAr = "الشيخ علي بن عبد الرحمن الحذيفي",
            shortChipNameAr = "الحذيفي",
            subtitleAr = "تلاوة متقنة خاشعة من المسجد النبوي (القرآن فقط)",
            categoryAr = "أصوات قراء القرآن الكريم فقط",
            ttsPitch = 0.89f,
            ttsRateMultiplier = 0.84f,
            everyAyahFolder = "Hudhaify_128kbps",
            preferDistinctSystemVoiceIndex = 0,
            supportsQuran = true,
            supportsNonQuranContent = false
        ),
        ReaderVoiceProfile(
            id = "sudais_quran",
            nameAr = "الشيخ عبد الرحمن السديس",
            shortChipNameAr = "السديس",
            subtitleAr = "تلاوة الحرم المكي الشريف (القرآن فقط)",
            categoryAr = "أصوات قراء القرآن الكريم فقط",
            ttsPitch = 0.92f,
            ttsRateMultiplier = 0.88f,
            everyAyahFolder = "Abdurrahmaan_As-Sudais_192kbps",
            preferDistinctSystemVoiceIndex = 1,
            supportsQuran = true,
            supportsNonQuranContent = false
        ),
        ReaderVoiceProfile(
            id = "husary_quran",
            nameAr = "الشيخ محمود خليل الحصري",
            shortChipNameAr = "الحصري",
            subtitleAr = "تلاوة تعليمية متقنة بأحكام التجويد (القرآن فقط)",
            categoryAr = "أصوات قراء القرآن الكريم فقط",
            ttsPitch = 0.88f,
            ttsRateMultiplier = 0.82f,
            everyAyahFolder = "Husary_128kbps",
            preferDistinctSystemVoiceIndex = 2,
            supportsQuran = true,
            supportsNonQuranContent = false
        ),
        ReaderVoiceProfile(
            id = "basit_quran",
            nameAr = "الشيخ عبد الباسط عبد الصمد",
            shortChipNameAr = "عبد الباسط",
            subtitleAr = "المصحف المرتل بصوت ندي خاشع (القرآن فقط)",
            categoryAr = "أصوات قراء القرآن الكريم فقط",
            ttsPitch = 0.91f,
            ttsRateMultiplier = 0.83f,
            everyAyahFolder = "Abdul_Basit_Murattal_192kbps",
            preferDistinctSystemVoiceIndex = 3,
            supportsQuran = true,
            supportsNonQuranContent = false
        ),
        ReaderVoiceProfile(
            id = "shatri_quran",
            nameAr = "الشيخ أبو بكر الشاطري",
            shortChipNameAr = "أبو بكر الشاطري",
            subtitleAr = "تلاوة عذبة مطمئنة للقرآن الكريم (القرآن فقط)",
            categoryAr = "أصوات قراء القرآن الكريم فقط",
            ttsPitch = 0.93f,
            ttsRateMultiplier = 0.86f,
            everyAyahFolder = "Abu_Bakr_Ash-Shaatree_128kbps",
            preferDistinctSystemVoiceIndex = 4,
            supportsQuran = true,
            supportsNonQuranContent = false
        ),
        ReaderVoiceProfile(
            id = "juhany_quran",
            nameAr = "الشيخ عبد الله عواد الجهني",
            shortChipNameAr = "عبد الله الجهني",
            subtitleAr = "تلاوة المسجد الحرام برواية حفص (القرآن فقط)",
            categoryAr = "أصوات قراء القرآن الكريم فقط",
            ttsPitch = 0.90f,
            ttsRateMultiplier = 0.87f,
            everyAyahFolder = "Abdullaah_3awwaad_Al-Juhaynee_128kbps",
            preferDistinctSystemVoiceIndex = 1,
            supportsQuran = true,
            supportsNonQuranContent = false
        ),
        ReaderVoiceProfile(
            id = "muhammad_jibril_quran",
            nameAr = "الشيخ محمد جبريل",
            shortChipNameAr = "محمد جبريل",
            subtitleAr = "تلاوة خاشعة مؤثرة (القرآن فقط)",
            categoryAr = "أصوات قراء القرآن الكريم فقط",
            ttsPitch = 0.92f,
            ttsRateMultiplier = 0.85f,
            everyAyahFolder = "Muhammad_Jibreel_128kbps",
            preferDistinctSystemVoiceIndex = 2,
            supportsQuran = true,
            supportsNonQuranContent = false
        ),
        ReaderVoiceProfile(
            id = "ali_jaber_quran",
            nameAr = "الشيخ علي جابر",
            shortChipNameAr = "علي جابر",
            subtitleAr = "تلاوة حجازية خاشعة من الحرم المكي (القرآن فقط)",
            categoryAr = "أصوات قراء القرآن الكريم فقط",
            ttsPitch = 0.90f,
            ttsRateMultiplier = 0.85f,
            everyAyahFolder = "Ali_Jaber_64kbps",
            preferDistinctSystemVoiceIndex = 0,
            supportsQuran = true,
            supportsNonQuranContent = false
        ),
        ReaderVoiceProfile(
            id = "tablawi_quran",
            nameAr = "الشيخ محمد محمود الطبلاوي",
            shortChipNameAr = "الطبلاوي",
            subtitleAr = "تلاوة مصرية أصيلة متقنة (القرآن فقط)",
            categoryAr = "أصوات قراء القرآن الكريم فقط",
            ttsPitch = 0.89f,
            ttsRateMultiplier = 0.84f,
            everyAyahFolder = "Mohammad_al_Tablaway_128kbps",
            preferDistinctSystemVoiceIndex = 1,
            supportsQuran = true,
            supportsNonQuranContent = false
        ),
        ReaderVoiceProfile(
            id = "khalifa_tunaiji_quran",
            nameAr = "الشيخ خليفة الطنيجي",
            shortChipNameAr = "خليفة الطنيجي",
            subtitleAr = "تلاوة هادئة واضحة المخارج (القرآن فقط)",
            categoryAr = "أصوات قراء القرآن الكريم فقط",
            ttsPitch = 0.92f,
            ttsRateMultiplier = 0.86f,
            everyAyahFolder = "khalefa_al_tunaiji_64kbps",
            preferDistinctSystemVoiceIndex = 2,
            supportsQuran = true,
            supportsNonQuranContent = false
        ),
        ReaderVoiceProfile(
            id = "abdullah_matroud_quran",
            nameAr = "الشيخ عبد الله المطرود",
            shortChipNameAr = "عبد الله المطرود",
            subtitleAr = "تلاوة خاشعة مؤثرة (القرآن فقط)",
            categoryAr = "أصوات قراء القرآن الكريم فقط",
            ttsPitch = 0.91f,
            ttsRateMultiplier = 0.85f,
            everyAyahFolder = "Abdullah_Matroud_128kbps",
            preferDistinctSystemVoiceIndex = 3,
            supportsQuran = true,
            supportsNonQuranContent = false
        ),
        ReaderVoiceProfile(
            id = "mahmoud_albanna_quran",
            nameAr = "الشيخ محمود علي البنا",
            shortChipNameAr = "محمود البنا",
            subtitleAr = "المصحف المرتل بأسلوب كلاسيكي رصين (القرآن فقط)",
            categoryAr = "أصوات قراء القرآن الكريم فقط",
            ttsPitch = 0.88f,
            ttsRateMultiplier = 0.83f,
            everyAyahFolder = "mahmoud_ali_al_banna_32kbps",
            preferDistinctSystemVoiceIndex = 4,
            supportsQuran = true,
            supportsNonQuranContent = false
        ),
        ReaderVoiceProfile(
            id = "mustafa_ismail_quran",
            nameAr = "الشيخ مصطفى إسماعيل",
            shortChipNameAr = "مصطفى إسماعيل",
            subtitleAr = "تلاوة خاشعة من التراث القرآني (القرآن فقط)",
            categoryAr = "أصوات قراء القرآن الكريم فقط",
            ttsPitch = 0.90f,
            ttsRateMultiplier = 0.84f,
            everyAyahFolder = "Mustafa_Ismail_48kbps",
            preferDistinctSystemVoiceIndex = 0,
            supportsQuran = true,
            supportsNonQuranContent = false
        ),
        ReaderVoiceProfile(
            id = "akram_alaqmi_quran",
            nameAr = "الشيخ أكرم العلاقمي",
            shortChipNameAr = "أكرم العلاقمي",
            subtitleAr = "تلاوة مطمئنة واضحة للقرآن الكريم (القرآن فقط)",
            categoryAr = "أصوات قراء القرآن الكريم فقط",
            ttsPitch = 0.93f,
            ttsRateMultiplier = 0.86f,
            everyAyahFolder = "Akram_AlAlaqimy_128kbps",
            preferDistinctSystemVoiceIndex = 1,
            supportsQuran = true,
            supportsNonQuranContent = false
        ),
        ReaderVoiceProfile(
            id = "muhsin_qasim_quran",
            nameAr = "الشيخ عبد المحسن القاسم",
            shortChipNameAr = "عبد المحسن القاسم",
            subtitleAr = "تلاوة المسجد النبوي الشريف (القرآن فقط)",
            categoryAr = "أصوات قراء القرآن الكريم فقط",
            ttsPitch = 0.91f,
            ttsRateMultiplier = 0.86f,
            everyAyahFolder = "Muhsin_Al_Qasim_192kbps",
            preferDistinctSystemVoiceIndex = 2,
            supportsQuran = true,
            supportsNonQuranContent = false
        ),
        ReaderVoiceProfile(
            id = "ibrahim_jibreen",
            nameAr = "الشيخ إبراهيم الجبرين",
            shortChipNameAr = "إبراهيم الجبرين",
            subtitleAr = "نبرة هادئة واضحة للسيرة النبوية والأحاديث",
            categoryAr = "أصوات المعلومات والسنة والقصص",
            ttsPitch = 0.96f,
            ttsRateMultiplier = 0.86f,
            everyAyahFolder = null,
            preferDistinctSystemVoiceIndex = 0,
            supportsQuran = false,
            supportsNonQuranContent = true
        ),
        ReaderVoiceProfile(
            id = "omar_alarabi",
            nameAr = "القارئ عمر هشام العربي",
            shortChipNameAr = "عمر العربي",
            subtitleAr = "إلقاء دافئ متزن لقصص الأنبياء والتائبين",
            categoryAr = "أصوات المعلومات والسنة والقصص",
            ttsPitch = 0.89f,
            ttsRateMultiplier = 0.85f,
            everyAyahFolder = null,
            preferDistinctSystemVoiceIndex = 1,
            supportsQuran = false,
            supportsNonQuranContent = true
        ),
        ReaderVoiceProfile(
            id = "salah_budair",
            nameAr = "الشيخ صلاح البدير",
            shortChipNameAr = "صلاح البدير",
            subtitleAr = "أسلوب مهيب مترابط لأركان الإسلام والصلوات",
            categoryAr = "أصوات المعلومات والسنة والقصص",
            ttsPitch = 0.86f,
            ttsRateMultiplier = 0.83f,
            everyAyahFolder = null,
            preferDistinctSystemVoiceIndex = 2,
            supportsQuran = false,
            supportsNonQuranContent = true
        ),
        ReaderVoiceProfile(
            id = "saud_shuraim_narration",
            nameAr = "الشيخ سعود الشريم",
            shortChipNameAr = "سعود الشريم",
            subtitleAr = "سرد رصين لقصص القرآن والغزوات والسنة",
            categoryAr = "أصوات المعلومات والسنة والقصص",
            ttsPitch = 0.93f,
            ttsRateMultiplier = 0.90f,
            everyAyahFolder = null,
            preferDistinctSystemVoiceIndex = 3,
            supportsQuran = false,
            supportsNonQuranContent = true
        ),
        ReaderVoiceProfile(
            id = "ahmed_alajmi_narration",
            nameAr = "الشيخ أحمد بن علي العجمي",
            shortChipNameAr = "أحمد العجمي",
            subtitleAr = "صوت خاشع واضح لقراءة السنة النبوية والغزوات والقصص",
            categoryAr = "أصوات المعلومات والسنة والقصص",
            ttsPitch = 0.94f,
            ttsRateMultiplier = 0.87f,
            everyAyahFolder = null,
            preferDistinctSystemVoiceIndex = 4,
            supportsQuran = false,
            supportsNonQuranContent = true
        ),
        ReaderVoiceProfile(
            id = "muhammad_ayyub_narration",
            nameAr = "الشيخ محمد أيوب",
            shortChipNameAr = "محمد أيوب",
            subtitleAr = "أداء مدني متزن لقراءة المعلومات الإسلامية والقصص",
            categoryAr = "أصوات المعلومات والسنة والقصص",
            ttsPitch = 0.90f,
            ttsRateMultiplier = 0.84f,
            everyAyahFolder = null,
            preferDistinctSystemVoiceIndex = 0,
            supportsQuran = false,
            supportsNonQuranContent = true
        )
    )

    fun getVoiceById(id: String): ReaderVoiceProfile {
        return voices.find { it.id == id } ?: voices.first()
    }

    fun voicesForContext(
        domain: ReaderContentDomain? = null,
        isQuranContent: Boolean = false
    ): List<ReaderVoiceProfile> {
        return when {
            isQuranContent -> voices.filter { it.supportsQuran }
            else -> voices.filter { it.supportsNonQuranContent }
        }
    }

    fun resolveEffectiveVoiceForItem(
        voiceId: String,
        item: ReaderPlayableItem?
    ): ReaderVoiceProfile {
        val selected = getVoiceById(voiceId)
        val isQuran = item?.surahNumber != null
        return if (isQuran && !selected.supportsQuran) {
            getVoiceById(DEFAULT_VOICE_ID)
        } else {
            selected
        }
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
            id = "emerald_lantern",
            titleAr = "مصباح الزمرد والهلال",
            subtitleAr = "أجواء رمضانية زمردية دافئة مع الفانوس الذهبي",
            type = ReaderBackgroundType.DRAWABLE_IMAGE,
            primaryColorHex = 0xFF0A2E25,
            secondaryColorHex = 0xFF041410,
            headerGlowColorHex = 0xFFFFD54F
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
