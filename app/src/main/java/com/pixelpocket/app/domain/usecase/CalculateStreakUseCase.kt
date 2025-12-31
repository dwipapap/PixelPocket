package com.pixelpocket.app.domain.usecase

import com.pixelpocket.app.core.util.DateUtils
import com.pixelpocket.app.core.util.XpCalculator
import com.pixelpocket.app.domain.model.Habit
import com.pixelpocket.app.domain.model.HabitCompletion
import com.pixelpocket.app.domain.model.HabitFrequency
import com.pixelpocket.app.domain.repository.HabitRepository
import kotlinx.coroutines.flow.first
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import javax.inject.Inject

data class StreakResult(
    val currentStreak: Int,
    val longestStreak: Int,
    val streakMultiplier: Double
)

class CalculateStreakUseCase @Inject constructor(
    private val habitRepository: HabitRepository
) {
    suspend fun calculateStreak(habit: Habit): StreakResult {
        val completions = habitRepository.getCompletionsForHabit(habit.id).first()
        
        if (completions.isEmpty()) {
            return StreakResult(
                currentStreak = 0,
                longestStreak = habit.longestStreak,
                streakMultiplier = 1.0
            )
        }

        val currentStreak = when (habit.frequency) {
            HabitFrequency.DAILY -> calculateDailyStreak(completions)
            HabitFrequency.WEEKLY -> calculateWeeklyStreak(completions)
            HabitFrequency.CUSTOM -> calculateCustomStreak(completions, habit.customDays ?: emptyList())
        }

        val newLongestStreak = maxOf(habit.longestStreak, currentStreak)
        val multiplier = XpCalculator.getStreakMultiplier(currentStreak)

        return StreakResult(
            currentStreak = currentStreak,
            longestStreak = newLongestStreak,
            streakMultiplier = multiplier
        )
    }

    private fun calculateDailyStreak(completions: List<HabitCompletion>): Int {
        if (completions.isEmpty()) return 0

        val completedDates = completions
            .map { DateUtils.millisToLocalDate(it.completedAt) }
            .distinct()
            .sortedDescending()

        val today = DateUtils.today()
        val yesterday = today.minus(1, DateTimeUnit.DAY)

        if (completedDates.isEmpty()) return 0
        
        val mostRecent = completedDates.first()
        if (mostRecent != today && mostRecent != yesterday) {
            return 0
        }

        var streak = 0
        var checkDate = if (mostRecent == today) today else yesterday

        for (date in completedDates) {
            if (date == checkDate) {
                streak++
                checkDate = checkDate.minus(1, DateTimeUnit.DAY)
            } else if (date < checkDate) {
                break
            }
        }

        return streak
    }

    private fun calculateWeeklyStreak(completions: List<HabitCompletion>): Int {
        if (completions.isEmpty()) return 0

        val completedWeeks = completions
            .map { getWeekNumber(DateUtils.millisToLocalDate(it.completedAt)) }
            .distinct()
            .sortedDescending()

        val currentWeek = getWeekNumber(DateUtils.today())
        val lastWeek = currentWeek - 1

        if (completedWeeks.isEmpty()) return 0
        
        val mostRecent = completedWeeks.first()
        if (mostRecent != currentWeek && mostRecent != lastWeek) {
            return 0
        }

        var streak = 0
        var checkWeek = if (mostRecent == currentWeek) currentWeek else lastWeek

        for (week in completedWeeks) {
            if (week == checkWeek) {
                streak++
                checkWeek--
            } else if (week < checkWeek) {
                break
            }
        }

        return streak
    }

    private fun calculateCustomStreak(
        completions: List<HabitCompletion>,
        requiredDays: List<Int>
    ): Int {
        if (completions.isEmpty() || requiredDays.isEmpty()) return 0

        val completedDates = completions
            .map { DateUtils.millisToLocalDate(it.completedAt) }
            .distinct()
            .sortedDescending()

        val today = DateUtils.today()
        var streak = 0
        var currentDate = today
        var weekComplete = true

        while (weekComplete) {
            val weekStart = getWeekStartDate(currentDate)
            val requiredDatesThisWeek = requiredDays.map { dayOfWeek ->
                weekStart.plus(dayOfWeek - 1, DateTimeUnit.DAY)
            }.filter { it <= today }

            if (requiredDatesThisWeek.isEmpty()) {
                currentDate = weekStart.minus(1, DateTimeUnit.DAY)
                continue
            }

            weekComplete = requiredDatesThisWeek.all { requiredDate ->
                completedDates.any { it == requiredDate }
            }

            if (weekComplete) {
                streak++
                currentDate = weekStart.minus(1, DateTimeUnit.DAY)
            }
        }

        return streak
    }

    private fun getWeekNumber(date: LocalDate): Int {
        return date.year * 52 + (date.dayOfYear / 7)
    }

    private fun getWeekStartDate(date: LocalDate): LocalDate {
        val daysFromMonday = date.dayOfWeek.ordinal
        return date.minus(daysFromMonday, DateTimeUnit.DAY)
    }

    private fun LocalDate.plus(days: Int, @Suppress("UNUSED_PARAMETER") unit: DateTimeUnit.DayBased): LocalDate {
        return this.plus(DatePeriod(days = days))
    }
}
