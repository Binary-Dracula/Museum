package com.school.museum.data.qwen

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

class QwenTtsService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(120, TimeUnit.SECONDS)
        .build(),
    private val gson: Gson = Gson()
) {

    fun synthesizeEnglish(config: QwenRuntimeConfig, text: String): List<String> {
        val chunks = splitText(text)
        if (chunks.isEmpty()) throw IOException("The guide has no text to synthesize.")
        return chunks.mapIndexed { index, chunk ->
            synthesizeChunk(config, chunk, index + 1, chunks.size)
        }
    }

    private fun synthesizeChunk(
        config: QwenRuntimeConfig,
        text: String,
        chunkNumber: Int,
        chunkCount: Int
    ): String {
        val payload = mapOf(
            "model" to MODEL,
            "input" to mapOf(
                "text" to text,
                "voice" to VOICE,
                "language_type" to "English"
            )
        )
        val payloadJson = gson.toJson(payload)
        val requestBuilder = Request.Builder()
            .url(endpoint(config.region))
            .header("Authorization", "Bearer ${config.apiKey}")
            .header("Content-Type", "application/json")
        if (config.workspaceId.isNotBlank()) {
            requestBuilder.header("X-DashScope-WorkSpace", config.workspaceId)
        }
        val request = requestBuilder
            .post(payloadJson.toRequestBody(JSON_MEDIA_TYPE))
            .build()

        Log.i(
            TAG,
            "Qwen TTS request: url=${request.url}, model=$MODEL, voice=$VOICE, " +
                "chunk=$chunkNumber/$chunkCount, textChars=${text.length}, workspaceSet=${config.workspaceId.isNotBlank()}"
        )
        client.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            Log.d(
                TAG,
                "Qwen TTS response: http=${response.code}, chunk=$chunkNumber/$chunkCount, " +
                    "body=${raw.take(LOG_BODY_LIMIT)}"
            )
            if (!response.isSuccessful) {
                Log.e(
                    TAG,
                    "Qwen TTS request failed: http=${response.code}, chunk=$chunkNumber/$chunkCount, " +
                        "body=${raw.take(LOG_BODY_LIMIT)}"
                )
                throw IOException("Qwen TTS failed: HTTP ${response.code} ${raw.take(500)}")
            }
            val json = runCatching { gson.fromJson(raw, JsonObject::class.java) }
                .getOrElse { throw IOException("Qwen TTS returned invalid JSON.", it) }
            return json.getAsJsonObject("output")
                ?.getAsJsonObject("audio")
                ?.get("url")
                ?.takeUnless { it.isJsonNull }
                ?.asString
                ?.takeIf { it.isNotBlank() }
                ?: throw IOException(
                    "Qwen TTS returned no audio URL: " +
                        (json.get("message")?.asString ?: raw.take(300))
                )
        }
    }

    internal fun splitText(text: String): List<String> {
        val normalized = text.replace(Regex("\\s+"), " ").trim()
        if (normalized.isBlank()) return emptyList()
        val chunks = mutableListOf<String>()
        var remaining = normalized
        while (remaining.isNotEmpty()) {
            if (remaining.length <= MAX_CHUNK_CHARS) {
                chunks += remaining
                break
            }
            val candidate = remaining.take(MAX_CHUNK_CHARS)
            val splitAt = listOf(
                candidate.lastIndexOf(". "),
                candidate.lastIndexOf("? "),
                candidate.lastIndexOf("! "),
                candidate.lastIndexOf("; "),
                candidate.lastIndexOf(", "),
                candidate.lastIndexOf(' ')
            ).maxOrNull()?.takeIf { it >= MIN_NATURAL_SPLIT_CHARS }
                ?: MAX_CHUNK_CHARS
            chunks += remaining.take(splitAt + 1).trim()
            remaining = remaining.drop(splitAt + 1).trim()
        }
        return chunks
    }

    private fun endpoint(region: String): String =
        if (region == "ap-southeast-1") {
            "https://dashscope-intl.aliyuncs.com/api/v1/services/aigc/multimodal-generation/generation"
        } else {
            "https://dashscope.aliyuncs.com/api/v1/services/aigc/multimodal-generation/generation"
        }

    private companion object {
        const val TAG = "QwenTtsService"
        const val MODEL = "qwen3-tts-flash"
        const val VOICE = "Cherry"
        const val MAX_CHUNK_CHARS = 550
        const val MIN_NATURAL_SPLIT_CHARS = 300
        const val LOG_BODY_LIMIT = 2000
        val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}
