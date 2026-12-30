package com.example.data.local

import android.content.SharedPreferences
import com.example.data.models.AdhanAudioModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class AlertSoundOption(
    val id: String,
    val titleAr: String,
    val descriptionAr: String
)

data class FastingAlarmPref(
    val id: String,
    val title: String,
    val prayerRef: String = "الفجر",
    val minutesBefore: Int = 60,
    val selectedMonths: Set<String> = setOf("جميع الأشهر"),
    val selectedDays: Set<Int> = setOf(13, 14, 15),
    val isEnabled: Boolean = true,
    val volume: Float = 0.85f,
    val soundId: String = "raw_adhan_fajr_afasy",
    val soundName: String = "أذان الفجر - مشاري العفاسي",
    val colorHex: Long = 0xFF10B981L,
    val category: String = "suhur_fasting" // "suhur_fasting", "fasting", "suhur"
)

data class SpecialOccasionAlarm(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val dateDescAr: String,
    val badgeAr: String,
    val time: String = "06:00",
    val soundId: String = "raw_adhan_complete",
    val soundName: String = "الأذان الكامل",
    val isEnabled: Boolean = true,
    val dateMillis: Long? = null
)

object AlertSoundsCatalog {
    val builtInAlertSounds: List<AlertSoundOption> = listOf(
        AlertSoundOption("raw_adhan_complete", "الأذان الكامل", "الأذان الكامل المسجل بدون إنترنت"),
        AlertSoundOption("raw_adhan_fajr_afasy", "أذان الفجر - مشاري العفاسي", "أذان الفجر بصوت مشاري العفاسي بدون نت"),
        AlertSoundOption("raw_adhan_fajr_mansour_zahrani", "أذان الفجر - منصور الزهراني", "أذان الفجر بصوت منصور الزهراني بدون نت"),
        AlertSoundOption("raw_adhan_nasser_qatami", "أذان - ناصر القطامي", "أذان خاشع بصوت ناصر القطامي بدون نت"),
        AlertSoundOption("raw_adhan_fajr_khashi", "أذان فجر خاشع", "نداء هادئ وخاشع للفجر والتنبيه بدون نت"),
        AlertSoundOption("raw_pre_adhan_ayah_1", "إن الصلاة كانت على المؤمنين كتاباً موقوتاً (1)", "تذكير قبل الأذان • تلاوة خاشعة بدون نت"),
        AlertSoundOption("raw_pre_adhan_ayah_2", "إن الصلاة كانت على المؤمنين كتاباً موقوتاً (2)", "تذكير قبل الأذان • تلاوة ماهر المعيقلي بدون نت"),
        AlertSoundOption("raw_athkar_after_prayer_alafasy", "أذكار بعد الصلاة - مشاري العفاسي", "أذكار ما بعد الصلاة كاملة بصوت العفاسي بدون نت"),
        AlertSoundOption("raw_athkar_morning_hisyam", "أذكار الصباح - هشام الهراز", "أذكار الصباح كاملة بصوت هشام الهراز بدون نت"),
        AlertSoundOption("raw_athkar_morning_badr", "أذكار الصباح - بدر النفيس", "أذكار الصباح كاملة بصوت بدر النفيس بدون نت"),
        AlertSoundOption("raw_athkar_evening_rawae", "أذكار المساء - تلاوة روائع", "أذكار المساء كاملة بصوت خاشع بدون نت"),
        AlertSoundOption("raw_athkar_evening_badr", "أذكار المساء - بدر النفيس", "أذكار المساء كاملة بصوت بدر النفيس بدون نت"),
        AlertSoundOption("raw_salawat_muhammad", "صلِّ على محمد ﷺ", "تنبيه الصلاة على النبي محمد ﷺ بدون نت"),
        AlertSoundOption("raw_talbiyah_hajj", "تلبية الحج (لبيك اللهم لبيك)", "تلبية الحج والعمرة بصوت جماعي بدون نت"),
        AlertSoundOption("raw_athkar_wakeup", "ذكر الاستيقاظ من النوم", "الحمد لله الذي أحيانا بعد ما أماتنا وإليه النشور")
    )

    const val SILENT_SOUND_ID = "silent"
    const val SILENT_SOUND_NAME = "بدون صوت (صامت)"

