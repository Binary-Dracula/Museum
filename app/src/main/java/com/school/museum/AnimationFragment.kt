package com.school.museum

import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.MediaController
import android.widget.ProgressBar
import android.widget.Toast
import android.widget.VideoView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.tencent.mmkv.MMKV
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.InputStream

class AnimationFragment : Fragment() {

    companion object {
        const val ARG_IMAGE_URI = "IMAGE_URI"
        private const val TAG = "AnimationFragment"
    }

    private lateinit var videoViewPlayer: VideoView
    private lateinit var progressBarVideoLoading: ProgressBar

    private val viewModel: VideoGenerationViewModel by viewModels()

    private var imageUriString: String? = null
    private var currentPosition: Int = 0
    private var isVideoViewPrepared: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            // Keep compatibility with the Activity argument key.
            imageUriString = it.getString(ARG_IMAGE_URI)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_animation, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        videoViewPlayer = view.findViewById(R.id.videoViewPlayer)
        progressBarVideoLoading = view.findViewById(R.id.progressBarVideoLoading)

        setupObservers()

        // Automatically start image-to-video generation after the view is created.
        if (imageUriString == null) {
            Toast.makeText(requireContext(), "Image URI is missing.", Toast.LENGTH_LONG).show()
            return
        }
        requestVideoGeneration()
    }

    private fun requestVideoGeneration() {
        progressBarVideoLoading.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            val imageBase64 = convertUriToBase64(imageUriString!!)
            if (imageBase64 == null) {
                Toast.makeText(requireContext(), "Failed to process the image.", Toast.LENGTH_LONG).show()
                progressBarVideoLoading.visibility = View.GONE
                return@launch
            }
            Log.d(TAG, "Image converted to Base64 (first 100 chars): ${imageBase64.take(100)}")
            val mmkv = MMKV.defaultMMKV()
            val apiKey = mmkv.decodeString(AppConstants.KEY_KLING_API_KEY).orEmpty()
            if (apiKey.isBlank()) {
                Toast.makeText(requireContext(), "Kling API key is not configured.", Toast.LENGTH_LONG).show()
                progressBarVideoLoading.visibility = View.GONE
                return@launch
            }
            val prompt = buildVideoPrompt(imageUriString!!)
            viewModel.startVideoGeneration(
                rawImageBase64 = imageBase64,
                apiKey = apiKey,
                prompt = prompt,
                model = mmkv.decodeString(AppConstants.KEY_KLING_MODEL, AppConstants.DEFAULT_KLING_MODEL).orEmpty(),
                durationSeconds = mmkv.decodeInt(
                    AppConstants.KEY_KLING_VIDEO_DURATION_SECONDS,
                    AppConstants.DEFAULT_KLING_VIDEO_DURATION_SECONDS
                ).coerceIn(
                    AppConstants.MIN_KLING_VIDEO_DURATION_SECONDS,
                    AppConstants.MAX_KLING_V3_VIDEO_DURATION_SECONDS
                ),
                synthesisUrl = mmkv.decodeString(AppConstants.KEY_KLING_SYNTHESIS_URL, AppConstants.DEFAULT_KLING_SYNTHESIS_URL).orEmpty(),
                taskQueryUrlBase = mmkv.decodeString(
                    AppConstants.KEY_KLING_TASK_QUERY_URL_BASE,
                    AppConstants.DEFAULT_KLING_TASK_QUERY_URL_BASE
                ).orEmpty()
            )
        }
    }

    private suspend fun buildVideoPrompt(imageUri: String): String {
        val mmkv = MMKV.defaultMMKV()
        val role = mmkv.decodeString(AppConstants.KEY_EXPERT_ROLE, AppConstants.DEFAULT_EXPERT_ROLE).orEmpty()
        val style = mmkv.decodeString(AppConstants.KEY_GUIDE_STYLE, AppConstants.DEFAULT_GUIDE_STYLE).orEmpty()
        val app = requireActivity().application as App
        val history = withContext(Dispatchers.IO) {
            app.database.recognitionHistoryDao().getLatestByImageUri(imageUri)
        }
        val museum = withContext(Dispatchers.IO) {
            app.database.museumDao().getMuseumById(
                history?.museumId ?: mmkv.decodeInt(AppConstants.KEY_CURRENT_MUSEUM_ID, 1)
            )
        }
        return """
            Create a short cinematic museum-guide video for ${history?.artworkName ?: "the scanned artwork"}.
            Museum context: ${museum?.name ?: "selected museum"}.
            Role perspective: $role. Explanation style: $style.
            Keep the scene factual, museum-safe, and visually continuous; use slow camera motion, material details, and historical atmosphere.
            Verified knowledge: ${history?.sourceSummary?.take(240) ?: museum?.highlightExhibits.orEmpty()}.
        """.trimIndent()
    }

    private suspend fun convertUriToBase64(uriString: String): String? {
        return withContext(Dispatchers.IO) {
            try {
                val uri = Uri.parse(uriString)
                val inputStream: InputStream? = requireContext().contentResolver.openInputStream(uri)
                if (inputStream == null) {
                    Log.e(TAG, "Unable to open InputStream for URI: $uriString")
                    return@withContext null
                }
                val bytes = inputStream.readBytes()
                inputStream.close()
                Base64.encodeToString(bytes, Base64.NO_WRAP)
            } catch (e: IOException) {
                Log.e(TAG, "IOException while converting URI to Base64: ${e.message}", e)
                null
            } catch (e: SecurityException) {
                Log.e(TAG, "SecurityException while converting URI to Base64: ${e.message}", e)
                null
            } catch (e: Exception) {
                Log.e(TAG, "Unexpected error while converting URI to Base64: ${e.message}", e)
                null
            }
        }
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            if (isLoading) {
                progressBarVideoLoading.visibility = View.VISIBLE
            } else if (viewModel.isPolling.value != true) {
                progressBarVideoLoading.visibility = View.GONE
            }
        }

        viewModel.isPolling.observe(viewLifecycleOwner) { isPolling ->
            progressBarVideoLoading.visibility = if (isPolling) View.VISIBLE else View.GONE
        }

        viewModel.apiErrorMessage.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                Toast.makeText(requireContext(), "Error: $it", Toast.LENGTH_LONG).show()
                progressBarVideoLoading.visibility = View.GONE
            }
        }

        viewModel.currentTaskStatusMessage.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { Log.d(TAG, "API status update: $it") }
        }

        viewModel.videoUrl.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { videoUrl ->
                progressBarVideoLoading.visibility = View.VISIBLE
                setupVideoView(videoUrl)
                // Automatically download the video locally.
                viewModel.downloadVideo(requireContext(), videoUrl)
            }
        }

        viewModel.videoDownloadSuccess.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { filePath ->
                Log.i(TAG, "Video downloaded successfully: $filePath")
                Toast.makeText(requireContext(), "Video saved locally.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupVideoView(videoUrl: String) {
        val videoUri = Uri.parse(videoUrl)
        videoViewPlayer.setVideoURI(videoUri)

        val mediaController = MediaController(requireContext())
        mediaController.setAnchorView(videoViewPlayer)
        videoViewPlayer.setMediaController(mediaController)

        videoViewPlayer.setOnPreparedListener { mp ->
            isVideoViewPrepared = true
            progressBarVideoLoading.visibility = View.GONE
            Log.i(TAG, "VideoView prepared. MediaPlayer instance: $mp")
            mp.isLooping = false
            if (currentPosition > 0) {
                Log.d(TAG, "OnPrepared: Seeking to $currentPosition")
                videoViewPlayer.seekTo(currentPosition)
            }
            if (lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)) {
                Log.d(TAG, "OnPrepared: Fragment in RESUMED, starting playback.")
                videoViewPlayer.start()
            }
        }

        videoViewPlayer.setOnCompletionListener {
            Log.i(TAG, "VideoView playback completed.")
        }

        videoViewPlayer.setOnErrorListener { mp, what, extra ->
            isVideoViewPrepared = false
            progressBarVideoLoading.visibility = View.GONE
            Log.e(TAG, "VideoView Error - what: $what, extra: $extra. MediaPlayer: $mp")
            val errorMsg = when (what) {
                MediaPlayer.MEDIA_ERROR_UNKNOWN -> "an unknown error occurred"
                MediaPlayer.MEDIA_ERROR_SERVER_DIED -> "the media server connection failed"
                else -> "an error occurred (what: $what)"
            }
            Toast.makeText(requireContext(), "Video playback failed: $errorMsg", Toast.LENGTH_LONG).show()
            true
        }

        videoViewPlayer.setOnInfoListener { mp, what, extra ->
            when (what) {
                MediaPlayer.MEDIA_INFO_BUFFERING_START -> {
                    progressBarVideoLoading.visibility = View.VISIBLE
                    Log.d(TAG, "VideoView Info: Buffering started.")
                    true
                }
                MediaPlayer.MEDIA_INFO_BUFFERING_END -> {
                    progressBarVideoLoading.visibility = View.GONE
                    Log.d(TAG, "VideoView Info: Buffering ended.")
                    true
                }
                MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START -> {
                    if (progressBarVideoLoading.visibility == View.VISIBLE) {
                        progressBarVideoLoading.visibility = View.GONE
                    }
                    Log.d(TAG, "VideoView Info: Video rendering started.")
                    true
                }
                else -> false
            }
        }

        if (currentPosition == 0 && !videoViewPlayer.isPlaying) {
            videoViewPlayer.requestFocus()
        }
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause called.")
        if (this::videoViewPlayer.isInitialized && videoViewPlayer.isPlaying) {
            currentPosition = videoViewPlayer.currentPosition
            videoViewPlayer.pause()
            Log.d(TAG, "Video paused at: $currentPosition")
        }
        if (this::videoViewPlayer.isInitialized && !isVideoViewPrepared && currentPosition == 0 && videoViewPlayer.duration > 0) {
            currentPosition = videoViewPlayer.currentPosition
        }
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume called. Current position: $currentPosition, isPrepared: $isVideoViewPrepared")
        if (this::videoViewPlayer.isInitialized && isVideoViewPrepared) {
            if (!videoViewPlayer.isPlaying) {
                if (currentPosition > 0) {
                    Log.d(TAG, "onResume: Video prepared, seeking to $currentPosition and starting.")
                    videoViewPlayer.seekTo(currentPosition)
                }
                videoViewPlayer.start()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        if (this::videoViewPlayer.isInitialized) {
            Log.d(TAG, "onDestroyView called. Stopping playback.")
            videoViewPlayer.stopPlayback()
        }
    }
}
