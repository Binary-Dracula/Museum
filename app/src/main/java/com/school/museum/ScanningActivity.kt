package com.school.museum

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ScanningActivity : AppCompatActivity() {

    private var pendingCameraUri: Uri? = null
    private var sourceDialog: AlertDialog? = null

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCamera()
        } else {
            Toast.makeText(this, R.string.scan_camera_permission_denied, Toast.LENGTH_LONG).show()
        }
    }

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            openAiResult(uri)
        } else {
            Toast.makeText(this, R.string.scan_capture_cancelled, Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private val chooseImageLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) {
            Toast.makeText(this, R.string.scan_image_not_selected, Toast.LENGTH_SHORT).show()
            finish()
            return@registerForActivityResult
        }
        runCatching {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        openAiResult(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scanning)
        pendingCameraUri = savedInstanceState
            ?.getString(KEY_PENDING_CAMERA_URI)
            ?.let(Uri::parse)

        findViewById<Button>(R.id.button_choose_source).setOnClickListener {
            showImageSourceDialog()
        }
        if (savedInstanceState == null) {
            showImageSourceDialog()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(KEY_PENDING_CAMERA_URI, pendingCameraUri?.toString())
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        sourceDialog?.dismiss()
        super.onDestroy()
    }

    private fun showImageSourceDialog() {
        if (sourceDialog?.isShowing == true) return
        sourceDialog = AlertDialog.Builder(this)
            .setTitle(R.string.scan_source_title)
            .setItems(
                arrayOf(
                    getString(R.string.scan_source_camera),
                    getString(R.string.scan_source_gallery)
                )
            ) { _, which ->
                when (which) {
                    0 -> startCameraCapture()
                    1 -> chooseImageLauncher.launch(arrayOf("image/*"))
                }
            }
            .setOnCancelListener { finish() }
            .show()
    }

    private fun startCameraCapture() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchCamera()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun launchCamera() {
        runCatching {
            val uri = createImageUri()
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        }.onFailure { error ->
            val message = if (error is ActivityNotFoundException) {
                getString(R.string.scan_camera_unavailable)
            } else {
                getString(R.string.scan_camera_failed, error.message ?: getString(R.string.unknown_error))
            }
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        }
    }

    private fun createImageUri(): Uri {
        val imageDirectory = File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "Museum")
        if (!imageDirectory.exists() && !imageDirectory.mkdirs()) {
            throw IllegalStateException("Unable to create camera image directory")
        }
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val imageFile = File(imageDirectory, "museum_scan_$timestamp.jpg")
        return FileProvider.getUriForFile(
            this,
            "$packageName.fileprovider",
            imageFile
        )
    }

    private fun openAiResult(imageUri: Uri) {
        val intent = Intent(this, IntroductionActivity::class.java).apply {
            putExtra("IMAGE_URI", imageUri.toString())
            putExtra("TOPIC", DEFAULT_SCAN_TOPIC)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(intent)
        finish()
    }

    companion object {
        private const val DEFAULT_SCAN_TOPIC = "Artwork recognition and museum guide"
        private const val KEY_PENDING_CAMERA_URI = "pending_camera_uri"
    }
}
