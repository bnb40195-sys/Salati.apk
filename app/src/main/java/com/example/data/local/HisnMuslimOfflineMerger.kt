package com.example.data.local

import com.example.data.models.DhikrItem

/**
 * Merges all 132 offline Hisn Al-Muslim chapters directly into the existing
 * Athkar and Duas categories so users have the complete book available with
 * zero internet access, zero downloads, and no separate Hisn Al-Muslim section.
 */
object HisnMuslimOfflineMerger {

    fun targetCategoryForChapter(chapterId: Int): String = when (chapterId) {
        1 -> "wakeup_adhkar"
        2, 3, 4, 5, 6, 7, 8, 9 -> "wudu_toilet"
        10, 11, 12, 13, 14, 132 -> "home_mosque"
        15 -> "adhan_adhkar"
        16, 17, 18, 19, 20, 21, 22, 24, 26, 32, 33 -> "prayer_pillars"
        23, 107 -> "salawat"
        25 -> "post_prayer"
        27 -> "morning"
        28, 29, 30, 31 -> "sleep_adhkar"
        34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 45, 46, 53, 88, 92, 94, 126, 128 -> "distress_relief"
        44, 84, 86, 112, 114, 129 -> "forgiveness_repentance"
        47, 48, 57, 79, 80, 81, 89, 90, 91, 93, 108, 109, 113 -> "parents_family"
        49, 50, 51, 52, 54, 55, 56, 58, 59, 60, 124, 125 -> "healing_ruqyah"
        61, 62, 63, 64, 65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78,
        83, 95, 96, 97, 98, 99, 100, 101, 102, 103, 104, 105, 106, 110, 111, 122, 123, 127 -> "food_travel_daily"
        82, 85, 130, 131 -> "tasbih_istighfar"
        87, 115, 116, 117, 118, 119, 120, 121 -> "prophetic"
        else -> "prophetic"
    }

    private fun normalizeArabicForDedup(text: String): String {
        return text
            .replace(Regex("[\\u064B-\\u065F\\u0670\\u0640]"), "") // strip tashkeel & tatweel
            .replace(Regex("[أإآٱ]"), "ا")
            .replace(Regex("[«»﴿﴾(){}\\[\\].,،؛:!?؟\\s]+"), "")
            .trim()
    }

    fun buildAllMergedItems(baseList: List<DhikrItem>): List<DhikrItem> {
        val result = baseList.toMutableList()
        val seenByCategory = mutableMapOf<String, MutableSet<String>>()
        baseList.forEach { item ->
            seenByCategory.getOrPut(item.category) { mutableSetOf() }
                .add(normalizeArabicForDedup(item.textAr))
        }

        val chapterTitles = HisnMuslimCatalog.allChapters.associate { it.id to it.titleAr }
        val sortedChapterIds = HisnMuslimBuiltInItems.byChapter.keys.sorted()

        sortedChapterIds.forEach { chId ->
            val targetCat = targetCategoryForChapter(chId)
            val titleAr = chapterTitles[chId] ?: "حصن المسلم"
            val entries = HisnMuslimBuiltInItems.byChapter[chId].orEmpty()
            val catSeen = seenByCategory.getOrPut(targetCat) { mutableSetOf() }
            entries.forEach { entry ->
                val norm = normalizeArabicForDedup(entry.textAr)
                if (norm.isNotEmpty() && catSeen.add(norm)) {
                    val mergedBenefit = buildString {
                        append(titleAr)
                        if (entry.benefitAr.isNotBlank() && entry.benefitAr != titleAr) {
                            append(" • ").append(entry.benefitAr)
                        }
                    }
                    result.add(
                        DhikrItem(
                            id = "hisn_merged_${entry.id}",
                            category = targetCat,
                            textAr = entry.textAr,
                            targetCount = entry.repeatCount.coerceAtLeast(1),
                            benefitAr = mergedBenefit,
                            sourceAr = entry.referenceAr.ifBlank { "حصن المسلم" }
                        )
                    )
                }
            }
        }

        return result
    }
}
