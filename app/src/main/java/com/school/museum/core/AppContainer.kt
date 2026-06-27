package com.school.museum.core

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.school.museum.MuseumApplication
import com.school.museum.data.local.AppDatabase
import com.school.museum.data.local.AppPreferences
import com.school.museum.data.remote.ArtworkRecognitionApi
import com.school.museum.data.remote.GuideGenerationApi
import com.school.museum.data.remote.VideoGenerationApi
import com.school.museum.data.repository.StartupRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import retrofit2.Retrofit

interface AppContainer {
    val appScope: CoroutineScope
    val preferences: AppPreferences
    val database: AppDatabase
    val retrofit: Retrofit
    val artworkRecognitionApi: ArtworkRecognitionApi
    val guideGenerationApi: GuideGenerationApi
    val videoGenerationApi: VideoGenerationApi
    val startupRepository: StartupRepository
}

class DefaultAppContainer(application: Application) : AppContainer {
    override val appScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override val preferences: AppPreferences = AppPreferences(
        context = application,
        appScope = appScope
    )

    override val database: AppDatabase = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        AppDatabase.DATABASE_NAME
    ).fallbackToDestructiveMigration().build()

    private val okHttpClient = NetworkModule.createOkHttpClient(preferences::currentApiKey)

    override val retrofit: Retrofit = NetworkModule.createRetrofit(okHttpClient)

    override val artworkRecognitionApi: ArtworkRecognitionApi =
        retrofit.create(ArtworkRecognitionApi::class.java)

    override val guideGenerationApi: GuideGenerationApi =
        retrofit.create(GuideGenerationApi::class.java)

    override val videoGenerationApi: VideoGenerationApi =
        retrofit.create(VideoGenerationApi::class.java)

    override val startupRepository: StartupRepository = StartupRepository(
        database = database,
        preferences = preferences
    )
}

val Context.appContainer: AppContainer
    get() = (applicationContext as MuseumApplication).appContainer
