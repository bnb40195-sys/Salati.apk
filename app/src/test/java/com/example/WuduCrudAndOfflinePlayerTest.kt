package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppPreferences
import com.example.data.local.WuduKnowledgeItem
import com.example.data.local.WuduMethodStep
import com.example.data.local.WuduSectionType
import com.example.ui.components.wuduStepDrawableRes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WuduCrudAndOfflinePlayerTest {

    @Test
    fun wuduStepDrawableRes_mapsAllTenStepsToDistinctOfflineResources() {
        val keys = listOf("intention", "hands", "mouth", "nose", "face", "arms", "head", "ears", "feet", "dua")
        val resolved = keys.map { wuduStepDrawableRes(it) }
        assertEquals("All 10 Wudu steps must map to distinct offline drawables", 10, resolved.toSet().size)
        assertTrue(resolved.all { it != 0 })
    }

    @Test
    fun appPreferences_supportsFullCrudForWuduStepsAndKnowledgeItems() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("deeni_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        val prefs = AppPreferences(context)

        val defaultStepCount = prefs.wuduMethodSteps.value.size
        val customStep = WuduMethodStep(
            id = "custom_step_test",
            stepNumber = 99,
            titleAr = "خطوة تجريبية",
            shortBadgeAr = "سنة",
            repeatCount = 2,
            isPillar = false,
            instructionAr = "شرح الخطوة التجريبية",
            tipAr = "ملاحظة"
        )
        prefs.upsertWuduMethodStep(customStep)
        assertEquals(defaultStepCount + 1, prefs.wuduMethodSteps.value.size)

        prefs.upsertWuduMethodStep(customStep.copy(titleAr = "خطوة معدّلة"))
        assertTrue(prefs.wuduMethodSteps.value.any { it.id == "custom_step_test" && it.titleAr == "خطوة معدّلة" })

        prefs.deleteWuduMethodStep("custom_step_test")
        assertEquals(defaultStepCount, prefs.wuduMethodSteps.value.size)

        val defaultItemCount = prefs.wuduKnowledgeItems.value.size
        val customItem = WuduKnowledgeItem(
            id = "custom_item_test",
            orderNumber = 99,
            section = WuduSectionType.RULINGS,
            titleAr = "حكم مضاف",
            badgeAr = "حكم",
            summaryAr = "ملخص تجريبي",
            detailsAr = "تفصيل تجريبي",
            evidenceAr = "دليل"
        )
        prefs.upsertWuduKnowledgeItem(customItem)
        assertEquals(defaultItemCount + 1, prefs.wuduKnowledgeItems.value.size)

        prefs.upsertWuduKnowledgeItem(customItem.copy(titleAr = "حكم معدّل"))
        assertTrue(prefs.wuduKnowledgeItems.value.any { it.id == "custom_item_test" && it.titleAr == "حكم معدّل" })

        prefs.deleteWuduKnowledgeItem("custom_item_test")
        assertEquals(defaultItemCount, prefs.wuduKnowledgeItems.value.size)

        prefs.resetWuduMethodSteps()
        prefs.resetWuduKnowledgeItems()
        assertEquals(defaultStepCount, prefs.wuduMethodSteps.value.size)
        assertEquals(defaultItemCount, prefs.wuduKnowledgeItems.value.size)
    }
}
