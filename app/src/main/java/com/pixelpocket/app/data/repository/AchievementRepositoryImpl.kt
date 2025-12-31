package com.pixelpocket.app.data.repository

import com.pixelpocket.app.core.database.dao.AchievementDao
import com.pixelpocket.app.core.database.entity.AchievementEntity
import com.pixelpocket.app.domain.model.Achievement
import com.pixelpocket.app.domain.repository.AchievementRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AchievementRepositoryImpl @Inject constructor(
    private val achievementDao: AchievementDao
) : AchievementRepository {
    
    override fun getAllAchievements(): Flow<List<Achievement>> {
        return achievementDao.getAllAchievements().map { list ->
            list.map { it.toDomain() }
        }
    }
    
    override fun getUnlockedAchievements(): Flow<List<Achievement>> {
        return achievementDao.getUnlockedAchievements().map { list ->
            list.map { it.toDomain() }
        }
    }
    
    override fun getLockedAchievements(): Flow<List<Achievement>> {
        return achievementDao.getLockedAchievements().map { list ->
            list.map { it.toDomain() }
        }
    }
    
    override suspend fun getAchievementById(id: Long): Achievement? {
        return achievementDao.getAchievementById(id)?.toDomain()
    }
    
    override suspend fun unlockAchievement(id: Long) {
        achievementDao.unlockAchievement(id)
    }
    
    override fun getUnlockedCount(): Flow<Int> {
        return achievementDao.getUnlockedCount()
    }
    
    override fun getTotalCount(): Flow<Int> {
        return achievementDao.getTotalCount()
    }
    
    override fun getProgress(): Flow<Pair<Int, Int>> {
        return combine(
            getUnlockedCount(),
            getTotalCount()
        ) { unlocked, total -> Pair(unlocked, total) }
    }
    
    private fun AchievementEntity.toDomain(): Achievement = Achievement(
        id = id,
        name = name,
        description = description,
        iconAssetPath = iconAssetPath,
        requirement = requirement,
        xpReward = xpReward,
        isUnlocked = isUnlocked,
        unlockedAt = unlockedAt
    )
}
