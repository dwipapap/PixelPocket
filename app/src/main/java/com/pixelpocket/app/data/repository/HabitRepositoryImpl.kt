package com.pixelpocket.app.data.repository

import com.pixelpocket.app.core.database.dao.HabitDao
import com.pixelpocket.app.core.database.entity.HabitCompletionEntity
import com.pixelpocket.app.core.database.entity.HabitEntity
import com.pixelpocket.app.core.util.Constants
import com.pixelpocket.app.core.util.DateUtils
import com.pixelpocket.app.domain.model.Difficulty
import com.pixelpocket.app.domain.model.Habit
import com.pixelpocket.app.domain.model.HabitCompletion
import com.pixelpocket.app.domain.model.HabitFrequency
import com.pixelpocket.app.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

class HabitRepositoryImpl @Inject constructor(
    private val habitDao: HabitDao
) : HabitRepository {
    
    private val json = Json { ignoreUnknownKeys = true }
    
    override fun getActiveHabits(): Flow<List<Habit>> {
        return habitDao.getActiveHabits().map { list ->
            list.map { it.toDomain() }
        }
    }
    
    override fun getAllHabits(): Flow<List<Habit>> {
        return habitDao.getAllHabits().map { list ->
            list.map { it.toDomain() }
        }
    }
    
    override suspend fun getHabitById(id: Long): Habit? {
        return habitDao.getHabitById(id)?.toDomain()
    }
    
    override fun getHabitByIdFlow(id: Long): Flow<Habit?> {
        return habitDao.getHabitByIdFlow(id).map { it?.toDomain() }
    }
    
    override suspend fun addHabit(habit: Habit): Long {
        return habitDao.insertHabit(habit.toEntity())
    }
    
    override suspend fun updateHabit(habit: Habit) {
        habitDao.updateHabit(habit.toEntity())
    }
    
    override suspend fun deleteHabit(habit: Habit) {
        habitDao.deleteHabit(habit.toEntity())
    }
    
    override suspend fun updateStreak(habitId: Long, streak: Int, longestStreak: Int) {
        habitDao.updateStreak(habitId, streak, longestStreak)
    }
    
    override suspend fun setHabitActive(habitId: Long, isActive: Boolean) {
        habitDao.setHabitActive(habitId, isActive)
    }
    
    override fun getCompletionsForHabit(habitId: Long): Flow<List<HabitCompletion>> {
        return habitDao.getCompletionsForHabit(habitId).map { list ->
            list.map { it.toDomain() }
        }
    }
    
    override fun getCompletionsForHabitInRange(habitId: Long, startDate: Long, endDate: Long): Flow<List<HabitCompletion>> {
        return habitDao.getCompletionsForHabitInRange(habitId, startDate, endDate).map { list ->
            list.map { it.toDomain() }
        }
    }
    
    override fun getAllCompletionsInRange(startDate: Long, endDate: Long): Flow<List<HabitCompletion>> {
        return habitDao.getAllCompletionsInRange(startDate, endDate).map { list ->
            list.map { it.toDomain() }
        }
    }
    
    override suspend fun isHabitCompletedOnDate(habitId: Long, startDate: Long, endDate: Long): Boolean {
        return habitDao.isHabitCompletedOnDate(habitId, startDate, endDate)
    }
    
    override suspend fun completeHabit(habitId: Long, xpEarned: Int, coinsEarned: Int): Long {
        val completion = HabitCompletionEntity(
            habitId = habitId,
            completedAt = System.currentTimeMillis(),
            xpEarned = xpEarned,
            coinsEarned = coinsEarned
        )
        return habitDao.insertCompletion(completion)
    }
    
    override suspend fun uncompleteHabit(habitId: Long, startDate: Long, endDate: Long) {
        habitDao.deleteCompletionForDate(habitId, startDate, endDate)
    }
    
    override fun getTodayHabitsWithStatus(): Flow<List<Habit>> {
        val todayStart = DateUtils.todayStartMillis()
        val todayEnd = DateUtils.todayEndMillis()
        
        return combine(
            habitDao.getActiveHabits(),
            habitDao.getAllCompletionsInRange(todayStart, todayEnd)
        ) { habits, completions ->
            val completedHabitIds = completions.map { it.habitId }.toSet()
            habits.map { habit ->
                habit.toDomain(isCompletedToday = habit.id in completedHabitIds)
            }
        }
    }
    
    private fun HabitEntity.toDomain(isCompletedToday: Boolean = false): Habit = Habit(
        id = id,
        name = name,
        description = description,
        icon = icon,
        color = color,
        frequency = HabitFrequency.valueOf(frequency),
        customDays = customDays?.let { json.decodeFromString<List<Int>>(it) },
        difficulty = Difficulty.valueOf(difficulty),
        xpReward = xpReward,
        coinReward = coinReward,
        currentStreak = currentStreak,
        longestStreak = longestStreak,
        isActive = isActive,
        createdAt = createdAt,
        isCompletedToday = isCompletedToday
    )
    
    private fun Habit.toEntity(): HabitEntity = HabitEntity(
        id = id,
        name = name,
        description = description,
        icon = icon,
        color = color,
        frequency = frequency.name,
        customDays = customDays?.let { json.encodeToString(it) },
        difficulty = difficulty.name,
        xpReward = xpReward,
        coinReward = coinReward,
        currentStreak = currentStreak,
        longestStreak = longestStreak,
        isActive = isActive,
        createdAt = createdAt
    )
    
    private fun HabitCompletionEntity.toDomain(): HabitCompletion = HabitCompletion(
        id = id,
        habitId = habitId,
        completedAt = completedAt,
        xpEarned = xpEarned,
        coinsEarned = coinsEarned
    )
}
