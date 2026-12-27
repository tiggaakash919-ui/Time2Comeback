package com.time2comeback.app.data.remote

import com.time2comeback.app.domain.repository.GeminiConnectionResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiModelsDataSource @Inject constructor() {
    suspend fun testConnection(apiKey: String): GeminiConnectionResult = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) return@withContext GeminiConnectionResult.InvalidKey

        val connection = try {
            (URL(MODELS_ENDPOINT).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MILLIS
                readTimeout = TIMEOUT_MILLIS
                setRequestProperty(API_KEY_HEADER, apiKey)
                setRequestProperty("Accept", "application/json")
            }
        } catch (_: IOException) {
            return@withContext GeminiConnectionResult.Offline
        }

        try {
            when (val status = connection.responseCode) {
                in 200..299 -> GeminiConnectionResult.Success
                401, 403 -> GeminiConnectionResult.InvalidKey
                else -> GeminiConnectionResult.ServiceError(status)
            }
        } catch (_: IOException) {
            GeminiConnectionResult.Offline
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val MODELS_ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models?pageSize=1"
        const val API_KEY_HEADER = "x-goog-api-key"
        const val TIMEOUT_MILLIS = 12_000
    }
}
