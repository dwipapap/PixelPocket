package com.pixelpocket.app.domain.repository

import com.pixelpocket.app.domain.model.Habit
import com.pixelpocket.app.domain.model.HabitCompletion
import kotlinx.coroutines.flow.Flow

interface HabitRepository {
    fun getActiveHabits(): Flow<List<Habit>>
    fun getAllHabits(): Flow<List<Habit>>
    suspend fun getHabitById(id: Long): Habit?
    fun getHabitByIdFlow(id: Long): Flow<Habit?>
    suspend fun addHabit(habit: Habit): Long
    suspend fun updateHabit(habit: Habit)
    suspend fun deleteHabit(habit: Habit)
    suspend fun updateStreak(habitId: Long, streak: Int, longestStreak: Int)
    suspend fun setHabitActive(habitId: Long, isActive: Boolean)
    
    fun getCompletionsForHabit(habitId: Long): Flow<List<HabitCompletion>>
    fun getCompletionsForHabitInRange(habitId: Long, startDate: Long, endDate: Long): Flow<List<HabitCompletion>>
    fun getAllCompletionsInRange(startDate: Long, endDate: Long): Flow<List<HabitCompletion>>
    suspend fun isHabitCompletedOnDate(habitId: Long, startDate: Long, endDate: Long): Boolean
    suspend fun completeHabit(habitId: Long, xpEarned: Int, coinsEarned: Int): Long
    suspend fun uncompleteHabit(habitId: Long, startDate: Long, endDate: Long)
    
    fun getTodayHabitsWithStatus(): Flow<List<Habit>>
}
