package com.example

import com.example.data.local.QuranRiwayahsDataset
import com.example.ui.screens.QuranHubSection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SmartRecitationRobolectricTest {

    @Test
    fun getEveryAyahUrl_formatsSurahAndAyahWithLeadingZeros() {
        assertEquals(
            "https://everyayah.com/data/Alafasy_128kbps/001001.mp3",
            QuranRiwayahsDataset.getEveryAyahUrl("alafasy", 1, 1)
        )
        assertEquals(
            "https://everyayah.com/data/MaherAlMuaiqly128kbps/002255.mp3",
            QuranRiwayahsDataset.getEveryAyahUrl("maher", 2, 255)
        )
        assertEquals(
            "https://everyayah.com/data/Abdurrahmaan_As-Sudais_192kbps/114006.mp3",
            QuranRiwayahsDataset.getEveryAyahUrl("sudais", 114, 6)
        )
        assertEquals(
            "https://everyayah.com/data/warsh/warsh_husary_64kbps/001007.mp3",
            QuranRiwayahsDataset.getEveryAyahUrl("husary_warsh", 1, 7)
        )
    }

    @Test
    fun getEveryAyahUrl_returnsNullForUnknownQariOrInvalidCoordinates() {
        assertNull(QuranRiwayahsDataset.getEveryAyahUrl("unknown_qari_id", 1, 1))
        assertNull(QuranRiwayahsDataset.getEveryAyahUrl("alafasy", 0, 1))
        assertNull(QuranRiwayahsDataset.getEveryAyahUrl("alafasy", 115, 1))
        assertNull(QuranRiwayahsDataset.getEveryAyahUrl("alafasy", 1, 0))
    }

    @Test
    fun allDefaultQaris_includeWideOnlineEveryAyahCoverage() {
        val allQaris = QuranRiwayahsDataset.getAllDefaultQaris()
        val onlineCapable = allQaris.filter { QuranRiwayahsDataset.getEveryAyahBaseUrl(it.id) != null }
        assertTrue("Expected at least 20 online Qaris, found ${onlineCapable.size}", onlineCapable.size >= 20)
        assertTrue(onlineCapable.any { it.id == "alafasy" })
        assertTrue(onlineCapable.any { it.id == "maher" })
        assertTrue(onlineCapable.any { it.id == "minshawi" })
        assertTrue(onlineCapable.any { it.id == "husary" })
    }

    @Test
    fun quranHubSection_restoresSmartRecitationRoute() {
        assertNotNull(QuranHubSection.SMART_RECITATION)
        assertTrue(QuranHubSection.entries.contains(QuranHubSection.SMART_RECITATION))
    }
}
