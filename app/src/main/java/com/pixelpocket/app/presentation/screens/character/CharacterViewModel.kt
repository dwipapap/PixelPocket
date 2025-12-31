package com.pixelpocket.app.presentation.screens.character

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelpocket.app.core.util.XpCalculator
import com.pixelpocket.app.domain.model.Character
import com.pixelpocket.app.domain.model.Customization
import com.pixelpocket.app.domain.model.ItemType
import com.pixelpocket.app.domain.repository.AchievementRepository
import com.pixelpocket.app.domain.repository.CharacterRepository
import com.pixelpocket.app.domain.repository.UserRepository
import com.pixelpocket.app.presentation.components.character.AccessoryType
import com.pixelpocket.app.presentation.components.character.CharacterAppearance
import com.pixelpocket.app.presentation.components.character.CharacterType
import com.pixelpocket.app.presentation.components.character.OutfitType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CharacterUiItem(
    val id: Long,
    val name: String,
    val isUnlocked: Boolean,
    val unlockLevel: Int,
    val characterType: CharacterType
)

data class CharacterUiState(
    val characterName: String = "Sakura",
    val level: Int = 1,
    val currentXp: Int = 0,
    val xpToNextLevel: Int = 100,
    val xpProgress: Float = 0f,
    val totalXp: Int = 0,
    val coins: Int = 0,
    val characters: List<CharacterUiItem> = emptyList(),
    val currentCharacter: CharacterUiItem? = null,
    val appearance: CharacterAppearance = CharacterAppearance(),
    val equippedOutfit: OutfitType = OutfitType.DEFAULT,
    val equippedAccessory: AccessoryType = AccessoryType.NONE,
    val unlockedAchievements: Int = 0,
    val totalAchievements: Int = 0,
    val habitsCompleted: Int = 0,
    val currentStreak: Int = 0,
    val isLoading: Boolean = true
)

sealed class CharacterEvent {
    data class SelectCharacter(val characterId: Long) : CharacterEvent()
}

@HiltViewModel
class CharacterViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val characterRepository: CharacterRepository,
    private val achievementRepository: AchievementRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(CharacterUiState())
    val uiState: StateFlow<CharacterUiState> = _uiState.asStateFlow()
    
    init {
        loadCharacterData()
    }
    
    fun onEvent(event: CharacterEvent) {
        when (event) {
            is CharacterEvent.SelectCharacter -> selectCharacter(event.characterId)
        }
    }
    
    private fun selectCharacter(characterId: Long) {
        viewModelScope.launch {
            val character = _uiState.value.characters.find { it.id == characterId }
            if (character?.isUnlocked == true) {
                userRepository.updateCurrentCharacter(characterId)
            }
        }
    }
    
    private fun loadCharacterData() {
        combine(
            userRepository.getUser(),
            characterRepository.getAllCharacters(),
            achievementRepository.getProgress()
        ) { user, characters, achievementProgress ->
            Triple(user, characters, achievementProgress)
        }.flatMapLatest { (user, characters, achievementProgress) ->
            val currentCharacterId = user?.currentCharacterId ?: 1L
            characterRepository.getEquippedCustomizations(currentCharacterId).onEach { customizations ->
                val xpProgress = user?.let {
                    val (current, needed) = XpCalculator.xpProgressInCurrentLevel(it.totalXp)
                    Pair(current, needed)
                } ?: Pair(0, 100)
                
                val currentCharacter = characters.find { it.id == currentCharacterId }
                val characterType = mapNameToCharacterType(currentCharacter?.name ?: "Sakura")
                
                val equippedOutfit = customizations
                    .find { it.itemType == ItemType.OUTFIT && it.isEquipped }
                    ?.let { mapToOutfitType(it.itemName) }
                    ?: OutfitType.DEFAULT
                    
                val equippedAccessory = customizations
                    .find { it.itemType == ItemType.ACCESSORY && it.isEquipped }
                    ?.let { mapToAccessoryType(it.itemName) }
                    ?: AccessoryType.NONE
                
                _uiState.value = CharacterUiState(
                    characterName = currentCharacter?.name ?: "Sakura",
                    level = user?.level ?: 1,
                    currentXp = xpProgress.first,
                    xpToNextLevel = xpProgress.second,
                    xpProgress = if (xpProgress.second > 0) xpProgress.first.toFloat() / xpProgress.second.toFloat() else 0f,
                    totalXp = user?.totalXp ?: 0,
                    coins = user?.coins ?: 0,
                    characters = characters.map { it.toUiItem() },
                    currentCharacter = currentCharacter?.toUiItem(),
                    appearance = CharacterAppearance(
                        characterType = characterType,
                        outfit = equippedOutfit,
                        accessory = equippedAccessory
                    ),
                    equippedOutfit = equippedOutfit,
                    equippedAccessory = equippedAccessory,
                    unlockedAchievements = achievementProgress.first,
                    totalAchievements = achievementProgress.second,
                    habitsCompleted = 0,
                    currentStreak = 0,
                    isLoading = false
                )
            }
            flowOf(Unit)
        }.launchIn(viewModelScope)
    }
    
    private fun mapNameToCharacterType(name: String): CharacterType = when (name.lowercase()) {
        "sakura" -> CharacterType.SAKURA
        "luna" -> CharacterType.LUNA
        "mochi" -> CharacterType.MOCHI
        "kira" -> CharacterType.KIRA
        else -> CharacterType.SAKURA
    }
    
    private fun mapToOutfitType(name: String): OutfitType = when (name.lowercase()) {
        "default", "basic" -> OutfitType.DEFAULT
        "casual" -> OutfitType.CASUAL
        "fancy", "formal" -> OutfitType.FANCY
        "sporty", "athletic" -> OutfitType.SPORTY
        "cozy", "comfy" -> OutfitType.COZY
        else -> OutfitType.DEFAULT
    }
    
    private fun mapToAccessoryType(name: String): AccessoryType = when (name.lowercase()) {
        "bow", "ribbon" -> AccessoryType.BOW
        "hat", "cap" -> AccessoryType.HAT
        "glasses", "specs" -> AccessoryType.GLASSES
        "crown", "tiara" -> AccessoryType.CROWN
        "headphones", "earphones" -> AccessoryType.HEADPHONES
        else -> AccessoryType.NONE
    }
    
    private fun Character.toUiItem(): CharacterUiItem = CharacterUiItem(
        id = id,
        name = name,
        isUnlocked = isUnlocked,
        unlockLevel = unlockLevel,
        characterType = mapNameToCharacterType(name)
    )
}
