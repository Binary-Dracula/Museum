package com.school.museum

import android.app.Application
import com.school.museum.core.AppContainer
import com.school.museum.core.DefaultAppContainer

class MuseumApplication : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = DefaultAppContainer(this)
    }
}