    fun normalizeSoundId(soundId: String?, fallback: String = "raw_adhan_complete"): String {
        val id = soundId?.trim().orEmpty()
        if (id.isEmpty()) return fallback
        if (id == SILENT_SOUND_ID || id == "vibrate_only" || id == "default") return id
        if (id.startsWith("custom_snd_") || id.startsWith("raw_")) {
            return if (id.startsWith("raw_") && builtInAlertSounds.none { it.id == id }) fallback else id
        }
        return when (id) {
            "makkah", "madinah", "quds", "alaqsa", "friday_2",
            "adhan_reminder_makkah", "adhan_reminder_voice", "iqama_makkah" -> "raw_adhan_complete"
            "afasy", "alafasy", "adhan_reminder_takbeer", "pre_takbeer", "chime_makkah", "chime_fajr" -> "raw_adhan_fajr_afasy"
            "adhan_reminder_ayah", "pre_prayer_ayah" -> "raw_pre_adhan_ayah_1"
            "abdulbasit", "friday_1" -> "raw_adhan_nasser_qatami"
            "iqama_takbeer", "iqama_calm", "iqama_madinah",
            "athkar_evening_voice", "chime_soft" -> "raw_adhan_fajr_khashi"
            "salawat_nabawi", "chime_madinah", "chime_gentle",
            "adhan_reminder_soft" -> "raw_salawat_muhammad"
            "athkar_morning_voice", "dua_pre_athan", "dua_waseela", "dua_tasbeeh" -> "raw_athkar_wakeup"
            "athkar_after_prayer", "post_prayer_alafasy" -> "raw_athkar_after_prayer_alafasy"
            else -> fallback
        }
    }

    fun resolveSoundName(soundId: String, adhanAudios: List<AdhanAudioModel> = emptyList()): String {
        val normalized = normalizeSoundId(soundId)
        if (normalized == SILENT_SOUND_ID) return SILENT_SOUND_NAME
        if (normalized == "vibrate_only") return "اهتزاز لطيف فقط"
        if (normalized == "default") return "الافتراضي (المؤذن الرئيسي)"
        builtInAlertSounds.find { it.id == normalized }?.let { return it.titleAr }
        adhanAudios.find { it.id == normalized }?.let { return it.nameAr }
        return "الأذان الكامل"
    }

    fun getDefaultSpecialOccasions(): List<SpecialOccasionAlarm> = listOf(
        SpecialOccasionAlarm(
            id = "occ_white_days",
            titleAr = "صيام الأيام البيض (13 و 14 و 15)",
            subtitleAr = "من كل شهر هجري • وصية النبي ﷺ لأبي هريرة",
            dateDescAr = "13، 14، 15 من كل شهر هجري",
            badgeAr = "شهرياً",
            time = "20:00",
            soundId = "raw_adhan_fajr_afasy",
            soundName = "أذان الفجر - مشاري العفاسي",
            isEnabled = true
        ),
        SpecialOccasionAlarm(
            id = "occ_eid_fitr",
            titleAr = "عيد الفطر المبارك",
            subtitleAr = "1 شوال • تذكير صلاة العيد مع تكبيرات العيد",
            dateDescAr = "1 شوال من كل عام",
            badgeAr = "سنوياً",
            time = "06:00",
            soundId = "raw_adhan_complete",
            soundName = "الأذان الكامل",
            isEnabled = true
        ),
        SpecialOccasionAlarm(
            id = "occ_eid_adha",
            titleAr = "عيد الأضحى المبارك",
            subtitleAr = "10 ذو الحجة • تكبيرات العيد وصلاة العيد والأضحية",
            dateDescAr = "10 ذو الحجة من كل عام",
            badgeAr = "سنوياً",
            time = "06:00",
            soundId = "raw_talbiyah_hajj",
            soundName = "تلبية الحج (لبيك اللهم لبيك)",
            isEnabled = true
        ),
        SpecialOccasionAlarm(
            id = "occ_arafah",
            titleAr = "صيام يوم عرفة العظيم",
            subtitleAr = "9 ذو الحجة • يكفر السنة الماضية والباقية",
            dateDescAr = "9 ذو الحجة",
            badgeAr = "فضل عظيم",
            time = "04:00",
            soundId = "raw_talbiyah_hajj",
            soundName = "تلبية الحج (لبيك اللهم لبيك)",
            isEnabled = true
        ),
        SpecialOccasionAlarm(
            id = "occ_ashura",
            titleAr = "صيام عاشوراء وتاسوعاء",
            subtitleAr = "9 و 10 محرم • يكفر السنة الماضية",
            dateDescAr = "9 و 10 محرم",
            badgeAr = "سنة نبوية",
            time = "04:30",
            soundId = "raw_adhan_nasser_qatami",
            soundName = "أذان - ناصر القطامي",
            isEnabled = true
        ),
        SpecialOccasionAlarm(
            id = "occ_mon_thu",
            titleAr = "صيام الإثنين والخميس",
            subtitleAr = "تعرض الأعمال على الله تعالى يومي الإثنين والخميس",
            dateDescAr = "أسبوعياً كل إثنين وخميس",
            badgeAr = "أسبوعياً",
            time = "21:00",
            soundId = "raw_salawat_muhammad",
            soundName = "صلِّ على محمد ﷺ",
            isEnabled = false
        ),
        SpecialOccasionAlarm(
            id = "occ_shawwal_six",
            titleAr = "صيام الست من شوال",
            subtitleAr = "من صام رمضان ثم أتبعه ستاً من شوال كان كصيام الدهر",
            dateDescAr = "شهر شوال",
            badgeAr = "أجر الدهر",
            time = "04:30",
            soundId = "raw_adhan_fajr_khashi",
            soundName = "أذان فجر خاشع",
            isEnabled = false
        )
    )

