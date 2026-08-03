package com.school.museum

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.school.museum.data.local.ChatMessageEntity
import com.school.museum.data.local.ChatMessageRole
import com.school.museum.data.local.ChatMessageType
import com.school.museum.data.qwen.QwenRuntimeConfig
import com.school.museum.data.qwen.QwenTtsService
import com.school.museum.util.AppTextToSpeech
import com.school.museum.util.CloudAudioPlayer
import com.tencent.mmkv.MMKV
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class IntroductionActivity : AppCompatActivity() {
    private val viewModel: GuidePipelineViewModel by viewModels()
    private lateinit var chatTitle: TextView
    private lateinit var pageStatus: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var suggestionsScroll: HorizontalScrollView
    private lateinit var input: EditText
    private lateinit var sendButton: Button
    private lateinit var adapter: ChatMessageAdapter
    private lateinit var textToSpeech: AppTextToSpeech
    private lateinit var cloudAudioPlayer: CloudAudioPlayer
    private val qwenTtsService = QwenTtsService()
    private var cloudTtsJob: Job? = null
    private var currentSpeechText = ""
    private var currentSpeechMessageId: Long? = null
    private var cachedCloudText = ""
    private var cachedCloudAudioUrls: List<String> = emptyList()
    private var isSpeaking = false
    private var canChat = false
    private var lastTimelineSize = -1
    private var lastTimelineTailId: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_introduction)
        bindViews()
        configureTimeline()
        configureTextToSpeech()
        configureActions()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect(::render)
            }
        }
        viewModel.start(
            imageUri = intent.getStringExtra(EXTRA_IMAGE_URI),
            historyId = intent.getLongExtra(EXTRA_HISTORY_ID, -1L).takeIf { it > 0 }
        )
    }

    private fun bindViews() {
        chatTitle = findViewById(R.id.chat_title)
        pageStatus = findViewById(R.id.pipeline_status)
        recyclerView = findViewById(R.id.chat_recycler_view)
        suggestionsScroll = findViewById(R.id.chat_suggestions_scroll)
        input = findViewById(R.id.chat_input)
        sendButton = findViewById(R.id.chat_send_button)
    }

    private fun configureTimeline() {
        adapter = ChatMessageAdapter(
            onListen = ::toggleSpeech,
            onWatchVideo = ::openVideo,
            onRetryVideo = viewModel::retryVideo
        )
        recyclerView.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        recyclerView.adapter = adapter
        recyclerView.itemAnimator = null
    }

    private fun configureActions() {
        findViewById<ImageButton>(R.id.result_back_button).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        sendButton.setOnClickListener { submitInput() }
        input.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                submitInput()
                true
            } else {
                false
            }
        }
        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                sendButton.isEnabled = canChat && !s.isNullOrBlank()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
        findViewById<Button>(R.id.chat_suggestion_story).setOnClickListener {
            submitSuggestion("Tell me the historical story behind this artwork as a short narrative.")
        }
        findViewById<Button>(R.id.chat_suggestion_details).setOnClickListener {
            submitSuggestion("What visual details should I look at closely, and what do they mean?")
        }
        findViewById<Button>(R.id.chat_suggestion_importance).setOnClickListener {
            submitSuggestion("Why is this artwork important in art and cultural history?")
        }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val state = viewModel.uiState.value
                if (state.isLoading || state.isSendingMessage) {
                    Toast.makeText(
                        this@IntroductionActivity,
                        if (state.record == null) R.string.chat_wait_for_initial_guide else R.string.pipeline_wait_message,
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    private fun submitInput() {
        val question = input.text.toString().trim()
        if (!canChat || question.isBlank()) return
        input.text.clear()
        viewModel.sendMessage(question)
    }

    private fun submitSuggestion(question: String) {
        if (!canChat) return
        viewModel.sendMessage(question)
    }

    private fun render(state: GuidePipelineUiState) {
        chatTitle.text = state.record?.artworkName ?: getString(R.string.chat_title)
        pageStatus.text = state.chatStatus ?: state.status
        canChat = state.record != null && !state.isSendingMessage
        input.isEnabled = canChat
        sendButton.isEnabled = canChat && input.text.isNotBlank()
        suggestionsScroll.visibility = if (canChat) View.VISIBLE else View.GONE

        val timeline = buildList {
            state.messages.forEach { add(ChatTimelineItem.Message(it)) }
            if (!state.error.isNullOrBlank() && state.record == null) {
                add(
                    ChatTimelineItem.Message(
                        ChatMessageEntity(
                            id = TRANSIENT_ERROR_MESSAGE_ID,
                            historyId = 0,
                            role = ChatMessageRole.ASSISTANT,
                            type = ChatMessageType.ERROR,
                            content = state.error,
                            createdAt = System.currentTimeMillis()
                        )
                    )
                )
            }
            if (state.isLoading) {
                add(ChatTimelineItem.Typing(PIPELINE_TYPING_ID, state.status))
            }
            if (state.isSendingMessage) {
                add(
                    ChatTimelineItem.Typing(
                        CHAT_TYPING_ID,
                        state.chatStatus ?: "AI guide is thinking..."
                    )
                )
            }
        }
        val shouldScroll = timeline.size != lastTimelineSize || timeline.lastOrNull()?.stableId != lastTimelineTailId
        lastTimelineSize = timeline.size
        lastTimelineTailId = timeline.lastOrNull()?.stableId
        adapter.submitList(timeline) {
            if (shouldScroll && timeline.isNotEmpty()) {
                recyclerView.scrollToPosition(timeline.lastIndex)
            }
        }
    }

    private fun openVideo(path: String) {
        startActivity(
            Intent(this, VideoPlayerActivity::class.java)
                .putExtra(VideoPlayerActivity.EXTRA_VIDEO_PATH, path)
        )
    }

    private fun toggleSpeech(message: ChatMessageEntity) {
        if (isSpeaking && currentSpeechMessageId == message.id) {
            stopSpeaking()
            return
        }
        stopSpeaking()
        currentSpeechMessageId = message.id
        currentSpeechText = message.content
        adapter.setSpeakingMessage(message.id)
        if (cachedCloudText == currentSpeechText && cachedCloudAudioUrls.isNotEmpty()) {
            cloudAudioPlayer.play(cachedCloudAudioUrls)
        } else {
            textToSpeech.speak(currentSpeechText)
        }
    }

    private fun configureTextToSpeech() {
        cloudAudioPlayer = CloudAudioPlayer(
            onPlayingChanged = { speaking -> runOnUiThread { updateSpeechState(speaking) } },
            onFailure = { message ->
                runOnUiThread {
                    updateSpeechState(false)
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
            onSpeakingChanged = { speaking -> runOnUiThread { updateSpeechState(speaking) } },
            onFailure = { runOnUiThread { startCloudSpeech() } }
        )
    }

    private fun startCloudSpeech() {
        val text = currentSpeechText
        if (text.isBlank() || cloudTtsJob?.isActive == true) return
        Toast.makeText(this, R.string.tts_cloud_fallback, Toast.LENGTH_SHORT).show()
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
                if (currentSpeechText != text) return@onSuccess
                cachedCloudText = text
                cachedCloudAudioUrls = urls
                cloudAudioPlayer.play(urls)
            }.onFailure { error ->
                updateSpeechState(false)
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

    private fun updateSpeechState(speaking: Boolean) {
        isSpeaking = speaking
        if (!speaking) {
            adapter.setSpeakingMessage(null)
            currentSpeechMessageId = null
        } else {
            adapter.setSpeakingMessage(currentSpeechMessageId)
        }
    }

    private fun stopSpeaking() {
        cloudTtsJob?.cancel()
        cloudTtsJob = null
        textToSpeech.stop()
        cloudAudioPlayer.stop()
        updateSpeechState(false)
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
        private const val TRANSIENT_ERROR_MESSAGE_ID = -2L
        private const val PIPELINE_TYPING_ID = -10L
        private const val CHAT_TYPING_ID = -11L
    }
}
