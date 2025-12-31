package com.pixelpocket.app.domain.repository

import com.pixelpocket.app.domain.model.Character
import com.pixelpocket.app.domain.model.Customization
import kotlinx.coroutines.flow.Flow

interface CharacterRepository {
    fun getAllCharacters(): Flow<List<Character>>
    fun getCharacterById(id: Long): Flow<Character?>
    fun getUnlockedCharacters(): Flow<List<Character>>
    suspend fun unlockCharacter(characterId: Long)
    fun getCustomizationsForCharacter(characterId: Long): Flow<List<Customization>>
    fun getEquippedCustomizations(characterId: Long): Flow<List<Customization>>
    suspend fun equipItem(characterId: Long, customizationId: Long, itemType: String)
    suspend fun unlockCustomization(customizationId: Long)
}
