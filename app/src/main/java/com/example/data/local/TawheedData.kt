package com.example.data.local

enum class TawheedDivisionIconType {
    RUBUBIYYAH_GLOBE,
    ULUHIYYAH_HANDS,
    ASMA_QURAN
}

enum class TawheedConditionIconType {
    KNOWLEDGE_ILM,
    CERTAINTY_YAQEEN,
    SINCERITY_IKHLAS,
    TRUTHFULNESS_SIDQ,
    LOVE_MAHABBAH,
    SUBMISSION_INQIYAD,
    ACCEPTANCE_QABOOL,
    DISBELIEF_IN_TAGHUT
}

enum class NullifierIconType {
    SHIRK,
    INTERMEDIARIES,
    NOT_DECLARING_KUFR,
    TAGHUT_RULING,
    HATRED_OF_DEEN,
    MOCKERY,
    MAGIC,
    SUPPORTING_DISBELIEVERS,
    LEAVING_SHARIAH,
    TURNING_AWAY
}

data class TawheedIntroInfo(
    val titleAr: String,
    val badgeAr: String,
    val summaryAr: String,
    val pillarsOfShahadahAr: String,
    val quranAndHadithAr: String,
    val virtuesAndFruitsAr: String
)

data class TawheedDivisionEntry(
    val id: String,
    val orderNumber: Int,
    val titleAr: String,
    val summaryAr: String,
    val accentHex: Long,
    val iconType: TawheedDivisionIconType,
    val quranAndHadithEvidenceAr: String,
    val detailedExplanationAr: String,
    val practicalApplicationAr: String
)

data class TawheedConditionEntry(
    val id: String,
    val orderNumber: Int,
    val titleAr: String,
    val oppositeAr: String,
    val accentHex: Long,
    val iconType: TawheedConditionIconType,
    val quranAndHadithEvidenceAr: String,
    val detailedExplanationAr: String
)

data class IslamNullifierEntry(
    val id: String,
    val orderNumber: Int,
    val titleAr: String,
    val summaryAr: String,
    val iconType: NullifierIconType,
    val quranAndHadithEvidenceAr: String,
    val detailedExplanationAr: String,
    val preventionAr: String
)

object TawheedData {

    val intro = TawheedIntroInfo(
        titleAr = "لا إله إلا الله",
        badgeAr = "كلمة التوحيد ومفتاح الجنة",
        summaryAr = "هي كلمة التقوى، ومفتاح الجنة. التوحيد هو إفراد الله سبحانه بالخلق والملك والتدبير، وإفراده بالعبادة، وإثبات ما أثبته لنفسه.",
        pillarsOfShahadahAr = """
            تقوم كلمة «لا إله إلا الله» على ركنين عظيمين لا يصح التوحيد إلا باجتماعهما:
            1. النفي: في قوله «لا إله» أي نفي استحقاق الألوهية والعبادة عن كل ما سوى الله من المخلوقات مهما عظم قدرها.
            2. الإثبات: في قوله «إلا الله» أي إثبات استحقاق العبادة والألوهية الكاملة لله وحده لا شريك له.
        """.trimIndent(),
        quranAndHadithAr = """
            • قال الله تعالى: ﴿فَاعْلَمْ أَنَّهُ لَا إِلَٰهَ إِلَّا اللَّهُ وَاسْتَغْفِرْ لِذَنبِكَ﴾ [محمد: 19]
            • وقال سبحانه: ﴿شَهِدَ اللَّهُ أَنَّهُ لَا إِلَٰهَ إِلَّا هُوَ وَالْمَلَائِكَةُ وَأُولُو الْعِلْمِ قَائِمًا بِالْقِسْطِ﴾ [آل عمران: 18]
            • وقال رسول الله ﷺ: «مَنْ كَانَ آخِرُ كَلَامِهِ لَا إِلَهَ إِلَّا اللَّهُ دَخَلَ الْجَنَّةَ». (رواه أبو داود: 3116)
            • وقال ﷺ: «الْإِيمَانُ بِضْعٌ وَسَبْعُونَ شُعْبَةً، فَأَفْضَلُهَا قَوْلُ لَا إِلَهَ إِلَّا اللَّهُ». (رواه مسلم: 35)
        """.trimIndent(),
        virtuesAndFruitsAr = """
            • أنها أعظم سبب لمغفرة الذنوب وتفريج الكروب ونجاة العبد من الخلود في النار.
            • تحقق الأمن التام والهداية في الدنيا والآخرة: ﴿الَّذِينَ آمَنُوا وَلَمْ يَلْبِسُوا إِيمَانَهُم بِظُلْمٍ أُولَٰئِكَ لَهُمُ الْأَمْنُ وَهُم مُّهْتَدُونَ﴾ [الأنعام: 82].
            • تحرر قلب المؤمن من التعلق بغير الله أو الخوف والرجاء في المخلوقين.
        """.trimIndent()
    )

