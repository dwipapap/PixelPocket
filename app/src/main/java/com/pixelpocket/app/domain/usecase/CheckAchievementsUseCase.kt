package com.pixelpocket.app.domain.usecase

import com.pixelpocket.app.domain.model.Achievement
import com.pixelpocket.app.domain.repository.AchievementRepository
import com.pixelpocket.app.domain.repository.HabitRepository
import com.pixelpocket.app.domain.repository.TransactionRepository
import com.pixelpocket.app.domain.repository.UserRepository
import com.pixelpocket.app.domain.repository.WishlistRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

data class AchievementUnlockResult(
    val unlockedAchievements: List<Achievement>,
    val totalXpAwarded: Int
)

class CheckAchievementsUseCase @Inject constructor(
    private val achievementRepository: AchievementRepository,
    private val userRepository: UserRepository,
    private val habitRepository: HabitRepository,
    private val transactionRepository: TransactionRepository,
    private val wishlistRepository: WishlistRepository
) {
    suspend operator fun invoke(): AchievementUnlockResult {
        val lockedAchievements = achievementRepository.getLockedAchievements().first()
        val unlockedList = mutableListOf<Achievement>()
        var totalXp = 0
        
        for (achievement in lockedAchievements) {
            if (checkRequirement(achievement.requirement)) {
                achievementRepository.unlockAchievement(achievement.id)
                unlockedList.add(achievement)
                totalXp += achievement.xpReward
                userRepository.addXp(achievement.xpReward)
            }
        }
        
        return AchievementUnlockResult(
            unlockedAchievements = unlockedList,
            totalXpAwarded = totalXp
        )
    }
    
    private suspend fun checkRequirement(requirement: String): Boolean {
        val parts = requirement.split(":")
        if (parts.size < 2) return false
        
        val type = parts[0]
        val value = parts[1].toIntOrNull() ?: return false
        
        return when (type) {
            "STREAK" -> checkStreakRequirement(value)
            "LEVEL" -> checkLevelRequirement(value)
            "HABITS_COMPLETED" -> checkHabitsCompletedRequirement(value)
            "TRANSACTIONS" -> checkTransactionsRequirement(value)
            "SAVINGS_GOAL" -> checkSavingsGoalRequirement(value)
            "WISHLIST_COMPLETED" -> checkWishlistCompletedRequirement(value)
            "TOTAL_XP" -> checkTotalXpRequirement(value)
            "COINS" -> checkCoinsRequirement(value)
            else -> false
        }
    }
    
    private suspend fun checkStreakRequirement(requiredStreak: Int): Boolean {
        val habits = habitRepository.getActiveHabits().first()
        return habits.any { it.currentStreak >= requiredStreak }
    }
    
    private suspend fun checkLevelRequirement(requiredLevel: Int): Boolean {
        val user = userRepository.getUser().first() ?: return false
        return user.level >= requiredLevel
    }
    
    private suspend fun checkHabitsCompletedRequirement(count: Int): Boolean {
        val habits = habitRepository.getActiveHabits().first()
        val totalCompletions = habits.sumOf { it.longestStreak }
        return totalCompletions >= count
    }
    
    private suspend fun checkTransactionsRequirement(count: Int): Boolean {
        val transactions = transactionRepository.getAllTransactions().first()
        return transactions.size >= count
    }
    
    private suspend fun checkSavingsGoalRequirement(count: Int): Boolean {
        val completed = wishlistRepository.getCompletedWishlistItems().first()
        return completed.size >= count
    }
    
    private suspend fun checkWishlistCompletedRequirement(count: Int): Boolean {
        val completed = wishlistRepository.getCompletedWishlistItems().first()
        return completed.size >= count
    }
    
    private suspend fun checkTotalXpRequirement(requiredXp: Int): Boolean {
        val user = userRepository.getUser().first() ?: return false
        return user.totalXp >= requiredXp
    }
    
    private suspend fun checkCoinsRequirement(requiredCoins: Int): Boolean {
        val user = userRepository.getUser().first() ?: return false
        return user.coins >= requiredCoins
    }
}
