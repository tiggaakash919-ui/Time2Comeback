package com.time2comeback.app.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.time2comeback.app.data.db.entity.BadgeUnlockEntity
import com.time2comeback.app.data.db.entity.ChapterEntity
import com.time2comeback.app.data.db.entity.ChatMessageEntity
import com.time2comeback.app.data.db.entity.DocumentRefEntity
import com.time2comeback.app.data.db.entity.FlashcardEntity
import com.time2comeback.app.data.db.entity.MindMapEntity
import com.time2comeback.app.data.db.entity.MistakeEntity
import com.time2comeback.app.data.db.entity.MockResultEntity
import com.time2comeback.app.data.db.entity.NoteEntity
import com.time2comeback.app.data.db.entity.QuestionEntity
import com.time2comeback.app.data.db.entity.QuizAttemptEntity
import com.time2comeback.app.data.db.entity.RevisionEntryEntity
import com.time2comeback.app.data.db.entity.SavedDoubtEntity
import com.time2comeback.app.data.db.entity.StudentProfileEntity
import com.time2comeback.app.data.db.entity.StudySessionEntity
import com.time2comeback.app.data.db.entity.StudyTaskEntity
import com.time2comeback.app.data.db.entity.SubjectEntity
import com.time2comeback.app.data.db.entity.SyllabusEntryEntity
import com.time2comeback.app.data.db.entity.WorkspaceEntryEntity
import com.time2comeback.app.data.db.entity.XpEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentProfileDao {
    @Query("SELECT * FROM student_profile WHERE id = :id LIMIT 1")
    fun observe(id: Long = StudentProfileEntity.SINGLETON_ID): Flow<StudentProfileEntity?>

    @Query("SELECT * FROM student_profile WHERE id = :id LIMIT 1")
    suspend fun get(id: Long = StudentProfileEntity.SINGLETON_ID): StudentProfileEntity?

    @Upsert suspend fun upsert(profile: StudentProfileEntity)
    @Delete suspend fun delete(profile: StudentProfileEntity)
}

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subject_entity ORDER BY sortOrder, name COLLATE NOCASE")
    fun observeAll(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subject_entity ORDER BY sortOrder, name COLLATE NOCASE")
    suspend fun getAll(): List<SubjectEntity>

    @Query("SELECT * FROM subject_entity WHERE id = :id LIMIT 1")
    suspend fun get(id: String): SubjectEntity?

    @Upsert suspend fun upsert(subject: SubjectEntity)
    @Delete suspend fun delete(subject: SubjectEntity)
}

@Dao
interface ChapterDao {
    @Query("SELECT * FROM chapter_entity WHERE subjectId = :subjectId ORDER BY sortOrder, title COLLATE NOCASE")
    fun observeBySubject(subjectId: String): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapter_entity WHERE id = :id LIMIT 1")
    suspend fun get(id: String): ChapterEntity?

    @Upsert suspend fun upsert(chapter: ChapterEntity)
    @Delete suspend fun delete(chapter: ChapterEntity)
}

@Dao
interface SyllabusEntryDao {
    @Query("SELECT * FROM syllabus_entry WHERE subjectId = :subjectId ORDER BY createdAt DESC")
    fun observeBySubject(subjectId: String): Flow<List<SyllabusEntryEntity>>

    @Query("SELECT * FROM syllabus_entry WHERE id = :id LIMIT 1")
    suspend fun get(id: String): SyllabusEntryEntity?

    @Upsert suspend fun upsert(entry: SyllabusEntryEntity)
    @Delete suspend fun delete(entry: SyllabusEntryEntity)
}

@Dao
interface WorkspaceEntryDao {
    @Query("SELECT * FROM workspace_entry WHERE chapterId = :chapterId ORDER BY sortOrder")
    fun observeByChapter(chapterId: String): Flow<List<WorkspaceEntryEntity>>

    @Query("SELECT * FROM workspace_entry WHERE id = :id LIMIT 1")
    suspend fun get(id: String): WorkspaceEntryEntity?

    @Upsert suspend fun upsert(entry: WorkspaceEntryEntity)
    @Delete suspend fun delete(entry: WorkspaceEntryEntity)
}

@Dao
interface StudyTaskDao {
    @Query("SELECT * FROM study_task WHERE scheduledEpochDay = :day ORDER BY createdAt")
    fun observeByDay(day: Long): Flow<List<StudyTaskEntity>>

    @Query("SELECT * FROM study_task WHERE id = :id LIMIT 1")
    suspend fun get(id: String): StudyTaskEntity?

    @Upsert suspend fun upsert(task: StudyTaskEntity)
    @Delete suspend fun delete(task: StudyTaskEntity)
}

@Dao
interface StudySessionDao {
    @Query("SELECT * FROM study_session ORDER BY startedAt DESC")
    fun observeAll(): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_session WHERE id = :id LIMIT 1")
    suspend fun get(id: String): StudySessionEntity?

    @Upsert suspend fun upsert(session: StudySessionEntity)
    @Delete suspend fun delete(session: StudySessionEntity)
}

@Dao
interface RevisionEntryDao {
    @Query("SELECT * FROM revision_entry ORDER BY reviewEpochDay, title COLLATE NOCASE")
    fun observeAll(): Flow<List<RevisionEntryEntity>>

    @Query("SELECT * FROM revision_entry WHERE id = :id LIMIT 1")
    suspend fun get(id: String): RevisionEntryEntity?

