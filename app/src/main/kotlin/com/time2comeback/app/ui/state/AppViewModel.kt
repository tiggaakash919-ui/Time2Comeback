package com.time2comeback.app.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.time2comeback.app.domain.model.AddSubjectResult
import com.time2comeback.app.domain.model.StudentProfile
import com.time2comeback.app.domain.model.StudySubject
import com.time2comeback.app.domain.repository.ApiKeyRepository
import com.time2comeback.app.domain.repository.AppPreferences
import com.time2comeback.app.domain.repository.AppPreferencesRepository
import com.time2comeback.app.domain.repository.GeminiConnectionResult
import com.time2comeback.app.domain.repository.ProfileDraftError
import com.time2comeback.app.domain.repository.ProfileRepository
import com.time2comeback.app.domain.repository.ThemeMode
import com.time2comeback.app.domain.repository.validateProfileDraft
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AppUiState(
    val isLoading: Boolean = true,
    val profile: StudentProfile? = null,
    val subjects: List<StudySubject> = emptyList(),
    val preferences: AppPreferences = AppPreferences(),
    val apiKeyConfigured: Boolean = false
)

sealed interface OnboardingError {
    data object NameRequired : OnboardingError
    data object GradeRequired : OnboardingError
    data object BoardRequired : OnboardingError
    data object SubjectRequired : OnboardingError
    data object DuplicateSubject : OnboardingError
    data object SaveFailed : OnboardingError
}

@HiltViewModel
class AppViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val preferencesRepository: AppPreferencesRepository,
    private val apiKeyRepository: ApiKeyRepository
) : ViewModel() {
    val state: StateFlow<AppUiState> = combine(
        profileRepository.observeProfile(),
        profileRepository.observeSubjects(),
        preferencesRepository.preferences,
        apiKeyRepository.observeConfigured()
    ) { profile, subjects, preferences, apiKeyConfigured ->
        AppUiState(
            isLoading = false,
            profile = profile,
            subjects = subjects,
            preferences = preferences,
            apiKeyConfigured = apiKeyConfigured
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppUiState())

    private val _onboardingError = MutableStateFlow<OnboardingError?>(null)
    val onboardingError = _onboardingError.asStateFlow()

    private val _apiKeyResult = MutableStateFlow<GeminiConnectionResult?>(null)
    val apiKeyResult = _apiKeyResult.asStateFlow()

    private val _apiKeySaveSucceeded = MutableStateFlow<Boolean?>(null)
    val apiKeySaveSucceeded = _apiKeySaveSucceeded.asStateFlow()

    private val _apiKeyBusy = MutableStateFlow(false)
    val apiKeyBusy = _apiKeyBusy.asStateFlow()

    fun saveOnboarding(
        name: String,
        school: String,
        grade: String,
        board: String,
        language: String,
        subjects: List<String>,
        onSaved: () -> Unit
    ) {
        _onboardingError.value = null
        when (validateProfileDraft(name, grade, board)) {
            ProfileDraftError.NAME_REQUIRED -> {
                _onboardingError.value = OnboardingError.NameRequired
                return
            }
            ProfileDraftError.GRADE_REQUIRED -> {
                _onboardingError.value = OnboardingError.GradeRequired
                return
            }
            ProfileDraftError.BOARD_REQUIRED -> {
                _onboardingError.value = OnboardingError.BoardRequired
                return
            }
            null -> Unit
        }

        val cleanSubjects = subjects.map(String::trim).filter(String::isNotEmpty)
        if (cleanSubjects.isEmpty()) {
            _onboardingError.value = OnboardingError.SubjectRequired
            return
        }
        if (cleanSubjects.map(String::lowercase).distinct().size != cleanSubjects.size) {
            _onboardingError.value = OnboardingError.DuplicateSubject
            return
        }

        viewModelScope.launch {
            runCatching {
                val cleanLanguage = if (language == HINDI) HINDI else ENGLISH
                val profile = StudentProfile(
                        name = name.trim(),
                        school = school.trim().ifBlank { null },
                        grade = grade.trim(),
                        board = board.trim(),
                        uiLanguage = cleanLanguage,
                        answerLanguage = cleanLanguage,
                        onboarded = true,
                        startingLevel = "UNASSESSED"
                    )
                val result = profileRepository.saveOnboarding(profile, cleanSubjects)
                if (result != AddSubjectResult.ADDED) {
                    _onboardingError.value = when (result) {
                        AddSubjectResult.DUPLICATE -> OnboardingError.DuplicateSubject
                        AddSubjectResult.EMPTY -> OnboardingError.SubjectRequired
                        AddSubjectResult.ADDED, AddSubjectResult.FAILED -> OnboardingError.SaveFailed
                    }
                    return@launch
                }
                preferencesRepository.setUiLanguage(cleanLanguage)
            }.onSuccess {
                onSaved()
            }.onFailure {
                _onboardingError.value = OnboardingError.SaveFailed
            }
        }
    }

    fun addSubject(name: String, onResult: (AddSubjectResult) -> Unit) {
        viewModelScope.launch {
            val result = runCatching { profileRepository.addSubject(name) }
                .getOrElse { AddSubjectResult.FAILED }
            onResult(result)
        }
    }

    fun removeSubject(id: String) {
        viewModelScope.launch { profileRepository.removeSubject(id) }
    }

    fun updateProfile(name: String, school: String, grade: String, board: String) {
        val current = state.value.profile ?: return
        if (validateProfileDraft(name, grade, board) != null) return
        viewModelScope.launch {
            profileRepository.saveProfile(
                current.copy(
                    name = name.trim(),
                    school = school.trim().ifBlank { null },
                    grade = grade.trim(),
                    board = board.trim()
                )
            )
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setReduceMotion(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setReduceMotion(enabled) }
    }

    fun setLanguage(language: String) {
        val value = if (language == HINDI) HINDI else ENGLISH
        viewModelScope.launch {
            preferencesRepository.setUiLanguage(value)
            state.value.profile?.let { profileRepository.saveProfile(it.copy(uiLanguage = value)) }
        }
    }

    fun saveApiKey(key: String) {
        viewModelScope.launch {
            _apiKeyResult.value = null
            _apiKeySaveSucceeded.value = null
            _apiKeyBusy.value = true
            runCatching { apiKeyRepository.saveKey(key) }
                .onSuccess { _apiKeySaveSucceeded.value = true }
                .onFailure { _apiKeySaveSucceeded.value = false }
            _apiKeyBusy.value = false
        }
    }

    fun testApiKey(key: String) {
        viewModelScope.launch {
            _apiKeyResult.value = null
            _apiKeyBusy.value = true
            _apiKeyResult.value = runCatching { apiKeyRepository.testConnection(key) }
                .getOrElse { GeminiConnectionResult.Offline }
            _apiKeyBusy.value = false
        }
    }

    fun removeApiKey() {
        viewModelScope.launch {
            _apiKeyResult.value = null
            runCatching { apiKeyRepository.removeKey() }
                .onFailure { _apiKeyResult.value = GeminiConnectionResult.ServiceError(0) }
        }
    }

    fun clearApiKeyResult() {
        _apiKeyResult.value = null
        _apiKeySaveSucceeded.value = null
    }

    private companion object {
        const val ENGLISH = "EN"
        const val HINDI = "HI"
    }
}
