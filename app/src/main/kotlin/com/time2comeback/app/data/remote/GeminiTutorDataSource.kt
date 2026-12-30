package com.time2comeback.app.data.remote

import com.time2comeback.app.domain.repository.TutorAnswer
import com.time2comeback.app.domain.repository.TutorTurn
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Small, bounded retry policy for transient Gemini availability/network failures.
 *
 * A text generation request is safe to retry here because this client does not perform
 * external side effects. Authentication and non-transient client errors are never retried.
 */
internal fun shouldRetryGeminiRequest(statusCode: Int): Boolean =
    statusCode == 408 || statusCode == 429 || statusCode == 500 ||
        statusCode == 502 || statusCode == 503 || statusCode == 504

internal fun geminiRetryDelayMillis(attempt: Int): Long =
    RETRY_BASE_DELAY_MILLIS * (1L shl attempt.coerceIn(0, MAX_RETRY_ATTEMPTS - 1))

@Singleton
class GeminiTutorDataSource @Inject constructor() {
    suspend fun answer(
        apiKey: String,
        history: List<TutorTurn>,
        language: String
    ): TutorAnswer = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) return@withContext TutorAnswer.MissingApiKey
        if (history.none { it.role == USER_ROLE && it.text.isNotBlank() }) {
            return@withContext TutorAnswer.EmptyResponse
        }

        var lastResult: TutorAnswer = TutorAnswer.Offline
        repeat(MAX_RETRY_ATTEMPTS) { attempt ->
            lastResult = requestOnce(apiKey, history, language)
            val retryable = lastResult == TutorAnswer.Offline ||
                (lastResult is TutorAnswer.ServiceError &&
                    shouldRetryGeminiRequest((lastResult as TutorAnswer.ServiceError).statusCode))
            if (!retryable || attempt == MAX_RETRY_ATTEMPTS - 1) {
                return@withContext lastResult
            }
            delay(geminiRetryDelayMillis(attempt))
        }
        lastResult
    }

    private fun requestOnce(
        apiKey: String,
        history: List<TutorTurn>,
        language: String
    ): TutorAnswer {
        val connection = try {
            (URL(GENERATE_ENDPOINT).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = CONNECT_TIMEOUT_MILLIS
                readTimeout = READ_TIMEOUT_MILLIS
                doOutput = true
                setRequestProperty(API_KEY_HEADER, apiKey)
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("Accept", "application/json")
            }
        } catch (_: IOException) {
            return TutorAnswer.Offline
        }

        try {
            connection.outputStream.bufferedWriter(Charsets.UTF_8).use { writer ->
                writer.write(requestBody(history, language).toString())
            }
            val status = connection.responseCode
            if (status !in 200..299) {
                return if (status == 401 || status == 403) {
                    TutorAnswer.MissingApiKey
                } else {
                    TutorAnswer.ServiceError(status)
                }
            }
            val responseText = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val answer = runCatching {
                val parts = JSONObject(responseText)
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                buildString {
                    for (index in 0 until parts.length()) {
                        val partText = parts.optJSONObject(index)?.optString("text").orEmpty()
                        if (partText.isNotBlank()) {
                            if (isNotEmpty()) append('\\n')
                            append(partText)
                        }
                    }
                }.trim()
            }.getOrNull()
            return if (answer.isNullOrBlank()) TutorAnswer.EmptyResponse else TutorAnswer.Success(answer)
        } catch (_: IOException) {
            return TutorAnswer.Offline
        } finally {
            connection.disconnect()
        }
    }

    private fun requestBody(history: List<TutorTurn>, language: String): JSONObject {
        val contents = JSONArray()
        history.takeLast(MAX_HISTORY_TURNS).forEach { turn ->
            if (turn.text.isNotBlank() && (turn.role == USER_ROLE || turn.role == MODEL_ROLE)) {
                contents.put(
                    JSONObject()
                        .put("role", turn.role)
                        .put("parts", JSONArray().put(JSONObject().put("text", turn.text)))
                )
            }
        }
        val responseLanguage = if (language == "HI") "Hindi or natural Hinglish" else "English"
        val instruction = "You are Time2Comeback, a patient study tutor for school students. " +
            "Explain concepts step by step, ask a short follow-up when the question is unclear, " +
            "and never invent syllabus facts. Reply in $responseLanguage. Keep exam answers in " +
            "English unless the student requests the subject's required language."
        return JSONObject()
            .put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", instruction))))
            .put("contents", contents)
            .put("generationConfig", JSONObject().put("maxOutputTokens", MAX_OUTPUT_TOKENS))
    }

    private companion object {
        const val GENERATE_ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-4-hydrogen:generateContent"
        const val API_KEY_HEADER = "x-goog-api-key"
        const val CONNECT_TIMEOUT_MILLIS = 15_000
        // Newer Gemini models can take longer to return their first token under load.
        const val READ_TIMEOUT_MILLIS = 60_000
        const val MAX_OUTPUT_TOKENS = 1_200
        const val MAX_HISTORY_TURNS = 20
        const val USER_ROLE = "user"
        const val MODEL_ROLE = "model"
    }
}

private const val MAX_RETRY_ATTEMPTS = 3
private const val RETRY_BASE_DELAY_MILLIS = 800L
