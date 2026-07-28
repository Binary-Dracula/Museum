@file:Suppress("OVERRIDE_DEPRECATION")

package com.school.museum.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

class AppTextToSpeech(
    context: Context,
    private val onSpeakingChanged: (Boolean) -> Unit,
    private val onFailure: (Failure) -> Unit
) {
    private val appContext = context.applicationContext
    private var engine: TextToSpeech? = null
    private var pendingText: String? = null
    private var isInitializing = false
    private var isReady = false

    fun speak(text: String) {
        if (text.isBlank()) return
        pendingText = text
        if (isReady) {
            speakPendingText()
        } else if (!isInitializing) {
            initialize()
        }
    }

    fun stop() {
        pendingText = null
        engine?.stop()
        onSpeakingChanged(false)
    }

    fun shutdown() {
        pendingText = null
        engine?.stop()
        engine?.shutdown()
        engine = null
        isInitializing = false
        isReady = false
    }

    private fun initialize() {
        engine?.shutdown()
        engine = null
        isInitializing = true
        engine = TextToSpeech(appContext) { status ->
            isInitializing = false
            if (status != TextToSpeech.SUCCESS) {
                resetEngine()
                onFailure(Failure.ENGINE_UNAVAILABLE)
                return@TextToSpeech
            }

            val activeEngine = engine ?: run {
                onFailure(Failure.ENGINE_UNAVAILABLE)
                return@TextToSpeech
            }
            when (activeEngine.setLanguage(Locale.US)) {
                TextToSpeech.LANG_MISSING_DATA -> {
                    resetEngine()
                    onFailure(Failure.LANGUAGE_DATA_MISSING)
                }
                TextToSpeech.LANG_NOT_SUPPORTED -> {
                    resetEngine()
                    onFailure(Failure.LANGUAGE_NOT_SUPPORTED)
                }
                else -> {
                    isReady = true
                    activeEngine.setOnUtteranceProgressListener(
                        object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {
                                onSpeakingChanged(true)
                            }

                            override fun onDone(utteranceId: String?) {
                                onSpeakingChanged(false)
                            }

                            override fun onError(utteranceId: String?) {
                                onSpeakingChanged(false)
                                onFailure(Failure.SPEAK_FAILED)
                            }

                            override fun onError(utteranceId: String?, errorCode: Int) {
                                onSpeakingChanged(false)
                                onFailure(Failure.SPEAK_FAILED)
                            }
                        }
                    )
                    speakPendingText()
                }
            }
        }
    }

    private fun speakPendingText() {
        val text = pendingText ?: return
        pendingText = null
        val result = engine?.speak(text, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
        if (result == TextToSpeech.ERROR) {
            onSpeakingChanged(false)
            onFailure(Failure.SPEAK_FAILED)
        }
    }

    private fun resetEngine() {
        engine?.shutdown()
        engine = null
        isReady = false
        isInitializing = false
        onSpeakingChanged(false)
    }

    enum class Failure {
        ENGINE_UNAVAILABLE,
        LANGUAGE_DATA_MISSING,
        LANGUAGE_NOT_SUPPORTED,
        SPEAK_FAILED
    }

    private companion object {
        const val UTTERANCE_ID = "museum_guide"
    }
}
