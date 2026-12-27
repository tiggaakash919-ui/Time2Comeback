package com.time2comeback.app.data.repository

import com.time2comeback.app.data.db.dao.ChatMessageDao
import com.time2comeback.app.data.db.entity.ChatMessageEntity
import com.time2comeback.app.data.preferences.GeminiApiKeyStore
import com.time2comeback.app.data.remote.GeminiTutorDataSource
import com.time2comeback.app.domain.repository.TutorAnswer
import com.time2comeback.app.domain.repository.TutorRepository
import com.time2comeback.app.domain.repository.TutorTurn
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class GeminiTutorRepository @Inject constructor(
    private val messageDao: ChatMessageDao,
    private val keyStore: GeminiApiKeyStore,
    private val dataSource: GeminiTutorDataSource
) : TutorRepository {
    override fun observeConversation(): Flow<List<TutorTurn>> =
        messageDao.observeByScope(CHAT_SCOPE).map { messages ->
            messages.map { TutorTurn(role = it.role, text = it.body) }
        }

    override suspend fun ask(history: List<TutorTurn>, language: String): TutorAnswer {
        val key = keyStore.read() ?: return TutorAnswer.MissingApiKey
        val userTurn = history.lastOrNull { it.role == USER_ROLE } ?: return TutorAnswer.EmptyResponse
        val now = Instant.now().toEpochMilli()
        messageDao.upsert(
            ChatMessageEntity(scope = CHAT_SCOPE, role = USER_ROLE, body = userTurn.text, createdAt = now)
        )
        val result = dataSource.answer(key, history, language)
        if (result is TutorAnswer.Success) {
            messageDao.upsert(
                ChatMessageEntity(
                    scope = CHAT_SCOPE,
                    role = MODEL_ROLE,
                    body = result.text,
                    createdAt = Instant.now().toEpochMilli(),
                    model = MODEL
                )
            )
        }
        return result
    }

    private companion object {
        const val CHAT_SCOPE = "main_tutor"
        const val USER_ROLE = "user"
        const val MODEL_ROLE = "model"
        const val MODEL = "gemini-4-hydrogen"
    }
}
