package com.time2comeback.app.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.time2comeback.app.data.db.T2CDatabase
import com.time2comeback.app.data.db.dao.StudentProfileDao
import com.time2comeback.app.data.db.dao.ChatMessageDao
import com.time2comeback.app.data.db.dao.StudyTaskDao
import com.time2comeback.app.data.db.dao.SubjectDao
import com.time2comeback.app.data.preferences.EncryptedGeminiApiKeyStore
import com.time2comeback.app.data.preferences.GeminiApiKeyStore
import com.time2comeback.app.data.preferences.PreferencesRepositoryImpl
import com.time2comeback.app.data.remote.GeminiModelsDataSource
import com.time2comeback.app.data.repository.GeminiApiRepositoryImpl
import com.time2comeback.app.data.repository.GeminiTutorRepository
import com.time2comeback.app.data.repository.RoomProfileRepository
import com.time2comeback.app.data.repository.RoomStudyTaskRepository
import com.time2comeback.app.domain.repository.ApiKeyRepository
import com.time2comeback.app.domain.repository.AppPreferencesRepository
import com.time2comeback.app.domain.repository.ProfileRepository
import com.time2comeback.app.domain.repository.StudyTaskRepository
import com.time2comeback.app.domain.repository.TutorRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryBindings {
    @Binds
    @Singleton
    abstract fun bindProfileRepository(implementation: RoomProfileRepository): ProfileRepository

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(
        implementation: PreferencesRepositoryImpl
    ): AppPreferencesRepository

    @Binds
    @Singleton
    abstract fun bindStudyTaskRepository(
        implementation: RoomStudyTaskRepository
    ): StudyTaskRepository

    @Binds
    @Singleton
    abstract fun bindTutorRepository(
        implementation: GeminiTutorRepository
    ): TutorRepository
}

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): T2CDatabase =
        Room.databaseBuilder(context, T2CDatabase::class.java, DATABASE_NAME).build()

    @Provides
    fun provideStudentProfileDao(database: T2CDatabase): StudentProfileDao =
        database.studentProfileDao()

    @Provides
    fun provideSubjectDao(database: T2CDatabase): SubjectDao = database.subjectDao()

    @Provides
    fun provideStudyTaskDao(database: T2CDatabase): StudyTaskDao = database.studyTaskDao()

    @Provides
    fun provideChatMessageDao(database: T2CDatabase): ChatMessageDao = database.chatMessageDao()

    @Provides
    @Singleton
    fun providePreferencesDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
            produceFile = { context.preferencesDataStoreFile(PREFERENCES_FILE) }
        )

    @Provides
    @Singleton
    fun provideApiKeyStore(dataStore: DataStore<Preferences>): GeminiApiKeyStore =
        EncryptedGeminiApiKeyStore(dataStore)

    @Provides
    @Singleton
    fun provideGeminiRepository(
        keyStore: GeminiApiKeyStore,
        dataSource: GeminiModelsDataSource
    ): ApiKeyRepository = GeminiApiRepositoryImpl(keyStore, dataSource)

    private const val DATABASE_NAME = "time2comeback.db"
    private const val PREFERENCES_FILE = "time2comeback.preferences_pb"
}
