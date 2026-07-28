package com.school.museum.util

import android.media.AudioAttributes
import android.media.MediaPlayer

class CloudAudioPlayer(
    private val onPlayingChanged: (Boolean) -> Unit,
    private val onFailure: (String) -> Unit
) {
    private var mediaPlayer: MediaPlayer? = null
    private var urls: List<String> = emptyList()
    private var currentIndex = 0

    fun play(audioUrls: List<String>) {
        stop()
        if (audioUrls.isEmpty()) {
            onFailure("Cloud Text-to-Speech returned no audio.")
            return
        }
        urls = audioUrls
        currentIndex = 0
        playCurrent()
    }

    fun stop() {
        mediaPlayer?.setOnCompletionListener(null)
        mediaPlayer?.setOnErrorListener(null)
        mediaPlayer?.stopSafely()
        mediaPlayer?.release()
        mediaPlayer = null
        urls = emptyList()
        currentIndex = 0
        onPlayingChanged(false)
    }

    fun release() {
        stop()
    }

    private fun playCurrent() {
        val url = urls.getOrNull(currentIndex) ?: run {
            stop()
            return
        }
        mediaPlayer = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            setDataSource(url)
            setOnPreparedListener {
                onPlayingChanged(true)
                start()
            }
            setOnCompletionListener {
                releaseCurrent()
                currentIndex += 1
                if (currentIndex < urls.size) {
                    playCurrent()
                } else {
                    urls = emptyList()
                    currentIndex = 0
                    onPlayingChanged(false)
                }
            }
            setOnErrorListener { _, what, extra ->
                releaseCurrent()
                urls = emptyList()
                currentIndex = 0
                onPlayingChanged(false)
                onFailure("Cloud speech playback failed (what=$what, extra=$extra).")
                true
            }
            prepareAsync()
        }
    }

    private fun releaseCurrent() {
        mediaPlayer?.setOnCompletionListener(null)
        mediaPlayer?.setOnErrorListener(null)
        mediaPlayer?.release()
        mediaPlayer = null
    }

    private fun MediaPlayer.stopSafely() {
        runCatching { stop() }
    }
}
