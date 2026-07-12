package com.school.museum

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.school.museum.data.DashScopeInput
import com.school.museum.data.DashScopeParameters
import com.school.museum.data.DashScopeTaskCreationResponse
import com.school.museum.data.DashScopeTaskStatusResponse
import com.school.museum.data.DashScopeVideoSynthesisRequest
import com.school.museum.utils.Event
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Locale

class VideoGenerationViewModel : ViewModel() {

    companion object {
        private const val TAG = "VideoGenerationVM_DS"
        private const val POLLING_INTERVAL_MS = 30000L // Changed to 30 seconds
        private const val MAX_POLLING_ATTEMPTS = 60 // Max polling time: 30s * 60 = 1800s = 30 minutes
        private const val IMAGE_BASE64_PREFIX = "data:image/png;base64,"
    }

    private val httpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            redactHeader("Authorization")
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    private val gson = Gson()
    private var pollingJob: Job? = null

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _isPolling = MutableLiveData<Boolean>()
    val isPolling: LiveData<Boolean> = _isPolling

    private val _apiErrorMessage = MutableLiveData<Event<String>>()
    val apiErrorMessage: LiveData<Event<String>> = _apiErrorMessage

    private val _videoUrl = MutableLiveData<Event<String>>()
    val videoUrl: LiveData<Event<String>> = _videoUrl

    private val _videoDownloadSuccess = MutableLiveData<Event<String>>()
    val videoDownloadSuccess: LiveData<Event<String>> = _videoDownloadSuccess

    private val _currentTaskStatusMessage = MutableLiveData<Event<String>>()
    val currentTaskStatusMessage: LiveData<Event<String>> = _currentTaskStatusMessage

