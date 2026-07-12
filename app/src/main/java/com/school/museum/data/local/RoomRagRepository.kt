package com.school.museum.data.local

import com.school.museum.data.qwen.QwenArtworkRecognition
import java.text.Normalizer
import kotlin.math.max

class RoomRagRepository(private val dao: MuseumDao) {

    suspend fun retrieve(
        museumId: Int,
        recognition: QwenArtworkRecognition,
        limit: Int = 5
    ): RagMatch {
        val artwork = ArtworkRagMatcher.findBestMatch(
            artworks = dao.getAllArtworks(),
            museumId = museumId,
            recognition = recognition
        )

        val chunks = if (artwork != null) {
            dao.getKnowledgeChunksByMuseum(artwork.museumId)
                .filter { ArtworkRagMatcher.normalize(it.artworkName) == ArtworkRagMatcher.normalize(artwork.name) }
                .take(limit)
        } else {
            emptyList()
        }
        return RagMatch(artwork, chunks)
    }
}

/**
 * Pure matcher so multilingual and typo-tolerant retrieval can be unit tested without Room.
 */
object ArtworkRagMatcher {
    fun findBestMatch(
        artworks: List<ArtworkEntity>,
        museumId: Int,
        recognition: QwenArtworkRecognition
    ): ArtworkEntity? {
        val terms = buildTerms(recognition)
        return artworks
            .map { artwork -> artwork to score(artwork, terms, museumId) }
            .maxByOrNull { it.second }
            ?.takeIf { it.second >= MIN_ARTWORK_SCORE }
            ?.first
    }

    private fun buildTerms(recognition: QwenArtworkRecognition): List<MatchTerm> {
        return buildList {
            add(MatchTerm(recognition.artworkName, TITLE_WEIGHT))
            add(MatchTerm(recognition.artist, ARTIST_WEIGHT))
            recognition.tags.forEach { add(MatchTerm(it, TAG_WEIGHT)) }
            add(MatchTerm(recognition.summary, SUMMARY_WEIGHT))
        }.mapNotNull { term ->
            term.copy(value = normalize(term.value)).takeIf { isSearchable(it.value) }
        }
    }

    private fun score(candidate: ArtworkEntity, terms: List<MatchTerm>, museumId: Int): Int {
        val aliases = buildList {
            add(candidate.name)
            addAll(candidate.tags.split(','))
        }.map(::normalize).filter(::isSearchable).distinct()
        val artist = normalize(candidate.artist)
        var score = if (candidate.museumId == museumId) MUSEUM_CONTEXT_SCORE else 0

        terms.forEach { term ->
            val aliasScore = aliases.maxOfOrNull { alias -> aliasSimilarity(term.value, alias) } ?: 0
            val artistScore = aliasSimilarity(term.value, artist) / 2
            score += max(aliasScore, artistScore) * term.weight
        }
        return score
    }

    private fun aliasSimilarity(term: String, alias: String): Int {
        if (term == alias) return EXACT_SCORE
        if (term.length >= 3 && alias.length >= 3 && (term.contains(alias) || alias.contains(term))) {
            return CONTAINS_SCORE
        }

        val similarity = max(
            characterBigramSimilarity(term, alias),
            normalizedEditSimilarity(term, alias)
        )
        return when {
            similarity >= 0.88 -> HIGH_FUZZY_SCORE
            similarity >= 0.74 -> MEDIUM_FUZZY_SCORE
            similarity >= 0.62 && (term.length >= 5 || containsHan(term)) -> LOW_FUZZY_SCORE
            else -> 0
        }
    }

    private fun characterBigramSimilarity(first: String, second: String): Double {
        if (first.length < 2 || second.length < 2) return 0.0
        val firstBigrams = first.windowed(2).groupingBy { it }.eachCount().toMutableMap()
        val secondBigrams = second.windowed(2).groupingBy { it }.eachCount()
        var overlap = 0
        secondBigrams.forEach { (bigram, count) ->
            val available = firstBigrams[bigram] ?: 0
            overlap += minOf(available, count)
            firstBigrams[bigram] = available - minOf(available, count)
        }
        return (2.0 * overlap) / ((first.length - 1) + (second.length - 1))
    }

    private fun normalizedEditSimilarity(first: String, second: String): Double {
        val longer = max(first.length, second.length)
        if (longer == 0) return 1.0
        val previous = IntArray(second.length + 1) { it }
        val current = IntArray(second.length + 1)
        first.forEachIndexed { row, firstChar ->
            current[0] = row + 1
            second.forEachIndexed { column, secondChar ->
                current[column + 1] = minOf(
                    current[column] + 1,
                    previous[column + 1] + 1,
                    previous[column] + if (firstChar == secondChar) 0 else 1
                )
            }
            current.copyInto(previous)
        }
        return 1.0 - previous[second.length].toDouble() / longer
    }

    fun normalize(value: String): String {
        return Normalizer.normalize(value.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .replace(Regex("[^a-z0-9\\p{IsHan}]+"), "")
    }

    private fun isSearchable(value: String): Boolean = value.length >= 3 || containsHan(value)

    private fun containsHan(value: String): Boolean = value.any { it in '\u4e00'..'\u9fff' }

    private data class MatchTerm(val value: String, val weight: Int)

    private const val TITLE_WEIGHT = 4
    private const val TAG_WEIGHT = 2
    private const val ARTIST_WEIGHT = 1
    private const val SUMMARY_WEIGHT = 1
    private const val MUSEUM_CONTEXT_SCORE = 10
    private const val EXACT_SCORE = 55
    private const val CONTAINS_SCORE = 40
    private const val HIGH_FUZZY_SCORE = 32
    private const val MEDIUM_FUZZY_SCORE = 22
    private const val LOW_FUZZY_SCORE = 14
    private const val MIN_ARTWORK_SCORE = 100
}

data class RagMatch(
    val artwork: ArtworkEntity?,
    val chunks: List<KnowledgeChunkEntity>
) {
    val isVerified: Boolean get() = artwork != null && chunks.isNotEmpty()
}
