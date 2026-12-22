package com.example.data.models

enum class HisnChapterGroup(val id: String, val titleAr: String, val icon: String) {
    ALL("all", "الكل", "📚"),
    SLEEP_HOME("sleep_home", "النوم واللباس والمنزل", "🏠"),
    PRAYER_MOSQUE("prayer_mosque", "الوضوء والمسجد والصلاة", "🕌"),
    DAILY_FOOD("daily_food", "الصباح والمساء والطعام", "☀️"),
    DISTRESS_ILLNESS("distress_illness", "الهم والمرض والجنائز", "🤲"),
    WEATHER_SOCIAL("weather_social", "المطر والسلام والزواج", "🌧️"),
    TRAVEL("travel", "السفر والمركوب", "🧳"),
    HAJJ_UMRAH("hajj_umrah", "الحج والعمرة", "🕋"),
    DHIKR_REPENTANCE("dhikr_repentance", "الاستغفار والتسبيح", "📿")
}

data class HisnDhikrEntry(
    val id: String,
    val chapterId: Int,
    val textAr: String,
    val repeatCount: Int = 1,
    val referenceAr: String = "حصن المسلم",
    val benefitAr: String = "",
    val audioUrl: String = ""
) {
    fun toDhikrItem(chapterTitleAr: String): DhikrItem = DhikrItem(
        id = id,
        category = "hisn_ch_$chapterId",
        textAr = textAr,
        benefitAr = benefitAr.ifBlank { chapterTitleAr },
        targetCount = repeatCount.coerceAtLeast(1),
        sourceAr = referenceAr.ifBlank { "حصن المسلم • $chapterTitleAr" }
    )
}

data class HisnChapter(
    val id: Int,
    val titleAr: String,
    val group: HisnChapterGroup,
    val apiUrl: String = "https://www.hisnmuslim.com/api/ar/$id.json",
    val audioUrl: String = "https://www.hisnmuslim.com/audio/ar/$id.mp3",
    val itemCount: Int = 0,
    val isCached: Boolean = false
)
