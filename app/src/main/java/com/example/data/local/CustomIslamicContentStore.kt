package com.example.data.local

import android.content.SharedPreferences
import com.example.data.models.DhikrItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class CustomIslamicContentStore(private val prefs: SharedPreferences) {

    private fun defaultAdhkar(): List<DhikrItem> =
        FullAthkarDataset.allAdhkar + ExtendedAthkarDataset.additionalAdhkar

    private val _adhkarItems = MutableStateFlow(loadAdhkar())
    val adhkarItems: StateFlow<List<DhikrItem>> = _adhkarItems.asStateFlow()

    private val _prayerDefinitions = MutableStateFlow(loadPrayerDefinitions())
    val prayerDefinitions: StateFlow<List<PrayerDefinitionEntry>> = _prayerDefinitions.asStateFlow()

    private val _islamPillars = MutableStateFlow(loadPillarList("custom_islam_pillars_v1", PillarsAndPrayersData.islamPillars))
    val islamPillars: StateFlow<List<IslamPillarEntry>> = _islamPillars.asStateFlow()

    private val _imanPillars = MutableStateFlow(loadPillarList("custom_iman_pillars_v1", PillarsAndPrayersData.imanPillars))
    val imanPillars: StateFlow<List<IslamPillarEntry>> = _imanPillars.asStateFlow()

    private val _ruqyahItems = MutableStateFlow(loadRuqyahItems())
    val ruqyahItems: StateFlow<List<RuqyahEntry>> = _ruqyahItems.asStateFlow()

    // ==========================================
    // 1. ADHKAR & DUAS CRUD
    // ==========================================
    private fun loadAdhkar(): List<DhikrItem> {
        val defaults = defaultAdhkar()
        val defaultIds = defaults.map { it.id }
        val seededPrefKey = "seeded_adhkar_ids_v2"
        val jsonStr = prefs.getString("custom_adhkar_v1", null)
        if (jsonStr == null) {
            prefs.edit().putString(seededPrefKey, defaultIds.joinToString(",")).apply()
            return defaults
        }
        return try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<DhikrItem>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    DhikrItem(
                        id = obj.getString("id"),
                        category = obj.optString("category", "duas"),
                        textAr = obj.getString("textAr"),
                        benefitAr = obj.optString("benefitAr", ""),
                        targetCount = obj.optInt("targetCount", 1).coerceAtLeast(1),
                        sourceAr = obj.optString("sourceAr", "")
                    )
                )
            }
            val savedIds = list.map { it.id }.toSet()
            val previouslySeededRaw = prefs.getString(seededPrefKey, null)
            val candidatesToMerge = if (previouslySeededRaw == null) {
                defaults.filter { it.id in FullAthkarDataset.morningEveningPdfAdditionIds && it.id !in savedIds }
            } else {
                val seededSet = previouslySeededRaw.split(",").filter { it.isNotBlank() }.toSet()
                defaults.filter { it.id !in seededSet && it.id !in savedIds }
            }
            val updatedSeeded = (previouslySeededRaw?.split(",")?.filter { it.isNotBlank() }?.toSet().orEmpty()) + defaultIds
            if (candidatesToMerge.isNotEmpty()) {
                val merged = list + candidatesToMerge
                val mergedArr = JSONArray()
                merged.forEach { item ->
                    mergedArr.put(
                        JSONObject().apply {
                            put("id", item.id)
                            put("category", item.category)
                            put("textAr", item.textAr)
                            put("benefitAr", item.benefitAr)
                            put("targetCount", item.targetCount)
                            put("sourceAr", item.sourceAr)
                        }
                    )
                }
                prefs.edit()
                    .putString("custom_adhkar_v1", mergedArr.toString())
                    .putString(seededPrefKey, updatedSeeded.joinToString(","))
                    .apply()
                merged
            } else {
                if (previouslySeededRaw == null || updatedSeeded.size != previouslySeededRaw.split(",").count { it.isNotBlank() }) {
                    prefs.edit().putString(seededPrefKey, updatedSeeded.joinToString(",")).apply()
                }
                list
            }
        } catch (e: Exception) {
            defaults
        }
    }

    private fun saveAdhkar(list: List<DhikrItem>) {
        val array = JSONArray()
        list.forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("category", item.category)
                    put("textAr", item.textAr)
                    put("benefitAr", item.benefitAr)
                    put("targetCount", item.targetCount)
                    put("sourceAr", item.sourceAr)
                }
            )
        }
        prefs.edit().putString("custom_adhkar_v1", array.toString()).apply()
        _adhkarItems.value = list
    }

    fun addDhikr(category: String, textAr: String, benefitAr: String, targetCount: Int, sourceAr: String) {
        val item = DhikrItem(
            id = "custom_dhikr_" + UUID.randomUUID().toString().take(8),
            category = category.trim().ifEmpty { "duas" },
            textAr = textAr.trim(),
            benefitAr = benefitAr.trim(),
            targetCount = targetCount.coerceAtLeast(1),
            sourceAr = sourceAr.trim()
        )
        saveAdhkar(listOf(item) + _adhkarItems.value)
    }

    fun updateDhikr(id: String, category: String, textAr: String, benefitAr: String, targetCount: Int, sourceAr: String) {
        val updated = _adhkarItems.value.map {
            if (it.id == id) {
                it.copy(
                    category = category.trim().ifEmpty { it.category },
                    textAr = textAr.trim(),
                    benefitAr = benefitAr.trim(),
                    targetCount = targetCount.coerceAtLeast(1),
                    sourceAr = sourceAr.trim()
                )
            } else it
        }
        saveAdhkar(updated)
    }

    fun deleteDhikr(id: String) {
        saveAdhkar(_adhkarItems.value.filter { it.id != id })
    }

    fun resetAdhkar() {
        val defaults = defaultAdhkar()
        prefs.edit()
            .remove("custom_adhkar_v1")
            .putString("seeded_adhkar_ids_v2", defaults.map { it.id }.joinToString(","))
            .apply()
        _adhkarItems.value = defaults
    }

    // ==========================================
    // 2. PRAYER DEFINITIONS CRUD
    // ==========================================
    private fun loadPrayerDefinitions(): List<PrayerDefinitionEntry> {
        val jsonStr = prefs.getString("custom_prayer_defs_v1", null) ?: return PillarsAndPrayersData.prayerDefinitions
        return try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<PrayerDefinitionEntry>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    PrayerDefinitionEntry(
                        id = obj.getString("id"),
                        titleAr = obj.getString("titleAr"),
                        rulingAr = obj.optString("rulingAr", ""),
                        rakaatAr = obj.optString("rakaatAr", ""),
                        timeAr = obj.optString("timeAr", ""),
                        definitionAndVirtueAr = obj.optString("definitionAndVirtueAr", ""),
                        howToPerformAr = obj.optString("howToPerformAr", ""),
                        specialSupplicationAr = obj.optString("specialSupplicationAr", ""),
                        sourceAr = obj.optString("sourceAr", "")
                    )
                )
            }
            list
        } catch (e: Exception) {
            PillarsAndPrayersData.prayerDefinitions
        }
    }

    private fun savePrayerDefinitions(list: List<PrayerDefinitionEntry>) {
        val array = JSONArray()
        list.forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("titleAr", item.titleAr)
                    put("rulingAr", item.rulingAr)
                    put("rakaatAr", item.rakaatAr)
                    put("timeAr", item.timeAr)
                    put("definitionAndVirtueAr", item.definitionAndVirtueAr)
                    put("howToPerformAr", item.howToPerformAr)
                    put("specialSupplicationAr", item.specialSupplicationAr)
                    put("sourceAr", item.sourceAr)
                }
            )
        }
        prefs.edit().putString("custom_prayer_defs_v1", array.toString()).apply()
        _prayerDefinitions.value = list
    }

    fun addPrayerDefinition(
        titleAr: String,
        rulingAr: String,
        rakaatAr: String,
        timeAr: String,
        definitionAndVirtueAr: String,
        howToPerformAr: String,
        specialSupplicationAr: String,
        sourceAr: String
    ) {
        val entry = PrayerDefinitionEntry(
            id = "custom_prayer_" + UUID.randomUUID().toString().take(8),
            titleAr = titleAr.trim(),
            rulingAr = rulingAr.trim().ifEmpty { "سنة مستحبة" },
            rakaatAr = rakaatAr.trim().ifEmpty { "ركعتان" },
            timeAr = timeAr.trim(),
            definitionAndVirtueAr = definitionAndVirtueAr.trim(),
            howToPerformAr = howToPerformAr.trim(),
            specialSupplicationAr = specialSupplicationAr.trim(),
            sourceAr = sourceAr.trim()
        )
        savePrayerDefinitions(_prayerDefinitions.value + entry)
    }

    fun updatePrayerDefinition(
        id: String,
        titleAr: String,
        rulingAr: String,
        rakaatAr: String,
        timeAr: String,
        definitionAndVirtueAr: String,
        howToPerformAr: String,
        specialSupplicationAr: String,
        sourceAr: String
    ) {
        val updated = _prayerDefinitions.value.map {
            if (it.id == id) {
                it.copy(
                    titleAr = titleAr.trim(),
                    rulingAr = rulingAr.trim(),
                    rakaatAr = rakaatAr.trim(),
                    timeAr = timeAr.trim(),
                    definitionAndVirtueAr = definitionAndVirtueAr.trim(),
                    howToPerformAr = howToPerformAr.trim(),
                    specialSupplicationAr = specialSupplicationAr.trim(),
                    sourceAr = sourceAr.trim()
                )
            } else it
        }
        savePrayerDefinitions(updated)
    }

    fun deletePrayerDefinition(id: String) {
        savePrayerDefinitions(_prayerDefinitions.value.filter { it.id != id })
    }

    fun resetPrayerDefinitions() {
        prefs.edit().remove("custom_prayer_defs_v1").apply()
        _prayerDefinitions.value = PillarsAndPrayersData.prayerDefinitions
    }

    // ==========================================
    // 3 & 4. ISLAM PILLARS & IMAN PILLARS CRUD
    // ==========================================
    private fun loadPillarList(prefKey: String, defaults: List<IslamPillarEntry>): List<IslamPillarEntry> {
        val jsonStr = prefs.getString(prefKey, null) ?: return defaults
        return try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<IslamPillarEntry>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    IslamPillarEntry(
                        id = obj.getString("id"),
                        orderNumber = obj.optInt("orderNumber", i + 1),
                        titleAr = obj.getString("titleAr"),
                        subtitleAr = obj.optString("subtitleAr", ""),
                        definitionAr = obj.optString("definitionAr", ""),
                        evidenceAr = obj.optString("evidenceAr", ""),
                        conditionsAndPillarsAr = obj.optString("conditionsAndPillarsAr", ""),
                        practicalGuidanceAr = obj.optString("practicalGuidanceAr", "")
                    )
                )
            }
            list
        } catch (e: Exception) {
            defaults
        }
    }

    private fun savePillarList(
        prefKey: String,
        flow: MutableStateFlow<List<IslamPillarEntry>>,
        list: List<IslamPillarEntry>
    ) {
        val reindexed = list.mapIndexed { idx, entry -> entry.copy(orderNumber = idx + 1) }
        val array = JSONArray()
        reindexed.forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("orderNumber", item.orderNumber)
                    put("titleAr", item.titleAr)
                    put("subtitleAr", item.subtitleAr)
                    put("definitionAr", item.definitionAr)
                    put("evidenceAr", item.evidenceAr)
                    put("conditionsAndPillarsAr", item.conditionsAndPillarsAr)
                    put("practicalGuidanceAr", item.practicalGuidanceAr)
                }
            )
        }
        prefs.edit().putString(prefKey, array.toString()).apply()
        flow.value = reindexed
    }

    fun addIslamPillar(
        titleAr: String,
        subtitleAr: String,
        definitionAr: String,
        evidenceAr: String,
        conditionsAndPillarsAr: String,
        practicalGuidanceAr: String
    ) {
        val entry = IslamPillarEntry(
            id = "custom_islam_pillar_" + UUID.randomUUID().toString().take(8),
            orderNumber = _islamPillars.value.size + 1,
            titleAr = titleAr.trim(),
            subtitleAr = subtitleAr.trim(),
            definitionAr = definitionAr.trim(),
            evidenceAr = evidenceAr.trim(),
            conditionsAndPillarsAr = conditionsAndPillarsAr.trim(),
            practicalGuidanceAr = practicalGuidanceAr.trim()
        )
        savePillarList("custom_islam_pillars_v1", _islamPillars, _islamPillars.value + entry)
    }

    fun updateIslamPillar(
        id: String,
        titleAr: String,
        subtitleAr: String,
        definitionAr: String,
        evidenceAr: String,
        conditionsAndPillarsAr: String,
        practicalGuidanceAr: String
    ) {
        val updated = _islamPillars.value.map {
            if (it.id == id) {
                it.copy(
                    titleAr = titleAr.trim(),
                    subtitleAr = subtitleAr.trim(),
                    definitionAr = definitionAr.trim(),
                    evidenceAr = evidenceAr.trim(),
                    conditionsAndPillarsAr = conditionsAndPillarsAr.trim(),
                    practicalGuidanceAr = practicalGuidanceAr.trim()
                )
            } else it
        }
        savePillarList("custom_islam_pillars_v1", _islamPillars, updated)
    }

    fun deleteIslamPillar(id: String) {
        savePillarList("custom_islam_pillars_v1", _islamPillars, _islamPillars.value.filter { it.id != id })
    }

    fun resetIslamPillars() {
        prefs.edit().remove("custom_islam_pillars_v1").apply()
        _islamPillars.value = PillarsAndPrayersData.islamPillars
    }

    fun addImanPillar(
        titleAr: String,
        subtitleAr: String,
        definitionAr: String,
        evidenceAr: String,
        conditionsAndPillarsAr: String,
        practicalGuidanceAr: String
    ) {
        val entry = IslamPillarEntry(
            id = "custom_iman_pillar_" + UUID.randomUUID().toString().take(8),
            orderNumber = _imanPillars.value.size + 1,
            titleAr = titleAr.trim(),
            subtitleAr = subtitleAr.trim(),
            definitionAr = definitionAr.trim(),
            evidenceAr = evidenceAr.trim(),
            conditionsAndPillarsAr = conditionsAndPillarsAr.trim(),
            practicalGuidanceAr = practicalGuidanceAr.trim()
        )
        savePillarList("custom_iman_pillars_v1", _imanPillars, _imanPillars.value + entry)
    }

    fun updateImanPillar(
        id: String,
        titleAr: String,
        subtitleAr: String,
        definitionAr: String,
        evidenceAr: String,
        conditionsAndPillarsAr: String,
        practicalGuidanceAr: String
    ) {
        val updated = _imanPillars.value.map {
            if (it.id == id) {
                it.copy(
                    titleAr = titleAr.trim(),
                    subtitleAr = subtitleAr.trim(),
                    definitionAr = definitionAr.trim(),
                    evidenceAr = evidenceAr.trim(),
                    conditionsAndPillarsAr = conditionsAndPillarsAr.trim(),
                    practicalGuidanceAr = practicalGuidanceAr.trim()
                )
            } else it
        }
        savePillarList("custom_iman_pillars_v1", _imanPillars, updated)
    }

    fun deleteImanPillar(id: String) {
        savePillarList("custom_iman_pillars_v1", _imanPillars, _imanPillars.value.filter { it.id != id })
    }

    fun resetImanPillars() {
        prefs.edit().remove("custom_iman_pillars_v1").apply()
        _imanPillars.value = PillarsAndPrayersData.imanPillars
    }

    // ==========================================
    // 5. RUQYAH SHARIAH CRUD
    // ==========================================
    private fun loadRuqyahItems(): List<RuqyahEntry> {
        val jsonStr = prefs.getString("custom_ruqyah_v1", null) ?: return RuqyahData.items
        return try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<RuqyahEntry>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    RuqyahEntry(
                        id = obj.getString("id"),
                        orderNumber = obj.optInt("orderNumber", i + 1),
                        titleAr = obj.getString("titleAr"),
                        categoryAr = obj.optString("categoryAr", "آيات الشفاء"),
                        textAr = obj.getString("textAr"),
                        repeatCount = obj.optInt("repeatCount", 1).coerceAtLeast(1),
                        explanationAndBenefitAr = obj.optString("explanationAndBenefitAr", ""),
                        sourceAr = obj.optString("sourceAr", "")
                    )
                )
            }
            list
        } catch (e: Exception) {
            RuqyahData.items
        }
    }

    private fun saveRuqyahItems(list: List<RuqyahEntry>) {
        val reindexed = list.mapIndexed { idx, entry -> entry.copy(orderNumber = idx + 1) }
        val array = JSONArray()
        reindexed.forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("orderNumber", item.orderNumber)
                    put("titleAr", item.titleAr)
                    put("categoryAr", item.categoryAr)
                    put("textAr", item.textAr)
                    put("repeatCount", item.repeatCount)
                    put("explanationAndBenefitAr", item.explanationAndBenefitAr)
                    put("sourceAr", item.sourceAr)
                }
            )
        }
        prefs.edit().putString("custom_ruqyah_v1", array.toString()).apply()
        _ruqyahItems.value = reindexed
    }

    fun addRuqyah(
        titleAr: String,
        categoryAr: String,
        textAr: String,
        repeatCount: Int,
        explanationAndBenefitAr: String,
        sourceAr: String
    ) {
        val entry = RuqyahEntry(
            id = "custom_ruqyah_" + UUID.randomUUID().toString().take(8),
            orderNumber = _ruqyahItems.value.size + 1,
            titleAr = titleAr.trim(),
            categoryAr = categoryAr.trim().ifEmpty { "آيات الشفاء" },
            textAr = textAr.trim(),
            repeatCount = repeatCount.coerceAtLeast(1),
            explanationAndBenefitAr = explanationAndBenefitAr.trim(),
            sourceAr = sourceAr.trim()
        )
        saveRuqyahItems(_ruqyahItems.value + entry)
    }

    fun updateRuqyah(
        id: String,
        titleAr: String,
        categoryAr: String,
        textAr: String,
        repeatCount: Int,
        explanationAndBenefitAr: String,
        sourceAr: String
    ) {
        val updated = _ruqyahItems.value.map {
            if (it.id == id) {
                it.copy(
                    titleAr = titleAr.trim(),
                    categoryAr = categoryAr.trim(),
                    textAr = textAr.trim(),
                    repeatCount = repeatCount.coerceAtLeast(1),
                    explanationAndBenefitAr = explanationAndBenefitAr.trim(),
                    sourceAr = sourceAr.trim()
                )
            } else it
        }
        saveRuqyahItems(updated)
    }

    fun deleteRuqyah(id: String) {
        saveRuqyahItems(_ruqyahItems.value.filter { it.id != id })
    }

    fun resetRuqyah() {
        prefs.edit().remove("custom_ruqyah_v1").apply()
        _ruqyahItems.value = RuqyahData.items
    }
}