    @Upsert suspend fun upsert(entry: RevisionEntryEntity)
    @Delete suspend fun delete(entry: RevisionEntryEntity)
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM note_entity ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM note_entity WHERE id = :id LIMIT 1")
    suspend fun get(id: String): NoteEntity?

    @Upsert suspend fun upsert(note: NoteEntity)
    @Delete suspend fun delete(note: NoteEntity)
}

@Dao
interface FlashcardDao {
    @Query("SELECT * FROM flashcard_entity WHERE deckId = :deckId")
    fun observeByDeck(deckId: String): Flow<List<FlashcardEntity>>

    @Query("SELECT * FROM flashcard_entity WHERE id = :id LIMIT 1")
    suspend fun get(id: String): FlashcardEntity?

    @Upsert suspend fun upsert(card: FlashcardEntity)
    @Delete suspend fun delete(card: FlashcardEntity)
}

@Dao
interface MindMapDao {
    @Query("SELECT * FROM mind_map_entity ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<MindMapEntity>>

    @Query("SELECT * FROM mind_map_entity WHERE id = :id LIMIT 1")
    suspend fun get(id: String): MindMapEntity?

    @Upsert suspend fun upsert(map: MindMapEntity)
    @Delete suspend fun delete(map: MindMapEntity)
}

@Dao
interface QuestionDao {
    @Query("SELECT * FROM question_entity WHERE chapterId = :chapterId ORDER BY createdAt DESC")
    fun observeByChapter(chapterId: String): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM question_entity WHERE id = :id LIMIT 1")
    suspend fun get(id: String): QuestionEntity?

    @Upsert suspend fun upsert(question: QuestionEntity)
    @Delete suspend fun delete(question: QuestionEntity)
}

@Dao
interface QuizAttemptDao {
    @Query("SELECT * FROM quiz_attempt ORDER BY startedAt DESC")
    fun observeAll(): Flow<List<QuizAttemptEntity>>

    @Query("SELECT * FROM quiz_attempt WHERE id = :id LIMIT 1")
    suspend fun get(id: String): QuizAttemptEntity?

    @Upsert suspend fun upsert(attempt: QuizAttemptEntity)
    @Delete suspend fun delete(attempt: QuizAttemptEntity)
}

@Dao
interface MistakeDao {
    @Query("SELECT * FROM mistake_entity ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<MistakeEntity>>

    @Query("SELECT * FROM mistake_entity WHERE id = :id LIMIT 1")
    suspend fun get(id: String): MistakeEntity?

    @Upsert suspend fun upsert(mistake: MistakeEntity)
    @Delete suspend fun delete(mistake: MistakeEntity)
}

@Dao
interface MockResultDao {
    @Query("SELECT * FROM mock_result ORDER BY takenAt DESC")
    fun observeAll(): Flow<List<MockResultEntity>>

    @Query("SELECT * FROM mock_result WHERE id = :id LIMIT 1")
    suspend fun get(id: String): MockResultEntity?

    @Upsert suspend fun upsert(result: MockResultEntity)
    @Delete suspend fun delete(result: MockResultEntity)
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_message WHERE scope = :scope ORDER BY createdAt")
    fun observeByScope(scope: String): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_message WHERE id = :id LIMIT 1")
    suspend fun get(id: String): ChatMessageEntity?

    @Query("DELETE FROM chat_message WHERE scope = :scope")
    suspend fun clearScope(scope: String)

    @Upsert suspend fun upsert(message: ChatMessageEntity)
    @Delete suspend fun delete(message: ChatMessageEntity)
}

@Dao
interface SavedDoubtDao {
    @Query("SELECT * FROM saved_doubt ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SavedDoubtEntity>>

    @Query("SELECT * FROM saved_doubt WHERE id = :id LIMIT 1")
    suspend fun get(id: String): SavedDoubtEntity?

    @Upsert suspend fun upsert(doubt: SavedDoubtEntity)
    @Delete suspend fun delete(doubt: SavedDoubtEntity)
}

@Dao
interface DocumentRefDao {
    @Query("SELECT * FROM document_ref ORDER BY addedAt DESC")
    fun observeAll(): Flow<List<DocumentRefEntity>>

    @Query("SELECT * FROM document_ref WHERE id = :id LIMIT 1")
    suspend fun get(id: String): DocumentRefEntity?

    @Upsert suspend fun upsert(document: DocumentRefEntity)
    @Delete suspend fun delete(document: DocumentRefEntity)
}

@Dao
interface XpEventDao {
    @Query("SELECT * FROM xp_event ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<XpEventEntity>>

    @Query("SELECT * FROM xp_event WHERE id = :id LIMIT 1")
    suspend fun get(id: String): XpEventEntity?

    @Upsert suspend fun upsert(event: XpEventEntity)
    @Delete suspend fun delete(event: XpEventEntity)
}

@Dao
interface BadgeUnlockDao {
    @Query("SELECT * FROM badge_unlock ORDER BY unlockedAt DESC")
    fun observeAll(): Flow<List<BadgeUnlockEntity>>

    @Query("SELECT * FROM badge_unlock WHERE badgeId = :id LIMIT 1")
    suspend fun get(id: String): BadgeUnlockEntity?

    @Upsert suspend fun upsert(badge: BadgeUnlockEntity)
    @Delete suspend fun delete(badge: BadgeUnlockEntity)
}
