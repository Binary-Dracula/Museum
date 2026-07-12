package com.school.museum

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.tencent.mmkv.MMKV
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class OtherFragment : Fragment() {
    private lateinit var statusText: TextView
    private lateinit var startButton: Button
    private lateinit var viewModel: VideoGenerationViewModel
    private var imageUri: String? = null
    private var autoGenerationStarted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        imageUri = arguments?.getString("IMAGE_URI")
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_other, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        statusText = view.findViewById(R.id.videoStatusText)
        startButton = view.findViewById(R.id.videoGenerateButton)
        viewModel = ViewModelProvider(this)[VideoGenerationViewModel::class.java]

        observeViewModel()

        startButton.setOnClickListener {
            generateVideo()
        }
        waitForGuideThenGenerateVideo()
    }

    private fun observeViewModel() {
        viewModel.currentTaskStatusMessage.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { statusText.text = it }
        }
        viewModel.apiErrorMessage.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                statusText.text = it
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        }
        viewModel.videoDownloadSuccess.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                statusText.text = getString(R.string.video_saved_message, it)
            }
        }
        viewModel.videoUrl.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { url ->
                lifecycleScope.launch {
                    viewModel.downloadVideo(requireContext(), url)
                }
            }
        }
    }

    private fun generateVideo() {
        val imageUri = imageUri ?: run {
            Toast.makeText(requireContext(), "No image available", Toast.LENGTH_SHORT).show()
            return
        }
        val mmkv = MMKV.defaultMMKV()
        val apiKey = mmkv.decodeString(AppConstants.KEY_KLING_API_KEY).orEmpty()
        if (apiKey.isBlank()) {
            Toast.makeText(requireContext(), "Please set Kling API key first", Toast.LENGTH_SHORT).show()
            return
        }
        val model = mmkv.decodeString(AppConstants.KEY_KLING_MODEL, AppConstants.DEFAULT_KLING_MODEL).orEmpty()
        val synthesisUrl = mmkv.decodeString(AppConstants.KEY_KLING_SYNTHESIS_URL, AppConstants.DEFAULT_KLING_SYNTHESIS_URL).orEmpty()
        val taskQueryUrlBase = mmkv.decodeString(
            AppConstants.KEY_KLING_TASK_QUERY_URL_BASE,
            AppConstants.DEFAULT_KLING_TASK_QUERY_URL_BASE
        ).orEmpty()
        val durationSeconds = mmkv.decodeInt(
            AppConstants.KEY_KLING_VIDEO_DURATION_SECONDS,
            AppConstants.DEFAULT_KLING_VIDEO_DURATION_SECONDS
        ).coerceIn(
            AppConstants.MIN_KLING_VIDEO_DURATION_SECONDS,
            AppConstants.MAX_KLING_V3_VIDEO_DURATION_SECONDS
        )

        lifecycleScope.launch {
            val base64 = withContext(Dispatchers.IO) {
                val input = requireContext().contentResolver.openInputStream(android.net.Uri.parse(imageUri))
                val bytes = input?.use { it.readBytes() } ?: ByteArray(0)
                android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
            }
            val prompt = buildVideoPrompt(imageUri)
            viewModel.startVideoGeneration(base64, apiKey, prompt, model, durationSeconds, synthesisUrl, taskQueryUrlBase)
        }
    }

    private fun waitForGuideThenGenerateVideo() {
        if (autoGenerationStarted) return
        autoGenerationStarted = true
        val imageUri = imageUri ?: return
        val mmkv = MMKV.defaultMMKV()
        if (mmkv.decodeString(AppConstants.KEY_KLING_API_KEY).isNullOrBlank()) {
            statusText.text = "Set Kling API key in Settings to generate video."
            return
        }
        lifecycleScope.launch {
            statusText.text = "Waiting for Qwen recognition and Room RAG guide..."
            repeat(AUTO_VIDEO_WAIT_ATTEMPTS) {
                val history = withContext(Dispatchers.IO) {
                    (requireActivity().application as App).database
                        .recognitionHistoryDao()
                        .getLatestByImageUri(imageUri)
                }
                if (history != null) {
                    statusText.text = "Guide ready. Starting Kling video generation..."
                    generateVideo()
                    return@launch
                }
                delay(AUTO_VIDEO_WAIT_INTERVAL_MS)
            }
            statusText.text = "Guide is not ready yet. Open the Guide tab first, then tap Start Video Generation."
        }
    }

    private suspend fun buildVideoPrompt(imageUri: String): String {
        val mmkv = MMKV.defaultMMKV()
        val role = mmkv.decodeString(AppConstants.KEY_EXPERT_ROLE, AppConstants.DEFAULT_EXPERT_ROLE).orEmpty()
        val style = mmkv.decodeString(AppConstants.KEY_GUIDE_STYLE, AppConstants.DEFAULT_GUIDE_STYLE).orEmpty()
        val museumId = mmkv.decodeInt(AppConstants.KEY_CURRENT_MUSEUM_ID, 1)
        val app = requireActivity().application as App
        val history = withContext(Dispatchers.IO) {
            app.database.recognitionHistoryDao().getLatestByImageUri(imageUri)
        }
        val museum = withContext(Dispatchers.IO) {
            app.database.museumDao().getMuseumById(history?.museumId ?: museumId)
        }
        val artworkLine = history?.artworkName ?: "the recognized artwork"
        val sourceLine = history?.sourceSummary?.take(240).orEmpty().ifBlank { museum?.highlightExhibits.orEmpty() }
        val guideLine = history?.guideText?.take(300).orEmpty()
        return """
            Create a 6-10 second cinematic museum-guide video for $artworkLine at ${museum?.name ?: "the selected museum"}.
            Use the perspective of a $role and a $style explanation style.
            Visual direction: close-up texture, slow gallery movement, historically grounded atmosphere, no fantasy objects that contradict the artwork.
            Factual basis: $sourceLine
            Narration/script cue: $guideLine
        """.trimIndent()
    }

    companion object {
        private const val AUTO_VIDEO_WAIT_ATTEMPTS = 30
        private const val AUTO_VIDEO_WAIT_INTERVAL_MS = 1_000L
    }
}
