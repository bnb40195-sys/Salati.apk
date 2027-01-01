package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.data.models.CityLocation
import com.example.data.models.PrayerType
import com.example.data.services.CalculationMethod
import com.example.data.services.JuristicMethod
import com.example.data.services.PrayerTimeCalculator
import com.example.ui.theme.AppColorPalette
import com.example.ui.theme.PresetAppPalettes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class EditableAppTexts(
    val appNameTitle: String = "ديني",
    val homeNextPrayerLabel: String = "الصلاة القادمة",
    val homePrayersTitle: String = "مواقيت اليوم",
    val homeGreetingText: String = "ألا بذكر الله تطمئن القلوب",
    val qiblaTitleText: String = "اتجاه القبلة المشرفة",
    val adhanHeaderTitle: String = "الأذان والتنبيهات"
)

data class WidgetCustomConfig(
    val theme: String = "charcoal_teal",
    val bgColorHex: Long = 0xFF0E1311,
    val bgAlphaPercent: Int = 95,
    val cardCornerDp: Int = 20,
    val accentHex: Long = 0xFF14B8A6,
    val textPrimaryHex: Long = 0xFFFFFFFF,
    val textSecondaryHex: Long = 0xFFD1D5DB,
    val fontScale: Float = 1.0f,
    val showCountdown: Boolean = true,
    val showNextPrayer: Boolean = true,
    val showClock: Boolean = true,
    val showHijriDate: Boolean = true,
    val showGregorianDate: StringBooleanCompat = true,
    val showLocation: Boolean = true,
    val showTemperature: Boolean = true,
    val showPrayersRow: Boolean = true,
    val showFajr: Boolean = true,
    val showSunrise: Boolean = true,
    val showDhuhr: Boolean = true,
    val showAsr: Boolean = true,
    val showMaghrib: Boolean = true,
    val showIsha: Boolean = true,
    val showDhikr: Boolean = true,
    val customCityLabel: String = "",
    val dhikrText: String = "سبحان الله العظيم",
    val clockFormatOverride: String = "auto",
    val customExtraItems: List<String> = emptyList()
)

typealias StringBooleanCompat = Boolean

