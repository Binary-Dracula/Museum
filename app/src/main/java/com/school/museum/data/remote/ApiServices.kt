package com.school.museum.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

data class ArtworkRecognitionRequest(
    val imageBase64: String
)

data class ArtworkRecognitionResponse(
    val artworkId: String? = null,
    val artworkName: String = "",
    val summary: String = "",
    val tags: List<String> = emptyList()
)

data class GuideGenerationRequest(
    val artworkName: String,
    val knowledgeSnippets: List<String>,
    val explanationStyle: String?,
    val expertRole: String?,
    val museumContext: String?
)

data class GuideGenerationResponse(
    val guideText: String = "",
    val sourceSummary: String = ""
)

data class VideoGenerationRequest(
    val artworkName: String,
    val guideText: String
)

data class VideoGenerationResponse(
    val taskId: String = "",
    val status: String = "queued",
    val videoUrl: String? = null
)

interface ArtworkRecognitionApi {
    @POST("api/v1/artworks/recognize")
    suspend fun recognizeArtwork(
        @Body request: ArtworkRecognitionRequest
    ): ArtworkRecognitionResponse
}

interface GuideGenerationApi {
    @POST("api/v1/guides/generate")
    suspend fun generateGuide(
        @Body request: GuideGenerationRequest
    ): GuideGenerationResponse
}

interface VideoGenerationApi {
    @POST("api/v1/videos/generate")
    suspend fun generateVideo(
        @Body request: VideoGenerationRequest
    ): VideoGenerationResponse

    @GET("api/v1/videos/{taskId}")
    suspend fun getVideoTask(
        @Path("taskId") taskId: String
    ): VideoGenerationResponse
}
