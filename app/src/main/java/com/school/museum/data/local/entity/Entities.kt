package com.school.museum.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "museums")
data class MuseumEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "artworks")
data class ArtworkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "museum_id") val museumId: Long,
    val name: String,
    val summary: String = "",
    val tags: String = ""
)

@Entity(tableName = "knowledge_chunks")
data class KnowledgeChunkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "museum_id") val museumId: Long,
    @ColumnInfo(name = "artwork_id") val artworkId: Long? = null,
    val title: String,
    val content: String,
    val tags: String = ""
)

@Entity(tableName = "recognition_history")
data class RecognitionHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "museum_id") val museumId: Long? = null,
    @ColumnInfo(name = "artwork_id") val artworkId: Long? = null,
    @ColumnInfo(name = "artwork_name") val artworkName: String,
    @ColumnInfo(name = "captured_at") val capturedAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "style_name") val styleName: String? = null,
    @ColumnInfo(name = "expert_role") val expertRole: String? = null
)

@Entity(tableName = "generated_guide_records")
data class GeneratedGuideRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "history_id") val historyId: Long,
    @ColumnInfo(name = "guide_text") val guideText: String,
    @ColumnInfo(name = "source_summary") val sourceSummary: String = "",
    @ColumnInfo(name = "generated_at") val generatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "video_tasks")
data class VideoTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "history_id") val historyId: Long? = null,
    @ColumnInfo(name = "remote_task_id") val remoteTaskId: String? = null,
    val status: String = "queued",
    @ColumnInfo(name = "video_url") val videoUrl: String? = null,
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "auth_users")
data class AuthUserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val email: String,
    val displayName: String,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)
