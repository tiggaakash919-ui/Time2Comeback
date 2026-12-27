package com.time2comeback.app.domain.repository

import kotlinx.coroutines.flow.Flow

data class TutorTurn(
    val role: String,
    val text: String
)

sealed interface TutorAnswer {
    data class Success(val text: String) : TutorAnswer
    data object MissingApiKey : TutorAnswer
    data object Offline : TutorAnswer
    data object EmptyResponse : TutorAnswer
    data class ServiceError(val statusCode: Int) : TutorAnswer
}

interface TutorRepository {
    fun observeConversation(): Flow<List<TutorTurn>>
    suspend fun ask(history: List<TutorTurn>, language: String): TutorAnswer
}
