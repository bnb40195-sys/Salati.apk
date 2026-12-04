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
    val soundId: String = "adhan_reminder_takbeer",
    val soundName: String = "تكبير هادئ للتذكير",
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
    val soundId: String = "adhan_reminder_makkah",
    val soundName: String = "نداء الحرم: حي على الصلاة",
    val isEnabled: Boolean = true
)

object AlertSoundsCatalog {
    val builtInAlertSounds: List<AlertSoundOption> = listOf(
        AlertSoundOption("adhan_reminder_takbeer", "تكبير هادئ للتذكير", "صوت تكبير هادئ ومريح للتنبيه"),
        AlertSoundOption("adhan_reminder_makkah", "نداء الحرم: حي على الصلاة", "نغمة روحانية مستوحاة من الحرم المكي"),
        AlertSoundOption("adhan_reminder_voice", "تذكير صوتي بالصلاة والفلاح", "نداء صوتي واضح: حي على الصلاة"),
        AlertSoundOption("adhan_reminder_ayah", "تلاوة آية مواقيت الصلاة", "إن الصلاة كانت على المؤمنين كتاباً موقوتاً"),
        AlertSoundOption("adhan_reminder_soft", "رنين تنبيهي لطيف", "نغمة هادئة خفيفة للتنبيه"),
        AlertSoundOption("tts_calm", "صوت هادئ خاشع", "تذكير صوتي هادئ وموزون"),
        AlertSoundOption("tts_reverent", "صوت وقور مبجل", "نبرة خاشعة لتنبيهات الذكر والدعاء"),
        AlertSoundOption("voice_haram_makkah", "نداء مكة المبارك", "صوت ندي بطابع الحرم المكي"),
        AlertSoundOption("voice_madinah_nabawi", "نداء المدينة المنورة", "صوت روحاني بطابع المسجد النبوي"),
        AlertSoundOption("chime_gentle", "رنين أثيري هادئ", "نغمة هادئة مريحة للقلب"),
        AlertSoundOption("chime_madinah", "نغمة المدينة الهادئة", "رنين موسيقي لطيف بدون كلام")
    )

    fun resolveSoundName(soundId: String, adhanAudios: List<AdhanAudioModel> = emptyList()): String {
        builtInAlertSounds.find { it.id == soundId }?.let { return it.titleAr }
        adhanAudios.find { it.id == soundId }?.let { return it.nameAr }
        return "تنبيه صوتي مخصص"
    }

    fun getDefaultSpecialOccasions(): List<SpecialOccasionAlarm> = listOf(
        SpecialOccasionAlarm(
            id = "occ_white_days",
            titleAr = "صيام الأيام البيض (13 و 14 و 15)",
            subtitleAr = "من كل شهر هجري • وصية النبي ﷺ لأبي هريرة",
            dateDescAr = "13، 14، 15 من كل شهر هجري",
            badgeAr = "شهرياً",
            time = "20:00",
            soundId = "adhan_reminder_takbeer",
            soundName = "تكبير هادئ للتذكير",
            isEnabled = true
        ),
        SpecialOccasionAlarm(
            id = "occ_eid_fitr",
            titleAr = "عيد الفطر المبارك",
            subtitleAr = "1 شوال • تذكير صلاة العيد مع تكبيرات العيد",
            dateDescAr = "1 شوال من كل عام",
            badgeAr = "سنوياً",
            time = "06:00",
            soundId = "adhan_reminder_makkah",
            soundName = "نداء الحرم: حي على الصلاة",
            isEnabled = true
        ),
        SpecialOccasionAlarm(
            id = "occ_eid_adha",
            titleAr = "عيد الأضحى المبارك",
            subtitleAr = "10 ذو الحجة • تكبيرات العيد وصلاة العيد والأضحية",
            dateDescAr = "10 ذو الحجة من كل عام",
            badgeAr = "سنوياً",
            time = "06:00",
            soundId = "adhan_reminder_makkah",
            soundName = "نداء الحرم: حي على الصلاة",
            isEnabled = true
        ),
        SpecialOccasionAlarm(
            id = "occ_arafah",
            titleAr = "صيام يوم عرفة العظيم",
            subtitleAr = "9 ذو الحجة • يكفر السنة الماضية والباقية",
            dateDescAr = "9 ذو الحجة",
            badgeAr = "فضل عظيم",
            time = "04:00",
            soundId = "adhan_reminder_ayah",
            soundName = "تلاوة آية مواقيت الصلاة",
            isEnabled = true
        ),
        SpecialOccasionAlarm(
            id = "occ_ashura",
            titleAr = "صيام عاشوراء وتاسوعاء",
            subtitleAr = "9 و 10 محرم • يكفر السنة الماضية",
            dateDescAr = "9 و 10 محرم",
            badgeAr = "سنة نبوية",
            time = "04:30",
            soundId = "adhan_reminder_voice",
            soundName = "تذكير صوتي بالصلاة والفلاح",
            isEnabled = true
        ),
        SpecialOccasionAlarm(
            id = "occ_mon_thu",
            titleAr = "صيام الإثنين والخميس",
            subtitleAr = "تعرض الأعمال على الله تعالى يومي الإثنين والخميس",
            dateDescAr = "أسبوعياً كل إثنين وخميس",
            badgeAr = "أسبوعياً",
            time = "21:00",
            soundId = "adhan_reminder_soft",
            soundName = "رنين تنبيهي لطيف",
            isEnabled = false
        ),
        SpecialOccasionAlarm(
            id = "occ_shawwal_six",
            titleAr = "صيام الست من شوال",
            subtitleAr = "من صام رمضان ثم أتبعه ستاً من شوال كان كصيام الدهر",
            dateDescAr = "شهر شوال",
            badgeAr = "أجر الدهر",
            time = "04:30",
            soundId = "chime_gentle",
            soundName = "رنين أثيري هادئ",
            isEnabled = false
        )
    )

