package com.pixelpocket.app.data.repository

import com.pixelpocket.app.core.database.dao.UserDao
import com.pixelpocket.app.core.database.entity.UserEntity
import com.pixelpocket.app.domain.model.User
import com.pixelpocket.app.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val userDao: UserDao
) : UserRepository {
    
    override fun getUser(): Flow<User?> {
        return userDao.getUser().map { it?.toDomain() }
    }
    
    override suspend fun createUser(username: String) {
        val user = UserEntity(
            id = 1,
            username = username,
            totalXp = 0,
            level = 1,
            coins = 0,
            currentCharacterId = 1
        )
        userDao.insertUser(user)
    }
    
    override suspend fun updateUser(user: User) {
        userDao.updateUser(user.toEntity())
    }
    
    override suspend fun addXp(xp: Int) {
        userDao.addXp(xp)
    }
    
    override suspend fun addCoins(coins: Int) {
        userDao.addCoins(coins)
    }
    
    override suspend fun updateLevel(level: Int) {
        userDao.updateLevel(level)
    }
    
    override suspend fun updateCurrentCharacter(characterId: Long) {
        userDao.updateCurrentCharacter(characterId)
    }
    
    private fun UserEntity.toDomain(): User = User(
        id = id,
        username = username,
        totalXp = totalXp,
        level = level,
        coins = coins,
        currentCharacterId = currentCharacterId,
        createdAt = createdAt
    )
    
    private fun User.toEntity(): UserEntity = UserEntity(
        id = id,
        username = username,
        totalXp = totalXp,
        level = level,
        coins = coins,
        currentCharacterId = currentCharacterId,
        createdAt = createdAt
    )
}
