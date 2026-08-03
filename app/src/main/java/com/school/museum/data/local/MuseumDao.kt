package com.school.museum.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface MuseumDao {
    @Query("SELECT COUNT(*) FROM museums")
    suspend fun getMuseumCount(): Int

    @Query("SELECT COUNT(*) FROM knowledge_chunks")
    suspend fun getKnowledgeChunkCount(): Int

    @Query("SELECT COUNT(*) FROM artworks")
    suspend fun getArtworkCount(): Int

    @Query("DELETE FROM knowledge_chunks")
    suspend fun clearKnowledgeChunks()

    @Query("DELETE FROM artworks")
    suspend fun clearArtworks()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMuseums(museums: List<MuseumEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArtworks(artworks: List<ArtworkEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKnowledgeChunks(chunks: List<KnowledgeChunkEntity>)

    @Query("SELECT * FROM museums ORDER BY rank ASC")
    suspend fun getAllMuseums(): List<MuseumEntity>

    @Query("SELECT * FROM museums WHERE id = :museumId LIMIT 1")
    suspend fun getMuseumById(museumId: Int): MuseumEntity?

    @Query("SELECT * FROM artworks WHERE museum_id = :museumId ORDER BY name ASC")
    suspend fun getArtworksByMuseum(museumId: Int): List<ArtworkEntity>

    @Query("SELECT * FROM artworks ORDER BY museum_id, name ASC")
    suspend fun getAllArtworks(): List<ArtworkEntity>

    @Query("SELECT * FROM artworks WHERE tags LIKE '%' || :tag || '%' ORDER BY name ASC LIMIT :limit")
    suspend fun getArtworksByTag(tag: String, limit: Int): List<ArtworkEntity>

    @Query("SELECT * FROM knowledge_chunks WHERE museum_id = :museumId AND (artwork_name = :artworkName OR tags LIKE '%' || :artworkName || '%' OR content LIKE '%' || :artworkName || '%') LIMIT 5")
    suspend fun findKnowledgeChunks(museumId: Int, artworkName: String): List<KnowledgeChunkEntity>

    @Query("SELECT * FROM knowledge_chunks WHERE museum_id = :museumId ORDER BY id")
    suspend fun getKnowledgeChunksByMuseum(museumId: Int): List<KnowledgeChunkEntity>

    @Query("SELECT * FROM knowledge_chunks ORDER BY museum_id, id")
    suspend fun getAllKnowledgeChunks(): List<KnowledgeChunkEntity>
}

@Dao
interface RecognitionHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: RecognitionHistoryEntity): Long

    @Query("SELECT * FROM recognition_history ORDER BY created_at DESC")
    suspend fun getAll(): List<RecognitionHistoryEntity>

    @Query("SELECT * FROM recognition_history WHERE museum_id = :museumId ORDER BY created_at DESC LIMIT :limit")
    suspend fun getRecentByMuseum(museumId: Int, limit: Int): List<RecognitionHistoryEntity>

    @Query("SELECT * FROM recognition_history WHERE image_uri = :imageUri ORDER BY created_at DESC LIMIT 1")
    suspend fun getLatestByImageUri(imageUri: String): RecognitionHistoryEntity?

    @Query("SELECT * FROM recognition_history WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): RecognitionHistoryEntity?

    @Query("UPDATE recognition_history SET pipeline_status = :status, video_prompt = :videoPrompt, video_task_id = :taskId, video_url = :videoUrl, video_local_path = :localPath, error_message = :errorMessage WHERE id = :id")
    suspend fun updateVideoState(
        id: Long,
        status: String,
        videoPrompt: String?,
        taskId: String?,
        videoUrl: String?,
        localPath: String?,
        errorMessage: String?
    )
}

@Dao
interface ChatMessageDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: ChatMessageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(messages: List<ChatMessageEntity>)

    @Query("SELECT * FROM chat_messages WHERE history_id = :historyId ORDER BY created_at ASC, id ASC")
    suspend fun getByHistoryId(historyId: Long): List<ChatMessageEntity>

    @Query("SELECT COUNT(*) FROM chat_messages WHERE history_id = :historyId")
    suspend fun countByHistoryId(historyId: Long): Int

    @Query("SELECT COUNT(*) FROM chat_messages WHERE history_id = :historyId AND type = :type")
    suspend fun countByType(historyId: Long, type: String): Int

    @Query("DELETE FROM chat_messages WHERE history_id = :historyId AND type = :type")
    suspend fun deleteByType(historyId: Long, type: String)
}
