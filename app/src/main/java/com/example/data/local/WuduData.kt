package com.example.data.local

enum class WuduSectionType(val titleAr: String) {
    METHOD("طريقة الوضوء"),
    CONDITIONS("الشروط"),
    PILLARS("الأركان"),
    SUNNAHS("السنن"),
    RULINGS("الأحكام"),
    NULLIFIERS("النواقض"),
    DUAS("الأدعية")
}

data class WuduMethodStep(
    val id: String,
    val stepNumber: Int,
    val titleAr: String,
    val shortBadgeAr: String,
    val repeatCount: Int,
    val isPillar: Boolean,
    val instructionAr: String,
    val tipAr: String,
    val durationMillis: Long = 5_500L,
    val visualKey: String = "hands"
)

data class WuduKnowledgeItem(
    val id: String,
    val orderNumber: Int,
    val section: WuduSectionType,
    val titleAr: String,
    val badgeAr: String,
    val summaryAr: String,
    val detailsAr: String,
    val evidenceAr: String,
    val isEssential: Boolean = false
)

/**
 * Comprehensive authentic fiqh dataset for Wudu (الطهارة والوضوء):
 * conditions, pillars, sunnahs, 10 ordered video-guide steps, rulings, nullifiers, and duas.
 */
object WuduData {

    const val WUDU_VERSE_AR =
        "﴿يَا أَيُّهَا الَّذِينَ آمَنُوا إِذَا قُمْتُمْ إِلَى الصَّلَاةِ فَاغْسِلُوا وُجُوهَكُمْ وَأَيْدِيَكُمْ إِلَى الْمَرَافِقِ وَامْسَحُوا بِرُءُوسِكُمْ وَأَرْجُلَكُمْ إِلَى الْكَعْبَيْنِ﴾"
    const val WUDU_VERSE_REF_AR = "سورة المائدة • الآية 6"