    fun startVideoGeneration(
        rawImageBase64: String,
        apiKey: String,
        prompt: String,
        model: String,
        durationSeconds: Int,
        synthesisUrl: String,
        taskQueryUrlBase: String
    ) {
        _isLoading.value = true
        pollingJob?.cancel()
        _isPolling.value = false
        _currentTaskStatusMessage.postValue(Event("Submitting video generation task..."))

        viewModelScope.launch {
            try {
                val fullImageBase64 = if (!rawImageBase64.startsWith(IMAGE_BASE64_PREFIX)) {
                    IMAGE_BASE64_PREFIX + rawImageBase64
                } else {
                    rawImageBase64
                }

                val dashScopeInput = DashScopeInput(imageUrl = fullImageBase64)
                val normalizedDuration = durationSeconds.coerceIn(
                    AppConstants.MIN_KLING_VIDEO_DURATION_SECONDS,
                    AppConstants.MAX_KLING_V3_VIDEO_DURATION_SECONDS
                )
                val dashScopeParams = DashScopeParameters(prompt = prompt, duration = normalizedDuration)
                val requestPayload = DashScopeVideoSynthesisRequest(
                    model = model.ifBlank { AppConstants.DEFAULT_KLING_MODEL },
                    input = dashScopeInput,
                    parameters = dashScopeParams
                )

                val requestBodyString = gson.toJson(requestPayload)
                val requestContent = requestBodyString.toRequestBody("application/json; charset=utf-8".toMediaTypeOrNull())

                val request = Request.Builder()
                    .url(synthesisUrl.ifBlank { AppConstants.DEFAULT_KLING_SYNTHESIS_URL })
                    .header("Authorization", "Bearer $apiKey")
                    .header("X-DashScope-Async", "enable")
                    .header("Content-Type", "application/json")
                    .post(requestContent)
                    .build()

                Log.i(TAG, "Executing DashScope Video Synthesis POST request to: ${request.url}")
                val response = withContext(Dispatchers.IO) { httpClient.newCall(request).execute() }
                val responseBodyString = response.body?.string()
                response.close()

                if (response.isSuccessful && !responseBodyString.isNullOrEmpty()) {
                    val taskCreationResponse = gson.fromJson(responseBodyString, DashScopeTaskCreationResponse::class.java)
                    if (taskCreationResponse.output?.taskId != null &&
                        (taskCreationResponse.output.taskStatus == "PENDING" ||
                         taskCreationResponse.output.taskStatus == "PROCESSING" ||
                         taskCreationResponse.output.taskStatus == "RUNNING")) {
                        val taskId = taskCreationResponse.output.taskId
                        _currentTaskStatusMessage.postValue(Event("Task submitted (ID: $taskId), status: ${taskCreationResponse.output.taskStatus}. Polling starts in 30 seconds."))
                        Log.i(TAG, "DashScope task created successfully. Task ID: $taskId, Status: ${taskCreationResponse.output.taskStatus}. Polling will start after initial delay.")
                        pollDashScopeTaskStatus(taskId, apiKey, taskQueryUrlBase)
                    } else if (taskCreationResponse.output?.taskId != null &&
                               (taskCreationResponse.output.taskStatus == "SUCCEEDED" || taskCreationResponse.output.taskStatus == "FAILED")){
                         val taskId = taskCreationResponse.output.taskId
                        _currentTaskStatusMessage.postValue(Event("Task status after creation: ${taskCreationResponse.output.taskStatus} (ID: $taskId). Details will be checked in 30 seconds."))
                        Log.w(TAG, "DashScope task already in terminal state post-creation. ID: $taskId, Status: ${taskCreationResponse.output.taskStatus}. Polling for details after initial delay.")
                        pollDashScopeTaskStatus(taskId, apiKey, taskQueryUrlBase)
                    } else if (taskCreationResponse.code != null) {
                        Log.e(TAG, "DashScope API error after task creation: ${taskCreationResponse.code} - ${taskCreationResponse.message}")
                        _apiErrorMessage.postValue(Event("API error: ${taskCreationResponse.message} (code: ${taskCreationResponse.code})"))
                    } else {
                        Log.e(TAG, "DashScope task creation failed or invalid response: $responseBodyString")
                        _apiErrorMessage.postValue(Event("Failed to create video task. Invalid response."))
                    }
                } else {
                    Log.e(TAG, "DashScope task creation request failed. Code: ${response.code}, Body: $responseBodyString")
                    val errorMsg = gson.fromJson(responseBodyString, DashScopeTaskCreationResponse::class.java)?.message ?: "HTTP ${response.code}"
                    _apiErrorMessage.postValue(Event("Video task creation request failed: $errorMsg"))
                }

            } catch (e: JsonSyntaxException) {
                Log.e(TAG, "Error parsing JSON for DashScope task creation: ${e.message}", e)
                _apiErrorMessage.postValue(Event("Response parsing error: ${e.message}"))
            } catch (e: IOException) {
                Log.e(TAG, "Network error during DashScope task creation: ${e.message}", e)
                _apiErrorMessage.postValue(Event("Network error: ${e.message ?: "Please check your connection."}"))
            } catch (e: Exception) {
                Log.e(TAG, "Unknown error during DashScope task creation: ${e.message}", e)
                _apiErrorMessage.postValue(Event("Unknown error: ${e.message ?: "An unexpected error occurred."}"))
            } finally {
                _isLoading.postValue(false)
            }
        }
    }

