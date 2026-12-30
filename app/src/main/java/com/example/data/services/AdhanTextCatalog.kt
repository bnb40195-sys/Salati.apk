package com.example.data.services

import com.example.data.models.PrayerType

/**
 * Single animated calligraphic step shown on the full-screen Adhan alert view.
 */
data class AdhanPhraseStep(
    val primaryLine: String,
    val secondaryLine: String,
    val badgeAr: String = "",
    val isTathweeb: Boolean = false,
    val isDua: Boolean = false,
    val durationMillis: Long = 7_000L
)

/**
 * Shared written Adhan wording, synchronized calligraphic phrase steps, and response Athkar
 * used across the full-screen Adhan alert, big Adhan notification, post-prayer Athkar dialog,
 * and gradual prayer reminders.
 */
object AdhanTextCatalog {
    const val TYPE_FRIDAY_FIRST = "FRIDAY_FIRST"
    const val TYPE_FRIDAY_SECOND = "FRIDAY_SECOND"

    const val POST_ADHAN_DUA_AR =
        "«اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ، وَالصَّلَاةِ الْقَائِمَةِ، آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ، وَابْعَثْهُ مَقَامًا مَحْمُودًا الَّذِي وَعَدْتَهُ»"

    const val FRIDAY_SALAWAT_REMINDER_AR =
        "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى سَيِّدِنَا وَنَبِيِّنَا مُحَمَّدٍ ﷺ • أكثروا من الصلاة على النبي يوم الجمعة"

    const val ADHAN_RESPONSE_SUMMARY_AR =
        "قَوْلُ مِثْلِ مَا يَقُولُ الْمُؤَذِّنُ إِلَّا فِي «حَيَّ عَلَى الصَّلَاةِ» وَ«حَيَّ عَلَى الْفَلَاحِ» فَيَقُولُ: «لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللهِ»"

    fun isFajrPrayer(prayerType: PrayerType? = null, prayerName: String = ""): Boolean {
        return prayerType == PrayerType.FAJR || prayerName.contains("الفجر")
    }

    fun isFridayFirstAdhan(prayerTypeName: String = "", prayerName: String = ""): Boolean {
        return prayerTypeName == TYPE_FRIDAY_FIRST ||
            prayerName.contains("الجمعة الأول") ||
            prayerName.contains("الأذان الأول")
    }

    fun isFridaySecondAdhan(prayerTypeName: String = "", prayerName: String = ""): Boolean {
        return prayerTypeName == TYPE_FRIDAY_SECOND ||
            prayerName.contains("الجمعة الثاني") ||
            prayerName.contains("الأذان الثاني")
    }

    fun isFridayAdhan(prayerTypeName: String = "", prayerName: String = ""): Boolean {
        return isFridayFirstAdhan(prayerTypeName, prayerName) ||
            isFridaySecondAdhan(prayerTypeName, prayerName) ||
            prayerName.contains("الجمعة")
    }

    fun getWrittenAdhanLines(isFajr: Boolean = false): List<String> = buildList {
        add("اللهُ أَكْبَرُ، اللهُ أَكْبَرُ")
        add("اللهُ أَكْبَرُ، اللهُ أَكْبَرُ")
        add("أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللهُ")
        add("أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللهُ")
        add("أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللهِ")
        add("أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللهِ")
        add("حَيَّ عَلَى الصَّلَاةِ، حَيَّ عَلَى الصَّلَاةِ")
        add("حَيَّ عَلَى الْفَلَاحِ، حَيَّ عَلَى الْفَلَاحِ")
        if (isFajr) {
            add("الصَّلَاةُ خَيْرٌ مِنَ النَّوْمِ، الصَّلَاةُ خَيْرٌ مِنَ النَّوْمِ")
        }
        add("اللهُ أَكْبَرُ، اللهُ أَكْبَرُ")
        add("لَا إِلَهَ إِلَّا اللهُ")
    }

