package com.time2comeback.app.domain.model

data class StudentProfile(
    val name: String,
    val school: String?,
    val grade: String,
    val board: String,
    val uiLanguage: String,
    val answerLanguage: String,
    val onboarded: Boolean,
    val startingLevel: String
)

data class StudySubject(
    val id: String,
    val name: String
)

enum class AddSubjectResult {
    ADDED,
    EMPTY,
    DUPLICATE,
    FAILED
}