    val divisions: List<TawheedDivisionEntry> = listOf(
        TawheedDivisionEntry(
            id = "tawheed_rububiyyah",
            orderNumber = 1,
            titleAr = "توحيد الربوبية",
            summaryAr = "الإقرار الجازم بأن الله وحده هو الخالق، الرازق، المالك، المدبر لجميع الأمور.",
            accentHex = 0xFF38BDF8,
            iconType = TawheedDivisionIconType.RUBUBIYYAH_GLOBE,
            quranAndHadithEvidenceAr = """
                • قال الله تعالى: ﴿الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ﴾ [الفاتحة: 2]
                • وقال سبحانه: ﴿أَلَا لَهُ الْخَلْقُ وَالْأَمْرُ ۗ تَبَارَكَ اللَّهُ رَبُّ الْعَالَمِينَ﴾ [الأعراف: 54]
                • وقال تعالى: ﴿قُلْ مَن يَرْزُقُكُم مِّنَ السَّمَاءِ وَالْأَرْضِ أَمَّن يَمْلِكُ السَّمْعَ وَالْأَبْصَارَ﴾ [يونس: 31]
            """.trimIndent(),
            detailedExplanationAr = "هو اعتقاد تفرد الله تعالى بأفعاله جل وعلا؛ فهو وحده الخالق من العدم، المالك لكل شيء، المحيي والمميت، الرازق للخلائق، المدبر لشؤون السماوات والأرض لا معقّب لحكمه ولا شريك له في ملكه. وهذا النوع أقرّ به عموم الناس فطرةً، ولكنه لا يكفي وحده للدخول في الإسلام ما لم يُفرده العبد بالعبادة.",
            practicalApplicationAr = "تعميق التوكل على الله وحده في الرزق والأجل، والرضا بقضائه وقدره، واليقين أن الأمر كله بيده سبحانه."
        ),
        TawheedDivisionEntry(
            id = "tawheed_uluhiyyah",
            orderNumber = 2,
            titleAr = "توحيد الألوهية",
            summaryAr = "إفراد الله بأفعال العباد من صلاة ودعاء وذبح. فلا يُعبد إلا الله.",
            accentHex = 0xFFFBBF24,
            iconType = TawheedDivisionIconType.ULUHIYYAH_HANDS,
            quranAndHadithEvidenceAr = """
                • قال الله تعالى: ﴿إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ﴾ [الفاتحة: 5]
                • وقال سبحانه: ﴿وَمَا خَلَقْتُ الْجِنَّ وَالْإِنسَ إِلَّا لِيَعْبُدُونِ﴾ [الذاريات: 56]
                • وقال تعالى: ﴿قُلْ إِنَّ صَلَاتِي وَنُسُكِي وَمَحْيَايَ وَمَمَاتِي لِلَّهِ رَبِّ الْعَالَمِينَ﴾ [الأنعام: 162]
                • وقال ﷺ لمعاذ بن جبل: «فَلْيَكُنْ أَوَّلَ مَا تَدْعُوهُمْ إِلَيْهِ شَهَادَةُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ» وفي رواية: «إِلَى أَنْ يُوَحِّدُوا اللَّهَ». (متفق عليه)
            """.trimIndent(),
            detailedExplanationAr = "يُسمى أيضاً «توحيد العبادة»، وهو الغاية التي خُلق لأجلها الخلق وأُرسلت بها الرسل جميعاً؛ ومعناه إخلاص جميع أنواع العبادات الظاهرة والباطنة لله وحده — من صلاة وصيام ودعاء واستغاثة وخوف ورجاء وتوكل وذبح ونذر — فلا يُصرف شيء منها لملك مقرب ولا نبي مرسل فضلاً عن غيرهم.",
            practicalApplicationAr = "تحقيق الإخلاص في كل طاعة، وعدم سؤال غير الله فيما لا يقدر عليه إلا الله، وتنقية القلب من الرياء والشرك الأصغر والأكبر."
        ),
        TawheedDivisionEntry(
            id = "tawheed_asma_sifat",
            orderNumber = 3,
            titleAr = "الأسماء والصفات",
            summaryAr = "إثبات ما أثبته الله لنفسه من الأسماء والصفات من غير تحريف.",
            accentHex = 0xFF34D399,
            iconType = TawheedDivisionIconType.ASMA_QURAN,
            quranAndHadithEvidenceAr = """
                • قال الله تعالى: ﴿لَيْسَ كَمِثْلِهِ شَيْءٌ ۖ وَهُوَ السَّمِيعُ الْبَصِيرُ﴾ [الشورى: 11]
                • وقال سبحانه: ﴿وَلِلَّهِ الْأَسْمَاءُ الْحُسْنَىٰ فَادْعُوهُ بِهَا﴾ [الأعراف: 180]
                • وقال رسول الله ﷺ: «إِنَّ لِلَّهِ تِسْعَةً وَتِسْعِينَ اسْمًا مِائَةً إِلَّا وَاحِدًا، مَنْ أَحْصَاهَا دَخَلَ الْجَنَّةَ». (متفق عليه)
            """.trimIndent(),
            detailedExplanationAr = "هو الإيمان الجازم بكل ما أثبته الله لنفسه في كتابه الكريم أو أثبته له رسوله ﷺ في سنته الصحيحة من الأسماء الحسنى والصفات العلى على الوجه اللائق بجلاله وعظمته، من غير تحريف لألفاظها أو معانيها، ولا تعطيل لها، ولا تكييف لكيفيتها، ولا تمثيل لها بصفات المخلوقين.",
            practicalApplicationAr = "دعاء الله بأسمائه الحسنى المناسبة لكل حال، واستشعار رقابة السميع البصير، وحسن الظن بالرحمن الرحيم."
        )
    )

