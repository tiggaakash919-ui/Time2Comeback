package com.time2comeback.app.data.repository

import com.time2comeback.app.data.db.dao.StudyTaskDao
import com.time2comeback.app.data.db.entity.StudyTaskEntity
import com.time2comeback.app.domain.model.StudyTask
import com.time2comeback.app.domain.repository.StudyTaskRepository
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class RoomStudyTaskRepository @Inject constructor(
    private val taskDao: StudyTaskDao
) : StudyTaskRepository {
    override fun observeForDay(epochDay: Long): Flow<List<StudyTask>> =
        taskDao.observeByDay(epochDay).map { tasks -> tasks.map { task -> task.toDomain() } }

    override suspend fun add(title: String, epochDay: Long, durationMinutes: Int?) {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty())
        taskDao.upsert(
            StudyTaskEntity(
                title = cleanTitle,
                scheduledEpochDay = epochDay,
                timeMinutes = durationMinutes?.takeIf { it > 0 },
                createdAt = Instant.now().toEpochMilli()
            )
        )
    }

    override suspend fun toggleDone(id: String, done: Boolean) {
        val task = taskDao.get(id) ?: return
        taskDao.upsert(
            task.copy(
                done = done,
                completedAt = if (done) Instant.now().toEpochMilli() else null
            )
        )
    }

    override suspend fun remove(id: String) {
        val task = taskDao.get(id) ?: return
        taskDao.delete(task)
    }

    private fun StudyTaskEntity.toDomain() = StudyTask(
        id = id,
        title = title,
        scheduledEpochDay = scheduledEpochDay,
        durationMinutes = timeMinutes,
        done = done
    )
}
