package com.school.museum

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.school.museum.data.local.ArtworkEntity
import com.school.museum.data.local.RecognitionHistoryEntity
import com.school.museum.data.qwen.QwenRuntimeConfig
import com.school.museum.data.qwen.QwenTtsService
import com.school.museum.util.AppTextToSpeech
import com.school.museum.util.CloudAudioPlayer
import com.tencent.mmkv.MMKV
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class IntroductionActivity : AppCompatActivity() {
    private val viewModel: GuidePipelineViewModel by viewModels()
    private lateinit var loadingOverlay: View
    private lateinit var loadingStatus: TextView
    private lateinit var pageStatus: TextView
    private lateinit var imageView: ImageView
    private lateinit var resultContent: View
    private lateinit var artworkTitle: TextView
    private lateinit var artworkMeta: TextView
    private lateinit var recognitionSummary: TextView
    private lateinit var guideText: TextView
    private lateinit var sourceText: TextView
    private lateinit var errorText: TextView
    private lateinit var retryVideoButton: Button
    private lateinit var watchVideoButton: Button
    private lateinit var ttsButton: Button
    private lateinit var recommendationsTitle: TextView
    private lateinit var recommendationsText: TextView
    private lateinit var textToSpeech: AppTextToSpeech
    private lateinit var cloudAudioPlayer: CloudAudioPlayer
    private val qwenTtsService = QwenTtsService()
    private var cloudTtsJob: Job? = null
    private var cachedCloudGuide = ""
    private var cachedCloudAudioUrls: List<String> = emptyList()
    private var isSpeaking = false
    private var currentGuide = ""
    private var currentVideoPath: String? = null
    private var currentRecommendationRecordId: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_introduction)
        bindViews()
        configureTextToSpeech()
        configureActions()

        val imageUri = intent.getStringExtra(EXTRA_IMAGE_URI)
        if (!imageUri.isNullOrBlank()) Glide.with(this).load(Uri.parse(imageUri)).into(imageView)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect(::render)
            }
        }
        viewModel.start(imageUri, intent.getLongExtra(EXTRA_HISTORY_ID, -1L).takeIf { it > 0 })
    }

    private fun bindViews() {
        loadingOverlay = findViewById(R.id.pipeline_loading_overlay)
        loadingStatus = findViewById(R.id.pipeline_loading_status)
        pageStatus = findViewById(R.id.pipeline_status)
        imageView = findViewById(R.id.scanned_image_view)
        resultContent = findViewById(R.id.pipeline_result_content)
        artworkTitle = findViewById(R.id.artwork_title)
        artworkMeta = findViewById(R.id.artwork_meta)
        recognitionSummary = findViewById(R.id.recognition_summary)
        guideText = findViewById(R.id.guide_text)
        sourceText = findViewById(R.id.source_text)
        errorText = findViewById(R.id.pipeline_error)
        retryVideoButton = findViewById(R.id.retry_video_button)
        watchVideoButton = findViewById(R.id.watch_video_button)
        ttsButton = findViewById(R.id.tts_button)
        recommendationsTitle = findViewById(R.id.result_recommendations_title)
        recommendationsText = findViewById(R.id.result_recommendations_text)
    }

    private fun configureActions() {
        findViewById<ImageButton>(R.id.result_back_button).setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        retryVideoButton.setOnClickListener { viewModel.retryVideo() }
        watchVideoButton.setOnClickListener {
            val path = currentVideoPath ?: return@setOnClickListener
            startActivity(Intent(this, VideoPlayerActivity::class.java).putExtra(VideoPlayerActivity.EXTRA_VIDEO_PATH, path))
        }
        ttsButton.setOnClickListener { if (isSpeaking) stopSpeaking() else startSpeaking() }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (viewModel.uiState.value.isLoading) {
                    Toast.makeText(this@IntroductionActivity, R.string.pipeline_wait_message, Toast.LENGTH_SHORT).show()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    private fun configureTextToSpeech() {
        cloudAudioPlayer = CloudAudioPlayer(
            onPlayingChanged = { speaking ->
                runOnUiThread { updateSpeechButton(speaking) }
            },
            onFailure = { message ->
                runOnUiThread {
                    updateSpeechButton(false)
                    Toast.makeText(
                        this,
                        getString(R.string.tts_cloud_failed, message),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        )
        textToSpeech = AppTextToSpeech(
            context = this,
            onSpeakingChanged = { speaking ->
                runOnUiThread { updateSpeechButton(speaking) }
            },
            onFailure = { failure ->
                runOnUiThread { handleTtsFailure(failure) }
            }
        )
    }

    private fun render(state: GuidePipelineUiState) {
        loadingOverlay.visibility = if (state.isLoading) View.VISIBLE else View.GONE
        loadingStatus.text = state.status
        pageStatus.text = state.status
        val record = state.record
        resultContent.visibility = if (record == null) View.GONE else View.VISIBLE
        if (record != null) renderRecord(record)
        errorText.visibility = if (state.error.isNullOrBlank()) View.GONE else View.VISIBLE
        errorText.text = state.error.orEmpty()
        retryVideoButton.visibility = if (state.canRetryVideo) View.VISIBLE else View.GONE
    }

    private fun renderRecord(record: RecognitionHistoryEntity) {
        Glide.with(this).load(Uri.parse(record.imageUri)).into(imageView)
        artworkTitle.text = record.artworkName
        artworkMeta.text = listOf(record.artist, record.era, record.artworkStyle)
            .filter { it.isNotBlank() }
            .joinToString(" · ")
        recognitionSummary.text = record.recognitionSummary
        guideText.text = record.guideText
        sourceText.text = record.sourceSummary
        if (currentGuide != record.guideText) {
            cachedCloudGuide = ""
            cachedCloudAudioUrls = emptyList()
        }
        currentGuide = record.guideText
        ttsButton.isEnabled = currentGuide.isNotBlank()

        val path = record.videoLocalPath
        val videoReady = !path.isNullOrBlank() && File(path).exists()
        currentVideoPath = if (videoReady) path else null
        watchVideoButton.visibility = if (videoReady) View.VISIBLE else View.GONE
        watchVideoButton.isEnabled = videoReady
        if (currentRecommendationRecordId != record.id) {
            currentRecommendationRecordId = record.id
            recommendationsTitle.visibility = View.GONE
            recommendationsText.visibility = View.GONE
            loadRecommendations(record)
        }
    }

    private fun loadRecommendations(record: RecognitionHistoryEntity) {
        lifecycleScope.launch {
            val recommendation = withContext(Dispatchers.IO) {
                buildRecommendation(record)
            } ?: return@launch
            if (currentRecommendationRecordId != record.id) return@launch
            recommendationsTitle.visibility = View.VISIBLE
            recommendationsText.visibility = View.VISIBLE
            recommendationsText.text = recommendation
        }
    }

    private suspend fun buildRecommendation(record: RecognitionHistoryEntity): String? {
        val app = application as App
        app.database.ensureSeeded(app)
        val artworks = app.database.museumDao().getArtworksByMuseum(record.museumId)
        if (artworks.isEmpty()) return null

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
            .filter { it.artist.equals(recommendedArtist, ignoreCase = true) }
            .filterNot { it.name.equals(recommendedArtwork.name, ignoreCase = true) }
            .randomOrNull()
            ?: artworks.firstOrNull { it.artist.equals(recommendedArtist, ignoreCase = true) }
            ?: recommendedArtwork

        return getString(
            R.string.result_recommendations_body,
            recommendedArtwork.name,
            recommendationDescription(recommendedArtwork),
            recommendedArtist,
            artistArtwork.name
        )
    }

    private fun recommendationDescription(artwork: ArtworkEntity): String =
        listOf(artwork.artist, artwork.era, artwork.style)
            .filter { it.isNotBlank() }
            .joinToString(" · ")
            .ifBlank { artwork.description }

    private fun startSpeaking() {
        if (currentGuide.isBlank()) return
        if (cachedCloudGuide == currentGuide && cachedCloudAudioUrls.isNotEmpty()) {
            cloudAudioPlayer.play(cachedCloudAudioUrls)
        } else {
            textToSpeech.speak(currentGuide)
        }
    }

    private fun stopSpeaking() {
        textToSpeech.stop()
        cloudAudioPlayer.stop()
    }

    private fun handleTtsFailure(failure: AppTextToSpeech.Failure) {
        if (cloudTtsJob?.isActive == true) return
        Toast.makeText(this, R.string.tts_cloud_fallback, Toast.LENGTH_SHORT).show()
        startCloudSpeech()
    }

    private fun startCloudSpeech() {
        val text = currentGuide
        if (text.isBlank() || cloudTtsJob?.isActive == true) return
        ttsButton.isEnabled = false
        ttsButton.setText(R.string.tts_cloud_preparing)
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
            model = null
        )
        cloudTtsJob = lifecycleScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    qwenTtsService.synthesizeEnglish(config, text)
                }
            }.onSuccess { urls ->
                if (currentGuide != text) return@onSuccess
                cachedCloudGuide = text
                cachedCloudAudioUrls = urls
                ttsButton.isEnabled = true
                cloudAudioPlayer.play(urls)
            }.onFailure { error ->
                updateSpeechButton(false)
                Toast.makeText(
                    this@IntroductionActivity,
                    getString(
                        R.string.tts_cloud_failed,
                        error.message ?: getString(R.string.unknown_error)
                    ),
                    Toast.LENGTH_LONG
                ).show()
            }
            cloudTtsJob = null
        }
    }

    private fun updateSpeechButton(speaking: Boolean) {
        isSpeaking = speaking
        ttsButton.isEnabled = currentGuide.isNotBlank()
        ttsButton.setText(
            if (speaking) R.string.button_stop_reading
            else R.string.button_hear_story
        )
    }

    override fun onDestroy() {
        cloudTtsJob?.cancel()
        cloudAudioPlayer.release()
        textToSpeech.shutdown()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_IMAGE_URI = "IMAGE_URI"
        const val EXTRA_HISTORY_ID = "HISTORY_ID"
    }
}
