package com.school.museum

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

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
    private var tts: TextToSpeech? = null
    private var isSpeaking = false
    private var currentGuide = ""
    private var currentVideoPath: String? = null
    private var currentRecommendationRecordId: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_introduction)
        bindViews()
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
        if (tts == null) {
            tts = TextToSpeech(this) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    tts?.language = Locale.US
                    speakNow()
                } else {
                    Toast.makeText(this, R.string.tts_unavailable, Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            speakNow()
        }
    }

    private fun speakNow() {
        isSpeaking = true
        ttsButton.setText(R.string.button_stop_reading)
        tts?.speak(currentGuide, TextToSpeech.QUEUE_FLUSH, null, "museum_guide")
    }

    private fun stopSpeaking() {
        isSpeaking = false
        tts?.stop()
        ttsButton.setText(R.string.button_hear_story)
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_IMAGE_URI = "IMAGE_URI"
        const val EXTRA_HISTORY_ID = "HISTORY_ID"
    }
}
