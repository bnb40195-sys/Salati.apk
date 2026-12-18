package com.example.data.local

import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Persists full add/edit/delete/reset overrides for the Tawheed (التوحيد ولا إله إلا الله)
 * and Signs of the Hour (علامات الساعة) datasets.
 */
class CustomCreedAndSignsStore(private val prefs: SharedPreferences) {

    private val _tawheedIntro = MutableStateFlow(loadTawheedIntro())
    val tawheedIntro: StateFlow<TawheedIntroInfo> = _tawheedIntro.asStateFlow()

    private val _tawheedDivisions = MutableStateFlow(loadList(KEY_DIVISIONS, TawheedData.divisions, ::parseDivision))
    val tawheedDivisions: StateFlow<List<TawheedDivisionEntry>> = _tawheedDivisions.asStateFlow()

    private val _tawheedConditions = MutableStateFlow(loadList(KEY_CONDITIONS, TawheedData.conditions, ::parseCondition))
    val tawheedConditions: StateFlow<List<TawheedConditionEntry>> = _tawheedConditions.asStateFlow()

    private val _islamNullifiers = MutableStateFlow(loadList(KEY_NULLIFIERS, TawheedData.nullifiers, ::parseNullifier))
    val islamNullifiers: StateFlow<List<IslamNullifierEntry>> = _islamNullifiers.asStateFlow()

    private val _yawmAlWaeed = MutableStateFlow(loadYawmAlWaeed())
    val yawmAlWaeed: StateFlow<YawmAlWaeedInfo> = _yawmAlWaeed.asStateFlow()

    private val _minorSigns = MutableStateFlow(loadList(KEY_MINOR_SIGNS, SignsOfHourDataset.minorSigns, ::parseMinorSign))
    val minorSigns: StateFlow<List<MinorSignEntry>> = _minorSigns.asStateFlow()

    private val _majorSigns = MutableStateFlow(loadList(KEY_MAJOR_SIGNS, SignsOfHourDataset.majorSigns, ::parseMajorSign))
    val majorSigns: StateFlow<List<MajorSignEntry>> = _majorSigns.asStateFlow()

    // Tawheed Intro
    fun updateTawheedIntro(info: TawheedIntroInfo) {
        val obj = JSONObject().apply {
            put("titleAr", info.titleAr.trim())
            put("badgeAr", info.badgeAr.trim())
            put("summaryAr", info.summaryAr.trim())
            put("pillarsOfShahadahAr", info.pillarsOfShahadahAr.trim())
            put("quranAndHadithAr", info.quranAndHadithAr.trim())
            put("virtuesAndFruitsAr", info.virtuesAndFruitsAr.trim())
        }
        prefs.edit().putString(KEY_TAWHEED_INTRO, obj.toString()).apply()
        _tawheedIntro.value = info
    }

    fun resetTawheedIntro() {
        prefs.edit().remove(KEY_TAWHEED_INTRO).apply()
        _tawheedIntro.value = TawheedData.intro
    }

    // Tawheed Divisions
    fun addTawheedDivision(titleAr: String, summaryAr: String, evidenceAr: String, explanationAr: String, practicalAr: String) {
        val next = (_tawheedDivisions.value.maxOfOrNull { it.orderNumber } ?: 0) + 1
        val item = TawheedDivisionEntry(
            id = newId("tdiv"),
            orderNumber = next,
            titleAr = titleAr.trim(),
            summaryAr = summaryAr.trim(),
            accentHex = 0xFF10B981L,
            iconType = TawheedDivisionIconType.RUBUBIYYAH_GLOBE,
            quranAndHadithEvidenceAr = evidenceAr.trim(),
            detailedExplanationAr = explanationAr.trim(),
            practicalApplicationAr = practicalAr.trim()
        )
        saveList(KEY_DIVISIONS, _tawheedDivisions, _tawheedDivisions.value + item, ::toJson)
    }

    fun updateTawheedDivision(id: String, titleAr: String, summaryAr: String, evidenceAr: String, explanationAr: String, practicalAr: String) {
        val updated = _tawheedDivisions.value.map {
            if (it.id == id) it.copy(
                titleAr = titleAr.trim(),
                summaryAr = summaryAr.trim(),
                quranAndHadithEvidenceAr = evidenceAr.trim(),
                detailedExplanationAr = explanationAr.trim(),
                practicalApplicationAr = practicalAr.trim()
            ) else it
        }
        saveList(KEY_DIVISIONS, _tawheedDivisions, updated, ::toJson)
    }

