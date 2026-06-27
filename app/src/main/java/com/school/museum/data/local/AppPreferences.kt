package com.school.museum.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private const val PREFERENCES_FILE_NAME = "app_preferences.preferences_pb"

class AppPreferences(
    context: Context,
    appScope: CoroutineScope
) {
    private val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create(
        scope = appScope,
        produceFile = { context.preferencesDataStoreFile(PREFERENCES_FILE_NAME) }
    )

    private val snapshotState = dataStore.data
        .map { preferences ->
            AppPreferenceSnapshot(
                apiKey = preferences[Keys.apiKey],
                isLoggedIn = preferences[Keys.isLoggedIn] ?: false,
                currentUserId = preferences[Keys.currentUserId],
                currentMuseumId = preferences[Keys.currentMuseumId],
                defaultExplanationStyle = preferences[Keys.defaultExplanationStyle],
                defaultExpertRole = preferences[Keys.defaultExpertRole]
            )
        }
        .stateIn(
            scope = appScope,
            started = SharingStarted.Eagerly,
            initialValue = AppPreferenceSnapshot()
        )

    fun currentApiKey(): String? = snapshotState.value.apiKey?.takeIf { it.isNotBlank() }

    suspend fun readSnapshot(): AppPreferenceSnapshot {
        val snapshot = dataStore.data.first()
        return AppPreferenceSnapshot(
            apiKey = snapshot[Keys.apiKey],
            isLoggedIn = snapshot[Keys.isLoggedIn] ?: false,
            currentUserId = snapshot[Keys.currentUserId],
            currentMuseumId = snapshot[Keys.currentMuseumId],
            defaultExplanationStyle = snapshot[Keys.defaultExplanationStyle],
            defaultExpertRole = snapshot[Keys.defaultExpertRole]
        )
    }

    object Keys {
        val apiKey = stringPreferencesKey("api_key")
        val isLoggedIn = booleanPreferencesKey("is_logged_in")
        val currentUserId = longPreferencesKey("current_user_id")
        val currentMuseumId = longPreferencesKey("current_museum_id")
        val defaultExplanationStyle = stringPreferencesKey("default_explanation_style")
        val defaultExpertRole = stringPreferencesKey("default_expert_role")
    }
}

data class AppPreferenceSnapshot(
    val apiKey: String? = null,
    val isLoggedIn: Boolean = false,
    val currentUserId: Long? = null,
    val currentMuseumId: Long? = null,
    val defaultExplanationStyle: String? = null,
    val defaultExpertRole: String? = null
)
