package com.pixelpocket.app.domain.model

data class Habit(
    val id: Long = 0,
    val name: String,
    val description: String? = null,
    val icon: String,
    val color: String,
    val frequency: HabitFrequency,
    val customDays: List<Int>? = null,
    val difficulty: Difficulty,
    val xpReward: Int,
    val coinReward: Int,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val isCompletedToday: Boolean = false
)

data class HabitCompletion(
    val id: Long = 0,
    val habitId: Long,
    val completedAt: Long,
    val xpEarned: Int,
    val coinsEarned: Int
)

enum class HabitFrequency {
    DAILY, WEEKLY, CUSTOM
}

enum class Difficulty {
    EASY, MEDIUM, HARD
}