    fun getDefaultFastingAlarms(): List<FastingAlarmPref> = listOf(
        // الصيام / السحور
        FastingAlarmPref("sf_1", "الأيام البيض", "العشاء", 60, setOf("جميع الأشهر"), setOf(13, 14, 15), true, 0.85f, "adhan_reminder_takbeer", "تكبير هادئ للتذكير", 0xFF38BDF8L, "suhur_fasting"),
        FastingAlarmPref("sf_2", "عرفة والمواسم", "الفجر", 60, setOf("ذو الحجة"), setOf(9), true, 0.9f, "adhan_reminder_makkah", "نداء الحرم: حي على الصلاة", 0xFF38BDF8L, "suhur_fasting"),
        FastingAlarmPref("sf_3", "عاشوراء وتاسوعاء", "الفجر", 60, setOf("محرم"), setOf(9, 10), false, 0.8f, "adhan_reminder_soft", "رنين تنبيهي لطيف", 0xFF38BDF8L, "suhur_fasting"),
        FastingAlarmPref("sf_4", "الست من شوال", "الفجر", 45, setOf("شوال"), setOf(2, 3, 4, 5, 6, 7), false, 0.8f, "chime_gentle", "رنين أثيري هادئ", 0xFF38BDF8L, "suhur_fasting"),
        FastingAlarmPref("sf_5", "سحور الأيام البيض", "الفجر", 60, setOf("جميع الأشهر"), setOf(13, 14, 15), true, 0.85f, "adhan_reminder_voice", "تذكير صوتي بالصلاة والفلاح", 0xFF10B981L, "suhur_fasting"),
        FastingAlarmPref("sf_6", "سحور ليلة عرفة", "الفجر", 60, setOf("ذو الحجة"), setOf(9), true, 0.9f, "adhan_reminder_makkah", "نداء الحرم: حي على الصلاة", 0xFF10B981L, "suhur_fasting"),
        // الصيام
        FastingAlarmPref("f_1", "صيام الإثنين والخميس", "الفجر", 0, setOf("جميع الأشهر"), setOf(2, 5), true, 0.85f, "adhan_reminder_soft", "رنين تنبيهي لطيف", 0xFF38BDF8L, "fasting"),
        FastingAlarmPref("f_2", "صيام 13 و 14 و 15 هجري", "الفجر", 0, setOf("جميع الأشهر"), setOf(13, 14, 15), true, 0.85f, "adhan_reminder_takbeer", "تكبير هادئ للتذكير", 0xFF10B981L, "fasting"),
        FastingAlarmPref("f_3", "صيام يوم عرفة", "الفجر", 0, setOf("ذو الحجة"), setOf(9), true, 0.9f, "adhan_reminder_ayah", "تلاوة آية مواقيت الصلاة", 0xFF10B981L, "fasting"),
        FastingAlarmPref("f_4", "صيام عاشوراء وتاسوعاء", "الفجر", 0, setOf("محرم"), setOf(9, 10), true, 0.85f, "adhan_reminder_takbeer", "تكبير هادئ للتذكير", 0xFF10B981L, "fasting"),
        // السحور
        FastingAlarmPref("s_1", "سحور الفجر (قبل 60 دقيقة)", "الفجر", 60, setOf("جميع الأشهر"), setOf(13, 14, 15), true, 0.85f, "adhan_reminder_makkah", "نداء الحرم: حي على الصلاة", 0xFF38BDF8L, "suhur"),
        FastingAlarmPref("s_2", "سحور رمضان (قبل 45 دقيقة)", "الفجر", 45, setOf("رمضان"), (1..30).toSet(), true, 0.9f, "adhan_reminder_voice", "تذكير صوتي بالصلاة والفلاح", 0xFF10B981L, "suhur"),
        FastingAlarmPref("s_3", "سحور قبل الإمساك (30 دقيقة)", "الفجر", 30, setOf("رمضان"), (1..30).toSet(), false, 0.85f, "adhan_reminder_soft", "رنين تنبيهي لطيف", 0xFF38BDF8L, "suhur")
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
                        soundId = obj.optString("soundId", "adhan_reminder_takbeer"),
                        soundName = obj.optString("soundName", "تكبير هادئ للتذكير"),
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
        val normalized = alarm.copy(
            id = alarm.id.ifBlank { "fast_${UUID.randomUUID().toString().take(8)}" },
            title = alarm.title.trim().ifBlank { "منبه مخصص" }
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
                list.add(
                    SpecialOccasionAlarm(
                        id = obj.getString("id"),
                        titleAr = obj.getString("titleAr"),
                        subtitleAr = obj.optString("subtitleAr", ""),
                        dateDescAr = obj.optString("dateDescAr", ""),
                        badgeAr = obj.optString("badgeAr", "مناسبة"),
                        time = obj.optString("time", "06:00"),
                        soundId = obj.optString("soundId", "adhan_reminder_makkah"),
                        soundName = obj.optString("soundName", "نداء الحرم: حي على الصلاة"),
                        isEnabled = obj.optBoolean("isEnabled", true)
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
