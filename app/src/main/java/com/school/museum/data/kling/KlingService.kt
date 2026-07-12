package com.school.museum.data.kling

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.delay
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

class KlingService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(90, TimeUnit.SECONDS)
        .build(),
    private val gson: Gson = Gson()
) {

    suspend fun generateVideo(
        config: KlingRuntimeConfig,
        imageBase64: String,
        prompt: String,
        onStatus: (String) -> Unit
    ): KlingVideoResult {
        onStatus("Submitting the ${config.durationSeconds}-second Kling video task...")
        val taskId = submit(config, imageBase64, prompt)
        onStatus("Video task submitted. Generating...")

        repeat(MAX_POLL_ATTEMPTS) { attempt ->
            delay(POLL_INTERVAL_MS)
            val result = query(config, taskId)
            when (result.status.lowercase()) {
                "succeed", "succeeded" -> {
                    val url = result.videoUrl ?: throw IOException("Kling task succeeded but did not return a video URL.")
                    return KlingVideoResult(taskId, url)
                }
                "failed" -> throw IOException(result.message.ifBlank { "Kling video generation failed." })
                else -> onStatus("Kling is generating the video (${attempt + 1}/$MAX_POLL_ATTEMPTS)...")
            }
        }
        throw IOException("Kling video generation timed out. Please retry from history later.")
    }

    fun download(context: Context, videoUrl: String, historyId: Long): File {
        val request = Request.Builder().url(videoUrl).get().build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("Video download failed: HTTP ${response.code}")
            val bytes = response.body?.bytes() ?: throw IOException("Video content was empty.")
            val directory = File(context.filesDir, "videos").apply { mkdirs() }
            return File(directory, "guide_$historyId.mp4").apply { writeBytes(bytes) }
        }
    }

    private fun submit(config: KlingRuntimeConfig, imageBase64: String, prompt: String): String {
        val payload = mapOf(
            "model_name" to config.model,
            "mode" to "std",
            "duration" to config.durationSeconds.toString(),
            "aspect_ratio" to "16:9",
            "image" to imageBase64.substringAfter("base64,"),
            "prompt" to prompt.take(2500),
            "negative_prompt" to "text, subtitles, logos, watermarks, warped anatomy, distorted face, flicker, low quality",
            "sound" to "on",
            "cfg_scale" to 0.5,
            "watermark_info" to mapOf("enabled" to false)
        )
        val payloadJson = gson.toJson(payload)
        Log.i(
            TAG,
            "Kling submit request: url=${config.submitUrl}, model=${config.model}, " +
                "durationSeconds=${config.durationSeconds}, " +
                "imageBase64Chars=${imageBase64.substringAfter("base64,").length}, promptChars=${prompt.length}, " +
                "payload=${payloadJson.redactImagePayload()}"
        )
        val json = execute(
            Request.Builder()
                .url(config.submitUrl)
                .header("Authorization", "Bearer ${config.apiKey}")
                .header("Content-Type", "application/json")
                .post(payloadJson.toRequestBody(JSON_MEDIA_TYPE))
                .build(),
            operation = "submit image-to-video task"
        )
        ensureSuccess(json)
        return json.getAsJsonObject("data")?.string("task_id")
            ?: throw IOException("Kling did not return a task ID.")
    }

    private fun query(config: KlingRuntimeConfig, taskId: String): TaskResult {
        val base = config.queryUrlBase.let { if (it.endsWith('/')) it else "$it/" }
        val queryUrl = base + taskId
        Log.d(TAG, "Kling query request: url=$queryUrl, taskId=$taskId")
        val json = execute(
            Request.Builder()
                .url(queryUrl)
                .header("Authorization", "Bearer ${config.apiKey}")
                .get()
                .build(),
            operation = "query image-to-video task"
        )
        ensureSuccess(json)
        val data = json.getAsJsonObject("data") ?: throw IOException("Kling task response is missing data.")
        val status = data.string("task_status").orEmpty()
        val message = data.string("task_status_msg").orEmpty()
        val videoUrl = data.getAsJsonObject("task_result")
            ?.getAsJsonArray("videos")
            ?.firstOrNull()
            ?.asJsonObject
            ?.string("url")
        return TaskResult(status, message, videoUrl)
    }

    private fun execute(request: Request, operation: String): JsonObject {
        client.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            Log.d(
                TAG,
                "Kling response for $operation: url=${request.url}, http=${response.code}, body=${raw.take(LOG_BODY_LIMIT)}"
            )
            if (!response.isSuccessful) {
                Log.e(
                    TAG,
                    "Kling request failed during $operation: url=${request.url}, http=${response.code}, body=${raw.take(LOG_BODY_LIMIT)}"
                )
                throw IOException("Kling request failed: HTTP ${response.code} ${raw.take(500)}")
            }
            return runCatching { gson.fromJson(raw, JsonObject::class.java) }
                .getOrElse { throw IOException("Kling response format is invalid.", it) }
        }
    }

    private fun ensureSuccess(json: JsonObject) {
        val code = json.get("code")?.asInt ?: 0
        if (code != 0) {
            val requestId = json.string("request_id").orEmpty()
            val message = json.string("message") ?: "Kling error: $code"
            Log.e(TAG, "Kling API error: code=$code, requestId=$requestId, message=$message, body=$json")
            throw IOException("Kling API error: code=$code, requestId=$requestId, message=$message")
        }
    }

    private fun JsonObject.string(name: String): String? =
        get(name)?.takeUnless { it.isJsonNull }?.asString

    private fun String.redactImagePayload(): String =
        replace(Regex("\"image\"\\s*:\\s*\"[^\"]+\""), "\"image\":\"[base64 redacted]\"")

    private data class TaskResult(val status: String, val message: String, val videoUrl: String?)

    companion object {
        private const val TAG = "KlingService"
        private const val LOG_BODY_LIMIT = 2000
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
        private const val POLL_INTERVAL_MS = 8_000L
        private const val MAX_POLL_ATTEMPTS = 75
    }
}

data class KlingRuntimeConfig(
    val apiKey: String,
    val model: String,
    val durationSeconds: Int,
    val submitUrl: String,
    val queryUrlBase: String
)

data class KlingVideoResult(val taskId: String, val videoUrl: String)
