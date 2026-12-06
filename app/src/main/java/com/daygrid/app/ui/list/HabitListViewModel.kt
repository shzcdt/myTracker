package com.daygrid.app.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daygrid.app.core.TimeProvider
import com.daygrid.app.core.millisUntilTomorrow
import com.daygrid.app.data.model.Habit
import com.daygrid.app.data.model.HabitType
import com.daygrid.app.data.repo.HabitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HabitListViewModel @Inject constructor(
    private val repository: HabitRepository,
    private val timeProvider: TimeProvider,
) : ViewModel() {

    val habits: StateFlow<List<Habit>> = repository.observeActive()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val archived: StateFlow<List<Habit>> = repository.observeArchived()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Local date, refreshed at midnight and on ON_RESUME (see [refreshToday]). */
    private val _today = MutableStateFlow(timeProvider.today())
    val today: StateFlow<LocalDate> = _today

    // Re-subscribes when the day rolls over so the 14-day window follows the date.
    val recentEntries: StateFlow<Map<Long, Map<Long, Double>>> = today
        .flatMapLatest { repository.observeRecentEntries(14) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    init {
        viewModelScope.launch {
            while (true) {
                delay(millisUntilTomorrow(timeProvider.today()))
                _today.value = timeProvider.today()
            }
        }
    }

    /** Called by the screen when the app returns to the foreground (also covers timezone changes). */
    fun refreshToday() {
        _today.value = timeProvider.today()
    }

    fun isMarkedToday(habit: Habit): Boolean =
        recentEntries.value[habit.id]?.containsKey(today.value.toEpochDay()) == true

    fun toggleToday(habit: Habit) {
        if (habit.type != HabitType.BOOLEAN) return
        viewModelScope.launch {
            val marked = isMarkedToday(habit)
            repository.setEntry(habit.id, today.value.toEpochDay(), if (marked) null else 1.0)
        }
    }

    fun setValue(habit: Habit, day: LocalDate, value: Double?) {
        viewModelScope.launch { repository.setEntry(habit.id, day.toEpochDay(), value) }
    }

    /** Quick-add control: adds [Habit.effectiveQuickStep] to today's value. */
    fun quickAdd(habit: Habit) {
        if (habit.type != HabitType.QUANTITATIVE) return
        val current = recentEntries.value[habit.id]?.get(today.value.toEpochDay()) ?: 0.0
        setValue(habit, today.value, current + habit.effectiveQuickStep())
    }

    fun setArchived(habit: Habit, archived: Boolean) {
        viewModelScope.launch { repository.setArchived(habit.id, archived) }
    }

    fun delete(habit: Habit) {
        viewModelScope.launch { repository.delete(habit.id) }
    }
}
