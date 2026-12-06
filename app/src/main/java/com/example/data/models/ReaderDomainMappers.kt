package com.example.data.models

import com.example.data.local.*

fun List<DhikrItem>.toReaderPlayableItems(
    categoryTitleAr: String,
    domain: ReaderContentDomain
): List<ReaderPlayableItem> {
    return map { dhikr ->
        val quranMap = ArabicReaderFormatter.detectQuranicAyahMapping(
            "${dhikr.sourceAr} ${dhikr.textAr}"
        )
        val openingBanner = when {
            quranMap != null -> "أَعُوذُ بِاللَّهِ مِنَ الشَّيْطَانِ الرَّجِيمِ"
            else -> categoryTitleAr
        }
        val citation = if (dhikr.sourceAr.isNotBlank()) "[${dhikr.sourceAr}]" else ""
        ReaderPlayableItem(
            id = "dhikr_${dhikr.id}",
            domain = domain,
            categoryTitleAr = categoryTitleAr,
            openingBannerAr = openingBanner,
            titleAr = "",
            textAr = dhikr.textAr,
            citationAr = citation,
            virtueOrNoteAr = dhikr.benefitAr,
            targetRepeat = dhikr.targetCount.coerceAtLeast(1),
            surahNumber = quranMap?.first,
            ayahNumbers = quranMap?.second.orEmpty(),
            sharePayload = buildString {
                append(dhikr.textAr)
                if (dhikr.benefitAr.isNotBlank()) append("\n\n").append(dhikr.benefitAr)
            }
        )
    }
}

fun List<ProphetStory>.toProphetReaderItems(): List<ReaderPlayableItem> {
    return map { p ->
        val miracles = ProphetMiraclesData.getMiraclesForProphet(p.id)?.miraclesList
            ?: p.miraclesAr.split("،", "\n").map { it.trim() }.filter { it.isNotBlank() }
        val sections = buildList {
            if (miracles.isNotEmpty()) {
                add(
                    "المعجزات المؤيدة من الله (${miracles.size})" to
                        miracles.mapIndexed { idx, m -> "${idx + 1}. $m" }.joinToString("\n")
                )
            }
            if (p.keyLessons.isNotBlank()) {
                add("الدروس والعبر المستفادة" to p.keyLessons.trim())
            }
            if (p.versesMentioned.isNotBlank()) {
                add("الآيات والسور المذكورة" to p.versesMentioned.trim())
            }
        }
        ReaderPlayableItem(
            id = "prophet_${p.id}",
            domain = ReaderContentDomain.STORIES,
            categoryTitleAr = "قصص الأنبياء",
            openingBannerAr = "${p.nameAr} — ${p.titleAr}",
            titleAr = p.nameAr,
            textAr = p.fullStoryAr.trim(),
            citationAr = if (p.versesMentioned.isNotBlank()) "[${p.versesMentioned}]" else "[سير الأنبياء]",
            virtueOrNoteAr = p.keyLessons.ifBlank { p.summaryAr },
            targetRepeat = 1,
            sharePayload = "${p.nameAr} (${p.titleAr})\n\n${p.fullStoryAr}\n\nالدروس المستفادة: ${p.keyLessons}",
            extraSections = sections
        )
    }
}

fun List<IslamicStoryEntry>.toStoryReaderItems(sectionTitleAr: String): List<ReaderPlayableItem> {
    return map { s ->
        val sections = buildList {
            if (s.summaryAr.isNotBlank()) add("ملخص القصة" to s.summaryAr.trim())
            if (s.lessonsAr.isNotBlank()) add("الدروس والعبر المستفادة" to s.lessonsAr.trim())
        }
        ReaderPlayableItem(
            id = "story_${s.id}",
            domain = ReaderContentDomain.STORIES,
            categoryTitleAr = sectionTitleAr,
            openingBannerAr = s.titleAr,
            titleAr = s.titleAr,
            textAr = s.fullStoryAr,
            citationAr = "[${s.sourceAr}]",
            virtueOrNoteAr = s.lessonsAr,
            targetRepeat = 1,
            sharePayload = "${s.titleAr}\n\n${s.fullStoryAr}\n\nالدروس والعبر: ${s.lessonsAr}\nالمصدر: ${s.sourceAr}",
            extraSections = sections
        )
    }
}

