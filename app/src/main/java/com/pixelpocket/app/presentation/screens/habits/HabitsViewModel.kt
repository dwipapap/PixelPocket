package com.pixelpocket.app.presentation.screens.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelpocket.app.core.util.XpCalculator
import com.pixelpocket.app.domain.model.Habit
import com.pixelpocket.app.domain.repository.HabitRepository
import com.pixelpocket.app.domain.repository.UserRepository
import com.pixelpocket.app.domain.usecase.CheckAchievementsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HabitUiItem(
    val id: Long,
    val name: String,
    val icon: String,
    val colorIndex: Int?,
    val streak: Int,
    val xpReward: Int,
    val coinReward: Int,
    val isCompleted: Boolean
)

data class HabitsUiState(
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val habits: List<HabitUiItem> = emptyList(),
    val isLoading: Boolean = true,
    val showDeleteDialog: Boolean = false,
    val habitToDelete: HabitUiItem? = null
)

@HiltViewModel
class HabitsViewModel @Inject constructor(
    private val habitRepository: HabitRepository,
    private val userRepository: UserRepository,
    private val checkAchievementsUseCase: CheckAchievementsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HabitsUiState())
    val uiState: StateFlow<HabitsUiState> = _uiState.asStateFlow()

    init {
        loadHabits()
    }

    private fun loadHabits() {
        habitRepository.getTodayHabitsWithStatus()
            .onEach { habits ->
                val maxStreak = habits.maxOfOrNull { it.currentStreak } ?: 0
                val maxLongestStreak = habits.maxOfOrNull { it.longestStreak } ?: 0

                _uiState.value = HabitsUiState(
                    currentStreak = maxStreak,
                    longestStreak = maxLongestStreak,
                    habits = habits.map { it.toUiItem() },
                    isLoading = false
                )
            }
            .launchIn(viewModelScope)
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            loadHabits()
        }
    }

    fun toggleHabitCompletion(habitId: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            val habit = habitRepository.getHabitById(habitId) ?: return@launch

            if (isCompleted) {
                val (xp, coins) = XpCalculator.calculateReward(habit.difficulty.name, habit.currentStreak)
                habitRepository.completeHabit(habitId, xp, coins)

                val newStreak = habit.currentStreak + 1
                val newLongestStreak = maxOf(habit.longestStreak, newStreak)
                habitRepository.updateStreak(habitId, newStreak, newLongestStreak)

                userRepository.addXp(xp)
                userRepository.addCoins(coins)
                
                checkAchievementsUseCase()
            } else {
                val todayStart = com.pixelpocket.app.core.util.DateUtils.todayStartMillis()
                val todayEnd = com.pixelpocket.app.core.util.DateUtils.todayEndMillis()
                habitRepository.uncompleteHabit(habitId, todayStart, todayEnd)
            }
        }
    }

    private fun Habit.toUiItem(): HabitUiItem = HabitUiItem(
        id = id,
        name = name,
        icon = icon,
        colorIndex = color.toIntOrNull(),
        streak = currentStreak,
        xpReward = xpReward,
        coinReward = coinReward,
        isCompleted = isCompletedToday
    )
    
    fun onHabitLongPress(habit: HabitUiItem) {
        _uiState.update { it.copy(habitToDelete = habit, showDeleteDialog = true) }
    }
    
    fun onDismissDeleteDialog() {
        _uiState.update { it.copy(habitToDelete = null, showDeleteDialog = false) }
    }
    
    fun onConfirmDelete() {
        val habit = _uiState.value.habitToDelete ?: return
        viewModelScope.launch {
            val habitEntity = habitRepository.getHabitById(habit.id)
            if (habitEntity != null) {
                habitRepository.deleteHabit(habitEntity)
            }
            _uiState.update { it.copy(habitToDelete = null, showDeleteDialog = false) }
        }
    }
}
