package com.school.museum.data.repository

import com.school.museum.data.local.AppDatabase
import com.school.museum.data.local.AppPreferenceSnapshot
import com.school.museum.data.local.AppPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StartupRepository(
    private val database: AppDatabase,
    private val preferences: AppPreferences
) {
    suspend fun warmUp(): StartupSnapshot {
        return withContext(Dispatchers.IO) {
            database.openHelper.writableDatabase
            val snapshot = preferences.readSnapshot()
            StartupSnapshot(
                preferences = snapshot
            )
        }
    }
}

data class StartupSnapshot(
    val preferences: AppPreferenceSnapshot
)