fun List<IslamPillarEntry>.toPillarReaderItems(sectionTitleAr: String): List<ReaderPlayableItem> {
    return map { pillar ->
        val sections = buildList {
            if (pillar.evidenceAr.isNotBlank()) add("الأدلة من القرآن والسنة" to pillar.evidenceAr.trim())
            if (pillar.conditionsAndPillarsAr.isNotBlank()) add("الأركان والشروط والأحكام" to pillar.conditionsAndPillarsAr.trim())
            if (pillar.practicalGuidanceAr.isNotBlank()) add("التطبيق والتوجيه العملي" to pillar.practicalGuidanceAr.trim())
        }
        val fullText = pillar.definitionAr.trim()
        ReaderPlayableItem(
            id = "pillar_${pillar.id}",
            domain = ReaderContentDomain.ISLAMIC_INFO,
            categoryTitleAr = sectionTitleAr,
            openingBannerAr = "الركن ${pillar.orderNumber}: ${pillar.titleAr}",
            titleAr = pillar.titleAr,
            textAr = fullText,
            citationAr = "[${pillar.evidenceAr.take(120)}]",
            virtueOrNoteAr = pillar.subtitleAr,
            targetRepeat = 1,
            sharePayload = "${pillar.titleAr} (${pillar.subtitleAr})\n\n$fullText\n\n${pillar.conditionsAndPillarsAr}\n\n${pillar.practicalGuidanceAr}",
            extraSections = sections
        )
    }
}

fun List<PrayerDefinitionEntry>.toPrayerDefReaderItems(): List<ReaderPlayableItem> {
    return map { prayer ->
        val sections = buildList {
            if (prayer.howToPerformAr.isNotBlank()) add("كيفية أداء الصلاة خطوة بخطوة" to prayer.howToPerformAr.trim())
            if (prayer.specialSupplicationAr.isNotBlank()) add("الدعاء والذكر المأثور" to prayer.specialSupplicationAr.trim())
        }
        val fullText = prayer.definitionAndVirtueAr.trim()
        ReaderPlayableItem(
            id = "prayer_def_${prayer.id}",
            domain = ReaderContentDomain.ISLAMIC_INFO,
            categoryTitleAr = "تعريف الصلوات",
            openingBannerAr = "${prayer.titleAr} (${prayer.rakaatAr})",
            titleAr = prayer.titleAr,
            textAr = fullText,
            citationAr = "[${prayer.sourceAr}]",
            virtueOrNoteAr = "${prayer.rulingAr} • ${prayer.timeAr}",
            targetRepeat = 1,
            sharePayload = "${prayer.titleAr}\n${prayer.rulingAr}\n\n$fullText\n\n${prayer.howToPerformAr}",
            extraSections = sections
        )
    }
}

fun List<AsmaulHusnaEntry>.toAsmaReaderItems(): List<ReaderPlayableItem> {
    return map { asma ->
        val sections = buildList {
            if (asma.invocationBenefitAr.isNotBlank()) {
                add("ثمرة الإيمان والدعاء بهذا الاسم" to asma.invocationBenefitAr.trim())
            }
        }
        ReaderPlayableItem(
            id = "asma_${asma.id}",
            domain = ReaderContentDomain.ISLAMIC_INFO,
            categoryTitleAr = "أسماء الله الحسنى",
            openingBannerAr = "${asma.orderNumber}. ${asma.nameAr}",
            titleAr = asma.nameAr,
            textAr = "${asma.meaningAr}\n\n${asma.explanationAr.trim()}",
            citationAr = "[${asma.evidenceAr}]",
            virtueOrNoteAr = asma.meaningAr,
            targetRepeat = 1,
            sharePayload = "${asma.nameAr}\n${asma.meaningAr}\n\n${asma.explanationAr}",
            extraSections = sections
        )
    }
}

fun List<RuqyahEntry>.toRuqyahReaderItems(): List<ReaderPlayableItem> {
    return map { ruqyah ->
        val quranMap = ArabicReaderFormatter.detectQuranicAyahMapping(
            "${ruqyah.titleAr} ${ruqyah.sourceAr} ${ruqyah.textAr}"
        )
        ReaderPlayableItem(
            id = "ruqyah_${ruqyah.id}",
            domain = ReaderContentDomain.ISLAMIC_INFO,
            categoryTitleAr = "الرقية الشرعية",
            openingBannerAr = if (quranMap != null) "أَعُوذُ بِاللَّهِ مِنَ الشَّيْطَانِ الرَّجِيمِ" else ruqyah.titleAr,
            titleAr = ruqyah.titleAr,
            textAr = ruqyah.textAr,
            citationAr = "[${ruqyah.sourceAr}]",
            virtueOrNoteAr = ruqyah.explanationAndBenefitAr,
            targetRepeat = ruqyah.repeatCount.coerceAtLeast(1),
            surahNumber = quranMap?.first,
            ayahNumbers = quranMap?.second.orEmpty(),
            sharePayload = "${ruqyah.titleAr}\n\n${ruqyah.textAr}\n\n${ruqyah.explanationAndBenefitAr}",
            extraSections = if (ruqyah.explanationAndBenefitAr.isNotBlank()) {
                listOf("الشرح والفضل والهدي النبوي" to ruqyah.explanationAndBenefitAr)
            } else emptyList()
        )
    }
}
