package com.pixelpocket.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.pixelpocket.app.core.database.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    
    @Query("SELECT * FROM users WHERE id = 1")
    fun getUser(): Flow<UserEntity?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)
    
    @Update
    suspend fun updateUser(user: UserEntity)
    
    @Query("UPDATE users SET totalXp = totalXp + :xp WHERE id = 1")
    suspend fun addXp(xp: Int)
    
    @Query("UPDATE users SET coins = coins + :coins WHERE id = 1")
    suspend fun addCoins(coins: Int)
    
    @Query("UPDATE users SET level = :level WHERE id = 1")
    suspend fun updateLevel(level: Int)
    
    @Query("UPDATE users SET currentCharacterId = :characterId WHERE id = 1")
    suspend fun updateCurrentCharacter(characterId: Long)
}
