package com.school.museum.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.school.museum.AppConstants

@Entity(tableName = "museums")
data class MuseumEntity(
    @PrimaryKey val id: Int,
    val rank: Int,
    val name: String,
    val country: String,
    val city: String,
    val overview: String,
    @ColumnInfo(name = "highlight_exhibits") val highlightExhibits: String,
    @ColumnInfo(name = "visitor_info") val visitorInfo: String,
    @ColumnInfo(name = "recommended_route") val recommendedRoute: String,
    val tags: String
)

@Entity(
    tableName = "artworks",
    foreignKeys = [
        ForeignKey(
            entity = MuseumEntity::class,
            parentColumns = ["id"],
            childColumns = ["museum_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("museum_id")]
)
data class ArtworkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "museum_id") val museumId: Int,
    val name: String,
    val artist: String,
    val era: String,
    val style: String,
    val description: String,
    val tags: String
)

@Entity(
    tableName = "knowledge_chunks",
    foreignKeys = [
        ForeignKey(
            entity = MuseumEntity::class,
            parentColumns = ["id"],
            childColumns = ["museum_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("museum_id")]
)
data class KnowledgeChunkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "museum_id") val museumId: Int,
    @ColumnInfo(name = "artwork_name") val artworkName: String,
    val theme: String,
    val content: String,
    val tags: String
)

@Entity(tableName = "recognition_history")
data class RecognitionHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "museum_id") val museumId: Int,
    @ColumnInfo(name = "artwork_name") val artworkName: String,
    @ColumnInfo(name = "image_uri") val imageUri: String,
    @ColumnInfo(name = "guide_style") val guideStyle: String,
    @ColumnInfo(name = "expert_role") val expertRole: String,
    @ColumnInfo(name = "guide_text") val guideText: String,
    @ColumnInfo(name = "source_summary") val sourceSummary: String,
    @ColumnInfo(name = "video_prompt") val videoPrompt: String? = null,
    val artist: String = "",
    val era: String = "",
    @ColumnInfo(name = "artwork_style") val artworkStyle: String = "",
    @ColumnInfo(name = "recognition_summary") val recognitionSummary: String = "",
    val topic: String = AppConstants.DEFAULT_INTEREST_TOPIC,
    @ColumnInfo(name = "pipeline_status") val pipelineStatus: String = "GUIDE_READY",
    @ColumnInfo(name = "video_task_id") val videoTaskId: String? = null,
    @ColumnInfo(name = "video_url") val videoUrl: String? = null,
    @ColumnInfo(name = "video_local_path") val videoLocalPath: String? = null,
    @ColumnInfo(name = "error_message") val errorMessage: String? = null
)

@Entity(
    tableName = "chat_messages",
    foreignKeys = [
        ForeignKey(
            entity = RecognitionHistoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["history_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("history_id")]
)
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "history_id") val historyId: Long,
    val role: String,
    val type: String,
    val content: String,
    @ColumnInfo(name = "media_uri") val mediaUri: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long
)

object ChatMessageRole {
    const val USER = "USER"
    const val ASSISTANT = "ASSISTANT"
}

object ChatMessageType {
    const val IMAGE = "IMAGE"
    const val RECOGNITION = "RECOGNITION"
    const val GUIDE = "GUIDE"
    const val SOURCE = "SOURCE"
    const val VIDEO = "VIDEO"
    const val RECOMMENDATION = "RECOMMENDATION"
    const val TEXT = "TEXT"
    const val ERROR = "ERROR"
}
