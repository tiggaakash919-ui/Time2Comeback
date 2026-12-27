package com.time2comeback.app.domain.repository

import kotlinx.coroutines.flow.Flow

interface ApiKeyRepository {
    fun observeConfigured(): Flow<Boolean>
    suspend fun saveKey(key: String)
    suspend fun removeKey()
    suspend fun testConnection(key: String): GeminiConnectionResult
}

sealed interface GeminiConnectionResult {
    data object Success : GeminiConnectionResult
    data object InvalidKey : GeminiConnectionResult
    data object Offline : GeminiConnectionResult
    data class ServiceError(val statusCode: Int) : GeminiConnectionResult
}
