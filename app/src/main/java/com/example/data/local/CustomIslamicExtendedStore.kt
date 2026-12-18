package com.example.data.local

import android.content.SharedPreferences
import com.example.data.models.BattleInfo
import com.example.data.models.GeneralQA
import com.example.data.models.Hadith
import com.example.data.models.InventionInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Persists full add/edit/delete/reset overrides for the extended Islamic information
 * and general Q&A datasets. An explicit empty JSON array ("[]") is preserved so deleting
 * every item in a section persists until the user taps Reset.
 */
class CustomIslamicExtendedStore(private val prefs: SharedPreferences) {

    private val _generalQAs = MutableStateFlow(loadList(KEY_GENERAL_QA, QuestionsDataset.generalQuestions, ::parseGeneralQA))
    val generalQAs: StateFlow<List<GeneralQA>> = _generalQAs.asStateFlow()

    private val _asmaulHusna = MutableStateFlow(loadList(KEY_ASMA, AsmaulHusnaData.names, ::parseAsma))
    val asmaulHusna: StateFlow<List<AsmaulHusnaEntry>> = _asmaulHusna.asStateFlow()

    private val _battles = MutableStateFlow(loadList(KEY_BATTLES, FullChroniclesData.fullGhazwatList, ::parseBattle))
    val battles: StateFlow<List<BattleInfo>> = _battles.asStateFlow()

    private val _majorConquests = MutableStateFlow(loadList(KEY_CONQUESTS, FullChroniclesData.majorConquests, ::parseBattle))
    val majorConquests: StateFlow<List<BattleInfo>> = _majorConquests.asStateFlow()

    private val _majorSaraya = MutableStateFlow(loadList(KEY_SARAYA, FullChroniclesData.majorSaraya, ::parseBattle))
    val majorSaraya: StateFlow<List<BattleInfo>> = _majorSaraya.asStateFlow()

    private val _inventions = MutableStateFlow(loadList(KEY_INVENTIONS, IslamicKnowledgeData.inventions, ::parseInvention))
    val inventions: StateFlow<List<InventionInfo>> = _inventions.asStateFlow()

    private val _hijriMonths = MutableStateFlow(loadList(KEY_HIJRI_MONTHS, HijriMonthsData.months, ::parseHijriMonth))
    val hijriMonths: StateFlow<List<HijriMonthEntry>> = _hijriMonths.asStateFlow()

    private val _hijriGuides = MutableStateFlow(loadList(KEY_HIJRI_GUIDES, HijriMonthsData.guideTopics, ::parseHijriGuide))
    val hijriGuides: StateFlow<List<HijriGuideTopic>> = _hijriGuides.asStateFlow()

    private val _sunnahHadiths = MutableStateFlow(loadList(KEY_HADITHS, SunnahDataset.hadiths, ::parseHadith))
    val sunnahHadiths: StateFlow<List<Hadith>> = _sunnahHadiths.asStateFlow()

    // 1. General Q&A
    fun addGeneralQA(questionAr: String, answerAr: String, categoryAr: String, hintAr: String, difficultyAr: String) {
        val item = GeneralQA(
            id = newId("gen_qa"),
            questionAr = questionAr.trim(),
            answerAr = answerAr.trim(),
            categoryAr = categoryAr.trim().ifEmpty { "ثقافة عامة" },
            hintAr = hintAr.trim(),
            difficultyAr = difficultyAr.trim().ifEmpty { "متوسط" }
        )
        saveList(KEY_GENERAL_QA, _generalQAs, listOf(item) + _generalQAs.value, ::toJson)
    }

    fun updateGeneralQA(id: String, questionAr: String, answerAr: String, categoryAr: String, hintAr: String, difficultyAr: String) {
        val updated = _generalQAs.value.map {
            if (it.id == id) it.copy(
                questionAr = questionAr.trim(),
                answerAr = answerAr.trim(),
                categoryAr = categoryAr.trim().ifEmpty { it.categoryAr },
                hintAr = hintAr.trim(),
                difficultyAr = difficultyAr.trim().ifEmpty { it.difficultyAr }
            ) else it
        }
        saveList(KEY_GENERAL_QA, _generalQAs, updated, ::toJson)
    }

    fun deleteGeneralQA(id: String) =
        saveList(KEY_GENERAL_QA, _generalQAs, _generalQAs.value.filter { it.id != id }, ::toJson)

