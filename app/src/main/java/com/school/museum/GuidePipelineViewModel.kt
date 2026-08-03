package com.school.museum

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.school.museum.data.kling.KlingRuntimeConfig
import com.school.museum.data.kling.KlingPromptBuilder
import com.school.museum.data.kling.KlingService
import com.school.museum.data.local.ArtworkEntity
import com.school.museum.data.local.ChatMessageEntity
import com.school.museum.data.local.ChatMessageRole
import com.school.museum.data.local.ChatMessageType
import com.school.museum.data.local.RecognitionHistoryEntity
import com.school.museum.data.local.RoomRagRepository
import com.school.museum.data.qwen.ArtworkConversationContext
import com.school.museum.data.qwen.QwenArtworkRecognition
import com.school.museum.data.qwen.QwenConversationTurn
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
import java.io.File
import java.io.IOException

class GuidePipelineViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as App
    private val qwenService = QwenService()
    private val klingService = KlingService()
    private val _uiState = MutableStateFlow(GuidePipelineUiState())
    val uiState: StateFlow<GuidePipelineUiState> = _uiState.asStateFlow()
    private var pipelineJob: Job? = null
    private var chatJob: Job? = null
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

    fun sendMessage(question: String) {
        val record = _uiState.value.record ?: return
        val cleanQuestion = question.trim()
        if (cleanQuestion.isBlank() || chatJob?.isActive == true) return
        chatJob = viewModelScope.launch {
            val userMessage = ChatMessageEntity(
                historyId = record.id,
                role = ChatMessageRole.USER,
                type = ChatMessageType.TEXT,
                content = cleanQuestion,
                createdAt = System.currentTimeMillis()
            )
            try {
                withContext(Dispatchers.IO) {
                    app.database.chatMessageDao().insert(userMessage)
                }
                reloadMessages(record.id)
                _uiState.value = _uiState.value.copy(
                    isSendingMessage = true,
                    chatStatus = "Thinking about your question...",
                    chatError = null
                )
                val settings = MMKV.defaultMMKV()
                val config = QwenRuntimeConfig.fromValues(
                    apiKey = settings.decodeString(
                        AppConstants.KEY_QWEN_API_KEY,
                        AppConstants.DEFAULT_QWEN_API_KEY
                    ),
                    workspaceId = settings.decodeString(AppConstants.KEY_QWEN_WORKSPACE_ID),
                    region = settings.decodeString(
                        AppConstants.KEY_QWEN_REGION,
                        AppConstants.DEFAULT_QWEN_REGION
                    ),
                    model = settings.decodeString(
                        AppConstants.KEY_QWEN_MODEL,
                        AppConstants.DEFAULT_QWEN_MODEL
                    )
                )
                val conversationData = withContext(Dispatchers.IO) {
                    val messages = app.database.chatMessageDao().getByHistoryId(record.id)
                    val museumName = app.database.museumDao().getMuseumById(record.museumId)?.name
                        ?: "Current museum"
                    museumName to messages
                }
                val turns = conversationData.second
                    .filter { it.type == ChatMessageType.TEXT || it.type == ChatMessageType.GUIDE }
                    .map { message ->
                        QwenConversationTurn(
                            role = if (message.role == ChatMessageRole.USER) "user" else "assistant",
                            content = message.content
                        )
                    }
                val answer = withContext(Dispatchers.IO) {
                    qwenService.continueArtworkConversation(
                        config = config,
                        context = ArtworkConversationContext(
                            museumName = conversationData.first,
                            artworkName = record.artworkName,
                            artist = record.artist,
                            era = record.era,
                            artworkStyle = record.artworkStyle,
                            recognitionSummary = record.recognitionSummary,
                            verifiedKnowledge = record.sourceSummary,
                            initialGuide = record.guideText,
                            guideStyle = record.guideStyle,
                            expertRole = record.expertRole,
                            topic = record.topic
                        ),
                        turns = turns
                    )
                }
                withContext(Dispatchers.IO) {
                    app.database.chatMessageDao().insert(
                        ChatMessageEntity(
                            historyId = record.id,
                            role = ChatMessageRole.ASSISTANT,
                            type = ChatMessageType.TEXT,
                            content = answer,
                            createdAt = System.currentTimeMillis()
                        )
                    )
                }
                reloadMessages(record.id)
                _uiState.value = _uiState.value.copy(
                    isSendingMessage = false,
                    chatStatus = null,
                    chatError = null
                )
            } catch (error: Exception) {
                val message = error.message ?: "The follow-up answer could not be generated."
                withContext(Dispatchers.IO) {
                    app.database.chatMessageDao().insert(
                        ChatMessageEntity(
                            historyId = record.id,
                            role = ChatMessageRole.ASSISTANT,
                            type = ChatMessageType.ERROR,
                            content = "I couldn't answer that question. $message",
                            createdAt = System.currentTimeMillis()
                        )
                    )
                }
                reloadMessages(record.id)
                _uiState.value = _uiState.value.copy(
                    isSendingMessage = false,
                    chatStatus = null,
                    chatError = message
                )
            } finally {
                chatJob = null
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
                ensureConversationMessages(record)
                GuidePipelineUiState(
                    record = record,
                    messages = withContext(Dispatchers.IO) {
                        app.database.chatMessageDao().getByHistoryId(record.id)
                    },
                    status = statusFor(record),
                    error = record.errorMessage,
                    canRetryVideo = record.videoLocalPath.isNullOrBlank()
                )
            }
            pipelineJob = null
        }
    }

    private fun runPipeline(imageUri: String) {
        _uiState.value = GuidePipelineUiState(
            isLoading = true,
            status = "Preparing your artwork conversation...",
            messages = listOf(
                ChatMessageEntity(
                    id = TRANSIENT_IMAGE_MESSAGE_ID,
                    historyId = 0,
                    role = ChatMessageRole.USER,
                    type = ChatMessageType.IMAGE,
                    content = "Please identify this artwork and guide me through its story.",
                    mediaUri = imageUri,
                    createdAt = System.currentTimeMillis()
                )
            )
        )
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
                val videoDuration = settings.decodeInt(
                    AppConstants.KEY_KLING_VIDEO_DURATION_SECONDS,
                    AppConstants.DEFAULT_KLING_VIDEO_DURATION_SECONDS
                ).coerceIn(
                    AppConstants.MIN_KLING_VIDEO_DURATION_SECONDS,
                    AppConstants.MAX_KLING_V3_VIDEO_DURATION_SECONDS
                )
                val videoPrompt = KlingPromptBuilder.build(
                    recognition = recognition,
                    guide = guide,
                    sourceSummary = sourceSummary,
                    durationSeconds = videoDuration
                )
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
                ensureConversationMessages(requireNotNull(savedRecord))
                reloadMessages(id)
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
            val prompt = KlingPromptBuilder.build(
                recognition = QwenArtworkRecognition(
                    record.artworkName,
                    record.artist,
                    record.era,
                    record.artworkStyle,
                    record.recognitionSummary,
                    emptyList()
                ),
                guide = record.guideText,
                sourceSummary = record.sourceSummary,
                durationSeconds = config.durationSeconds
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
            insertVideoMessage(completed)
            ensureRecommendationMessage(completed)
            reloadMessages(completed.id)
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                status = "Guide and ${config.durationSeconds}-second video are ready.",
                record = completed,
                error = null,
                canRetryVideo = false
            )
        } catch (error: Exception) {
            val message = error.message ?: "Video generation failed."
            withContext(Dispatchers.IO) {
                app.database.recognitionHistoryDao().updateVideoState(
                    record.id, "VIDEO_FAILED", record.videoPrompt, null, null, null, message
                )
            }
            insertErrorMessage(record.id, "Video generation failed. You can retry it from this conversation. $message")
            ensureRecommendationMessage(record)
            reloadMessages(record.id)
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                status = "Guide is ready, but video generation failed.",
                record = record.copy(pipelineStatus = "VIDEO_FAILED", errorMessage = message),
                error = message,
                canRetryVideo = true
            )
        }
    }

    private suspend fun ensureConversationMessages(record: RecognitionHistoryEntity) {
        val chatDao = app.database.chatMessageDao()
        val hasMessages = withContext(Dispatchers.IO) {
            chatDao.countByHistoryId(record.id) > 0
        }
        if (!hasMessages) {
            val baseTime = record.createdAt
            val recognitionDetails = buildString {
                appendLine(record.artworkName)
                listOf(record.artist, record.era, record.artworkStyle)
                    .filter { it.isNotBlank() }
                    .joinToString(" · ")
                    .takeIf { it.isNotBlank() }
                    ?.let(::appendLine)
                append(record.recognitionSummary)
            }.trim()
            withContext(Dispatchers.IO) {
                chatDao.insertAll(
                    listOf(
                        ChatMessageEntity(
                            historyId = record.id,
                            role = ChatMessageRole.USER,
                            type = ChatMessageType.IMAGE,
                            content = "Please identify this artwork and guide me through its story.",
                            mediaUri = record.imageUri,
                            createdAt = baseTime
                        ),
                        ChatMessageEntity(
                            historyId = record.id,
                            role = ChatMessageRole.ASSISTANT,
                            type = ChatMessageType.RECOGNITION,
                            content = recognitionDetails,
                            createdAt = baseTime + 1
                        ),
                        ChatMessageEntity(
                            historyId = record.id,
                            role = ChatMessageRole.ASSISTANT,
                            type = ChatMessageType.GUIDE,
                            content = record.guideText,
                            createdAt = baseTime + 2
                        ),
                        ChatMessageEntity(
                            historyId = record.id,
                            role = ChatMessageRole.ASSISTANT,
                            type = ChatMessageType.SOURCE,
                            content = record.sourceSummary,
                            createdAt = baseTime + 3
                        )
                    )
                )
            }
        }
        val videoMessageExists = withContext(Dispatchers.IO) {
            chatDao.countByType(record.id, ChatMessageType.VIDEO) > 0
        }
        if (!videoMessageExists &&
            !record.videoLocalPath.isNullOrBlank() &&
            File(record.videoLocalPath).exists()
        ) {
            insertVideoMessage(record)
        }
        ensureRecommendationMessage(record)
    }

    private suspend fun insertVideoMessage(record: RecognitionHistoryEntity) {
        val path = record.videoLocalPath ?: return
        withContext(Dispatchers.IO) {
            val dao = app.database.chatMessageDao()
            dao.deleteByType(record.id, ChatMessageType.VIDEO)
            dao.insert(
                ChatMessageEntity(
                    historyId = record.id,
                    role = ChatMessageRole.ASSISTANT,
                    type = ChatMessageType.VIDEO,
                    content = "Your AI-generated artwork story video is ready. Tap to watch it in the full-screen player.",
                    mediaUri = path,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    private suspend fun ensureRecommendationMessage(record: RecognitionHistoryEntity) {
        val chatDao = app.database.chatMessageDao()
        val alreadyExists = withContext(Dispatchers.IO) {
            chatDao.countByType(record.id, ChatMessageType.RECOMMENDATION) > 0
        }
        if (alreadyExists) return
        app.database.ensureSeeded(app)
        val artworks = withContext(Dispatchers.IO) {
            app.database.museumDao().getArtworksByMuseum(record.museumId)
        }
        if (artworks.isEmpty()) return
        val recommendedArtwork = artworks
            .filterNot { it.name.equals(record.artworkName, ignoreCase = true) }
            .randomOrNull()
            ?: artworks.random()
        val recommendedArtist = artworks
            .map { it.artist.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .filterNot { it.equals(record.artist, ignoreCase = true) }
            .randomOrNull()
            ?: recommendedArtwork.artist
        val artistArtwork = artworks
            .firstOrNull { artwork ->
                artwork.artist.equals(recommendedArtist, ignoreCase = true) &&
                    !artwork.name.equals(recommendedArtwork.name, ignoreCase = true)
            }
            ?: recommendedArtwork
        val content = buildString {
            appendLine("Recommended artwork: ${recommendedArtwork.name}")
            appendLine(recommendationDescription(recommendedArtwork))
            appendLine()
            appendLine("Recommended artist: $recommendedArtist")
            append("Try ${artistArtwork.name} next in this museum.")
        }
        withContext(Dispatchers.IO) {
            chatDao.insert(
                ChatMessageEntity(
                    historyId = record.id,
                    role = ChatMessageRole.ASSISTANT,
                    type = ChatMessageType.RECOMMENDATION,
                    content = content,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    private suspend fun insertErrorMessage(historyId: Long, message: String) {
        withContext(Dispatchers.IO) {
            app.database.chatMessageDao().insert(
                ChatMessageEntity(
                    historyId = historyId,
                    role = ChatMessageRole.ASSISTANT,
                    type = ChatMessageType.ERROR,
                    content = message,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    private fun recommendationDescription(artwork: ArtworkEntity): String =
        listOf(artwork.artist, artwork.era, artwork.style)
            .filter { it.isNotBlank() }
            .joinToString(" · ")
            .ifBlank { artwork.description }

    private suspend fun reloadMessages(historyId: Long) {
        val messages = withContext(Dispatchers.IO) {
            app.database.chatMessageDao().getByHistoryId(historyId)
        }
        _uiState.value = _uiState.value.copy(messages = messages)
    }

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
        private const val TRANSIENT_IMAGE_MESSAGE_ID = -1L
    }
}

data class GuidePipelineUiState(
    val isLoading: Boolean = false,
    val status: String = "Ready to process image.",
    val record: RecognitionHistoryEntity? = null,
    val messages: List<ChatMessageEntity> = emptyList(),
    val error: String? = null,
    val canRetryVideo: Boolean = false,
    val isSendingMessage: Boolean = false,
    val chatStatus: String? = null,
    val chatError: String? = null
)
