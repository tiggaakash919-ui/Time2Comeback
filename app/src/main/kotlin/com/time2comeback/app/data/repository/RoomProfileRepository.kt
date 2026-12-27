package com.time2comeback.app.data.repository

import com.time2comeback.app.data.db.dao.StudentProfileDao
import com.time2comeback.app.data.db.dao.SubjectDao
import com.time2comeback.app.data.db.T2CDatabase
import com.time2comeback.app.data.db.entity.StudentProfileEntity
import com.time2comeback.app.data.db.entity.SubjectEntity
import com.time2comeback.app.domain.model.AddSubjectResult
import com.time2comeback.app.domain.model.StudentProfile
import com.time2comeback.app.domain.model.StudySubject
import com.time2comeback.app.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import androidx.room.withTransaction

@Singleton
class RoomProfileRepository @Inject constructor(
    private val profileDao: StudentProfileDao,
    private val subjectDao: SubjectDao,
    private val database: T2CDatabase
) : ProfileRepository {
    override fun observeProfile(): Flow<StudentProfile?> =
        profileDao.observe().map { entity -> entity?.toDomain() }

    override suspend fun getProfile(): StudentProfile? = profileDao.get()?.toDomain()

    override suspend fun saveProfile(profile: StudentProfile) {
        profileDao.upsert(profile.toEntity())
    }

    override suspend fun saveOnboarding(profile: StudentProfile, subjects: List<String>): AddSubjectResult {
        val cleanSubjects = subjects.map(String::trim).filter(String::isNotEmpty)
        if (cleanSubjects.isEmpty()) return AddSubjectResult.EMPTY
        val normalized = cleanSubjects.map { it.lowercase(Locale.ROOT) }
        if (normalized.distinct().size != normalized.size) return AddSubjectResult.DUPLICATE

        return try {
            database.withTransaction {
                val existingNames = subjectDao.getAll().map { it.normalizedName }.toSet()
                if (normalized.any(existingNames::contains)) return@withTransaction AddSubjectResult.DUPLICATE
                profileDao.upsert(profile.toEntity())
                cleanSubjects.forEachIndexed { index, name ->
                    subjectDao.upsert(
                        SubjectEntity(
                            name = name,
                            normalizedName = normalized[index],
                            sortOrder = index
                        )
                    )
                }
                AddSubjectResult.ADDED
            }
        } catch (_: Exception) {
            AddSubjectResult.FAILED
        }
    }

    override fun observeSubjects(): Flow<List<StudySubject>> =
        subjectDao.observeAll().map { subjects -> subjects.map { subject -> subject.toDomain() } }

    override suspend fun addSubject(name: String): AddSubjectResult {
        val normalizedName = name.trim().lowercase(Locale.ROOT)
        if (normalizedName.isEmpty()) return AddSubjectResult.EMPTY

        if (subjectDao.getAll().any { it.normalizedName == normalizedName }) {
            return AddSubjectResult.DUPLICATE
        }

        subjectDao.upsert(
            SubjectEntity(
                name = name.trim(),
                normalizedName = normalizedName,
                sortOrder = subjectDao.getAll().size
            )
        )
        return AddSubjectResult.ADDED
    }

    override suspend fun removeSubject(id: String) {
        val subject = subjectDao.get(id) ?: return
        subjectDao.delete(subject)
    }

    private fun StudentProfileEntity.toDomain() = StudentProfile(
        name = name,
        school = school,
        grade = grade,
        board = board,
        uiLanguage = uiLanguage,
        answerLanguage = answerLanguage,
        onboarded = onboarded,
        startingLevel = startingLevel
    )

    private fun StudentProfile.toEntity() = StudentProfileEntity(
        name = name,
        school = school,
        grade = grade,
        board = board,
        uiLanguage = uiLanguage,
        answerLanguage = answerLanguage,
        onboarded = onboarded,
        startingLevel = startingLevel
    )

    private fun SubjectEntity.toDomain() = StudySubject(id = id, name = name)
}
