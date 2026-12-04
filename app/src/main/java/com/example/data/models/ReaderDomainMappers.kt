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
        val fullText = buildString {
            append(p.fullStoryAr.trim())
            if (miracles.isNotEmpty()) {
                append("\n\nالمعجزات المؤيدة من الله:\n")
                append(miracles.joinToString(" • "))
            }
        }
        ReaderPlayableItem(
            id = "prophet_${p.id}",
            domain = ReaderContentDomain.STORIES,
            categoryTitleAr = "قصص الأنبياء",
            openingBannerAr = "${p.nameAr} — ${p.titleAr}",
            titleAr = p.nameAr,
            textAr = fullText,
            citationAr = if (p.versesMentioned.isNotBlank()) "[${p.versesMentioned}]" else "[سير الأنبياء]",
            virtueOrNoteAr = p.keyLessons.ifBlank { p.summaryAr },
            targetRepeat = 1,
            sharePayload = "${p.nameAr} (${p.titleAr})\n\n$fullText\n\nالدروس المستفادة: ${p.keyLessons}"
        )
    }
}

fun List<IslamicStoryEntry>.toStoryReaderItems(sectionTitleAr: String): List<ReaderPlayableItem> {
    return map { s ->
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
            sharePayload = "${s.titleAr}\n\n${s.fullStoryAr}\n\nالدروس والعبر: ${s.lessonsAr}\nالمصدر: ${s.sourceAr}"
        )
    }
}

fun List<IslamPillarEntry>.toPillarReaderItems(sectionTitleAr: String): List<ReaderPlayableItem> {
    return map { pillar ->
        val fullText = buildString {
            append(pillar.definitionAr.trim())
            if (pillar.conditionsAndPillarsAr.isNotBlank()) {
                append("\n\n").append(pillar.conditionsAndPillarsAr.trim())
            }
            if (pillar.practicalGuidanceAr.isNotBlank()) {
                append("\n\n").append(pillar.practicalGuidanceAr.trim())
            }
        }
        ReaderPlayableItem(
            id = "pillar_${pillar.id}",
            domain = ReaderContentDomain.ISLAMIC_INFO,
            categoryTitleAr = sectionTitleAr,
            openingBannerAr = "الركن ${pillar.orderNumber}: ${pillar.titleAr}",
            titleAr = pillar.titleAr,
            textAr = fullText,
            citationAr = "[${pillar.evidenceAr.take(90)}]",
            virtueOrNoteAr = pillar.subtitleAr,
            targetRepeat = 1,
            sharePayload = "${pillar.titleAr} (${pillar.subtitleAr})\n\n$fullText"
        )
    }
}

fun List<PrayerDefinitionEntry>.toPrayerDefReaderItems(): List<ReaderPlayableItem> {
    return map { prayer ->
        val fullText = buildString {
            append(prayer.definitionAndVirtueAr.trim())
            if (prayer.howToPerformAr.isNotBlank()) {
                append("\n\nكيفية الأداء:\n").append(prayer.howToPerformAr.trim())
            }
            if (prayer.specialSupplicationAr.isNotBlank()) {
                append("\n\nالأدعية المأثورة:\n").append(prayer.specialSupplicationAr.trim())
            }
        }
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
            sharePayload = "${prayer.titleAr}\n${prayer.rulingAr}\n\n$fullText"
        )
    }
}

fun List<AsmaulHusnaEntry>.toAsmaReaderItems(): List<ReaderPlayableItem> {
    return map { asma ->
        val fullText = buildString {
            append("اسم الله: ").append(asma.nameAr).append(" — ").append(asma.meaningAr)
            append("\n\n").append(asma.explanationAr.trim())
            if (asma.invocationBenefitAr.isNotBlank()) {
                append("\n\nثمرة الدعاء به: ").append(asma.invocationBenefitAr.trim())
            }
        }
        ReaderPlayableItem(
            id = "asma_${asma.id}",
            domain = ReaderContentDomain.ISLAMIC_INFO,
            categoryTitleAr = "أسماء الله الحسنى",
            openingBannerAr = "${asma.orderNumber}. ${asma.nameAr}",
            titleAr = asma.nameAr,
            textAr = fullText,
            citationAr = "[${asma.evidenceAr}]",
            virtueOrNoteAr = asma.meaningAr,
            targetRepeat = 1,
            sharePayload = "${asma.nameAr}\n${asma.meaningAr}\n\n${asma.explanationAr}"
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
            sharePayload = "${ruqyah.titleAr}\n\n${ruqyah.textAr}\n\n${ruqyah.explanationAndBenefitAr}"
        )
    }
}
