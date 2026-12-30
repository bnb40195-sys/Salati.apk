package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppPreferences
import com.example.data.local.WuduData
import com.example.data.local.WuduSectionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WuduAndPreferencesRobolectricTest {

    @Test
    fun wuduData_containsAllConditionsPillarsSunnahsRulingsNullifiersDuasAndOrderedSteps() {
        assertEquals(10, WuduData.methodSteps.size)
        assertEquals((1..10).toList(), WuduData.methodSteps.map { it.stepNumber })

        val bySection = WuduData.knowledgeItems.groupBy { it.section }
        assertTrue((bySection[WuduSectionType.CONDITIONS]?.size ?: 0) >= 6)
        assertTrue((bySection[WuduSectionType.PILLARS]?.size ?: 0) >= 6)
        assertTrue((bySection[WuduSectionType.SUNNAHS]?.size ?: 0) >= 6)
        assertTrue((bySection[WuduSectionType.RULINGS]?.size ?: 0) >= 5)
        assertTrue((bySection[WuduSectionType.NULLIFIERS]?.size ?: 0) >= 6)
        assertTrue((bySection[WuduSectionType.DUAS]?.size ?: 0) >= 2)
        assertTrue(WuduData.WUDU_VERSE_AR.contains("فَاغْسِلُوا وُجُوهَكُمْ"))
    }

    @Test
    fun wuduCustomVideoPath_persistsAndClearsCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("deeni_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        val prefs = AppPreferences(context)

        assertEquals("", prefs.wuduCustomVideoPath.value)
        prefs.setWuduCustomVideoPath("/tmp/wudu_demo.mp4")
        assertEquals("/tmp/wudu_demo.mp4", prefs.wuduCustomVideoPath.value)
        prefs.clearWuduCustomVideoPath()
        assertEquals("", prefs.wuduCustomVideoPath.value)
    }
}
