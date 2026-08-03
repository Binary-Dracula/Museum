package com.school.museum.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Database(
    entities = [
        MuseumEntity::class,
        ArtworkEntity::class,
        KnowledgeChunkEntity::class,
        RecognitionHistoryEntity::class,
        ChatMessageEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class MuseumDatabase : RoomDatabase() {
    private val seedMutex = Mutex()
    abstract fun museumDao(): MuseumDao
    abstract fun recognitionHistoryDao(): RecognitionHistoryDao
    abstract fun chatMessageDao(): ChatMessageDao

    suspend fun ensureSeeded(context: Context) = seedMutex.withLock {
        val dao = museumDao()
        val preferences = context.applicationContext.getSharedPreferences(SEED_PREFERENCES, Context.MODE_PRIVATE)
        val currentRevision = preferences.getInt(SEED_REVISION_KEY, 0)
        val needsRefresh = dao.getMuseumCount() == 0 ||
            dao.getArtworkCount() != MuseumSeedData.sampleArtworks.size ||
            dao.getKnowledgeChunkCount() != MuseumSeedData.knowledgeChunks.size ||
            currentRevision != MuseumSeedData.REVISION
        if (needsRefresh) {
            // Recognition history is stored in a separate table and remains intact during corpus updates.
            dao.clearKnowledgeChunks()
            dao.clearArtworks()
            dao.insertMuseums(MuseumSeedData.topMuseums)
            dao.insertArtworks(MuseumSeedData.sampleArtworks)
            dao.insertKnowledgeChunks(MuseumSeedData.knowledgeChunks)
            preferences.edit().putInt(SEED_REVISION_KEY, MuseumSeedData.REVISION).commit()
        }
    }

    companion object {
        private const val SEED_PREFERENCES = "museum_seed_state"
        private const val SEED_REVISION_KEY = "seed_revision"
        @Volatile
        private var INSTANCE: MuseumDatabase? = null

        fun getInstance(context: Context): MuseumDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MuseumDatabase::class.java,
                    "museum_guide.db"
                ).addMigrations(MIGRATION_2_3)
                    .addCallback(SeedCallback(context.applicationContext))
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `chat_messages` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `history_id` INTEGER NOT NULL,
                        `role` TEXT NOT NULL,
                        `type` TEXT NOT NULL,
                        `content` TEXT NOT NULL,
                        `media_uri` TEXT,
                        `created_at` INTEGER NOT NULL,
                        FOREIGN KEY(`history_id`) REFERENCES `recognition_history`(`id`)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_chat_messages_history_id` " +
                        "ON `chat_messages` (`history_id`)"
                )
            }
        }
    }
}

private class SeedCallback(
    private val context: Context
) : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        CoroutineScope(Dispatchers.IO).launch {
            val database = MuseumDatabase.getInstance(context)
            database.ensureSeeded(context)
        }
    }
}
