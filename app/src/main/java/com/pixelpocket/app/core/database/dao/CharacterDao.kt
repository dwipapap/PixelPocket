package com.pixelpocket.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.pixelpocket.app.core.database.entity.CharacterEntity
import com.pixelpocket.app.core.database.entity.CustomizationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CharacterDao {
    
    @Query("SELECT * FROM characters")
    fun getAllCharacters(): Flow<List<CharacterEntity>>
    
    @Query("SELECT * FROM characters WHERE id = :id")
    fun getCharacterById(id: Long): Flow<CharacterEntity?>
    
    @Query("SELECT * FROM characters WHERE isUnlocked = 1")
    fun getUnlockedCharacters(): Flow<List<CharacterEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCharacter(character: CharacterEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCharacters(characters: List<CharacterEntity>)
    
    @Update
    suspend fun updateCharacter(character: CharacterEntity)
    
    @Query("UPDATE characters SET isUnlocked = 1 WHERE id = :characterId")
    suspend fun unlockCharacter(characterId: Long)
    
    @Query("SELECT * FROM character_customizations WHERE characterId = :characterId")
    fun getCustomizationsForCharacter(characterId: Long): Flow<List<CustomizationEntity>>
    
    @Query("SELECT * FROM character_customizations WHERE characterId = :characterId AND isEquipped = 1")
    fun getEquippedCustomizations(characterId: Long): Flow<List<CustomizationEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomization(customization: CustomizationEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomizations(customizations: List<CustomizationEntity>)
    
    @Update
    suspend fun updateCustomization(customization: CustomizationEntity)
    
    @Query("UPDATE character_customizations SET isEquipped = 0 WHERE characterId = :characterId AND itemType = :itemType")
    suspend fun unequipItemType(characterId: Long, itemType: String)
    
    @Query("UPDATE character_customizations SET isEquipped = 1 WHERE id = :customizationId")
    suspend fun equipItem(customizationId: Long)
    
    @Query("UPDATE character_customizations SET isUnlocked = 1 WHERE id = :customizationId")
    suspend fun unlockCustomization(customizationId: Long)
}
