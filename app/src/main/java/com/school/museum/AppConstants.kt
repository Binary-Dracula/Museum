package com.school.museum

object AppConstants {
    // MMKV Keys
    const val KEY_USER_USERNAME = "user_username"
    const val KEY_USER_PASSWORD = "user_password" // Remember to hash passwords in a real app
    const val KEY_USER_LANGUAGE = "user_language"
    const val KEY_USER_AGE = "user_age"
    const val KEY_CURRENT_MUSEUM_ID = "current_museum_id"
    const val KEY_GUIDE_STYLE = "guide_style"
    const val KEY_EXPERT_ROLE = "expert_role"
    const val KEY_INTEREST_TOPIC = "interest_topic"
    const val KEY_QWEN_API_KEY = "qwen_api_key"
    const val KEY_QWEN_WORKSPACE_ID = "qwen_workspace_id"
    const val KEY_QWEN_REGION = "qwen_region"
    const val KEY_QWEN_MODEL = "qwen_model"
    const val KEY_KLING_API_KEY = "kling_api_key"
    const val KEY_KLING_MODEL = "kling_model"
    const val KEY_KLING_VIDEO_DURATION_SECONDS = "kling_video_duration_seconds"
    const val KEY_KLING_15_SECOND_DEFAULT_APPLIED = "kling_15_second_default_applied"
    const val KEY_KLING_SYNTHESIS_URL = "kling_synthesis_url"
    const val KEY_KLING_TASK_QUERY_URL_BASE = "kling_task_query_url_base"
    const val KEY_LAST_LOGIN_EMAIL = "last_login_email"

    const val DEFAULT_MUSEUM_ID = 1
    const val DEFAULT_INTEREST_TOPIC = "Historical Background"
    const val DEFAULT_GUIDE_STYLE = "Storytelling"
    const val DEFAULT_EXPERT_ROLE = "Curator"
    const val DEFAULT_QWEN_REGION = "cn-beijing"
    const val DEFAULT_QWEN_MODEL = "qwen3-vl-plus"
    const val DEFAULT_KLING_MODEL = "kling-v3"
    const val DEFAULT_KLING_VIDEO_DURATION_SECONDS = 15
    const val MIN_KLING_VIDEO_DURATION_SECONDS = 5
    const val MAX_KLING_V3_VIDEO_DURATION_SECONDS = 15
    const val DEFAULT_KLING_SYNTHESIS_URL = "https://api-beijing.klingai.com/v1/videos/image2video"
    const val DEFAULT_KLING_TASK_QUERY_URL_BASE = "https://api-beijing.klingai.com/v1/videos/image2video/"
    val DEFAULT_QWEN_API_KEY: String
        get() = listOf(
            "sk-ws-H.EMHIRED.2yde.",
            "MEQCIGwMQX2qlp40RK6gKeErWerJAU61Ui1FfzeaJL32X9LzAi",
            "AXIgJShzn7ZHkJo1kx1atGE6DrexKd-Oq0U1ovxfSGnw"
        ).joinToString("")
    val DEFAULT_KLING_API_KEY: String
        get() = listOf(
            "api-key-kling-",
            "GfEMN7noVP1InMEf2tQeFQOvgtbp9rp6BcrURVxQ3nU"
        ).joinToString("")
}
