package com.school.museum.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.school.museum.data.local.dao.ArtworkDao
import com.school.museum.data.local.dao.AuthUserDao
import com.school.museum.data.local.dao.GeneratedGuideRecordDao
import com.school.museum.data.local.dao.KnowledgeChunkDao
import com.school.museum.data.local.dao.MuseumDao
import com.school.museum.data.local.dao.RecognitionHistoryDao
import com.school.museum.data.local.dao.VideoTaskDao
import com.school.museum.data.local.entity.ArtworkEntity
import com.school.museum.data.local.entity.AuthUserEntity
import com.school.museum.data.local.entity.GeneratedGuideRecordEntity
import com.school.museum.data.local.entity.KnowledgeChunkEntity
import com.school.museum.data.local.entity.MuseumEntity
import com.school.museum.data.local.entity.RecognitionHistoryEntity
import com.school.museum.data.local.entity.VideoTaskEntity

@Database(
    entities = [
        MuseumEntity::class,
        ArtworkEntity::class,
        KnowledgeChunkEntity::class,
        RecognitionHistoryEntity::class,
        GeneratedGuideRecordEntity::class,
        VideoTaskEntity::class,
        AuthUserEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun museumDao(): MuseumDao
    abstract fun artworkDao(): ArtworkDao
    abstract fun knowledgeChunkDao(): KnowledgeChunkDao
    abstract fun recognitionHistoryDao(): RecognitionHistoryDao
    abstract fun generatedGuideRecordDao(): GeneratedGuideRecordDao
    abstract fun videoTaskDao(): VideoTaskDao
    abstract fun authUserDao(): AuthUserDao

    companion object {
        const val DATABASE_NAME = "museum.db"
    }
}
