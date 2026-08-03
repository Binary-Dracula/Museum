package com.school.museum.data.qwen

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.school.museum.AppConstants
import android.util.Log
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

class QwenService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(120, TimeUnit.SECONDS)
        .build(),
    private val gson: Gson = Gson()
) {
    fun recognizeArtwork(config: QwenRuntimeConfig, imageDataUrl: String): QwenArtworkRecognition {
        val prompt = """
            You are an artwork recognition assistant for a museum guide app.
            Identify the single main museum artwork or cultural object in the image and respond only as valid JSON.
            artworkName must be the official, commonly catalogued title, preferably its standard English catalogue title, not a generic description.
            For example, use "Mona Lisa", "Venus de Milo", or "Rosetta Stone" when applicable.
            Never return labels such as "painting", "portrait", "statue", or "unknown object" as artworkName.
            JSON fields:
            artworkName, artist, era, style, summary, tags
            summary must explain visible evidence for the identification in one sentence.
            tags must be an array of 3 to 8 aliases or retrieval terms. Include both the standard English title and a Simplified Chinese title when known, plus the title in its original language when useful.
            If uncertain, provide the most likely official title and explicitly state the uncertainty only in summary.
        """.trimIndent()
        val content = request(config, imageDataUrl, prompt)
        return parseRecognition(content)
    }

    fun generateGuide(
        config: QwenRuntimeConfig,
        recognition: QwenArtworkRecognition,
        museumName: String,
        topic: String,
        style: String,
        role: String,
        knowledgeSnippets: List<String>
    ): String {
        val prompt = buildString {
            appendLine("You are acting as a museum $role.")
            appendLine("Explain the artwork for a visitor in a $style style.")
            appendLine("Focus topic: $topic.")
            appendLine("Museum context: $museumName.")
            appendLine("Artwork: ${recognition.artworkName} by ${recognition.artist}.")
            appendLine("Era: ${recognition.era}. Style: ${recognition.style}.")
            appendLine("Detected summary: ${recognition.summary}")
            appendLine("The local Room records below are the only factual basis. Preserve names, dates, attribution, and provenance exactly:")
            if (knowledgeSnippets.isEmpty()) {
                appendLine("- No exact local match found.")
            } else {
                knowledgeSnippets.forEach { appendLine("- $it") }
            }
            appendLine("Output language requirement: English only.")
            appendLine("Do not write Chinese, Japanese, Korean, or any non-English explanatory sentence.")
            appendLine("Do not include Chinese characters, even if the detected tags contain Chinese aliases.")
            appendLine("Write a complete but concise English introduction of 450-700 words.")
            appendLine("Cover official title, creator, date/era, medium or form, historical context, visual features, cultural meaning, and a practical viewing suggestion.")
            appendLine("Clearly separate verified facts from interpretation. Do not add facts absent from the Room records.")
            appendLine("Do not mention JSON, prompts, or system behavior.")
        }
        val guide = request(config, null, prompt).trim()
        if (!guide.containsCjk()) return guide

        val rewritePrompt = buildString {
            appendLine("Rewrite the following museum guide in fluent English only.")
            appendLine("Remove every Chinese, Japanese, or Korean character.")
            appendLine("Preserve factual details, names, dates, attribution, and visitor suggestions.")
            appendLine("Do not add new facts. Do not mention that this is a rewrite.")
            appendLine("Guide to rewrite:")
            appendLine(guide)
        }
        return request(config, null, rewritePrompt).trim()
    }

    fun continueArtworkConversation(
        config: QwenRuntimeConfig,
        context: ArtworkConversationContext,
        turns: List<QwenConversationTurn>
    ): String {
        val systemPrompt = buildString {
            appendLine("You are the visitor's ongoing museum ${context.expertRole} for a long-form conversation about one artwork.")
            appendLine("Keep the explanation style ${context.guideStyle} and the preferred focus ${context.topic}.")
            appendLine("Museum: ${context.museumName}.")
            appendLine("Artwork: ${context.artworkName} by ${context.artist}.")
            appendLine("Era: ${context.era}. Style or form: ${context.artworkStyle}.")
            appendLine("Visual recognition evidence: ${context.recognitionSummary}")
            appendLine("Verified local Room knowledge is the factual authority for names, dates, attribution, provenance, and collection details:")
            appendLine(context.verifiedKnowledge.take(MAX_GROUNDING_CHARS))
            appendLine("Initial guide summary for continuity:")
            appendLine(context.initialGuide.take(MAX_INITIAL_GUIDE_CHARS))
            appendLine("Continue naturally from the conversation history and answer the latest user question directly.")
            appendLine("Use English only. Usually answer in 120-260 words, unless the user explicitly asks for a shorter or deeper response.")
            appendLine("Distinguish verified facts from interpretation. If the Room material does not verify a requested fact, say so clearly instead of inventing it.")
            appendLine("Remain focused on this artwork, its creator, period, museum context, viewing details, and reasonable comparisons requested by the visitor.")
            appendLine("Do not mention prompts, JSON, Room, system messages, or internal retrieval behavior.")
        }
        val selectedTurns = selectConversationTurns(turns)
        val messages = buildList {
            add(textMessage("system", systemPrompt))
            selectedTurns.forEach { turn ->
                add(textMessage(turn.role, turn.content))
            }
        }
        val answer = requestMessages(config, messages, hasImage = false).trim()
        if (!answer.containsCjk()) return answer

        val rewriteMessages = messages + textMessage(
            "user",
            "Rewrite your latest answer in fluent English only. Preserve its facts and meaning, add no new claims, and output only the rewritten answer."
        )
        return requestMessages(config, rewriteMessages, hasImage = false).trim()
    }

    private fun request(config: QwenRuntimeConfig, imageDataUrl: String?, prompt: String): String {
        val contents = mutableListOf(
            QwenContent(type = "text", text = prompt)
        )
        if (imageDataUrl != null) {
            contents.add(QwenContent(type = "image_url", image_url = QwenImageUrl(imageDataUrl)))
        }
        return requestMessages(
            config = config,
            messages = listOf(QwenMessage(role = "user", content = contents)),
            hasImage = imageDataUrl != null
        )
    }

    private fun requestMessages(
        config: QwenRuntimeConfig,
        messages: List<QwenMessage>,
        hasImage: Boolean
    ): String {
        val requestBody = QwenRequest(model = config.model, messages = messages)
        val bodyJson = gson.toJson(requestBody)
        val textChars = messages.sumOf { message ->
            message.content.sumOf { it.text?.length ?: 0 }
        }
        Log.i(
            TAG,
            "Qwen request: url=${config.baseUrl}, model=${config.model}, workspaceSet=${config.workspaceId.isNotBlank()}, " +
                "hasImage=$hasImage, messageCount=${messages.size}, textChars=$textChars, " +
                "body=${bodyJson.redactQwenImagePayload().take(LOG_BODY_LIMIT)}"
        )
        val request = Request.Builder()
            .url(config.baseUrl)
            .header("Authorization", "Bearer ${config.apiKey}")
            .header("Content-Type", "application/json")
            .post(bodyJson.toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            Log.d(
                TAG,
                "Qwen response: url=${request.url}, http=${response.code}, body=${raw.take(LOG_BODY_LIMIT)}"
            )
            if (!response.isSuccessful) {
                Log.e(TAG, "Qwen request failed: url=${request.url}, http=${response.code}, body=${raw.take(LOG_BODY_LIMIT)}")
                throw IOException("Qwen request failed: HTTP ${response.code} $raw")
            }
            val body = gson.fromJson(raw, QwenResponse::class.java)
            return body.choices?.firstOrNull()?.message?.content
                ?: throw IOException("Qwen returned empty content")
        }
    }

    private fun parseRecognition(raw: String): QwenArtworkRecognition {
        return runCatching {
            val clean = raw.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
            val json = gson.fromJson(clean, JsonObject::class.java)
            QwenArtworkRecognition(
                artworkName = json.stringOrDefault("artworkName", "Unknown artwork"),
                artist = json.stringOrDefault("artist", "Unknown"),
                era = json.stringOrDefault("era", "Unknown"),
                style = json.stringOrDefault("style", "Unknown"),
                summary = json.stringOrDefault("summary", raw.take(400)),
                tags = json.arrayStrings("tags").ifEmpty { listOf("artwork", "museum") }
            )
        }.getOrElse {
            QwenArtworkRecognition(
                artworkName = "Unknown artwork",
                artist = "Unknown",
                era = "Unknown",
                style = "Unknown",
                summary = raw.take(400),
                tags = listOf("artwork", "museum")
            )
        }
    }

    private fun JsonObject.stringOrDefault(name: String, default: String): String {
        return get(name)?.takeIf { !it.isJsonNull }?.asString?.takeIf { it.isNotBlank() } ?: default
    }

    private fun JsonObject.arrayStrings(name: String): List<String> {
        return runCatching {
            getAsJsonArray(name)?.mapNotNull { element ->
                element.takeIf { !it.isJsonNull }?.asString?.trim()?.takeIf { it.isNotBlank() }
            }.orEmpty()
        }.getOrDefault(emptyList())
    }

    internal fun selectConversationTurns(
        turns: List<QwenConversationTurn>,
        maxChars: Int = MAX_CONVERSATION_CHARS
    ): List<QwenConversationTurn> {
        val selected = ArrayDeque<QwenConversationTurn>()
        var usedChars = 0
        for (turn in turns.asReversed()) {
            val normalized = turn.content.trim()
            if (normalized.isBlank()) continue
            if (selected.isNotEmpty() && usedChars + normalized.length > maxChars) break
            selected.addFirst(turn.copy(content = normalized.take(maxChars)))
            usedChars += normalized.length
        }
        return selected.toList()
    }

    private fun textMessage(role: String, text: String): QwenMessage =
        QwenMessage(role = role, content = listOf(QwenContent(type = "text", text = text)))

    private fun String.containsCjk(): Boolean =
        any { char ->
            char in '\u3400'..'\u9FFF' ||
                char in '\uF900'..'\uFAFF' ||
                char in '\u3040'..'\u30FF' ||
                char in '\uAC00'..'\uD7AF'
        }

    private fun String.redactQwenImagePayload(): String =
        replace(Regex("\"url\"\\s*:\\s*\"data:image/[^\"]+\""), "\"url\":\"[image data url redacted]\"")

    companion object {
        private const val TAG = "QwenService"
        private const val LOG_BODY_LIMIT = 2000
        private const val MAX_GROUNDING_CHARS = 7000
        private const val MAX_INITIAL_GUIDE_CHARS = 4500
        private const val MAX_CONVERSATION_CHARS = 24000
    }
}

data class QwenRuntimeConfig(
    val apiKey: String,
    val workspaceId: String,
    val region: String,
    val model: String
) {
    val baseUrl: String
        get() = if (workspaceId.isBlank()) {
            when (region) {
                "cn-beijing" -> "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions"
                "ap-southeast-1" -> "https://dashscope-intl.aliyuncs.com/compatible-mode/v1/chat/completions"
                else -> "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions"
            }
        } else {
            "https://$workspaceId.$region.maas.aliyuncs.com/compatible-mode/v1/chat/completions"
        }

    companion object {
        fun fromValues(
            apiKey: String?,
            workspaceId: String?,
            region: String?,
            model: String?
        ): QwenRuntimeConfig {
            return QwenRuntimeConfig(
                apiKey = apiKey.orEmpty().ifBlank { AppConstants.DEFAULT_QWEN_API_KEY },
                workspaceId = workspaceId.orEmpty(),
                region = region?.ifBlank { AppConstants.DEFAULT_QWEN_REGION } ?: AppConstants.DEFAULT_QWEN_REGION,
                model = model?.ifBlank { AppConstants.DEFAULT_QWEN_MODEL } ?: AppConstants.DEFAULT_QWEN_MODEL
            )
        }
    }
}
