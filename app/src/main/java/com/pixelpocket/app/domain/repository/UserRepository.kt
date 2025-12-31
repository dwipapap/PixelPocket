package com.pixelpocket.app.domain.repository

import com.pixelpocket.app.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun getUser(): Flow<User?>
    suspend fun createUser(username: String)
    suspend fun updateUser(user: User)
    suspend fun addXp(xp: Int)
    suspend fun addCoins(coins: Int)
    suspend fun updateLevel(level: Int)
    suspend fun updateCurrentCharacter(characterId: Long)
}
