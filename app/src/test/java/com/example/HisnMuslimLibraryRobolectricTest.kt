package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.CustomContentManager
import com.example.data.local.HisnMuslimBuiltInItems
import com.example.data.local.HisnMuslimCatalog
import com.example.data.local.HisnMuslimOfflineMerger
import com.example.data.local.HisnMuslimRepository
import com.example.data.models.HisnChapterGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HisnMuslimLibraryRobolectricTest {

    @Test
    fun catalog_containsAll132OfficialChaptersWithValidUrls() {
        val chapters = HisnMuslimCatalog.allChapters
        assertEquals(132, chapters.size)
        assertEquals((1..132).toList(), chapters.map { it.id })

        chapters.forEach { ch ->
            assertTrue("Chapter ${ch.id} has blank title", ch.titleAr.isNotBlank())
            assertTrue(
                "Chapter ${ch.id} API url must be https://www.hisnmuslim.com/api/ar/",
                ch.apiUrl.startsWith("https://www.hisnmuslim.com/api/ar/")
            )
            assertTrue(
                "Chapter ${ch.id} audio url must be https://www.hisnmuslim.com/audio/ar/",
                ch.audioUrl.startsWith("https://www.hisnmuslim.com/audio/ar/")
            )
            assertTrue("Chapter ${ch.id} group should not be ALL", ch.group != HisnChapterGroup.ALL)
        }
    }

    @Test
    fun builtInItems_provideAuthenticOfflineEntriesAcrossCoreChapters() {
        val coreIds = listOf(1, 2, 6, 9, 10, 15, 25, 26, 27, 28, 34, 35, 49, 64, 96, 107, 115, 119, 129, 130)
        coreIds.forEach { id ->
            val list = HisnMuslimBuiltInItems.byChapter[id].orEmpty()
            assertTrue("Expected built-in items for chapter $id", list.isNotEmpty())
            list.forEach { item ->
                assertEquals(id, item.chapterId)
                assertTrue(item.textAr.isNotBlank())
                assertTrue(item.repeatCount >= 1)
                val dhikr = item.toDhikrItem("باب $id")
                assertEquals("hisn_ch_$id", dhikr.category)
                assertEquals(item.repeatCount, dhikr.targetCount)
            }
        }
    }

    @Test
    fun repositoryParsers_handleUtf8BomOfficialSchemaAndMirrorSchemas() {
        val indexWithBom = "\uFEFF{\"العربية\":[{\"ID\":1,\"TITLE\":\"أذكار الاستيقاظ من النوم\",\"AUDIO_URL\":\"http://www.hisnmuslim.com/audio/ar/1.mp3\",\"TEXT\":\"http://www.hisnmuslim.com/api/ar/1.json\"},{\"ID\":27,\"TITLE\":\"أذكار الصباح والمساء\",\"AUDIO_URL\":\"https://www.hisnmuslim.com/audio/ar/27.mp3\",\"TEXT\":\"https://www.hisnmuslim.com/api/ar/27.json\"}]}"
        val parsedIndex = HisnMuslimRepository.parseIndexJson(indexWithBom)
        assertEquals(2, parsedIndex.size)
        assertEquals(1, parsedIndex[0].id)
        assertEquals("https://www.hisnmuslim.com/audio/ar/1.mp3", parsedIndex[0].audioUrl)
        assertEquals("https://www.hisnmuslim.com/api/ar/1.json", parsedIndex[0].apiUrl)

        val chapterOfficial = "\uFEFF{\"أذكار الاستيقاظ\":[{\"ID\":10,\"ARABIC_TEXT\":\"الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا\",\"REPEAT\":3,\"AUDIO\":\"http://www.hisnmuslim.com/audio/ar/10.mp3\"}]}"
        val parsedOfficial = HisnMuslimRepository.parseChapterJson(1, chapterOfficial)
        assertEquals(1, parsedOfficial.size)
        assertEquals("الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا", parsedOfficial[0].textAr)
        assertEquals(3, parsedOfficial[0].repeatCount)
        assertEquals("https://www.hisnmuslim.com/audio/ar/10.mp3", parsedOfficial[0].audioUrl)

        val chapterMirror = "{\"title\":\"دعاء السفر\",\"content\":[{\"zekr\":\"سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا\",\"count\":1,\"footnote\":\"رواه مسلم\"}]}"
        val parsedMirror = HisnMuslimRepository.parseChapterJson(96, chapterMirror)
        assertEquals(1, parsedMirror.size)
        assertEquals("سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا", parsedMirror[0].textAr)
        assertEquals("رواه مسلم", parsedMirror[0].referenceAr)
    }

    @Test
    fun repository_loadsAll132ChaptersAndSearchesOfflineContent() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = HisnMuslimRepository(context)
        assertEquals(132, repo.chapters.value.size)

        val wakeEntries = repo.getOfflineEntries(1)
        assertTrue(wakeEntries.isNotEmpty())

        val searchResults = repo.searchEntries("الْكَرِيمِ")
        assertTrue("Expected offline search to match authentic Hisn Al-Muslim entries", searchResults.isNotEmpty())
    }

    @Test
    fun offlineBuiltInItems_coverAll132ChaptersAndMergeIntoCategoriesWithoutDuplicates() {
        val missing = (1..132).filter { HisnMuslimBuiltInItems.byChapter[it].isNullOrEmpty() }
        assertTrue("Expected zero missing Hisn Al-Muslim chapters offline, missing: $missing", missing.isEmpty())

        val context = ApplicationProvider.getApplicationContext<Context>()
        val base = CustomContentManager(context).adhkarItems.value
        val merged = HisnMuslimOfflineMerger.buildAllMergedItems(base)
        assertTrue("Expected merged list to be larger than base list", merged.size > base.size)

        val uniqueIds = merged.map { it.id }.toSet()
        assertEquals("Merged items should have unique IDs", merged.size, uniqueIds.size)
        assertTrue(
            "Expected all merged items to have non-blank Arabic text",
            merged.all { it.textAr.isNotBlank() && it.category.isNotBlank() }
        )
    }
}