    fun resetGeneralQAs() = resetList(KEY_GENERAL_QA, _generalQAs, QuestionsDataset.generalQuestions)

    // 2. Asmaul Husna
    fun addAsmaulHusna(nameAr: String, meaningAr: String, explanationAr: String, evidenceAr: String, invocationBenefitAr: String) {
        val nextOrder = (_asmaulHusna.value.maxOfOrNull { it.orderNumber } ?: 0) + 1
        val item = AsmaulHusnaEntry(
            id = newId("asma"),
            orderNumber = nextOrder,
            nameAr = nameAr.trim(),
            meaningAr = meaningAr.trim(),
            explanationAr = explanationAr.trim(),
            evidenceAr = evidenceAr.trim(),
            invocationBenefitAr = invocationBenefitAr.trim()
        )
        saveList(KEY_ASMA, _asmaulHusna, _asmaulHusna.value + item, ::toJson)
    }

    fun updateAsmaulHusna(id: String, nameAr: String, meaningAr: String, explanationAr: String, evidenceAr: String, invocationBenefitAr: String) {
        val updated = _asmaulHusna.value.map {
            if (it.id == id) it.copy(
                nameAr = nameAr.trim(),
                meaningAr = meaningAr.trim(),
                explanationAr = explanationAr.trim(),
                evidenceAr = evidenceAr.trim(),
                invocationBenefitAr = invocationBenefitAr.trim()
            ) else it
        }
        saveList(KEY_ASMA, _asmaulHusna, updated, ::toJson)
    }

    fun deleteAsmaulHusna(id: String) {
        val reindexed = _asmaulHusna.value.filter { it.id != id }.mapIndexed { i, e -> e.copy(orderNumber = i + 1) }
        saveList(KEY_ASMA, _asmaulHusna, reindexed, ::toJson)
    }

    fun resetAsmaulHusna() = resetList(KEY_ASMA, _asmaulHusna, AsmaulHusnaData.names)

    // 3. Battles / Conquests / Saraya (group: "battle", "conquest", "saraya")
    private fun battleTarget(group: String): Triple<String, MutableStateFlow<List<BattleInfo>>, List<BattleInfo>> = when (group) {
        "conquest" -> Triple(KEY_CONQUESTS, _majorConquests, FullChroniclesData.majorConquests)
        "saraya" -> Triple(KEY_SARAYA, _majorSaraya, FullChroniclesData.majorSaraya)
        else -> Triple(KEY_BATTLES, _battles, FullChroniclesData.fullGhazwatList)
    }

    fun addBattle(group: String, info: BattleInfo) {
        val (key, flow, _) = battleTarget(group)
        val item = info.copy(id = newId("battle_$group"), nameAr = info.nameAr.trim())
        saveList(key, flow, listOf(item) + flow.value, ::toJson)
    }

    fun updateBattle(group: String, info: BattleInfo) {
        val (key, flow, _) = battleTarget(group)
        val updated = flow.value.map { if (it.id == info.id) info.copy(nameAr = info.nameAr.trim()) else it }
        saveList(key, flow, updated, ::toJson)
    }

    fun deleteBattle(group: String, id: String) {
        val (key, flow, _) = battleTarget(group)
        saveList(key, flow, flow.value.filter { it.id != id }, ::toJson)
    }

    fun resetBattles(group: String) {
        val (key, flow, defaults) = battleTarget(group)
        resetList(key, flow, defaults)
    }

    // 4. Muslim Inventions
    fun addInvention(nameAr: String, inventorAr: String, placeAndEraAr: String, howItWorksAr: String, impactAr: String, fieldAr: String) {
        val item = InventionInfo(
            id = newId("inv"),
            nameAr = nameAr.trim(),
            inventorAr = inventorAr.trim(),
            placeAndEraAr = placeAndEraAr.trim(),
            howItWorksAr = howItWorksAr.trim(),
            impactAr = impactAr.trim(),
            fieldAr = fieldAr.trim().ifEmpty { "عام" }
        )
        saveList(KEY_INVENTIONS, _inventions, listOf(item) + _inventions.value, ::toJson)
    }