    fun getDefaultFastingAlarms(): List<FastingAlarmPref> = listOf(
        // الصيام / السحور
        FastingAlarmPref("sf_1", "الأيام البيض", "العشاء", 60, setOf("جميع الأشهر"), setOf(13, 14, 15), true, 0.85f, "raw_adhan_fajr_afasy", "أذان الفجر - مشاري العفاسي", 0xFF38BDF8L, "suhur_fasting"),
        FastingAlarmPref("sf_2", "عرفة والمواسم", "الفجر", 60, setOf("ذو الحجة"), setOf(9), true, 0.9f, "raw_talbiyah_hajj", "تلبية الحج (لبيك اللهم لبيك)", 0xFF38BDF8L, "suhur_fasting"),
        FastingAlarmPref("sf_3", "عاشوراء وتاسوعاء", "الفجر", 60, setOf("محرم"), setOf(9, 10), false, 0.8f, "raw_adhan_fajr_khashi", "أذان فجر خاشع", 0xFF38BDF8L, "suhur_fasting"),
        FastingAlarmPref("sf_4", "الست من شوال", "الفجر", 45, setOf("شوال"), setOf(2, 3, 4, 5, 6, 7), false, 0.8f, "raw_salawat_muhammad", "صلِّ على محمد ﷺ", 0xFF38BDF8L, "suhur_fasting"),
        FastingAlarmPref("sf_5", "سحور الأيام البيض", "الفجر", 60, setOf("جميع الأشهر"), setOf(13, 14, 15), true, 0.85f, "raw_adhan_fajr_mansour_zahrani", "أذان الفجر - منصور الزهراني", 0xFF10B981L, "suhur_fasting"),
        FastingAlarmPref("sf_6", "سحور ليلة عرفة", "الفجر", 60, setOf("ذو الحجة"), setOf(9), true, 0.9f, "raw_talbiyah_hajj", "تلبية الحج (لبيك اللهم لبيك)", 0xFF10B981L, "suhur_fasting"),
        // الصيام
        FastingAlarmPref("f_1", "صيام الإثنين والخميس", "الفجر", 0, setOf("جميع الأشهر"), setOf(2, 5), true, 0.85f, "raw_salawat_muhammad", "صلِّ على محمد ﷺ", 0xFF38BDF8L, "fasting"),
        FastingAlarmPref("f_2", "صيام 13 و 14 و 15 هجري", "الفجر", 0, setOf("جميع الأشهر"), setOf(13, 14, 15), true, 0.85f, "raw_adhan_fajr_afasy", "أذان الفجر - مشاري العفاسي", 0xFF10B981L, "fasting"),
        FastingAlarmPref("f_3", "صيام يوم عرفة", "الفجر", 0, setOf("ذو الحجة"), setOf(9), true, 0.9f, "raw_talbiyah_hajj", "تلبية الحج (لبيك اللهم لبيك)", 0xFF10B981L, "fasting"),
        FastingAlarmPref("f_4", "صيام عاشوراء وتاسوعاء", "الفجر", 0, setOf("محرم"), setOf(9, 10), true, 0.85f, "raw_adhan_nasser_qatami", "أذان - ناصر القطامي", 0xFF10B981L, "fasting"),
        // السحور
        FastingAlarmPref("s_1", "سحور الفجر (قبل 60 دقيقة)", "الفجر", 60, setOf("جميع الأشهر"), setOf(13, 14, 15), true, 0.85f, "raw_adhan_fajr_afasy", "أذان الفجر - مشاري العفاسي", 0xFF38BDF8L, "suhur"),
        FastingAlarmPref("s_2", "سحور رمضان (قبل 45 دقيقة)", "الفجر", 45, setOf("رمضان"), (1..30).toSet(), true, 0.9f, "raw_adhan_fajr_mansour_zahrani", "أذان الفجر - منصور الزهراني", 0xFF10B981L, "suhur"),
        FastingAlarmPref("s_3", "سحور قبل الإمساك (30 دقيقة)", "الفجر", 30, setOf("رمضان"), (1..30).toSet(), false, 0.85f, "raw_adhan_fajr_khashi", "أذان فجر خاشع", 0xFF38BDF8L, "suhur")
    )
}

