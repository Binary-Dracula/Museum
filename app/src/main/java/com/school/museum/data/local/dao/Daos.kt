package com.school.museum.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.school.museum.data.local.entity.ArtworkEntity
import com.school.museum.data.local.entity.AuthUserEntity
import com.school.museum.data.local.entity.GeneratedGuideRecordEntity
import com.school.museum.data.local.entity.KnowledgeChunkEntity
import com.school.museum.data.local.entity.MuseumEntity
import com.school.museum.data.local.entity.RecognitionHistoryEntity
import com.school.museum.data.local.entity.VideoTaskEntity

@Dao
interface MuseumDao {
    @Query("SELECT * FROM museums LIMIT 1")
    suspend fun getAnyMuseum(): MuseumEntity?
}

@Dao
interface ArtworkDao {
    @Query("SELECT * FROM artworks LIMIT 1")
    suspend fun getAnyArtwork(): ArtworkEntity?
}

@Dao
interface KnowledgeChunkDao {
    @Query("SELECT * FROM knowledge_chunks LIMIT 1")
    suspend fun getAnyKnowledgeChunk(): KnowledgeChunkEntity?
}

@Dao
interface RecognitionHistoryDao {
    @Query("SELECT * FROM recognition_history ORDER BY captured_at DESC LIMIT 1")
    suspend fun getLatestRecord(): RecognitionHistoryEntity?
}

@Dao
interface GeneratedGuideRecordDao {
    @Query("SELECT * FROM generated_guide_records ORDER BY generated_at DESC LIMIT 1")
    suspend fun getLatestGuideRecord(): GeneratedGuideRecordEntity?
}

@Dao
interface VideoTaskDao {
    @Query("SELECT * FROM video_tasks ORDER BY updated_at DESC LIMIT 1")
    suspend fun getLatestVideoTask(): VideoTaskEntity?
}

@Dao
interface AuthUserDao {
    @Query("SELECT * FROM auth_users LIMIT 1")
    suspend fun getAnyUser(): AuthUserEntity?
}
