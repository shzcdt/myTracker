package com.daygrid.app.ui.edit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daygrid.app.core.formatDouble
import com.daygrid.app.data.model.HabitType
import com.daygrid.app.data.repo.HabitRepository
import com.daygrid.app.domain.Palettes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HabitEditState(
    val id: Long = 0,
    val name: String = "",
    val type: HabitType = HabitType.BOOLEAN,
    val paletteId: String = Palettes.DEFAULT.id,
    val goal: String = "",
    val iconId: String = com.daygrid.app.data.model.Habit.DEFAULT_ICON_ID,
    val quickStep: Double? = null,
    val loaded: Boolean = false,
    val nameError: Boolean = false,
    val goalError: Boolean = false,
)

@HiltViewModel
class HabitEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: HabitRepository,
) : ViewModel() {

    private val editId: Long = savedStateHandle["habitId"] ?: 0L

    var state by mutableStateOf(HabitEditState(loaded = editId == 0L))
        private set

    val isEdit: Boolean get() = editId != 0L

    init {
        if (editId != 0L) {
            viewModelScope.launch {
                val habit = repository.habit(editId)
                state = if (habit == null) {
                    state.copy(loaded = true)
                } else {
                    HabitEditState(
                        id = habit.id,
                        name = habit.name,
                        type = habit.type,
                        paletteId = habit.colorSchemeId,
                        goal = habit.dailyGoal?.let { formatDouble(it) } ?: "",
                        iconId = habit.iconId,
                        quickStep = habit.quickStep,
                        loaded = true,
                    )
                }
            }
        }
    }

    fun onName(value: String) {
        state = state.copy(name = value, nameError = false)
    }

    fun onType(value: HabitType) {
        state = state.copy(type = value, goalError = false)
    }

    fun onPalette(value: String) {
        state = state.copy(paletteId = value)
    }

    fun onIcon(value: String) {
        state = state.copy(iconId = value)
    }

    fun onGoal(value: String) {
        state = state.copy(goal = value, goalError = false)
    }

    fun save(onDone: () -> Unit) {
        viewModelScope.launch {
            val goal = if (state.type == HabitType.QUANTITATIVE) {
                state.goal.replace(',', '.').toDoubleOrNull()
            } else {
                null
            }
            val nameError = state.name.isBlank()
            val goalError = state.type == HabitType.QUANTITATIVE && (goal == null || goal <= 0.0)
            if (nameError || goalError) {
                state = state.copy(nameError = nameError, goalError = goalError)
                return@launch
            }
            repository.save(
                id = state.id,
                name = state.name,
                type = state.type,
                colorSchemeId = state.paletteId,
                dailyGoal = goal,
                iconId = state.iconId,
                quickStep = state.quickStep,
            )
            onDone()
        }
    }

    fun archive(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.setArchived(editId, true)
            onDone()
        }
    }

    fun delete(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.delete(editId)
            onDone()
        }
    }
}
