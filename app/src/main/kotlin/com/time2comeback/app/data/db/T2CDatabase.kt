package com.time2comeback.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.time2comeback.app.data.db.dao.BadgeUnlockDao
import com.time2comeback.app.data.db.dao.ChapterDao
import com.time2comeback.app.data.db.dao.ChatMessageDao
import com.time2comeback.app.data.db.dao.DocumentRefDao
import com.time2comeback.app.data.db.dao.FlashcardDao
import com.time2comeback.app.data.db.dao.MindMapDao
import com.time2comeback.app.data.db.dao.MistakeDao
import com.time2comeback.app.data.db.dao.MockResultDao
import com.time2comeback.app.data.db.dao.NoteDao
import com.time2comeback.app.data.db.dao.QuestionDao
import com.time2comeback.app.data.db.dao.QuizAttemptDao
import com.time2comeback.app.data.db.dao.RevisionEntryDao
import com.time2comeback.app.data.db.dao.SavedDoubtDao
import com.time2comeback.app.data.db.dao.StudentProfileDao
import com.time2comeback.app.data.db.dao.StudySessionDao
import com.time2comeback.app.data.db.dao.StudyTaskDao
import com.time2comeback.app.data.db.dao.SubjectDao
import com.time2comeback.app.data.db.dao.SyllabusEntryDao
import com.time2comeback.app.data.db.dao.WorkspaceEntryDao
import com.time2comeback.app.data.db.dao.XpEventDao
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

@Database(
    entities = [
        StudentProfileEntity::class,
        SubjectEntity::class,
        ChapterEntity::class,
        SyllabusEntryEntity::class,
        WorkspaceEntryEntity::class,
        StudyTaskEntity::class,
        StudySessionEntity::class,
        RevisionEntryEntity::class,
        NoteEntity::class,
        FlashcardEntity::class,
        MindMapEntity::class,
        QuestionEntity::class,
        QuizAttemptEntity::class,
        MistakeEntity::class,
        MockResultEntity::class,
        ChatMessageEntity::class,
        SavedDoubtEntity::class,
        DocumentRefEntity::class,
        XpEventEntity::class,
        BadgeUnlockEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class T2CDatabase : RoomDatabase() {
    abstract fun studentProfileDao(): StudentProfileDao
    abstract fun subjectDao(): SubjectDao
    abstract fun chapterDao(): ChapterDao
    abstract fun syllabusEntryDao(): SyllabusEntryDao
    abstract fun workspaceEntryDao(): WorkspaceEntryDao
    abstract fun studyTaskDao(): StudyTaskDao
    abstract fun studySessionDao(): StudySessionDao
    abstract fun revisionEntryDao(): RevisionEntryDao
    abstract fun noteDao(): NoteDao
    abstract fun flashcardDao(): FlashcardDao
    abstract fun mindMapDao(): MindMapDao
    abstract fun questionDao(): QuestionDao
    abstract fun quizAttemptDao(): QuizAttemptDao
    abstract fun mistakeDao(): MistakeDao
    abstract fun mockResultDao(): MockResultDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun savedDoubtDao(): SavedDoubtDao
    abstract fun documentRefDao(): DocumentRefDao
    abstract fun xpEventDao(): XpEventDao
    abstract fun badgeUnlockDao(): BadgeUnlockDao
}
