package com.time2comeback.app.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.time2comeback.app.domain.model.StudyTask
import com.time2comeback.app.domain.repository.StudyTaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class PlannerViewModel @Inject constructor(
    private val repository: StudyTaskRepository
) : ViewModel() {
    private val today = LocalDate.now().toEpochDay()
    val tasks: StateFlow<List<StudyTask>> = repository.observeForDay(today)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addTask(title: String, durationMinutes: Int?) {
        if (title.isBlank()) return
        viewModelScope.launch { repository.add(title, today, durationMinutes) }
    }

    fun toggle(id: String, done: Boolean) {
        viewModelScope.launch { repository.toggleDone(id, done) }
    }

    fun remove(id: String) {
        viewModelScope.launch { repository.remove(id) }
    }
}
