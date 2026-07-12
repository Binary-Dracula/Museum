package com.school.museum

import com.school.museum.data.local.MuseumSeedData
import com.school.museum.data.local.ArtworkRagMatcher
import com.school.museum.data.qwen.QwenArtworkRecognition
import org.junit.Test

import org.junit.Assert.*

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun ragCorpus_coversTwentyRepresentativeWorksForEveryConfiguredMuseum() {
        assertEquals(10, MuseumSeedData.topMuseums.size)
        MuseumSeedData.topMuseums.forEach { museum ->
            assertTrue(
                "${museum.name} should have exactly twenty searchable works",
                MuseumSeedData.sampleArtworks.count { it.museumId == museum.id } == 20
            )
        }
        assertEquals(200, MuseumSeedData.sampleArtworks.size)
        assertEquals(400, MuseumSeedData.knowledgeChunks.size)
        assertTrue(MuseumSeedData.sampleArtworks.all { artwork ->
            artwork.tags.any { character -> character in '\u4e00'..'\u9fff' }
        })
    }

    @Test
    fun ragMatcher_mapsChineseAndFuzzyRecognitionNamesToCanonicalArtwork() {
        val chineseMatch = ArtworkRagMatcher.findBestMatch(
            artworks = MuseumSeedData.sampleArtworks,
            museumId = 1,
            recognition = QwenArtworkRecognition("蒙娜丽莎", "", "", "", "", emptyList())
        )
        val typoMatch = ArtworkRagMatcher.findBestMatch(
            artworks = MuseumSeedData.sampleArtworks,
            museumId = 1,
            recognition = QwenArtworkRecognition("Mona Lsa", "Leonardo da Vinci", "", "", "", emptyList())
        )
        assertEquals("Mona Lisa", chineseMatch?.name)
        assertEquals("Mona Lisa", typoMatch?.name)
    }
}