    val conditions: List<TawheedConditionEntry> = listOf(
        TawheedConditionEntry(
            id = "cond_ilm",
            orderNumber = 1,
            titleAr = "العلم",
            oppositeAr = "المنافي للجهل",
            accentHex = 0xFFFACC15,
            iconType = TawheedConditionIconType.KNOWLEDGE_ILM,
            quranAndHadithEvidenceAr = "قال تعالى: ﴿فَاعْلَمْ أَنَّهُ لَا إِلَٰهَ إِلَّا اللَّهُ﴾ [محمد: 19]، وقال ﷺ: «مَنْ مَاتَ وَهُوَ يَعْلَمُ أَنَّهُ لَا إِلَهَ إِلَّا اللَّهُ دَخَلَ الْجَنَّةَ» (رواه مسلم: 26).",
            detailedExplanationAr = "معرفة معنى «لا إله إلا الله» نفياً وإثباتاً، وأن لا معبود بحق إلا الله؛ فلا ينفع النطق بها مع الجهل التام بمعناها وما تقتضيه."
        ),
        TawheedConditionEntry(
            id = "cond_yaqeen",
            orderNumber = 2,
            titleAr = "اليقين",
            oppositeAr = "المنافي للشك",
            accentHex = 0xFF4ADE80,
            iconType = TawheedConditionIconType.CERTAINTY_YAQEEN,
            quranAndHadithEvidenceAr = "قال تعالى: ﴿إِنَّمَا الْمُؤْمِنُونَ الَّذِينَ آمَنُوا بِاللَّهِ وَرَسُولِهِ ثُمَّ لَمْ يَرْتَابُوا﴾ [الحجرات: 15]، وقال ﷺ: «أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ، وَأَنِّي رَسُولُ اللَّهِ، لَا يَلْقَى اللَّهَ بِهِمَا عَبْدٌ غَيْرَ شَاكٍّ فِيهِمَا إِلَّا دَخَلَ الْجَنَّةَ» (رواه مسلم: 27).",
            detailedExplanationAr = "أن يكون قائلها مستيقناً بمدلول هذه الكلمة يقيناً جازماً في قلبه لا يخالطه شك ولا تردد ولا ارتياب."
        ),
        TawheedConditionEntry(
            id = "cond_ikhlas",
            orderNumber = 3,
            titleAr = "الإخلاص",
            oppositeAr = "المنافي للشرك",
            accentHex = 0xFFFB7185,
            iconType = TawheedConditionIconType.SINCERITY_IKHLAS,
            quranAndHadithEvidenceAr = "قال تعالى: ﴿وَمَا أُمِرُوا إِلَّا لِيَعْبُدُوا اللَّهَ مُخْلِصِينَ لَهُ الدِّينَ حُنَفَاءَ﴾ [البينة: 5]، وقال ﷺ: «أَسْعَدُ النَّاسِ بِشَفَاعَتِي يَوْمَ الْقِيَامَةِ مَنْ قَالَ لَا إِلَهَ إِلَّا اللَّهُ خَالِصًا مِنْ قَلْبِهِ أَوْ نَفْسِهِ» (رواه البخاري: 99).",
            detailedExplanationAr = "تصفية العمل والقلب عن شوائب الشرك كله — كبيره وصغيره — وإرادة وجه الله وحده في العبادة والقول والعمل."
        ),
        TawheedConditionEntry(
            id = "cond_sidq",
            orderNumber = 4,
            titleAr = "الصدق",
            oppositeAr = "المنافي للنفاق",
            accentHex = 0xFF60A5FA,
            iconType = TawheedConditionIconType.TRUTHFULNESS_SIDQ,
            quranAndHadithEvidenceAr = "قال تعالى: ﴿أَحَسِبَ النَّاسُ أَن يُتْرَكُوا أَن يَقُولُوا آمَنَّا وَهُمْ لَا يُفْتَنُونَ ۝ وَلَقَدْ فَتَنَّا الَّذِينَ مِن قَبْلِهِمْ فَلَيَعْلَمَنَّ اللَّهُ الَّذِينَ صَدَقُوا وَلَيَعْلَمَنَّ الْكَاذِبِينَ﴾ [العنكبوت: 2-3]، وقال ﷺ: «مَا مِنْ أَحَدٍ يَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَأَنَّ مُحَمَّدًا رَسُولُ اللَّهِ صِدْقًا مِنْ قَلْبِهِ إِلَّا حَرَّمَهُ اللَّهُ عَلَى النَّارِ» (متفق عليه).",
            detailedExplanationAr = "أن يقولها بلسانه مواطئاً قلبه، صادقاً في إيمانه لا كالمنافقين الذين يقولون بألسنتهم ما ليس في قلوبهم."
        ),
        TawheedConditionEntry(
            id = "cond_mahabbah",
            orderNumber = 5,
            titleAr = "المحبة",
            oppositeAr = "لله ولرسوله",
            accentHex = 0xFFF472B6,
            iconType = TawheedConditionIconType.LOVE_MAHABBAH,
            quranAndHadithEvidenceAr = "قال تعالى: ﴿وَمِنَ النَّاسِ مَن يَتَّخِذُ مِن دُونِ اللَّهِ أَندَادًا يُحِبُّونَهُمْ كَحُبِّ اللَّهِ ۖ وَالَّذِينَ آمَنُوا أَشَدُّ حُبًّا لِّلَّهِ﴾ [البقرة: 165]، وقال ﷺ: «ثَلَاثٌ مَنْ كُنَّ فِيهِ وَجَدَ حَلَاوَةَ الْإِيمَانِ: أَنْ يَكُونَ اللَّهُ وَرَسُولُهُ أَحَبَّ إِلَيْهِ مِمَّا سِوَاهُمَا...» (متفق عليه).",
            detailedExplanationAr = "محبة هذه الكلمة العظيمة وما تقتضيه، ومحبة الله ورسوله ﷺ وأهل التوحيد، وبغض ما ينافيها من الشرك والكفر والنفاق."
        ),
        TawheedConditionEntry(
            id = "cond_inqiyad",
            orderNumber = 6,
            titleAr = "الإنقياد",
            oppositeAr = "لأمر الله",
            accentHex = 0xFFC084FC,
            iconType = TawheedConditionIconType.SUBMISSION_INQIYAD,
            quranAndHadithEvidenceAr = "قال تعالى: ﴿وَأَنِيبُوا إِلَىٰ رَبِّكُمْ وَأَسْلِمُوا لَهُ﴾ [الزمر: 54]، وقال سبحانه: ﴿وَمَن يُسْلِمْ وَجْهَهُ إِلَى اللَّهِ وَهُوَ مُحْسِنٌ فَقَدِ اسْتَمْسَكَ بِالْعُرْوَةِ الْوُثْقَىٰ﴾ [لقمان: 22].",
            detailedExplanationAr = "الاستسلام التام لحكم الله وشرعه، والطاعة الفعلية بأداء الفرائض واجتناب المحارم والانقياد لرسول الله ﷺ."
        ),
        TawheedConditionEntry(
            id = "cond_qabool",
            orderNumber = 7,
            titleAr = "القبول",
            oppositeAr = "عدم الرد",
            accentHex = 0xFFFB923C,
            iconType = TawheedConditionIconType.ACCEPTANCE_QABOOL,
            quranAndHadithEvidenceAr = "قال تعالى عن المكذبين: ﴿إِنَّهُمْ كَانُوا إِذَا قِيلَ لَهُمْ لَا إِلَٰهَ إِلَّا اللَّهُ يَسْتَكْبِرُونَ﴾ [الصافات: 35]، وقال سبحانه: ﴿وَكَذَٰلِكَ مَا أَرْسَلْنَا مِن قَبْلِكَ فِي قَرْيَةٍ مِّن نَّذِيرٍ إِلَّا قَالَ مُتْرَفُوهَا إِنَّا وَجَدْنَا آبَاءَنَا عَلَىٰ أُمَّةٍ﴾ [الزخرف: 23].",
            detailedExplanationAr = "قبول ما اقتضته هذه الكلمة بقلبه ولسانه، وتلقي أحكام الله بالرضا والتسليم دون ردّ أو استكبار أو اعتراض."
        ),
        TawheedConditionEntry(
            id = "cond_taghut",
            orderNumber = 8,
            titleAr = "الكفر بالطاغوت",
            oppositeAr = "البراءة من كل معبود",
            accentHex = 0xFF94A3B8,
            iconType = TawheedConditionIconType.DISBELIEF_IN_TAGHUT,
            quranAndHadithEvidenceAr = "قال تعالى: ﴿فَمَن يَكْفُرْ بِالطَّاغُوتِ وَيُؤْمِن بِاللَّهِ فَقَدِ اسْتَمْسَكَ بِالْعُرْوَةِ الْوُثْقَىٰ لَا انفِصَامَ لَهَا﴾ [البقرة: 256]، وقال ﷺ: «مَنْ قَالَ لَا إِلَهَ إِلَّا اللَّهُ وَكَفَرَ بِمَا يُعْبَدُ مِنْ دُونِ اللَّهِ حَرُمَ مَالُهُ وَدَمُهُ» (رواه مسلم: 23).",
            detailedExplanationAr = "البراءة من كل ما يُعبد من دون الله تعالى، واعتقاد بطلان عبادة غير الله وتركها والبعد عنها، وإفراد الله وحده بالعبادة."
        )
    )

