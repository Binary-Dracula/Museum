package com.school.museum

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.school.museum.data.kling.KlingRuntimeConfig
import com.school.museum.data.kling.KlingService
import com.school.museum.data.local.RecognitionHistoryEntity
import com.school.museum.data.local.RoomRagRepository
import com.school.museum.data.qwen.QwenArtworkRecognition
import com.school.museum.data.qwen.QwenRuntimeConfig
import com.school.museum.data.qwen.QwenService
import com.tencent.mmkv.MMKV
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException

class GuidePipelineViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as App
    private val qwenService = QwenService()
    private val klingService = KlingService()
    private val _uiState = MutableStateFlow(GuidePipelineUiState())
    val uiState: StateFlow<GuidePipelineUiState> = _uiState.asStateFlow()
    private var pipelineJob: Job? = null
    private var currentImageUri: String? = null
    private var currentHistoryId: Long? = null

    fun start(imageUri: String?, historyId: Long?) {
        if (pipelineJob != null || _uiState.value.record != null) return
        if (historyId != null && historyId > 0) {
            loadHistory(historyId)
            return
        }
        if (imageUri.isNullOrBlank()) {
            _uiState.value = GuidePipelineUiState(error = "No image is available for processing.")
            return
        }
        currentImageUri = imageUri
        runPipeline(imageUri)
    }

    fun retryVideo() {
        val record = _uiState.value.record ?: return
        if (_uiState.value.isLoading) return
        currentImageUri = record.imageUri
        currentHistoryId = record.id
        pipelineJob = viewModelScope.launch {
            try {
                generateVideo(record)
            } finally {
                pipelineJob = null
            }
        }
    }

    private fun loadHistory(historyId: Long) {
        pipelineJob = viewModelScope.launch {
            val record = withContext(Dispatchers.IO) {
                app.database.recognitionHistoryDao().getById(historyId)
            }
            currentHistoryId = record?.id
            currentImageUri = record?.imageUri
            _uiState.value = if (record == null) {
                GuidePipelineUiState(error = "History record was not found.")
            } else {
                GuidePipelineUiState(
                    record = record,
                    status = statusFor(record),
                    error = record.errorMessage,
                    canRetryVideo = record.videoLocalPath.isNullOrBlank()
                )
            }
            pipelineJob = null
        }
    }

    private fun runPipeline(imageUri: String) {
        pipelineJob = viewModelScope.launch {
            var savedRecord: RecognitionHistoryEntity? = null
            try {
                val settings = MMKV.defaultMMKV()
                val qwenKey = settings.decodeString(
                    AppConstants.KEY_QWEN_API_KEY,
                    AppConstants.DEFAULT_QWEN_API_KEY
                ).orEmpty().ifBlank { AppConstants.DEFAULT_QWEN_API_KEY }
                val klingKey = settings.decodeString(
                    AppConstants.KEY_KLING_API_KEY,
                    AppConstants.DEFAULT_KLING_API_KEY
                ).orEmpty().ifBlank { AppConstants.DEFAULT_KLING_API_KEY }
                require(qwenKey.isNotBlank()) { "Qwen API key is not configured." }
                require(klingKey.isNotBlank()) { "Kling API key is not configured." }

                setLoading("Reading and compressing the image...")
                val imageBytes = withContext(Dispatchers.IO) { loadCompressedImage(Uri.parse(imageUri)) }
                val imageBase64 = Base64.encodeToString(imageBytes, Base64.NO_WRAP)
                val imageDataUrl = "data:image/jpeg;base64,$imageBase64"

                val qwenConfig = QwenRuntimeConfig.fromValues(
                    apiKey = qwenKey,
                    workspaceId = settings.decodeString(AppConstants.KEY_QWEN_WORKSPACE_ID),
                    region = settings.decodeString(AppConstants.KEY_QWEN_REGION, AppConstants.DEFAULT_QWEN_REGION),
                    model = settings.decodeString(AppConstants.KEY_QWEN_MODEL, AppConstants.DEFAULT_QWEN_MODEL)
                )
                setLoading("Qwen multimodal model is identifying the official artwork title...")
                val visualRecognition = withContext(Dispatchers.IO) {
                    qwenService.recognizeArtwork(qwenConfig, imageDataUrl)
                }

                setLoading("Searching the local Room knowledge base for RAG context...")
                app.database.ensureSeeded(app)
                val museumId = settings.decodeInt(AppConstants.KEY_CURRENT_MUSEUM_ID, AppConstants.DEFAULT_MUSEUM_ID)
                val museum = withContext(Dispatchers.IO) {
                    app.database.museumDao().getMuseumById(museumId)
                        ?: app.database.museumDao().getAllMuseums().firstOrNull()
                } ?: throw IOException("Local museum data is not ready yet.")
                val rag = withContext(Dispatchers.IO) {
                    RoomRagRepository(app.database.museumDao()).retrieve(museum.id, visualRecognition)
                }
                if (!rag.isVerified) {
                    throw IOException("Recognized ${visualRecognition.artworkName}, but no verified RAG record was found in Room.")
                }
                val artwork = requireNotNull(rag.artwork)
                val resolvedMuseum = withContext(Dispatchers.IO) {
                    app.database.museumDao().getMuseumById(artwork.museumId)
                } ?: museum
                val recognition = visualRecognition.copy(
                    artworkName = artwork.name,
                    artist = artwork.artist,
                    era = artwork.era,
                    style = artwork.style
                )
                val topic = settings.decodeString(
                    AppConstants.KEY_INTEREST_TOPIC,
                    AppConstants.DEFAULT_INTEREST_TOPIC
                ).orEmpty()
                val guideStyle = settings.decodeString(
                    AppConstants.KEY_GUIDE_STYLE,
                    AppConstants.DEFAULT_GUIDE_STYLE
                ).orEmpty()
                val expertRole = settings.decodeString(
                    AppConstants.KEY_EXPERT_ROLE,
                    AppConstants.DEFAULT_EXPERT_ROLE
                ).orEmpty()

                setLoading("Generating the complete guide from RAG context, topic, style, and expert role...")
                val guide = withContext(Dispatchers.IO) {
                    qwenService.generateGuide(
                        config = qwenConfig,
                        recognition = recognition,
                        museumName = resolvedMuseum.name,
                        topic = topic,
                        style = guideStyle,
                        role = expertRole,
                        knowledgeSnippets = rag.chunks.map { "${it.theme}: ${it.content}" }
                    )
                }
                val sourceSummary = rag.chunks.joinToString("\n") { "${it.theme}: ${it.content}" }
                val videoPrompt = buildVideoPrompt(recognition, guide, sourceSummary)
                val record = RecognitionHistoryEntity(
                    createdAt = System.currentTimeMillis(),
                    museumId = resolvedMuseum.id,
                    artworkName = recognition.artworkName,
                    imageUri = imageUri,
                    guideStyle = guideStyle,
                    expertRole = expertRole,
                    guideText = guide,
                    sourceSummary = sourceSummary,
                    videoPrompt = videoPrompt,
                    artist = recognition.artist,
                    era = recognition.era,
                    artworkStyle = recognition.style,
                    recognitionSummary = recognition.summary,
                    topic = topic,
                    pipelineStatus = "GUIDE_READY"
                )
                val id = withContext(Dispatchers.IO) {
                    app.database.recognitionHistoryDao().insert(record)
                }
                savedRecord = record.copy(id = id)
                currentHistoryId = id
                _uiState.value = _uiState.value.copy(record = savedRecord)
                generateVideo(requireNotNull(savedRecord), imageBase64)
            } catch (error: Exception) {
                val message = error.message ?: "Processing failed."
                savedRecord?.let { record ->
                    withContext(Dispatchers.IO) {
                        app.database.recognitionHistoryDao().updateVideoState(
                            record.id, "VIDEO_FAILED", record.videoPrompt, null, null, null, message
                        )
                    }
                }
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    status = "Processing was not completed.",
                    record = savedRecord,
                    error = message,
                    canRetryVideo = savedRecord != null
                )
            } finally {
                pipelineJob = null
            }
        }
    }

    private suspend fun generateVideo(record: RecognitionHistoryEntity, existingBase64: String? = null) {
        try {
            val settings = MMKV.defaultMMKV()
            val apiKey = settings.decodeString(
                AppConstants.KEY_KLING_API_KEY,
                AppConstants.DEFAULT_KLING_API_KEY
            ).orEmpty().ifBlank { AppConstants.DEFAULT_KLING_API_KEY }
            require(apiKey.isNotBlank()) { "Kling API key is not configured." }
            val base64 = existingBase64 ?: withContext(Dispatchers.IO) {
                Base64.encodeToString(loadCompressedImage(Uri.parse(record.imageUri)), Base64.NO_WRAP)
            }
            val config = KlingRuntimeConfig(
                apiKey = apiKey,
                model = settings.decodeString(AppConstants.KEY_KLING_MODEL, AppConstants.DEFAULT_KLING_MODEL).orEmpty(),
                durationSeconds = settings.decodeInt(
                    AppConstants.KEY_KLING_VIDEO_DURATION_SECONDS,
                    AppConstants.DEFAULT_KLING_VIDEO_DURATION_SECONDS
                ).coerceIn(
                    AppConstants.MIN_KLING_VIDEO_DURATION_SECONDS,
                    AppConstants.MAX_KLING_V3_VIDEO_DURATION_SECONDS
                ),
                submitUrl = settings.decodeString(
                    AppConstants.KEY_KLING_SYNTHESIS_URL,
                    AppConstants.DEFAULT_KLING_SYNTHESIS_URL
                ).orEmpty(),
                queryUrlBase = settings.decodeString(
                    AppConstants.KEY_KLING_TASK_QUERY_URL_BASE,
                    AppConstants.DEFAULT_KLING_TASK_QUERY_URL_BASE
                ).orEmpty()
            )
            val prompt = record.videoPrompt ?: buildVideoPrompt(
                QwenArtworkRecognition(
                    record.artworkName,
                    record.artist,
                    record.era,
                    record.artworkStyle,
                    record.recognitionSummary,
                    emptyList()
                ),
                record.guideText,
                record.sourceSummary
            )
            setLoading("Preparing the ${config.durationSeconds}-second Kling video...", record)
            withContext(Dispatchers.IO) {
                app.database.recognitionHistoryDao().updateVideoState(
                    record.id, "VIDEO_PROCESSING", prompt, null, null, null, null
                )
            }
            val result = withContext(Dispatchers.IO) {
                klingService.generateVideo(config, base64, prompt) { message ->
                    _uiState.value = _uiState.value.copy(status = message)
                }
            }
            setLoading("Video generated. Saving it to this device...", record)
            val file = withContext(Dispatchers.IO) {
                klingService.download(getApplication(), result.videoUrl, record.id)
            }
            withContext(Dispatchers.IO) {
                app.database.recognitionHistoryDao().updateVideoState(
                    record.id, "COMPLETED", prompt, result.taskId, result.videoUrl, file.absolutePath, null
                )
            }
            val completed = record.copy(
                pipelineStatus = "COMPLETED",
                videoPrompt = prompt,
                videoTaskId = result.taskId,
                videoUrl = result.videoUrl,
                videoLocalPath = file.absolutePath,
                errorMessage = null
            )
            _uiState.value = GuidePipelineUiState(
                isLoading = false,
                status = "Guide and ${config.durationSeconds}-second video are ready.",
                record = completed
            )
        } catch (error: Exception) {
            val message = error.message ?: "Video generation failed."
            withContext(Dispatchers.IO) {
                app.database.recognitionHistoryDao().updateVideoState(
                    record.id, "VIDEO_FAILED", record.videoPrompt, null, null, null, message
                )
            }
            _uiState.value = GuidePipelineUiState(
                isLoading = false,
                status = "Guide is ready, but video generation failed.",
                record = record.copy(pipelineStatus = "VIDEO_FAILED", errorMessage = message),
                error = message,
                canRetryVideo = true
            )
        }
    }

    private fun buildVideoPrompt(
        recognition: QwenArtworkRecognition,
        guide: String,
        sourceSummary: String
    ): String = """
        Create a vivid museum guide video from the supplied first-frame image of ${recognition.artworkName}.
        Keep the artwork recognizable, but avoid a static zoom-only shot.
        If the artwork contains a human face or figure, let the figure subtly come alive as a museum storyteller: natural eye movement, a gentle head turn, soft mouth movement as if speaking one short English welcome line, and a calm expressive gesture.
        If the artwork is an object, statue, artifact, or scene without a suitable speaking face, create action through warm gallery lighting, a curator's hand pointing at key details, subtle parallax around the object, dust motes, reflections, and focused highlight sweeps.
        Use cinematic museum lighting, stable composition, realistic motion, and respectful historical atmosphere. No captions, subtitles, logos, UI text, fantasy objects, or modern props.
        Verified context: ${sourceSummary.take(700)}
        Narrative mood from the guide: ${guide.take(700)}
    """.trimIndent()

    private fun setLoading(status: String, record: RecognitionHistoryEntity? = _uiState.value.record) {
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            status = status,
            record = record,
            error = null,
            canRetryVideo = false
        )
    }

    private fun statusFor(record: RecognitionHistoryEntity): String = when (record.pipelineStatus) {
        "COMPLETED" -> "History guide and video loaded."
        "VIDEO_FAILED" -> "Guide loaded. Video can be retried."
        "VIDEO_PROCESSING" -> "Previous video task was not completed. You can regenerate it."
        else -> "History guide loaded."
    }

    private fun loadCompressedImage(uri: Uri): ByteArray {
        val resolver = getApplication<Application>().contentResolver
        val original = resolver.openInputStream(uri)?.use(BitmapFactory::decodeStream)
            ?: throw IOException("Unable to read the selected image.")
        val maxSide = maxOf(original.width, original.height)
        val scaled = if (maxSide > MAX_IMAGE_SIDE) {
            val ratio = MAX_IMAGE_SIDE.toFloat() / maxSide
            Bitmap.createScaledBitmap(
                original,
                (original.width * ratio).toInt(),
                (original.height * ratio).toInt(),
                true
            )
        } else {
            original
        }
        return ByteArrayOutputStream().use { output ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 88, output)
            if (scaled !== original) scaled.recycle()
            original.recycle()
            output.toByteArray()
        }
    }

    companion object {
        private const val MAX_IMAGE_SIDE = 1600
    }
}

data class GuidePipelineUiState(
    val isLoading: Boolean = false,
    val status: String = "Ready to process image.",
    val record: RecognitionHistoryEntity? = null,
    val error: String? = null,
    val canRetryVideo: Boolean = false
)
