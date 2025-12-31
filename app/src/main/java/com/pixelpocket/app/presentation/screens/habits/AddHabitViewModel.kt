package com.pixelpocket.app.presentation.screens.habits

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelpocket.app.core.util.Constants
import com.pixelpocket.app.domain.model.Difficulty
import com.pixelpocket.app.domain.model.Habit
import com.pixelpocket.app.domain.model.HabitFrequency
import com.pixelpocket.app.domain.repository.HabitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddHabitState(
    val name: String = "",
    val description: String = "",
    val selectedIcon: String = "\uD83D\uDCAA",
    val selectedColor: Int = 0,
    val frequency: HabitFrequency = HabitFrequency.DAILY,
    val customDays: Set<Int> = emptySet(),
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isEditMode: Boolean = false,
    val editHabitId: Long? = null,
    val saveSuccess: Boolean = false,
    val nameError: String? = null,
    val customDaysError: String? = null,
    val error: String? = null
) {
    val xpReward: Int get() = Constants.DifficultyRewards.XP[difficulty.name] ?: 10
    val coinReward: Int get() = Constants.DifficultyRewards.COINS[difficulty.name] ?: 5
}

sealed class AddHabitEvent {
    data class SetName(val name: String) : AddHabitEvent()
    data class SetDescription(val description: String) : AddHabitEvent()
    data class SetIcon(val icon: String) : AddHabitEvent()
    data class SetColor(val colorIndex: Int) : AddHabitEvent()
    data class SetFrequency(val frequency: HabitFrequency) : AddHabitEvent()
    data class ToggleDay(val dayOfWeek: Int) : AddHabitEvent()
    data class SetDifficulty(val difficulty: Difficulty) : AddHabitEvent()
    data object SaveHabit : AddHabitEvent()
    data object ClearError : AddHabitEvent()
    data object ResetSaveSuccess : AddHabitEvent()
}

@HiltViewModel
class AddHabitViewModel @Inject constructor(
    private val habitRepository: HabitRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(AddHabitState())
    val state: StateFlow<AddHabitState> = _state.asStateFlow()

    private val editHabitId: Long? = savedStateHandle.get<Long>("habitId")

    init {
        editHabitId?.let { id ->
            if (id > 0) {
                loadHabit(id)
            }
        }
    }

    fun onEvent(event: AddHabitEvent) {
        when (event) {
            is AddHabitEvent.SetName -> {
                _state.update { it.copy(name = event.name, nameError = null) }
            }
            is AddHabitEvent.SetDescription -> {
                _state.update { it.copy(description = event.description) }
            }
            is AddHabitEvent.SetIcon -> {
                _state.update { it.copy(selectedIcon = event.icon) }
            }
            is AddHabitEvent.SetColor -> {
                _state.update { it.copy(selectedColor = event.colorIndex) }
            }
            is AddHabitEvent.SetFrequency -> {
                _state.update { it.copy(frequency = event.frequency, customDaysError = null) }
            }
            is AddHabitEvent.ToggleDay -> {
                val currentDays = _state.value.customDays
                val newDays = if (event.dayOfWeek in currentDays) {
                    currentDays - event.dayOfWeek
                } else {
                    currentDays + event.dayOfWeek
                }
                _state.update { it.copy(customDays = newDays, customDaysError = null) }
            }
            is AddHabitEvent.SetDifficulty -> {
                _state.update { it.copy(difficulty = event.difficulty) }
            }
            is AddHabitEvent.SaveHabit -> saveHabit()
            is AddHabitEvent.ClearError -> {
                _state.update { it.copy(error = null) }
            }
            is AddHabitEvent.ResetSaveSuccess -> {
                _state.update { it.copy(saveSuccess = false) }
            }
        }
    }

    private fun loadHabit(id: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val habit = habitRepository.getHabitById(id)
            if (habit != null) {
                _state.update {
                    it.copy(
                        isEditMode = true,
                        editHabitId = id,
                        name = habit.name,
                        description = habit.description ?: "",
                        selectedIcon = habit.icon,
                        selectedColor = habit.color.toIntOrNull() ?: 0,
                        frequency = habit.frequency,
                        customDays = habit.customDays?.toSet() ?: emptySet(),
                        difficulty = habit.difficulty,
                        isLoading = false
                    )
                }
            } else {
                _state.update { it.copy(isLoading = false, error = "Habit not found") }
            }
        }
    }

    private fun saveHabit() {
        val currentState = _state.value
        var hasError = false

        if (currentState.name.isBlank()) {
            _state.update { it.copy(nameError = "Please enter a habit name") }
            hasError = true
        }

        if (currentState.frequency == HabitFrequency.CUSTOM && currentState.customDays.isEmpty()) {
            _state.update { it.copy(customDaysError = "Please select at least one day") }
            hasError = true
        }

        if (hasError) return

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, error = null) }

            try {
                val habit = Habit(
                    id = currentState.editHabitId ?: 0,
                    name = currentState.name.trim(),
                    description = currentState.description.trim().ifBlank { null },
                    icon = currentState.selectedIcon,
                    color = currentState.selectedColor.toString(),
                    frequency = currentState.frequency,
                    customDays = if (currentState.frequency == HabitFrequency.CUSTOM) {
                        currentState.customDays.toList().sorted()
                    } else null,
                    difficulty = currentState.difficulty,
                    xpReward = currentState.xpReward,
                    coinReward = currentState.coinReward
                )

                if (currentState.isEditMode) {
                    habitRepository.updateHabit(habit)
                } else {
                    habitRepository.addHabit(habit)
                }

                _state.update { it.copy(isSaving = false, saveSuccess = true) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isSaving = false, error = e.message ?: "Failed to save habit")
                }
            }
        }
    }
}
