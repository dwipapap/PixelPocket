package com.pixelpocket.app.domain.usecase

import com.pixelpocket.app.core.util.XpCalculator
import com.pixelpocket.app.domain.model.Habit
import com.pixelpocket.app.domain.repository.HabitRepository
import com.pixelpocket.app.domain.repository.UserRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

data class HabitCompletionResult(
    val habit: Habit,
    val xpAwarded: Int,
    val coinsAwarded: Int,
    val newStreak: Int,
    val isNewLongestStreak: Boolean,
    val streakMultiplier: Double,
    val xpResult: XpAwardResult
)

class CompleteHabitUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val awardXpUseCase: AwardXpUseCase
) {
    suspend operator fun invoke(habitId: Long): HabitCompletionResult {
        val habit = habitRepository.getHabitById(habitId) 
            ?: throw IllegalArgumentException("Habit not found")
        
        val newStreak = habit.currentStreak + 1
        val isNewLongestStreak = newStreak > habit.longestStreak
        val newLongestStreak = if (isNewLongestStreak) newStreak else habit.longestStreak
        
        val streakMultiplier = XpCalculator.getStreakMultiplier(newStreak)
        val (baseXp, baseCoins) = XpCalculator.calculateReward(habit.difficulty.name, newStreak)
        
        habitRepository.completeHabit(habitId, baseXp, baseCoins)
        habitRepository.updateStreak(habitId, newStreak, newLongestStreak)
        
        val xpResult = awardXpUseCase(baseXp, baseCoins)
        
        return HabitCompletionResult(
            habit = habit,
            xpAwarded = baseXp,
            coinsAwarded = baseCoins,
            newStreak = newStreak,
            isNewLongestStreak = isNewLongestStreak,
            streakMultiplier = streakMultiplier,
            xpResult = xpResult
        )
    }
}