class AppPreferences(private val context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("deeni_prefs", Context.MODE_PRIVATE)

    // Time Format Preference: 12h or 24h
    private val _timeFormat = MutableStateFlow(prefs.getString("time_format", "12h") ?: "12h")
    val timeFormat: StateFlow<String> = _timeFormat.asStateFlow()

    private val _selectedCity = MutableStateFlow(loadCity())
    val selectedCity: StateFlow<CityLocation> = _selectedCity.asStateFlow()

    private val _autoRegionCalcMethod = MutableStateFlow(prefs.getBoolean("auto_region_calc_method", true))
    val autoRegionCalcMethod: StateFlow<Boolean> = _autoRegionCalcMethod.asStateFlow()

    private val _calculationMethod = MutableStateFlow(loadCalculationMethod())
    val calculationMethod: StateFlow<CalculationMethod> = _calculationMethod.asStateFlow()

    private val _juristicMethod = MutableStateFlow(loadJuristicMethod())
    val juristicMethod: StateFlow<JuristicMethod> = _juristicMethod.asStateFlow()

    private val _prayerOffsets = MutableStateFlow(loadOffsets())
    val prayerOffsets: StateFlow<Map<PrayerType, Int>> = _prayerOffsets.asStateFlow()

    private val _selectedMuadhin = MutableStateFlow(
        AlertSoundsCatalog.normalizeSoundId(prefs.getString("selected_muadhin", "raw_adhan_complete"), "raw_adhan_complete")
    )
    val selectedMuadhin: StateFlow<String> = _selectedMuadhin.asStateFlow()

    private val _selectedQariId = MutableStateFlow(
        prefs.getString("selected_qari", "alafasy")
            ?.takeIf {
                it.isNotBlank() &&
                    it != "abdelaziz_suhaim" &&
                    it != "badr_alnufais" &&
                    it != "hamad_durayhim" &&
                    !it.startsWith("narrator_")
            } ?: "alafasy"
    )
    val selectedQariId: StateFlow<String> = _selectedQariId.asStateFlow()

    private val _lastReadSurah = MutableStateFlow(prefs.getInt("last_read_surah", 1))
    val lastReadSurah: StateFlow<Int> = _lastReadSurah.asStateFlow()

    private val _lastReadAyah = MutableStateFlow(prefs.getInt("last_read_ayah", 1))
    val lastReadAyah: StateFlow<Int> = _lastReadAyah.asStateFlow()

    // Quran Reading Bookmark (فاصل القراءة وعلامة التوقف)
    private val _bookmarkSurah = MutableStateFlow(prefs.getInt("quran_bookmark_surah", 1))
    val bookmarkSurah: StateFlow<Int> = _bookmarkSurah.asStateFlow()

    private val _bookmarkAyah = MutableStateFlow(prefs.getInt("quran_bookmark_ayah", 1))
    val bookmarkAyah: StateFlow<Int> = _bookmarkAyah.asStateFlow()

    private val _bookmarkSurahName = MutableStateFlow(prefs.getString("quran_bookmark_surah_name", "الفاتحة") ?: "الفاتحة")
    val bookmarkSurahName: StateFlow<String> = _bookmarkSurahName.asStateFlow()

    private val _bookmarkAyahText = MutableStateFlow(
        prefs.getString("quran_bookmark_ayah_text", "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ") ?: "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
    )
    val bookmarkAyahText: StateFlow<String> = _bookmarkAyahText.asStateFlow()

    private val _hasActiveBookmark = MutableStateFlow(prefs.getBoolean("quran_has_bookmark", true))
    val hasActiveBookmark: StateFlow<Boolean> = _hasActiveBookmark.asStateFlow()

    // Quran Riwayah / Mushaf (روايات ومصاحف القرآن الكريم)
    private val _selectedRiwayahId = MutableStateFlow(prefs.getString("selected_riwayah", "hafs") ?: "hafs")
    val selectedRiwayahId: StateFlow<String> = _selectedRiwayahId.asStateFlow()

    // Quran Translations (ترجمة معاني القرآن الكريم)
    private val _selectedTranslationLang = MutableStateFlow(prefs.getString("selected_translation_lang", "en") ?: "en")
    val selectedTranslationLang: StateFlow<String> = _selectedTranslationLang.asStateFlow()

    private val _isTranslationVisible = MutableStateFlow(prefs.getBoolean("is_translation_visible", true))
    val isTranslationVisible: StateFlow<Boolean> = _isTranslationVisible.asStateFlow()

    // Temperature Calibration & Online Toggle (درجة الحرارة بالإنترنت أو بدون إنترنت)
    private val _temperatureOffsetC = MutableStateFlow(prefs.getInt("temp_offset_c", 0))
    val temperatureOffsetC: StateFlow<Int> = _temperatureOffsetC.asStateFlow()

    private val _weatherOnlineEnabled = MutableStateFlow(prefs.getBoolean("weather_online_enabled", true))
    val weatherOnlineEnabled: StateFlow<Boolean> = _weatherOnlineEnabled.asStateFlow()

    private val _isDarkMode = MutableStateFlow(prefs.getBoolean("dark_mode", true))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _tasbihCount = MutableStateFlow(prefs.getInt("tasbih_count", 0))
    val tasbihCount: StateFlow<Int> = _tasbihCount.asStateFlow()

    private val _tasbihTotal = MutableStateFlow(prefs.getInt("tasbih_total", 0))
    val tasbihTotal: StateFlow<Int> = _tasbihTotal.asStateFlow()

    // Adhan Repetition & Alerts (per screenshots)
    private val _adhanRepeatCount = MutableStateFlow(prefs.getInt("adhan_repeat_count", 1))
    val adhanRepeatCount: StateFlow<Int> = _adhanRepeatCount.asStateFlow()

    private val _preAdhanSoundEnabled = MutableStateFlow(prefs.getBoolean("pre_adhan_sound", true))
    val preAdhanSoundEnabled: StateFlow<Boolean> = _preAdhanSoundEnabled.asStateFlow()

    private val _preAdhanMinutes = MutableStateFlow(prefs.getInt("pre_adhan_minutes", 10))
    val preAdhanMinutes: StateFlow<Int> = _preAdhanMinutes.asStateFlow()
    val prePrayerMinutesBefore: StateFlow<Int> = _preAdhanMinutes.asStateFlow()

    private val _atAdhanSoundEnabled = MutableStateFlow(prefs.getBoolean("at_adhan_sound", true))
    val atAdhanSoundEnabled: StateFlow<Boolean> = _atAdhanSoundEnabled.asStateFlow()

    // Dedicated Adhan Reminder Sound (صوت تذكير الأذان)
    private val _adhanReminderSoundEnabled = MutableStateFlow(prefs.getBoolean("adhan_reminder_sound_enabled", true))
    val adhanReminderSoundEnabled: StateFlow<Boolean> = _adhanReminderSoundEnabled.asStateFlow()

    private val _adhanReminderSoundId = MutableStateFlow(
        AlertSoundsCatalog.normalizeSoundId(prefs.getString("adhan_reminder_sound_id", "raw_adhan_fajr_afasy"), "raw_adhan_fajr_afasy")
    )
    val adhanReminderSoundId: StateFlow<String> = _adhanReminderSoundId.asStateFlow()

    private val _prePrayerBigMessage = MutableStateFlow(prefs.getBoolean("pre_prayer_big_msg", true))
    val prePrayerBigMessage: StateFlow<Boolean> = _prePrayerBigMessage.asStateFlow()

    private val _prePrayerAyahText = MutableStateFlow(
        prefs.getString("pre_prayer_ayah", "إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا ۝ صدق الله العظيم")
            ?: "إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا ۝ صدق الله العظيم"
    )
    val prePrayerAyahText: StateFlow<String> = _prePrayerAyahText.asStateFlow()

    // Friday Adhans
    private val _fridayFirstAdhan = MutableStateFlow(prefs.getBoolean("friday_first_adhan", true))
    val fridayFirstAdhan: StateFlow<Boolean> = _fridayFirstAdhan.asStateFlow()

    private val _fridaySecondAdhan = MutableStateFlow(prefs.getBoolean("friday_second_adhan", true))
    val fridaySecondAdhan: StateFlow<Boolean> = _fridaySecondAdhan.asStateFlow()

    private val _fridayFirstAdhanMinutesBefore = MutableStateFlow(prefs.getInt("friday_first_min_before", 20))
    val fridayFirstAdhanMinutesBefore: StateFlow<Int> = _fridayFirstAdhanMinutesBefore.asStateFlow()

    private val _fridaySoundOnly = MutableStateFlow(prefs.getBoolean("friday_sound_only", true))
    val fridaySoundOnly: StateFlow<Boolean> = _fridaySoundOnly.asStateFlow()

    private val _fridayFirstAdhanSound = MutableStateFlow(
        AlertSoundsCatalog.normalizeSoundId(prefs.getString("friday_first_sound", "raw_adhan_nasser_qatami"), "raw_adhan_nasser_qatami")
    )
    val fridayFirstAdhanSound: StateFlow<String> = _fridayFirstAdhanSound.asStateFlow()

    private val _fridaySecondAdhanSound = MutableStateFlow(
        AlertSoundsCatalog.normalizeSoundId(prefs.getString("friday_second_sound", "raw_adhan_complete"), "raw_adhan_complete")
    )
    val fridaySecondAdhanSound: StateFlow<String> = _fridaySecondAdhanSound.asStateFlow()

    private val _fridayFirstTimeMode = MutableStateFlow(
        when (prefs.getString("friday_first_time_mode", "after_dhuhr")) {
            "exact_time" -> "exact_time"
            else -> "after_dhuhr"
        }
    )
    val fridayFirstTimeMode: StateFlow<String> = _fridayFirstTimeMode.asStateFlow()

    private val _fridayFirstAdhanMinutesAfterDhuhr = MutableStateFlow(prefs.getInt("friday_first_min_after_dhuhr", 0).coerceIn(0, 120))
    val fridayFirstAdhanMinutesAfterDhuhr: StateFlow<Int> = _fridayFirstAdhanMinutesAfterDhuhr.asStateFlow()

    private val _fridayFirstAdhanTime = MutableStateFlow(prefs.getString("friday_first_time", "12:00") ?: "12:00")
    val fridayFirstAdhanTime: StateFlow<String> = _fridayFirstAdhanTime.asStateFlow()

    private val _fridaySecondAdhanMinutes = MutableStateFlow(prefs.getInt("friday_second_min", 0))
    val fridaySecondAdhanMinutes: StateFlow<Int> = _fridaySecondAdhanMinutes.asStateFlow()

    private val _fridaySalawatEnabled = MutableStateFlow(prefs.getBoolean("friday_salawat_enabled", false))
    val fridaySalawatEnabled: StateFlow<Boolean> = _fridaySalawatEnabled.asStateFlow()

    private val _fridaySalawatMode = MutableStateFlow(prefs.getString("friday_salawat_mode", "after_first") ?: "after_first")
    val fridaySalawatMode: StateFlow<String> = _fridaySalawatMode.asStateFlow()

    private val _fridaySalawatMinutesAfterFirst = MutableStateFlow(prefs.getInt("friday_salawat_after_first_min", 5))
    val fridaySalawatMinutesAfterFirst: StateFlow<Int> = _fridaySalawatMinutesAfterFirst.asStateFlow()

    private val _fridaySalawatTime = MutableStateFlow(prefs.getString("friday_salawat_time", "12:10") ?: "12:10")
    val fridaySalawatTime: StateFlow<String> = _fridaySalawatTime.asStateFlow()

    // Dedicated Pre-Adhan Dua for Friday First Adhan ONLY
    private val _fridayPreDuaEnabled = MutableStateFlow(prefs.getBoolean("friday_pre_dua_enabled", true))
    val fridayPreDuaEnabled: StateFlow<Boolean> = _fridayPreDuaEnabled.asStateFlow()

    private val _fridayPreDuaMinutesBefore = MutableStateFlow(prefs.getInt("friday_pre_dua_min_before", 10).coerceIn(1, 60))
    val fridayPreDuaMinutesBefore: StateFlow<Int> = _fridayPreDuaMinutesBefore.asStateFlow()

    private val _fridayPreDuaText = MutableStateFlow(
        prefs.getString("friday_pre_dua_text", DEFAULT_PRE_ADHAN_DUA_TEXT) ?: DEFAULT_PRE_ADHAN_DUA_TEXT
    )
    val fridayPreDuaText: StateFlow<String> = _fridayPreDuaText.asStateFlow()

    private val _fridayPreDuaSoundId = MutableStateFlow(
        AlertSoundsCatalog.normalizeSoundId(prefs.getString("friday_pre_dua_sound", "raw_adhan_fajr_afasy"), "raw_adhan_fajr_afasy")
    )
    val fridayPreDuaSoundId: StateFlow<String> = _fridayPreDuaSoundId.asStateFlow()

    // Dedicated Iqama after Friday Second Adhan
    private val _fridayIqamaEnabled = MutableStateFlow(prefs.getBoolean("friday_iqama_enabled", true))
    val fridayIqamaEnabled: StateFlow<Boolean> = _fridayIqamaEnabled.asStateFlow()

    private val _fridayIqamaMinutesAfter = MutableStateFlow(prefs.getInt("friday_iqama_min_after", 10).coerceIn(1, 60))
    val fridayIqamaMinutesAfter: StateFlow<Int> = _fridayIqamaMinutesAfter.asStateFlow()

    private val _fridayIqamaText = MutableStateFlow(prefs.getString("friday_iqama_text", "") ?: "")
    val fridayIqamaText: StateFlow<String> = _fridayIqamaText.asStateFlow()

    private val _fridayIqamaSoundId = MutableStateFlow(
        AlertSoundsCatalog.normalizeSoundId(prefs.getString("friday_iqama_sound", "raw_adhan_fajr_khashi"), "raw_adhan_fajr_khashi")
    )
    val fridayIqamaSoundId: StateFlow<String> = _fridayIqamaSoundId.asStateFlow()

    // Dedicated Post-Prayer Athkar after Friday Second Adhan
    private val _fridayPostAthkarEnabled = MutableStateFlow(prefs.getBoolean("friday_post_athkar_enabled", true))
    val fridayPostAthkarEnabled: StateFlow<Boolean> = _fridayPostAthkarEnabled.asStateFlow()

    private val _fridayPostAthkarDelayMinutes = MutableStateFlow(prefs.getInt("friday_post_athkar_delay_min", 10).coerceIn(1, 60))
    val fridayPostAthkarDelayMinutes: StateFlow<Int> = _fridayPostAthkarDelayMinutes.asStateFlow()

    private val _fridayPostAthkarText = MutableStateFlow(
        prefs.getString(
            "friday_post_athkar_text",
            "أَسْتَغْفِرُ اللهَ (ثلاثاً) • اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ"
        ) ?: "أَسْتَغْفِرُ اللهَ (ثلاثاً) • اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ"
    )
    val fridayPostAthkarText: StateFlow<String> = _fridayPostAthkarText.asStateFlow()

    private val _fridayPostAthkarSoundEnabled = MutableStateFlow(prefs.getBoolean("friday_post_athkar_sound_enabled", false))
    val fridayPostAthkarSoundEnabled: StateFlow<Boolean> = _fridayPostAthkarSoundEnabled.asStateFlow()

    private val _fridayPostAthkarSoundId = MutableStateFlow(
        AlertSoundsCatalog.normalizeSoundId(
            prefs.getString("friday_post_athkar_sound", "raw_athkar_after_prayer_alafasy"),
            "raw_athkar_after_prayer_alafasy"
        )
    )
    val fridayPostAthkarSoundId: StateFlow<String> = _fridayPostAthkarSoundId.asStateFlow()

    // Per-prayer adhan sounds (Fajr, Dhuhr, Asr, Maghrib, Isha)
    private val _fajrAdhanSound = MutableStateFlow(
        AlertSoundsCatalog.normalizeSoundId(prefs.getString("adhan_sound_fajr", "raw_adhan_fajr_afasy"), "raw_adhan_fajr_afasy")
    )
    val fajrAdhanSound: StateFlow<String> = _fajrAdhanSound.asStateFlow()

    private val _dhuhrAdhanSound = MutableStateFlow(
        AlertSoundsCatalog.normalizeSoundId(prefs.getString("adhan_sound_dhuhr", "raw_adhan_complete"), "raw_adhan_complete")
    )
    val dhuhrAdhanSound: StateFlow<String> = _dhuhrAdhanSound.asStateFlow()

    private val _asrAdhanSound = MutableStateFlow(
        AlertSoundsCatalog.normalizeSoundId(prefs.getString("adhan_sound_asr", "raw_adhan_complete"), "raw_adhan_complete")
    )
    val asrAdhanSound: StateFlow<String> = _asrAdhanSound.asStateFlow()

    private val _maghribAdhanSound = MutableStateFlow(
        AlertSoundsCatalog.normalizeSoundId(prefs.getString("adhan_sound_maghrib", "raw_adhan_complete"), "raw_adhan_complete")
    )
    val maghribAdhanSound: StateFlow<String> = _maghribAdhanSound.asStateFlow()

    private val _ishaAdhanSound = MutableStateFlow(
        AlertSoundsCatalog.normalizeSoundId(prefs.getString("adhan_sound_isha", "raw_adhan_complete"), "raw_adhan_complete")
    )
    val ishaAdhanSound: StateFlow<String> = _ishaAdhanSound.asStateFlow()

    // Custom reminder texts for Salawat, Dua, Morning/Evening & Post-prayer Athkar
    private val _salawatCustomText = MutableStateFlow(prefs.getString("salawat_custom_text", "اللهم صل وسلم على نبينا محمد ﷺ") ?: "اللهم صل وسلم على نبينا محمد ﷺ")
    val salawatCustomText: StateFlow<String> = _salawatCustomText.asStateFlow()

    private val _prePrayerDuaCustomText = MutableStateFlow(prefs.getString("pre_prayer_dua_text", "اللهم إني أسألك الهدى والتقى والعفاف والغنى") ?: "اللهم إني أسألك الهدى والتقى والعفاف والغنى")
    val prePrayerDuaCustomText: StateFlow<String> = _prePrayerDuaCustomText.asStateFlow()

    private val _morningAthkarCustomText = MutableStateFlow(prefs.getString("morning_athkar_text", "أصبحنا وأصبح الملك لله والحمد لله ولا إله إلا الله وحده لا شريك له") ?: "أصبحنا وأصبح الملك لله والحمد لله ولا إله إلا الله وحده لا شريك له")
    val morningAthkarCustomText: StateFlow<String> = _morningAthkarCustomText.asStateFlow()

    private val _eveningAthkarCustomText = MutableStateFlow(prefs.getString("evening_athkar_text", "أمسينا وأمسى الملك لله والحمد لله ولا إله إلا الله وحده لا شريك له") ?: "أمسينا وأمسى الملك لله والحمد لله ولا إله إلا الله وحده لا شريك له")
    val eveningAthkarCustomText: StateFlow<String> = _eveningAthkarCustomText.asStateFlow()

    private val _postPrayerCustomText = MutableStateFlow(prefs.getString("post_prayer_text", "أستغفر الله (3 مرات)، اللهم أنت السلام ومنك السلام، تباركت يا ذا الجلال والإكرام") ?: "أستغفر الله (3 مرات)، اللهم أنت السلام ومنك السلام، تباركت يا ذا الجلال والإكرام")
    val postPrayerCustomText: StateFlow<String> = _postPrayerCustomText.asStateFlow()

    private val _wakeupAthkarCustomText = MutableStateFlow(
        prefs.getString("wakeup_athkar_text", "الحمد لله الذي أحيانا بعد ما أماتنا وإليه النشور")
            ?: "الحمد لله الذي أحيانا بعد ما أماتنا وإليه النشور"
    )
    val wakeupAthkarCustomText: StateFlow<String> = _wakeupAthkarCustomText.asStateFlow()

    private val _sleepAthkarCustomText = MutableStateFlow(
        prefs.getString("sleep_athkar_text", "باسمك ربي وضعت جنبي وبك أرفعه، اللهم قني عذابك يوم تبعث عبادك")
            ?: "باسمك ربي وضعت جنبي وبك أرفعه، اللهم قني عذابك يوم تبعث عبادك"
    )
    val sleepAthkarCustomText: StateFlow<String> = _sleepAthkarCustomText.asStateFlow()

    val alertsStore = AlertsPreferencesStore(prefs)
    val fastingAlarms: StateFlow<List<FastingAlarmPref>> = alertsStore.fastingAlarms
    val specialOccasions: StateFlow<List<SpecialOccasionAlarm>> = alertsStore.specialOccasions
    val surahRemindersStore = SurahRemindersStore(prefs)
    val surahReminders: StateFlow<List<SurahReminder>> = surahRemindersStore.surahReminders

    // Reminders
    private val _postPrayerAthkarEnabled = MutableStateFlow(prefs.getBoolean("post_prayer_athkar", true))
    val postPrayerAthkarEnabled: StateFlow<Boolean> = _postPrayerAthkarEnabled.asStateFlow()

    private val _postPrayerAudioEnabled = MutableStateFlow(prefs.getBoolean("post_prayer_athkar_sound_enabled", true))
    val postPrayerAudioEnabled: StateFlow<Boolean> = _postPrayerAudioEnabled.asStateFlow()

    private val _postPrayerAthkarFullList = MutableStateFlow(prefs.getBoolean("post_prayer_athkar_full", true))
    val postPrayerAthkarFullList: StateFlow<Boolean> = _postPrayerAthkarFullList.asStateFlow()

    private val _iqamaReminderEnabled = MutableStateFlow(prefs.getBoolean("iqama_reminder", true))
    val iqamaReminderEnabled: StateFlow<Boolean> = _iqamaReminderEnabled.asStateFlow()

    private val _iqamaMinutesAfter = MutableStateFlow(prefs.getInt("iqama_minutes_after", 15))
    val iqamaMinutesAfter: StateFlow<Int> = _iqamaMinutesAfter.asStateFlow()

    private val _iqamaSoundType = MutableStateFlow(
        AlertSoundsCatalog.normalizeSoundId(prefs.getString("iqama_sound_type", "raw_adhan_fajr_khashi"), "raw_adhan_fajr_khashi")
    )
    val iqamaSoundType: StateFlow<String> = _iqamaSoundType.asStateFlow()

    private val _suhoorReminderEnabled = MutableStateFlow(prefs.getBoolean("suhoor_reminder", false))
    val suhoorReminderEnabled: StateFlow<Boolean> = _suhoorReminderEnabled.asStateFlow()

    private val _iftarReminderEnabled = MutableStateFlow(prefs.getBoolean("iftar_reminder", false))
    val iftarReminderEnabled: StateFlow<Boolean> = _iftarReminderEnabled.asStateFlow()

    private val _salawatReminderEnabled = MutableStateFlow(prefs.getBoolean("salawat_enabled", true))
    val salawatReminderEnabled: StateFlow<Boolean> = _salawatReminderEnabled.asStateFlow()

    private val _salawatMode = MutableStateFlow("interval")
    val salawatMode: StateFlow<String> = _salawatMode.asStateFlow()

    private val _salawatIntervalMinutes = MutableStateFlow(
        prefs.getInt("salawat_interval", 5).coerceIn(5, 720)
    )
    val salawatIntervalMinutes: StateFlow<Int> = _salawatIntervalMinutes.asStateFlow()

    private val _salawatTime = MutableStateFlow(prefs.getString("salawat_time", "12:00") ?: "12:00")
    val salawatTime: StateFlow<String> = _salawatTime.asStateFlow()

    private val _salawatSoundType = MutableStateFlow(
        AlertSoundsCatalog.normalizeSoundId(prefs.getString("salawat_sound_type", "raw_salawat_muhammad"), "raw_salawat_muhammad")
    )
    val salawatSoundType: StateFlow<String> = _salawatSoundType.asStateFlow()

    private val _prePrayerSoundType = MutableStateFlow(
        AlertSoundsCatalog.normalizeSoundId(prefs.getString("pre_prayer_sound_type", "raw_adhan_fajr_afasy"), "raw_adhan_fajr_afasy")
    )
    val prePrayerSoundType: StateFlow<String> = _prePrayerSoundType.asStateFlow()

    val perPrayerAlertStore = PerPrayerAlertStore(
        prefs = prefs,
        defaultIqamaEnabled = { _iqamaReminderEnabled.value },
        defaultIqamaMinutes = { _iqamaMinutesAfter.value },
        defaultIqamaSound = { _iqamaSoundType.value },
        defaultPreAdhanEnabled = { _prePrayerBigMessage.value || _preAdhanSoundEnabled.value || _adhanReminderSoundEnabled.value },
        defaultPreAdhanMinutes = { _preAdhanMinutes.value },
        defaultPreAdhanText = { _prePrayerDuaCustomText.value },
        defaultPreAdhanSound = { _prePrayerSoundType.value }
    )
    val perPrayerIqamaConfigs: StateFlow<Map<PrayerType, PrayerIqamaConfig>> = perPrayerAlertStore.iqamaConfigs
    val perPrayerPreAdhanDuas: StateFlow<Map<PrayerType, PrayerPreAdhanDuaConfig>> = perPrayerAlertStore.preAdhanDuaConfigs

    private val _showWeatherHome = MutableStateFlow(prefs.getBoolean("show_weather_home", true))
    val showWeatherHome: StateFlow<Boolean> = _showWeatherHome.asStateFlow()

    private val _quranFontSize = MutableStateFlow(prefs.getInt("quran_font_size", 22))
    val quranFontSize: StateFlow<Int> = _quranFontSize.asStateFlow()

    private val _tajweedFontSize = MutableStateFlow(prefs.getInt("tajweed_font_size", 15).coerceIn(12, 28))
    val tajweedFontSize: StateFlow<Int> = _tajweedFontSize.asStateFlow()

    private val _morningAthkarReminder = MutableStateFlow(prefs.getBoolean("morning_athkar_rem", true))
    val morningAthkarReminder: StateFlow<Boolean> = _morningAthkarReminder.asStateFlow()

    private val _morningAthkarTime = MutableStateFlow(prefs.getString("morning_athkar_time", "06:00") ?: "06:00")
    val morningAthkarTime: StateFlow<String> = _morningAthkarTime.asStateFlow()

    private val _morningAthkarSound = MutableStateFlow(
        AlertSoundsCatalog.normalizeSoundId(prefs.getString("morning_athkar_sound", "raw_athkar_wakeup"), "raw_athkar_wakeup")
    )
    val morningAthkarSound: StateFlow<String> = _morningAthkarSound.asStateFlow()

    private val _morningAthkarSoundEnabled = MutableStateFlow(prefs.getBoolean("morning_athkar_sound_enabled", true))
    val morningAthkarSoundEnabled: StateFlow<Boolean> = _morningAthkarSoundEnabled.asStateFlow()

    private val _eveningAthkarReminder = MutableStateFlow(prefs.getBoolean("evening_athkar_rem", true))
    val eveningAthkarReminder: StateFlow<Boolean> = _eveningAthkarReminder.asStateFlow()

    private val _eveningAthkarTime = MutableStateFlow(prefs.getString("evening_athkar_time", "15:00") ?: "15:00")
    val eveningAthkarTime: StateFlow<String> = _eveningAthkarTime.asStateFlow()

    private val _eveningAthkarSound = MutableStateFlow(
        AlertSoundsCatalog.normalizeSoundId(prefs.getString("evening_athkar_sound", "raw_adhan_fajr_khashi"), "raw_adhan_fajr_khashi")
    )
    val eveningAthkarSound: StateFlow<String> = _eveningAthkarSound.asStateFlow()

    private val _eveningAthkarSoundEnabled = MutableStateFlow(prefs.getBoolean("evening_athkar_sound_enabled", true))
    val eveningAthkarSoundEnabled: StateFlow<Boolean> = _eveningAthkarSoundEnabled.asStateFlow()

    // Post-Prayer Athkar Reminder Options (e.g. at 5:00 AM or after prayer)
    private val _postPrayerAthkarReminder = MutableStateFlow(prefs.getBoolean("post_prayer_athkar_rem", true))
    val postPrayerAthkarReminder: StateFlow<Boolean> = _postPrayerAthkarReminder.asStateFlow()

    private val _postPrayerAthkarTime = MutableStateFlow(prefs.getString("post_prayer_athkar_time", "05:00") ?: "05:00")
    val postPrayerAthkarTime: StateFlow<String> = _postPrayerAthkarTime.asStateFlow()

    private val _postPrayerAthkarSound = MutableStateFlow(
        run {
            val saved = try {
                prefs.getString("post_prayer_athkar_sound", "raw_athkar_after_prayer_alafasy")
            } catch (_: ClassCastException) {
                "raw_athkar_after_prayer_alafasy"
            }
            AlertSoundsCatalog.normalizeSoundId(saved, "raw_athkar_after_prayer_alafasy")
        }
    )
    val postPrayerAthkarSound: StateFlow<String> = _postPrayerAthkarSound.asStateFlow()

    // Calendar Options
    private val _hijriCalendarType = MutableStateFlow(prefs.getString("hijri_type", "auto") ?: "auto")
    val hijriCalendarType: StateFlow<String> = _hijriCalendarType.asStateFlow()

    private val _hijriAdjustmentDays = MutableStateFlow(prefs.getInt("hijri_adjustment", 0))
    val hijriAdjustmentDays: StateFlow<Int> = _hijriAdjustmentDays.asStateFlow()

    private val _monthDisplayMode = MutableStateFlow(prefs.getString("month_display_mode", "both") ?: "both")
    val monthDisplayMode: StateFlow<String> = _monthDisplayMode.asStateFlow()

    // UTC Mode
    private val _utcMode = MutableStateFlow(prefs.getString("utc_mode", "auto") ?: "auto")
    val utcMode: StateFlow<String> = _utcMode.asStateFlow()

    private val _manualUtcHours = MutableStateFlow(prefs.getFloat("manual_utc_hours", 3.0f).toDouble())
    val manualUtcHours: StateFlow<Double> = _manualUtcHours.asStateFlow()

    // Wallpaper Theme
    private val _appBackgroundTheme = MutableStateFlow(prefs.getString("bg_theme", "emerald") ?: "emerald")
    val appBackgroundTheme: StateFlow<String> = _appBackgroundTheme.asStateFlow()

    // Creator / Developer Account (Locked strictly unless email is bnb40195@sat and answer is ديني)
    private val _developerEmail = MutableStateFlow(prefs.getString("developer_email", "bnb40195@sat") ?: "bnb40195@sat")
    val developerEmail: StateFlow<String> = _developerEmail.asStateFlow()

    private val _developerSecurityQuestion = MutableStateFlow("ما هو اسم التطبيق الأساسي؟")
    val developerSecurityQuestion: StateFlow<String> = _developerSecurityQuestion.asStateFlow()

    private val _developerSecurityAnswer = MutableStateFlow(prefs.getString("dev_sec_ans", "ديني") ?: "ديني")
    val developerSecurityAnswer: StateFlow<String> = _developerSecurityAnswer.asStateFlow()

    private val _isAccountAuthenticated = MutableStateFlow(prefs.getBoolean("account_authenticated", false))
    val isAccountAuthenticated: StateFlow<Boolean> = _isAccountAuthenticated.asStateFlow()

    private val _loginLocationNotifGateCompleted = MutableStateFlow(
        prefs.getBoolean("login_location_notif_gate_completed", prefs.getBoolean("account_authenticated", false))
    )
    val loginLocationNotifGateCompleted: StateFlow<Boolean> = _loginLocationNotifGateCompleted.asStateFlow()

    fun setLoginLocationNotifGateCompleted(completed: Boolean) {
        _loginLocationNotifGateCompleted.value = completed
        prefs.edit().putBoolean("login_location_notif_gate_completed", completed).apply()
    }

    private val _accountUserName = MutableStateFlow(prefs.getString("account_user_name", "") ?: "")
    val accountUserName: StateFlow<String> = _accountUserName.asStateFlow()

    private val _isDeveloperUnlocked = MutableStateFlow(
        prefs.getBoolean("account_authenticated", false) && prefs.getBoolean("dev_unlocked", false)
    )
    val isDeveloperUnlocked: StateFlow<Boolean> = _isDeveloperUnlocked.asStateFlow()

    // Account Email Registration / Sign-In
    private val _googleAccountEmail = MutableStateFlow(prefs.getString("google_account_email", "") ?: "")
    val googleAccountEmail: StateFlow<String> = _googleAccountEmail.asStateFlow()

    private val _isGoogleSignedIn = MutableStateFlow(prefs.getBoolean("account_authenticated", false))
    val isGoogleSignedIn: StateFlow<Boolean> = _isGoogleSignedIn.asStateFlow()

    // Quick Start / Fast App Entry
    private val _quickStartEnabled = MutableStateFlow(prefs.getBoolean("quick_start_enabled", true))
    val quickStartEnabled: StateFlow<Boolean> = _quickStartEnabled.asStateFlow()

    // Widget & UI Customization Preferences
    private val _widgetAccentColor = MutableStateFlow(prefs.getString("widget_accent", "orange") ?: "orange")
    val widgetAccentColor: StateFlow<String> = _widgetAccentColor.asStateFlow()

    private val _widgetTheme = MutableStateFlow(prefs.getString("widget_theme", "forest") ?: "forest")
    val widgetTheme: StateFlow<String> = _widgetTheme.asStateFlow()

    private val _widgetDhikr = MutableStateFlow(prefs.getString("widget_dhikr", "سبحان الله العظيم") ?: "سبحان الله العظيم")
    val widgetDhikr: StateFlow<String> = _widgetDhikr.asStateFlow()

    private val _widgetShowTemperature = MutableStateFlow(prefs.getBoolean("widget_show_temp", true))
    val widgetShowTemperature: StateFlow<Boolean> = _widgetShowTemperature.asStateFlow()

    private val _widgetTemperature = MutableStateFlow(prefs.getString("widget_temp", "24°C") ?: "24°C")
    val widgetTemperature: StateFlow<String> = _widgetTemperature.asStateFlow()

    // Post prayer reminder delay mode (e.g. 5 minutes after prayer)
    private val _postPrayerDelayMinutes = MutableStateFlow(prefs.getInt("post_prayer_delay_mins", 5))
    val postPrayerDelayMinutes: StateFlow<Int> = _postPrayerDelayMinutes.asStateFlow()

    private val _postPrayerReminderMode = MutableStateFlow(prefs.getString("post_prayer_mode", "delay_5min") ?: "delay_5min")
    val postPrayerReminderMode: StateFlow<String> = _postPrayerReminderMode.asStateFlow()

    private val _widgetTransparentBg = MutableStateFlow(prefs.getBoolean("widget_transparent", false))
    val widgetTransparentBg: StateFlow<Boolean> = _widgetTransparentBg.asStateFlow()

    private val _widgetCardCorner = MutableStateFlow(prefs.getInt("widget_corner", 16))
    val widgetCardCorner: StateFlow<Int> = _widgetCardCorner.asStateFlow()

    private val _widgetShowCountdown = MutableStateFlow(prefs.getBoolean("widget_countdown", true))
    val widgetShowCountdown: StateFlow<Boolean> = _widgetShowCountdown.asStateFlow()

    private val _widgetConfig = MutableStateFlow(loadWidgetConfig())
    val widgetConfig: StateFlow<WidgetCustomConfig> = _widgetConfig.asStateFlow()

    private val _widgetConfigsMap = MutableStateFlow(loadAllWidgetConfigs())
    val widgetConfigsMap: StateFlow<Map<Int, WidgetCustomConfig>> = _widgetConfigsMap.asStateFlow()

    // App-Wide Color Palettes & Editable App Texts
    private val _activeColorPalette = MutableStateFlow(loadActiveColorPalette())
    val activeColorPalette: StateFlow<AppColorPalette> = _activeColorPalette.asStateFlow()

    private val _savedColorPalettes = MutableStateFlow(loadCustomColorPalettes())
    val savedColorPalettes: StateFlow<List<AppColorPalette>> = _savedColorPalettes.asStateFlow()

    private val _editableAppTexts = MutableStateFlow(loadEditableAppTexts())
    val editableAppTexts: StateFlow<EditableAppTexts> = _editableAppTexts.asStateFlow()

    // App Language & Font Preferences
    private val _appLanguage = MutableStateFlow(prefs.getString("app_language", "ar") ?: "ar")
    val appLanguage: StateFlow<String> = _appLanguage.asStateFlow()

    // Digit Format: "western" (1234) or "eastern" (١٢٣٤ - أرقام جوجل)
    private val _digitType = MutableStateFlow(prefs.getString("digit_type", "western") ?: "western")
    val digitType: StateFlow<String> = _digitType.asStateFlow()

    fun setDigitType(type: String) {
        _digitType.value = type
        prefs.edit().putString("digit_type", type).apply()
        com.example.widget.PrayerAppWidgetProvider.updateAllWidgets(context)
    }

    // Ongoing Notification in Notification Center
    private val _ongoingPrayerNotification = MutableStateFlow(prefs.getBoolean("ongoing_prayer_notification", true))
    val ongoingPrayerNotification: StateFlow<Boolean> = _ongoingPrayerNotification.asStateFlow()

    // Adhan Notification Window Mode: "normal" or "fullscreen"
    private val _adhanNotificationMode = MutableStateFlow(prefs.getString("adhan_notification_mode", "fullscreen") ?: "fullscreen")
    val adhanNotificationMode: StateFlow<String> = _adhanNotificationMode.asStateFlow()

    // Adhan Window Visual Mode: "animated" (صورة متحركة), "video" (فيديو), "static" (صورة ثابتة)
    private val _adhanWindowVisualMode = MutableStateFlow(prefs.getString("adhan_window_visual_mode", "animated") ?: "animated")
    val adhanWindowVisualMode: StateFlow<String> = _adhanWindowVisualMode.asStateFlow()

    // Adhan Window Scene: "auto", "minarets_sunset", "twilight_mosque", "kaaba_night", "emerald_lantern"
    private val _adhanWindowScene = MutableStateFlow(prefs.getString("adhan_window_scene", "auto") ?: "auto")
    val adhanWindowScene: StateFlow<String> = _adhanWindowScene.asStateFlow()

    // Adhan Big Message Calligraphy Customization (configured in Settings only; hidden during live alert)
    private val _adhanTextScale = MutableStateFlow(prefs.getFloat("adhan_text_scale", 1.0f).coerceIn(0.6f, 1.6f))
    val adhanTextScale: StateFlow<Float> = _adhanTextScale.asStateFlow()

    private val _adhanTextColorHex = MutableStateFlow(prefs.getLong("adhan_text_color_hex", 0xFFFFFFFFL))
    val adhanTextColorHex: StateFlow<Long> = _adhanTextColorHex.asStateFlow()

    private val _adhanTextOffsetX = MutableStateFlow(prefs.getFloat("adhan_text_offset_x", 0f).coerceIn(-160f, 160f))
    val adhanTextOffsetX: StateFlow<Float> = _adhanTextOffsetX.asStateFlow()

    private val _adhanTextOffsetY = MutableStateFlow(prefs.getFloat("adhan_text_offset_y", 0f).coerceIn(-220f, 220f))
    val adhanTextOffsetY: StateFlow<Float> = _adhanTextOffsetY.asStateFlow()

    // Custom phone media for Big Adhan Message (set from Creator Studio: "image", "gif", or "video")
    private val _adhanCustomMediaPath = MutableStateFlow(prefs.getString("adhan_custom_media_path", "") ?: "")
    val adhanCustomMediaPath: StateFlow<String> = _adhanCustomMediaPath.asStateFlow()

    private val _adhanCustomMediaType = MutableStateFlow(prefs.getString("adhan_custom_media_type", "") ?: "")
    val adhanCustomMediaType: StateFlow<String> = _adhanCustomMediaType.asStateFlow()

    // Custom phone wallpaper path for App Background
    private val _appCustomBgPath = MutableStateFlow(prefs.getString("app_custom_bg_path", "") ?: "")
    val appCustomBgPath: StateFlow<String> = _appCustomBgPath.asStateFlow()

    // Custom phone video path for Wudu method guide (set from Creator Studio)
    private val _wuduCustomVideoPath = MutableStateFlow(prefs.getString("wudu_custom_video_path", "") ?: "")
    val wuduCustomVideoPath: StateFlow<String> = _wuduCustomVideoPath.asStateFlow()

    // Managed Wudu steps & knowledge items (Creator Studio CRUD)
    private val _wuduMethodSteps = MutableStateFlow(loadWuduMethodSteps())
    val wuduMethodSteps: StateFlow<List<WuduMethodStep>> = _wuduMethodSteps.asStateFlow()

    private val _wuduKnowledgeItems = MutableStateFlow(loadWuduKnowledgeItems())
    val wuduKnowledgeItems: StateFlow<List<WuduKnowledgeItem>> = _wuduKnowledgeItems.asStateFlow()

    // Quran Reader View Option: "cards" (Option 1) or "mushaf" (Option 2)
    private val _quranReaderMode = MutableStateFlow(prefs.getString("quran_reader_mode", "cards") ?: "cards")
    val quranReaderMode: StateFlow<String> = _quranReaderMode.asStateFlow()

    // Daily Inspiration Reminders (Ayah, Quote, Wisdom, Hadith)
    private val _dailyAyahReminderEnabled = MutableStateFlow(prefs.getBoolean("daily_ayah_rem", true))
    val dailyAyahReminderEnabled: StateFlow<Boolean> = _dailyAyahReminderEnabled.asStateFlow()

    private val _dailyQuoteReminderEnabled = MutableStateFlow(prefs.getBoolean("daily_quote_rem", true))
    val dailyQuoteReminderEnabled: StateFlow<Boolean> = _dailyQuoteReminderEnabled.asStateFlow()

    private val _dailyWisdomReminderEnabled = MutableStateFlow(prefs.getBoolean("daily_wisdom_rem", true))
    val dailyWisdomReminderEnabled: StateFlow<Boolean> = _dailyWisdomReminderEnabled.asStateFlow()

    private val _dailyHadithReminderEnabled = MutableStateFlow(prefs.getBoolean("daily_hadith_rem", true))
    val dailyHadithReminderEnabled: StateFlow<Boolean> = _dailyHadithReminderEnabled.asStateFlow()

    private val _dailyInspirationTime = MutableStateFlow(prefs.getString("daily_inspiration_time", "08:00") ?: "08:00")
    val dailyInspirationTime: StateFlow<String> = _dailyInspirationTime.asStateFlow()

    private val _dailyAyahTime = MutableStateFlow(prefs.getString("daily_ayah_time", "07:00") ?: "07:00")
    val dailyAyahTime: StateFlow<String> = _dailyAyahTime.asStateFlow()

    private val _dailyHadithTime = MutableStateFlow(prefs.getString("daily_hadith_time", "11:30") ?: "11:30")
    val dailyHadithTime: StateFlow<String> = _dailyHadithTime.asStateFlow()

    private val _dailyQuoteTime = MutableStateFlow(prefs.getString("daily_quote_time", "16:30") ?: "16:30")
    val dailyQuoteTime: StateFlow<String> = _dailyQuoteTime.asStateFlow()

    private val _dailyWisdomTime = MutableStateFlow(prefs.getString("daily_wisdom_time", "20:00") ?: "20:00")
    val dailyWisdomTime: StateFlow<String> = _dailyWisdomTime.asStateFlow()

    // Sleep & Wake-up Athkar Reminders & Audio Notification Preferences
    private val _sleepAthkarReminder = MutableStateFlow(prefs.getBoolean("sleep_athkar_rem", true))
    val sleepAthkarReminder: StateFlow<Boolean> = _sleepAthkarReminder.asStateFlow()

    private val _sleepAthkarTime = MutableStateFlow(prefs.getString("sleep_athkar_time", "22:00") ?: "22:00")
    val sleepAthkarTime: StateFlow<String> = _sleepAthkarTime.asStateFlow()

    private val _sleepAthkarSoundEnabled = MutableStateFlow(prefs.getBoolean("sleep_athkar_sound_enabled", true))
    val sleepAthkarSoundEnabled: StateFlow<Boolean> = _sleepAthkarSoundEnabled.asStateFlow()

    private val _sleepAthkarSound = MutableStateFlow(
        AlertSoundsCatalog.normalizeSoundId(prefs.getString("sleep_athkar_sound", "raw_adhan_fajr_khashi"), "raw_adhan_fajr_khashi")
    )
    val sleepAthkarSound: StateFlow<String> = _sleepAthkarSound.asStateFlow()

    private val _wakeupAthkarReminder = MutableStateFlow(prefs.getBoolean("wakeup_athkar_rem", true))
    val wakeupAthkarReminder: StateFlow<Boolean> = _wakeupAthkarReminder.asStateFlow()

    private val _wakeupAthkarTime = MutableStateFlow(prefs.getString("wakeup_athkar_time", "05:30") ?: "05:30")
    val wakeupAthkarTime: StateFlow<String> = _wakeupAthkarTime.asStateFlow()

    private val _wakeupAthkarSoundEnabled = MutableStateFlow(prefs.getBoolean("wakeup_athkar_sound_enabled", true))
    val wakeupAthkarSoundEnabled: StateFlow<Boolean> = _wakeupAthkarSoundEnabled.asStateFlow()

    private val _wakeupAthkarSound = MutableStateFlow(
        AlertSoundsCatalog.normalizeSoundId(prefs.getString("wakeup_athkar_sound", "raw_athkar_wakeup"), "raw_athkar_wakeup")
    )
    val wakeupAthkarSound: StateFlow<String> = _wakeupAthkarSound.asStateFlow()

    // Hajj & Umrah Progress Persistence
    private val _hajjReadSteps = MutableStateFlow(loadIntSet("hajj_read_steps"))
    val hajjReadSteps: StateFlow<Set<Int>> = _hajjReadSteps.asStateFlow()

    private val _umrahReadSteps = MutableStateFlow(loadIntSet("umrah_read_steps"))
    val umrahReadSteps: StateFlow<Set<Int>> = _umrahReadSteps.asStateFlow()

    private val _lastHajjStep = MutableStateFlow(prefs.getInt("last_hajj_step", 1))
    val lastHajjStep: StateFlow<Int> = _lastHajjStep.asStateFlow()

    private val _lastUmrahStep = MutableStateFlow(prefs.getInt("last_umrah_step", 1))
    val lastUmrahStep: StateFlow<Int> = _lastUmrahStep.asStateFlow()

    private val _lastGuideType = MutableStateFlow(prefs.getString("last_guide_type", "hajj") ?: "hajj")
    val lastGuideType: StateFlow<String> = _lastGuideType.asStateFlow()

    private val _hajjPackingChecked = MutableStateFlow(loadStringSet("hajj_packing_checked"))
    val hajjPackingChecked: StateFlow<Set<String>> = _hajjPackingChecked.asStateFlow()

    private val _tawafLapCount = MutableStateFlow(prefs.getInt("tawaf_lap_count", 0))
    val tawafLapCount: StateFlow<Int> = _tawafLapCount.asStateFlow()

    private val _saiLapCount = MutableStateFlow(prefs.getInt("sai_lap_count", 0))
    val saiLapCount: StateFlow<Int> = _saiLapCount.asStateFlow()

    fun setOngoingPrayerNotification(enabled: Boolean) {
        _ongoingPrayerNotification.value = enabled
        prefs.edit().putBoolean("ongoing_prayer_notification", enabled).apply()
    }

    // Auto GPS Location on entry
    private val _autoGpsLocation = MutableStateFlow(prefs.getBoolean("auto_gps_location", true))
    val autoGpsLocation: StateFlow<Boolean> = _autoGpsLocation.asStateFlow()

    fun setAutoGpsLocation(enabled: Boolean) {
        _autoGpsLocation.value = enabled
        prefs.edit().putBoolean("auto_gps_location", enabled).apply()
    }

    private val _appFontFamily = MutableStateFlow(prefs.getString("app_font_family", "cairo") ?: "cairo")
    val appFontFamily: StateFlow<String> = _appFontFamily.asStateFlow()

    private val _appFontScale = MutableStateFlow(prefs.getFloat("app_font_scale", 1.0f))
    val appFontScale: StateFlow<Float> = _appFontScale.asStateFlow()

    fun setCity(city: CityLocation) {
        prefs.edit()
            .putString("city_name_ar", city.nameAr)
            .putString("city_name_en", city.nameEn)
            .putString("country_ar", city.countryAr)
            .putString("country_en", city.countryEn)
            .putFloat("lat", city.latitude.toFloat())
            .putFloat("lng", city.longitude.toFloat())
            .putFloat("tz", city.timezoneOffsetHours.toFloat())
            .apply()
        _selectedCity.value = city
        if (_autoRegionCalcMethod.value) {
            val regionalMethod = PrayerTimeCalculator.detectMethodForLocation(city)
            setCalculationMethod(regionalMethod, isManualOverride = false)
        }
    }

    private fun loadCity(): CityLocation {
        val nameAr = prefs.getString("city_name_ar", "جاري تحديد الموقع...") ?: "جاري تحديد الموقع..."
        val nameEn = prefs.getString("city_name_en", "Detecting...") ?: "Detecting..."
        val countryAr = prefs.getString("country_ar", "الموقع الجغرافي الحقيقي") ?: "الموقع الجغرافي الحقيقي"
        val countryEn = prefs.getString("country_en", "") ?: ""
        val lat = prefs.getFloat("lat", 21.4225f).toDouble()
        val lng = prefs.getFloat("lng", 39.8262f).toDouble()
        val tz = prefs.getFloat("tz", 3.0f).toDouble()
        return CityLocation(nameAr, nameEn, countryAr, countryEn, lat, lng, tz)
    }

    fun setAutoRegionCalcMethod(enabled: Boolean) {
        prefs.edit().putBoolean("auto_region_calc_method", enabled).apply()
        _autoRegionCalcMethod.value = enabled
        if (enabled) {
            val regionalMethod = PrayerTimeCalculator.detectMethodForLocation(_selectedCity.value)
            setCalculationMethod(regionalMethod, isManualOverride = false)
        }
    }

    fun setCalculationMethod(method: CalculationMethod, isManualOverride: Boolean = true) {
        val editor = prefs.edit().putString("calc_method", method.name)
        if (isManualOverride) {
            editor.putBoolean("auto_region_calc_method", false)
            _autoRegionCalcMethod.value = false
        }
        editor.apply()
        _calculationMethod.value = method
        try {
            com.example.widget.PrayerAppWidgetProvider.updateAllWidgets(context)
        } catch (_: Exception) {}
    }

    private fun loadCalculationMethod(): CalculationMethod {
        if (_autoRegionCalcMethod.value) {
            val detected = PrayerTimeCalculator.detectMethodForLocation(_selectedCity.value)
            prefs.edit().putString("calc_method", detected.name).apply()
            return detected
        }
        val name = prefs.getString("calc_method", CalculationMethod.UMM_AL_QURA.name)
        return try {
            CalculationMethod.valueOf(name ?: CalculationMethod.UMM_AL_QURA.name)
        } catch (e: Exception) {
            PrayerTimeCalculator.detectMethodForLocation(_selectedCity.value)
        }
    }

    fun setJuristicMethod(juristic: JuristicMethod) {
        prefs.edit().putString("juristic_method", juristic.name).apply()
        _juristicMethod.value = juristic
    }

    private fun loadJuristicMethod(): JuristicMethod {
        val name = prefs.getString("juristic_method", JuristicMethod.SHAFI_STANDARD.name)
        return try {
            JuristicMethod.valueOf(name ?: JuristicMethod.SHAFI_STANDARD.name)
        } catch (e: Exception) {
            JuristicMethod.SHAFI_STANDARD
        }
    }

    fun setPrayerOffset(type: PrayerType, minutes: Int) {
        prefs.edit().putInt("offset_${type.name}", minutes).apply()
        val newMap = _prayerOffsets.value.toMutableMap()
        newMap[type] = minutes
        _prayerOffsets.value = newMap
    }

    private fun loadOffsets(): Map<PrayerType, Int> {
        val map = mutableMapOf<PrayerType, Int>()
        for (type in PrayerType.values()) {
            val offset = prefs.getInt("offset_${type.name}", 0)
            if (offset != 0) map[type] = offset
        }
        return map
    }

    fun setSelectedMuadhin(muadhinId: String) {
        val cleaned = AlertSoundsCatalog.normalizeSoundId(muadhinId, "raw_adhan_complete")
        prefs.edit().putString("selected_muadhin", cleaned).apply()
        _selectedMuadhin.value = cleaned
    }

    fun setSelectedQariId(qariId: String) {
        val cleaned = qariId
            .takeIf {
                it.isNotBlank() &&
                    it != "badr_alnufais" &&
                    it != "hamad_durayhim" &&
                    !it.startsWith("narrator_")
            } ?: "alafasy"
        prefs.edit().putString("selected_qari", cleaned).apply()
        _selectedQariId.value = cleaned
    }

    fun setLastRead(surahNumber: Int, ayahNumber: Int) {
        prefs.edit()
            .putInt("last_read_surah", surahNumber)
            .putInt("last_read_ayah", ayahNumber)
            .apply()
        _lastReadSurah.value = surahNumber
        _lastReadAyah.value = ayahNumber
    }

    fun setBookmark(surahNumber: Int, surahName: String, ayahNumber: Int, ayahText: String) {
        prefs.edit()
            .putInt("quran_bookmark_surah", surahNumber)
            .putString("quran_bookmark_surah_name", surahName)
            .putInt("quran_bookmark_ayah", ayahNumber)
            .putString("quran_bookmark_ayah_text", ayahText)
            .putBoolean("quran_has_bookmark", true)
            .apply()
        _bookmarkSurah.value = surahNumber
        _bookmarkSurahName.value = surahName
        _bookmarkAyah.value = ayahNumber
        _bookmarkAyahText.value = ayahText
        _hasActiveBookmark.value = true
        // Also update last read
        setLastRead(surahNumber, ayahNumber)
    }

    fun clearBookmark() {
        prefs.edit().putBoolean("quran_has_bookmark", false).apply()
        _hasActiveBookmark.value = false
    }

    fun setSelectedRiwayahId(riwayahId: String) {
        prefs.edit().putString("selected_riwayah", riwayahId).apply()
        _selectedRiwayahId.value = riwayahId
    }

    fun setSelectedTranslationLang(langCode: String) {
        prefs.edit().putString("selected_translation_lang", langCode).apply()
        _selectedTranslationLang.value = langCode
    }

    fun setTranslationVisible(visible: Boolean) {
        prefs.edit().putBoolean("is_translation_visible", visible).apply()
        _isTranslationVisible.value = visible
    }

    fun setTemperatureOffsetC(offset: Int) {
        prefs.edit().putInt("temp_offset_c", offset.coerceIn(-10, 10)).apply()
        _temperatureOffsetC.value = offset.coerceIn(-10, 10)
    }

    fun setWeatherOnlineEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("weather_online_enabled", enabled).apply()
        _weatherOnlineEnabled.value = enabled
    }

    fun setAdhanReminderSettings(enabled: Boolean, soundId: String) {
        val cleaned = AlertSoundsCatalog.normalizeSoundId(soundId, "raw_adhan_fajr_afasy")
        prefs.edit()
            .putBoolean("adhan_reminder_sound_enabled", enabled)
            .putString("adhan_reminder_sound_id", cleaned)
            .apply()
        _adhanReminderSoundEnabled.value = enabled
        _adhanReminderSoundId.value = cleaned
        perPrayerAlertStore.syncGlobalPreAdhanEnabledAndMinutes(
            enabled || _preAdhanSoundEnabled.value || _prePrayerBigMessage.value,
            _preAdhanMinutes.value
        )
        perPrayerAlertStore.syncGlobalPreAdhanSound(cleaned)
    }

    fun setDarkMode(isDark: Boolean) {
        prefs.edit().putBoolean("dark_mode", isDark).apply()
        _isDarkMode.value = isDark
    }

    fun setAdhanOptions(
        repeatCount: Int,
        preSound: Boolean,
        preMinutes: Int,
        atSound: Boolean,
        bigMessage: Boolean
    ) {
        prefs.edit()
            .putInt("adhan_repeat_count", repeatCount)
            .putBoolean("pre_adhan_sound", preSound)
            .putInt("pre_adhan_minutes", preMinutes)
            .putBoolean("at_adhan_sound", atSound)
            .putBoolean("pre_prayer_big_msg", bigMessage)
            .apply()
        _adhanRepeatCount.value = repeatCount
        _preAdhanSoundEnabled.value = preSound
        _preAdhanMinutes.value = preMinutes
        _atAdhanSoundEnabled.value = atSound
        _prePrayerBigMessage.value = bigMessage
        perPrayerAlertStore.syncGlobalPreAdhanEnabledAndMinutes(
            preSound || bigMessage || _adhanReminderSoundEnabled.value,
            preMinutes
        )
    }

    fun setFridaySettings(
        first: Boolean,
        second: Boolean,
        soundOnly: Boolean,
        firstMinBefore: Int = _fridayFirstAdhanMinutesBefore.value,
        secondMin: Int = _fridaySecondAdhanMinutes.value
    ) {
        val safeFirstMin = firstMinBefore.coerceIn(5, 120)
        val safeSecondMin = secondMin.coerceIn(-30, 60)
        prefs.edit()
            .putBoolean("friday_first_adhan", first)
            .putBoolean("friday_second_adhan", second)
            .putBoolean("friday_sound_only", soundOnly)
            .putInt("friday_first_min_before", safeFirstMin)
            .putInt("friday_second_min", safeSecondMin)
            .apply()
        _fridayFirstAdhan.value = first
        _fridaySecondAdhan.value = second
        _fridaySoundOnly.value = soundOnly
        _fridayFirstAdhanMinutesBefore.value = safeFirstMin
        _fridaySecondAdhanMinutes.value = safeSecondMin
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
            com.example.widget.PrayerAppWidgetProvider.updateAllWidgets(context)
        } catch (_: Exception) {
        }
    }

    fun setFridayFirstAdhanSound(soundId: String) {
        val cleaned = AlertSoundsCatalog.normalizeSoundId(soundId, "raw_adhan_nasser_qatami")
        prefs.edit().putString("friday_first_sound", cleaned).apply()
        _fridayFirstAdhanSound.value = cleaned
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun setFridaySecondAdhanSound(soundId: String) {
        val cleaned = AlertSoundsCatalog.normalizeSoundId(soundId, "raw_adhan_complete")
        prefs.edit().putString("friday_second_sound", cleaned).apply()
        _fridaySecondAdhanSound.value = cleaned
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun setFridaySecondAdhanMinutes(mins: Int) {
        val safeMins = mins.coerceIn(0, 120)
        prefs.edit().putInt("friday_second_min", safeMins).apply()
        _fridaySecondAdhanMinutes.value = safeMins
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun setFridayMinutes(firstMinBefore: Int, secondMin: Int) {
        val safeFirstMin = firstMinBefore.coerceIn(5, 120)
        val safeSecondMin = secondMin.coerceIn(0, 120)
        prefs.edit()
            .putInt("friday_first_min_before", safeFirstMin)
            .putInt("friday_second_min", safeSecondMin)
            .apply()
        _fridayFirstAdhanMinutesBefore.value = safeFirstMin
        _fridaySecondAdhanMinutes.value = safeSecondMin
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun setFridayFirstTimeConfig(
        mode: String,
        exactTime: String = _fridayFirstAdhanTime.value,
        minutesAfterDhuhr: Int = _fridayFirstAdhanMinutesAfterDhuhr.value
    ) {
        val safeMode = if (mode == "exact_time") "exact_time" else "after_dhuhr"
        val safeTime = exactTime.trim().ifBlank { "12:00" }
        val safeAfter = minutesAfterDhuhr.coerceIn(0, 120)
        prefs.edit()
            .putString("friday_first_time_mode", safeMode)
            .putString("friday_first_time", safeTime)
            .putInt("friday_first_min_after_dhuhr", safeAfter)
            .apply()
        _fridayFirstTimeMode.value = safeMode
        _fridayFirstAdhanTime.value = safeTime
        _fridayFirstAdhanMinutesAfterDhuhr.value = safeAfter
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
            com.example.widget.PrayerAppWidgetProvider.updateAllWidgets(context)
        } catch (_: Exception) {
        }
    }

    fun setFridayPreDuaSettings(
        enabled: Boolean = _fridayPreDuaEnabled.value,
        minutesBefore: Int = _fridayPreDuaMinutesBefore.value,
        text: String = _fridayPreDuaText.value,
        soundId: String = _fridayPreDuaSoundId.value
    ) {
        val safeMins = minutesBefore.coerceIn(1, 60)
        val safeText = text.trim().ifBlank { DEFAULT_PRE_ADHAN_DUA_TEXT }
        val safeSound = AlertSoundsCatalog.normalizeSoundId(soundId, "raw_adhan_fajr_afasy")
        prefs.edit()
            .putBoolean("friday_pre_dua_enabled", enabled)
            .putInt("friday_pre_dua_min_before", safeMins)
            .putString("friday_pre_dua_text", safeText)
            .putString("friday_pre_dua_sound", safeSound)
            .apply()
        _fridayPreDuaEnabled.value = enabled
        _fridayPreDuaMinutesBefore.value = safeMins
        _fridayPreDuaText.value = safeText
        _fridayPreDuaSoundId.value = safeSound
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun setFridayIqamaSettings(
        enabled: Boolean = _fridayIqamaEnabled.value,
        minutesAfter: Int = _fridayIqamaMinutesAfter.value,
        text: String = _fridayIqamaText.value,
        soundId: String = _fridayIqamaSoundId.value
    ) {
        val safeMins = minutesAfter.coerceIn(1, 60)
        val safeText = text.trim()
        val safeSound = AlertSoundsCatalog.normalizeSoundId(soundId, "raw_adhan_fajr_khashi")
        prefs.edit()
            .putBoolean("friday_iqama_enabled", enabled)
            .putInt("friday_iqama_min_after", safeMins)
            .putString("friday_iqama_text", safeText)
            .putString("friday_iqama_sound", safeSound)
            .apply()
        _fridayIqamaEnabled.value = enabled
        _fridayIqamaMinutesAfter.value = safeMins
        _fridayIqamaText.value = safeText
        _fridayIqamaSoundId.value = safeSound
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun setFridayPostAthkarSettings(
        enabled: Boolean = _fridayPostAthkarEnabled.value,
        delayMinutes: Int = _fridayPostAthkarDelayMinutes.value,
        text: String = _fridayPostAthkarText.value,
        soundEnabled: Boolean = _fridayPostAthkarSoundEnabled.value,
        soundId: String = _fridayPostAthkarSoundId.value
    ) {
        val safeMins = delayMinutes.coerceIn(1, 60)
        val safeText = text.trim().ifBlank {
            "أَسْتَغْفِرُ اللهَ (ثلاثاً) • اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ"
        }
        val safeSound = AlertSoundsCatalog.normalizeSoundId(soundId, "raw_athkar_after_prayer_alafasy")
        prefs.edit()
            .putBoolean("friday_post_athkar_enabled", enabled)
            .putInt("friday_post_athkar_delay_min", safeMins)
            .putString("friday_post_athkar_text", safeText)
            .putBoolean("friday_post_athkar_sound_enabled", soundEnabled)
            .putString("friday_post_athkar_sound", safeSound)
            .apply()
        _fridayPostAthkarEnabled.value = enabled
        _fridayPostAthkarDelayMinutes.value = safeMins
        _fridayPostAthkarText.value = safeText
        _fridayPostAthkarSoundEnabled.value = soundEnabled
        _fridayPostAthkarSoundId.value = safeSound
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun setFridaySalawatSettings(
        enabled: Boolean,
        mode: String = _fridaySalawatMode.value,
        minutesAfterFirst: Int = _fridaySalawatMinutesAfterFirst.value,
        exactTime: String = _fridaySalawatTime.value
    ) {
        val safeMode = if (mode == "exact_time") "exact_time" else "after_first"
        val safeMins = minutesAfterFirst.coerceIn(1, 120)
        val safeTime = exactTime.trim().ifBlank { "12:10" }
        prefs.edit()
            .putBoolean("friday_salawat_enabled", enabled)
            .putString("friday_salawat_mode", safeMode)
            .putInt("friday_salawat_after_first_min", safeMins)
            .putString("friday_salawat_time", safeTime)
            .apply()
        _fridaySalawatEnabled.value = enabled
        _fridaySalawatMode.value = safeMode
        _fridaySalawatMinutesAfterFirst.value = safeMins
        _fridaySalawatTime.value = safeTime
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun setSalawatCustomText(text: String) {
        prefs.edit().putString("salawat_custom_text", text).apply()
        _salawatCustomText.value = text
    }

    fun setPrePrayerDuaCustomText(text: String) {
        prefs.edit().putString("pre_prayer_dua_text", text).apply()
        _prePrayerDuaCustomText.value = text
        perPrayerAlertStore.syncGlobalPreAdhanText(text)
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun setMorningAthkarCustomText(text: String) {
        prefs.edit().putString("morning_athkar_text", text).apply()
        _morningAthkarCustomText.value = text
    }

    fun setEveningAthkarCustomText(text: String) {
        prefs.edit().putString("evening_athkar_text", text).apply()
        _eveningAthkarCustomText.value = text
    }

    fun setPostPrayerCustomText(text: String) {
        prefs.edit().putString("post_prayer_text", text).apply()
        _postPrayerCustomText.value = text
    }

    fun setWakeupAthkarCustomText(text: String) {
        val cleaned = text.trim().ifEmpty { "الحمد لله الذي أحيانا بعد ما أماتنا وإليه النشور" }
        prefs.edit().putString("wakeup_athkar_text", cleaned).apply()
        _wakeupAthkarCustomText.value = cleaned
    }

    fun setSleepAthkarCustomText(text: String) {
        val cleaned = text.trim().ifEmpty { "باسمك ربي وضعت جنبي وبك أرفعه، اللهم قني عذابك يوم تبعث عبادك" }
        prefs.edit().putString("sleep_athkar_text", cleaned).apply()
        _sleepAthkarCustomText.value = cleaned
    }

    fun setSalawatSettings(enabled: Boolean, mode: String, intervalMinutes: Int) {
        val safeMode = "interval"
        val safeMins = intervalMinutes.coerceIn(5, 720)
        prefs.edit()
            .putBoolean("salawat_enabled", enabled)
            .putString("salawat_mode", safeMode)
            .putInt("salawat_interval", safeMins)
            .apply()
        _salawatReminderEnabled.value = enabled
        _salawatMode.value = safeMode
        _salawatIntervalMinutes.value = safeMins
        if (enabled) {
            com.example.data.services.SalawatReminderManager.markSalawatTriggered(context)
        }
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun setSalawatTime(time: String) {
        val safeTime = time.trim().ifBlank { "12:00" }
        prefs.edit().putString("salawat_time", safeTime).apply()
        _salawatTime.value = safeTime
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun setSalawatInterval(minutes: Int) {
        val safeMins = minutes.coerceIn(5, 720)
        prefs.edit().putInt("salawat_interval", safeMins).apply()
        _salawatIntervalMinutes.value = safeMins
        com.example.data.services.SalawatReminderManager.markSalawatTriggered(context)
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun setSalawatSoundType(soundType: String) {
        val cleaned = AlertSoundsCatalog.normalizeSoundId(soundType, "raw_salawat_muhammad")
        prefs.edit().putString("salawat_sound_type", cleaned).apply()
        _salawatSoundType.value = cleaned
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun setPrePrayerSoundType(soundType: String) {
        val cleaned = AlertSoundsCatalog.normalizeSoundId(soundType, "raw_adhan_fajr_afasy")
        prefs.edit().putString("pre_prayer_sound_type", cleaned).apply()
        _prePrayerSoundType.value = cleaned
        perPrayerAlertStore.syncGlobalPreAdhanSound(cleaned)
    }

    fun setShowWeatherHome(show: Boolean) {
        prefs.edit().putBoolean("show_weather_home", show).apply()
        _showWeatherHome.value = show
    }

    fun setQuranFontSize(size: Int) {
        prefs.edit().putInt("quran_font_size", size).apply()
        _quranFontSize.value = size
    }

    fun setTajweedFontSize(size: Int) {
        val clamped = size.coerceIn(12, 28)
        prefs.edit().putInt("tajweed_font_size", clamped).apply()
        _tajweedFontSize.value = clamped
    }

    fun setPrePrayerBigMessage(enabled: Boolean, minutesBefore: Int = 10) {
        prefs.edit()
            .putBoolean("pre_prayer_big_msg", enabled)
            .putInt("pre_adhan_minutes", minutesBefore)
            .apply()
        _prePrayerBigMessage.value = enabled
        _preAdhanMinutes.value = minutesBefore
        perPrayerAlertStore.syncGlobalPreAdhanEnabledAndMinutes(enabled, minutesBefore)
    }

    fun incrementTasbih() {
        val newCount = _tasbihCount.value + 1
        val newTotal = _tasbihTotal.value + 1
        prefs.edit().putInt("tasbih_count", newCount).putInt("tasbih_total", newTotal).apply()
        _tasbihCount.value = newCount
        _tasbihTotal.value = newTotal
    }

    fun resetTasbih() {
        prefs.edit().putInt("tasbih_count", 0).apply()
        _tasbihCount.value = 0
    }

    fun setPrePrayerSettings(enabled: Boolean, minutesBefore: Int, ayahText: String) {
        prefs.edit()
            .putBoolean("pre_prayer_big_msg", enabled)
            .putInt("pre_adhan_minutes", minutesBefore)
            .putString("pre_prayer_ayah", ayahText)
            .apply()
        _prePrayerBigMessage.value = enabled
        _preAdhanMinutes.value = minutesBefore
        _prePrayerAyahText.value = ayahText
        perPrayerAlertStore.syncGlobalPreAdhanEnabledAndMinutes(enabled, minutesBefore)
    }

    fun setReminderToggles(
        postPrayerAthkar: Boolean,
        postPrayerSound: Boolean,
        postPrayerFull: Boolean,
        iqama: Boolean,
        suhoor: Boolean,
        iftar: Boolean,
        morning: Boolean,
        evening: Boolean
    ) {
        prefs.edit()
            .putBoolean("post_prayer_athkar", postPrayerAthkar)
            .putBoolean("post_prayer_athkar_rem", postPrayerAthkar)
            .putBoolean("post_prayer_athkar_sound_enabled", postPrayerSound)
            .putBoolean("post_prayer_athkar_full", postPrayerFull)
            .putBoolean("iqama_reminder", iqama)
            .putBoolean("suhoor_reminder", suhoor)
            .putBoolean("iftar_reminder", iftar)
            .putBoolean("morning_athkar_rem", morning)
            .putBoolean("evening_athkar_rem", evening)
            .apply()
        _postPrayerAthkarEnabled.value = postPrayerAthkar
        _postPrayerAthkarReminder.value = postPrayerAthkar
        _postPrayerAudioEnabled.value = postPrayerSound
        _postPrayerAthkarFullList.value = postPrayerFull
        _iqamaReminderEnabled.value = iqama
        _suhoorReminderEnabled.value = suhoor
        _iftarReminderEnabled.value = iftar
        _morningAthkarReminder.value = morning
        _eveningAthkarReminder.value = evening
        perPrayerAlertStore.syncGlobalIqama(iqama, _iqamaMinutesAfter.value, _iqamaSoundType.value)
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun setIqamaReminder(enabled: Boolean, minutesAfter: Int = 15, soundType: String = "raw_adhan_fajr_khashi") {
        val cleaned = AlertSoundsCatalog.normalizeSoundId(soundType, "raw_adhan_fajr_khashi")
        prefs.edit()
            .putBoolean("iqama_reminder", enabled)
            .putInt("iqama_minutes_after", minutesAfter)
            .putString("iqama_sound_type", cleaned)
            .apply()
        _iqamaReminderEnabled.value = enabled
        _iqamaMinutesAfter.value = minutesAfter
        _iqamaSoundType.value = cleaned
        perPrayerAlertStore.syncGlobalIqama(enabled, minutesAfter, cleaned)
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun setPrayerIqamaConfig(prayerType: PrayerType, config: PrayerIqamaConfig) {
        perPrayerAlertStore.setIqamaConfig(prayerType, config)
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun applyIqamaConfigToAll(config: PrayerIqamaConfig) {
        perPrayerAlertStore.applyIqamaToAll(config)
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun resetPerPrayerIqamaConfigs() {
        perPrayerAlertStore.resetIqamaConfigs()
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun setPrayerPreAdhanDuaConfig(prayerType: PrayerType, config: PrayerPreAdhanDuaConfig) {
        perPrayerAlertStore.setPreAdhanDuaConfig(prayerType, config)
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun applyPreAdhanDuaToAll(config: PrayerPreAdhanDuaConfig) {
        perPrayerAlertStore.applyPreAdhanDuaToAll(config)
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun resetPerPrayerPreAdhanDuas() {
        perPrayerAlertStore.resetPreAdhanDuaConfigs()
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun setMorningAthkarSettings(enabled: Boolean, time: String) {
        prefs.edit()
            .putBoolean("morning_athkar_rem", enabled)
            .putString("morning_athkar_time", time)
            .apply()
        _morningAthkarReminder.value = enabled
        _morningAthkarTime.value = time
    }

    fun setMorningAthkarSound(soundId: String) {
        val cleaned = AlertSoundsCatalog.normalizeSoundId(soundId, "raw_athkar_wakeup")
        prefs.edit().putString("morning_athkar_sound", cleaned).apply()
        _morningAthkarSound.value = cleaned
    }

    fun setEveningAthkarSettings(enabled: Boolean, time: String) {
        prefs.edit()
            .putBoolean("evening_athkar_rem", enabled)
            .putString("evening_athkar_time", time)
            .apply()
        _eveningAthkarReminder.value = enabled
        _eveningAthkarTime.value = time
    }

    fun setEveningAthkarSound(soundId: String) {
        val cleaned = AlertSoundsCatalog.normalizeSoundId(soundId, "raw_adhan_fajr_khashi")
        prefs.edit().putString("evening_athkar_sound", cleaned).apply()
        _eveningAthkarSound.value = cleaned
    }

    fun setMorningAthkarSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("morning_athkar_sound_enabled", enabled).apply()
        _morningAthkarSoundEnabled.value = enabled
    }

    fun setEveningAthkarSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("evening_athkar_sound_enabled", enabled).apply()
        _eveningAthkarSoundEnabled.value = enabled
    }

    fun setPrayerAdhanSound(prayerType: PrayerType, soundId: String) {
        val key = when (prayerType) {
            PrayerType.FAJR -> "adhan_sound_fajr"
            PrayerType.DHUHR -> "adhan_sound_dhuhr"
            PrayerType.ASR -> "adhan_sound_asr"
            PrayerType.MAGHRIB -> "adhan_sound_maghrib"
            PrayerType.ISHA -> "adhan_sound_isha"
            else -> "selected_muadhin"
        }
        val cleaned = AlertSoundsCatalog.normalizeSoundId(soundId, "raw_adhan_complete")
        prefs.edit().putString(key, cleaned).apply()
        when (prayerType) {
            PrayerType.FAJR -> _fajrAdhanSound.value = cleaned
            PrayerType.DHUHR -> _dhuhrAdhanSound.value = cleaned
            PrayerType.ASR -> _asrAdhanSound.value = cleaned
            PrayerType.MAGHRIB -> _maghribAdhanSound.value = cleaned
            PrayerType.ISHA -> _ishaAdhanSound.value = cleaned
            else -> _selectedMuadhin.value = cleaned
        }
    }

    fun getPrayerAdhanSound(prayerType: PrayerType): String {
        return when (prayerType) {
            PrayerType.FAJR -> _fajrAdhanSound.value
            PrayerType.DHUHR -> _dhuhrAdhanSound.value
            PrayerType.ASR -> _asrAdhanSound.value
            PrayerType.MAGHRIB -> _maghribAdhanSound.value
            PrayerType.ISHA -> _ishaAdhanSound.value
            else -> _selectedMuadhin.value
        }
    }

    fun setPostPrayerAthkarSettings(enabled: Boolean, time: String) {
        prefs.edit()
            .putBoolean("post_prayer_athkar", enabled)
            .putBoolean("post_prayer_athkar_rem", enabled)
            .putString("post_prayer_athkar_time", time)
            .apply()
        _postPrayerAthkarEnabled.value = enabled
        _postPrayerAthkarReminder.value = enabled
        _postPrayerAthkarTime.value = time
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun setPostPrayerAthkarSound(soundId: String) {
        val cleaned = AlertSoundsCatalog.normalizeSoundId(soundId, "raw_athkar_after_prayer_alafasy")
        prefs.edit().putString("post_prayer_athkar_sound", cleaned).apply()
        _postPrayerAthkarSound.value = cleaned
    }

    fun setPostPrayerAudioEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("post_prayer_athkar_sound_enabled", enabled).apply()
        _postPrayerAudioEnabled.value = enabled
    }

    fun setHijriSettings(type: String, adjustment: Int, monthDisplay: String) {
        prefs.edit()
            .putString("hijri_type", type)
            .putInt("hijri_adjustment", adjustment)
            .putString("month_display_mode", monthDisplay)
            .apply()
        _hijriCalendarType.value = type
        _hijriAdjustmentDays.value = adjustment
        _monthDisplayMode.value = monthDisplay
    }

    fun setUtcSettings(mode: String, hours: Double) {
        prefs.edit()
            .putString("utc_mode", mode)
            .putFloat("manual_utc_hours", hours.toFloat())
            .apply()
        _utcMode.value = mode
        _manualUtcHours.value = hours
    }

    fun setAppBackgroundTheme(theme: String) {
        prefs.edit().putString("bg_theme", theme).apply()
        _appBackgroundTheme.value = theme
    }

    fun setDeveloperEmail(email: String) {
        prefs.edit().putString("developer_email", email).apply()
        _developerEmail.value = email
    }

    fun setDeveloperSecurityAnswer(answer: String) {
        prefs.edit().putString("dev_sec_ans", answer).apply()
        _developerSecurityAnswer.value = answer
    }

    fun setDeveloperUnlocked(unlocked: Boolean) {
        prefs.edit().putBoolean("dev_unlocked", unlocked).apply()
        _isDeveloperUnlocked.value = unlocked
    }

    fun checkAndUnlockDeveloper(email: String, answer: String): Boolean {
        val cleanEmail = email.trim()
        val cleanAnswer = answer.trim()
        val isMatch = cleanEmail.equals("bnb40195@sat", ignoreCase = true) && (cleanAnswer == "ديني")
        setDeveloperUnlocked(isMatch)
        return isMatch
    }

    fun registerUserAccount(name: String, email: String, password: String): Pair<Boolean, String?> {
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        val cleanPass = password.trim()
        if (cleanEmail.length < 3) {
            return false to "يرجى إدخال بريد إلكتروني أو اسم مستخدم (3 أحرف على الأقل)"
        }
        if (cleanPass.isEmpty()) {
            return false to "يرجى إدخال كلمة المرور"
        }
        if (cleanEmail.equals("bnb40195@sat", ignoreCase = true)) {
            return false to "هذا البريد مخصص لصانع التطبيق، يرجى إنشاء حساب ببريد أو اسم مستخدم آخر"
        }
        val keyEmail = cleanEmail.lowercase()
        val displayName = cleanName.ifEmpty { cleanEmail.substringBefore("@").ifEmpty { cleanEmail } }
        prefs.edit()
            .putString("account_pass_$keyEmail", cleanPass)
            .putString("account_name_$keyEmail", displayName)
            .putString("account_user_name", displayName)
            .putString("google_account_email", cleanEmail)
            .putBoolean("google_signed_in", true)
            .putBoolean("account_authenticated", true)
            .putBoolean("login_location_notif_gate_completed", false)
            .putBoolean("dev_unlocked", false)
            .apply()
        _accountUserName.value = displayName
        _googleAccountEmail.value = cleanEmail
        _isGoogleSignedIn.value = true
        _isAccountAuthenticated.value = true
        _loginLocationNotifGateCompleted.value = false
        _isDeveloperUnlocked.value = false
        return true to null
    }

    fun signInUserAccount(email: String, password: String): Pair<Boolean, String?> {
        val cleanEmail = email.trim()
        val cleanPass = password.trim()
        if (cleanEmail.length < 3) {
            return false to "يرجى إدخال بريد إلكتروني أو اسم مستخدم صحيح"
        }
        if (cleanPass.isEmpty()) {
            return false to "يرجى إدخال كلمة المرور"
        }
        val isMakerEmail = cleanEmail.equals("bnb40195@sat", ignoreCase = true)
        if (isMakerEmail) {
            if (cleanPass != "ديني") {
                return false to "كلمة المرور غير صحيحة"
            }
            prefs.edit()
                .putString("account_user_name", "صانع التطبيق")
                .putString("google_account_email", cleanEmail)
                .putBoolean("google_signed_in", true)
                .putBoolean("account_authenticated", true)
                .putBoolean("login_location_notif_gate_completed", false)
                .putBoolean("dev_unlocked", true)
                .apply()
            _accountUserName.value = "صانع التطبيق"
            _googleAccountEmail.value = cleanEmail
            _isGoogleSignedIn.value = true
            _isAccountAuthenticated.value = true
            _loginLocationNotifGateCompleted.value = false
            _isDeveloperUnlocked.value = true
            return true to null
        }

        val keyEmail = cleanEmail.lowercase()
        val storedPass = prefs.getString("account_pass_$keyEmail", null)
        if (storedPass != null && storedPass != cleanPass) {
            return false to "البريد الإلكتروني أو كلمة المرور غير صحيحة"
        }
        val savedName = prefs.getString("account_name_$keyEmail", "") ?: ""
        val displayName = savedName.ifEmpty { cleanEmail.substringBefore("@").ifEmpty { cleanEmail } }
        prefs.edit()
            .putString("account_pass_$keyEmail", cleanPass)
            .putString("account_user_name", displayName)
            .putString("google_account_email", cleanEmail)
            .putBoolean("google_signed_in", true)
            .putBoolean("account_authenticated", true)
            .putBoolean("login_location_notif_gate_completed", false)
            .putBoolean("dev_unlocked", false)
            .apply()
        _accountUserName.value = displayName
        _googleAccountEmail.value = cleanEmail
        _isGoogleSignedIn.value = true
        _isAccountAuthenticated.value = true
        _loginLocationNotifGateCompleted.value = false
        _isDeveloperUnlocked.value = false
        return true to null
    }

    fun logoutAccount() {
        prefs.edit()
            .putBoolean("account_authenticated", false)
            .putBoolean("google_signed_in", false)
            .putBoolean("login_location_notif_gate_completed", false)
            .putBoolean("dev_unlocked", false)
            .apply()
        _isAccountAuthenticated.value = false
        _isGoogleSignedIn.value = false
        _loginLocationNotifGateCompleted.value = false
        _isDeveloperUnlocked.value = false
    }

    fun setPostPrayerDelayMinutes(mins: Int) {
        prefs.edit().putInt("post_prayer_delay_mins", mins).apply()
        _postPrayerDelayMinutes.value = mins
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun lockDeveloper() {
        setDeveloperUnlocked(false)
    }

    fun setGoogleAccount(email: String, signedIn: Boolean) {
        prefs.edit()
            .putString("google_account_email", email.trim())
            .putBoolean("google_signed_in", signedIn)
            .apply()
        _googleAccountEmail.value = email.trim()
        _isGoogleSignedIn.value = signedIn
    }

    fun setQuickStartEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("quick_start_enabled", enabled).apply()
        _quickStartEnabled.value = enabled
    }

    fun setWidgetAccentColor(colorName: String) {
        prefs.edit().putString("widget_accent", colorName).apply()
        _widgetAccentColor.value = colorName
        val accentHex = when (colorName) {
            "emerald" -> 0xFF10B981L
            "gold" -> 0xFFD4AF37L
            "cyan" -> 0xFF38BDF8L
            else -> 0xFFF59E0BL
        }
        saveFullWidgetConfig(_widgetConfig.value.copy(accentHex = accentHex), skipLegacyAccent = true)
    }

    fun setWidgetCustomization(theme: String, dhikr: String, showTemp: Boolean, temp: String, accent: String) {
        prefs.edit()
            .putString("widget_theme", theme)
            .putString("widget_dhikr", dhikr)
            .putBoolean("widget_show_temp", showTemp)
            .putString("widget_temp", temp)
            .putString("widget_accent", accent)
            .apply()
        _widgetTheme.value = theme
        _widgetDhikr.value = dhikr
        _widgetShowTemperature.value = showTemp
        _widgetTemperature.value = temp
        _widgetAccentColor.value = accent
        val bgHex = when (theme) {
            "kaaba" -> 0xFF14171DL
            "glass" -> 0xFF111827L
            "midnight" -> 0xFF0F172AL
            "desert" -> 0xFF2B1D12L
            "emerald" -> 0xFF064E3BL
            else -> 0xFF0A231CL
        }
        val accentHex = when (accent) {
            "emerald" -> 0xFF10B981L
            "gold" -> 0xFFD4AF37L
            "cyan" -> 0xFF38BDF8L
            else -> 0xFFF59E0BL
        }
        saveFullWidgetConfig(
            _widgetConfig.value.copy(
                theme = theme,
                bgColorHex = if (theme == "custom") _widgetConfig.value.bgColorHex else bgHex,
                dhikrText = dhikr,
                showTemperature = showTemp,
                accentHex = accentHex
            ),
            skipLegacyAccent = true
        )
    }

    fun setPostPrayerDelaySettings(mode: String, delayMins: Int, time: String) {
        prefs.edit()
            .putString("post_prayer_mode", mode)
            .putInt("post_prayer_delay_mins", delayMins)
            .putString("post_prayer_athkar_time", time)
            .apply()
        _postPrayerReminderMode.value = mode
        _postPrayerDelayMinutes.value = delayMins
        _postPrayerAthkarTime.value = time
    }

    fun setWidgetTransparentBg(transparent: Boolean) {
        prefs.edit().putBoolean("widget_transparent", transparent).apply()
        _widgetTransparentBg.value = transparent
        saveFullWidgetConfig(_widgetConfig.value.copy(bgAlphaPercent = if (transparent) 55 else 95))
    }

    fun setWidgetCardCorner(corner: Int) {
        prefs.edit().putInt("widget_corner", corner).apply()
        _widgetCardCorner.value = corner
        saveFullWidgetConfig(_widgetConfig.value.copy(cardCornerDp = corner))
    }

    fun setWidgetShowCountdown(show: Boolean) {
        prefs.edit().putBoolean("widget_countdown", show).apply()
        _widgetShowCountdown.value = show
        saveFullWidgetConfig(_widgetConfig.value.copy(showCountdown = show))
    }

    fun defaultWidgetConfigForSlot(slot: Int): WidgetCustomConfig {
        return when (slot) {
            2 -> WidgetCustomConfig(
                theme = "emerald",
                bgColorHex = 0xFF0A231C,
                accentHex = 0xFFE5A93C,
                dhikrText = "أستغفر الله العظيم وأتوب إليه"
            )
            3 -> WidgetCustomConfig(
                theme = "forest",
                bgColorHex = 0xFF1A2819,
                accentHex = 0xFFFFA040,
                dhikrText = "لا إله إلا الله وحده لا شريك له"
            )
            4 -> WidgetCustomConfig(
                theme = "navy",
                bgColorHex = 0xFF0B192C,
                accentHex = 0xFF38BDF8,
                dhikrText = "اللهم صلِّ وسلم على نبينا محمد"
            )
            5 -> WidgetCustomConfig(
                theme = "gold_dark",
                bgColorHex = 0xFF23180A,
                accentHex = 0xFFFBBF24,
                dhikrText = "لا حول ولا قوة إلا بالله"
            )
            else -> WidgetCustomConfig()
        }
    }

    private fun widgetConfigToJson(cfg: WidgetCustomConfig): JSONObject {
        val extrasArr = JSONArray()
        cfg.customExtraItems.forEach { extrasArr.put(it) }
        return JSONObject().apply {
            put("theme", cfg.theme)
            put("bgColorHex", cfg.bgColorHex)
            put("bgAlphaPercent", cfg.bgAlphaPercent)
            put("cardCornerDp", cfg.cardCornerDp)
            put("accentHex", cfg.accentHex)
            put("textPrimaryHex", cfg.textPrimaryHex)
            put("textSecondaryHex", cfg.textSecondaryHex)
            put("fontScale", cfg.fontScale.toDouble())
            put("showCountdown", cfg.showCountdown)
            put("showNextPrayer", cfg.showNextPrayer)
            put("showClock", cfg.showClock)
            put("showHijriDate", cfg.showHijriDate)
            put("showGregorianDate", cfg.showGregorianDate)
            put("showLocation", cfg.showLocation)
            put("showTemperature", cfg.showTemperature)
            put("showPrayersRow", cfg.showPrayersRow)
            put("showFajr", cfg.showFajr)
            put("showSunrise", cfg.showSunrise)
            put("showDhuhr", cfg.showDhuhr)
            put("showAsr", cfg.showAsr)
            put("showMaghrib", cfg.showMaghrib)
            put("showIsha", cfg.showIsha)
            put("showDhikr", cfg.showDhikr)
            put("customCityLabel", cfg.customCityLabel)
            put("dhikrText", cfg.dhikrText)
            put("clockFormatOverride", cfg.clockFormatOverride)
            put("customExtraItems", extrasArr)
        }
    }

    private fun widgetConfigFromJson(obj: JSONObject, fallback: WidgetCustomConfig): WidgetCustomConfig {
        val extras = mutableListOf<String>()
        val arr = obj.optJSONArray("customExtraItems")
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val item = arr.optString(i, "").trim()
                if (item.isNotEmpty()) extras.add(item)
            }
        }
        return WidgetCustomConfig(
            theme = obj.optString("theme", fallback.theme),
            bgColorHex = obj.optLong("bgColorHex", fallback.bgColorHex),
            bgAlphaPercent = obj.optInt("bgAlphaPercent", fallback.bgAlphaPercent).coerceIn(20, 100),
            cardCornerDp = obj.optInt("cardCornerDp", fallback.cardCornerDp).coerceIn(0, 32),
            accentHex = obj.optLong("accentHex", fallback.accentHex),
            textPrimaryHex = obj.optLong("textPrimaryHex", fallback.textPrimaryHex),
            textSecondaryHex = obj.optLong("textSecondaryHex", fallback.textSecondaryHex),
            fontScale = obj.optDouble("fontScale", fallback.fontScale.toDouble()).toFloat().coerceIn(0.8f, 1.3f),
            showCountdown = obj.optBoolean("showCountdown", fallback.showCountdown),
            showNextPrayer = obj.optBoolean("showNextPrayer", fallback.showNextPrayer),
            showClock = obj.optBoolean("showClock", fallback.showClock),
            showHijriDate = obj.optBoolean("showHijriDate", fallback.showHijriDate),
            showGregorianDate = obj.optBoolean("showGregorianDate", fallback.showGregorianDate),
            showLocation = obj.optBoolean("showLocation", fallback.showLocation),
            showTemperature = obj.optBoolean("showTemperature", fallback.showTemperature),
            showPrayersRow = obj.optBoolean("showPrayersRow", fallback.showPrayersRow),
            showFajr = obj.optBoolean("showFajr", fallback.showFajr),
            showSunrise = obj.optBoolean("showSunrise", fallback.showSunrise),
            showDhuhr = obj.optBoolean("showDhuhr", fallback.showDhuhr),
            showAsr = obj.optBoolean("showAsr", fallback.showAsr),
            showMaghrib = obj.optBoolean("showMaghrib", fallback.showMaghrib),
            showIsha = obj.optBoolean("showIsha", fallback.showIsha),
            showDhikr = obj.optBoolean("showDhikr", fallback.showDhikr),
            customCityLabel = obj.optString("customCityLabel", fallback.customCityLabel),
            dhikrText = obj.optString("dhikrText", fallback.dhikrText),
            clockFormatOverride = obj.optString("clockFormatOverride", fallback.clockFormatOverride),
            customExtraItems = extras
        )
    }

    private fun loadAllWidgetConfigs(): Map<Int, WidgetCustomConfig> {
        val result = mutableMapOf<Int, WidgetCustomConfig>()
        for (slot in 1..5) {
            val defaultCfg = if (slot == 1) loadWidgetConfig() else defaultWidgetConfigForSlot(slot)
            val jsonRaw = prefs.getString("widget_slot_json_$slot", null)
            result[slot] = if (jsonRaw != null) {
                try {
                    widgetConfigFromJson(JSONObject(jsonRaw), defaultCfg)
                } catch (_: Exception) {
                    defaultCfg
                }
            } else {
                defaultCfg
            }
        }
        return result
    }

    fun getWidgetConfigForSlot(slot: Int): WidgetCustomConfig {
        val s = slot.coerceIn(1, 5)
        return _widgetConfigsMap.value[s] ?: defaultWidgetConfigForSlot(s)
    }

    fun saveWidgetConfigForSlot(slot: Int, config: WidgetCustomConfig) {
        val s = slot.coerceIn(1, 5)
        val normalized = config.copy(
            bgAlphaPercent = config.bgAlphaPercent.coerceIn(20, 100),
            cardCornerDp = config.cardCornerDp.coerceIn(0, 32),
            fontScale = config.fontScale.coerceIn(0.8f, 1.3f)
        )
        prefs.edit().putString("widget_slot_json_$s", widgetConfigToJson(normalized).toString()).apply()
        val updated = _widgetConfigsMap.value.toMutableMap()
        updated[s] = normalized
        _widgetConfigsMap.value = updated
        if (s == 1) {
            saveFullWidgetConfig(normalized, skipLegacyAccent = true)
        } else {
            try {
                com.example.widget.PrayerAppWidgetProvider.updateAllWidgets(context)
            } catch (_: Exception) {}
        }
    }

    fun resetWidgetConfigForSlot(slot: Int) {
        val s = slot.coerceIn(1, 5)
        val defaultCfg = defaultWidgetConfigForSlot(s)
        saveWidgetConfigForSlot(s, defaultCfg)
    }

    private fun loadWidgetConfig(): WidgetCustomConfig {
        val slot1Json = prefs.getString("widget_slot_json_1", null)
        if (slot1Json != null) {
            try {
                return widgetConfigFromJson(JSONObject(slot1Json), WidgetCustomConfig())
            } catch (_: Exception) {}
        }
        val theme = prefs.getString("widget_theme", "charcoal_teal") ?: "charcoal_teal"
        val defaultBg = when (theme) {
            "kaaba" -> 0xFF14171DL
            "glass" -> 0xFF111827L
            "midnight" -> 0xFF0F172AL
            "desert" -> 0xFF2B1D12L
            "emerald" -> 0xFF064E3BL
            "forest" -> 0xFF1A2819L
            else -> 0xFF0E1311L
        }
        val legacyTransparent = prefs.getBoolean("widget_transparent", false)
        val defaultAlpha = if (legacyTransparent) 55 else 95
        val accentName = prefs.getString("widget_accent", "teal") ?: "teal"
        val defaultAccent = when (accentName) {
            "emerald" -> 0xFF10B981L
            "gold" -> 0xFFD4AF37L
            "cyan" -> 0xFF38BDF8L
            "orange" -> 0xFFF59E0BL
            else -> 0xFF14B8A6L
        }
        return WidgetCustomConfig(
            theme = theme,
            bgColorHex = prefs.getLong("w_bg_color_hex", defaultBg),
            bgAlphaPercent = prefs.getInt("w_bg_alpha_pct", defaultAlpha),
            cardCornerDp = prefs.getInt("widget_corner", 20),
            accentHex = prefs.getLong("w_accent_hex", defaultAccent),
            textPrimaryHex = prefs.getLong("w_text_primary_hex", 0xFFFFFFFFL),
            textSecondaryHex = prefs.getLong("w_text_secondary_hex", 0xFFD1D5DBL),
            fontScale = prefs.getFloat("w_font_scale", 1.0f),
            showCountdown = prefs.getBoolean("widget_countdown", true),
            showNextPrayer = prefs.getBoolean("w_show_next_prayer", true),
            showClock = prefs.getBoolean("w_show_clock", true),
            showHijriDate = prefs.getBoolean("w_show_hijri", true),
            showGregorianDate = prefs.getBoolean("w_show_gregorian", true),
            showLocation = prefs.getBoolean("w_show_location", true),
            showTemperature = prefs.getBoolean("widget_show_temp", true),
            showPrayersRow = prefs.getBoolean("w_show_prayers_row", true),
            showFajr = prefs.getBoolean("w_show_fajr", true),
            showSunrise = prefs.getBoolean("w_show_sunrise", true),
            showDhuhr = prefs.getBoolean("w_show_dhuhr", true),
            showAsr = prefs.getBoolean("w_show_asr", true),
            showMaghrib = prefs.getBoolean("w_show_maghrib", true),
            showIsha = prefs.getBoolean("w_show_isha", true),
            showDhikr = prefs.getBoolean("w_show_dhikr", true),
            customCityLabel = prefs.getString("w_custom_city", "") ?: "",
            dhikrText = prefs.getString("widget_dhikr", "سبحان الله العظيم") ?: "سبحان الله العظيم",
            clockFormatOverride = prefs.getString("w_clock_format", "auto") ?: "auto"
        )
    }

    fun saveFullWidgetConfig(config: WidgetCustomConfig, skipLegacyAccent: Boolean = false) {
        val normalized = config.copy(
            bgAlphaPercent = config.bgAlphaPercent.coerceIn(20, 100),
            cardCornerDp = config.cardCornerDp.coerceIn(0, 32),
            fontScale = config.fontScale.coerceIn(0.8f, 1.3f)
        )
        prefs.edit()
            .putString("widget_slot_json_1", widgetConfigToJson(normalized).toString())
            .putString("widget_theme", normalized.theme)
            .putLong("w_bg_color_hex", normalized.bgColorHex)
            .putInt("w_bg_alpha_pct", normalized.bgAlphaPercent)
            .putInt("widget_corner", normalized.cardCornerDp)
            .putBoolean("widget_transparent", normalized.bgAlphaPercent < 80)
            .putLong("w_accent_hex", normalized.accentHex)
            .putLong("w_text_primary_hex", normalized.textPrimaryHex)
            .putLong("w_text_secondary_hex", normalized.textSecondaryHex)
            .putFloat("w_font_scale", normalized.fontScale)
            .putBoolean("widget_countdown", normalized.showCountdown)
            .putBoolean("w_show_next_prayer", normalized.showNextPrayer)
            .putBoolean("w_show_clock", normalized.showClock)
            .putBoolean("w_show_hijri", normalized.showHijriDate)
            .putBoolean("w_show_gregorian", normalized.showGregorianDate)
            .putBoolean("w_show_location", normalized.showLocation)
            .putBoolean("widget_show_temp", normalized.showTemperature)
            .putBoolean("w_show_prayers_row", normalized.showPrayersRow)
            .putBoolean("w_show_fajr", normalized.showFajr)
            .putBoolean("w_show_sunrise", normalized.showSunrise)
            .putBoolean("w_show_dhuhr", normalized.showDhuhr)
            .putBoolean("w_show_asr", normalized.showAsr)
            .putBoolean("w_show_maghrib", normalized.showMaghrib)
            .putBoolean("w_show_isha", normalized.showIsha)
            .putBoolean("w_show_dhikr", normalized.showDhikr)
            .putString("w_custom_city", normalized.customCityLabel)
            .putString("widget_dhikr", normalized.dhikrText)
            .putString("w_clock_format", normalized.clockFormatOverride)
            .apply()

        _widgetTheme.value = normalized.theme
        _widgetCardCorner.value = normalized.cardCornerDp
        _widgetTransparentBg.value = normalized.bgAlphaPercent < 80
        _widgetShowCountdown.value = normalized.showCountdown
        _widgetShowTemperature.value = normalized.showTemperature
        _widgetDhikr.value = normalized.dhikrText
        if (!skipLegacyAccent) {
            val accentKey = when (normalized.accentHex) {
                0xFF10B981L -> "emerald"
                0xFFD4AF37L -> "gold"
                0xFF38BDF8L -> "cyan"
                0xFF14B8A6L -> "teal"
                else -> "orange"
            }
            prefs.edit().putString("widget_accent", accentKey).apply()
            _widgetAccentColor.value = accentKey
        }
        _widgetConfig.value = normalized
        val mapUpdated = _widgetConfigsMap.value.toMutableMap()
        mapUpdated[1] = normalized
        _widgetConfigsMap.value = mapUpdated
        try {
            com.example.widget.PrayerAppWidgetProvider.updateAllWidgets(context)
        } catch (_: Exception) {}
    }

    fun resetWidgetConfig() {
        val defaultConfig = WidgetCustomConfig()
        prefs.edit().putString("widget_accent", "teal").apply()
        _widgetAccentColor.value = "teal"
        saveFullWidgetConfig(defaultConfig, skipLegacyAccent = true)
    }

    private fun paletteToJson(p: AppColorPalette): JSONObject {
        return JSONObject().apply {
            put("id", p.id)
            put("nameAr", p.nameAr)
            put("primaryHex", p.primaryHex)
            put("accentHex", p.accentHex)
            put("backgroundHex", p.backgroundHex)
            put("surfaceHex", p.surfaceHex)
            put("cardHex", p.cardHex)
            put("textPrimaryHex", p.textPrimaryHex)
            put("isCustom", p.isCustom)
        }
    }

    private fun paletteFromJson(obj: JSONObject): AppColorPalette? {
        return try {
            AppColorPalette(
                id = obj.getString("id"),
                nameAr = obj.getString("nameAr"),
                primaryHex = obj.getLong("primaryHex"),
                accentHex = obj.getLong("accentHex"),
                backgroundHex = obj.getLong("backgroundHex"),
                surfaceHex = obj.getLong("surfaceHex"),
                cardHex = obj.getLong("cardHex"),
                textPrimaryHex = obj.getLong("textPrimaryHex"),
                isCustom = obj.optBoolean("isCustom", false)
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun loadActiveColorPalette(): AppColorPalette {
        val raw = prefs.getString("active_color_palette_json", null) ?: return PresetAppPalettes.defaultEmerald
        return try {
            paletteFromJson(JSONObject(raw)) ?: PresetAppPalettes.defaultEmerald
        } catch (_: Exception) {
            PresetAppPalettes.defaultEmerald
        }
    }

    private fun loadCustomColorPalettes(): List<AppColorPalette> {
        val raw = prefs.getString("custom_color_palettes_json", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<AppColorPalette>()
            for (i in 0 until arr.length()) {
                paletteFromJson(arr.getJSONObject(i))?.let { list.add(it) }
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun persistCustomPalettes(list: List<AppColorPalette>) {
        val arr = JSONArray()
        list.forEach { arr.put(paletteToJson(it)) }
        prefs.edit().putString("custom_color_palettes_json", arr.toString()).apply()
        _savedColorPalettes.value = list
    }

    fun applyColorPalette(palette: AppColorPalette) {
        prefs.edit().putString("active_color_palette_json", paletteToJson(palette).toString()).apply()
        _activeColorPalette.value = palette
        if (palette.isCustom) {
            val current = _savedColorPalettes.value.toMutableList()
            val idx = current.indexOfFirst { it.id == palette.id }
            if (idx >= 0) current[idx] = palette else current.add(palette)
            persistCustomPalettes(current)
        }
    }

    fun saveCustomColorPalette(palette: AppColorPalette, applyNow: Boolean = true) {
        val customPalette = palette.copy(isCustom = true)
        val current = _savedColorPalettes.value.toMutableList()
        val idx = current.indexOfFirst { it.id == customPalette.id }
        if (idx >= 0) current[idx] = customPalette else current.add(customPalette)
        persistCustomPalettes(current)
        if (applyNow || _activeColorPalette.value.id == customPalette.id) {
            applyColorPalette(customPalette)
        }
    }

    fun deleteCustomColorPalette(id: String) {
        val updated = _savedColorPalettes.value.filterNot { it.id == id }
        persistCustomPalettes(updated)
        if (_activeColorPalette.value.id == id) {
            applyColorPalette(PresetAppPalettes.defaultEmerald)
        }
    }

    fun resetColorPalettes() {
        applyColorPalette(PresetAppPalettes.defaultEmerald)
    }

    private fun loadEditableAppTexts(): EditableAppTexts {
        return EditableAppTexts(
            appNameTitle = prefs.getString("txt_app_name_title", "ديني") ?: "ديني",
            homeNextPrayerLabel = prefs.getString("txt_home_next_prayer", "الصلاة القادمة") ?: "الصلاة القادمة",
            homePrayersTitle = prefs.getString("txt_home_prayers_title", "مواقيت اليوم") ?: "مواقيت اليوم",
            homeGreetingText = prefs.getString("txt_home_greeting", "ألا بذكر الله تطمئن القلوب") ?: "ألا بذكر الله تطمئن القلوب",
            qiblaTitleText = prefs.getString("txt_qibla_title", "اتجاه القبلة المشرفة") ?: "اتجاه القبلة المشرفة",
            adhanHeaderTitle = prefs.getString("txt_adhan_header", "الأذان والتنبيهات") ?: "الأذان والتنبيهات"
        )
    }

    fun updateEditableAppTexts(texts: EditableAppTexts) {
        val sanitized = texts.copy(
            appNameTitle = texts.appNameTitle.trim().ifEmpty { "ديني" },
            homeNextPrayerLabel = texts.homeNextPrayerLabel.trim().ifEmpty { "الصلاة القادمة" },
            homePrayersTitle = texts.homePrayersTitle.trim().ifEmpty { "مواقيت اليوم" },
            homeGreetingText = texts.homeGreetingText.trim().ifEmpty { "ألا بذكر الله تطمئن القلوب" },
            qiblaTitleText = texts.qiblaTitleText.trim().ifEmpty { "اتجاه القبلة المشرفة" },
            adhanHeaderTitle = texts.adhanHeaderTitle.trim().ifEmpty { "الأذان والتنبيهات" }
        )
        prefs.edit()
            .putString("txt_app_name_title", sanitized.appNameTitle)
            .putString("txt_home_next_prayer", sanitized.homeNextPrayerLabel)
            .putString("txt_home_prayers_title", sanitized.homePrayersTitle)
            .putString("txt_home_greeting", sanitized.homeGreetingText)
            .putString("txt_qibla_title", sanitized.qiblaTitleText)
            .putString("txt_adhan_header", sanitized.adhanHeaderTitle)
            .apply()
        _editableAppTexts.value = sanitized
    }

    fun resetEditableAppTexts() {
        updateEditableAppTexts(EditableAppTexts())
    }

    fun setAppLanguage(lang: String) {
        prefs.edit().putString("app_language", lang).apply()
        _appLanguage.value = lang
    }

    fun setAppFontFamily(fontFamily: String) {
        prefs.edit().putString("app_font_family", fontFamily).apply()
        _appFontFamily.value = fontFamily
    }

    fun setAppFontScale(scale: Float) {
        prefs.edit().putFloat("app_font_scale", scale).apply()
        _appFontScale.value = scale
    }

    fun setTimeFormat(format: String) {
        prefs.edit().putString("time_format", format).apply()
        _timeFormat.value = format
        try {
            com.example.widget.PrayerAppWidgetProvider.updateAllWidgets(context)
        } catch (_: Exception) {}
    }

    fun setAdhanNotificationMode(mode: String) {
        val normalized = if (mode == "fullscreen") "fullscreen" else "normal"
        prefs.edit().putString("adhan_notification_mode", normalized).apply()
        _adhanNotificationMode.value = normalized
        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    /**
     * One-tap activation for the large full-screen Adhan alert, ongoing prayer
     * notification, all scheduled prayer/athkar/daily/salawat reminders and sounds,
     * and immediate background AlarmManager rescheduling.
     */
    fun enableAllBackgroundAlerts() {
        prefs.edit()
            .putString("adhan_notification_mode", "fullscreen")
            .putBoolean("ongoing_prayer_notification", true)
            .putBoolean("at_adhan_sound", true)
            .putBoolean("pre_adhan_sound", true)
            .putBoolean("adhan_reminder_sound_enabled", true)
            .putBoolean("pre_prayer_big_msg", true)
            .putBoolean("iqama_reminder", true)
            .putBoolean("post_prayer_athkar", true)
            .putBoolean("post_prayer_athkar_rem", true)
            .putBoolean("post_prayer_athkar_sound_enabled", true)
            .putBoolean("morning_athkar_rem", true)
            .putBoolean("morning_athkar_sound_enabled", true)
            .putBoolean("evening_athkar_rem", true)
            .putBoolean("evening_athkar_sound_enabled", true)
            .putBoolean("wakeup_athkar_rem", true)
            .putBoolean("wakeup_athkar_sound_enabled", true)
            .putBoolean("sleep_athkar_rem", true)
            .putBoolean("sleep_athkar_sound_enabled", true)
            .putBoolean("daily_ayah_rem", true)
            .putBoolean("daily_hadith_rem", true)
            .putBoolean("daily_quote_rem", true)
            .putBoolean("daily_wisdom_rem", true)
            .putBoolean("salawat_enabled", true)
            .apply()

        _adhanNotificationMode.value = "fullscreen"
        _ongoingPrayerNotification.value = true
        _atAdhanSoundEnabled.value = true
        _preAdhanSoundEnabled.value = true
        _adhanReminderSoundEnabled.value = true
        _prePrayerBigMessage.value = true
        _iqamaReminderEnabled.value = true
        _postPrayerAthkarEnabled.value = true
        _postPrayerAthkarReminder.value = true
        _postPrayerAudioEnabled.value = true
        _morningAthkarReminder.value = true
        _morningAthkarSoundEnabled.value = true
        _eveningAthkarReminder.value = true
        _eveningAthkarSoundEnabled.value = true
        _wakeupAthkarReminder.value = true
        _wakeupAthkarSoundEnabled.value = true
        _sleepAthkarReminder.value = true
        _sleepAthkarSoundEnabled.value = true
        _dailyAyahReminderEnabled.value = true
        _dailyHadithReminderEnabled.value = true
        _dailyQuoteReminderEnabled.value = true
        _dailyWisdomReminderEnabled.value = true
        _salawatReminderEnabled.value = true
        perPrayerAlertStore.syncGlobalPreAdhanEnabledAndMinutes(true, _preAdhanMinutes.value)
        perPrayerAlertStore.syncGlobalIqama(true, _iqamaMinutesAfter.value, _iqamaSoundType.value)

        try {
            com.example.data.services.ReminderAlarmScheduler.rescheduleFromPreferences(context)
        } catch (_: Exception) {
        }
    }

    fun setAdhanWindowVisualMode(mode: String) {
        val normalized = when (mode) {
            "video", "static", "animated" -> mode
            else -> "animated"
        }
        prefs.edit().putString("adhan_window_visual_mode", normalized).apply()
        _adhanWindowVisualMode.value = normalized
    }

    fun setAdhanWindowScene(scene: String) {
        val normalized = when (scene) {
            "auto", "twilight_mosque", "kaaba_night", "emerald_lantern", "minarets_sunset" -> scene
            else -> "auto"
        }
        prefs.edit().putString("adhan_window_scene", normalized).apply()
        _adhanWindowScene.value = normalized
    }

    fun setAdhanTextScale(scale: Float) {
        val clamped = scale.coerceIn(0.6f, 1.6f)
        prefs.edit().putFloat("adhan_text_scale", clamped).apply()
        _adhanTextScale.value = clamped
    }

    fun setAdhanTextColorHex(colorHex: Long) {
        prefs.edit().putLong("adhan_text_color_hex", colorHex).apply()
        _adhanTextColorHex.value = colorHex
    }

    fun setAdhanTextOffset(offsetX: Float, offsetY: Float) {
        val clampedX = offsetX.coerceIn(-160f, 160f)
        val clampedY = offsetY.coerceIn(-220f, 220f)
        prefs.edit()
            .putFloat("adhan_text_offset_x", clampedX)
            .putFloat("adhan_text_offset_y", clampedY)
            .apply()
        _adhanTextOffsetX.value = clampedX
        _adhanTextOffsetY.value = clampedY
    }

    fun resetAdhanTextStyle() {
        prefs.edit()
            .putFloat("adhan_text_scale", 1.0f)
            .putLong("adhan_text_color_hex", 0xFFFFFFFFL)
            .putFloat("adhan_text_offset_x", 0f)
            .putFloat("adhan_text_offset_y", 0f)
            .apply()
        _adhanTextScale.value = 1.0f
        _adhanTextColorHex.value = 0xFFFFFFFFL
        _adhanTextOffsetX.value = 0f
        _adhanTextOffsetY.value = 0f
    }

    fun setAdhanCustomMedia(path: String, mediaType: String) {
        val normalizedType = when (mediaType.lowercase()) {
            "video", "gif", "image" -> mediaType.lowercase()
            else -> "image"
        }
        prefs.edit()
            .putString("adhan_custom_media_path", path)
            .putString("adhan_custom_media_type", normalizedType)
            .apply()
        _adhanCustomMediaPath.value = path
        _adhanCustomMediaType.value = normalizedType
    }

    fun clearAdhanCustomMedia() {
        val oldPath = _adhanCustomMediaPath.value
        if (oldPath.isNotBlank()) {
            runCatching { java.io.File(oldPath).delete() }
        }
        prefs.edit()
            .remove("adhan_custom_media_path")
            .remove("adhan_custom_media_type")
            .apply()
        _adhanCustomMediaPath.value = ""
        _adhanCustomMediaType.value = ""
    }

    fun setAppCustomBgPath(path: String) {
        prefs.edit()
            .putString("app_custom_bg_path", path)
            .putString("bg_theme", "custom_phone")
            .apply()
        _appCustomBgPath.value = path
        _appBackgroundTheme.value = "custom_phone"
    }

    fun clearAppCustomBgPath() {
        val oldPath = _appCustomBgPath.value
        if (oldPath.isNotBlank()) {
            runCatching { java.io.File(oldPath).delete() }
        }
        prefs.edit().remove("app_custom_bg_path").apply()
        _appCustomBgPath.value = ""
        if (_appBackgroundTheme.value == "custom_phone") {
            setAppBackgroundTheme("emerald")
        }
    }

    fun setWuduCustomVideoPath(path: String) {
        prefs.edit().putString("wudu_custom_video_path", path).apply()
        _wuduCustomVideoPath.value = path
    }

    fun clearWuduCustomVideoPath() {
        val oldPath = _wuduCustomVideoPath.value
        if (oldPath.isNotBlank()) {
            runCatching { java.io.File(oldPath).delete() }
        }
        prefs.edit().remove("wudu_custom_video_path").apply()
        _wuduCustomVideoPath.value = ""
    }

    private fun loadWuduMethodSteps(): List<WuduMethodStep> {
        val raw = prefs.getString("wudu_method_steps_json", null)
        if (raw.isNullOrBlank()) return WuduData.methodSteps
        return try {
            val arr = JSONArray(raw)
            val parsed = mutableListOf<WuduMethodStep>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                parsed.add(
                    WuduMethodStep(
                        id = obj.optString("id", "wudu_step_custom_$i"),
                        stepNumber = obj.optInt("stepNumber", i + 1),
                        titleAr = obj.optString("titleAr", ""),
                        shortBadgeAr = obj.optString("shortBadgeAr", "خطوة"),
                        repeatCount = obj.optInt("repeatCount", 1).coerceIn(1, 10),
                        isPillar = obj.optBoolean("isPillar", false),
                        instructionAr = obj.optString("instructionAr", ""),
                        tipAr = obj.optString("tipAr", ""),
                        durationMillis = obj.optLong("durationMillis", 5_500L).coerceIn(2_500L, 20_000L),
                        visualKey = obj.optString("visualKey", "hands")
                    )
                )
            }
            parsed
        } catch (_: Exception) {
            WuduData.methodSteps
        }
    }

    private fun persistWuduMethodSteps(list: List<WuduMethodStep>) {
        val normalized = list.mapIndexed { idx, s -> s.copy(stepNumber = idx + 1) }
        val arr = JSONArray()
        normalized.forEach { s ->
            arr.put(JSONObject().apply {
                put("id", s.id)
                put("stepNumber", s.stepNumber)
                put("titleAr", s.titleAr)
                put("shortBadgeAr", s.shortBadgeAr)
                put("repeatCount", s.repeatCount)
                put("isPillar", s.isPillar)
                put("instructionAr", s.instructionAr)
                put("tipAr", s.tipAr)
                put("durationMillis", s.durationMillis)
                put("visualKey", s.visualKey)
            })
        }
        prefs.edit().putString("wudu_method_steps_json", arr.toString()).apply()
        _wuduMethodSteps.value = normalized
    }

    fun upsertWuduMethodStep(step: WuduMethodStep) {
        val current = _wuduMethodSteps.value.toMutableList()
        val idx = current.indexOfFirst { it.id == step.id }
        if (idx >= 0) current[idx] = step else current.add(step)
        persistWuduMethodSteps(current)
    }

    fun deleteWuduMethodStep(stepId: String) {
        persistWuduMethodSteps(_wuduMethodSteps.value.filterNot { it.id == stepId })
    }

    fun resetWuduMethodSteps() {
        prefs.edit().remove("wudu_method_steps_json").apply()
        _wuduMethodSteps.value = WuduData.methodSteps
    }

    private fun loadWuduKnowledgeItems(): List<WuduKnowledgeItem> {
        val raw = prefs.getString("wudu_knowledge_items_json", null)
        if (raw.isNullOrBlank()) return WuduData.knowledgeItems
        return try {
            val arr = JSONArray(raw)
            val parsed = mutableListOf<WuduKnowledgeItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val secName = obj.optString("section", WuduSectionType.CONDITIONS.name)
                val sec = WuduSectionType.entries.find { it.name == secName } ?: WuduSectionType.CONDITIONS
                parsed.add(
                    WuduKnowledgeItem(
                        id = obj.optString("id", "wk_custom_$i"),
                        orderNumber = obj.optInt("orderNumber", i + 1),
                        section = sec,
                        titleAr = obj.optString("titleAr", ""),
                        badgeAr = obj.optString("badgeAr", "معلومة"),
                        summaryAr = obj.optString("summaryAr", ""),
                        detailsAr = obj.optString("detailsAr", ""),
                        evidenceAr = obj.optString("evidenceAr", ""),
                        isEssential = obj.optBoolean("isEssential", false)
                    )
                )
            }
            parsed
        } catch (_: Exception) {
            WuduData.knowledgeItems
        }
    }

    private fun persistWuduKnowledgeItems(list: List<WuduKnowledgeItem>) {
        val counters = mutableMapOf<WuduSectionType, Int>()
        val normalized = list.map { item ->
            val next = (counters[item.section] ?: 0) + 1
            counters[item.section] = next
            item.copy(orderNumber = next)
        }
        val arr = JSONArray()
        normalized.forEach { item ->
            arr.put(JSONObject().apply {
                put("id", item.id)
                put("orderNumber", item.orderNumber)
                put("section", item.section.name)
                put("titleAr", item.titleAr)
                put("badgeAr", item.badgeAr)
                put("summaryAr", item.summaryAr)
                put("detailsAr", item.detailsAr)
                put("evidenceAr", item.evidenceAr)
                put("isEssential", item.isEssential)
            })
        }
        prefs.edit().putString("wudu_knowledge_items_json", arr.toString()).apply()
        _wuduKnowledgeItems.value = normalized
    }

    fun upsertWuduKnowledgeItem(item: WuduKnowledgeItem) {
        val current = _wuduKnowledgeItems.value.toMutableList()
        val idx = current.indexOfFirst { it.id == item.id }
        if (idx >= 0) current[idx] = item else current.add(item)
        persistWuduKnowledgeItems(current)
    }

    fun deleteWuduKnowledgeItem(itemId: String) {
        persistWuduKnowledgeItems(_wuduKnowledgeItems.value.filterNot { it.id == itemId })
    }

    fun resetWuduKnowledgeItems() {
        prefs.edit().remove("wudu_knowledge_items_json").apply()
        _wuduKnowledgeItems.value = WuduData.knowledgeItems
    }

    fun setQuranReaderMode(mode: String) {
        val normalized = if (mode == "mushaf") "mushaf" else "cards"
        prefs.edit().putString("quran_reader_mode", normalized).apply()
        _quranReaderMode.value = normalized
    }

    fun setDailyInspirationSettings(
        ayahEnabled: Boolean = _dailyAyahReminderEnabled.value,
        quoteEnabled: Boolean = _dailyQuoteReminderEnabled.value,
        wisdomEnabled: Boolean = _dailyWisdomReminderEnabled.value,
        hadithEnabled: Boolean = _dailyHadithReminderEnabled.value,
        time: String = _dailyInspirationTime.value
    ) {
        val timeChanged = time != _dailyInspirationTime.value
        val editor = prefs.edit()
            .putBoolean("daily_ayah_rem", ayahEnabled)
            .putBoolean("daily_quote_rem", quoteEnabled)
            .putBoolean("daily_wisdom_rem", wisdomEnabled)
            .putBoolean("daily_hadith_rem", hadithEnabled)
            .putString("daily_inspiration_time", time)
        if (timeChanged) {
            editor
                .putString("daily_ayah_time", time)
                .putString("daily_quote_time", time)
                .putString("daily_wisdom_time", time)
                .putString("daily_hadith_time", time)
        }
        editor.apply()
        _dailyAyahReminderEnabled.value = ayahEnabled
        _dailyQuoteReminderEnabled.value = quoteEnabled
        _dailyWisdomReminderEnabled.value = wisdomEnabled
        _dailyHadithReminderEnabled.value = hadithEnabled
        _dailyInspirationTime.value = time
        if (timeChanged) {
            _dailyAyahTime.value = time
            _dailyQuoteTime.value = time
            _dailyWisdomTime.value = time
            _dailyHadithTime.value = time
        }
    }

    fun setDailyInspirationTypeTime(typeId: String, time: String) {
        val normalized = time.trim()
        when (typeId) {
            "ayah" -> {
                prefs.edit().putString("daily_ayah_time", normalized).apply()
                _dailyAyahTime.value = normalized
            }
            "quote" -> {
                prefs.edit().putString("daily_quote_time", normalized).apply()
                _dailyQuoteTime.value = normalized
            }
            "wisdom" -> {
                prefs.edit().putString("daily_wisdom_time", normalized).apply()
                _dailyWisdomTime.value = normalized
            }
            "hadith" -> {
                prefs.edit().putString("daily_hadith_time", normalized).apply()
                _dailyHadithTime.value = normalized
            }
        }
    }

    fun setSleepAthkarSettings(enabled: Boolean, time: String) {
        prefs.edit()
            .putBoolean("sleep_athkar_rem", enabled)
            .putString("sleep_athkar_time", time)
            .apply()
        _sleepAthkarReminder.value = enabled
        _sleepAthkarTime.value = time
    }

    fun setSleepAthkarSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("sleep_athkar_sound_enabled", enabled).apply()
        _sleepAthkarSoundEnabled.value = enabled
    }

    fun setSleepAthkarSound(soundId: String) {
        val cleaned = AlertSoundsCatalog.normalizeSoundId(soundId, "raw_adhan_fajr_khashi")
        prefs.edit().putString("sleep_athkar_sound", cleaned).apply()
        _sleepAthkarSound.value = cleaned
    }

    fun setWakeupAthkarSettings(enabled: Boolean, time: String) {
        prefs.edit()
            .putBoolean("wakeup_athkar_rem", enabled)
            .putString("wakeup_athkar_time", time)
            .apply()
        _wakeupAthkarReminder.value = enabled
        _wakeupAthkarTime.value = time
    }

    fun setWakeupAthkarSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("wakeup_athkar_sound_enabled", enabled).apply()
        _wakeupAthkarSoundEnabled.value = enabled
    }

    fun setWakeupAthkarSound(soundId: String) {
        val cleaned = AlertSoundsCatalog.normalizeSoundId(soundId, "raw_athkar_wakeup")
        prefs.edit().putString("wakeup_athkar_sound", cleaned).apply()
        _wakeupAthkarSound.value = cleaned
    }

    private fun loadIntSet(key: String): Set<Int> {
        val raw = prefs.getString(key, "") ?: ""
        if (raw.isBlank()) return emptySet()
        return raw.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }

    private fun saveIntSet(key: String, set: Set<Int>) {
        prefs.edit().putString(key, set.sorted().joinToString(",")).apply()
    }

    private fun loadStringSet(key: String): Set<String> {
        return prefs.getStringSet(key, emptySet())?.toSet() ?: emptySet()
    }

    fun markHajjStepRead(stepId: Int) {
        val updated = _hajjReadSteps.value + stepId
        saveIntSet("hajj_read_steps", updated)
        _hajjReadSteps.value = updated
        prefs.edit().putInt("last_hajj_step", stepId).putString("last_guide_type", "hajj").apply()
        _lastHajjStep.value = stepId
        _lastGuideType.value = "hajj"
    }

    fun markUmrahStepRead(stepId: Int) {
        val updated = _umrahReadSteps.value + stepId
        saveIntSet("umrah_read_steps", updated)
        _umrahReadSteps.value = updated
        prefs.edit().putInt("last_umrah_step", stepId).putString("last_guide_type", "umrah").apply()
        _lastUmrahStep.value = stepId
        _lastGuideType.value = "umrah"
    }

    fun togglePackingItem(itemId: String) {
        val current = _hajjPackingChecked.value.toMutableSet()
        if (itemId in current) current.remove(itemId) else current.add(itemId)
        prefs.edit().putStringSet("hajj_packing_checked", current).apply()
        _hajjPackingChecked.value = current.toSet()
    }

    fun setTawafLapCount(count: Int) {
        val clamped = count.coerceIn(0, 7)
        prefs.edit().putInt("tawaf_lap_count", clamped).apply()
        _tawafLapCount.value = clamped
    }

    fun setSaiLapCount(count: Int) {
        val clamped = count.coerceIn(0, 7)
        prefs.edit().putInt("sai_lap_count", clamped).apply()
        _saiLapCount.value = clamped
    }

    // Immersive & Sheet Audio Reader Preferences (القارئ الصوتي والمشغل والخلفيات)
    private val _readerVoiceId = MutableStateFlow(
        prefs.getString("reader_voice_id", com.example.data.models.ReaderVoicesCatalog.DEFAULT_VOICE_ID)
            ?.takeIf {
                it.isNotBlank() &&
                    it != "abdelaziz_suhaim" &&
                    it != "badr_alnufais" &&
                    it != "hamad_durayhim" &&
                    !it.startsWith("narrator_")
            }
            ?: com.example.data.models.ReaderVoicesCatalog.DEFAULT_VOICE_ID
    )
    val readerVoiceId: StateFlow<String> = _readerVoiceId.asStateFlow()

    private val _readerSpeechSpeed = MutableStateFlow(prefs.getFloat("reader_speech_speed", 1.0f))
    val readerSpeechSpeed: StateFlow<Float> = _readerSpeechSpeed.asStateFlow()

    private val _readerBackgroundId = MutableStateFlow(
        prefs.getString("reader_background_id", com.example.data.models.ReaderBackgroundsCatalog.DEFAULT_BACKGROUND_ID)
            ?: com.example.data.models.ReaderBackgroundsCatalog.DEFAULT_BACKGROUND_ID
    )
    val readerBackgroundId: StateFlow<String> = _readerBackgroundId.asStateFlow()

    private val _readerCustomBgPath = MutableStateFlow(prefs.getString("reader_custom_bg_path", "") ?: "")
    val readerCustomBgPath: StateFlow<String> = _readerCustomBgPath.asStateFlow()

    private val _readerImmersiveMode = MutableStateFlow(prefs.getBoolean("reader_immersive_mode", false))
    val readerImmersiveMode: StateFlow<Boolean> = _readerImmersiveMode.asStateFlow()

    private val _readerBackgroundPlayEnabled = MutableStateFlow(prefs.getBoolean("reader_bg_play_enabled", true))
    val readerBackgroundPlayEnabled: StateFlow<Boolean> = _readerBackgroundPlayEnabled.asStateFlow()

    fun setReaderVoiceId(voiceId: String) {
        val cleaned = voiceId
            .takeIf {
                it.isNotBlank() &&
                    it != "abdelaziz_suhaim" &&
                    it != "badr_alnufais" &&
                    it != "hamad_durayhim" &&
                    !it.startsWith("narrator_")
            }
            ?: com.example.data.models.ReaderVoicesCatalog.DEFAULT_VOICE_ID
        prefs.edit().putString("reader_voice_id", cleaned).apply()
        _readerVoiceId.value = cleaned
    }

    fun setReaderSpeechSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.75f, 1.5f)
        prefs.edit().putFloat("reader_speech_speed", clamped).apply()
        _readerSpeechSpeed.value = clamped
    }

    fun setReaderBackgroundId(backgroundId: String) {
        val cleaned = backgroundId.ifBlank { com.example.data.models.ReaderBackgroundsCatalog.DEFAULT_BACKGROUND_ID }
        prefs.edit().putString("reader_background_id", cleaned).apply()
        _readerBackgroundId.value = cleaned
    }

    fun setReaderCustomBgPath(filePath: String) {
        prefs.edit()
            .putString("reader_custom_bg_path", filePath)
            .putString("reader_background_id", com.example.data.models.ReaderBackgroundsCatalog.CUSTOM_PHOTO_ID)
            .apply()
        _readerCustomBgPath.value = filePath
        _readerBackgroundId.value = com.example.data.models.ReaderBackgroundsCatalog.CUSTOM_PHOTO_ID
    }

    fun setReaderImmersiveMode(immersive: Boolean) {
        prefs.edit().putBoolean("reader_immersive_mode", immersive).apply()
        _readerImmersiveMode.value = immersive
    }

    fun setReaderBackgroundPlayEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("reader_bg_play_enabled", enabled).apply()
        _readerBackgroundPlayEnabled.value = enabled
    }

    private val _readerFontFamily = MutableStateFlow(
        prefs.getString("reader_font_family", com.example.data.models.ReaderFontsCatalog.DEFAULT_FONT_ID)
            ?.takeIf { it.isNotBlank() }
            ?: com.example.data.models.ReaderFontsCatalog.DEFAULT_FONT_ID
    )
    val readerFontFamily: StateFlow<String> = _readerFontFamily.asStateFlow()

    private val _readerFontSizeDelta = MutableStateFlow(
        prefs.getInt("reader_font_size_delta", 0).coerceIn(-4, 12)
    )
    val readerFontSizeDelta: StateFlow<Int> = _readerFontSizeDelta.asStateFlow()

    fun setReaderFontFamily(fontId: String) {
        val cleaned = fontId.ifBlank { com.example.data.models.ReaderFontsCatalog.DEFAULT_FONT_ID }
        prefs.edit().putString("reader_font_family", cleaned).apply()
        _readerFontFamily.value = cleaned
    }

    fun setReaderFontSizeDelta(delta: Int) {
        val clamped = delta.coerceIn(-4, 12)
        prefs.edit().putInt("reader_font_size_delta", clamped).apply()
        _readerFontSizeDelta.value = clamped
    }

    // Home Screen Hero Banner Image Customization (الكعبة / المسجد النبوي / المسجد الأقصى / ملف مخصص)
    private val _homeHeroBannerType = MutableStateFlow(
        normalizeHeroBannerType(prefs.getString("home_hero_banner_type", "kaaba"))
    )
    val homeHeroBannerType: StateFlow<String> = _homeHeroBannerType.asStateFlow()

    private val _homeHeroCustomPath = MutableStateFlow(
        prefs.getString("home_hero_custom_path", "") ?: ""
    )
    val homeHeroCustomPath: StateFlow<String> = _homeHeroCustomPath.asStateFlow()

    fun setHomeHeroBannerType(type: String) {
        val cleaned = normalizeHeroBannerType(type)
        prefs.edit().putString("home_hero_banner_type", cleaned).apply()
        _homeHeroBannerType.value = cleaned
    }

    fun setHomeHeroCustomPath(filePath: String) {
        val cleanedPath = filePath.trim()
        if (cleanedPath.isBlank()) {
            prefs.edit()
                .putString("home_hero_custom_path", "")
                .putString("home_hero_banner_type", "kaaba")
                .apply()
            _homeHeroCustomPath.value = ""
            _homeHeroBannerType.value = "kaaba"
        } else {
            prefs.edit()
                .putString("home_hero_custom_path", cleanedPath)
                .putString("home_hero_banner_type", "custom_file")
                .apply()
            _homeHeroCustomPath.value = cleanedPath
            _homeHeroBannerType.value = "custom_file"
        }
    }

    private fun normalizeHeroBannerType(type: String?): String = when (type?.trim()?.lowercase()) {
        "nabawi", "aqsa", "custom_file" -> type.trim().lowercase()
        else -> "kaaba"
    }

    // Signs of the Hour Custom Photo/Video Media per Sign
    private val _customSignsMedia = MutableStateFlow(loadCustomSignsMedia())
    val customSignsMedia: StateFlow<Map<String, CustomSignMedia>> = _customSignsMedia.asStateFlow()

    private fun loadCustomSignsMedia(): Map<String, CustomSignMedia> {
        val raw = prefs.getString("custom_signs_media_json", null)
        return CustomSignMediaSerializer.decodeMap(raw)
    }

    fun setCustomSignMedia(signId: String, filePath: String, isVideo: Boolean) {
        if (signId.isBlank() || filePath.isBlank()) return
        val current = _customSignsMedia.value.toMutableMap()
        val previous = current[signId]
        if (previous != null && previous.path != filePath) {
            runCatching {
                val oldFile = java.io.File(previous.path)
                if (oldFile.exists() && oldFile.absolutePath.contains("signs_media")) {
                    oldFile.delete()
                }
            }
        }
        current[signId] = CustomSignMedia(path = filePath, isVideo = isVideo)
        val snapshot = current.toMap()
        _customSignsMedia.value = snapshot
        prefs.edit().putString("custom_signs_media_json", CustomSignMediaSerializer.encodeMap(snapshot)).apply()
    }

    fun clearCustomSignMedia(signId: String) {
        val current = _customSignsMedia.value.toMutableMap()
        val removed = current.remove(signId)
        if (removed != null) {
            runCatching {
                val oldFile = java.io.File(removed.path)
                if (oldFile.exists() && oldFile.absolutePath.contains("signs_media")) {
                    oldFile.delete()
                }
            }
        }
        val snapshot = current.toMap()
        _customSignsMedia.value = snapshot
        prefs.edit().putString("custom_signs_media_json", CustomSignMediaSerializer.encodeMap(snapshot)).apply()
    }

    // Full-Screen Quran Player Background Preference (defaults to starry emerald lantern)
    private val _quranPlayerBackgroundId = MutableStateFlow(
        prefs.getString("quran_player_bg_id", "emerald_lantern")?.takeIf { it.isNotBlank() } ?: "emerald_lantern"
    )
    val quranPlayerBackgroundId: StateFlow<String> = _quranPlayerBackgroundId.asStateFlow()

    private val _quranPlayerCustomBgPath = MutableStateFlow(
        prefs.getString("quran_player_custom_bg_path", "") ?: ""
    )
    val quranPlayerCustomBgPath: StateFlow<String> = _quranPlayerCustomBgPath.asStateFlow()

    fun setQuranPlayerBackgroundId(backgroundId: String) {
        val cleaned = backgroundId.ifBlank { "emerald_lantern" }
        prefs.edit().putString("quran_player_bg_id", cleaned).apply()
        _quranPlayerBackgroundId.value = cleaned
    }

    fun setQuranPlayerCustomBgPath(filePath: String) {
        val cleaned = filePath.trim()
        if (cleaned.isBlank()) {
            prefs.edit()
                .putString("quran_player_custom_bg_path", "")
                .putString("quran_player_bg_id", "emerald_lantern")
                .apply()
            _quranPlayerCustomBgPath.value = ""
            _quranPlayerBackgroundId.value = "emerald_lantern"
        } else {
            prefs.edit()
                .putString("quran_player_custom_bg_path", cleaned)
                .putString("quran_player_bg_id", com.example.data.models.ReaderBackgroundsCatalog.CUSTOM_PHOTO_ID)
                .apply()
            _quranPlayerCustomBgPath.value = cleaned
            _quranPlayerBackgroundId.value = com.example.data.models.ReaderBackgroundsCatalog.CUSTOM_PHOTO_ID
        }
    }
}

data class CustomSignMedia(
    val path: String,
    val isVideo: Boolean
)

object CustomSignMediaSerializer {
    fun encodeMap(map: Map<String, CustomSignMedia>): String {
        val entries = map.entries
            .filter { (id, entry) -> id.isNotBlank() && entry.path.isNotBlank() }
            .joinToString(separator = ",") { (id, entry) ->
                "\"${escapeJson(id)}\":{\"path\":\"${escapeJson(entry.path)}\",\"isVideo\":${entry.isVideo}}"
            }
        return "{$entries}"
    }

    fun decodeMap(raw: String?): Map<String, CustomSignMedia> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val trimmed = raw.trim()
            if (!trimmed.startsWith("{") || !trimmed.endsWith("}")) return emptyMap()
            val entryPattern = Regex(
                "\"((?:[^\"\\\\]|\\\\.)*)\"\\s*:\\s*\\{\\s*\"path\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"\\s*,\\s*\"isVideo\"\\s*:\\s*(true|false)\\s*\\}"
            )
            val result = mutableMapOf<String, CustomSignMedia>()
            entryPattern.findAll(trimmed).forEach { match ->
                val key = unescapeJson(match.groupValues[1])
                val path = unescapeJson(match.groupValues[2]).trim()
                val isVideo = match.groupValues[3] == "true"
                if (key.isNotBlank() && path.isNotBlank()) {
                    result[key] = CustomSignMedia(path = path, isVideo = isVideo)
                }
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun escapeJson(value: String): String = buildString(value.length) {
        value.forEach { ch ->
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(ch)
            }
        }
    }

    private fun unescapeJson(value: String): String = buildString(value.length) {
        var i = 0
        while (i < value.length) {
            val ch = value[i]
            if (ch == '\\' && i + 1 < value.length) {
                when (val next = value[i + 1]) {
                    '\\', '"' -> append(next)
                    'n' -> append('\n')
                    'r' -> append('\r')
                    't' -> append('\t')
                    else -> append(next)
                }
                i += 2
            } else {
                append(ch)
                i++
            }
        }
    }
}
