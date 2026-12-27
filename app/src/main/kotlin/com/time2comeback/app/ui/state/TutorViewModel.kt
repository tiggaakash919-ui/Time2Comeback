package com.time2comeback.app.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.time2comeback.app.domain.repository.TutorAnswer
import com.time2comeback.app.domain.repository.TutorRepository
import com.time2comeback.app.domain.repository.TutorTurn
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TutorUiState(
    val turns: List<TutorTurn> = emptyList(),
    val isSending: Boolean = false,
    val lastAnswer: TutorAnswer? = null
)

@HiltViewModel
class TutorViewModel @Inject constructor(
    private val repository: TutorRepository
) : ViewModel() {
    private val sending = MutableStateFlow(false)
    private val lastAnswer = MutableStateFlow<TutorAnswer?>(null)

    val state: StateFlow<TutorUiState> = combine(
        repository.observeConversation(),
        sending,
        lastAnswer
    ) { turns, isSending, result ->
        TutorUiState(turns = turns, isSending = isSending, lastAnswer = result)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TutorUiState())

    fun send(message: String, language: String) {
        val cleanMessage = message.trim()
        if (cleanMessage.isEmpty() || sending.value) return
        lastAnswer.value = null
        sending.value = true
        viewModelScope.launch {
            val currentTurns = state.value.turns + TutorTurn(role = "user", text = cleanMessage)
            lastAnswer.value = runCatching { repository.ask(currentTurns, language) }
                .getOrElse { TutorAnswer.Offline }
            sending.value = false
        }
    }

    fun clearResult() {
        lastAnswer.value = null
    }
}
