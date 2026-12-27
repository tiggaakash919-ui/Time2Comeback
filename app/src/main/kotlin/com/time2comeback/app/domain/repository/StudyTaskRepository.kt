package com.time2comeback.app.domain.repository

import com.time2comeback.app.domain.model.StudyTask
import kotlinx.coroutines.flow.Flow

interface StudyTaskRepository {
    fun observeForDay(epochDay: Long): Flow<List<StudyTask>>
    suspend fun add(title: String, epochDay: Long, durationMinutes: Int?)
    suspend fun toggleDone(id: String, done: Boolean)
    suspend fun remove(id: String)
}
