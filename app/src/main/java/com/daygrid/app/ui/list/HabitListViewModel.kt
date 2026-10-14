package com.daygrid.app.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daygrid.app.core.TimeProvider
import com.daygrid.app.data.model.Habit
import com.daygrid.app.data.model.HabitType
import com.daygrid.app.data.repo.HabitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class HabitListViewModel @Inject constructor(
    private val repository: HabitRepository,
    private val timeProvider: TimeProvider,
) : ViewModel() {

    val habits: StateFlow<List<Habit>> = repository.observeActive()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val archived: StateFlow<List<Habit>> = repository.observeArchived()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val recentEntries: StateFlow<Map<Long, Map<Long, Double>>> = repository.observeRecentEntries(14)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val today: LocalDate = timeProvider.today()

    fun isMarkedToday(habit: Habit): Boolean =
        recentEntries.value[habit.id]?.containsKey(today.toEpochDay()) == true

    fun toggleToday(habit: Habit) {
        if (habit.type != HabitType.BOOLEAN) return
        viewModelScope.launch {
            val marked = isMarkedToday(habit)
            repository.setEntry(habit.id, today.toEpochDay(), if (marked) null else 1.0)
        }
    }

    fun setValue(habit: Habit, day: LocalDate, value: Double?) {
        viewModelScope.launch { repository.setEntry(habit.id, day.toEpochDay(), value) }
    }

    fun setArchived(habit: Habit, archived: Boolean) {
        viewModelScope.launch { repository.setArchived(habit.id, archived) }
    }

    fun delete(habit: Habit) {
        viewModelScope.launch { repository.delete(habit.id) }
    }
}
