package com.time2comeback.app.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.time2comeback.app.domain.repository.AppPreferences
import com.time2comeback.app.domain.repository.AppPreferencesRepository
import com.time2comeback.app.domain.repository.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : AppPreferencesRepository {
    override val preferences: Flow<AppPreferences> = dataStore.data.map { stored ->
        AppPreferences(
            themeMode = stored[THEME_MODE]?.let { value ->
                ThemeMode.entries.firstOrNull { it.name == value }
            } ?: ThemeMode.SYSTEM,
            reduceMotion = stored[REDUCE_MOTION] ?: false,
            uiLanguage = stored[UI_LANGUAGE] ?: ENGLISH
        )
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[THEME_MODE] = mode.name }
    }

    override suspend fun setReduceMotion(enabled: Boolean) {
        dataStore.edit { it[REDUCE_MOTION] = enabled }
    }

    override suspend fun setUiLanguage(language: String) {
        dataStore.edit { it[UI_LANGUAGE] = if (language == HINDI) HINDI else ENGLISH }
    }

    private companion object {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val UI_LANGUAGE = stringPreferencesKey("ui_language")
        const val ENGLISH = "EN"
        const val HINDI = "HI"
    }
}