    fun deleteTawheedDivision(id: String) {
        val reindexed = _tawheedDivisions.value.filter { it.id != id }.mapIndexed { i, e -> e.copy(orderNumber = i + 1) }
        saveList(KEY_DIVISIONS, _tawheedDivisions, reindexed, ::toJson)
    }

    fun resetTawheedDivisions() = resetList(KEY_DIVISIONS, _tawheedDivisions, TawheedData.divisions)

    // Tawheed Conditions
    fun addTawheedCondition(titleAr: String, oppositeAr: String, evidenceAr: String, explanationAr: String) {
        val next = (_tawheedConditions.value.maxOfOrNull { it.orderNumber } ?: 0) + 1
        val item = TawheedConditionEntry(
            id = newId("tcond"),
            orderNumber = next,
            titleAr = titleAr.trim(),
            oppositeAr = oppositeAr.trim(),
            accentHex = 0xFFD4AF37L,
            iconType = TawheedConditionIconType.KNOWLEDGE_ILM,
            quranAndHadithEvidenceAr = evidenceAr.trim(),
            detailedExplanationAr = explanationAr.trim()
        )
        saveList(KEY_CONDITIONS, _tawheedConditions, _tawheedConditions.value + item, ::toJson)
    }

    fun updateTawheedCondition(id: String, titleAr: String, oppositeAr: String, evidenceAr: String, explanationAr: String) {
        val updated = _tawheedConditions.value.map {
            if (it.id == id) it.copy(
                titleAr = titleAr.trim(),
                oppositeAr = oppositeAr.trim(),
                quranAndHadithEvidenceAr = evidenceAr.trim(),
                detailedExplanationAr = explanationAr.trim()
            ) else it
        }
        saveList(KEY_CONDITIONS, _tawheedConditions, updated, ::toJson)
    }

    fun deleteTawheedCondition(id: String) {
        val reindexed = _tawheedConditions.value.filter { it.id != id }.mapIndexed { i, e -> e.copy(orderNumber = i + 1) }
        saveList(KEY_CONDITIONS, _tawheedConditions, reindexed, ::toJson)
    }

    fun resetTawheedConditions() = resetList(KEY_CONDITIONS, _tawheedConditions, TawheedData.conditions)

    // Islam Nullifiers
    fun addIslamNullifier(titleAr: String, summaryAr: String, evidenceAr: String, explanationAr: String, preventionAr: String) {
        val next = (_islamNullifiers.value.maxOfOrNull { it.orderNumber } ?: 0) + 1
        val item = IslamNullifierEntry(
            id = newId("nullif"),
            orderNumber = next,
            titleAr = titleAr.trim(),
            summaryAr = summaryAr.trim(),
            iconType = NullifierIconType.SHIRK,
            quranAndHadithEvidenceAr = evidenceAr.trim(),
            detailedExplanationAr = explanationAr.trim(),
            preventionAr = preventionAr.trim()
        )
        saveList(KEY_NULLIFIERS, _islamNullifiers, _islamNullifiers.value + item, ::toJson)
    }

    fun updateIslamNullifier(id: String, titleAr: String, summaryAr: String, evidenceAr: String, explanationAr: String, preventionAr: String) {
        val updated = _islamNullifiers.value.map {
            if (it.id == id) it.copy(
                titleAr = titleAr.trim(),
                summaryAr = summaryAr.trim(),
                quranAndHadithEvidenceAr = evidenceAr.trim(),
                detailedExplanationAr = explanationAr.trim(),
                preventionAr = preventionAr.trim()
            ) else it
        }
        saveList(KEY_NULLIFIERS, _islamNullifiers, updated, ::toJson)
    }

    fun deleteIslamNullifier(id: String) {
        val reindexed = _islamNullifiers.value.filter { it.id != id }.mapIndexed { i, e -> e.copy(orderNumber = i + 1) }
        saveList(KEY_NULLIFIERS, _islamNullifiers, reindexed, ::toJson)
    }