    fun updateInvention(id: String, nameAr: String, inventorAr: String, placeAndEraAr: String, howItWorksAr: String, impactAr: String, fieldAr: String) {
        val updated = _inventions.value.map {
            if (it.id == id) it.copy(
                nameAr = nameAr.trim(),
                inventorAr = inventorAr.trim(),
                placeAndEraAr = placeAndEraAr.trim(),
                howItWorksAr = howItWorksAr.trim(),
                impactAr = impactAr.trim(),
                fieldAr = fieldAr.trim().ifEmpty { it.fieldAr }
            ) else it
        }
        saveList(KEY_INVENTIONS, _inventions, updated, ::toJson)
    }

    fun deleteInvention(id: String) =
        saveList(KEY_INVENTIONS, _inventions, _inventions.value.filter { it.id != id }, ::toJson)

    fun resetInventions() = resetList(KEY_INVENTIONS, _inventions, IslamicKnowledgeData.inventions)

    // 5. Hijri Months & Guides
    fun addHijriMonth(entry: HijriMonthEntry) {
        val nextOrder = (_hijriMonths.value.maxOfOrNull { it.orderNumber } ?: 0) + 1
        saveList(KEY_HIJRI_MONTHS, _hijriMonths, _hijriMonths.value + entry.copy(id = newId("hmonth"), orderNumber = nextOrder), ::toJson)
    }

    fun updateHijriMonth(entry: HijriMonthEntry) {
        val updated = _hijriMonths.value.map { if (it.id == entry.id) entry else it }
        saveList(KEY_HIJRI_MONTHS, _hijriMonths, updated, ::toJson)
    }

    fun deleteHijriMonth(id: String) {
        val reindexed = _hijriMonths.value.filter { it.id != id }.mapIndexed { i, m -> m.copy(orderNumber = i + 1) }
        saveList(KEY_HIJRI_MONTHS, _hijriMonths, reindexed, ::toJson)
    }

    fun resetHijriMonths() = resetList(KEY_HIJRI_MONTHS, _hijriMonths, HijriMonthsData.months)

    fun addHijriGuide(titleAr: String, badgeAr: String, bodyAr: String) {
        val item = HijriGuideTopic(newId("hguide"), titleAr.trim(), badgeAr.trim().ifEmpty { "فائدة" }, bodyAr.trim())
        saveList(KEY_HIJRI_GUIDES, _hijriGuides, _hijriGuides.value + item, ::toJson)
    }

    fun updateHijriGuide(id: String, titleAr: String, badgeAr: String, bodyAr: String) {
        val updated = _hijriGuides.value.map {
            if (it.id == id) it.copy(titleAr = titleAr.trim(), badgeAr = badgeAr.trim().ifEmpty { it.badgeAr }, bodyAr = bodyAr.trim()) else it
        }
        saveList(KEY_HIJRI_GUIDES, _hijriGuides, updated, ::toJson)
    }

    fun deleteHijriGuide(id: String) =
        saveList(KEY_HIJRI_GUIDES, _hijriGuides, _hijriGuides.value.filter { it.id != id }, ::toJson)

    fun resetHijriGuides() = resetList(KEY_HIJRI_GUIDES, _hijriGuides, HijriMonthsData.guideTopics)

    // 6. Sunnah Hadiths
    fun addHadith(bookAr: String, chapterAr: String, narratorAr: String, textAr: String, explanationAr: String, gradeAr: String) {
        val nextId = (_sunnahHadiths.value.maxOfOrNull { it.id } ?: 0) + 1
        val item = Hadith(
            id = nextId,
            bookAr = bookAr.trim().ifEmpty { "صحيح البخاري" },
            bookEn = "",
            chapterAr = chapterAr.trim().ifEmpty { "عام" },
            narratorAr = narratorAr.trim(),
            textAr = textAr.trim(),
            explanationAr = explanationAr.trim(),
            gradeAr = gradeAr.trim().ifEmpty { "صحيح" }
        )
        saveList(KEY_HADITHS, _sunnahHadiths, listOf(item) + _sunnahHadiths.value, ::toJson)
    }

    fun updateHadith(id: Int, bookAr: String, chapterAr: String, narratorAr: String, textAr: String, explanationAr: String, gradeAr: String) {
        val updated = _sunnahHadiths.value.map {
            if (it.id == id) it.copy(
                bookAr = bookAr.trim().ifEmpty { it.bookAr },
                chapterAr = chapterAr.trim().ifEmpty { it.chapterAr },
                narratorAr = narratorAr.trim(),
                textAr = textAr.trim(),
                explanationAr = explanationAr.trim(),
                gradeAr = gradeAr.trim().ifEmpty { it.gradeAr }
            ) else it
        }
        saveList(KEY_HADITHS, _sunnahHadiths, updated, ::toJson)
    }

