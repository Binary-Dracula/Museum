@file:Suppress("OVERRIDE_DEPRECATION")

package com.school.museum

import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.school.museum.data.local.KnowledgeChunkEntity
import com.school.museum.data.local.MuseumEntity
import com.school.museum.data.local.RecognitionHistoryEntity
import com.school.museum.data.qwen.QwenArtworkRecognition
import com.school.museum.data.qwen.QwenRuntimeConfig
import com.school.museum.data.qwen.QwenService
import com.tencent.mmkv.MMKV
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.Locale

class AISummaryFragment : Fragment() {
    private var imageUri: String? = null
    private var topic: String = "Historical Background"
    private lateinit var textViewLlmOutput: TextView
    private lateinit var buttonHearStory: Button
    private val service = QwenService()
    private var latestGuideText = ""
    private var tts: TextToSpeech? = null
    private var isTtsSpeaking = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            imageUri = it.getString("IMAGE_URI")
            topic = it.getString("TOPIC") ?: topic
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_ai_summary, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        textViewLlmOutput = view.findViewById(R.id.textViewLlmOutput)
        buttonHearStory = view.findViewById(R.id.buttonHearStory)
        buttonHearStory.setOnClickListener {
            if (isTtsSpeaking) stopReadingStory() else startReadingStory()
        }
        buildGuide()
    }

    private fun buildGuide() {
        val imageUri = imageUri ?: return
        val mmkv = MMKV.defaultMMKV()
        val config = QwenRuntimeConfig.fromValues(
            apiKey = mmkv.decodeString(AppConstants.KEY_QWEN_API_KEY),
            workspaceId = mmkv.decodeString(AppConstants.KEY_QWEN_WORKSPACE_ID),
            region = mmkv.decodeString(AppConstants.KEY_QWEN_REGION, AppConstants.DEFAULT_QWEN_REGION),
            model = mmkv.decodeString(AppConstants.KEY_QWEN_MODEL, AppConstants.DEFAULT_QWEN_MODEL)
        )
        if (config.apiKey.isBlank()) {
            textViewLlmOutput.text = getString(R.string.qwen_config_missing_message)
            buttonHearStory.isEnabled = false
            return
        }
        textViewLlmOutput.text = getString(R.string.guide_generating_message)
        buttonHearStory.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                val bytes = withContext(Dispatchers.IO) { loadImageBytes(imageUri.toUri()) }
                val imageDataUrl = "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
                val museumId = mmkv.decodeInt(AppConstants.KEY_CURRENT_MUSEUM_ID, 1)
                val style = mmkv.decodeString(AppConstants.KEY_GUIDE_STYLE, AppConstants.DEFAULT_GUIDE_STYLE).orEmpty()
                val role = mmkv.decodeString(AppConstants.KEY_EXPERT_ROLE, AppConstants.DEFAULT_EXPERT_ROLE).orEmpty()
                val db = (requireActivity().application as App).database
                val museum = withContext(Dispatchers.IO) { db.museumDao().getMuseumById(museumId) }
                    ?: throw IllegalStateException("Museum not found")
                val recognition = withContext(Dispatchers.IO) { service.recognizeArtwork(config, imageDataUrl) }
                val snippets = withContext(Dispatchers.IO) {
                    val terms = listOf(recognition.artworkName) + recognition.tags
                    terms.flatMap { term -> db.museumDao().findKnowledgeChunks(museumId, term) }
                        .distinctBy { it.id }
                        .take(5)
                }
                val guide = withContext(Dispatchers.IO) {
                    service.generateGuide(
                        config = config,
                        recognition = recognition,
                        museumName = museum.name,
                        topic = topic,
                        style = style,
                        role = role,
                        knowledgeSnippets = snippets.map { "${it.theme}: ${it.content}" }
                    )
                }
                GuideData(museum, recognition, snippets, guide, style, role, imageUri)
            }.onSuccess { data ->
                latestGuideText = renderGuide(data)
                textViewLlmOutput.text = latestGuideText
                buttonHearStory.isEnabled = true
                persistHistory(data)
            }.onFailure { error ->
                textViewLlmOutput.text = getString(R.string.guide_error_message, error.message ?: "unknown")
                buttonHearStory.isEnabled = false
            }
        }
    }

    private fun renderGuide(data: GuideData): String {
        val sourceSummary = if (data.snippets.isEmpty()) {
            "No exact local Room source matched this artwork. The guide uses the visual recognition result conservatively."
        } else {
            data.snippets.joinToString("\n") { "• ${it.theme}: ${it.content}" }
        }
        return """
            Museum: ${data.museum.name}
            Topic: $topic
            Role: ${data.role}
            Style: ${data.style}

            Artwork: ${data.recognition.artworkName}
            Artist: ${data.recognition.artist}
            Era: ${data.recognition.era}
            Visual Style: ${data.recognition.style}
            Recognition Summary: ${data.recognition.summary}

            Guide Script:
            ${data.guide}

            Room Knowledge Matches:
            $sourceSummary
        """.trimIndent()
    }

    private fun persistHistory(data: GuideData) {
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            (requireActivity().application as App).database.recognitionHistoryDao().insert(
                RecognitionHistoryEntity(
                    createdAt = System.currentTimeMillis(),
                    museumId = data.museum.id,
                    artworkName = data.recognition.artworkName,
                    imageUri = data.imageUri,
                    guideStyle = data.style,
                    expertRole = data.role,
                    guideText = data.guide,
                    sourceSummary = data.snippets.joinToString(" | ") { "${it.theme}: ${it.content}" }
                )
            )
        }
    }

    private fun startReadingStory() {
        if (latestGuideText.isBlank()) return
        if (tts == null) {
            tts = TextToSpeech(requireContext()) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    tts?.setLanguage(Locale.US)
                    speak(latestGuideText)
                }
            }
        } else {
            speak(latestGuideText)
        }
    }

    private fun speak(text: String) {
        isTtsSpeaking = true
        buttonHearStory.text = getString(R.string.button_stop_reading)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "museum_guide")
        tts?.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit
            override fun onDone(utteranceId: String?) {
                activity?.runOnUiThread { stopReadingStory() }
            }
            @Deprecated("Deprecated in Android framework")
            override fun onError(utteranceId: String?) {
                activity?.runOnUiThread { stopReadingStory() }
            }
        })
    }

    private fun stopReadingStory() {
        isTtsSpeaking = false
        buttonHearStory.text = getString(R.string.button_hear_story)
        tts?.stop()
    }

    private fun loadImageBytes(uri: Uri): ByteArray {
        return requireContext().contentResolver.openInputStream(uri)?.use { input ->
            ByteArrayOutputStream().use { output ->
                input.copyTo(output)
                output.toByteArray()
            }
        } ?: throw IOException("Unable to load image bytes")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        tts?.stop()
        tts?.shutdown()
        tts = null
    }

    private data class GuideData(
        val museum: MuseumEntity,
        val recognition: QwenArtworkRecognition,
        val snippets: List<KnowledgeChunkEntity>,
        val guide: String,
        val style: String,
        val role: String,
        val imageUri: String
    )
}
