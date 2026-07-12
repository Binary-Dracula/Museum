package com.school.museum.data

import com.google.gson.annotations.SerializedName

// 1. Video Synthesis Request Models (POST)
data class DashScopeVideoSynthesisRequest(
    @SerializedName("model") val model: String,
    @SerializedName("input") val input: DashScopeInput,
    @SerializedName("parameters") val parameters: DashScopeParameters? = null
)

data class DashScopeInput(
    @SerializedName("img_url") val imageUrl: String // Field name in JSON is img_url
)

data class DashScopeParameters(
    // Default values as per DashScope documentation for wan2.2-i2v-flash
    @SerializedName("resolution") val resolution: String = "480P", 
    @SerializedName("prompt_extend") val promptExtend: Boolean = false,
    @SerializedName("prompt") val prompt: String? = null,
    @SerializedName("duration") val duration: Int? = null
    // Add other parameters like style, seed, negative_prompt, motion_level if needed
)

// 2. Video Synthesis Response Models (POST)
data class DashScopeTaskCreationResponse(
    @SerializedName("output") val output: DashScopeTaskCreationOutput?,
    @SerializedName("request_id") val requestId: String,
    // For direct API errors not nested under 'output'
    @SerializedName("code") val code: String? = null, 
    @SerializedName("message") val message: String? = null
)

data class DashScopeTaskCreationOutput(
    @SerializedName("task_status") val taskStatus: String,
    @SerializedName("task_id") val taskId: String
)

// 3. Task Status Query Response Models (GET)
data class DashScopeTaskStatusResponse(
    @SerializedName("output") val output: DashScopeTaskStatusOutput?,
    @SerializedName("request_id") val requestId: String,
    @SerializedName("usage") val usage: DashScopeUsage? = null,
    // For direct API errors not nested under 'output'
    @SerializedName("code") val code: String? = null, 
    @SerializedName("message") val message: String? = null
)

data class DashScopeTaskStatusOutput(
    @SerializedName("task_id") val taskId: String,
    @SerializedName("task_status") val taskStatus: String,
    @SerializedName("video_url") val videoUrl: String? = null,
    @SerializedName("submit_time") val submitTime: String? = null,
    @SerializedName("scheduled_time") val scheduledTime: String? = null,
    @SerializedName("end_time") val endTime: String? = null,
    @SerializedName("orig_prompt") val originalPrompt: String? = null, // Renamed for clarity
    @SerializedName("actual_prompt") val actualPrompt: String? = null, // Renamed for clarity
    // Fields for FAILED task status
    @SerializedName("code") val code: String? = null, 
    @SerializedName("message") val message: String? = null 
)

data class DashScopeUsage(
    @SerializedName("duration") val duration: Int? = null,
    @SerializedName("video_count") val videoCount: Int? = null,
    @SerializedName("SR") val sr: Int? = null // Assuming SR is an integer, adjust if it's a string like "1080"
)

// 4. Generic API Error (alternative structure if API returns this directly)
// This might be redundant if DashScopeTaskCreationResponse and DashScopeTaskStatusResponse handle errors via their nullable 'code' and 'message' fields.
// However, it's good to have if the error structure is completely different.
// For now, we assume errors are part of the main response structures.

// Enum for Task Status (optional but good for type safety)
// enum class DashScopeTaskStatus {
// PENDING,
// SUCCEEDED,
// FAILED,
// PROCESSING, // Add other statuses as per documentation
// UNKNOWN
// }
