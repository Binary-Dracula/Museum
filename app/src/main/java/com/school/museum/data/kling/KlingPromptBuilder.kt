package com.school.museum.data.kling

import com.school.museum.data.qwen.QwenArtworkRecognition

object KlingPromptBuilder {

    fun build(
        recognition: QwenArtworkRecognition,
        guide: String,
        sourceSummary: String,
        durationSeconds: Int
    ): String {
        val duration = durationSeconds.coerceIn(5, 15)
        val narration = buildNarration(recognition, duration)
        return """
            Create a $duration-second cinematic museum-story video from the supplied first-frame image of ${clean(recognition.artworkName)}.
            Preserve the artwork's identity, composition, clothing, objects, and historical period. Do not produce a static zoom-only clip.
            Native English audio is required for the full clip. The spoken dialogue must be clearly audible and must use these exact words:
            "$narration"
            If the artwork has a clear principal human figure, let that figure deliver the dialogue as the artwork's first-person voice with natural English speech, synchronized lips, gentle eye movement, one expressive gesture, and restrained historically respectful motion.
            If there is no suitable speaking face, use the same dialogue as a warm first-person museum voice-over while the artifact or scene gains subtle physical motion, layered parallax, changing gallery light, reflections, and small historically appropriate environmental details.
            Structure the clip as a miniature story: begin by awakening the artwork, reveal one sense of its historical background during the spoken self-introduction, then end on a stable memorable view.
            Use subtle museum ambience beneath the voice. Keep the voice dominant and intelligible. No subtitles, captions, logos, watermarks, UI text, modern props, fantasy additions, distorted faces, or abrupt camera stretching.
            Verified historical context: ${clean(sourceSummary).take(650)}
            Guide context: ${clean(guide).take(500)}
        """.trimIndent()
    }

    internal fun buildNarration(
        recognition: QwenArtworkRecognition,
        durationSeconds: Int
    ): String {
        val name = clean(recognition.artworkName).ifBlank { "this artwork" }
        val artist = clean(recognition.artist).takeUnless(::isUnknown)
        val era = clean(recognition.era).takeUnless(::isUnknown)
        val origin = when {
            artist != null && era != null -> "I was created by $artist during $era."
            artist != null -> "I was created by $artist."
            era != null -> "I come from $era."
            else -> "I carry a story from the past."
        }
        return when {
            durationSeconds <= 5 -> "I am $name. Come closer and discover my story."
            durationSeconds <= 10 -> "I am $name. $origin Look closely, and discover the story I have carried through time."
            else -> "I am $name. $origin Behind my details lives a human story of art, history, and memory. Come closer, and let me share it with you."
        }
    }

    private fun clean(value: String): String =
        value.replace(Regex("[\\r\\n\\t]+"), " ")
            .replace('"', '\'')
            .replace(Regex("\\s+"), " ")
            .trim()

    private fun isUnknown(value: String): Boolean =
        value.isBlank() ||
            value.equals("unknown", ignoreCase = true) ||
            value.equals("unknown artist", ignoreCase = true) ||
            value.equals("anonymous", ignoreCase = true)
}