    val nullifiers: List<IslamNullifierEntry> = listOf(
        IslamNullifierEntry(
            id = "null_01_shirk",
            orderNumber = 1,
            titleAr = "1. الشرك في عبادة الله",
            summaryAr = "دعاء الأموات أو الذبح للجن.",
            iconType = NullifierIconType.SHIRK,
            quranAndHadithEvidenceAr = "قال الله تعالى: ﴿إِنَّ اللَّهَ لَا يَغْفِرُ أَن يُشْرَكَ بِهِ وَيَغْفِرُ مَا دُونَ ذَٰلِكَ لِمَن يَشَاءُ﴾ [النساء: 48]، وقال سبحانه: ﴿إِنَّهُ مَن يُشْرِكْ بِاللَّهِ فَقَدْ حَرَّمَ اللَّهُ عَلَيْهِ الْجَنَّةَ وَمَأْوَاهُ النَّارُ﴾ [المائدة: 72].",
            detailedExplanationAr = "أعظم النواقض وأخطرها: صرف أي نوع من أنواع العبادة لغير الله تعالى، كالذبح لغير الله كالجن أو القبور، أو دعاء الأموات والغائبين والاستغاثة بهم وطلب قضاء الحاجات وتفريج الكربات منهم.",
            preventionAr = "إفراد الله وحده بالدعاء والاستعانة والذبح والنذر، والتعلم المستمر لأبواب التوحيد."
        ),
        IslamNullifierEntry(
            id = "null_02_intermediaries",
            orderNumber = 2,
            titleAr = "2. اتخاذ الوسائط",
            summaryAr = "من جعل بينه وبين الله وسائط.",
            iconType = NullifierIconType.INTERMEDIARIES,
            quranAndHadithEvidenceAr = "قال تعالى: ﴿وَالَّذِينَ اتَّخَذُوا مِن دُونِهِ أَوْلِيَاءَ مَا نَعْبُدُهُمْ إِلَّا لِيُقَرِّبُونَا إِلَى اللَّهِ زُلْفَىٰ﴾ [الزمر: 3]، وقال سبحانه: ﴿وَإِذَا سَأَلَكَ عِبَادِي عَنِّي فَإِنِّي قَرِيبٌ ۖ أُجِيبُ دَعْوَةَ الدَّاعِ إِذَا دَعَانِ﴾ [البقرة: 186].",
            detailedExplanationAr = "من جعل بينه وبين الله وسائط يدعوهم ويسألهم الشفاعة ويتوكل عليهم كفعل مشركي الجاهلية؛ فإن الله قريب سميع يجيب دعاء من دعاه بلا حاجب ولا واسطة.",
            preventionAr = "سؤال الله مباشرةً دون واسطة، وطلب الشفاعة من الله وحده يوم القيامة بعد رضاه وإذنه."
        ),
        IslamNullifierEntry(
            id = "null_03_kufr_judgment",
            orderNumber = 3,
            titleAr = "3. عدم تكفير المشركين",
            summaryAr = "من شك في كفرهم أو صحح مذهبهم.",
            iconType = NullifierIconType.NOT_DECLARING_KUFR,
            quranAndHadithEvidenceAr = "قال تعالى: ﴿وَمَن يَبْتَغِ غَيْرَ الْإِسْلَامِ دِينًا فَلَن يُقْبَلَ مِنْهُ وَهُوَ فِي الْآخِرَةِ مِنَ الْخَاسِرِينَ﴾ [آل عمران: 85]، وقال سبحانه: ﴿إِنَّ الَّذِينَ كَفَرُوا مِنْ أَهْلِ الْكِتَابِ وَالْمُشْرِكِينَ فِي نَارِ جَهَنَّمَ خَالِدِينَ فِيهَا﴾ [البينة: 6].",
            detailedExplanationAr = "من لم يعتقد بطلان أديان الكفر والشرك الصريحة التي أخبر الله ورسوله بكفر أهلها، أو شك في كفرهم، أو صحح مذاهبهم الباطلة، فذلك تكذيب لنصوص القرآن والسنة القاطعة.",
            preventionAr = "اليقين بأن دين الإسلام هو الحق وحده المنسوخ به ما قبله، مع التزام العدل وحسن الدعوة مع الناس."
        ),
        IslamNullifierEntry(
            id = "null_04_taghut_ruling",
            orderNumber = 4,
            titleAr = "4. تفضيل حكم الطاغوت",
            summaryAr = "اعتقاد أن حكم غير الله أحسن.",
            iconType = NullifierIconType.TAGHUT_RULING,
            quranAndHadithEvidenceAr = "قال تعالى: ﴿أَفَحُكْمَ الْجَاهِلِيَّةِ يَبْغُونَ ۚ وَمَنْ أَحْسَنُ مِنَ اللَّهِ حُكْمًا لِّقَوْمٍ يُوقِنُونَ﴾ [المائدة: 50]، وقال سبحانه: ﴿وَمَن لَّمْ يَحْكُم بِمَا أَنزَلَ اللَّهُ فَأُولَٰئِكَ هُمُ الْكَافِرُونَ﴾ [المائدة: 44].",
            detailedExplanationAr = "من اعتقد أن هدي غير النبي ﷺ أكمل من هديه، أو أن حكم غير الله وأنظمة البشر أحسن أو أصلح للناس من شرع الله العدل الحكيم، أو فضّل حكم الطواغيت على حكم الله.",
            preventionAr = "تعظيم شريعة الله واليقين بكمالها وصلاحيتها لكل زمان ومكان."
        ),
        IslamNullifierEntry(
            id = "null_05_hatred_deen",
            orderNumber = 5,
            titleAr = "5. بغض شيء من الدين",
            summaryAr = "ولو عمل به.",
            iconType = NullifierIconType.HATRED_OF_DEEN,
            quranAndHadithEvidenceAr = "قال الله تعالى: ﴿ذَٰلِكَ بِأَنَّهُمْ كَرِهُوا مَا أَنزَلَ اللَّهُ فَأَحْبَطَ أَعْمَالَهُمْ﴾ [محمد: 9].",
            detailedExplanationAr = "من أبغض بقلبه شيئاً مما جاء به الرسول ﷺ من أحكام الإسلام وشعائره وآدابه، ولو أدّى ذلك العمل بجوارحه ظاهراً، فكراهية ما أنزل الله تحبط العمل وتناقض أصل المحبة والقبول.",
            preventionAr = "تربية النفس على محبة أحكام الله والانشراح لها، والانتباه إلى أن الاستثقال الطبعي للمشقة يختلف عن كراهة التشريع وبغضه."
        ),
        IslamNullifierEntry(
            id = "null_06_mockery",
            orderNumber = 6,
            titleAr = "6. الاستهزاء بالدين",
            summaryAr = "الاستهزاء بالله أو آياته أو رسوله.",
            iconType = NullifierIconType.MOCKERY,
            quranAndHadithEvidenceAr = "قال الله تعالى: ﴿وَلَئِن سَأَلْتَهُمْ لَيَقُولُنَّ إِنَّمَا كُنَّا نَخُوضُ وَنَلْعَبُ ۚ قُلْ أَبِاللَّهِ وَآيَاتِهِ وَرَسُولِهِ كُنتُمْ تَسْتَهْزِئُونَ ۝ لَا تَعْتَذِرُوا قَدْ كَفَرْتُم بَعْدَ إِيمَانِكُمْ﴾ [التوبة: 65-66].",
            detailedExplanationAr = "السخرية أو التنكيت أو الانتقاص من الله تعالى، أو كتابه العزيز، أو نبيه ﷺ، أو شعائر الدين وثوابه وعقابه — ولو على سبيل الهزل والضحك — يناقض تعظيم الله وحرمة دينه.",
            preventionAr = "تعظيم شعائر الله، وحفظ اللسان، واجتناب مجالس السخرية بالدين وأهله."
        ),
        IslamNullifierEntry(
            id = "null_07_magic",
            orderNumber = 7,
            titleAr = "7. السحر",
            summaryAr = "ومنه الصرف والعطف.",
            iconType = NullifierIconType.MAGIC,
            quranAndHadithEvidenceAr = "قال الله تعالى: ﴿وَمَا يُعَلِّمَانِ مِنْ أَحَدٍ حَتَّىٰ يَقُولَا إِنَّمَا نَحْنُ فِتْنَةٌ فَلَا تَكْفُرْ﴾ [البقرة: 102]، وقال تعالى: ﴿وَلَا يُفْلِحُ السَّاحِرُ حَيْثُ أَتَىٰ﴾ [طه: 69].",
            detailedExplanationAr = "السحر الحقيقي الذي يتعاطاه السحرة بالاستعانة بالشياطين والكفر بالله للتفريق بين المرء وزوجه (الصرف) أو استمالة القلوب المحرمة (العطف)؛ ومن تعلمه أو عمله أو رضي به وقع في الكفر الصريح.",
            preventionAr = "التحصن بالقرآن والرقية الشرعية والأذكار اليومية، والتحذير التام من إتيان السحرة والكهان والعرافين."
        ),
        IslamNullifierEntry(
            id = "null_08_supporting_enemies",
            orderNumber = 8,
            titleAr = "8. مظاهرة المشركين",
            summaryAr = "معاونتهم ضد المسلمين.",
            iconType = NullifierIconType.SUPPORTING_DISBELIEVERS,
            quranAndHadithEvidenceAr = "قال الله تعالى: ﴿يَا أَيُّهَا الَّذِينَ آمَنُوا لَا تَتَّخِذُوا الْيَهُودَ وَالنَّصَارَىٰ أَوْلِيَاءَ ۘ بَعْضُهُمْ أَوْلِيَاءُ بَعْضٍ ۚ وَمَن يَتَوَلَّهُم مِّنكُمْ فَإِنَّهُ مِنْهُمْ﴾ [المائدة: 51].",
            detailedExplanationAr = "مناصرة المشركين والمحاربين ومعاونتهم على المسلمين ومظاهرتهم محبةً لدينهم أو رغبةً في هزيمة أهل الإسلام، بخلاف التعامل الدنيوي المباح بالعدل والقسط مع غير المحاربين.",
            preventionAr = "تحقيق الولاء لله ورسوله والمؤمنين ونصرة إخواننا بالحق والعدل."
        ),
        IslamNullifierEntry(
            id = "null_09_leaving_shariah",
            orderNumber = 9,
            titleAr = "9. اعتقاد الخروج عن الشريعة",
            summaryAr = "كما وسع الخضر الخروج عن شريعة موسى.",
            iconType = NullifierIconType.LEAVING_SHARIAH,
            quranAndHadithEvidenceAr = "قال الله تعالى: ﴿قُلْ يَا أَيُّهَا النَّاسُ إِنِّي رَسُولُ اللَّهِ إِلَيْكُمْ جَمِيعًا﴾ [الأعراف: 158]، وقال سبحانه: ﴿وَمَا أَرْسَلْنَاكَ إِلَّا كَافَّةً لِّلنَّاسِ بَشِيرًا وَنَذِيرًا﴾ [سبأ: 28].",
            detailedExplanationAr = "من اعتقد أن لبعض الأولياء أو الخاصة سعةً في ترك شريعة محمد ﷺ والعبادات المفروضة بدعوى الوصول إلى الحقيقة، قياساً فاسداً على خروج الخضر عن شريعة موسى عليه السلام التي كانت لقومه خاصة، بخلاف رسالة محمد ﷺ العامة لكل الثقلين.",
            preventionAr = "العلم بأن كل مسلم — مهما بلغ صلاحه — مكلَّف بشريعة محمد ﷺ حتى الموت: ﴿وَاعْبُدْ رَبَّكَ حَتَّىٰ يَأْتِيَكَ الْيَقِينُ﴾."
        ),
        IslamNullifierEntry(
            id = "null_10_turning_away",
            orderNumber = 10,
            titleAr = "10. الإعراض عن دين الله",
            summaryAr = "لا يتعلمه ولا يعمل به.",
            iconType = NullifierIconType.TURNING_AWAY,
            quranAndHadithEvidenceAr = "قال الله تعالى: ﴿وَمَنْ أَظْلَمُ مِمَّن ذُكِّرَ بِآيَاتِ رَبِّهِ ثُمَّ أَعْرَضَ عَنْهَا ۚ إِنَّا مِنَ الْمُجْرِمِينَ مُنتَقِمُونَ﴾ [السجدة: 22]، وقال سبحانه: ﴿وَالَّذِينَ كَفَرُوا عَمَّا أُنذِرُوا مُعْرِضُونَ﴾ [الأحقاف: 3].",
            detailedExplanationAr = "الإعراض الكلي عن دين الله بحيث يترك الإنسان تعلم أصل الدين الذي يصح به إسلامه ولا يرفع به رأساً ولا يعمل بشيء منه مطلقاً، بخلاف المسلم العاصي المقر بدينه المقصّر في بعض الواجبات.",
            preventionAr = "الحرص الدائم على طلب العلم الواجب، وتعلم العقيدة والصلاة والعمل الصالح، وعدم الغفلة عن الآخرة."
        )
    )
}
