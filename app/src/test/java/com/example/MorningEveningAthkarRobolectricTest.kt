package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AlertSoundsCatalog
import com.example.data.local.CustomContentManager
import com.example.data.local.CustomIslamicContentStore
import com.example.data.local.FullAthkarDataset
import com.example.data.local.IslamicDataset
import com.example.data.services.ReminderAlarmReceiver
import com.example.data.services.SmartVoiceManager
import com.example.ui.screens.athkarAudioTracksForCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MorningEveningAthkarRobolectricTest {

    private val expectedTracks = listOf(
        "raw_athkar_morning_hisyam" to R.raw.athkar_morning_hisyam,
        "raw_athkar_morning_badr" to R.raw.athkar_morning_badr,
        "raw_athkar_evening_rawae" to R.raw.athkar_evening_rawae,
        "raw_athkar_evening_badr" to R.raw.athkar_evening_badr
    )

    @Test
    fun fourNewAthkarSounds_areRegisteredNormalizedAndResolveToRawResources() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val voiceManager = SmartVoiceManager(context)
        val pkg = context.packageName
        try {
            expectedTracks.forEach { (id, expectedRes) ->
                assertTrue(
                    "Sound $id missing from AlertSoundsCatalog.builtInAlertSounds",
                    AlertSoundsCatalog.builtInAlertSounds.any { it.id == id }
                )
                assertEquals(id, AlertSoundsCatalog.normalizeSoundId(id))
                assertEquals(expectedRes, voiceManager.resolveRawResId(id))
                assertEquals(expectedRes, ReminderAlarmReceiver.resolveRawResId(id))

                val datasetEntry = IslamicDataset.adhanList.firstOrNull { it.first.first == id }
                assertTrue("Sound $id missing from IslamicDataset.adhanList", datasetEntry != null)
                val rawName = id.removePrefix("raw_")
                assertEquals(
                    "android.resource://$pkg/raw/$rawName",
                    ReminderAlarmReceiver.resolveBundledResourceUri(context, datasetEntry!!.second).toString()
                )
            }
        } finally {
            voiceManager.release()
        }
    }

    @Test
    fun customContentManager_mergesFourNewAthkarPresetsWithAthkarCategory() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val contentPrefs = context.getSharedPreferences("deeni_custom_content", Context.MODE_PRIVATE)
        contentPrefs.edit().putString(
            "custom_adhans_v3",
            """[{"id":"raw_adhan_complete","nameAr":"الأذان الكامل","descriptionAr":"وصف","audioUrl":"android.resource://com.example/raw/adhan_complete","category":"adhan","isPreset":true}]"""
        ).commit()

        val manager = CustomContentManager(context)
        val audiosById = manager.adhanAudios.value.associateBy { it.id }
        expectedTracks.forEach { (id, _) ->
            val audio = audiosById[id]
            assertTrue("Preset $id should be merged into adhanAudios", audio != null)
            assertEquals("athkar", audio!!.category)
            assertTrue(audio.isPreset)
        }
    }

    @Test
    fun athkarAudioTracksForCategory_mapsMorningAndEveningCorrectly() {
        val morningIds = athkarAudioTracksForCategory("morning").map { it.soundId }
        val eveningIds = athkarAudioTracksForCategory("evening").map { it.soundId }
        assertEquals(listOf("raw_athkar_morning_hisyam", "raw_athkar_morning_badr"), morningIds)
        assertEquals(listOf("raw_athkar_evening_rawae", "raw_athkar_evening_badr"), eveningIds)
        assertTrue(athkarAudioTracksForCategory("sleep_adhkar").isEmpty())
    }

    @Test
    fun morningAndEveningDatasets_areCompleteUniqueAndWatermarkFree() {
        val morning = FullAthkarDataset.morningAdhkar
        val evening = FullAthkarDataset.eveningAdhkar
        assertEquals(18, morning.size)
        assertEquals(12, evening.size)

        assertEquals(morning.size, morning.map { it.id }.toSet().size)
        assertEquals(evening.size, evening.map { it.id }.toSet().size)

        // Morning wording fix vs PDF typo ("هذه الليلة")
        val m1 = morning.first { it.id == "m_1" }
        assertTrue(m1.textAr.contains("هَذَا الْيَوْمِ"))
        assertFalse(m1.textAr.contains("اللَّيْلَةِ"))

        // Evening wording check
        val e1 = evening.first { it.id == "e_1" }
        assertTrue(e1.textAr.contains("هَذِهِ اللَّيْلَةِ"))

        // Ensure complete verses (no ellipsis truncation) and zero promotional handles
        val e6 = evening.first { it.id == "e_6" }
        assertFalse(e6.textAr.contains("..."))
        assertTrue(e6.textAr.contains("فَانصُرْنَا عَلَى الْقَوْمِ الْكَافِرِينَ"))

        (morning + evening).forEach { item ->
            val combined = "${item.textAr} ${item.benefitAr} ${item.sourceAr}"
            assertFalse("Unexpected promo handle in ${item.id}", combined.contains("@Athkari"))
            assertFalse("Unexpected telegram handle in ${item.id}", combined.contains("Athkari1_bot"))
        }
    }

    @Test
    fun customIslamicContentStore_mergesNewPdfAthkarAndRespectsLaterDeletions() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("test_adhkar_merge_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .clear()
            .putString(
                "custom_adhkar_v1",
                """[{"id":"m_1","category":"morning","textAr":"نص مخصص","benefitAr":"فضل","targetCount":1,"sourceAr":"مسلم"}]"""
            )
            .commit()

        // First load after upgrade merges the 14 new PDF morning/evening items without touching m_1 edit
        val store = CustomIslamicContentStore(prefs)
        val afterMerge = store.adhkarItems.value
        assertEquals("نص مخصص", afterMerge.first { it.id == "m_1" }.textAr)
        FullAthkarDataset.morningEveningPdfAdditionIds.forEach { newId ->
            assertTrue("Missing merged preset $newId", afterMerge.any { it.id == newId })
        }

        // User deletes m_11; reloading should NOT re-add m_11
        store.deleteDhikr("m_11")
        val reloadedStore = CustomIslamicContentStore(prefs)
        assertFalse(reloadedStore.adhkarItems.value.any { it.id == "m_11" })
        assertTrue(reloadedStore.adhkarItems.value.any { it.id == "e_12" })
    }
}