    fun deleteHadith(id: Int) =
        saveList(KEY_HADITHS, _sunnahHadiths, _sunnahHadiths.value.filter { it.id != id }, ::toJson)

    fun resetHadiths() = resetList(KEY_HADITHS, _sunnahHadiths, SunnahDataset.hadiths)

    // Generic JSON helpers
    private fun <T> loadList(key: String, defaults: List<T>, parse: (JSONObject) -> T): List<T> {
        val raw = prefs.getString(key, null) ?: return defaults
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { i -> parse(arr.getJSONObject(i)) }
        } catch (_: Exception) {
            defaults
        }
    }

    private fun <T> saveList(key: String, flow: MutableStateFlow<List<T>>, list: List<T>, encode: (T) -> JSONObject) {
        val arr = JSONArray()
        list.forEach { arr.put(encode(it)) }
        prefs.edit().putString(key, arr.toString()).apply()
        flow.value = list
    }

    private fun <T> resetList(key: String, flow: MutableStateFlow<List<T>>, defaults: List<T>) {
        prefs.edit().remove(key).apply()
        flow.value = defaults
    }

    private fun newId(prefix: String): String = "${prefix}_${UUID.randomUUID().toString().take(8)}"

    // Serializers
    private fun parseGeneralQA(o: JSONObject) = GeneralQA(
        id = o.getString("id"),
        questionAr = o.getString("questionAr"),
        answerAr = o.getString("answerAr"),
        categoryAr = o.optString("categoryAr", "ثقافة عامة"),
        hintAr = o.optString("hintAr", ""),
        difficultyAr = o.optString("difficultyAr", "متوسط")
    )

    private fun toJson(i: GeneralQA) = JSONObject().apply {
        put("id", i.id); put("questionAr", i.questionAr); put("answerAr", i.answerAr)
        put("categoryAr", i.categoryAr); put("hintAr", i.hintAr); put("difficultyAr", i.difficultyAr)
    }

    private fun parseAsma(o: JSONObject) = AsmaulHusnaEntry(
        id = o.getString("id"),
        orderNumber = o.optInt("orderNumber", 1),
        nameAr = o.getString("nameAr"),
        meaningAr = o.optString("meaningAr", ""),
        explanationAr = o.optString("explanationAr", ""),
        evidenceAr = o.optString("evidenceAr", ""),
        invocationBenefitAr = o.optString("invocationBenefitAr", "")
    )

    private fun toJson(i: AsmaulHusnaEntry) = JSONObject().apply {
        put("id", i.id); put("orderNumber", i.orderNumber); put("nameAr", i.nameAr)
        put("meaningAr", i.meaningAr); put("explanationAr", i.explanationAr)
        put("evidenceAr", i.evidenceAr); put("invocationBenefitAr", i.invocationBenefitAr)
    }

    private fun parseBattle(o: JSONObject) = BattleInfo(
        id = o.getString("id"),
        nameAr = o.getString("nameAr"),
        yearH = o.optString("yearH", ""),
        yearG = o.optString("yearG", ""),
        leaderMuslims = o.optString("leaderMuslims", ""),
        sidesAr = o.optString("sidesAr", ""),
        detailsAr = o.optString("detailsAr", ""),
        resultAr = o.optString("resultAr", ""),
        causesAr = o.optString("causesAr", ""),
        eventsAr = o.optString("eventsAr", ""),
        lessonsAr = o.optString("lessonsAr", ""),
        quranVerses = o.optString("quranVerses", ""),
        isMajor = o.optBoolean("isMajor", false)
    )

    private fun toJson(i: BattleInfo) = JSONObject().apply {
        put("id", i.id); put("nameAr", i.nameAr); put("yearH", i.yearH); put("yearG", i.yearG)
        put("leaderMuslims", i.leaderMuslims); put("sidesAr", i.sidesAr); put("detailsAr", i.detailsAr)
        put("resultAr", i.resultAr); put("causesAr", i.causesAr); put("eventsAr", i.eventsAr)
        put("lessonsAr", i.lessonsAr); put("quranVerses", i.quranVerses); put("isMajor", i.isMajor)
    }

    private fun parseInvention(o: JSONObject) = InventionInfo(
        id = o.getString("id"),
        nameAr = o.getString("nameAr"),
        inventorAr = o.optString("inventorAr", ""),
        placeAndEraAr = o.optString("placeAndEraAr", ""),
        howItWorksAr = o.optString("howItWorksAr", ""),
        impactAr = o.optString("impactAr", ""),
        fieldAr = o.optString("fieldAr", "عام")
    )

    private fun toJson(i: InventionInfo) = JSONObject().apply {
        put("id", i.id); put("nameAr", i.nameAr); put("inventorAr", i.inventorAr)
        put("placeAndEraAr", i.placeAndEraAr); put("howItWorksAr", i.howItWorksAr)
        put("impactAr", i.impactAr); put("fieldAr", i.fieldAr)
    }

    private fun parseHijriMonth(o: JSONObject) = HijriMonthEntry(
        id = o.getString("id"),
        orderNumber = o.optInt("orderNumber", 1),
        nameAr = o.getString("nameAr"),
        isSacredMonth = o.optBoolean("isSacredMonth", false),
        subtitleAr = o.optString("subtitleAr", ""),
        definitionAndEtymologyAr = o.optString("definitionAndEtymologyAr", ""),
        conditionsAndRulingsAr = o.optString("conditionsAndRulingsAr", ""),
        virtuesAndBenefitsAr = o.optString("virtuesAndBenefitsAr", ""),
        quranAndHadithEvidenceAr = o.optString("quranAndHadithEvidenceAr", ""),
        historicalEventsAr = o.optString("historicalEventsAr", "")
    )

    private fun toJson(i: HijriMonthEntry) = JSONObject().apply {
        put("id", i.id); put("orderNumber", i.orderNumber); put("nameAr", i.nameAr)
        put("isSacredMonth", i.isSacredMonth); put("subtitleAr", i.subtitleAr)
        put("definitionAndEtymologyAr", i.definitionAndEtymologyAr)
        put("conditionsAndRulingsAr", i.conditionsAndRulingsAr)
        put("virtuesAndBenefitsAr", i.virtuesAndBenefitsAr)
        put("quranAndHadithEvidenceAr", i.quranAndHadithEvidenceAr)
        put("historicalEventsAr", i.historicalEventsAr)
    }

    private fun parseHijriGuide(o: JSONObject) = HijriGuideTopic(
        id = o.getString("id"),
        titleAr = o.getString("titleAr"),
        badgeAr = o.optString("badgeAr", "فائدة"),
        bodyAr = o.optString("bodyAr", "")
    )

    private fun toJson(i: HijriGuideTopic) = JSONObject().apply {
        put("id", i.id); put("titleAr", i.titleAr); put("badgeAr", i.badgeAr); put("bodyAr", i.bodyAr)
    }

    private fun parseHadith(o: JSONObject) = Hadith(
        id = o.getInt("id"),
        bookAr = o.optString("bookAr", ""),
        bookEn = o.optString("bookEn", ""),
        chapterAr = o.optString("chapterAr", ""),
        narratorAr = o.optString("narratorAr", ""),
        textAr = o.getString("textAr"),
        explanationAr = o.optString("explanationAr", ""),
        gradeAr = o.optString("gradeAr", "صحيح")
    )

    private fun toJson(i: Hadith) = JSONObject().apply {
        put("id", i.id); put("bookAr", i.bookAr); put("bookEn", i.bookEn)
        put("chapterAr", i.chapterAr); put("narratorAr", i.narratorAr)
        put("textAr", i.textAr); put("explanationAr", i.explanationAr); put("gradeAr", i.gradeAr)
    }

    companion object {
        private const val KEY_GENERAL_QA = "custom_general_qa_v1"
        private const val KEY_ASMA = "custom_asmaul_husna_v1"
        private const val KEY_BATTLES = "custom_battles_v1"
        private const val KEY_CONQUESTS = "custom_conquests_v1"
        private const val KEY_SARAYA = "custom_saraya_v1"
        private const val KEY_INVENTIONS = "custom_inventions_v1"
        private const val KEY_HIJRI_MONTHS = "custom_hijri_months_v1"
        private const val KEY_HIJRI_GUIDES = "custom_hijri_guides_v1"
        private const val KEY_HADITHS = "custom_sunnah_hadiths_v1"
    }
}
