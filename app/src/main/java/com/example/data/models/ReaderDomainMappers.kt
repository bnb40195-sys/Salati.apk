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
        val miracleItem = ProphetMiraclesData.getMiraclesForProphet(p.id)
        val miracles = miracleItem?.miraclesList
            ?: p.miraclesAr.split("،", "\n").map { it.trim() }.filter { it.isNotBlank() }
        val sections = buildList {
            if (miracles.isNotEmpty()) {
                add(
                    "المعجزات المؤيدة من الله (${miracles.size})" to
                        miracles.mapIndexed { idx, m -> "${idx + 1}. $m" }.joinToString("\n")
                )
            }
            if (!miracleItem?.quranEvidenceAr.isNullOrBlank()) {
                add("الشواهد القرآنية على المعجزات" to miracleItem!!.quranEvidenceAr.trim())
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

fun List<Hadith>.toHadithReaderItems(): List<ReaderPlayableItem> {
    return map { h ->
        val sections = buildList {
            if (h.explanationAr.isNotBlank()) {
                add("الشرح والفوائد المستفادة" to h.explanationAr.trim())
            }
        }
        ReaderPlayableItem(
            id = "hadith_${h.id}",
            domain = ReaderContentDomain.ISLAMIC_INFO,
            categoryTitleAr = "السنة النبوية (${h.chapterAr})",
            openingBannerAr = h.chapterAr,
            titleAr = h.narratorAr,
            textAr = h.textAr.trim(),
            citationAr = "[${h.bookAr} • ${h.gradeAr}]",
            virtueOrNoteAr = h.explanationAr,
            targetRepeat = 1,
            sharePayload = "${h.textAr}\n\n[${h.bookAr} • ${h.gradeAr}]\n${h.explanationAr}",
            extraSections = sections
        )
    }
}

fun List<BattleInfo>.toBattleReaderItems(
    sectionTitleAr: String = "غزوات النبي والمعارك الإسلامية"
): List<ReaderPlayableItem> {
    return map { b ->
        val sections = buildList {
            if (b.causesAr.isNotBlank()) add("أسباب الغزوة وسياقها" to b.causesAr.trim())
            if (b.eventsAr.isNotBlank()) add("أحداث ومجريات المعركة" to b.eventsAr.trim())
            if (b.resultAr.isNotBlank()) add("النتيجة والفتح" to b.resultAr.trim())
            if (b.lessonsAr.isNotBlank()) add("الدروس والعبر المستفادة" to b.lessonsAr.trim())
            if (b.quranVerses.isNotBlank()) add("الآيات القرآنية المرتبطة" to b.quranVerses.trim())
        }
        ReaderPlayableItem(
            id = "battle_${b.id}",
            domain = ReaderContentDomain.ISLAMIC_INFO,
            categoryTitleAr = sectionTitleAr,
            openingBannerAr = "${b.nameAr} (${b.yearH})",
            titleAr = b.nameAr,
            textAr = b.detailsAr.trim(),
            citationAr = "[القائد: ${b.leaderMuslims} • ${b.sidesAr}]",
            virtueOrNoteAr = b.resultAr,
            targetRepeat = 1,
            sharePayload = buildString {
                append("${b.nameAr} — ${b.yearH} (${b.yearG})\n")
                append("القائد: ${b.leaderMuslims} | الأطراف: ${b.sidesAr}\n\n")
                append(b.detailsAr)
                if (b.resultAr.isNotBlank()) append("\n\nالنتيجة: ${b.resultAr}")
                if (b.lessonsAr.isNotBlank()) append("\n\nالدروس المستفادة: ${b.lessonsAr}")
            },
            extraSections = sections
        )
    }
}

fun List<InventionInfo>.toInventionReaderItems(
    sectionTitleAr: String = "اختراعات المسلمين"
): List<ReaderPlayableItem> {
    return map { inv ->
        val sections = buildList {
            if (inv.impactAr.isNotBlank()) {
                add("الأثر العالمي والحضاري" to inv.impactAr.trim())
            }
        }
        ReaderPlayableItem(
            id = "invention_${inv.id}",
            domain = ReaderContentDomain.ISLAMIC_INFO,
            categoryTitleAr = sectionTitleAr,
            openingBannerAr = "${inv.nameAr} — ${inv.fieldAr}",
            titleAr = inv.nameAr,
            textAr = inv.howItWorksAr.trim(),
            citationAr = "[المبتكر: ${inv.inventorAr} • ${inv.placeAndEraAr}]",
            virtueOrNoteAr = inv.impactAr.trim(),
            targetRepeat = 1,
            sharePayload = buildString {
                append("${inv.nameAr} (${inv.fieldAr})\n")
                append("المبتكر: ${inv.inventorAr} • ${inv.placeAndEraAr}\n\n")
                append(inv.howItWorksAr)
                if (inv.impactAr.isNotBlank()) append("\n\nالأثر الحضاري: ${inv.impactAr}")
            },
            extraSections = sections
        )
    }
}

fun List<MinorSignEntry>.toMinorSignReaderItems(
    sectionTitleAr: String = "العلامات الصغرى للساعة"
): List<ReaderPlayableItem> {
    return map { sign ->
        val sections = buildList {
            if (sign.hadithTextAr.isNotBlank()) add("الأحاديث النبوية الصحيحة" to sign.hadithTextAr.trim())
            if (sign.explanationAr.isNotBlank()) add("الشرح والبيان العلمي" to sign.explanationAr.trim())
            if (sign.quranEvidenceAr.isNotBlank()) add("الشاهد القرآني" to sign.quranEvidenceAr.trim())
            if (sign.lessonsAr.isNotBlank()) add("العبرة والاستعداد الإيماني" to sign.lessonsAr.trim())
        }
        ReaderPlayableItem(
            id = "minor_sign_${sign.id}",
            domain = ReaderContentDomain.ISLAMIC_INFO,
            categoryTitleAr = sectionTitleAr,
            openingBannerAr = "${sign.orderNumber}. ${sign.titleAr} (${sign.statusBadgeAr})",
            titleAr = sign.titleAr,
            textAr = sign.summaryAr.trim(),
            citationAr = "[${sign.hadithSourceAr}]",
            virtueOrNoteAr = sign.lessonsAr.trim(),
            targetRepeat = 1,
            sharePayload = buildString {
                append("${sign.titleAr} (${sign.statusBadgeAr})\n\n")
                append("${sign.summaryAr}\n\n")
                append("الأحاديث النبوية:\n${sign.hadithTextAr}\n\n")
                append("الشرح: ${sign.explanationAr}\n\n")
                append("الدروس والعبر: ${sign.lessonsAr}")
            },
            extraSections = sections
        )
    }
}

fun List<MajorSignEntry>.toMajorSignReaderItems(
    sectionTitleAr: String = "العلامات الكبرى العظام للساعة"
): List<ReaderPlayableItem> {
    return map { sign ->
        val sections = buildList {
            if (sign.hadithTextAr.isNotBlank()) add("الأحاديث النبوية الصحيحة" to sign.hadithTextAr.trim())
            if (sign.explanationAr.isNotBlank()) add("التفصيل والبيان الشرعي" to sign.explanationAr.trim())
            if (sign.quranEvidenceAr.isNotBlank()) add("الشاهد من القرآن الكريم" to sign.quranEvidenceAr.trim())
            if (sign.protectionAndLessonsAr.isNotBlank()) add("الوقاية والثبات والعمل الصالح" to sign.protectionAndLessonsAr.trim())
        }
        ReaderPlayableItem(
            id = "major_sign_${sign.id}",
            domain = ReaderContentDomain.ISLAMIC_INFO,
            categoryTitleAr = sectionTitleAr,
            openingBannerAr = "${sign.badgeAr}: ${sign.titleAr}",
            titleAr = sign.titleAr,
            textAr = sign.summaryAr.trim(),
            citationAr = "[${sign.hadithSourceAr}]",
            virtueOrNoteAr = sign.protectionAndLessonsAr.trim(),
            targetRepeat = 1,
            sharePayload = buildString {
                append("${sign.titleAr} (${sign.badgeAr})\n\n")
                append("${sign.summaryAr}\n\n")
                append("الأحاديث النبوية:\n${sign.hadithTextAr}\n\n")
                append("التفصيل: ${sign.explanationAr}\n\n")
                append("الوقاية والعبرة: ${sign.protectionAndLessonsAr}")
            },
            extraSections = sections
        )
    }
}

fun List<HijriGuideTopic>.toHijriGuideReaderItems(
    sectionTitleAr: String = "الأشهر الهجرية — التعريف والشروط والأحكام والفوائد"
): List<ReaderPlayableItem> {
    return map { topic ->
        ReaderPlayableItem(
            id = "hijri_guide_${topic.id}",
            domain = ReaderContentDomain.ISLAMIC_INFO,
            categoryTitleAr = sectionTitleAr,
            openingBannerAr = "${topic.badgeAr}: ${topic.titleAr}",
            titleAr = topic.titleAr,
            textAr = topic.bodyAr.trim(),
            citationAr = "[${topic.badgeAr} • التقويم الهجري]",
            virtueOrNoteAr = topic.titleAr,
            targetRepeat = 1,
            sharePayload = "${topic.titleAr}\n\n${topic.bodyAr}"
        )
    }
}

fun List<HijriMonthEntry>.toHijriMonthReaderItems(
    sectionTitleAr: String = "الأشهر الهجرية الإثنا عشر"
): List<ReaderPlayableItem> {
    return map { month ->
        val sections = buildList {
            if (month.conditionsAndRulingsAr.isNotBlank()) {
                add("الشروط والضوابط والأحكام الفقهية" to month.conditionsAndRulingsAr.trim())
            }
            if (month.virtuesAndBenefitsAr.isNotBlank()) {
                add("الفضائل والفوائد الإيمانية" to month.virtuesAndBenefitsAr.trim())
            }
            if (month.quranAndHadithEvidenceAr.isNotBlank()) {
                add("الأدلة من القرآن والسنة النبوية" to month.quranAndHadithEvidenceAr.trim())
            }
            if (month.historicalEventsAr.isNotBlank()) {
                add("أبرز الأحداث التاريخية في الشهر" to month.historicalEventsAr.trim())
            }
        }
        ReaderPlayableItem(
            id = "hijri_month_${month.id}",
            domain = ReaderContentDomain.ISLAMIC_INFO,
            categoryTitleAr = sectionTitleAr,
            openingBannerAr = "${month.orderNumber}. ${month.nameAr}" +
                if (month.isSacredMonth) " (شهر حرام)" else "",
            titleAr = month.nameAr,
            textAr = month.definitionAndEtymologyAr.trim(),
            citationAr = "[الشهر ${month.orderNumber} من السنة الهجرية" +
                if (month.isSacredMonth) " • من الأشهر الحرم]" else "]",
            virtueOrNoteAr = month.subtitleAr,
            targetRepeat = 1,
            sharePayload = buildString {
                append("${month.orderNumber}. ${month.nameAr}")
                if (month.isSacredMonth) append(" (من الأشهر الحرم الأربعة)")
                append("\n${month.subtitleAr}\n\n")
                append("التعريف:\n${month.definitionAndEtymologyAr}\n\n")
                append("الشروط والأحكام:\n${month.conditionsAndRulingsAr}\n\n")
                append("الفضائل والفوائد:\n${month.virtuesAndBenefitsAr}\n\n")
                append("الأدلة:\n${month.quranAndHadithEvidenceAr}\n\n")
                append("أبرز الأحداث:\n${month.historicalEventsAr}")
            },
            extraSections = sections
        )
    }
}

fun List<TawheedDivisionEntry>.toTawheedDivisionReaderItems(
    sectionTitleAr: String = "أقسام التوحيد الثلاثة"
): List<ReaderPlayableItem> {
    return map { div ->
        val sections = buildList {
            if (div.quranAndHadithEvidenceAr.isNotBlank()) add("الأدلة من القرآن والسنة" to div.quranAndHadithEvidenceAr.trim())
            if (div.detailedExplanationAr.isNotBlank()) add("التفصيل والبيان العقدي" to div.detailedExplanationAr.trim())
            if (div.practicalApplicationAr.isNotBlank()) add("الثمرة والتطبيق الإيماني" to div.practicalApplicationAr.trim())
        }
        ReaderPlayableItem(
            id = "tawheed_div_${div.id}",
            domain = ReaderContentDomain.ISLAMIC_INFO,
            categoryTitleAr = sectionTitleAr,
            openingBannerAr = "${div.orderNumber}. ${div.titleAr}",
            titleAr = div.titleAr,
            textAr = div.summaryAr.trim(),
            citationAr = "[$sectionTitleAr]",
            virtueOrNoteAr = div.practicalApplicationAr.trim(),
            targetRepeat = 1,
            sharePayload = "${div.titleAr}\n\n${div.summaryAr}\n\n${div.detailedExplanationAr}\n\n${div.quranAndHadithEvidenceAr}",
            extraSections = sections
        )
    }
}

fun List<TawheedConditionEntry>.toTawheedConditionReaderItems(
    sectionTitleAr: String = "شروط لا إله إلا الله"
): List<ReaderPlayableItem> {
    return map { cond ->
        val sections = buildList {
            if (cond.quranAndHadithEvidenceAr.isNotBlank()) add("الأدلة من القرآن والسنة" to cond.quranAndHadithEvidenceAr.trim())
            if (cond.detailedExplanationAr.isNotBlank()) add("الشرح والبيان" to cond.detailedExplanationAr.trim())
        }
        ReaderPlayableItem(
            id = "tawheed_cond_${cond.id}",
            domain = ReaderContentDomain.ISLAMIC_INFO,
            categoryTitleAr = sectionTitleAr,
            openingBannerAr = "${cond.orderNumber}. ${cond.titleAr} — ${cond.oppositeAr}",
            titleAr = "${cond.titleAr} (${cond.oppositeAr})",
            textAr = cond.detailedExplanationAr.trim(),
            citationAr = "[شروط لا إله إلا الله الثمانية]",
            virtueOrNoteAr = cond.oppositeAr,
            targetRepeat = 1,
            sharePayload = "${cond.titleAr} (${cond.oppositeAr})\n\n${cond.detailedExplanationAr}\n\n${cond.quranAndHadithEvidenceAr}",
            extraSections = sections
        )
    }
}

fun List<IslamNullifierEntry>.toIslamNullifierReaderItems(
    sectionTitleAr: String = "نواقض الإسلام العشرة"
): List<ReaderPlayableItem> {
    return map { item ->
        val sections = buildList {
            if (item.quranAndHadithEvidenceAr.isNotBlank()) add("الأدلة من القرآن والسنة" to item.quranAndHadithEvidenceAr.trim())
            if (item.detailedExplanationAr.isNotBlank()) add("التفصيل والتحذير الشرعي" to item.detailedExplanationAr.trim())
            if (item.preventionAr.isNotBlank()) add("الوقاية والثبات على التوحيد" to item.preventionAr.trim())
        }
        ReaderPlayableItem(
            id = "tawheed_null_${item.id}",
            domain = ReaderContentDomain.ISLAMIC_INFO,
            categoryTitleAr = sectionTitleAr,
            openingBannerAr = item.titleAr,
            titleAr = item.titleAr,
            textAr = item.summaryAr.trim(),
            citationAr = "[نواقض الإسلام]",
            virtueOrNoteAr = item.preventionAr.trim(),
            targetRepeat = 1,
            sharePayload = "${item.titleAr}\n${item.summaryAr}\n\n${item.detailedExplanationAr}\n\n${item.quranAndHadithEvidenceAr}",
            extraSections = sections
        )
    }
}


