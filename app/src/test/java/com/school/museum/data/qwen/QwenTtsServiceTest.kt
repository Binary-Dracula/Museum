package com.school.museum.data.qwen

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QwenTtsServiceTest {

    private val service = QwenTtsService()

    @Test
    fun `long guide is split below the API character limit`() {
        val paragraph = "Mona Lisa carries a layered history, and visitors can study her expression. "
        val text = paragraph.repeat(30)

        val chunks = service.splitText(text)

        assertTrue(chunks.size > 1)
        assertTrue(chunks.all { it.length <= 550 })
        assertEquals(text.replace(Regex("\\s+"), " ").trim(), chunks.joinToString(" "))
    }

    @Test
    fun `blank guide produces no requests`() {
        assertTrue(service.splitText("   \n ").isEmpty())
    }
}