    fun resetIslamNullifiers() = resetList(KEY_NULLIFIERS, _islamNullifiers, TawheedData.nullifiers)

    // Yawm Al-Waeed
    fun updateYawmAlWaeed(info: YawmAlWaeedInfo) {
        val obj = JSONObject().apply {
            put("titleAr", info.titleAr.trim())
            put("primaryAyahAr", info.primaryAyahAr.trim())
            put("surahRefAr", info.surahRefAr.trim())
            put("additionalVersesAr", info.additionalVersesAr.trim())
            put("hadithTextAr", info.hadithTextAr.trim())
            put("tafsirAndPreparationAr", info.tafsirAndPreparationAr.trim())
        }
        prefs.edit().putString(KEY_YAWM_WAEED, obj.toString()).apply()
        _yawmAlWaeed.value = info
    }

    fun resetYawmAlWaeed() {
        prefs.edit().remove(KEY_YAWM_WAEED).apply()
        _yawmAlWaeed.value = SignsOfHourDataset.yawmAlWaeed
    }

    // Minor Signs
    fun addMinorSign(entry: MinorSignEntry) {
        val next = (_minorSigns.value.maxOfOrNull { it.orderNumber } ?: 0) + 1
        saveList(KEY_MINOR_SIGNS, _minorSigns, _minorSigns.value + entry.copy(id = newId("msign"), orderNumber = next), ::toJson)
    }

    fun updateMinorSign(entry: MinorSignEntry) {
        val updated = _minorSigns.value.map { if (it.id == entry.id) entry else it }
        saveList(KEY_MINOR_SIGNS, _minorSigns, updated, ::toJson)
    }

    fun deleteMinorSign(id: String) {
        val reindexed = _minorSigns.value.filter { it.id != id }.mapIndexed { i, e -> e.copy(orderNumber = i + 1) }
        saveList(KEY_MINOR_SIGNS, _minorSigns, reindexed, ::toJson)
    }

    fun resetMinorSigns() = resetList(KEY_MINOR_SIGNS, _minorSigns, SignsOfHourDataset.minorSigns)

    // Major Signs
    fun addMajorSign(entry: MajorSignEntry) {
        val next = (_majorSigns.value.maxOfOrNull { it.orderNumber } ?: 0) + 1
        saveList(KEY_MAJOR_SIGNS, _majorSigns, _majorSigns.value + entry.copy(id = newId("jgsign"), orderNumber = next), ::toJson)
    }

    fun updateMajorSign(entry: MajorSignEntry) {
        val updated = _majorSigns.value.map { if (it.id == entry.id) entry else it }
        saveList(KEY_MAJOR_SIGNS, _majorSigns, updated, ::toJson)
    }

    fun deleteMajorSign(id: String) {
        val reindexed = _majorSigns.value.filter { it.id != id }.mapIndexed { i, e -> e.copy(orderNumber = i + 1) }
        saveList(KEY_MAJOR_SIGNS, _majorSigns, reindexed, ::toJson)
    }

    fun resetMajorSigns() = resetList(KEY_MAJOR_SIGNS, _majorSigns, SignsOfHourDataset.majorSigns)

    // Helpers
    private fun loadTawheedIntro(): TawheedIntroInfo {
        val raw = prefs.getString(KEY_TAWHEED_INTRO, null) ?: return TawheedData.intro
        return try {
            val o = JSONObject(raw)
            TawheedIntroInfo(
                titleAr = o.optString("titleAr", TawheedData.intro.titleAr),
                badgeAr = o.optString("badgeAr", TawheedData.intro.badgeAr),
                summaryAr = o.optString("summaryAr", TawheedData.intro.summaryAr),
                pillarsOfShahadahAr = o.optString("pillarsOfShahadahAr", TawheedData.intro.pillarsOfShahadahAr),
                quranAndHadithAr = o.optString("quranAndHadithAr", TawheedData.intro.quranAndHadithAr),
                virtuesAndFruitsAr = o.optString("virtuesAndFruitsAr", TawheedData.intro.virtuesAndFruitsAr)
            )
        } catch (_: Exception) {
            TawheedData.intro
        }
    }

