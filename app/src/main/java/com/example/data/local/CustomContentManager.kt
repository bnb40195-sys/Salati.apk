package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.data.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class CreatorPhoneReminder(
    val id: String,
    val titleAr: String,
    val messageAr: String,
    val timeHHmm: String,
    val soundNameAr: String,
    val audioUrl: String,
    val isEnabled: Boolean = true
)

class CustomContentManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("deeni_custom_content_v2", Context.MODE_PRIVATE)

    // 1. App Sections
    private val _sections = MutableStateFlow<List<AppSectionModel>>(loadSections())
    val sections: StateFlow<List<AppSectionModel>> = _sections.asStateFlow()

    // 2. Wallpapers
    private val _wallpapers = MutableStateFlow<List<WallpaperModel>>(loadWallpapers())
    val wallpapers: StateFlow<List<WallpaperModel>> = _wallpapers.asStateFlow()

    // 3. Sounds & Adhan
    private val _adhanAudios = MutableStateFlow<List<AdhanAudioModel>>(loadAdhanAudios())
    val adhanAudios: StateFlow<List<AdhanAudioModel>> = _adhanAudios.asStateFlow()

    // 4. Tawbah Stories
    private val _tawbahStories = MutableStateFlow<List<TawbahStory>>(loadTawbahStories())
    val tawbahStories: StateFlow<List<TawbahStory>> = _tawbahStories.asStateFlow()

    // 5. Prophet Stories
    private val _prophetStories = MutableStateFlow<List<ProphetStory>>(loadProphetStories())
    val prophetStories: StateFlow<List<ProphetStory>> = _prophetStories.asStateFlow()

    // 6. Islamic Q&A
    private val _islamicQAs = MutableStateFlow<List<IslamicQA>>(loadIslamicQAs())
    val islamicQAs: StateFlow<List<IslamicQA>> = _islamicQAs.asStateFlow()

    // 7. Sahaba Stories
    private val _sahabaStories = MutableStateFlow<List<IslamicStoryEntry>>(loadIslamicStoryList("custom_sahaba_v1", SahabaStoriesData.sahabaStories))
    val sahabaStories: StateFlow<List<IslamicStoryEntry>> = _sahabaStories.asStateFlow()

    // 8. Quran Stories
    private val _quranStories = MutableStateFlow<List<IslamicStoryEntry>>(loadIslamicStoryList("custom_quran_stories_v1", QuranStoriesData.quranStories))
    val quranStories: StateFlow<List<IslamicStoryEntry>> = _quranStories.asStateFlow()

    // 9. Islamic Content Collections Store (Athkar/Duas, Prayer Defs, Islam Pillars, Iman Pillars, Ruqyah)
    val islamicStore = CustomIslamicContentStore(prefs)
    val adhkarItems: StateFlow<List<DhikrItem>> = islamicStore.adhkarItems
    val prayerDefinitions: StateFlow<List<PrayerDefinitionEntry>> = islamicStore.prayerDefinitions
    val islamPillars: StateFlow<List<IslamPillarEntry>> = islamicStore.islamPillars
    val imanPillars: StateFlow<List<IslamPillarEntry>> = islamicStore.imanPillars
    val ruqyahItems: StateFlow<List<RuqyahEntry>> = islamicStore.ruqyahItems

    // 9b. Extended Islamic Information & General Q&A Stores
    val extendedIslamicStore = CustomIslamicExtendedStore(prefs)
    val generalQAs = extendedIslamicStore.generalQAs
    val asmaulHusna = extendedIslamicStore.asmaulHusna
    val battles = extendedIslamicStore.battles
    val majorConquests = extendedIslamicStore.majorConquests
    val majorSaraya = extendedIslamicStore.majorSaraya
    val inventions = extendedIslamicStore.inventions
    val hijriMonths = extendedIslamicStore.hijriMonths
    val hijriGuides = extendedIslamicStore.hijriGuides
    val sunnahHadiths = extendedIslamicStore.sunnahHadiths

    val creedAndSignsStore = CustomCreedAndSignsStore(prefs)
    val tawheedIntro = creedAndSignsStore.tawheedIntro
    val tawheedDivisions = creedAndSignsStore.tawheedDivisions
    val tawheedConditions = creedAndSignsStore.tawheedConditions
    val islamNullifiers = creedAndSignsStore.islamNullifiers
    val yawmAlWaeed = creedAndSignsStore.yawmAlWaeed
    val minorSigns = creedAndSignsStore.minorSigns
    val majorSigns = creedAndSignsStore.majorSigns

    // 10. Quran & Smart Recitation Qaris
    private val _qaris = MutableStateFlow<List<Qari>>(loadQaris())
    val qaris: StateFlow<List<Qari>> = _qaris.asStateFlow()

    // 11. Creator Studio Phone Reminders
    private val _creatorReminders = MutableStateFlow<List<CreatorPhoneReminder>>(loadCreatorReminders())
    val creatorReminders: StateFlow<List<CreatorPhoneReminder>> = _creatorReminders.asStateFlow()

    // ==========================================
    // 1. SECTIONS MANAGEMENT
    // ==========================================
    private fun getDefaultSections(): List<AppSectionModel> = listOf(
        AppSectionModel("main_prayer", "مواقيت الصلاة والعد التنازلي", "عرض الصلوات الخمس والشروق مع الوقت المتبقي لأقرب صلاة", isEnabled = true),
        AppSectionModel("adhan_audio", "الأذان والتنبيهات الصوتية", "اختيار المؤذن، تكرار الأذان، وأذان الجمعة الأول والثاني", isEnabled = true),
        AppSectionModel("athkar_duas", "الأذكار والأدعية الشاملة", "جهة كاملة للأذكار وجهة كاملة للأدعية مع عداد الاستغفار والتسبيح المدمج", isEnabled = true),
        AppSectionModel("quran", "القرآن الكريم والتلاوات", "قراءة السور وتلاوات كبار القراء وتفسير الآيات", isEnabled = true),
        AppSectionModel("qibla", "بوصلة اتجاه القبلة", "تحديد زاوية الكعبة المشرفة بدقة بواسطة مستشعر البوصلة", isEnabled = true),
        AppSectionModel("calendar", "التقويم الهجري والميلادي", "مواقيت الشهر كاملة وأطوار القمر والمناسبات الإسلامية", isEnabled = true),
        AppSectionModel("on_this_day", "في مثل هذا اليوم إسلامياً", "أبرز الأحداث التاريخية والمعارك في تاريخ اليوم", isEnabled = true),
        AppSectionModel("ghazwat", "غزوات النبي والمعارك الإسلامية", "أحداث الغزوات الكبرى والفتوحات والدروس المستفادة", isEnabled = true),
        AppSectionModel("widgets", "الويدجت الـ 5 المخصصة", "5 ويدجت قابلة للإضافة والحذف والتعديل الكامل", isEnabled = true)
    )

    private fun loadSections(): List<AppSectionModel> {
        val jsonStr = prefs.getString("custom_sections_v2", null) ?: return getDefaultSections()
        return try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<AppSectionModel>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val id = obj.getString("id")
                // Exclude removed sections (knowledge, standalone tasbih)
                if (id == "knowledge" || id == "tasbih") continue
                list.add(
                    AppSectionModel(
                        id = id,
                        titleAr = obj.getString("titleAr"),
                        subtitleAr = obj.optString("subtitleAr", ""),
                        isEnabled = obj.optBoolean("isEnabled", true),
                        isCustom = obj.optBoolean("isCustom", false),
                        routeKey = obj.optString("routeKey", "")
                    )
                )
            }
            if (list.none { it.id == "athkar_duas" }) {
                list.add(2, AppSectionModel("athkar_duas", "الأذكار والأدعية الشاملة", "جهة كاملة للأذكار وجهة كاملة للأدعية مع عداد الاستغفار والتسبيح المدمج", isEnabled = true))
            }
            if (list.none { it.id == "ghazwat" }) {
                list.add(AppSectionModel("ghazwat", "غزوات النبي والمعارك الإسلامية", "أحداث الغزوات الكبرى والفتوحات والدروس المستفادة", isEnabled = true))
            }
            if (list.isEmpty()) getDefaultSections() else list
        } catch (e: Exception) {
            getDefaultSections()
        }
    }

    private fun saveSections(list: List<AppSectionModel>) {
        val array = JSONArray()
        list.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("titleAr", item.titleAr)
            obj.put("subtitleAr", item.subtitleAr)
            obj.put("isEnabled", item.isEnabled)
            obj.put("isCustom", item.isCustom)
            obj.put("routeKey", item.routeKey)
            array.put(obj)
        }
        prefs.edit().putString("custom_sections_v2", array.toString()).apply()
        _sections.value = list
    }

    fun toggleSection(id: String, enabled: Boolean) {
        val updated = _sections.value.map {
            if (it.id == id) it.copy(isEnabled = enabled) else it
        }
        saveSections(updated)
    }

    fun updateSection(id: String, title: String, subtitle: String, routeKey: String? = null) {
        val updated = _sections.value.map {
            if (it.id == id) {
                it.copy(
                    titleAr = title.trim(),
                    subtitleAr = subtitle.trim(),
                    routeKey = routeKey?.trim() ?: it.routeKey
                )
            } else it
        }
        saveSections(updated)
    }

    fun moveSection(id: String, moveUp: Boolean) {
        val list = _sections.value.toMutableList()
        val idx = list.indexOfFirst { it.id == id }
        if (idx < 0) return
        val targetIdx = if (moveUp) idx - 1 else idx + 1
        if (targetIdx !in list.indices) return
        val item = list.removeAt(idx)
        list.add(targetIdx, item)
        saveSections(list)
    }

    fun deleteSection(id: String) {
        val updated = _sections.value.filter { it.id != id }
        saveSections(updated)
    }

    fun addCustomSection(title: String, subtitle: String, routeKey: String = "custom") {
        val newSection = AppSectionModel(
            id = "custom_sec_" + UUID.randomUUID().toString().take(8),
            titleAr = title.trim(),
            subtitleAr = subtitle.trim(),
            isEnabled = true,
            isCustom = true,
            routeKey = routeKey.trim()
        )
        val updated = _sections.value + newSection
        saveSections(updated)
    }

    fun resetSections() {
        saveSections(getDefaultSections())
    }

    // ==========================================
    // 2. WALLPAPERS MANAGEMENT
    // ==========================================
    private fun getDefaultWallpapers(): List<WallpaperModel> = listOf(
        WallpaperModel("emerald", "الزمرد النبوي الملكي", "لون أخضر داكن مهيب مع لمسات ذهبية وقباب إسلامية", 0xFF064E3B),
        WallpaperModel("gold", "الذهب الكلاسيكي الفاخر", "طابع مذهب فاخر مستوحى من كسوة الكعبة المشرفة", 0xFFB45309),
        WallpaperModel("midnight", "سماء الليل النجمية", "كحلي داكن هادئ ومريح للعين مع ضوء القمر والنجوم", 0xFF0F172A),
        WallpaperModel("desert", "رمال الصحراء الدافئة", "درجات دافئة ترابية أصيلة من ربوع شبه الجزيرة العربية", 0xFF78350F),
        WallpaperModel("marble", "رخام المسجد النبوي الأبيض", "رخام ناصع مع نقوش نبوية وزخارف كلاسيكية راقية", 0xFFE2E8F0),
        WallpaperModel("andalus", "الأندلس الأزرق العتيق", "نقوش قصر الحمراء وزخارف مائية مريحة للروح", 0xFF1E3A8A),
        WallpaperModel("quds", "قباب القدس الشريف", "طابع المسجد الأقصى المبارك وقبة الصخرة المشرفة", 0xFF14532D)
    )

    private fun loadWallpapers(): List<WallpaperModel> {
        val jsonStr = prefs.getString("custom_wallpapers_v2", null) ?: return getDefaultWallpapers()
        return try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<WallpaperModel>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    WallpaperModel(
                        id = obj.getString("id"),
                        nameAr = obj.getString("nameAr"),
                        descriptionAr = obj.optString("descriptionAr", ""),
                        colorHex = obj.optLong("colorHex", 0xFF064E3B),
                        imageUrl = obj.optString("imageUrl").takeIf { !it.isNullOrBlank() },
                        isPreset = obj.optBoolean("isPreset", false)
                    )
                )
            }
            if (list.isEmpty()) getDefaultWallpapers() else list
        } catch (e: Exception) {
            getDefaultWallpapers()
        }
    }

    private fun saveWallpapers(list: List<WallpaperModel>) {
        val array = JSONArray()
        list.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("nameAr", item.nameAr)
            obj.put("descriptionAr", item.descriptionAr)
            obj.put("colorHex", item.colorHex)
            obj.put("imageUrl", item.imageUrl ?: "")
            obj.put("isPreset", item.isPreset)
            array.put(obj)
        }
        prefs.edit().putString("custom_wallpapers_v2", array.toString()).apply()
        _wallpapers.value = list
    }

    fun addCustomWallpaper(name: String, description: String, colorHex: Long, imageUrl: String? = null) {
        val newWp = WallpaperModel(
            id = "custom_wp_" + UUID.randomUUID().toString().take(8),
            nameAr = name.trim(),
            descriptionAr = description.trim(),
            colorHex = colorHex,
            imageUrl = imageUrl?.trim()?.takeIf { it.isNotEmpty() },
            isPreset = false
        )
        val updated = _wallpapers.value + newWp
        saveWallpapers(updated)
    }

    fun updateWallpaper(id: String, name: String, description: String, colorHex: Long, imageUrl: String? = null) {
        val updated = _wallpapers.value.map {
            if (it.id == id) {
                it.copy(
                    nameAr = name.trim(),
                    descriptionAr = description.trim(),
                    colorHex = colorHex,
                    imageUrl = imageUrl?.trim()?.takeIf { u -> u.isNotEmpty() }
                )
            } else it
        }
        saveWallpapers(updated)
    }

    fun deleteWallpaper(id: String) {
        val updated = _wallpapers.value.filter { it.id != id }
        saveWallpapers(updated)
    }

    fun resetWallpapers() {
        saveWallpapers(getDefaultWallpapers())
    }

    // ==========================================
    // 3. SOUNDS & ADHAN MANAGEMENT
    // ==========================================
    private fun getDefaultAdhanAudios(): List<AdhanAudioModel> = listOf(
        AdhanAudioModel("raw_adhan_complete", "الأذان الكامل", "الأذان الكامل المسجل بدون إنترنت", "android.resource://com.example/raw/adhan_complete", "adhan", isPreset = true),
        AdhanAudioModel("raw_adhan_fajr_afasy", "أذان الفجر - مشاري العفاسي", "أذان الفجر بصوت مشاري العفاسي بدون نت", "android.resource://com.example/raw/adhan_fajr_afasy", "adhan", isPreset = true),
        AdhanAudioModel("raw_adhan_fajr_mansour_zahrani", "أذان الفجر - منصور الزهراني", "أذان الفجر بصوت منصور الزهراني بدون نت", "android.resource://com.example/raw/adhan_fajr_mansour_zahrani", "adhan", isPreset = true),
        AdhanAudioModel("raw_adhan_nasser_qatami", "أذان - ناصر القطامي", "أذان خاشع بصوت ناصر القطامي بدون نت", "android.resource://com.example/raw/adhan_nasser_qatami", "friday", isPreset = true),
        AdhanAudioModel("raw_adhan_fajr_khashi", "أذان فجر خاشع", "نداء هادئ وخاشع للفجر والتنبيه بدون نت", "android.resource://com.example/raw/adhan_fajr_khashi", "iqama", isPreset = true),
        AdhanAudioModel("raw_pre_adhan_ayah_1", "إن الصلاة كانت على المؤمنين كتاباً موقوتاً (1)", "تذكير قبل الأذان • تلاوة خاشعة بدون نت", "android.resource://com.example/raw/pre_adhan_ayah_1", "reminder", isPreset = true),
        AdhanAudioModel("raw_pre_adhan_ayah_2", "إن الصلاة كانت على المؤمنين كتاباً موقوتاً (2)", "تذكير قبل الأذان • تلاوة ماهر المعيقلي بدون نت", "android.resource://com.example/raw/pre_adhan_ayah_2", "reminder", isPreset = true),
        AdhanAudioModel("raw_athkar_after_prayer_alafasy", "أذكار بعد الصلاة - مشاري العفاسي", "أذكار ما بعد الصلاة كاملة بصوت العفاسي بدون نت", "android.resource://com.example/raw/athkar_after_prayer_alafasy", "athkar", isPreset = true),
        AdhanAudioModel("raw_athkar_morning_hisyam", "أذكار الصباح - هشام الهراز", "أذكار الصباح كاملة بصوت هشام الهراز بدون نت", "android.resource://com.example/raw/athkar_morning_hisyam", "athkar", isPreset = true),
        AdhanAudioModel("raw_athkar_morning_badr", "أذكار الصباح - بدر النفيس", "أذكار الصباح كاملة بصوت بدر النفيس بدون نت", "android.resource://com.example/raw/athkar_morning_badr", "athkar", isPreset = true),
        AdhanAudioModel("raw_athkar_evening_rawae", "أذكار المساء - تلاوة روائع", "أذكار المساء كاملة بصوت خاشع بدون نت", "android.resource://com.example/raw/athkar_evening_rawae", "athkar", isPreset = true),
        AdhanAudioModel("raw_athkar_evening_badr", "أذكار المساء - بدر النفيس", "أذكار المساء كاملة بصوت بدر النفيس بدون نت", "android.resource://com.example/raw/athkar_evening_badr", "athkar", isPreset = true),
        AdhanAudioModel("raw_salawat_muhammad", "صلِّ على محمد ﷺ", "تنبيه الصلاة على النبي محمد ﷺ بدون نت", "android.resource://com.example/raw/salawat_muhammad", "salawat", isPreset = true),
        AdhanAudioModel("raw_talbiyah_hajj", "تلبية الحج (لبيك اللهم لبيك)", "لبيك اللهم لبيك تلبية الحج والعمرة بدون نت", "android.resource://com.example/raw/talbiyah_hajj", "reminder", isPreset = true),
        AdhanAudioModel("raw_athkar_wakeup", "ذكر الاستيقاظ من النوم", "الحمد لله الذي أحيانا بعد ما أماتنا وإليه النشور", "android.resource://com.example/raw/athkar_wakeup", "athkar", isPreset = true)
    )

    private fun loadAdhanAudios(): List<AdhanAudioModel> {
        val defaults = getDefaultAdhanAudios()
        val v3Str = prefs.getString("custom_adhans_v3", null)
        if (v3Str != null) {
            val saved = parseAdhanAudiosJson(v3Str) ?: return defaults
            val existingIds = saved.map { it.id }.toSet()
            val missingPresets = defaults.filter { it.id !in existingIds }
            return if (missingPresets.isNotEmpty()) {
                val merged = saved + missingPresets
                persistAdhanAudios(merged)
                merged
            } else {
                saved
            }
        }
        // Migrate any user-added custom_snd_* entries from custom_adhans_v2 while dropping removed built-in sounds
        val v2Str = prefs.getString("custom_adhans_v2", null)
        val migratedCustom = v2Str
            ?.let { parseAdhanAudiosJson(it) }
            ?.filter { it.id.startsWith("custom_snd_") }
            .orEmpty()
        val combined = defaults + migratedCustom
        persistAdhanAudios(combined)
        return combined
    }

    private fun parseAdhanAudiosJson(jsonStr: String): List<AdhanAudioModel>? {
        return try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<AdhanAudioModel>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    AdhanAudioModel(
                        id = obj.getString("id"),
                        nameAr = obj.getString("nameAr"),
                        descriptionAr = obj.optString("descriptionAr", ""),
                        audioUrl = obj.getString("audioUrl"),
                        category = obj.optString("category", "adhan"),
                        isPreset = obj.optBoolean("isPreset", false)
                    )
                )
            }
            list.ifEmpty { null }
        } catch (_: Exception) {
            null
        }
    }

    private fun persistAdhanAudios(list: List<AdhanAudioModel>) {
        val array = JSONArray()
        list.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("nameAr", item.nameAr)
            obj.put("descriptionAr", item.descriptionAr)
            obj.put("audioUrl", item.audioUrl)
            obj.put("category", item.category)
            obj.put("isPreset", item.isPreset)
            array.put(obj)
        }
        prefs.edit().putString("custom_adhans_v3", array.toString()).apply()
    }

    private fun saveAdhanAudios(list: List<AdhanAudioModel>) {
        persistAdhanAudios(list)
        _adhanAudios.value = list
    }

    fun addCustomSound(name: String, description: String, audioUrl: String, category: String) {
        addCustomSoundAndReturn(name, description, audioUrl, category)
    }

    fun addCustomSoundAndReturn(name: String, description: String, audioUrl: String, category: String): AdhanAudioModel {
        val newSound = AdhanAudioModel(
            id = "custom_snd_" + UUID.randomUUID().toString().take(8),
            nameAr = name.trim(),
            descriptionAr = description.trim(),
            audioUrl = audioUrl.trim(),
            category = category,
            isPreset = false
        )
        val updated = _adhanAudios.value + newSound
        saveAdhanAudios(updated)
        return newSound
    }

    fun updateSound(id: String, name: String, description: String, audioUrl: String, category: String) {
        val updated = _adhanAudios.value.map {
            if (it.id == id) {
                it.copy(
                    nameAr = name.trim(),
                    descriptionAr = description.trim(),
                    audioUrl = audioUrl.trim(),
                    category = category
                )
            } else it
        }
        saveAdhanAudios(updated)
    }

    fun deleteSound(id: String) {
        val updated = _adhanAudios.value.filter { it.id != id }
        saveAdhanAudios(updated)
    }

    fun resetSounds() {
        saveAdhanAudios(getDefaultAdhanAudios())
    }

    // ==========================================
    // 4. TAWBAH STORIES MANAGEMENT
    // ==========================================
    private fun loadTawbahStories(): List<TawbahStory> {
        val jsonStr = prefs.getString("custom_tawbah_v2", null)
        if (jsonStr == null) {
            return IslamicDataset54.stories30
        }
        return try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<TawbahStory>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    TawbahStory(
                        id = obj.getString("id"),
                        titleAr = obj.getString("titleAr"),
                        personAr = obj.getString("personAr"),
                        detailsAr = obj.getString("detailsAr"),
                        sourceAr = obj.optString("sourceAr", "سير أعلام النبلاء"),
                        moralLesson = obj.optString("moralLesson", "عظمة رحمة الله ومغفرته")
                    )
                )
            }
            if (list.isEmpty()) IslamicDataset54.stories30 else list
        } catch (e: Exception) {
            IslamicDataset54.stories30
        }
    }

    private fun saveTawbahStories(list: List<TawbahStory>) {
        val array = JSONArray()
        list.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("titleAr", item.titleAr)
            obj.put("personAr", item.personAr)
            obj.put("detailsAr", item.detailsAr)
            obj.put("sourceAr", item.sourceAr)
            obj.put("moralLesson", item.moralLesson)
            array.put(obj)
        }
        prefs.edit().putString("custom_tawbah_v2", array.toString()).apply()
        _tawbahStories.value = list
    }

    fun addCustomTawbahStory(title: String, person: String, details: String, source: String = "كتاب التوابين", moralLesson: String = "باب التوبة مفتوح لكل عبد") {
        val newStory = TawbahStory(
            id = "custom_tw_" + UUID.randomUUID().toString().take(8),
            titleAr = title.trim(),
            personAr = person.trim(),
            detailsAr = details.trim(),
            sourceAr = source.trim(),
            moralLesson = moralLesson.trim()
        )
        val updated = listOf(newStory) + _tawbahStories.value
        saveTawbahStories(updated)
    }

    fun updateTawbahStory(id: String, title: String, person: String, details: String, source: String, moralLesson: String) {
        val updated = _tawbahStories.value.map {
            if (it.id == id) {
                it.copy(
                    titleAr = title.trim(),
                    personAr = person.trim(),
                    detailsAr = details.trim(),
                    sourceAr = source.trim(),
                    moralLesson = moralLesson.trim()
                )
            } else it
        }
        saveTawbahStories(updated)
    }

    fun deleteTawbahStory(id: String) {
        val updated = _tawbahStories.value.filter { it.id != id }
        saveTawbahStories(updated)
    }

    fun resetTawbahStories() {
        saveTawbahStories(IslamicDataset54.stories30)
    }

    // ==========================================
    // 5. PROPHET STORIES MANAGEMENT
    // ==========================================
    private fun loadProphetStories(): List<ProphetStory> {
        val jsonStr = prefs.getString("custom_prophets_v2", null)
        if (jsonStr == null) {
            return FullChroniclesData.completeProphetStories
        }
        return try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<ProphetStory>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    ProphetStory(
                        id = obj.getString("id"),
                        nameAr = obj.getString("nameAr"),
                        nameEn = obj.optString("nameEn", "Prophet"),
                        titleAr = obj.optString("titleAr", "نبي الله ورسوله"),
                        summaryAr = obj.optString("summaryAr", ""),
                        fullStoryAr = obj.getString("fullStoryAr"),
                        versesMentioned = obj.optString("versesMentioned", "القرآن الكريم"),
                        chronologicalOrder = obj.optInt("chronologicalOrder", 99),
                        keyLessons = obj.optString("keyLessons", ""),
                        miraclesAr = obj.optString("miraclesAr", "")
                    )
                )
            }
            if (list.isEmpty()) FullChroniclesData.completeProphetStories else list
        } catch (e: Exception) {
            FullChroniclesData.completeProphetStories
        }
    }

    private fun saveProphetStories(list: List<ProphetStory>) {
        val array = JSONArray()
        list.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("nameAr", item.nameAr)
            obj.put("nameEn", item.nameEn)
            obj.put("titleAr", item.titleAr)
            obj.put("summaryAr", item.summaryAr)
            obj.put("fullStoryAr", item.fullStoryAr)
            obj.put("versesMentioned", item.versesMentioned)
            obj.put("chronologicalOrder", item.chronologicalOrder)
            obj.put("keyLessons", item.keyLessons)
            obj.put("miraclesAr", item.miraclesAr)
            array.put(obj)
        }
        prefs.edit().putString("custom_prophets_v2", array.toString()).apply()
        _prophetStories.value = list
    }

    fun addCustomProphetStory(
        nameAr: String,
        titleAr: String,
        verses: String,
        miracles: String,
        lessons: String,
        fullStory: String
    ) {
        val newProphet = ProphetStory(
            id = "custom_pr_" + UUID.randomUUID().toString().take(8),
            nameAr = nameAr.trim(),
            nameEn = nameAr.trim(),
            titleAr = titleAr.trim(),
            summaryAr = fullStory.take(150) + "...",
            fullStoryAr = fullStory.trim(),
            versesMentioned = verses.trim().ifEmpty { "القرآن الكريم" },
            chronologicalOrder = (_prophetStories.value.maxOfOrNull { it.chronologicalOrder } ?: 25) + 1,
            keyLessons = lessons.trim(),
            miraclesAr = miracles.trim()
        )
        val updated = _prophetStories.value + newProphet
        saveProphetStories(updated)
    }

    fun updateProphetStory(
        id: String,
        nameAr: String,
        titleAr: String,
        summaryAr: String,
        fullStoryAr: String,
        miraclesAr: String,
        keyLessons: String
    ) {
        val updated = _prophetStories.value.map {
            if (it.id == id) {
                it.copy(
                    nameAr = nameAr.trim(),
                    titleAr = titleAr.trim(),
                    summaryAr = summaryAr.trim(),
                    fullStoryAr = fullStoryAr.trim(),
                    miraclesAr = miraclesAr.trim(),
                    keyLessons = keyLessons.trim()
                )
            } else it
        }
        saveProphetStories(updated)
    }

    fun deleteProphetStory(id: String) {
        val updated = _prophetStories.value.filter { it.id != id }
        saveProphetStories(updated)
    }

    fun resetProphetStories() {
        saveProphetStories(FullChroniclesData.completeProphetStories)
    }

    // ==========================================
    // 6. ISLAMIC Q&A MANAGEMENT
    // ==========================================
    private fun loadIslamicQAs(): List<IslamicQA> {
        val jsonStr = prefs.getString("custom_qa_v3", null) ?: prefs.getString("custom_qa_v2", null)
        if (jsonStr == null) {
            return QuestionsDataset.religiousQuestions
        }
        return try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<IslamicQA>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    IslamicQA(
                        id = obj.getString("id"),
                        questionAr = obj.getString("questionAr"),
                        answerAr = obj.getString("answerAr"),
                        categoryAr = obj.optString("categoryAr", "فقه وعقيدة"),
                        evidenceAr = obj.optString("evidenceAr", ""),
                        isCustom = obj.optBoolean("isCustom", false)
                    )
                )
            }
            list
        } catch (e: Exception) {
            QuestionsDataset.religiousQuestions
        }
    }

    private fun saveIslamicQAs(list: List<IslamicQA>) {
        val array = JSONArray()
        list.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("questionAr", item.questionAr)
            obj.put("answerAr", item.answerAr)
            obj.put("categoryAr", item.categoryAr)
            obj.put("evidenceAr", item.evidenceAr)
            obj.put("isCustom", item.isCustom)
            array.put(obj)
        }
        prefs.edit().putString("custom_qa_v3", array.toString()).apply()
        _islamicQAs.value = list
    }

    fun addCustomQA(question: String, answer: String, category: String, evidence: String = "") {
        val newQA = IslamicQA(
            id = "custom_qa_" + UUID.randomUUID().toString().take(8),
            questionAr = question.trim(),
            answerAr = answer.trim(),
            categoryAr = category.trim().ifEmpty { "فقه وعقيدة" },
            evidenceAr = evidence.trim(),
            isCustom = true
        )
        val updated = listOf(newQA) + _islamicQAs.value
        saveIslamicQAs(updated)
    }

    fun updateQA(id: String, question: String, answer: String, category: String, evidence: String = "") {
        val updated = _islamicQAs.value.map {
            if (it.id == id) it.copy(
                questionAr = question.trim(),
                answerAr = answer.trim(),
                categoryAr = category.trim().ifEmpty { it.categoryAr },
                evidenceAr = evidence.trim()
            ) else it
        }
        saveIslamicQAs(updated)
    }

    fun deleteQA(id: String) {
        val updated = _islamicQAs.value.filter { it.id != id }
        saveIslamicQAs(updated)
    }

    fun resetQAs() {
        prefs.edit().remove("custom_qa_v3").remove("custom_qa_v2").apply()
        _islamicQAs.value = QuestionsDataset.religiousQuestions
    }

    // ==========================================
    // 7 & 8. SAHABA & QURAN STORIES MANAGEMENT
    // ==========================================
    private fun loadIslamicStoryList(prefKey: String, defaults: List<IslamicStoryEntry>): List<IslamicStoryEntry> {
        val jsonStr = prefs.getString(prefKey, null) ?: return defaults
        return try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<IslamicStoryEntry>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    IslamicStoryEntry(
                        id = obj.getString("id"),
                        titleAr = obj.getString("titleAr"),
                        categoryTagAr = obj.optString("categoryTagAr", ""),
                        summaryAr = obj.optString("summaryAr", ""),
                        fullStoryAr = obj.getString("fullStoryAr"),
                        lessonsAr = obj.optString("lessonsAr", ""),
                        sourceAr = obj.optString("sourceAr", "")
                    )
                )
            }
            if (list.isEmpty()) defaults else list
        } catch (e: Exception) {
            defaults
        }
    }

    private fun saveIslamicStoryList(
        prefKey: String,
        flow: MutableStateFlow<List<IslamicStoryEntry>>,
        list: List<IslamicStoryEntry>
    ) {
        val array = JSONArray()
        list.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("titleAr", item.titleAr)
            obj.put("categoryTagAr", item.categoryTagAr)
            obj.put("summaryAr", item.summaryAr)
            obj.put("fullStoryAr", item.fullStoryAr)
            obj.put("lessonsAr", item.lessonsAr)
            obj.put("sourceAr", item.sourceAr)
            array.put(obj)
        }
        prefs.edit().putString(prefKey, array.toString()).apply()
        flow.value = list
    }

    fun addCustomSahabaStory(
        titleAr: String,
        categoryTagAr: String,
        summaryAr: String,
        fullStoryAr: String,
        lessonsAr: String,
        sourceAr: String
    ) {
        val cleanStory = fullStoryAr.trim()
        val entry = IslamicStoryEntry(
            id = "custom_sahaba_" + UUID.randomUUID().toString().take(8),
            titleAr = titleAr.trim(),
            categoryTagAr = categoryTagAr.trim().ifEmpty { "صحابي جليل" },
            summaryAr = summaryAr.trim().ifEmpty { cleanStory.take(120) },
            fullStoryAr = cleanStory,
            lessonsAr = lessonsAr.trim(),
            sourceAr = sourceAr.trim().ifEmpty { "سير أعلام النبلاء" }
        )
        saveIslamicStoryList("custom_sahaba_v1", _sahabaStories, listOf(entry) + _sahabaStories.value)
    }

    fun updateSahabaStory(
        id: String,
        titleAr: String,
        categoryTagAr: String,
        summaryAr: String,
        fullStoryAr: String,
        lessonsAr: String,
        sourceAr: String
    ) {
        val cleanStory = fullStoryAr.trim()
        val updated = _sahabaStories.value.map {
            if (it.id == id) {
                it.copy(
                    titleAr = titleAr.trim(),
                    categoryTagAr = categoryTagAr.trim(),
                    summaryAr = summaryAr.trim().ifEmpty { cleanStory.take(120) },
                    fullStoryAr = cleanStory,
                    lessonsAr = lessonsAr.trim(),
                    sourceAr = sourceAr.trim()
                )
            } else it
        }
        saveIslamicStoryList("custom_sahaba_v1", _sahabaStories, updated)
    }

    fun deleteSahabaStory(id: String) {
        val updated = _sahabaStories.value.filter { it.id != id }
        saveIslamicStoryList("custom_sahaba_v1", _sahabaStories, updated)
    }

    fun resetSahabaStories() {
        saveIslamicStoryList("custom_sahaba_v1", _sahabaStories, SahabaStoriesData.sahabaStories)
    }

    fun addCustomQuranStory(
        titleAr: String,
        categoryTagAr: String,
        summaryAr: String,
        fullStoryAr: String,
        lessonsAr: String,
        sourceAr: String
    ) {
        val cleanStory = fullStoryAr.trim()
        val entry = IslamicStoryEntry(
            id = "custom_quran_" + UUID.randomUUID().toString().take(8),
            titleAr = titleAr.trim(),
            categoryTagAr = categoryTagAr.trim().ifEmpty { "قصص القرآن الكريم" },
            summaryAr = summaryAr.trim().ifEmpty { cleanStory.take(120) },
            fullStoryAr = cleanStory,
            lessonsAr = lessonsAr.trim(),
            sourceAr = sourceAr.trim().ifEmpty { "القرآن الكريم" }
        )
        saveIslamicStoryList("custom_quran_stories_v1", _quranStories, listOf(entry) + _quranStories.value)
    }

    fun updateQuranStory(
        id: String,
        titleAr: String,
        categoryTagAr: String,
        summaryAr: String,
        fullStoryAr: String,
        lessonsAr: String,
        sourceAr: String
    ) {
        val cleanStory = fullStoryAr.trim()
        val updated = _quranStories.value.map {
            if (it.id == id) {
                it.copy(
                    titleAr = titleAr.trim(),
                    categoryTagAr = categoryTagAr.trim(),
                    summaryAr = summaryAr.trim().ifEmpty { cleanStory.take(120) },
                    fullStoryAr = cleanStory,
                    lessonsAr = lessonsAr.trim(),
                    sourceAr = sourceAr.trim()
                )
            } else it
        }
        saveIslamicStoryList("custom_quran_stories_v1", _quranStories, updated)
    }

    fun deleteQuranStory(id: String) {
        val updated = _quranStories.value.filter { it.id != id }
        saveIslamicStoryList("custom_quran_stories_v1", _quranStories, updated)
    }

    fun resetQuranStories() {
        saveIslamicStoryList("custom_quran_stories_v1", _quranStories, QuranStoriesData.quranStories)
    }

    // 9. Delegated Islamic Collections CRUD
    fun addDhikr(category: String, textAr: String, benefitAr: String, targetCount: Int, sourceAr: String) =
        islamicStore.addDhikr(category, textAr, benefitAr, targetCount, sourceAr)
    fun updateDhikr(id: String, category: String, textAr: String, benefitAr: String, targetCount: Int, sourceAr: String) =
        islamicStore.updateDhikr(id, category, textAr, benefitAr, targetCount, sourceAr)
    fun deleteDhikr(id: String) = islamicStore.deleteDhikr(id)
    fun resetAdhkar() = islamicStore.resetAdhkar()

    fun addPrayerDefinition(titleAr: String, rulingAr: String, rakaatAr: String, timeAr: String, definitionAndVirtueAr: String, howToPerformAr: String, specialSupplicationAr: String, sourceAr: String) =
        islamicStore.addPrayerDefinition(titleAr, rulingAr, rakaatAr, timeAr, definitionAndVirtueAr, howToPerformAr, specialSupplicationAr, sourceAr)
    fun updatePrayerDefinition(id: String, titleAr: String, rulingAr: String, rakaatAr: String, timeAr: String, definitionAndVirtueAr: String, howToPerformAr: String, specialSupplicationAr: String, sourceAr: String) =
        islamicStore.updatePrayerDefinition(id, titleAr, rulingAr, rakaatAr, timeAr, definitionAndVirtueAr, howToPerformAr, specialSupplicationAr, sourceAr)
    fun deletePrayerDefinition(id: String) = islamicStore.deletePrayerDefinition(id)
    fun resetPrayerDefinitions() = islamicStore.resetPrayerDefinitions()

    fun addIslamPillar(titleAr: String, subtitleAr: String, definitionAr: String, evidenceAr: String, conditionsAndPillarsAr: String, practicalGuidanceAr: String) =
        islamicStore.addIslamPillar(titleAr, subtitleAr, definitionAr, evidenceAr, conditionsAndPillarsAr, practicalGuidanceAr)
    fun updateIslamPillar(id: String, titleAr: String, subtitleAr: String, definitionAr: String, evidenceAr: String, conditionsAndPillarsAr: String, practicalGuidanceAr: String) =
        islamicStore.updateIslamPillar(id, titleAr, subtitleAr, definitionAr, evidenceAr, conditionsAndPillarsAr, practicalGuidanceAr)
    fun deleteIslamPillar(id: String) = islamicStore.deleteIslamPillar(id)
    fun resetIslamPillars() = islamicStore.resetIslamPillars()

    fun addImanPillar(titleAr: String, subtitleAr: String, definitionAr: String, evidenceAr: String, conditionsAndPillarsAr: String, practicalGuidanceAr: String) =
        islamicStore.addImanPillar(titleAr, subtitleAr, definitionAr, evidenceAr, conditionsAndPillarsAr, practicalGuidanceAr)
    fun updateImanPillar(id: String, titleAr: String, subtitleAr: String, definitionAr: String, evidenceAr: String, conditionsAndPillarsAr: String, practicalGuidanceAr: String) =
        islamicStore.updateImanPillar(id, titleAr, subtitleAr, definitionAr, evidenceAr, conditionsAndPillarsAr, practicalGuidanceAr)
    fun deleteImanPillar(id: String) = islamicStore.deleteImanPillar(id)
    fun resetImanPillars() = islamicStore.resetImanPillars()

    fun addRuqyah(titleAr: String, categoryAr: String, textAr: String, repeatCount: Int, explanationAndBenefitAr: String, sourceAr: String) =
        islamicStore.addRuqyah(titleAr, categoryAr, textAr, repeatCount, explanationAndBenefitAr, sourceAr)
    fun updateRuqyah(id: String, titleAr: String, categoryAr: String, textAr: String, repeatCount: Int, explanationAndBenefitAr: String, sourceAr: String) =
        islamicStore.updateRuqyah(id, titleAr, categoryAr, textAr, repeatCount, explanationAndBenefitAr, sourceAr)
    fun deleteRuqyah(id: String) = islamicStore.deleteRuqyah(id)
    fun resetRuqyah() = islamicStore.resetRuqyah()

    // ==========================================
    // 10. QURAN QARIS MANAGEMENT
    // ==========================================
    private fun loadQaris(): List<Qari> {
        val defaults = QuranRiwayahsDataset.getAllDefaultQaris()
        val v2Str = prefs.getString("custom_qaris_v2", null)
        if (v2Str != null) {
            val saved = parseQarisJson(v2Str)
                ?.filterNot { it.id == "abdelaziz_suhaim" || it.nameAr.contains("عبد العزيز سحيم") }
                .orEmpty()
            if (saved.isNotEmpty()) {
                val existingIds = saved.map { it.id }.toSet()
                val missingDefaults = defaults.filter { it.id !in existingIds }
                val merged = if (missingDefaults.isNotEmpty()) saved + missingDefaults else saved
                if (merged.size != saved.size || saved.size != (parseQarisJson(v2Str)?.size ?: 0)) {
                    persistQaris(merged)
                }
                return merged
            }
        }
        val v1Str = prefs.getString("custom_qaris_v1", null)
        val migratedCustom = v1Str
            ?.let { parseQarisJson(it) }
            ?.filter { it.id.startsWith("custom_qari_") }
            .orEmpty()
        val combined = migratedCustom + defaults
        persistQaris(combined)
        return combined
    }

    private fun parseQarisJson(jsonStr: String): List<Qari>? {
        return try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<Qari>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    Qari(
                        id = obj.getString("id"),
                        nameAr = obj.getString("nameAr"),
                        nameEn = obj.optString("nameEn", ""),
                        serverUrl = obj.getString("serverUrl"),
                        riwayahId = obj.optString("riwayahId", "hafs")
                    )
                )
            }
            list.ifEmpty { null }
        } catch (_: Exception) {
            null
        }
    }

    private fun persistQaris(list: List<Qari>) {
        val array = JSONArray()
        list.forEach { qari ->
            val obj = JSONObject()
            obj.put("id", qari.id)
            obj.put("nameAr", qari.nameAr)
            obj.put("nameEn", qari.nameEn)
            obj.put("serverUrl", qari.serverUrl)
            obj.put("riwayahId", qari.riwayahId)
            array.put(obj)
        }
        prefs.edit().putString("custom_qaris_v2", array.toString()).apply()
    }

    private fun saveQaris(list: List<Qari>) {
        persistQaris(list)
        _qaris.value = list
    }

    fun addCustomQari(
        nameAr: String,
        nameEn: String,
        serverUrl: String,
        riwayahId: String = "all"
    ) {
        val cleanAr = nameAr.trim()
        if (cleanAr.isEmpty()) return
        val cleanUrl = serverUrl.trim().let { url ->
            if (url.isEmpty()) "https://server8.mp3quran.net/afs/"
            else if (url.endsWith(".mp3", ignoreCase = true) || url.endsWith("/")) url
            else "$url/"
        }
        val entry = Qari(
            id = "custom_qari_" + UUID.randomUUID().toString().take(8),
            nameAr = cleanAr,
            nameEn = nameEn.trim().ifEmpty { cleanAr },
            serverUrl = cleanUrl,
            riwayahId = riwayahId.trim().ifEmpty { "all" }
        )
        saveQaris(listOf(entry) + _qaris.value)
    }

    fun updateQari(
        id: String,
        nameAr: String,
        nameEn: String,
        serverUrl: String,
        riwayahId: String
    ) {
        val cleanUrl = serverUrl.trim().let { url ->
            if (url.isEmpty()) "https://server8.mp3quran.net/afs/"
            else if (url.endsWith(".mp3", ignoreCase = true) || url.endsWith("/")) url
            else "$url/"
        }
        val updated = _qaris.value.map { qari ->
            if (qari.id == id) {
                qari.copy(
                    nameAr = nameAr.trim().ifEmpty { qari.nameAr },
                    nameEn = nameEn.trim().ifEmpty { qari.nameEn },
                    serverUrl = cleanUrl,
                    riwayahId = riwayahId.trim().ifEmpty { qari.riwayahId }
                )
            } else qari
        }
        saveQaris(updated)
    }

    fun deleteQari(id: String) {
        val updated = _qaris.value.filter { it.id != id }
        saveQaris(updated)
    }

    fun resetQaris() {
        saveQaris(QuranRiwayahsDataset.getAllDefaultQaris())
    }

    // ==========================================
    // 11. CREATOR STUDIO PHONE REMINDERS
    // ==========================================
    private fun loadCreatorReminders(): List<CreatorPhoneReminder> {
        val jsonStr = prefs.getString("creator_phone_reminders_v1", null) ?: return emptyList()
        return try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<CreatorPhoneReminder>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    CreatorPhoneReminder(
                        id = obj.getString("id"),
                        titleAr = obj.optString("titleAr", "تذكير مخصص"),
                        messageAr = obj.optString("messageAr", ""),
                        timeHHmm = obj.optString("timeHHmm", "08:00"),
                        soundNameAr = obj.optString("soundNameAr", "صوت من الهاتف"),
                        audioUrl = obj.optString("audioUrl", ""),
                        isEnabled = obj.optBoolean("isEnabled", true)
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveCreatorReminders(list: List<CreatorPhoneReminder>) {
        val array = JSONArray()
        list.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("titleAr", item.titleAr)
            obj.put("messageAr", item.messageAr)
            obj.put("timeHHmm", item.timeHHmm)
            obj.put("soundNameAr", item.soundNameAr)
            obj.put("audioUrl", item.audioUrl)
            obj.put("isEnabled", item.isEnabled)
            array.put(obj)
        }
        prefs.edit().putString("creator_phone_reminders_v1", array.toString()).apply()
        _creatorReminders.value = list
    }

    fun addCreatorReminder(
        titleAr: String,
        messageAr: String,
        timeHHmm: String,
        soundNameAr: String,
        audioUrl: String
    ) {
        val cleanTitle = titleAr.trim()
        if (cleanTitle.isEmpty()) return
        val newReminder = CreatorPhoneReminder(
            id = "creator_rem_" + UUID.randomUUID().toString().take(8),
            titleAr = cleanTitle,
            messageAr = messageAr.trim().ifEmpty { cleanTitle },
            timeHHmm = timeHHmm.trim().ifEmpty { "08:00" },
            soundNameAr = soundNameAr.trim().ifEmpty { "صوت التنبيه" },
            audioUrl = audioUrl.trim().ifEmpty { "android.resource://com.example/raw/adhan_fajr_afasy" },
            isEnabled = true
        )
        saveCreatorReminders(listOf(newReminder) + _creatorReminders.value)
    }

    fun updateCreatorReminder(
        id: String,
        titleAr: String,
        messageAr: String,
        timeHHmm: String,
        soundNameAr: String,
        audioUrl: String,
        isEnabled: Boolean
    ) {
        val updated = _creatorReminders.value.map { item ->
            if (item.id == id) {
                item.copy(
                    titleAr = titleAr.trim().ifEmpty { item.titleAr },
                    messageAr = messageAr.trim().ifEmpty { titleAr.trim().ifEmpty { item.messageAr } },
                    timeHHmm = timeHHmm.trim().ifEmpty { item.timeHHmm },
                    soundNameAr = soundNameAr.trim().ifEmpty { item.soundNameAr },
                    audioUrl = audioUrl.trim().ifEmpty { item.audioUrl },
                    isEnabled = isEnabled
                )
            } else item
        }
        saveCreatorReminders(updated)
    }

    fun toggleCreatorReminder(id: String, enabled: Boolean) {
        val updated = _creatorReminders.value.map { item ->
            if (item.id == id) item.copy(isEnabled = enabled) else item
        }
        saveCreatorReminders(updated)
    }

    fun deleteCreatorReminder(id: String) {
        saveCreatorReminders(_creatorReminders.value.filter { it.id != id })
    }
}
