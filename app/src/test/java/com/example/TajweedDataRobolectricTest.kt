package com.example

import com.example.data.local.AppPreferences
import com.example.data.local.TajweedData
import com.example.data.local.TajweedMarkCategory
import com.example.data.local.TajweedQuizCategory
import com.example.data.local.TajweedRuleCategory
import com.example.ui.screens.QuranHubSection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TajweedDataRobolectricTest {

    @Test
    fun tajweedData_coversAllRuleCategoriesWithExamplesAndConditions() {
        val byCategory = TajweedData.rules.groupBy { it.category }
        TajweedRuleCategory.entries.forEach { cat ->
            val items = byCategory[cat].orEmpty()
            assertTrue("Category $cat must have rules", items.isNotEmpty())
            items.forEach { rule ->
                assertTrue("Rule ${rule.id} must have examples", rule.examples.isNotEmpty())
                assertTrue("Rule ${rule.id} must have conditions", rule.conditions.isNotEmpty())
                assertTrue("Rule ${rule.id} must have rulingAr", rule.rulingAr.isNotBlank())
            }
        }
        assertEquals(TajweedData.rules.size, TajweedData.rules.map { it.id }.toSet().size)
    }

    @Test
    fun tajweedMarks_coversWaqfDabtAndMushafMarks() {
        val byCat = TajweedData.marks.groupBy { it.category }
        assertTrue((byCat[TajweedMarkCategory.WAQF]?.size ?: 0) >= 7)
        assertTrue((byCat[TajweedMarkCategory.DABT]?.size ?: 0) >= 10)
        assertTrue((byCat[TajweedMarkCategory.MUSHAF]?.size ?: 0) >= 3)

        val symbols = TajweedData.marks.map { it.symbol }
        listOf("مـ", "لا", "ج", "صلى", "قلى", "∴ ∴", "س", "ۢ", "ٓ", "۩", "۞").forEach { sym ->
            assertTrue("Expected mark symbol $sym", symbols.contains(sym))
        }
    }

    @Test
    fun tajweedInfoAndQuiz_areValidAndCategorized() {
        assertTrue(TajweedData.infoTopics.size >= 9)
        assertTrue(TajweedData.quizQuestions.size >= 25)
        TajweedData.quizQuestions.forEach { q ->
            assertTrue(q.options.size >= 4)
            assertTrue(q.correctIndex in q.options.indices)
            assertTrue(q.explanationAr.isNotBlank())
        }
        val quizCategories = TajweedData.quizQuestions.map { it.category }.toSet()
        TajweedQuizCategory.entries.filter { it != TajweedQuizCategory.ALL }.forEach { cat ->
            assertTrue("Quiz category $cat must have questions", quizCategories.contains(cat))
        }
    }

    @Test
    fun tajweedFontSize_clampsAndPersists() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = AppPreferences(context)

        prefs.setTajweedFontSize(22)
        assertEquals(22, prefs.tajweedFontSize.value)

        prefs.setTajweedFontSize(5)
        assertEquals(12, prefs.tajweedFontSize.value)

        prefs.setTajweedFontSize(50)
        assertEquals(28, prefs.tajweedFontSize.value)
    }

    @Test
    fun quranHubSection_replacesSmartRecitationWithTajweed() {
        assertTrue(QuranHubSection.entries.contains(QuranHubSection.TAJWEED))
        assertTrue(QuranHubSection.entries.none { it.name == "SMART_RECITATION" })
    }
}