    private fun pollDashScopeTaskStatus(taskId: String, apiKey: String, taskQueryUrlBase: String) {
        _isPolling.value = true
        pollingJob = viewModelScope.launch {
            Log.i(TAG, "DashScope polling initiated for task ID: $taskId. First attempt after ${POLLING_INTERVAL_MS}ms. Max attempts $MAX_POLLING_ATTEMPTS")
            // Initial delay before the first polling attempt
            delay(POLLING_INTERVAL_MS)
            
            var attempts = 0
            var taskCompleted = false

            while (attempts < MAX_POLLING_ATTEMPTS && !taskCompleted) {
                attempts++
                Log.d(TAG, "DashScope Polling attempt #$attempts for task ID: $taskId")
                _currentTaskStatusMessage.postValue(Event("Checking task status (ID: $taskId, attempt $attempts)..."))

                try {
                    val normalizedBaseUrl = taskQueryUrlBase.ifBlank { AppConstants.DEFAULT_KLING_TASK_QUERY_URL_BASE }
                        .let { if (it.endsWith("/")) it else "$it/" }
                    val pollingUrl = normalizedBaseUrl + taskId
                    val request = Request.Builder()
                        .url(pollingUrl)
                        .header("Authorization", "Bearer $apiKey")
                        .get()
                        .build()

                    Log.i(TAG, "Executing DashScope GET API request to: ${request.url}")
                    val response = withContext(Dispatchers.IO) { httpClient.newCall(request).execute() }
                    val responseBodyString = response.body?.string()
                    response.close()

                    if (response.isSuccessful && !responseBodyString.isNullOrEmpty()) {
                        val taskStatusResponse = gson.fromJson(responseBodyString, DashScopeTaskStatusResponse::class.java)
                        val taskOutput = taskStatusResponse.output

                        if (taskOutput != null) {
                            _currentTaskStatusMessage.postValue(Event("Task ID: $taskId, status: ${taskOutput.taskStatus}"))
                            when (taskOutput.taskStatus) {
                                "SUCCEEDED" -> {
                                    if (!taskOutput.videoUrl.isNullOrEmpty()) {
                                        Log.i(TAG, "DashScope Polling: Task $taskId Succeeded. Video URL: ${taskOutput.videoUrl}")
                                        _videoUrl.postValue(Event(taskOutput.videoUrl))
                                        _currentTaskStatusMessage.postValue(Event("Video generated successfully."))
                                    } else {
                                        Log.e(TAG, "DashScope Polling: Task $taskId Succeeded but video URL is missing.")
                                        _apiErrorMessage.postValue(Event("Task $taskId succeeded, but no video URL was found."))
                                    }
                                    taskCompleted = true
                                }
                                "FAILED" -> {
                                    val errorDetail = "${taskOutput.code ?: "N/A"}: ${taskOutput.message ?: "Unknown reason"}"
                                    Log.e(TAG, "DashScope Polling: Task $taskId Failed. Details: $errorDetail")
                                    _apiErrorMessage.postValue(Event("Task $taskId failed: $errorDetail"))
                                    _currentTaskStatusMessage.postValue(Event("Task failed: $errorDetail"))
                                    taskCompleted = true
                                }
                                "CANCELED" -> { 
                                    Log.w(TAG, "DashScope Polling: Task $taskId was CANCELED.")
                                    _apiErrorMessage.postValue(Event("Task $taskId was canceled."))
                                    _currentTaskStatusMessage.postValue(Event("Task $taskId canceled."))
                                    taskCompleted = true
                                }
                                "PENDING", "PROCESSING", "RUNNING" -> { 
                                    Log.i(TAG, "DashScope Polling: Task $taskId is ${taskOutput.taskStatus}. Continuing polling...")
                                }
                                else -> { 
                                    Log.w(TAG, "DashScope Polling: Task $taskId has unknown or unhandled status: ${taskOutput.taskStatus}")
                                    _apiErrorMessage.postValue(Event("Task $taskId returned an unknown status: ${taskOutput.taskStatus}"))
                                    _currentTaskStatusMessage.postValue(Event("Task $taskId status unknown: ${taskOutput.taskStatus}"))
                                    taskCompleted = true 
                                }
                            }
                        } else if (taskStatusResponse.code != null) {
                            Log.e(TAG, "DashScope Polling: API error for task $taskId: ${taskStatusResponse.code} - ${taskStatusResponse.message}")
                            _apiErrorMessage.postValue(Event("API error while polling task $taskId: ${taskStatusResponse.message} (code: ${taskStatusResponse.code})"))
                            taskCompleted = true
                        } else {
                            Log.e(TAG, "DashScope Polling: Invalid response for task $taskId. Body: $responseBodyString")
                            _apiErrorMessage.postValue(Event("Invalid response while polling task $taskId."))
                             if (attempts >= MAX_POLLING_ATTEMPTS) taskCompleted = true 
                        }
                    } else {
                        Log.e(TAG, "DashScope Polling request failed for task $taskId. Code: ${response.code}, Body: $responseBodyString")
                         val errorMsg = gson.fromJson(responseBodyString, DashScopeTaskStatusResponse::class.java)?.message ?: "HTTP ${response.code}"
                        _apiErrorMessage.postValue(Event("Polling request for task $taskId failed: $errorMsg"))
                        if (response.code == 404 && attempts > 5) { 
                            taskCompleted = true 
                        }
                    }

                    // Subsequent delays are handled here, after processing the current attempt
                    if (!taskCompleted && attempts < MAX_POLLING_ATTEMPTS) {
                        delay(POLLING_INTERVAL_MS)
                    }

                } catch (e: JsonSyntaxException) {
                    Log.e(TAG, "Error parsing JSON for DashScope polling (Task $taskId, Attempt $attempts): ${e.message}", e)
                    _apiErrorMessage.postValue(Event("Polling response parsing error: ${e.message}"))
                    if (attempts >= MAX_POLLING_ATTEMPTS) taskCompleted = true
                } catch (e: IOException) {
                    Log.e(TAG, "Network error during DashScope polling (Task $taskId, Attempt $attempts): ${e.message}", e)
                    _apiErrorMessage.postValue(Event("Polling network error (attempt $attempts): ${e.message ?: "Please check your connection."}"))
                    if (attempts < MAX_POLLING_ATTEMPTS) delay(POLLING_INTERVAL_MS) else taskCompleted = true
                } catch (e: Exception) {
                    Log.e(TAG, "Unknown error during DashScope polling (Task $taskId, Attempt $attempts): ${e.message}", e)
                    _apiErrorMessage.postValue(Event("Unknown polling error: ${e.message ?: "An unexpected error occurred."}"))
                    taskCompleted = true 
                }
            } 

            if (!taskCompleted && attempts >= MAX_POLLING_ATTEMPTS) {
                Log.w(TAG, "DashScope Polling: Task $taskId timed out after $MAX_POLLING_ATTEMPTS attempts.")
                _apiErrorMessage.postValue(Event("Timed out while retrieving task $taskId. Check your connection or retry later."))
                _currentTaskStatusMessage.postValue(Event("Task $taskId timed out."))
            }
            _isPolling.value = false
            Log.i(TAG, "DashScope Polling finished for task ID: $taskId")
        }
    }

