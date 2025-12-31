package com.pixelpocket.app.domain.model

data class User(
    val id: Long = 1,
    val username: String,
    val totalXp: Int = 0,
    val level: Int = 1,
    val coins: Int = 0,
    val currentCharacterId: Long = 1,
    val createdAt: Long = System.currentTimeMillis()
)