class AlertsPreferencesStore(private val prefs: SharedPreferences) {

    private val _fastingAlarms = MutableStateFlow(loadFastingAlarms())
    val fastingAlarms: StateFlow<List<FastingAlarmPref>> = _fastingAlarms.asStateFlow()

    private val _specialOccasions = MutableStateFlow(loadSpecialOccasions())
    val specialOccasions: StateFlow<List<SpecialOccasionAlarm>> = _specialOccasions.asStateFlow()

    // --- Fasting & Suhoor Alarms ---
    private fun loadFastingAlarms(): List<FastingAlarmPref> {
        val raw = prefs.getString("alerts_fasting_suhoor_v1", null)
            ?: return AlertSoundsCatalog.getDefaultFastingAlarms()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<FastingAlarmPref>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val monthsArr = obj.optJSONArray("selectedMonths")
                val months = mutableSetOf<String>()
                if (monthsArr != null) {
                    for (m in 0 until monthsArr.length()) months.add(monthsArr.getString(m))
                }
                val daysArr = obj.optJSONArray("selectedDays")
                val days = mutableSetOf<Int>()
                if (daysArr != null) {
                    for (d in 0 until daysArr.length()) days.add(daysArr.getInt(d))
                }
                val normalizedId = AlertSoundsCatalog.normalizeSoundId(
                    obj.optString("soundId", "raw_adhan_fajr_afasy"),
                    "raw_adhan_fajr_afasy"
                )
                list.add(
                    FastingAlarmPref(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        prayerRef = obj.optString("prayerRef", "الفجر"),
                        minutesBefore = obj.optInt("minutesBefore", 60),
                        selectedMonths = months.ifEmpty { setOf("جميع الأشهر") },
                        selectedDays = days.ifEmpty { setOf(13, 14, 15) },
                        isEnabled = obj.optBoolean("isEnabled", true),
                        volume = obj.optDouble("volume", 0.85).toFloat(),
                        soundId = normalizedId,
                        soundName = AlertSoundsCatalog.resolveSoundName(normalizedId),
                        colorHex = obj.optLong("colorHex", 0xFF10B981L),
                        category = obj.optString("category", "suhur_fasting")
                    )
                )
            }
            if (list.isEmpty()) AlertSoundsCatalog.getDefaultFastingAlarms() else list
        } catch (_: Exception) {
            AlertSoundsCatalog.getDefaultFastingAlarms()
        }
    }

    private fun saveFastingAlarms(list: List<FastingAlarmPref>) {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(JSONObject().apply {
                put("id", item.id)
                put("title", item.title)
                put("prayerRef", item.prayerRef)
                put("minutesBefore", item.minutesBefore)
                put("selectedMonths", JSONArray(item.selectedMonths.toList()))
                put("selectedDays", JSONArray(item.selectedDays.toList()))
                put("isEnabled", item.isEnabled)
                put("volume", item.volume.toDouble())
                put("soundId", item.soundId)
                put("soundName", item.soundName)
                put("colorHex", item.colorHex)
                put("category", item.category)
            })
        }
        prefs.edit().putString("alerts_fasting_suhoor_v1", arr.toString()).apply()
        _fastingAlarms.value = list
    }

    fun upsertFastingAlarm(alarm: FastingAlarmPref) {
        val current = _fastingAlarms.value.toMutableList()
        val idx = current.indexOfFirst { it.id == alarm.id }
        val normalizedSound = AlertSoundsCatalog.normalizeSoundId(alarm.soundId, "raw_adhan_fajr_afasy")
        val normalized = alarm.copy(
            id = alarm.id.ifBlank { "fast_${UUID.randomUUID().toString().take(8)}" },
            title = alarm.title.trim().ifBlank { "منبه مخصص" },
            soundId = normalizedSound,
            soundName = if (alarm.soundId.startsWith("custom_snd_") && alarm.soundName.isNotBlank()) {
                alarm.soundName
            } else {
                AlertSoundsCatalog.resolveSoundName(normalizedSound)
            }
        )
        if (idx >= 0) current[idx] = normalized else current.add(0, normalized)
        saveFastingAlarms(current)
    }

    fun deleteFastingAlarm(id: String) {
        saveFastingAlarms(_fastingAlarms.value.filterNot { it.id == id })
    }

    fun resetFastingAlarms() {
        saveFastingAlarms(AlertSoundsCatalog.getDefaultFastingAlarms())
    }

    // --- Special Occasions & Voluntary Fasting ---
    private fun loadSpecialOccasions(): List<SpecialOccasionAlarm> {
        val raw = prefs.getString("alerts_special_occasions_v1", null)
            ?: return AlertSoundsCatalog.getDefaultSpecialOccasions()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<SpecialOccasionAlarm>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val normalizedId = AlertSoundsCatalog.normalizeSoundId(
                    obj.optString("soundId", "raw_adhan_complete"),
                    "raw_adhan_complete"
                )
                val rawDateMillis = if (obj.has("dateMillis") && !obj.isNull("dateMillis")) {
                    obj.optLong("dateMillis", 0L).takeIf { it > 0L }
                } else {
                    null
                }
                list.add(
                    SpecialOccasionAlarm(
                        id = obj.getString("id"),
                        titleAr = obj.getString("titleAr"),
                        subtitleAr = obj.optString("subtitleAr", ""),
                        dateDescAr = obj.optString("dateDescAr", ""),
                        badgeAr = obj.optString("badgeAr", "مناسبة"),
                        time = obj.optString("time", "06:00"),
                        soundId = normalizedId,
                        soundName = AlertSoundsCatalog.resolveSoundName(normalizedId),
                        isEnabled = obj.optBoolean("isEnabled", true),
                        dateMillis = rawDateMillis
                    )
                )
            }
            if (list.isEmpty()) AlertSoundsCatalog.getDefaultSpecialOccasions() else list
        } catch (_: Exception) {
            AlertSoundsCatalog.getDefaultSpecialOccasions()
        }
    }

    private fun saveSpecialOccasions(list: List<SpecialOccasionAlarm>) {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(JSONObject().apply {
                put("id", item.id)
                put("titleAr", item.titleAr)
                put("subtitleAr", item.subtitleAr)
                put("dateDescAr", item.dateDescAr)
                put("badgeAr", item.badgeAr)
                put("time", item.time)
                put("soundId", item.soundId)
                put("soundName", item.soundName)
                put("isEnabled", item.isEnabled)
                if (item.dateMillis != null && item.dateMillis > 0L) {
                    put("dateMillis", item.dateMillis)
                }
            })
        }
        prefs.edit().putString("alerts_special_occasions_v1", arr.toString()).apply()
        _specialOccasions.value = list
    }

    fun upsertSpecialOccasion(occasion: SpecialOccasionAlarm) {
        val current = _specialOccasions.value.toMutableList()
        val idx = current.indexOfFirst { it.id == occasion.id }
        val normalized = occasion.copy(
            id = occasion.id.ifBlank { "occ_${UUID.randomUUID().toString().take(8)}" },
            titleAr = occasion.titleAr.trim().ifBlank { "تنبيه مناسبة" }
        )
        if (idx >= 0) current[idx] = normalized else current.add(0, normalized)
        saveSpecialOccasions(current)
    }

    fun deleteSpecialOccasion(id: String) {
        saveSpecialOccasions(_specialOccasions.value.filterNot { it.id == id })
    }

    fun resetSpecialOccasions() {
        saveSpecialOccasions(AlertSoundsCatalog.getDefaultSpecialOccasions())
    }
}
