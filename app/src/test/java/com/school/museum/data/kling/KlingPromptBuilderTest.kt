package com.school.museum.data.kling

import com.school.museum.data.qwen.QwenArtworkRecognition
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KlingPromptBuilderTest {

    private val monaLisa = QwenArtworkRecognition(
        artworkName = "Mona Lisa",
        artist = "Leonardo da Vinci",
        era = "the early 16th century",
        style = "High Renaissance",
        summary = "A portrait with an enigmatic expression.",
        tags = emptyList()
    )

    @Test
    fun `fifteen second prompt requires first person native English speech`() {
        val prompt = KlingPromptBuilder.build(
            recognition = monaLisa,
            guide = "The portrait has a long history at the Louvre.",
            sourceSummary = "Leonardo painted the portrait in the early 16th century.",
            durationSeconds = 15
        )

        assertTrue(prompt.contains("15-second"))
        assertTrue(prompt.contains("Native English audio is required"))
        assertTrue(prompt.contains("I am Mona Lisa."))
        assertTrue(prompt.contains("I was created by Leonardo da Vinci"))
        assertTrue(prompt.contains("synchronized lips"))
        assertFalse(prompt.contains("static zoom-only clip.\n            Native English audio is optional"))
    }

    @Test
    fun `short clips receive a shorter exact dialogue`() {
        val fiveSecondNarration = KlingPromptBuilder.buildNarration(monaLisa, 5)
        val fifteenSecondNarration = KlingPromptBuilder.buildNarration(monaLisa, 15)

        assertTrue(fiveSecondNarration.split(" ").size < fifteenSecondNarration.split(" ").size)
        assertTrue(fiveSecondNarration.startsWith("I am Mona Lisa."))
    }

    @Test
    fun `unknown creator is not spoken as an artist name`() {
        val recognition = monaLisa.copy(artist = "Unknown", era = "Ancient Egypt")

        val narration = KlingPromptBuilder.buildNarration(recognition, 15)

        assertTrue(narration.contains("I come from Ancient Egypt."))
        assertFalse(narration.contains("created by Unknown"))
    }
}
