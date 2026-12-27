package com.time2comeback.app.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Locale
import java.util.UUID

@Entity(tableName = "student_profile")
data class StudentProfileEntity(
    @PrimaryKey val id: Long = SINGLETON_ID,
    val name: String,
    val school: String? = null,
    val grade: String,
    val board: String,
    val goalText: String? = null,
    val dailyGoalMinutes: Int = 0,
    val learningPreference: String = "",
    val uiLanguage: String = ENGLISH,
    val answerLanguage: String = ENGLISH,
    val examName: String? = null,
    val examDateEpochDay: Long? = null,
    val onboarded: Boolean = false,
    val startingLevel: String = UNASSESSED
) {
    companion object {
        const val SINGLETON_ID = 1L
        const val ENGLISH = "EN"
        const val HINDI = "HI"
        const val UNASSESSED = "UNASSESSED"
    }
}

@Entity(
    tableName = "subject_entity",
    indices = [Index(value = ["normalizedName"], unique = true)]
)
data class SubjectEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val normalizedName: String = name.trim().lowercase(Locale.ROOT),
    val workspaceMode: String = DEFAULT_WORKSPACE_MODE,
    val sortOrder: Int = 0,
    val accentToken: String = "primary"
) {
    companion object {
        const val DEFAULT_WORKSPACE_MODE = "DEFAULT"
    }
}

@Entity(
    tableName = "chapter_entity",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("subjectId")]
)
data class ChapterEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val subjectId: String,
    val title: String,
    val description: String? = null,
    val status: String = "NOT_STARTED",
    val masteryPct: Int? = null,
    val sortOrder: Int = 0,
    val createdAt: Long
)

@Entity(
    tableName = "syllabus_entry",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("subjectId"), Index("chapterId")]
)
data class SyllabusEntryEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val subjectId: String,
    val chapterId: String? = null,
    val rawText: String,
    val source: String = "TYPED",
    val createdAt: Long
)

@Entity(
    tableName = "workspace_entry",
    foreignKeys = [
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("chapterId")]
)
data class WorkspaceEntryEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val chapterId: String,
    val mode: String,
    val label: String,
    val detail: String? = null,
    val positionX: Float? = null,
    val positionY: Float? = null,
    val sortOrder: Int = 0
)

@Entity(
    tableName = "study_task",
    indices = [Index("scheduledEpochDay"), Index("subjectId"), Index("chapterId")]
)
data class StudyTaskEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val subjectId: String? = null,
    val chapterId: String? = null,
    val scheduledEpochDay: Long,
    val timeMinutes: Int? = null,
    val done: Boolean = false,
    val createdAt: Long,
    val completedAt: Long? = null
)

@Entity(
    tableName = "study_session",
    indices = [Index("startedAt"), Index("subjectId"), Index("chapterId")]
)
data class StudySessionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val subjectId: String? = null,
    val chapterId: String? = null,
    val startedAt: Long,
    val endedAt: Long,
    val durationMinutes: Int,
    val mode: String = "FOCUS"
)

@Entity(
    tableName = "revision_entry",
    indices = [Index("reviewEpochDay"), Index("chapterId")]
)
data class RevisionEntryEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val chapterId: String? = null,
    val title: String,
    val reviewEpochDay: Long,
    val stage: Int = 0,
    val completedAt: Long? = null
)

@Entity(tableName = "note_entity", indices = [Index("chapterId"), Index("type")])
data class NoteEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val subjectId: String? = null,
    val chapterId: String? = null,
    val title: String,
    val body: String,
    val type: String = "DETAILED",
    val bookmarked: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "flashcard_entity", indices = [Index("deckId")])
data class FlashcardEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val deckId: String,
    val subjectId: String? = null,
    val front: String,
    val back: String,
    val knownCount: Int = 0,
    val reviewCount: Int = 0
)

@Entity(tableName = "mind_map_entity")
data class MindMapEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val subjectId: String? = null,
    val nodeJson: String,
    val createdAt: Long
)

@Entity(tableName = "question_entity", indices = [Index("chapterId")])
data class QuestionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val subjectId: String? = null,
    val chapterId: String? = null,
    val prompt: String,
    val optionsJson: String? = null,
    val correctAnswer: String,
    val explanation: String? = null,
    val source: String,
    val createdAt: Long
)

@Entity(tableName = "quiz_attempt", indices = [Index("completedAt")])
data class QuizAttemptEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val targetType: String,
    val targetId: String? = null,
    val startedAt: Long,
    val completedAt: Long? = null,
    val score: Int = 0,
    val total: Int = 0,
    val durationSeconds: Int? = null
)

@Entity(tableName = "mistake_entity", indices = [Index("createdAt")])
data class MistakeEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val attemptId: String? = null,
    val questionId: String? = null,
    val questionText: String,
    val chosenAnswer: String,
    val correctAnswer: String,
    val reason: String? = null,
    val createdAt: Long
)

@Entity(tableName = "mock_result", indices = [Index("takenAt")])
data class MockResultEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val examName: String,
    val score: Int,
    val total: Int,
    val percentage: Int,
    val takenAt: Long,
    val topicBreakdownJson: String? = null
)

@Entity(tableName = "chat_message", indices = [Index("scope"), Index("chapterId")])
data class ChatMessageEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val scope: String,
    val subjectId: String? = null,
    val chapterId: String? = null,
    val role: String,
    val body: String,
    val createdAt: Long,
    val model: String? = null
)

@Entity(tableName = "saved_doubt")
data class SavedDoubtEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val subjectId: String? = null,
    val chapterId: String? = null,
    val question: String,
    val answer: String,
    val createdAt: Long
)

@Entity(tableName = "document_ref", indices = [Index("shelf")])
data class DocumentRefEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val shelf: String,
    val displayName: String,
    val uriString: String? = null,
    val mimeType: String? = null,
    val addedAt: Long,
    val note: String? = null
)

@Entity(tableName = "xp_event", indices = [Index("epochDay")])
data class XpEventEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val sourceType: String,
    val sourceId: String? = null,
    val amount: Int,
    val createdAt: Long,
    val epochDay: Long
)

@Entity(tableName = "badge_unlock")
data class BadgeUnlockEntity(
    @PrimaryKey val badgeId: String,
    val unlockedAt: Long
)