    val methodSteps: List<WuduMethodStep> = listOf(
        WuduMethodStep(
            id = "wudu_step_1",
            stepNumber = 1,
            titleAr = "النية والتسمية",
            shortBadgeAr = "ركن • قبل البدء",
            repeatCount = 1,
            isPillar = true,
            instructionAr = "انوِ بقلبك رفع الحدث الأصغر أو استباحة الصلاة من غير تلفظ باللسان، ثم قل: «بِسْمِ اللهِ».",
            tipAr = "النية محلها القلب وهي شرط لقبول الوضوء، والتسمية سنة عند الجمهور واجبة عند الحنابلة مع الذكر.",
            durationMillis = 5_000L,
            visualKey = "intention"
        ),
        WuduMethodStep(
            id = "wudu_step_2",
            stepNumber = 2,
            titleAr = "غسل الكفين ثلاثاً",
            shortBadgeAr = "سنة",
            repeatCount = 3,
            isPillar = false,
            instructionAr = "اغسل كفيك إلى الرسغين ثلاث مرات مع تخليل ما بين الأصابع وتنظيفهما جيداً بالماء الطهور.",
            tipAr = "تُستحب البداية بالكفين لأن اليدين آلة نقل الماء إلى سائر الأعضاء.",
            durationMillis = 5_000L,
            visualKey = "hands"
        ),
        WuduMethodStep(
            id = "wudu_step_3",
            stepNumber = 3,
            titleAr = "المضمضة ثلاثاً",
            shortBadgeAr = "من الوجه",
            repeatCount = 3,
            isPillar = true,
            instructionAr = "خذ ماءً بكفك اليمنى وأدره داخل فمك جيداً ثم مجه (اطرحه)، وكرر ذلك ثلاث مرات.",
            tipAr = "تُعد المضمضة من غسل الوجه الواجب عند الحنابلة وسنة مؤكدة عند الجمهور، وبالغ فيها ما لم تكن صائماً.",
            durationMillis = 5_500L,
            visualKey = "mouth"
        ),
        WuduMethodStep(
            id = "wudu_step_4",
            stepNumber = 4,
            titleAr = "الاستنشاق والاستنثار ثلاثاً",
            shortBadgeAr = "من الوجه",
            repeatCount = 3,
            isPillar = true,
            instructionAr = "استنشق الماء بنفسك إلى داخل أنفك بيدك اليمنى، ثم استنثره (أخرجه) بيدك اليسرى ثلاث مرات.",
            tipAr = "قال ﷺ: «وَبَالِغْ فِي الاسْتِنْشَاقِ إِلَّا أَنْ تَكُونَ صَائِماً».",
            durationMillis = 5_500L,
            visualKey = "nose"
        ),
        WuduMethodStep(
            id = "wudu_step_5",
            stepNumber = 5,
            titleAr = "غسل الوجه كاملاً",
            shortBadgeAr = "ركن أساسي",
            repeatCount = 3,
            isPillar = true,
            instructionAr = "اغسل وجهك ثلاث مرات من منبت شعر الرأس المعتاد إلى أسفل الذقن طولاً، ومن الأذن إلى الأذن عرضاً.",
            tipAr = "إن كانت اللحية خفيفة وجب غسل ما تحتها، وإن كانت كثيفة غُسل ظاهرها ويُسن تخليلها.",
            durationMillis = 6_000L,
            visualKey = "face"
        ),
        WuduMethodStep(
            id = "wudu_step_6",
            stepNumber = 6,
            titleAr = "غسل اليدين إلى المرفقين",
            shortBadgeAr = "ركن أساسي",
            repeatCount = 3,
            isPillar = true,
            instructionAr = "اغسل يدك اليمنى من أطراف الأصابع مع المرفق ثلاث مرات، ثم اليسرى مثل ذلك مع تخليل الأصابع.",
            tipAr = "يجب إدخال المرفقين في الغسل وإزالة ما يمنع وصول الماء كالطلاء السميك أو العجين.",
            durationMillis = 6_000L,
            visualKey = "arms"
        ),
        WuduMethodStep(
            id = "wudu_step_7",
            stepNumber = 7,
            titleAr = "مسح الرأس مرة واحدة",
            shortBadgeAr = "ركن أساسي",
            repeatCount = 1,
            isPillar = true,
            instructionAr = "بلّل يديك بالماء، ثم ابدأ من مقدم رأسك إلى قفاك، ثم أعدهما إلى الموضع الذي بدأت منه.",
            tipAr = "تُفعل هذه الكيفية مرة واحدة فقط، والأفضل استيعاب جميع الرأس خروجاً من الخلاف.",
            durationMillis = 5_500L,
            visualKey = "head"
        ),
        WuduMethodStep(
            id = "wudu_step_8",
            stepNumber = 8,
            titleAr = "مسح الأذنين مرة واحدة",
            shortBadgeAr = "من الرأس / سنة",
            repeatCount = 1,
            isPillar = false,
            instructionAr = "أدخل سبابتيك في باطن أذنيك وامسح بإبهاميك ظاهرهما مرة واحدة بنفس ماء مسح الرأس.",
            tipAr = "الأذنان من الرأس عند الحنابلة؛ ولذا لا يُحتاج لتجديد الماء لهما.",
            durationMillis = 5_000L,
            visualKey = "ears"
        ),
        WuduMethodStep(
            id = "wudu_step_9",
            stepNumber = 9,
            titleAr = "غسل الرجلين إلى الكعبين",
            shortBadgeAr = "ركن أساسي",
            repeatCount = 3,
            isPillar = true,
            instructionAr = "اغسل رجلك اليمنى ثلاثاً مع الكعبين والعقب وتخليل ما بين الأصابع، ثم اليسرى كذلك.",
            tipAr = "احرص على إيصال الماء للعقبين؛ ففي الحديث الصحيح: «وَيْلٌ لِلْأَعْقَابِ مِنَ النَّارِ».",
            durationMillis = 6_000L,
            visualKey = "feet"
        ),
        WuduMethodStep(
            id = "wudu_step_10",
            stepNumber = 10,
            titleAr = "الدعاء بعد الوضوء",
            shortBadgeAr = "سنة عظيمة",
            repeatCount = 1,
            isPillar = false,
            instructionAr = "قل بعد الفراغ: «أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللهُ وَحْدَهُ لَا شَرِيكَ لَهُ، وَأَشْهَدُ أَنَّ مُحَمَّداً عَبْدُهُ وَرَسُولُهُ، اللَّهُمَّ اجْعَلْنِي مِنَ التَّوَّابِينَ وَاجْعَلْنِي مِنَ الْمُتَطَهِّرِينَ».",
            tipAr = "من قال هذا الدعاء بعد إحسان وضوئه فُتحت له أبواب الجنة الثمانية يدخل من أيها شاء.",
            durationMillis = 6_500L,
            visualKey = "dua"
        )
    )

