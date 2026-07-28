package com.school.museum

import android.app.Application
import com.school.museum.data.local.MuseumDatabase
import com.tencent.mmkv.MMKV
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class App : Application(){

    lateinit var database: MuseumDatabase
        private set

    override fun onCreate() {
        super.onCreate()

        MMKV.initialize(this)
        initializeDefaultSettings()
        database = MuseumDatabase.getInstance(this)
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            database.ensureSeeded(this@App)
        }
    }

    private fun initializeDefaultSettings() {
        val settings = MMKV.defaultMMKV()
        settings.putDefault(AppConstants.KEY_CURRENT_MUSEUM_ID, AppConstants.DEFAULT_MUSEUM_ID)
        settings.putDefault(AppConstants.KEY_INTEREST_TOPIC, AppConstants.DEFAULT_INTEREST_TOPIC)
        settings.putDefault(AppConstants.KEY_GUIDE_STYLE, AppConstants.DEFAULT_GUIDE_STYLE)
        settings.putDefault(AppConstants.KEY_EXPERT_ROLE, AppConstants.DEFAULT_EXPERT_ROLE)
        settings.putDefault(AppConstants.KEY_QWEN_REGION, AppConstants.DEFAULT_QWEN_REGION)
        settings.putDefault(AppConstants.KEY_QWEN_MODEL, AppConstants.DEFAULT_QWEN_MODEL)
        settings.encode(AppConstants.KEY_QWEN_API_KEY, AppConstants.DEFAULT_QWEN_API_KEY)
        settings.encode(AppConstants.KEY_KLING_API_KEY, AppConstants.DEFAULT_KLING_API_KEY)
        settings.putDefault(AppConstants.KEY_KLING_MODEL, AppConstants.DEFAULT_KLING_MODEL)
        settings.putDefault(
            AppConstants.KEY_KLING_VIDEO_DURATION_SECONDS,
            AppConstants.DEFAULT_KLING_VIDEO_DURATION_SECONDS
        )
        if (!settings.decodeBool(AppConstants.KEY_KLING_15_SECOND_DEFAULT_APPLIED, false)) {
            if (settings.decodeInt(AppConstants.KEY_KLING_VIDEO_DURATION_SECONDS, 5) == 5) {
                settings.encode(
                    AppConstants.KEY_KLING_VIDEO_DURATION_SECONDS,
                    AppConstants.DEFAULT_KLING_VIDEO_DURATION_SECONDS
                )
            }
            settings.encode(AppConstants.KEY_KLING_15_SECOND_DEFAULT_APPLIED, true)
        }
        settings.putDefault(AppConstants.KEY_KLING_SYNTHESIS_URL, AppConstants.DEFAULT_KLING_SYNTHESIS_URL)
        settings.putDefault(AppConstants.KEY_KLING_TASK_QUERY_URL_BASE, AppConstants.DEFAULT_KLING_TASK_QUERY_URL_BASE)
        if (settings.decodeString(AppConstants.KEY_KLING_MODEL).orEmpty() != AppConstants.DEFAULT_KLING_MODEL) {
            settings.encode(AppConstants.KEY_KLING_MODEL, AppConstants.DEFAULT_KLING_MODEL)
        }
        val klingSubmitUrl = settings.decodeString(AppConstants.KEY_KLING_SYNTHESIS_URL).orEmpty()
        if (klingSubmitUrl.contains("dashscope.aliyuncs.com") ||
            klingSubmitUrl.contains("api-singapore.klingai.com") ||
            klingSubmitUrl.contains("api.klingai.com")) {
            settings.encode(AppConstants.KEY_KLING_SYNTHESIS_URL, AppConstants.DEFAULT_KLING_SYNTHESIS_URL)
            settings.encode(AppConstants.KEY_KLING_TASK_QUERY_URL_BASE, AppConstants.DEFAULT_KLING_TASK_QUERY_URL_BASE)
        }
    }

    private fun MMKV.putDefault(key: String, value: String) {
        if (!containsKey(key)) encode(key, value)
    }

    private fun MMKV.putDefault(key: String, value: Int) {
        if (!containsKey(key)) encode(key, value)
    }
}
