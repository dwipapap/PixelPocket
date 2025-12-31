package com.pixelpocket.app.domain.repository

import com.pixelpocket.app.domain.model.Achievement
import kotlinx.coroutines.flow.Flow

interface AchievementRepository {
    fun getAllAchievements(): Flow<List<Achievement>>
    fun getUnlockedAchievements(): Flow<List<Achievement>>
    fun getLockedAchievements(): Flow<List<Achievement>>
    suspend fun getAchievementById(id: Long): Achievement?
    suspend fun unlockAchievement(id: Long)
    fun getUnlockedCount(): Flow<Int>
    fun getTotalCount(): Flow<Int>
    fun getProgress(): Flow<Pair<Int, Int>>
}
