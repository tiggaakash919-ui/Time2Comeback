package com.time2comeback.app.data.repository

import com.time2comeback.app.data.preferences.GeminiApiKeyStore
import com.time2comeback.app.data.remote.GeminiModelsDataSource
import com.time2comeback.app.domain.repository.ApiKeyRepository
import com.time2comeback.app.domain.repository.GeminiConnectionResult
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiApiRepositoryImpl @Inject constructor(
    private val keyStore: GeminiApiKeyStore,
    private val modelsDataSource: GeminiModelsDataSource
) : ApiKeyRepository {
    override fun observeConfigured(): Flow<Boolean> = keyStore.isConfigured

    override suspend fun saveKey(key: String) {
        keyStore.save(key.trim())
    }

    override suspend fun removeKey() {
        keyStore.clear()
    }

    override suspend fun testConnection(key: String): GeminiConnectionResult =
        modelsDataSource.testConnection(key.trim())
}