    private fun loadYawmAlWaeed(): YawmAlWaeedInfo {
        val raw = prefs.getString(KEY_YAWM_WAEED, null) ?: return SignsOfHourDataset.yawmAlWaeed
        return try {
            val o = JSONObject(raw)
            YawmAlWaeedInfo(
                titleAr = o.optString("titleAr", SignsOfHourDataset.yawmAlWaeed.titleAr),
                primaryAyahAr = o.optString("primaryAyahAr", SignsOfHourDataset.yawmAlWaeed.primaryAyahAr),
                surahRefAr = o.optString("surahRefAr", SignsOfHourDataset.yawmAlWaeed.surahRefAr),
                additionalVersesAr = o.optString("additionalVersesAr", SignsOfHourDataset.yawmAlWaeed.additionalVersesAr),
                hadithTextAr = o.optString("hadithTextAr", SignsOfHourDataset.yawmAlWaeed.hadithTextAr),
                tafsirAndPreparationAr = o.optString("tafsirAndPreparationAr", SignsOfHourDataset.yawmAlWaeed.tafsirAndPreparationAr)
            )
        } catch (_: Exception) {
            SignsOfHourDataset.yawmAlWaeed
        }
    }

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

    private fun parseDivision(o: JSONObject) = TawheedDivisionEntry(
        id = o.getString("id"),
        orderNumber = o.optInt("orderNumber", 1),
        titleAr = o.getString("titleAr"),
        summaryAr = o.optString("summaryAr", ""),
        accentHex = o.optLong("accentHex", 0xFF10B981L),
        iconType = runCatching { TawheedDivisionIconType.valueOf(o.optString("iconType")) }
            .getOrDefault(TawheedDivisionIconType.RUBUBIYYAH_GLOBE),
        quranAndHadithEvidenceAr = o.optString("quranAndHadithEvidenceAr", ""),
        detailedExplanationAr = o.optString("detailedExplanationAr", ""),
        practicalApplicationAr = o.optString("practicalApplicationAr", "")
    )

    private fun toJson(i: TawheedDivisionEntry) = JSONObject().apply {
        put("id", i.id); put("orderNumber", i.orderNumber); put("titleAr", i.titleAr)
        put("summaryAr", i.summaryAr); put("accentHex", i.accentHex); put("iconType", i.iconType.name)
        put("quranAndHadithEvidenceAr", i.quranAndHadithEvidenceAr)
        put("detailedExplanationAr", i.detailedExplanationAr)
        put("practicalApplicationAr", i.practicalApplicationAr)
    }

    private fun parseCondition(o: JSONObject) = TawheedConditionEntry(
        id = o.getString("id"),
        orderNumber = o.optInt("orderNumber", 1),
        titleAr = o.getString("titleAr"),
        oppositeAr = o.optString("oppositeAr", ""),
        accentHex = o.optLong("accentHex", 0xFFD4AF37L),
        iconType = runCatching { TawheedConditionIconType.valueOf(o.optString("iconType")) }
            .getOrDefault(TawheedConditionIconType.KNOWLEDGE_ILM),
        quranAndHadithEvidenceAr = o.optString("quranAndHadithEvidenceAr", ""),
        detailedExplanationAr = o.optString("detailedExplanationAr", "")
    )

    private fun toJson(i: TawheedConditionEntry) = JSONObject().apply {
        put("id", i.id); put("orderNumber", i.orderNumber); put("titleAr", i.titleAr)
        put("oppositeAr", i.oppositeAr); put("accentHex", i.accentHex); put("iconType", i.iconType.name)
        put("quranAndHadithEvidenceAr", i.quranAndHadithEvidenceAr)
        put("detailedExplanationAr", i.detailedExplanationAr)
    }

    private fun parseNullifier(o: JSONObject) = IslamNullifierEntry(
        id = o.getString("id"),
        orderNumber = o.optInt("orderNumber", 1),
        titleAr = o.getString("titleAr"),
        summaryAr = o.optString("summaryAr", ""),
        iconType = runCatching { NullifierIconType.valueOf(o.optString("iconType")) }
            .getOrDefault(NullifierIconType.SHIRK),
        quranAndHadithEvidenceAr = o.optString("quranAndHadithEvidenceAr", ""),
        detailedExplanationAr = o.optString("detailedExplanationAr", ""),
        preventionAr = o.optString("preventionAr", "")
    )

