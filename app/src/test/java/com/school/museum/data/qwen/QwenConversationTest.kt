package com.school.museum.data.qwen

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QwenConversationTest {

    private val service = QwenService()

    @Test
    fun `context selection keeps newest turns in chronological order`() {
        val turns = listOf(
            QwenConversationTurn("user", "old question"),
            QwenConversationTurn("assistant", "old answer"),
            QwenConversationTurn("user", "new question"),
            QwenConversationTurn("assistant", "new answer")
        )

        val selected = service.selectConversationTurns(turns, maxChars = 24)

        assertEquals(listOf("new question", "new answer"), selected.map { it.content })
    }

    @Test
    fun `latest oversized turn is retained but truncated`() {
        val selected = service.selectConversationTurns(
            turns = listOf(QwenConversationTurn("user", "a".repeat(200))),
            maxChars = 50
        )

        assertEquals(1, selected.size)
        assertEquals(50, selected.single().content.length)
    }

    @Test
    fun `blank turns are excluded from model context`() {
        val selected = service.selectConversationTurns(
            turns = listOf(
                QwenConversationTurn("user", "   "),
                QwenConversationTurn("assistant", "Useful answer")
            ),
            maxChars = 100
        )

        assertEquals(1, selected.size)
        assertTrue(selected.single().content == "Useful answer")
    }
}
