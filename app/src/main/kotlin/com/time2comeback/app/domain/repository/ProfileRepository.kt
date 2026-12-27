package com.time2comeback.app.domain.repository

import com.time2comeback.app.domain.model.AddSubjectResult
import com.time2comeback.app.domain.model.StudentProfile
import com.time2comeback.app.domain.model.StudySubject
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    fun observeProfile(): Flow<StudentProfile?>
    suspend fun getProfile(): StudentProfile?
    suspend fun saveProfile(profile: StudentProfile)
    suspend fun saveOnboarding(profile: StudentProfile, subjects: List<String>): AddSubjectResult
    fun observeSubjects(): Flow<List<StudySubject>>
    suspend fun addSubject(name: String): AddSubjectResult
    suspend fun removeSubject(id: String)
}

fun validateProfileDraft(name: String, grade: String, board: String): ProfileDraftError? = when {
    name.isBlank() -> ProfileDraftError.NAME_REQUIRED
    grade.isBlank() -> ProfileDraftError.GRADE_REQUIRED
    board.isBlank() -> ProfileDraftError.BOARD_REQUIRED
    else -> null
}

enum class ProfileDraftError {
    NAME_REQUIRED,
    GRADE_REQUIRED,
    BOARD_REQUIRED
}
