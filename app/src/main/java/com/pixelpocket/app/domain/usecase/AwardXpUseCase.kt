package com.pixelpocket.app.domain.usecase

import com.pixelpocket.app.core.util.XpCalculator
import com.pixelpocket.app.domain.model.User
import com.pixelpocket.app.domain.repository.UserRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

data class XpAwardResult(
    val previousLevel: Int,
    val newLevel: Int,
    val previousXp: Int,
    val newXp: Int,
    val xpAwarded: Int,
    val didLevelUp: Boolean,
    val levelsGained: Int,
    val coinsAwarded: Int = 0
)

class AwardXpUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(xp: Int, coins: Int = 0): XpAwardResult {
        val user = userRepository.getUser().first() ?: throw IllegalStateException("User not found")
        
        val previousLevel = user.level
        val previousXp = user.totalXp
        val newXp = previousXp + xp
        val newLevel = XpCalculator.calculateLevel(newXp)
        
        userRepository.addXp(xp)
        if (coins > 0) {
            userRepository.addCoins(coins)
        }
        
        if (newLevel > previousLevel) {
            userRepository.updateLevel(newLevel)
            val levelUpBonus = calculateLevelUpBonus(previousLevel, newLevel)
            if (levelUpBonus > 0) {
                userRepository.addCoins(levelUpBonus)
            }
        }
        
        return XpAwardResult(
            previousLevel = previousLevel,
            newLevel = newLevel,
            previousXp = previousXp,
            newXp = newXp,
            xpAwarded = xp,
            didLevelUp = newLevel > previousLevel,
            levelsGained = newLevel - previousLevel,
            coinsAwarded = coins + if (newLevel > previousLevel) calculateLevelUpBonus(previousLevel, newLevel) else 0
        )
    }
    
    private fun calculateLevelUpBonus(oldLevel: Int, newLevel: Int): Int {
        var totalBonus = 0
        for (level in (oldLevel + 1)..newLevel) {
            totalBonus += level * 50
        }
        return totalBonus
    }
}
