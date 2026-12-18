package com.example.data.local

import android.content.SharedPreferences
import com.example.data.models.PrayerType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

data class PrayerIqamaConfig(
    val prayerKey: String,
    val enabled: Boolean = true,
    val minutesAfter: Int = 15,
    val soundId: String = "raw_adhan_fajr_khashi",
    val customTextAr: String = ""
)

data class PrayerPreAdhanDuaConfig(
    val prayerKey: String,
    val enabled: Boolean = true,
    val minutesBefore: Int = 10,
    val duaTextAr: String = DEFAULT_PRE_ADHAN_DUA_TEXT,
    val soundId: String = "raw_athkar_wakeup"
)

const val DEFAULT_PRE_ADHAN_DUA_TEXT = "اللهم إني أسألك الهدى والتقى والعفاف والغنى"

/**
 * Persists independent Iqamah (الإقامة) and Pre-Adhan Dua (دعاء قبل الأذان) settings
 * for each of the five daily obligatory prayers. Unsaved prayers gracefully inherit
 * the app's existing global Iqamah / Pre-Adhan preferences for backward compatibility.
 */
class PerPrayerAlertStore(
    private val prefs: SharedPreferences,
    private val defaultIqamaEnabled: () -> Boolean,
    private val defaultIqamaMinutes: () -> Int,
    private val defaultIqamaSound: () -> String,
    private val defaultPreAdhanEnabled: () -> Boolean,
    private val defaultPreAdhanMinutes: () -> Int,
    private val defaultPreAdhanText: () -> String,
    private val defaultPreAdhanSound: () -> String
) {
    private val _iqamaConfigs = MutableStateFlow(loadIqamaConfigs())
    val iqamaConfigs: StateFlow<Map<PrayerType, PrayerIqamaConfig>> = _iqamaConfigs.asStateFlow()

    private val _preAdhanDuaConfigs = MutableStateFlow(loadPreAdhanDuaConfigs())
    val preAdhanDuaConfigs: StateFlow<Map<PrayerType, PrayerPreAdhanDuaConfig>> = _preAdhanDuaConfigs.asStateFlow()

    private fun buildDefaultIqamaMap(): Map<PrayerType, PrayerIqamaConfig> {
        val enabled = defaultIqamaEnabled()
        val mins = defaultIqamaMinutes().coerceIn(MIN_IQAMA_MINUTES, MAX_IQAMA_MINUTES)
        val sound = AlertSoundsCatalog.normalizeSoundId(defaultIqamaSound(), DEFAULT_IQAMA_SOUND)
        return DAILY_PRAYERS.associateWith { prayer ->
            PrayerIqamaConfig(
                prayerKey = prayer.name,
                enabled = enabled,
                minutesAfter = mins,
                soundId = sound,
                customTextAr = ""
            )
        }
    }

    private fun buildDefaultPreAdhanMap(): Map<PrayerType, PrayerPreAdhanDuaConfig> {
        val enabled = defaultPreAdhanEnabled()
        val mins = defaultPreAdhanMinutes().coerceIn(MIN_PRE_ADHAN_MINUTES, MAX_PRE_ADHAN_MINUTES)
        val text = defaultPreAdhanText().ifBlank { DEFAULT_PRE_ADHAN_DUA_TEXT }
        val sound = AlertSoundsCatalog.normalizeSoundId(defaultPreAdhanSound(), DEFAULT_PRE_ADHAN_SOUND)
        return DAILY_PRAYERS.associateWith { prayer ->
            PrayerPreAdhanDuaConfig(
                prayerKey = prayer.name,
                enabled = enabled,
                minutesBefore = mins,
                duaTextAr = text,
                soundId = sound
            )
        }
    }

    private fun loadIqamaConfigs(): Map<PrayerType, PrayerIqamaConfig> {
        val defaults = buildDefaultIqamaMap()
        val raw = prefs.getString(KEY_IQAMA_MAP, null) ?: return defaults
        return try {
            val root = JSONObject(raw)
            DAILY_PRAYERS.associateWith { prayer ->
                val base = defaults.getValue(prayer)
                val obj = root.optJSONObject(prayer.name) ?: return@associateWith base
                PrayerIqamaConfig(
                    prayerKey = prayer.name,
                    enabled = obj.optBoolean("enabled", base.enabled),
                    minutesAfter = obj.optInt("minutesAfter", base.minutesAfter)
                        .coerceIn(MIN_IQAMA_MINUTES, MAX_IQAMA_MINUTES),
                    soundId = AlertSoundsCatalog.normalizeSoundId(
                        obj.optString("soundId", base.soundId),
                        DEFAULT_IQAMA_SOUND
                    ),
                    customTextAr = obj.optString("customTextAr", "")
                )
            }
        } catch (_: Exception) {
            defaults
        }
    }

    private fun loadPreAdhanDuaConfigs(): Map<PrayerType, PrayerPreAdhanDuaConfig> {
        val defaults = buildDefaultPreAdhanMap()
        val raw = prefs.getString(KEY_PRE_ADHAN_MAP, null) ?: return defaults
        return try {
            val root = JSONObject(raw)
            DAILY_PRAYERS.associateWith { prayer ->
                val base = defaults.getValue(prayer)
                val obj = root.optJSONObject(prayer.name) ?: return@associateWith base
                PrayerPreAdhanDuaConfig(
                    prayerKey = prayer.name,
                    enabled = obj.optBoolean("enabled", base.enabled),
                    minutesBefore = obj.optInt("minutesBefore", base.minutesBefore)
                        .coerceIn(MIN_PRE_ADHAN_MINUTES, MAX_PRE_ADHAN_MINUTES),
                    duaTextAr = obj.optString("duaTextAr", base.duaTextAr),
                    soundId = AlertSoundsCatalog.normalizeSoundId(
                        obj.optString("soundId", base.soundId),
                        DEFAULT_PRE_ADHAN_SOUND
                    )
                )
            }
        } catch (_: Exception) {
            defaults
        }
    }

    private fun saveIqamaConfigs(map: Map<PrayerType, PrayerIqamaConfig>) {
        val root = JSONObject()
        DAILY_PRAYERS.forEach { prayer ->
            val cfg = map[prayer] ?: return@forEach
            root.put(
                prayer.name,
                JSONObject().apply {
                    put("enabled", cfg.enabled)
                    put("minutesAfter", cfg.minutesAfter.coerceIn(MIN_IQAMA_MINUTES, MAX_IQAMA_MINUTES))
                    put("soundId", AlertSoundsCatalog.normalizeSoundId(cfg.soundId, DEFAULT_IQAMA_SOUND))
                    put("customTextAr", cfg.customTextAr.trim())
                }
            )
        }
        prefs.edit().putString(KEY_IQAMA_MAP, root.toString()).apply()
        _iqamaConfigs.value = map
    }

    private fun savePreAdhanDuaConfigs(map: Map<PrayerType, PrayerPreAdhanDuaConfig>) {
        val root = JSONObject()
        DAILY_PRAYERS.forEach { prayer ->
            val cfg = map[prayer] ?: return@forEach
            root.put(
                prayer.name,
                JSONObject().apply {
                    put("enabled", cfg.enabled)
                    put("minutesBefore", cfg.minutesBefore.coerceIn(MIN_PRE_ADHAN_MINUTES, MAX_PRE_ADHAN_MINUTES))
                    put("duaTextAr", cfg.duaTextAr.trim())
                    put("soundId", AlertSoundsCatalog.normalizeSoundId(cfg.soundId, DEFAULT_PRE_ADHAN_SOUND))
                }
            )
        }
        prefs.edit().putString(KEY_PRE_ADHAN_MAP, root.toString()).apply()
        _preAdhanDuaConfigs.value = map
    }

    fun setIqamaConfig(prayer: PrayerType, config: PrayerIqamaConfig) {
        if (prayer !in DAILY_PRAYERS) return
        val normalized = config.copy(
            prayerKey = prayer.name,
            minutesAfter = config.minutesAfter.coerceIn(MIN_IQAMA_MINUTES, MAX_IQAMA_MINUTES),
            soundId = AlertSoundsCatalog.normalizeSoundId(config.soundId, DEFAULT_IQAMA_SOUND),
            customTextAr = config.customTextAr.trim()
        )
        saveIqamaConfigs(_iqamaConfigs.value + (prayer to normalized))
    }

    fun applyIqamaToAll(template: PrayerIqamaConfig) {
        val updated = DAILY_PRAYERS.associateWith { prayer ->
            template.copy(
                prayerKey = prayer.name,
                minutesAfter = template.minutesAfter.coerceIn(MIN_IQAMA_MINUTES, MAX_IQAMA_MINUTES),
                soundId = AlertSoundsCatalog.normalizeSoundId(template.soundId, DEFAULT_IQAMA_SOUND),
                customTextAr = template.customTextAr.trim()
            )
        }
        saveIqamaConfigs(updated)
    }

    fun resetIqamaConfigs() {
        prefs.edit().remove(KEY_IQAMA_MAP).apply()
        _iqamaConfigs.value = buildDefaultIqamaMap()
    }

    fun setPreAdhanDuaConfig(prayer: PrayerType, config: PrayerPreAdhanDuaConfig) {
        if (prayer !in DAILY_PRAYERS) return
        val normalized = config.copy(
            prayerKey = prayer.name,
            minutesBefore = config.minutesBefore.coerceIn(MIN_PRE_ADHAN_MINUTES, MAX_PRE_ADHAN_MINUTES),
            duaTextAr = config.duaTextAr.trim(),
            soundId = AlertSoundsCatalog.normalizeSoundId(config.soundId, DEFAULT_PRE_ADHAN_SOUND)
        )
        savePreAdhanDuaConfigs(_preAdhanDuaConfigs.value + (prayer to normalized))
    }

    fun applyPreAdhanDuaToAll(template: PrayerPreAdhanDuaConfig) {
        val updated = DAILY_PRAYERS.associateWith { prayer ->
            template.copy(
                prayerKey = prayer.name,
                minutesBefore = template.minutesBefore.coerceIn(MIN_PRE_ADHAN_MINUTES, MAX_PRE_ADHAN_MINUTES),
                duaTextAr = template.duaTextAr.trim(),
                soundId = AlertSoundsCatalog.normalizeSoundId(template.soundId, DEFAULT_PRE_ADHAN_SOUND)
            )
        }
        savePreAdhanDuaConfigs(updated)
    }

    fun resetPreAdhanDuaConfigs() {
        prefs.edit().remove(KEY_PRE_ADHAN_MAP).apply()
        _preAdhanDuaConfigs.value = buildDefaultPreAdhanMap()
    }

    fun syncGlobalIqama(enabled: Boolean, minutesAfter: Int, soundId: String) {
        val cleaned = AlertSoundsCatalog.normalizeSoundId(soundId, DEFAULT_IQAMA_SOUND)
        val clamped = minutesAfter.coerceIn(MIN_IQAMA_MINUTES, MAX_IQAMA_MINUTES)
        if (!prefs.contains(KEY_IQAMA_MAP)) {
            _iqamaConfigs.value = buildDefaultIqamaMap()
        } else {
            val updated = _iqamaConfigs.value.mapValues { (_, cfg) ->
                cfg.copy(enabled = enabled, minutesAfter = clamped, soundId = cleaned)
            }
            saveIqamaConfigs(updated)
        }
    }

    fun syncGlobalPreAdhanEnabledAndMinutes(enabled: Boolean, minutesBefore: Int) {
        val clamped = minutesBefore.coerceIn(MIN_PRE_ADHAN_MINUTES, MAX_PRE_ADHAN_MINUTES)
        if (!prefs.contains(KEY_PRE_ADHAN_MAP)) {
            _preAdhanDuaConfigs.value = buildDefaultPreAdhanMap()
        } else {
            val updated = _preAdhanDuaConfigs.value.mapValues { (_, cfg) ->
                cfg.copy(enabled = enabled, minutesBefore = clamped)
            }
            savePreAdhanDuaConfigs(updated)
        }
    }

    fun syncGlobalPreAdhanText(text: String) {
        if (!prefs.contains(KEY_PRE_ADHAN_MAP)) {
            _preAdhanDuaConfigs.value = buildDefaultPreAdhanMap()
        } else {
            val trimmed = text.trim()
            val updated = _preAdhanDuaConfigs.value.mapValues { (_, cfg) ->
                cfg.copy(duaTextAr = trimmed)
            }
            savePreAdhanDuaConfigs(updated)
        }
    }

    fun syncGlobalPreAdhanSound(soundId: String) {
        val cleaned = AlertSoundsCatalog.normalizeSoundId(soundId, DEFAULT_PRE_ADHAN_SOUND)
        if (!prefs.contains(KEY_PRE_ADHAN_MAP)) {
            _preAdhanDuaConfigs.value = buildDefaultPreAdhanMap()
        } else {
            val updated = _preAdhanDuaConfigs.value.mapValues { (_, cfg) ->
                cfg.copy(soundId = cleaned)
            }
            savePreAdhanDuaConfigs(updated)
        }
    }

    companion object {
        val DAILY_PRAYERS: List<PrayerType> = listOf(
            PrayerType.FAJR,
            PrayerType.DHUHR,
            PrayerType.ASR,
            PrayerType.MAGHRIB,
            PrayerType.ISHA
        )

        const val KEY_IQAMA_MAP = "per_prayer_iqama_v1"
        const val KEY_PRE_ADHAN_MAP = "per_prayer_pre_adhan_dua_v1"
        const val MIN_IQAMA_MINUTES = 1
        const val MAX_IQAMA_MINUTES = 45
        const val MIN_PRE_ADHAN_MINUTES = 1
        const val MAX_PRE_ADHAN_MINUTES = 60
        const val DEFAULT_IQAMA_SOUND = "raw_adhan_fajr_khashi"
        const val DEFAULT_PRE_ADHAN_SOUND = "raw_athkar_wakeup"
    }
}
