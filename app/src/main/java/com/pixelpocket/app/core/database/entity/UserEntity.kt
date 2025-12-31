package com.pixelpocket.app.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: Long = 1,
    val username: String,
    val totalXp: Int = 0,
    val level: Int = 1,
    val coins: Int = 0,
    val currentCharacterId: Long = 1,
    val createdAt: Long = System.currentTimeMillis()
)
