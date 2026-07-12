package com.school.museum

import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.os.Bundle
import android.view.Gravity
import android.view.Surface
import android.view.TextureView
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class VideoPlayerActivity : AppCompatActivity() {
    private lateinit var root: ViewGroup
    private lateinit var textureView: TextureView
    private lateinit var loadingIndicator: ProgressBar
    private lateinit var statusText: TextView
    private var mediaPlayer: MediaPlayer? = null
    private var surface: Surface? = null
    private var videoPath: String = ""
    private var videoWidth = 0
    private var videoHeight = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_player)
        enterFullscreen()

        findViewById<ImageButton>(R.id.video_back_button).setOnClickListener { finish() }
        root = findViewById(R.id.video_player_root)
        textureView = findViewById(R.id.video_player_view)
        loadingIndicator = findViewById(R.id.video_player_loading)
        statusText = findViewById(R.id.video_player_status)

        videoPath = intent.getStringExtra(EXTRA_VIDEO_PATH).orEmpty()
        if (videoPath.isBlank() || !File(videoPath).exists()) {
            Toast.makeText(this, R.string.video_player_missing, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        textureView.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
            override fun onSurfaceTextureAvailable(surfaceTexture: SurfaceTexture, width: Int, height: Int) {
                preparePlayer(surfaceTexture)
            }

            override fun onSurfaceTextureSizeChanged(surfaceTexture: SurfaceTexture, width: Int, height: Int) {
                updateVideoBounds()
            }

            override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                releasePlayer()
                return true
            }

            override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) = Unit
        }
        if (textureView.isAvailable) {
            textureView.surfaceTexture?.let(::preparePlayer)
        }
    }

    private fun preparePlayer(surfaceTexture: SurfaceTexture) {
        releasePlayer()
        loadingIndicator.visibility = View.VISIBLE
        statusText.visibility = View.VISIBLE
        surface = Surface(surfaceTexture)
        mediaPlayer = MediaPlayer().apply {
            setDataSource(videoPath)
            setSurface(surface)
            isLooping = true
            setOnPreparedListener { player ->
                this@VideoPlayerActivity.videoWidth = player.videoWidth
                this@VideoPlayerActivity.videoHeight = player.videoHeight
                updateVideoBounds()
                loadingIndicator.visibility = View.GONE
                statusText.visibility = View.GONE
                player.start()
            }
            setOnVideoSizeChangedListener { _, width, height ->
                this@VideoPlayerActivity.videoWidth = width
                this@VideoPlayerActivity.videoHeight = height
                updateVideoBounds()
            }
            setOnErrorListener { _, _, _ ->
                Toast.makeText(this@VideoPlayerActivity, R.string.video_player_failed, Toast.LENGTH_SHORT).show()
                finish()
                true
            }
            prepareAsync()
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) enterFullscreen()
    }

    override fun onDestroy() {
        releasePlayer()
        super.onDestroy()
    }

    private fun updateVideoBounds() {
        if (videoWidth <= 0 || videoHeight <= 0 || root.width <= 0 || root.height <= 0) return
        val rootWidth = root.width
        val rootHeight = root.height
        val videoRatio = videoWidth.toFloat() / videoHeight.toFloat()
        val rootRatio = rootWidth.toFloat() / rootHeight.toFloat()
        val targetWidth: Int
        val targetHeight: Int
        if (videoRatio > rootRatio) {
            targetWidth = rootWidth
            targetHeight = (rootWidth / videoRatio).toInt()
        } else {
            targetHeight = rootHeight
            targetWidth = (rootHeight * videoRatio).toInt()
        }
        textureView.layoutParams = FrameLayoutParams(targetWidth, targetHeight)
    }

    private fun FrameLayoutParams(width: Int, height: Int): android.widget.FrameLayout.LayoutParams {
        return android.widget.FrameLayout.LayoutParams(width, height, Gravity.CENTER)
    }

    private fun releasePlayer() {
        mediaPlayer?.runCatching {
            if (isPlaying) stop()
            reset()
            release()
        }
        mediaPlayer = null
        surface?.release()
        surface = null
    }

    private fun enterFullscreen() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            window.insetsController?.let { controller ->
                controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                controller.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                )
        }
    }

    companion object {
        const val EXTRA_VIDEO_PATH = "VIDEO_PATH"
    }
}
