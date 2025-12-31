package com.pixelpocket.app.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.pixelpocket.app.core.database.entity.HabitCompletionEntity
import com.pixelpocket.app.core.database.entity.HabitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    
    @Query("SELECT * FROM habits WHERE isActive = 1 ORDER BY name ASC")
    fun getActiveHabits(): Flow<List<HabitEntity>>
    
    @Query("SELECT * FROM habits ORDER BY name ASC")
    fun getAllHabits(): Flow<List<HabitEntity>>
    
    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getHabitById(id: Long): HabitEntity?
    
    @Query("SELECT * FROM habits WHERE id = :id")
    fun getHabitByIdFlow(id: Long): Flow<HabitEntity?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity): Long
    
    @Update
    suspend fun updateHabit(habit: HabitEntity)
    
    @Delete
    suspend fun deleteHabit(habit: HabitEntity)
    
    @Query("UPDATE habits SET currentStreak = :streak, longestStreak = :longestStreak WHERE id = :habitId")
    suspend fun updateStreak(habitId: Long, streak: Int, longestStreak: Int)
    
    @Query("UPDATE habits SET isActive = :isActive WHERE id = :habitId")
    suspend fun setHabitActive(habitId: Long, isActive: Boolean)
    
    @Query("SELECT * FROM habit_completions WHERE habitId = :habitId ORDER BY completedAt DESC")
    fun getCompletionsForHabit(habitId: Long): Flow<List<HabitCompletionEntity>>
    
    @Query("SELECT * FROM habit_completions WHERE habitId = :habitId AND completedAt BETWEEN :startDate AND :endDate")
    fun getCompletionsForHabitInRange(habitId: Long, startDate: Long, endDate: Long): Flow<List<HabitCompletionEntity>>
    
    @Query("SELECT * FROM habit_completions WHERE completedAt BETWEEN :startDate AND :endDate")
    fun getAllCompletionsInRange(startDate: Long, endDate: Long): Flow<List<HabitCompletionEntity>>
    
    @Query("SELECT EXISTS(SELECT 1 FROM habit_completions WHERE habitId = :habitId AND completedAt BETWEEN :startDate AND :endDate)")
    suspend fun isHabitCompletedOnDate(habitId: Long, startDate: Long, endDate: Long): Boolean
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(completion: HabitCompletionEntity): Long
    
    @Delete
    suspend fun deleteCompletion(completion: HabitCompletionEntity)
    
    @Query("DELETE FROM habit_completions WHERE habitId = :habitId AND completedAt BETWEEN :startDate AND :endDate")
    suspend fun deleteCompletionForDate(habitId: Long, startDate: Long, endDate: Long)
}
