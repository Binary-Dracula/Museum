package com.school.museum.core

import okhttp3.Interceptor
import okhttp3.Response

class ApiKeyInterceptor(
    private val apiKeyProvider: () -> String?
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val apiKey = apiKeyProvider()?.trim().orEmpty()
        val request = if (apiKey.isNotEmpty()) {
            chain.request().newBuilder()
                .header(HEADER_API_KEY, apiKey)
                .build()
        } else {
            chain.request()
        }
        return chain.proceed(request)
    }

    companion object {
        private const val HEADER_API_KEY = "X-Api-Key"
    }
}
