package com.time2comeback.app.domain.model

data class StudyTask(
    val id: String,
    val title: String,
    val scheduledEpochDay: Long,
    val durationMinutes: Int?,
    val done: Boolean
)

enum class AddTaskResult {
    ADDED,
    EMPTY
}