    private fun toJson(i: IslamNullifierEntry) = JSONObject().apply {
        put("id", i.id); put("orderNumber", i.orderNumber); put("titleAr", i.titleAr)
        put("summaryAr", i.summaryAr); put("iconType", i.iconType.name)
        put("quranAndHadithEvidenceAr", i.quranAndHadithEvidenceAr)
        put("detailedExplanationAr", i.detailedExplanationAr); put("preventionAr", i.preventionAr)
    }

    private fun parseMinorSign(o: JSONObject) = MinorSignEntry(
        id = o.getString("id"),
        orderNumber = o.optInt("orderNumber", 1),
        titleAr = o.getString("titleAr"),
        statusBadgeAr = o.optString("statusBadgeAr", "علامة صغرى"),
        iconType = runCatching { MinorSignIconType.valueOf(o.optString("iconType")) }
            .getOrDefault(MinorSignIconType.SCROLL),
        isHighlighted = o.optBoolean("isHighlighted", false),
        summaryAr = o.optString("summaryAr", ""),
        hadithTextAr = o.optString("hadithTextAr", ""),
        hadithSourceAr = o.optString("hadithSourceAr", ""),
        explanationAr = o.optString("explanationAr", ""),
        quranEvidenceAr = o.optString("quranEvidenceAr", ""),
        lessonsAr = o.optString("lessonsAr", "")
    )

    private fun toJson(i: MinorSignEntry) = JSONObject().apply {
        put("id", i.id); put("orderNumber", i.orderNumber); put("titleAr", i.titleAr)
        put("statusBadgeAr", i.statusBadgeAr); put("iconType", i.iconType.name)
        put("isHighlighted", i.isHighlighted); put("summaryAr", i.summaryAr)
        put("hadithTextAr", i.hadithTextAr); put("hadithSourceAr", i.hadithSourceAr)
        put("explanationAr", i.explanationAr); put("quranEvidenceAr", i.quranEvidenceAr)
        put("lessonsAr", i.lessonsAr)
    }

    private fun parseMajorSign(o: JSONObject) = MajorSignEntry(
        id = o.getString("id"),
        orderNumber = o.optInt("orderNumber", 1),
        badgeAr = o.optString("badgeAr", "علامة كبرى"),
        titleAr = o.getString("titleAr"),
        summaryAr = o.optString("summaryAr", ""),
        isCrimsonTitle = o.optBoolean("isCrimsonTitle", false),
        visualType = runCatching { MajorSignVisualType.valueOf(o.optString("visualType")) }
            .getOrDefault(MajorSignVisualType.SMOKE),
        hadithTextAr = o.optString("hadithTextAr", ""),
        hadithSourceAr = o.optString("hadithSourceAr", ""),
        explanationAr = o.optString("explanationAr", ""),
        quranEvidenceAr = o.optString("quranEvidenceAr", ""),
        protectionAndLessonsAr = o.optString("protectionAndLessonsAr", "")
    )

    private fun toJson(i: MajorSignEntry) = JSONObject().apply {
        put("id", i.id); put("orderNumber", i.orderNumber); put("badgeAr", i.badgeAr)
        put("titleAr", i.titleAr); put("summaryAr", i.summaryAr)
        put("isCrimsonTitle", i.isCrimsonTitle); put("visualType", i.visualType.name)
        put("hadithTextAr", i.hadithTextAr); put("hadithSourceAr", i.hadithSourceAr)
        put("explanationAr", i.explanationAr); put("quranEvidenceAr", i.quranEvidenceAr)
        put("protectionAndLessonsAr", i.protectionAndLessonsAr)
    }

    companion object {
        private const val KEY_TAWHEED_INTRO = "custom_tawheed_intro_v1"
        private const val KEY_DIVISIONS = "custom_tawheed_divisions_v1"
        private const val KEY_CONDITIONS = "custom_tawheed_conditions_v1"
        private const val KEY_NULLIFIERS = "custom_islam_nullifiers_v1"
        private const val KEY_YAWM_WAEED = "custom_yawm_waeed_v1"
        private const val KEY_MINOR_SIGNS = "custom_minor_signs_v1"
        private const val KEY_MAJOR_SIGNS = "custom_major_signs_v1"
    }
}
