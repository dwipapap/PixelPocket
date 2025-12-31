package com.pixelpocket.app.domain.model

data class Achievement(
    val id: Long = 0,
    val name: String,
    val description: String,
    val iconAssetPath: String,
    val requirement: String,
    val xpReward: Int,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long? = null
)