    fun getAdhanPhraseSteps(
        isFajr: Boolean = false,
        fridayStage: String = ""
    ): List<AdhanPhraseStep> = buildList {
        val stageBadge = when (fridayStage) {
            TYPE_FRIDAY_FIRST -> "الأذان الأول للجمعة • التبكير للمسجد"
            TYPE_FRIDAY_SECOND -> "الأذان الثاني للجمعة • بين يدي الخطيب"
            else -> ""
        }
        if (fridayStage == TYPE_FRIDAY_FIRST) {
            add(
                AdhanPhraseStep(
                    primaryLine = "الأذان الأول",
                    secondaryLine = "ليوم الجمعة",
                    badgeAr = "تذكير بالصلاة على النبي ﷺ والتبكير",
                    isTathweeb = true,
                    durationMillis = 6_000L
                )
            )
            add(
                AdhanPhraseStep(
                    primaryLine = "صلِّ على النبي ﷺ",
                    secondaryLine = FRIDAY_SALAWAT_REMINDER_AR,
                    badgeAr = "سنة يوم الجمعة",
                    isDua = true,
                    durationMillis = 8_000L
                )
            )
        } else if (fridayStage == TYPE_FRIDAY_SECOND) {
            add(
                AdhanPhraseStep(
                    primaryLine = "الأذان الثاني",
                    secondaryLine = "لصلاة الجمعة",
                    badgeAr = "﴿فَاسْعَوْا إِلَىٰ ذِكْرِ اللَّهِ وَذَرُوا الْبَيْعَ﴾",
                    isTathweeb = true,
                    durationMillis = 6_000L
                )
            )
        }
        add(AdhanPhraseStep("اللهُ أَكْبَرُ", "اللهُ أَكْبَرُ", badgeAr = stageBadge, durationMillis = 6_500L))
        add(AdhanPhraseStep("اللهُ أَكْبَرُ", "اللهُ أَكْبَرُ", badgeAr = stageBadge, durationMillis = 6_500L))
        add(AdhanPhraseStep("أَشْهَدُ أَنْ لَا إِلَهَ", "إِلَّا اللهُ", badgeAr = stageBadge, durationMillis = 7_500L))
        add(AdhanPhraseStep("أَشْهَدُ أَنْ لَا إِلَهَ", "إِلَّا اللهُ", badgeAr = stageBadge, durationMillis = 7_500L))
        add(AdhanPhraseStep("أَشْهَدُ أَنَّ مُحَمَّدًا", "رَسُولُ اللهِ", badgeAr = stageBadge, durationMillis = 8_000L))
        add(AdhanPhraseStep("أَشْهَدُ أَنَّ مُحَمَّدًا", "رَسُولُ اللهِ", badgeAr = stageBadge, durationMillis = 8_000L))
        add(AdhanPhraseStep("حَيَّ عَلَى", "الصَّلَاةِ", badgeAr = stageBadge, durationMillis = 7_500L))
        add(AdhanPhraseStep("حَيَّ عَلَى", "الْفَلَاحِ", badgeAr = stageBadge, durationMillis = 7_500L))
        if (isFajr) {
            add(
                AdhanPhraseStep(
                    primaryLine = "الصَّلَاةُ خَيْرٌ",
                    secondaryLine = "مِنَ النَّوْمِ",
                    badgeAr = "أذان الفجر • التثويب (مرتان)",
                    isTathweeb = true,
                    durationMillis = 9_000L
                )
            )
        }
        add(AdhanPhraseStep("اللهُ أَكْبَرُ", "اللهُ أَكْبَرُ", badgeAr = stageBadge, durationMillis = 6_000L))
        add(AdhanPhraseStep("لَا إِلَهَ", "إِلَّا اللهُ", badgeAr = stageBadge, durationMillis = 7_000L))
        add(
            AdhanPhraseStep(
                primaryLine = "الدعاء بعد الأذان",
                secondaryLine = POST_ADHAN_DUA_AR,
                badgeAr = "سنة ثابتة بعد سماع الأذان",
                isDua = true,
                durationMillis = 12_000L
            )
        )
    }

    fun getWrittenAdhanText(isFajr: Boolean = false): String =
        getWrittenAdhanLines(isFajr).joinToString("\n")
}