    fun downloadVideo(context: Context, videoUrl: String) {
        viewModelScope.launch {
            try {
                _currentTaskStatusMessage.postValue(Event("Downloading video..."))
                Log.i(TAG, "Starting video download from: $videoUrl")
                
                val videoFile = withContext(Dispatchers.IO) {
                    val response = httpClient.newCall(Request.Builder().url(videoUrl).build()).execute()
                    val videoBytes = response.body?.bytes()
                    response.close()
                    
                    if (videoBytes == null || videoBytes.isEmpty()) {
                        Log.e(TAG, "Downloaded video bytes are null or empty")
                        return@withContext null
                    }
                    
                    // Create the local video directory.
                    val videosDir = File(context.filesDir, "videos")
                    if (!videosDir.exists()) {
                        videosDir.mkdirs()
                    }
                    
                    // Create a unique file name.
                    val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(System.currentTimeMillis())
                    val videoFile = File(videosDir, "video_$timestamp.mp4")
                    
                    // Write the file.
                    FileOutputStream(videoFile).use { fos ->
                        fos.write(videoBytes)
                        fos.flush()
                    }
                    
                    Log.i(TAG, "Video downloaded successfully to: ${videoFile.absolutePath}")
                    videoFile
                }
                
                if (videoFile != null && videoFile.exists()) {
                    val filePath = videoFile.absolutePath
                    _videoDownloadSuccess.postValue(Event(filePath))
                    _currentTaskStatusMessage.postValue(Event("Video saved to: $filePath"))
                    Log.i(TAG, "Video download completed: $filePath")
                } else {
                    Log.e(TAG, "Failed to download or save video file")
                    _apiErrorMessage.postValue(Event("Video download failed."))
                }
                
            } catch (e: IOException) {
                Log.e(TAG, "Network error during video download: ${e.message}", e)
                _apiErrorMessage.postValue(Event("Network error while downloading video: ${e.message ?: "Please check your connection."}"))
            } catch (e: Exception) {
                Log.e(TAG, "Unknown error during video download: ${e.message}", e)
                _apiErrorMessage.postValue(Event("Unknown error while downloading video: ${e.message ?: "An unexpected error occurred."}"))
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        pollingJob?.cancel()
        Log.d(TAG, "ViewModel cleared, DashScope polling job cancelled.")
    }
}
