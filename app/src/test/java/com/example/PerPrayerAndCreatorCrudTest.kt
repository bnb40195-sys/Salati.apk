package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.*
import com.example.data.models.BattleInfo
import com.example.data.models.PrayerType
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PerPrayerAndCreatorCrudTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("deeni_app_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("deeni_custom_content_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("deeni_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("custom_content_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun perPrayerIqamaAndPreAdhanDua_persistAndResetIndependently() {
        val prefs = AppPreferences(context)
        prefs.resetPerPrayerIqamaConfigs()
        prefs.resetPerPrayerPreAdhanDuas()

        val initialIqama = prefs.perPrayerIqamaConfigs.value
        val initialDuas = prefs.perPrayerPreAdhanDuas.value
        assertEquals(5, initialIqama.size)
        assertEquals(5, initialDuas.size)

        prefs.setPrayerIqamaConfig(
            PrayerType.FAJR,
            PrayerIqamaConfig(
                prayerKey = PrayerType.FAJR.name,
                enabled = false,
                minutesAfter = 25,
                soundId = "vibrate_only",
                customTextAr = "إقامة الفجر بعد ٢٥ دقيقة"
            )
        )
        prefs.setPrayerIqamaConfig(
            PrayerType.MAGHRIB,
            PrayerIqamaConfig(
                prayerKey = PrayerType.MAGHRIB.name,
                enabled = true,
                minutesAfter = 99, // clamped to 45
                soundId = "custom_snd_123",
                customTextAr = "أقيموا صلاة المغرب"
            )
        )
        prefs.setPrayerPreAdhanDuaConfig(
            PrayerType.ASR,
            PrayerPreAdhanDuaConfig(
                prayerKey = PrayerType.ASR.name,
                enabled = true,
                minutesBefore = 12,
                duaTextAr = "اللهم أعني على ذكرك وشكرك",
                soundId = "raw_salawat_muhammad"
            )
        )
        prefs.setPrayerPreAdhanDuaConfig(
            PrayerType.ISHA,
            PrayerPreAdhanDuaConfig(
                prayerKey = PrayerType.ISHA.name,
                enabled = false,
                minutesBefore = 0, // clamped to 1
                duaTextAr = "دعاء العشاء",
                soundId = "custom_snd_456"
            )
        )

        // Reload via fresh AppPreferences instance
        val reloaded = AppPreferences(context)
        val fajr = reloaded.perPrayerIqamaConfigs.value.getValue(PrayerType.FAJR)
        val maghrib = reloaded.perPrayerIqamaConfigs.value.getValue(PrayerType.MAGHRIB)
        val dhuhr = reloaded.perPrayerIqamaConfigs.value.getValue(PrayerType.DHUHR)
        assertFalse(fajr.enabled)
        assertEquals(25, fajr.minutesAfter)
        assertEquals("vibrate_only", fajr.soundId)
        assertEquals("إقامة الفجر بعد ٢٥ دقيقة", fajr.customTextAr)
        assertTrue(maghrib.enabled)
        assertEquals(PerPrayerAlertStore.MAX_IQAMA_MINUTES, maghrib.minutesAfter)
        assertEquals("custom_snd_123", maghrib.soundId)
        assertEquals(initialIqama.getValue(PrayerType.DHUHR).minutesAfter, dhuhr.minutesAfter)

        val asrDua = reloaded.perPrayerPreAdhanDuas.value.getValue(PrayerType.ASR)
        val ishaDua = reloaded.perPrayerPreAdhanDuas.value.getValue(PrayerType.ISHA)
        assertTrue(asrDua.enabled)
        assertEquals(12, asrDua.minutesBefore)
        assertEquals("اللهم أعني على ذكرك وشكرك", asrDua.duaTextAr)
        assertEquals("raw_salawat_muhammad", asrDua.soundId)
        assertFalse(ishaDua.enabled)
        assertEquals(PerPrayerAlertStore.MIN_PRE_ADHAN_MINUTES, ishaDua.minutesBefore)
        assertEquals("custom_snd_456", ishaDua.soundId)

        // Apply to all
        reloaded.applyIqamaConfigToAll(PrayerIqamaConfig("", true, 18, "raw_adhan_complete", "توحيد"))
        assertTrue(reloaded.perPrayerIqamaConfigs.value.values.all { it.minutesAfter == 18 && it.soundId == "raw_adhan_complete" })

        reloaded.applyPreAdhanDuaToAll(PrayerPreAdhanDuaConfig("", true, 7, "دعاء موحد", "vibrate_only"))
        assertTrue(reloaded.perPrayerPreAdhanDuas.value.values.all { it.minutesBefore == 7 && it.duaTextAr == "دعاء موحد" })

        // Reset restores defaults
        reloaded.resetPerPrayerIqamaConfigs()
        reloaded.resetPerPrayerPreAdhanDuas()
        assertEquals(initialIqama, reloaded.perPrayerIqamaConfigs.value)
        assertEquals(initialDuas, reloaded.perPrayerPreAdhanDuas.value)
    }

    @Test
    fun islamicQAs_andIslamPillars_crudAndEmptyListPersistence() {
        val cm = CustomContentManager(context)
        cm.resetQAs()
        val defaultCount = QuestionsDataset.religiousQuestions.size
        assertEquals(defaultCount, cm.islamicQAs.value.size)

        cm.addCustomQA("سؤال تجريبي", "إجابة تجريبية", "فقه", "دليل")
        val added = cm.islamicQAs.value.first()
        assertEquals("سؤال تجريبي", added.questionAr)

        cm.updateQA(added.id, "سؤال معدل", "إجابة معدلة", "عقيدة", "دليل معدل")
        val updated = cm.islamicQAs.value.first { it.id == added.id }
        assertEquals("سؤال معدل", updated.questionAr)
        assertEquals("عقيدة", updated.categoryAr)

        // Delete all and confirm empty persists across reload
        cm.islamicQAs.value.map { it.id }.forEach { cm.deleteQA(it) }
        assertTrue(cm.islamicQAs.value.isEmpty())
        val reloaded = CustomContentManager(context)
        assertTrue(reloaded.islamicQAs.value.isEmpty())

        reloaded.resetQAs()
        assertEquals(defaultCount, reloaded.islamicQAs.value.size)

        // Islam pillars explicit empty persistence
        reloaded.resetIslamPillars()
        val pillarIds = reloaded.islamPillars.value.map { it.id }
        pillarIds.forEach { reloaded.deleteIslamPillar(it) }
        assertTrue(CustomContentManager(context).islamPillars.value.isEmpty())
        reloaded.resetIslamPillars()
        assertEquals(PillarsAndPrayersData.islamPillars.size, reloaded.islamPillars.value.size)
    }

    @Test
    fun extendedIslamicStore_fullCrudAndReset() {
        val cm = CustomContentManager(context)
        val store = cm.extendedIslamicStore

        // General QAs
        store.resetGeneralQAs()
        store.addGeneralQA("ما أكبر محيط؟", "الهادئ", "جغرافيا", "حرف هـ", "سهل")
        val gen = store.generalQAs.value.first()
        store.updateGeneralQA(gen.id, "ما أعمق محيط؟", "المحيط الهادئ", "جغرافيا", "", "متوسط")
        assertEquals("ما أعمق محيط؟", CustomContentManager(context).generalQAs.value.first { it.id == gen.id }.questionAr)
        store.deleteGeneralQA(gen.id)
        assertEquals(QuestionsDataset.generalQuestions.size, store.generalQAs.value.size)

        // Asmaul Husna
        store.resetAsmaulHusna()
        store.addAsmaulHusna("اسم تجريبي", "معنى", "شرح", "دليل", "فائدة")
        val asma = store.asmaulHusna.value.last()
        store.updateAsmaulHusna(asma.id, "اسم معدل", "معنى٢", "شرح", "دليل", "فائدة")
        assertEquals("اسم معدل", CustomContentManager(context).asmaulHusna.value.last().nameAr)
        store.deleteAsmaulHusna(asma.id)
        assertEquals(AsmaulHusnaData.names.size, store.asmaulHusna.value.size)

        // Battles / Conquests / Saraya
        for (group in listOf("battle", "conquest", "saraya")) {
            store.resetBattles(group)
            store.addBattle(group, BattleInfo("", "سجل $group", "2 هـ", "624 م", "قائد", "أطراف", "تفاصيل", "نصر", isMajor = true))
            val flow = when (group) {
                "conquest" -> store.majorConquests
                "saraya" -> store.majorSaraya
                else -> store.battles
            }
            val added = flow.value.first()
            store.updateBattle(group, added.copy(nameAr = "معدل $group"))
            assertEquals("معدل $group", flow.value.first().nameAr)
            store.deleteBattle(group, added.id)
        }

        // Inventions
        store.resetInventions()
        store.addInvention("الأسطرلاب المعدل", "عالم", "بغداد", "آلية", "أثر", "فلك")
        val inv = store.inventions.value.first()
        store.updateInvention(inv.id, "الأسطرلاب الجديد", "عالم", "بغداد", "آلية", "أثر", "فلك")
        assertEquals("الأسطرلاب الجديد", CustomContentManager(context).inventions.value.first().nameAr)
        store.deleteInvention(inv.id)
        assertEquals(IslamicKnowledgeData.inventions.size, store.inventions.value.size)

        // Hijri months & guides (including empty-list persistence for guides)
        store.resetHijriMonths()
        store.addHijriMonth(HijriMonthEntry("", 0, "شهر تجريبي", true, "وصف", "", "", "", "", ""))
        val hm = store.hijriMonths.value.last()
        store.updateHijriMonth(hm.copy(nameAr = "شهر معدل", isSacredMonth = false))
        assertFalse(CustomContentManager(context).hijriMonths.value.last().isSacredMonth)
        store.deleteHijriMonth(hm.id)

        store.resetHijriGuides()
        store.hijriGuides.value.map { it.id }.forEach { store.deleteHijriGuide(it) }
        assertTrue(CustomContentManager(context).hijriGuides.value.isEmpty())
        store.resetHijriGuides()
        assertEquals(HijriMonthsData.guideTopics.size, store.hijriGuides.value.size)

        // Hadiths
        store.resetHadiths()
        store.addHadith("صحيح مسلم", "الإيمان", "أبو هريرة", "نص حديث تجريبي", "شرح", "صحيح")
        val hd = store.sunnahHadiths.value.first()
        store.updateHadith(hd.id, "صحيح مسلم", "الإيمان", "أبو هريرة", "نص معدل", "شرح٢", "صحيح")
        assertEquals("نص معدل", CustomContentManager(context).sunnahHadiths.value.first { it.id == hd.id }.textAr)
        store.deleteHadith(hd.id)
        assertEquals(SunnahDataset.hadiths.size, store.sunnahHadiths.value.size)
    }

    @Test
    fun creedAndSignsStore_fullCrudAndReset() {
        val cm = CustomContentManager(context)
        val store = cm.creedAndSignsStore

        store.resetTawheedIntro()
        store.updateTawheedIntro(TawheedData.intro.copy(titleAr = "مقدمة معدلة"))
        assertEquals("مقدمة معدلة", CustomContentManager(context).tawheedIntro.value.titleAr)
        store.resetTawheedIntro()
        assertEquals(TawheedData.intro.titleAr, store.tawheedIntro.value.titleAr)

        store.resetTawheedDivisions()
        store.addTawheedDivision("قسم تجريبي", "ملخص", "دليل", "شرح", "تطبيق")
        val div = store.tawheedDivisions.value.last()
        store.updateTawheedDivision(div.id, "قسم معدل", "ملخص", "دليل", "شرح", "تطبيق")
        assertEquals("قسم معدل", store.tawheedDivisions.value.last().titleAr)
        store.tawheedDivisions.value.map { it.id }.forEach { store.deleteTawheedDivision(it) }
        assertTrue(CustomContentManager(context).tawheedDivisions.value.isEmpty())
        store.resetTawheedDivisions()
        assertEquals(TawheedData.divisions.size, store.tawheedDivisions.value.size)

        store.resetTawheedConditions()
        store.addTawheedCondition("شرط تجريبي", "ضده", "دليل", "شرح")
        val cond = store.tawheedConditions.value.last()
        store.updateTawheedCondition(cond.id, "شرط معدل", "ضده", "دليل", "شرح")
        store.deleteTawheedCondition(cond.id)
        assertEquals(TawheedData.conditions.size, store.tawheedConditions.value.size)

        store.resetIslamNullifiers()
        store.addIslamNullifier("ناقض تجريبي", "ملخص", "دليل", "شرح", "وقاية")
        val nul = store.islamNullifiers.value.last()
        store.updateIslamNullifier(nul.id, "ناقض معدل", "ملخص", "دليل", "شرح", "وقاية")
        store.deleteIslamNullifier(nul.id)
        assertEquals(TawheedData.nullifiers.size, store.islamNullifiers.value.size)

        store.resetYawmAlWaeed()
        store.updateYawmAlWaeed(SignsOfHourDataset.yawmAlWaeed.copy(titleAr = "عنوان معدل"))
        assertEquals("عنوان معدل", CustomContentManager(context).yawmAlWaeed.value.titleAr)
        store.resetYawmAlWaeed()
        assertEquals(SignsOfHourDataset.yawmAlWaeed.titleAr, store.yawmAlWaeed.value.titleAr)

        store.resetMinorSigns()
        store.addMinorSign(MinorSignEntry("", 0, "صغرى تجريبية", "ظهرت", MinorSignIconType.SCROLL, true, "ملخص", "", "", "", "", ""))
        val minor = store.minorSigns.value.last()
        store.updateMinorSign(minor.copy(titleAr = "صغرى معدلة"))
        assertEquals("صغرى معدلة", CustomContentManager(context).minorSigns.value.last().titleAr)
        store.deleteMinorSign(minor.id)
        assertEquals(SignsOfHourDataset.minorSigns.size, store.minorSigns.value.size)

        store.resetMajorSigns()
        store.addMajorSign(MajorSignEntry("", 0, "شارة", "كبرى تجريبية", "ملخص", true, MajorSignVisualType.SMOKE, "", "", "", "", ""))
        val major = store.majorSigns.value.last()
        store.updateMajorSign(major.copy(titleAr = "كبرى معدلة"))
        assertEquals("كبرى معدلة", CustomContentManager(context).majorSigns.value.last().titleAr)
        store.deleteMajorSign(major.id)
        assertEquals(SignsOfHourDataset.majorSigns.size, store.majorSigns.value.size)
    }
}
