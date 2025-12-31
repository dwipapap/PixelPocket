package com.pixelpocket.app.data.repository

import com.pixelpocket.app.core.database.dao.CharacterDao
import com.pixelpocket.app.core.database.entity.CharacterEntity
import com.pixelpocket.app.core.database.entity.CustomizationEntity
import com.pixelpocket.app.domain.model.Character
import com.pixelpocket.app.domain.model.Customization
import com.pixelpocket.app.domain.model.ItemType
import com.pixelpocket.app.domain.repository.CharacterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CharacterRepositoryImpl @Inject constructor(
    private val characterDao: CharacterDao
) : CharacterRepository {
    
    override fun getAllCharacters(): Flow<List<Character>> {
        return characterDao.getAllCharacters().map { list ->
            list.map { it.toDomain() }
        }
    }
    
    override fun getCharacterById(id: Long): Flow<Character?> {
        return characterDao.getCharacterById(id).map { it?.toDomain() }
    }
    
    override fun getUnlockedCharacters(): Flow<List<Character>> {
        return characterDao.getUnlockedCharacters().map { list ->
            list.map { it.toDomain() }
        }
    }
    
    override suspend fun unlockCharacter(characterId: Long) {
        characterDao.unlockCharacter(characterId)
    }
    
    override fun getCustomizationsForCharacter(characterId: Long): Flow<List<Customization>> {
        return characterDao.getCustomizationsForCharacter(characterId).map { list ->
            list.map { it.toDomain() }
        }
    }
    
    override fun getEquippedCustomizations(characterId: Long): Flow<List<Customization>> {
        return characterDao.getEquippedCustomizations(characterId).map { list ->
            list.map { it.toDomain() }
        }
    }
    
    override suspend fun equipItem(characterId: Long, customizationId: Long, itemType: String) {
        characterDao.unequipItemType(characterId, itemType)
        characterDao.equipItem(customizationId)
    }
    
    override suspend fun unlockCustomization(customizationId: Long) {
        characterDao.unlockCustomization(customizationId)
    }
    
    private fun CharacterEntity.toDomain(): Character = Character(
        id = id,
        name = name,
        spriteAssetPath = spriteAssetPath,
        isUnlocked = isUnlocked,
        unlockLevel = unlockLevel
    )
    
    private fun CustomizationEntity.toDomain(): Customization = Customization(
        id = id,
        characterId = characterId,
        itemType = ItemType.valueOf(itemType),
        itemName = itemName,
        itemAssetPath = itemAssetPath,
        isEquipped = isEquipped,
        unlockLevel = unlockLevel,
        isUnlocked = isUnlocked
    )
}
