package com.pixelpocket.app.core.util

object Constants {
    
    const val BASE_XP = 100
    const val XP_GROWTH_RATE = 1.5
    
    object TransactionType {
        const val INCOME = "INCOME"
        const val EXPENSE = "EXPENSE"
    }
    
    object BudgetPeriod {
        const val WEEKLY = "WEEKLY"
        const val MONTHLY = "MONTHLY"
    }
    
    object HabitFrequency {
        const val DAILY = "DAILY"
        const val WEEKLY = "WEEKLY"
        const val CUSTOM = "CUSTOM"
    }
    
    object Difficulty {
        const val EASY = "EASY"
        const val MEDIUM = "MEDIUM"
        const val HARD = "HARD"
    }
    
    object Priority {
        const val HIGH = "HIGH"
        const val MEDIUM = "MEDIUM"
        const val LOW = "LOW"
    }
    
    object ItemType {
        const val OUTFIT = "OUTFIT"
        const val ACCESSORY = "ACCESSORY"
        const val BACKGROUND = "BACKGROUND"
    }
    
    object DifficultyRewards {
        val XP = mapOf(
            Difficulty.EASY to 10,
            Difficulty.MEDIUM to 25,
            Difficulty.HARD to 50
        )
        
        val COINS = mapOf(
            Difficulty.EASY to 5,
            Difficulty.MEDIUM to 15,
            Difficulty.HARD to 30
        )
    }
}
