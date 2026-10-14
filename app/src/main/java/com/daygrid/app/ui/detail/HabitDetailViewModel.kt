package com.daygrid.app.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daygrid.app.core.TimeProvider
import com.daygrid.app.data.model.Habit
import com.daygrid.app.data.repo.HabitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class HabitDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: HabitRepository,
    private val timeProvider: TimeProvider,
) : ViewModel() {

    val habitId: Long = checkNotNull(savedStateHandle["habitId"])

    val habit: StateFlow<Habit?> = repository.observeHabit(habitId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val entries: StateFlow<Map<Long, Double>> = repository.observeEntries(habitId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    private val _notFound = MutableStateFlow(false)
    val notFound: StateFlow<Boolean> = _notFound

    val today: LocalDate = timeProvider.today()

    init {
        viewModelScope.launch {
            _notFound.value = repository.habit(habitId) == null
        }
    }

    fun setEntry(day: LocalDate, value: Double?) {
        viewModelScope.launch { repository.setEntry(habitId, day.toEpochDay(), value) }
    }
}