    val knowledgeItems: List<WuduKnowledgeItem> = listOf(
        // 1. شروط الوضوء (8)
        WuduKnowledgeItem(
            id = "wc_1", orderNumber = 1, section = WuduSectionType.CONDITIONS,
            titleAr = "الإسلام", badgeAr = "شرط صحة", isEssential = true,
            summaryAr = "لا يصح الوضوء إلا من مسلم؛ لأن العبادة تفتقر إلى النية والإيمان.",
            detailsAr = "الوضوء عبادة شرعية محضة يُتقرب بها إلى الله تعالى، فلا يصح من غير المسلم حتى يدخل في الإسلام.",
            evidenceAr = "قوله تعالى: ﴿وَمَا مَنَعَهُمْ أَنْ تُقْبَلَ مِنْهُمْ نَفَقَاتُهُمْ إِلَّا أَنَّهُمْ كَفَرُوا بِاللَّهِ وَبِرَسُولِهِ﴾ [التوبة: 54]."
        ),
        WuduKnowledgeItem(
            id = "wc_2", orderNumber = 2, section = WuduSectionType.CONDITIONS,
            titleAr = "العقل", badgeAr = "شرط صحة", isEssential = true,
            summaryAr = "لا يصح وضوء المجنون أو فاقد العقل لعدم تحقق قصد العبادة والنية.",
            detailsAr = "يُشترط حضور العقل والإدراك أثناء الوضوء، أما المغمى عليه أو المجنون فلا يُكلف به حال فقد عقله.",
            evidenceAr = "حديث: «رُفِعَ القَلَمُ عَنْ ثَلَاثَةٍ: عَنِ النَّائِمِ حَتَّى يَسْتَيْقِظَ، وَعَنِ الصَّبِيِّ حَتَّى يَحْتَلِمَ، وَعَنِ الْمَجْنُونِ حَتَّى يَعْقِلَ» [أبو داود]."
        ),
        WuduKnowledgeItem(
            id = "wc_3", orderNumber = 3, section = WuduSectionType.CONDITIONS,
            titleAr = "التمييز", badgeAr = "شرط صحة",
            summaryAr = "أن يكون المتوضئ مدركاً لمعنى الطهارة والوضوء، ويبدأ غالباً ببلوغ سن السابعة.",
            detailsAr = "الطفل غير المميز لا يصح منه قصد العبادة بخلاف المميز الذي يصح وضوؤه وصلاته.",
            evidenceAr = "حديث: «مُرُوا أَوْلَادَكُمْ بِالصَّلَاةِ وَهُمْ أَبْنَاءُ سَبْعِ سِنِينَ» [أبو داود]."
        ),
        WuduKnowledgeItem(
            id = "wc_4", orderNumber = 4, section = WuduSectionType.CONDITIONS,
            titleAr = "النية", badgeAr = "شرط / ركن", isEssential = true,
            summaryAr = "عزم القلب على فعل الوضوء لرفع الحدث أو استباحة الصلاة من غير تلفظ باللسان.",
            detailsAr = "تُشترط النية عند جمهور الفقهاء (المالكية والشافعية والحنابلة)، وهي محلها القلب؛ ولا يُسن الجهر بها، وينبغي استصحاب حكمها حتى تمام الوضوء بحيث لا ينوي قطعه في الأثناء.",
            evidenceAr = "حديث: «إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى» [متفق عليه]."
        ),
        WuduKnowledgeItem(
            id = "wc_5", orderNumber = 5, section = WuduSectionType.CONDITIONS,
            titleAr = "طهورية الماء وإباحته", badgeAr = "شرط أساسي", isEssential = true,
            summaryAr = "أن يكون الماء طهوراً (طاهراً في نفسه مطهّراً لغيره) ومباحاً غير مغصوب.",
            detailsAr = "يشمل الماء الطهور ماء المطر والبحار والأنهار والآبار وما بقي على أصل خلقته دون تغير بنجاسة أو بطاهر يغلب عليه كالشاي أو العصير.",
            evidenceAr = "قوله تعالى: ﴿وَأَنْزَلْنَا مِنَ السَّمَاءِ مَاءً طَهُورًا﴾ [الفرقان: 48]."
        ),
        WuduKnowledgeItem(
            id = "wc_6", orderNumber = 6, section = WuduSectionType.CONDITIONS,
            titleAr = "إزالة ما يمنع وصول الماء للبشرة", badgeAr = "شرط صحة", isEssential = true,
            summaryAr = "يجب إزالة كل حائل سميك يمنع الماء عن الجلد أو الأظافر قبل إتمام الوضوء.",
            detailsAr = "من أمثلة الحوائل: طلاء الأظافر ذو الجرم، الشمع، العجين، الأصباغ الكثيفة، والصمغ. أما الأثر اللوني الخفيف الذي لا يمنع نفوذ الماء كالحناء فلا يضر.",
            evidenceAr = "حديث الرجل الذي رأى النبي ﷺ في قدمه لمعة قدر الدرهم لم يصبها الماء فأمره بإعادة الوضوء [مسلم]."
        ),
        WuduKnowledgeItem(
            id = "wc_7", orderNumber = 7, section = WuduSectionType.CONDITIONS,
            titleAr = "انقطاع ما يوجب الوضوء والاستنجاء قبله", badgeAr = "شرط صحة",
            summaryAr = "أن يتوقف خروج الحدث قبل الوضوء مع الاستنجاء أو الاستجمار إذا خرج بول أو غائط.",
            detailsAr = "لو توضأ شخص أثناء خروج ناقض لم يصح وضوؤه. أما من به حدث دائم كالمستحاضة وصاحب سلس البول فيتوضأ لكل صلاة بعد دخول وقتها.",
            evidenceAr = "قوله ﷺ للمستحاضة: «تَوَضَّئِي لِكُلِّ صَلَاةٍ» [البخاري]."
        ),
        WuduKnowledgeItem(
            id = "wc_8", orderNumber = 8, section = WuduSectionType.CONDITIONS,
            titleAr = "دخول الوقت لصاحب الحدث الدائم", badgeAr = "شرط خاص",
            summaryAr = "من لا ينقطع حدثه (كسلس البول أو الاستحاضة) لا يتوضأ لصلاة مفروضة إلا بعد دخول وقتها.",
            detailsAr = "يصلي بذلك الوضوء الفريضة وما شاء من النوافل حتى يخرج الوقت، ولا يضره ما خرج منه أثناء الصلاة إذا تحفّظ قدر الاستطاعة.",
            evidenceAr = "قوله ﷺ لفاطمة بنت أبي حبيش: «إِنَّمَا ذَلِكِ عِرْقٌ وَلَيْسَ بِالْحَيْضَةِ... ثُمَّ تَوَضَّئِي لِكُلِّ صَلَاةٍ» [متفق عليه]."
        ),

        // 2. أركان الوضوء وفرائضه (6)
        WuduKnowledgeItem(
            id = "wp_1", orderNumber = 1, section = WuduSectionType.PILLARS,
            titleAr = "غسل الوجه كاملاً", badgeAr = "الركن الأول", isEssential = true,
            summaryAr = "من منبت شعر الرأس المعتاد إلى أسفل الذقن طولاً، ومن الأذن إلى الأذن عرضاً.",
            detailsAr = "يشمل غسل الوجه المضمضة والاستنشاق عند الحنابلة لأنهما من الوجه. واللحية إن كانت خفيفة يُغسل ظاهرها وباطنها، وإن كانت كثيفة يُغسل ظاهرها ويسن تخليلها.",
            evidenceAr = "قوله تعالى: ﴿فَاغْسِلُوا وُجُوهَكُمْ﴾ [المائدة: 6]."
        ),
        WuduKnowledgeItem(
            id = "wp_2", orderNumber = 2, section = WuduSectionType.PILLARS,
            titleAr = "غسل اليدين مع المرفقين", badgeAr = "الركن الثاني", isEssential = true,
            summaryAr = "من رؤوس الأصابع والأظافر إلى ما فوق المرفق بقليل لتأكيد استيعابهما.",
            detailsAr = "يجب التأكد من غسل ما تحت الخاتم الضيق بتحريكه، وما بين الأصابع، والمرفق داخل في الغسل عند الأئمة الأربعة.",
            evidenceAr = "قوله تعالى: ﴿وَأَيْدِيَكُمْ إِلَى الْمَرَافِقِ﴾ [المائدة: 6]."
        ),
        WuduKnowledgeItem(
            id = "wp_3", orderNumber = 3, section = WuduSectionType.PILLARS,
            titleAr = "مسح الرأس ومنه الأذنان", badgeAr = "الركن الثالث", isEssential = true,
            summaryAr = "مسح الرأس بماء مبلول في اليد، والأكمل استيعابه من مقدم الرأس إلى القفا ثم الرد.",
            detailsAr = "أوجب المالكية والحنابلة مسح جميع الرأس (ومنه الأذنان عند الحنابلة)، وأجزأ عند الحنفية ربع الرأس وعند الشافعية ما يُطلق عليه اسم المسح.",
            evidenceAr = "قوله تعالى: ﴿وَامْسَحُوا بِرُءُوسِكُمْ﴾ [المائدة: 6]."
        ),
        WuduKnowledgeItem(
            id = "wp_4", orderNumber = 4, section = WuduSectionType.PILLARS,
            titleAr = "غسل الرجلين مع الكعبين", badgeAr = "الركن الرابع", isEssential = true,
            summaryAr = "غسل القدمين مع العظمين الناتئين أسفل الساق (الكعبين) وإيصال الماء للعقبين.",
            detailsAr = "يجب غسل ظاهر القدم وباطنها والعقب وما بين الأصابع، ولا يكفي المسح على القدمين العاريتين.",
            evidenceAr = "قوله تعالى: ﴿وَأَرْجُلَكُمْ إِلَى الْكَعْبَيْنِ﴾ [المائدة: 6]."
        ),
        WuduKnowledgeItem(
            id = "wp_5", orderNumber = 5, section = WuduSectionType.PILLARS,
            titleAr = "الترتيب بين الأعضاء", badgeAr = "الركن الخامس", isEssential = true,
            summaryAr = "غسل الأعضاء على الترتيب المذكور في القرآن: الوجه، ثم اليدين، ثم مسح الرأس، ثم الرجلين.",
            detailsAr = "الترتيب ركن واجب عند الشافعية والحنابلة، وسنة مؤكدة عند الحنفية والمالكية؛ والأحوط الالتزام به دوماً.",
            evidenceAr = "تواتر صفة وضوء النبي ﷺ مرتباً كما في آية المائدة [متفق عليه]."
        ),
        WuduKnowledgeItem(
            id = "wp_6", orderNumber = 6, section = WuduSectionType.PILLARS,
            titleAr = "الموالاة (التتابع)", badgeAr = "الركن السادس", isEssential = true,
            summaryAr = "غسل كل عضو قبل أن يجف الذي قبله في الزمن والجو المعتدل.",
            detailsAr = "الموالاة ركن عند الحنابلة والمالكية مع الذكر والقدرة، وسنة عند الحنفية والشافعية؛ فلو توقف طويلاً حتى جف العضو السابق استأنف الوضوء عند الجمهور القائل بوجوبها.",
            evidenceAr = "حديث أمر النبي ﷺ من ترك لمعة في قدمه بإعادة الوضوء والصلاة [أبو داود]."
        ),

        // 3. سنن الوضوء وآدابه (10)
        WuduKnowledgeItem(
            id = "ws_1", orderNumber = 1, section = WuduSectionType.SUNNAHS,
            titleAr = "التسمية عند الابتداء", badgeAr = "سنة مؤكدة",
            summaryAr = "قول «بِسْمِ اللهِ» قبل الشروع في غسل الأعضاء.",
            detailsAr = "إن نسيها في أول الوضوء أتى بها متى ذكرها ولا إعادة عليه عند الجمهور.",
            evidenceAr = "حديث: «تَوَضَّئُوا بِاسْمِ اللهِ» [النسائي]."
        ),
        WuduKnowledgeItem(
            id = "ws_2", orderNumber = 2, section = WuduSectionType.SUNNAHS,
            titleAr = "السواك قبل الوضوء", badgeAr = "سنة نبوية",
            summaryAr = "تطهير الفم والأسنان بالسواك عند الوضوء لنيل الفضل والنظافة.",
            detailsAr = "يُسن السواك عند كل وضوء وعند كل صلاة، ويجوز استعماله للصائم على الصحيح.",
            evidenceAr = "حديث: «لَوْلَا أَنْ أَشُقَّ عَلَى أُمَّتِي لَأَمَرْتُهُمْ بِالسِّوَاكِ عِنْدَ كُلِّ وُضُوءٍ» [أحمد]."
        ),
        WuduKnowledgeItem(
            id = "ws_3", orderNumber = 3, section = WuduSectionType.SUNNAHS,
            titleAr = "غسل الكفين ثلاثاً في البداية", badgeAr = "سنة",
            summaryAr = "تنظيف الكفين قبل إدخالهما الإناء أو بدء غسل الوجه.",
            detailsAr = "يشتد التأكيد عليهما عند الاستيقاظ من نوم الليل فلا تُغمس اليد في الإناء قبل غسلها ثلاثاً.",
            evidenceAr = "حديث: «إِذَا اسْتَيْقَظَ أَحَدُكُمْ مِنْ نَوْمِهِ فَلْيَغْسِلْ يَدَيْهِ ثَلَاثاً قَبْلَ أَنْ يُدْخِلَهُمَا فِي وَضُوئِهِ» [مسلم]."
        ),
        WuduKnowledgeItem(
            id = "ws_4", orderNumber = 4, section = WuduSectionType.SUNNAHS,
            titleAr = "المبالغة في المضمضة والاستنشاق", badgeAr = "سنة لغير الصائم",
            summaryAr = "تحريك الماء جيداً في الفم وجذبه داخل الأنف بقوة لغير الصائم.",
            detailsAr = "أما الصائم فلا يبالغ خشية نزول الماء إلى حلقه فيفسد صومه.",
            evidenceAr = "حديث لقيط بن صبرة: «وَبَالِغْ فِي الاسْتِنْشَاقِ إِلَّا أَنْ تَكُونَ صَائِماً» [الترمذي]."
        ),
        WuduKnowledgeItem(
            id = "ws_5", orderNumber = 5, section = WuduSectionType.SUNNAHS,
            titleAr = "التيامن (البداءة باليمين)", badgeAr = "سنة",
            summaryAr = "غسل اليد اليمنى قبل اليسرى، والرجل اليمنى قبل اليسرى.",
            detailsAr = "كان النبي ﷺ يعجبه التيمن في تنعله وترجله وطهوره وفي شأنه كله.",
            evidenceAr = "حديث عائشة رضي الله عنها [متفق عليه]."
        ),
        WuduKnowledgeItem(
            id = "ws_6", orderNumber = 6, section = WuduSectionType.SUNNAHS,
            titleAr = "التثليث في الغسل", badgeAr = "سنة",
            summaryAr = "غسل الأعضاء المغسولة ثلاث مرات، وتجزئ المرة الواحدة إذا أُسبغت، ولا يُزاد على الثلاث.",
            detailsAr = "أما مسح الرأس والأذنين فالسنة فيهما مرة واحدة فقط.",
            evidenceAr = "عن عثمان رضي الله عنه في صفة وضوء النبي ﷺ ثلاثاً ثلاثاً [متفق عليه]."
        ),
        WuduKnowledgeItem(
            id = "ws_7", orderNumber = 7, section = WuduSectionType.SUNNAHS,
            titleAr = "تخليل اللحية الكثيفة والأصابع", badgeAr = "سنة",
            summaryAr = "تمرير الأصابع المبلولة خلال شعر اللحية الكثيفة وبين أصابع اليدين والرجلين.",
            detailsAr = "يُسن تخليل أصابع الرجلين بخنصر اليد اليسرى لضمان إيصال الماء.",
            evidenceAr = "حديث: «خَلِّلْ بَيْنَ الْأَصَابِعِ» [أبو داود]."
        ),
        WuduKnowledgeItem(
            id = "ws_8", orderNumber = 8, section = WuduSectionType.SUNNAHS,
            titleAr = "الدلك والاقتصاد في الماء", badgeAr = "سنة وآداب",
            summaryAr = "إمرار اليد على العضو أثناء الغسل وعدم الإسراف في الماء ولو على نهر جارٍ.",
            detailsAr = "كان النبي ﷺ يتوضأ بالمد (نحو 600–750 مل تقريباً) ويغتسل بالصاع.",
            evidenceAr = "حديث: «لَا تُسْرِفْ وَلَوْ كُنْتَ عَلَى نَهْرٍ جَارٍ» [ابن ماجه]."
        ),
        WuduKnowledgeItem(
            id = "ws_9", orderNumber = 9, section = WuduSectionType.SUNNAHS,
            titleAr = "مسح الأذنين ظاهراً وباطناً", badgeAr = "سنة / من الرأس",
            summaryAr = "مسح داخل الأذنين بالسبابتين وخارجهما بالإبهامين بماء الرأس.",
            detailsAr = "يُكتفى بمرة واحدة من غير تجديد ماء مستقل.",
            evidenceAr = "حديث ابن عباس رضي الله عنهما في صفة وضوء النبي ﷺ [أبو داود]."
        ),
        WuduKnowledgeItem(
            id = "ws_10", orderNumber = 10, section = WuduSectionType.SUNNAHS,
            titleAr = "صلاة ركعتين بعد الوضوء", badgeAr = "سنة الوضوء",
            summaryAr = "أداء ركعتين خاشعتين بعد الوضوء دون شغل النفس بغير الصلاة.",
            detailsAr = "من أعظم أسباب مغفرة الذنوب وبشارة الجنة كما في حديث بلال رضي الله عنه.",
            evidenceAr = "حديث: «مَنْ تَوَضَّأَ نَحْوَ وُضُوئِي هَذَا ثُمَّ صَلَّى رَكْعَتَيْنِ لَا يُحَدِّثُ فِيهِمَا نَفْسَهُ غُفِرَ لَهُ مَا تَقَدَّمَ مِنْ ذَنْبِهِ» [متفق عليه]."
        ),

        // 4. أحكام الوضوء والمسح والشك (7)
        WuduKnowledgeItem(
            id = "wr_1", orderNumber = 1, section = WuduSectionType.RULINGS,
            titleAr = "ما يُشترط له الوضوء", badgeAr = "حكم شرعي", isEssential = true,
            summaryAr = "ثلاث عبادات لا تصح إلا بوضوء: الصلاة (فرضاً ونفلاً وجنازة)، الطواف، ومس المصحف.",
            detailsAr = "أما قراءة القرآن عن ظهر قلب أو من الجوال دون مس المصحف الورقي فتجوز بغير وضوء مع استحباب الطهارة.",
            evidenceAr = "قوله ﷺ: «لَا يَقْبَلُ اللهُ صَلَاةً بِغَيْرِ طُهُورٍ» [مسلم]."
        ),
        WuduKnowledgeItem(
            id = "wr_2", orderNumber = 2, section = WuduSectionType.RULINGS,
            titleAr = "ما يُستحب له الوضوء", badgeAr = "مستحب",
            summaryAr = "يُستحب الوضوء لذكر الله، عند النوم، قبل الغسل، عند الغضب، وتجديده لكل صلاة.",
            detailsAr = "كان النبي ﷺ يواظب على الوضوء عند إرادة النوم وينام على شقه الأيمن.",
            evidenceAr = "حديث البراء بن عازب: «إِذَا أَتَيْتَ مَضْجَعَكَ فَتَوَضَّأْ وُضُوءَكَ لِلصَّلَاةِ» [متفق عليه]."
        ),
        WuduKnowledgeItem(
            id = "wr_3", orderNumber = 3, section = WuduSectionType.RULINGS,
            titleAr = "المسح على الخفين والجوارب", badgeAr = "رخصة ثابتة", isEssential = true,
            summaryAr = "يجوز المسح على الخفين أو الجوارب الساترة للكعبين لمن لبسهما على طهارة كاملة.",
            detailsAr = "المدة: يوم وليلة (24 ساعة) للمقيم، وثلاثة أيام بلياليها (72 ساعة) للمسافر، وتبدأ المدة من أول مسح بعد الحدث، ويُمسح ظاهر القدم فقط مرة واحدة.",
            evidenceAr = "حديث شريح بن هانئ عن علي رضي الله عنه: «جَعَلَ رَسُولُ اللهِ ﷺ ثَلَاثَةَ أَيَّامٍ وَلَيَالِيَهُنَّ لِلْمُسَافِرِ، وَيَوْماً وَلَيْلَةً لِلْمُقِيمِ» [مسلم]."
        ),
        WuduKnowledgeItem(
            id = "wr_4", orderNumber = 4, section = WuduSectionType.RULINGS,
            titleAr = "المسح على الجبيرة والضمادة", badgeAr = "حكم اضطراري",
            summaryAr = "من كان على عضوه جبيرة أو لاصق طبي يضرّه نزعه أو وصول الماء إليه يمسح عليه.",
            detailsAr = "لا يُشترط لبس الجبيرة على طهارة ولا تتقيد بمدة، بل يُمسح عليها جميعاً حتى يُشفى العضو أو يُزال الضرر.",
            evidenceAr = "القاعدة الشرعية: ﴿فَاتَّقُوا اللَّهَ مَا اسْتَطَعْتُمْ﴾ [التغابن: 16]."
        ),
        WuduKnowledgeItem(
            id = "wr_5", orderNumber = 5, section = WuduSectionType.RULINGS,
            titleAr = "حكم الشك في الوضوء أو الحدث", badgeAr = "قاعدة فقهية",
            summaryAr = "اليقين لا يزول بالشك؛ فمن تيقّن الطهارة وشكّ في الحدث فهو متوضئ.",
            detailsAr = "وبالعكس من تيقّن الحدث وشكّ هل توضأ أم لا، فعليه أن يتوضأ؛ فلا يُلتفت للوساوس في الطهارة.",
            evidenceAr = "حديث: «لَا يَنْصَرِفْ حَتَّى يَسْمَعَ صَوْتاً أَوْ يَجِدَ رِيحاً» [متفق عليه]."
        ),
        WuduKnowledgeItem(
            id = "wr_6", orderNumber = 6, section = WuduSectionType.RULINGS,
            titleAr = "مكروهات الوضوء", badgeAr = "آداب",
            summaryAr = "يُكره الإسراف في الماء، والزيادة على ثلاث غسلات، والوضوء في مكان نجس، وترك السنن.",
            detailsAr = "كما يُكره الكلام غير المحتاج إليه أثناء الوضوء، أو لطم الوجه بالماء بقوة، والمبالغة للصائم.",
            evidenceAr = "حديث: «فَمَنْ زَادَ عَلَى هَذَا أَوْ نَقَصَ فَقَدْ أَسَاءَ وَظَلَمَ» [أبو داود]."
        ),
        WuduKnowledgeItem(
            id = "wr_7", orderNumber = 7, section = WuduSectionType.RULINGS,
            titleAr = "الانتقال إلى التيمم عند العذر", badgeAr = "رخصة شرعية",
            summaryAr = "عند فقد الماء أو العجز عن استعماله لمرض أو برد شديد مُضر يُنتقل إلى التيمم.",
            detailsAr = "صفته: ضربة واحدة باليدين على الصعيد الطاهر (تراب أو رمل أو حجر)، يُمسح بها الوجه ثم الكفان بنية استباحة الصلاة.",
            evidenceAr = "قوله تعالى: ﴿فَلَمْ تَجِدُوا مَاءً فَتَيَمَّمُوا صَعِيدًا طَيِّبًا فَامْسَحُوا بِوُجُوهِكُمْ وَأَيْدِيكُمْ﴾ [النساء: 43]."
        ),

        // 5. نواقض الوضوء (8)
        WuduKnowledgeItem(
            id = "wn_1", orderNumber = 1, section = WuduSectionType.NULLIFIERS,
            titleAr = "الخارج من السبيلين", badgeAr = "ناقض مجمع عليه", isEssential = true,
            summaryAr = "البول والغائط والريح والمذي والودي وكل ما يخرج من القبل أو الدبر.",
            detailsAr = "ينقض الوضوء سواء كان قليلاً أم كثيراً، باستثناء من به حدث دائم فله حكمه الخاص.",
            evidenceAr = "قوله تعالى: ﴿أَوْ جَاءَ أَحَدٌ مِنْكُمْ مِنَ الْغَائِطِ﴾ [المائدة: 6]."
        ),
        WuduKnowledgeItem(
            id = "wn_2", orderNumber = 2, section = WuduSectionType.NULLIFIERS,
            titleAr = "زوال العقل", badgeAr = "ناقض مجمع عليه", isEssential = true,
            summaryAr = "بسبب الجنون أو الإغماء أو السكر أو التخدير الطبي الكلي.",
            detailsAr = "يزول الإدراك كلياً فلا يأمن الإنسان خروج الحدث منه، ولذا ينقض الوضوء بالإجماع.",
            evidenceAr = "إجماع أهل العلم مع حديث استغلاق الإدراك."
        ),
        WuduKnowledgeItem(
            id = "wn_3", orderNumber = 3, section = WuduSectionType.NULLIFIERS,
            titleAr = "النوم المستغرق", badgeAr = "ناقض",
            summaryAr = "النوم العميق الذي لا يدرك معه النائم ما يخرج منه؛ بخلاف النعاس اليسير وهو جالس متمكن.",
            detailsAr = "إن نام جالساً ممكّناً مقعدته من الأرض بنوم يسير لا يزول معه الشعور لم ينتقض وضوؤه على الراجح.",
            evidenceAr = "حديث: «الْعَيْنُ وِكَاءُ السَّهِ فَمَنْ نَامَ فَلْيَتَوَضَّأْ» [أبو داود]."
        ),
        WuduKnowledgeItem(
            id = "wn_4", orderNumber = 4, section = WuduSectionType.NULLIFIERS,
            titleAr = "مس الفرج باليد مباشرة بلا حائل", badgeAr = "مختلف فيه",
            summaryAr = "لمس القبل أو الدبر بباطن الكف من غير حائل ينقض الوضوء عند الجمهور.",
            detailsAr = "ذهب الحنابلة والشافعية والمالكية للنقض، والحنفية لعدم النقض ما لم تصحبه شهوة، والوضوء أحوط وأبرأ للذمة.",
            evidenceAr = "حديث: «مَنْ مَسَّ ذَكَرَهُ فَلْيَتَوَضَّأْ» [أبو داود والترمذي]."
        ),
        WuduKnowledgeItem(
            id = "wn_5", orderNumber = 5, section = WuduSectionType.NULLIFIERS,
            titleAr = "أكل لحم الإبل (الجزور)", badgeAr = "ناقض عند الحنابلة",
            summaryAr = "أكل لحم الإبل المطبوخ أو المشوي ينقض الوضوء عملاً بالنص الصحيح.",
            detailsAr = "لا ينقض لبن الإبل ولا مرقها ما لم يخالطه اللحم، أما سائر اللحوم كالغنم والبقر فلا تنقض.",
            evidenceAr = "حديث سُئل فيه النبي ﷺ: أنتوضأ من لحوم الإبل؟ قال: «نَعَمْ» [مسلم]."
        ),
        WuduKnowledgeItem(
            id = "wn_6", orderNumber = 6, section = WuduSectionType.NULLIFIERS,
            titleAr = "ما يوجب الغسل", badgeAr = "ناقض بالضرورة",
            summaryAr = "الجنابة والحيض والنفاس ترفع الطهارة الكبرى والصغرى معاً وتوجب الغسل.",
            detailsAr = "يكفي الغسل الكامل المنوي عن الوضوء عند الجمهور، ويُسن تقديم الوضوء في أوله.",
            evidenceAr = "قوله تعالى: ﴿وَإِنْ كُنْتُمْ جُنُبًا فَاطَّهَّرُوا﴾ [المائدة: 6]."
        ),
        WuduKnowledgeItem(
            id = "wn_7", orderNumber = 7, section = WuduSectionType.NULLIFIERS,
            titleAr = "لمس المرأة الأجنبية بشهوة", badgeAr = "مسألة خلافية",
            summaryAr = "موضع خلاف بين المذاهب: يراه الشافعية ناقضاً مطلقاً، والمالكية والحنابلة عند الشهوة، والحنفية لا ينقض.",
            detailsAr = "الأحوط إذا حصل مس مصحوب بشهوة تجديد الوضوء، وأما مجرد المصافحة دون شهوة أو لمس المحارم فلا ينقض على الراجح.",
            evidenceAr = "حديث عائشة في مس النبي ﷺ لها في صلاته دون نقض وضوئه [متفق عليه]."
        ),
        WuduKnowledgeItem(
            id = "wn_8", orderNumber = 8, section = WuduSectionType.NULLIFIERS,
            titleAr = "الردة عن الإسلام", badgeAr = "ناقض",
            summaryAr = "الخروج عن الإسلام عياذاً بالله يبطل الطهارة وسائر العبادات.",
            detailsAr = "قال تعالى: ﴿لَئِنْ أَشْرَكْتَ لَيَحْبَطَنَّ عَمَلُكَ﴾، ومن تاب ورجع إلى الإسلام جدّد وضوءه وعباداته.",
            evidenceAr = "سورة الزمر: 65."
        ),

        // 6. أدعية قبل وبعد الوضوء (3)
        WuduKnowledgeItem(
            id = "wd_1", orderNumber = 1, section = WuduSectionType.DUAS,
            titleAr = "الذكر قبل الوضوء", badgeAr = "عند البدء",
            summaryAr = "بِسْمِ اللَّهِ.",
            detailsAr = "يُقال عند الشروع في الوضوء بعد عقد النية في القلب.",
            evidenceAr = "حديث: «تَوَضَّئُوا بِاسْمِ اللهِ» [النسائي]."
        ),
        WuduKnowledgeItem(
            id = "wd_2", orderNumber = 2, section = WuduSectionType.DUAS,
            titleAr = "الذكر بعد الفراغ من الوضوء", badgeAr = "صحيح مسلم والترمذي", isEssential = true,
            summaryAr = "أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، وَأَشْهَدُ أَنَّ مُحَمَّداً عَبْدُهُ وَرَسُولُهُ، اللَّهُمَّ اجْعَلْنِي مِنَ التَّوَّابِينَ وَاجْعَلْنِي مِنَ الْمُتَطَهِّرِينَ.",
            detailsAr = "من قاله عقب إتمام وضوئه فُتحت له أبواب الجنة الثمانية يدخل من أيها شاء.",
            evidenceAr = "صحيح مسلم (234) والترمذي (55)."
        ),
        WuduKnowledgeItem(
            id = "wd_3", orderNumber = 3, section = WuduSectionType.DUAS,
            titleAr = "دعاء كفارة الوضوء وختامه", badgeAr = "سنن النسائي",
            summaryAr = "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ، أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا أَنْتَ، أَسْتَغْفِرُكَ وَأَتُوبُ إِلَيْكَ.",
            detailsAr = "ثبت في النسائي الكبرى ومستدرك الحاكم أن من قاله عقب وضوئه كُتب في رق ثم طُبع بطابع فلم يُكسر إلى يوم القيامة.",
            evidenceAr = "النسائي في السنن الكبرى (9909)."
        )
    )
}
