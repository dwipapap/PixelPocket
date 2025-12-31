package com.pixelpocket.app.core.util

import kotlin.math.pow

object XpCalculator {
    
    fun xpForLevel(level: Int): Int {
        return (Constants.BASE_XP * level.toDouble().pow(Constants.XP_GROWTH_RATE)).toInt()
    }
    
    fun totalXpForLevel(level: Int): Int {
        var total = 0
        for (i in 1 until level) {
            total += xpForLevel(i)
        }
        return total
    }
    
    fun calculateLevel(totalXp: Int): Int {
        var level = 1
        var xpAccumulated = 0
        
        while (true) {
            val xpNeeded = xpForLevel(level)
            if (xpAccumulated + xpNeeded > totalXp) {
                break
            }
            xpAccumulated += xpNeeded
            level++
        }
        
        return level
    }
    
    fun xpProgressInCurrentLevel(totalXp: Int): Pair<Int, Int> {
        val level = calculateLevel(totalXp)
        val xpForCurrentLevel = totalXpForLevel(level)
        val xpNeededForNextLevel = xpForLevel(level)
        val currentProgress = totalXp - xpForCurrentLevel
        
        return Pair(currentProgress, xpNeededForNextLevel)
    }
    
    fun getStreakMultiplier(streak: Int): Double = when {
        streak >= 30 -> 3.0
        streak >= 14 -> 2.0
        streak >= 7 -> 1.5
        else -> 1.0
    }
    
    fun calculateReward(difficulty: String, streak: Int): Pair<Int, Int> {
        val baseXp = Constants.DifficultyRewards.XP[difficulty] ?: 10
        val baseCoins = Constants.DifficultyRewards.COINS[difficulty] ?: 5
        val multiplier = getStreakMultiplier(streak)
        
        return Pair(
            (baseXp * multiplier).toInt(),
            (baseCoins * multiplier).toInt()
        )
    }
}
