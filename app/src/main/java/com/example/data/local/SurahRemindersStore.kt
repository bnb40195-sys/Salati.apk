package com.example.data.local

import android.content.SharedPreferences
import com.example.data.services.DigitFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.UUID

data class SurahReminder(
    val id: String,
    val surahNumber: Int,
    val surahNameAr: String,
    val titleAr: String,
    val noteAr: String = "",
    /**
     * Calendar.SUNDAY (1) .. Calendar.SATURDAY (7).
     * Empty set or all 7 days means every day (يومياً).
     */
    val repeatDays: Set<Int> = setOf(Calendar.FRIDAY),
    val time: String = "10:00",
    val soundId: String = AlertSoundsCatalog.SILENT_SOUND_ID,
    val soundName: String = AlertSoundsCatalog.SILENT_SOUND_NAME,
    val isEnabled: Boolean = true,
    val dateMillis: Long? = null,
    val dateLabelAr: String = ""
) {
    fun isDaily(): Boolean = repeatDays.isEmpty() || repeatDays.size >= 7

    fun isDueOn(dayOfWeek: Int): Boolean = isDaily() || dayOfWeek in repeatDays

    fun isDueOnDate(year: Int, month: Int, dayOfMonth: Int, dayOfWeek: Int): Boolean {
        val picked = dateMillis
        if (picked != null && picked > 0L) {
            val pickedCal = Calendar.getInstance().apply { timeInMillis = picked }
            return pickedCal.get(Calendar.YEAR) == year &&
                pickedCal.get(Calendar.MONTH) == month &&
                pickedCal.get(Calendar.DAY_OF_MONTH) == dayOfMonth
        }
        return isDueOn(dayOfWeek)
    }

    fun formatRepeatDaysAr(): String {
        if (isDaily()) return "يومياً"
        if (repeatDays == setOf(Calendar.FRIDAY)) return "كل يوم جمعة"
        val ordered = listOf(
            Calendar.SATURDAY to "السبت",
            Calendar.SUNDAY to "الأحد",
            Calendar.MONDAY to "الإثنين",
            Calendar.TUESDAY to "الثلاثاء",
            Calendar.WEDNESDAY to "الأربعاء",
            Calendar.THURSDAY to "الخميس",
            Calendar.FRIDAY to "الجمعة"
        )
        return ordered.filter { it.first in repeatDays }.joinToString("، ") { it.second }.ifBlank { "يومياً" }
    }

    fun formatScheduleLabelAr(): String {
        if (dateMillis != null && dateMillis > 0L && dateLabelAr.isNotBlank()) {
            return dateLabelAr
        }
        return formatRepeatDaysAr()
    }

    fun nextTriggerMillis(nowMillis: Long = System.currentTimeMillis()): Long? {
        val western = DigitFormatter.format(time, "western")
        val parts = western.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: return null
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: return null
        if (hour !in 0..23 || minute !in 0..59) return null

        val picked = dateMillis
        if (picked != null && picked > 0L) {
            val pickedCal = Calendar.getInstance().apply {
                timeInMillis = picked
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (pickedCal.timeInMillis > nowMillis + 5_000L) {
                return pickedCal.timeInMillis
            }
        }

        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        for (dayOffset in 0..7) {
            if (cal.timeInMillis > nowMillis + 5_000L && isDueOn(cal.get(Calendar.DAY_OF_WEEK))) {
                return cal.timeInMillis
            }
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return null
    }
}

object SurahRemindersDefaults {
    val weekDaysOrdered: List<Pair<Int, String>> = listOf(
        Calendar.SATURDAY to "السبت",
        Calendar.SUNDAY to "الأحد",
        Calendar.MONDAY to "الإثنين",
        Calendar.TUESDAY to "الثلاثاء",
        Calendar.WEDNESDAY to "الأربعاء",
        Calendar.THURSDAY to "الخميس",
        Calendar.FRIDAY to "الجمعة"
    )

    fun getDefaults(): List<SurahReminder> = listOf(
        SurahReminder(
            id = "surah_kahf_friday",
            surahNumber = 18,
            surahNameAr = "الكهف",
            titleAr = "قراءة سورة الكهف",
            noteAr = "نورٌ لك ما بين الجمعتين • الصلاة على النبي ﷺ",
            repeatDays = setOf(Calendar.FRIDAY),
            time = "10:00",
            soundId = AlertSoundsCatalog.SILENT_SOUND_ID,
            soundName = AlertSoundsCatalog.SILENT_SOUND_NAME,
            isEnabled = true
        ),
        SurahReminder(
            id = "surah_mulk_nightly",
            surahNumber = 67,
            surahNameAr = "الملك",
            titleAr = "قراءة سورة الملك قبل النوم",
            noteAr = "المنجية من عذاب القبر • سنة قبل النوم",
            repeatDays = emptySet(),
            time = "22:00",
            soundId = AlertSoundsCatalog.SILENT_SOUND_ID,
            soundName = AlertSoundsCatalog.SILENT_SOUND_NAME,
            isEnabled = true
        ),
        SurahReminder(
            id = "surah_sajdah_night",
            surahNumber = 32,
            surahNameAr = "السجدة",
            titleAr = "قراءة سورة السجدة",
            noteAr = "كان النبي ﷺ لا ينام حتى يقرأ الم تنزيل وتبارك",
            repeatDays = emptySet(),
            time = "21:30",
            soundId = AlertSoundsCatalog.SILENT_SOUND_ID,
            soundName = AlertSoundsCatalog.SILENT_SOUND_NAME,
            isEnabled = false
        ),
        SurahReminder(
            id = "surah_waqiah_evening",
            surahNumber = 56,
            surahNameAr = "الواقعة",
            titleAr = "قراءة سورة الواقعة",
            noteAr = "ورد المساء لتلاوة سورة الواقعة",
            repeatDays = emptySet(),
            time = "20:30",
            soundId = AlertSoundsCatalog.SILENT_SOUND_ID,
            soundName = AlertSoundsCatalog.SILENT_SOUND_NAME,
            isEnabled = false
        ),
        SurahReminder(
            id = "surah_yasin_morning",
            surahNumber = 36,
            surahNameAr = "يس",
            titleAr = "قراءة سورة يس",
            noteAr = "تلاوة صباحية مباركة",
            repeatDays = emptySet(),
            time = "07:00",
            soundId = AlertSoundsCatalog.SILENT_SOUND_ID,
            soundName = AlertSoundsCatalog.SILENT_SOUND_NAME,
            isEnabled = false
        )
    )
}

class SurahRemindersStore(private val prefs: SharedPreferences) {

    private val _surahReminders = MutableStateFlow(loadReminders())
    val surahReminders: StateFlow<List<SurahReminder>> = _surahReminders.asStateFlow()

    private fun loadReminders(): List<SurahReminder> {
        val raw = prefs.getString(KEY_SURAH_REMINDERS, null) ?: return SurahRemindersDefaults.getDefaults()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<SurahReminder>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val daysArr = obj.optJSONArray("repeatDays")
                val days = mutableSetOf<Int>()
                if (daysArr != null) {
                    for (d in 0 until daysArr.length()) {
                        val dayVal = daysArr.optInt(d, -1)
                        if (dayVal in Calendar.SUNDAY..Calendar.SATURDAY) days.add(dayVal)
                    }
                }
                val normalizedSound = AlertSoundsCatalog.normalizeSoundId(
                    obj.optString("soundId", AlertSoundsCatalog.SILENT_SOUND_ID),
                    AlertSoundsCatalog.SILENT_SOUND_ID
                )
                val surahNum = obj.optInt("surahNumber", 18).coerceIn(1, 114)
                val surahName = obj.optString("surahNameAr", "").ifBlank {
                    IslamicDataset.surahs.find { it.number == surahNum }?.nameAr ?: "الكهف"
                }
                val rawSoundName = obj.optString("soundName", "")
                val resolvedName = if (normalizedSound.startsWith("custom_snd_") && rawSoundName.isNotBlank()) {
                    rawSoundName
                } else {
                    AlertSoundsCatalog.resolveSoundName(normalizedSound)
                }
                val rawDateMillis = if (obj.has("dateMillis") && !obj.isNull("dateMillis")) {
                    obj.optLong("dateMillis", 0L).takeIf { it > 0L }
                } else {
                    null
                }
                list.add(
                    SurahReminder(
                        id = obj.optString("id", "surah_${UUID.randomUUID().toString().take(8)}"),
                        surahNumber = surahNum,
                        surahNameAr = surahName,
                        titleAr = obj.optString("titleAr", "قراءة سورة $surahName"),
                        noteAr = obj.optString("noteAr", ""),
                        repeatDays = days,
                        time = DigitFormatter.format(obj.optString("time", "10:00"), "western"),
                        soundId = normalizedSound,
                        soundName = resolvedName,
                        isEnabled = obj.optBoolean("isEnabled", true),
                        dateMillis = rawDateMillis,
                        dateLabelAr = obj.optString("dateLabelAr", "")
                    )
                )
            }
            if (list.isEmpty()) SurahRemindersDefaults.getDefaults() else list
        } catch (_: Exception) {
            SurahRemindersDefaults.getDefaults()
        }
    }

    private fun saveReminders(list: List<SurahReminder>) {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("surahNumber", item.surahNumber.coerceIn(1, 114))
                    put("surahNameAr", item.surahNameAr)
                    put("titleAr", item.titleAr)
                    put("noteAr", item.noteAr)
                    put("repeatDays", JSONArray(item.repeatDays.sorted()))
                    put("time", DigitFormatter.format(item.time, "western"))
                    put("soundId", item.soundId)
                    put("soundName", item.soundName)
                    put("isEnabled", item.isEnabled)
                    if (item.dateMillis != null && item.dateMillis > 0L) {
                        put("dateMillis", item.dateMillis)
                    }
                    if (item.dateLabelAr.isNotBlank()) {
                        put("dateLabelAr", item.dateLabelAr)
                    }
                }
            )
        }
        prefs.edit().putString(KEY_SURAH_REMINDERS, arr.toString()).apply()
        _surahReminders.value = list
    }

    fun upsertReminder(reminder: SurahReminder) {
        val current = _surahReminders.value.toMutableList()
        val normalizedSound = AlertSoundsCatalog.normalizeSoundId(
            reminder.soundId,
            AlertSoundsCatalog.SILENT_SOUND_ID
        )
        val surahNum = reminder.surahNumber.coerceIn(1, 114)
        val surahName = reminder.surahNameAr.trim().ifBlank {
            IslamicDataset.surahs.find { it.number == surahNum }?.nameAr ?: "الكهف"
        }
        val normalized = reminder.copy(
            id = reminder.id.ifBlank { "surah_${UUID.randomUUID().toString().take(8)}" },
            surahNumber = surahNum,
            surahNameAr = surahName,
            titleAr = reminder.titleAr.trim().ifBlank { "قراءة سورة $surahName" },
            noteAr = reminder.noteAr.trim(),
            time = DigitFormatter.format(reminder.time.trim().ifBlank { "10:00" }, "western"),
            soundId = normalizedSound,
            soundName = if (normalizedSound.startsWith("custom_snd_") && reminder.soundName.isNotBlank()) {
                reminder.soundName
            } else {
                AlertSoundsCatalog.resolveSoundName(normalizedSound)
            },
            dateMillis = reminder.dateMillis?.takeIf { it > 0L },
            dateLabelAr = if (reminder.dateMillis != null && reminder.dateMillis > 0L) reminder.dateLabelAr.trim() else ""
        )
        val idx = current.indexOfFirst { it.id == normalized.id }
        if (idx >= 0) current[idx] = normalized else current.add(0, normalized)
        saveReminders(current)
    }

    fun toggleReminder(id: String, enabled: Boolean) {
        saveReminders(_surahReminders.value.map { if (it.id == id) it.copy(isEnabled = enabled) else it })
    }

    fun deleteReminder(id: String) {
        saveReminders(_surahReminders.value.filterNot { it.id == id })
    }

    fun resetToDefaults() {
        saveReminders(SurahRemindersDefaults.getDefaults())
    }

    companion object {
        const val KEY_SURAH_REMINDERS = "surah_reminders_v1"
    }
}
