package com.pixelpocket.app.presentation.screens.character

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelpocket.app.domain.model.Customization
import com.pixelpocket.app.domain.model.ItemType
import com.pixelpocket.app.domain.repository.CharacterRepository
import com.pixelpocket.app.domain.repository.UserRepository
import com.pixelpocket.app.presentation.components.character.AccessoryType
import com.pixelpocket.app.presentation.components.character.CharacterAppearance
import com.pixelpocket.app.presentation.components.character.CharacterType
import com.pixelpocket.app.presentation.components.character.OutfitType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CustomizationItem(
    val id: Long,
    val name: String,
    val itemType: ItemType,
    val isEquipped: Boolean,
    val isUnlocked: Boolean,
    val unlockLevel: Int,
    val price: Int = 0,
    val outfitType: OutfitType? = null,
    val accessoryType: AccessoryType? = null
)

data class CustomizationUiState(
    val characterName: String = "Sakura",
    val characterType: CharacterType = CharacterType.SAKURA,
    val currentAppearance: CharacterAppearance = CharacterAppearance(),
    val previewAppearance: CharacterAppearance = CharacterAppearance(),
    val userLevel: Int = 1,
    val userCoins: Int = 0,
    val outfits: List<CustomizationItem> = emptyList(),
    val accessories: List<CustomizationItem> = emptyList(),
    val selectedTab: CustomizationTab = CustomizationTab.OUTFITS,
    val isLoading: Boolean = true,
    val showPurchaseDialog: Boolean = false,
    val itemToPurchase: CustomizationItem? = null
)

enum class CustomizationTab {
    OUTFITS, ACCESSORIES
}

sealed class CustomizationEvent {
    data class SelectTab(val tab: CustomizationTab) : CustomizationEvent()
    data class PreviewItem(val item: CustomizationItem) : CustomizationEvent()
    data class EquipItem(val item: CustomizationItem) : CustomizationEvent()
    data class PurchaseItem(val item: CustomizationItem) : CustomizationEvent()
    data object ConfirmPurchase : CustomizationEvent()
    data object DismissPurchaseDialog : CustomizationEvent()
    data object ResetPreview : CustomizationEvent()
}

sealed class CustomizationEffect {
    data class ShowMessage(val message: String) : CustomizationEffect()
    data object ItemEquipped : CustomizationEffect()
    data object ItemPurchased : CustomizationEffect()
    data object InsufficientCoins : CustomizationEffect()
}

@HiltViewModel
class CustomizationViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val characterRepository: CharacterRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(CustomizationUiState())
    val uiState: StateFlow<CustomizationUiState> = _uiState.asStateFlow()
    
    private val _effects = MutableSharedFlow<CustomizationEffect>()
    val effects: SharedFlow<CustomizationEffect> = _effects.asSharedFlow()
    
    private var currentCharacterId: Long = 1L
    
    init {
        loadData()
    }
    
    fun onEvent(event: CustomizationEvent) {
        when (event) {
            is CustomizationEvent.SelectTab -> selectTab(event.tab)
            is CustomizationEvent.PreviewItem -> previewItem(event.item)
            is CustomizationEvent.EquipItem -> equipItem(event.item)
            is CustomizationEvent.PurchaseItem -> showPurchaseDialog(event.item)
            is CustomizationEvent.ConfirmPurchase -> confirmPurchase()
            is CustomizationEvent.DismissPurchaseDialog -> dismissPurchaseDialog()
            is CustomizationEvent.ResetPreview -> resetPreview()
        }
    }
    
    private fun loadData() {
        combine(
            userRepository.getUser(),
            characterRepository.getAllCharacters()
        ) { user, characters ->
            Pair(user, characters)
        }.onEach { (user, characters) ->
            currentCharacterId = user?.currentCharacterId ?: 1L
            val currentCharacter = characters.find { it.id == currentCharacterId }
            val characterType = mapNameToCharacterType(currentCharacter?.name ?: "Sakura")
            
            characterRepository.getCustomizationsForCharacter(currentCharacterId)
                .onEach { customizations ->
                    val equippedOutfit = customizations
                        .find { it.itemType == ItemType.OUTFIT && it.isEquipped }
                        ?.let { mapToOutfitType(it.itemName) }
                        ?: OutfitType.DEFAULT
                    
                    val equippedAccessory = customizations
                        .find { it.itemType == ItemType.ACCESSORY && it.isEquipped }
                        ?.let { mapToAccessoryType(it.itemName) }
                        ?: AccessoryType.NONE
                    
                    val appearance = CharacterAppearance(
                        characterType = characterType,
                        outfit = equippedOutfit,
                        accessory = equippedAccessory
                    )
                    
                    val outfits = buildOutfitsList(customizations, user?.level ?: 1)
                    val accessories = buildAccessoriesList(customizations, user?.level ?: 1)
                    
                    _uiState.value = CustomizationUiState(
                        characterName = currentCharacter?.name ?: "Sakura",
                        characterType = characterType,
                        currentAppearance = appearance,
                        previewAppearance = appearance,
                        userLevel = user?.level ?: 1,
                        userCoins = user?.coins ?: 0,
                        outfits = outfits,
                        accessories = accessories,
                        isLoading = false
                    )
                }.launchIn(viewModelScope)
        }.launchIn(viewModelScope)
    }
    
    private fun buildOutfitsList(
        customizations: List<Customization>,
        userLevel: Int
    ): List<CustomizationItem> {
        val existingOutfits = customizations
            .filter { it.itemType == ItemType.OUTFIT }
            .map { it.toCustomizationItem() }
        
        val defaultOutfits = OutfitType.entries.mapNotNull { outfit ->
            val exists = existingOutfits.any { it.outfitType == outfit }
            if (!exists) {
                CustomizationItem(
                    id = -outfit.ordinal.toLong(),
                    name = outfit.name.lowercase().replaceFirstChar { it.uppercase() },
                    itemType = ItemType.OUTFIT,
                    isEquipped = outfit == OutfitType.DEFAULT,
                    isUnlocked = outfit == OutfitType.DEFAULT || getOutfitUnlockLevel(outfit) <= userLevel,
                    unlockLevel = getOutfitUnlockLevel(outfit),
                    price = getOutfitPrice(outfit),
                    outfitType = outfit
                )
            } else null
        }
        
        return (existingOutfits + defaultOutfits).sortedBy { it.unlockLevel }
    }
    
    private fun buildAccessoriesList(
        customizations: List<Customization>,
        userLevel: Int
    ): List<CustomizationItem> {
        val existingAccessories = customizations
            .filter { it.itemType == ItemType.ACCESSORY }
            .map { it.toCustomizationItem() }
        
        val defaultAccessories = AccessoryType.entries.filter { it != AccessoryType.NONE }.mapNotNull { accessory ->
            val exists = existingAccessories.any { it.accessoryType == accessory }
            if (!exists) {
                CustomizationItem(
                    id = -(accessory.ordinal.toLong() + 100),
                    name = accessory.name.lowercase().replaceFirstChar { it.uppercase() },
                    itemType = ItemType.ACCESSORY,
                    isEquipped = false,
                    isUnlocked = getAccessoryUnlockLevel(accessory) <= userLevel,
                    unlockLevel = getAccessoryUnlockLevel(accessory),
                    price = getAccessoryPrice(accessory),
                    accessoryType = accessory
                )
            } else null
        }
        
        return (existingAccessories + defaultAccessories).sortedBy { it.unlockLevel }
    }
    
    private fun selectTab(tab: CustomizationTab) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
    }
    
    private fun previewItem(item: CustomizationItem) {
        val currentPreview = _uiState.value.previewAppearance
        val newPreview = when (item.itemType) {
            ItemType.OUTFIT -> currentPreview.copy(
                outfit = item.outfitType ?: mapToOutfitType(item.name)
            )
            ItemType.ACCESSORY -> currentPreview.copy(
                accessory = item.accessoryType ?: mapToAccessoryType(item.name)
            )
            ItemType.BACKGROUND -> currentPreview
        }
        _uiState.value = _uiState.value.copy(previewAppearance = newPreview)
    }
    
    private fun equipItem(item: CustomizationItem) {
        if (!item.isUnlocked) {
            viewModelScope.launch {
                _effects.emit(CustomizationEffect.ShowMessage("Unlock at level ${item.unlockLevel}"))
            }
            return
        }
        
        viewModelScope.launch {
            if (item.id > 0) {
                characterRepository.equipItem(
                    characterId = currentCharacterId,
                    customizationId = item.id,
                    itemType = item.itemType.name
                )
            }
            
            val currentAppearance = _uiState.value.currentAppearance
            val newAppearance = when (item.itemType) {
                ItemType.OUTFIT -> currentAppearance.copy(
                    outfit = item.outfitType ?: mapToOutfitType(item.name)
                )
                ItemType.ACCESSORY -> currentAppearance.copy(
                    accessory = item.accessoryType ?: mapToAccessoryType(item.name)
                )
                ItemType.BACKGROUND -> currentAppearance
            }
            
            _uiState.value = _uiState.value.copy(
                currentAppearance = newAppearance,
                previewAppearance = newAppearance
            )
            
            _effects.emit(CustomizationEffect.ItemEquipped)
        }
    }
    
    private fun showPurchaseDialog(item: CustomizationItem) {
        _uiState.value = _uiState.value.copy(
            showPurchaseDialog = true,
            itemToPurchase = item
        )
    }
    
    private fun dismissPurchaseDialog() {
        _uiState.value = _uiState.value.copy(
            showPurchaseDialog = false,
            itemToPurchase = null
        )
    }
    
    private fun confirmPurchase() {
        val item = _uiState.value.itemToPurchase ?: return
        val currentCoins = _uiState.value.userCoins
        
        if (currentCoins < item.price) {
            viewModelScope.launch {
                _effects.emit(CustomizationEffect.InsufficientCoins)
            }
            dismissPurchaseDialog()
            return
        }
        
        viewModelScope.launch {
            userRepository.addCoins(-item.price)
            
            if (item.id > 0) {
                characterRepository.unlockCustomization(item.id)
            }
            
            _effects.emit(CustomizationEffect.ItemPurchased)
            dismissPurchaseDialog()
        }
    }
    
    private fun resetPreview() {
        _uiState.value = _uiState.value.copy(
            previewAppearance = _uiState.value.currentAppearance
        )
    }
    
    private fun Customization.toCustomizationItem(): CustomizationItem = CustomizationItem(
        id = id,
        name = itemName,
        itemType = itemType,
        isEquipped = isEquipped,
        isUnlocked = isUnlocked,
        unlockLevel = unlockLevel,
        price = 0,
        outfitType = if (itemType == ItemType.OUTFIT) mapToOutfitType(itemName) else null,
        accessoryType = if (itemType == ItemType.ACCESSORY) mapToAccessoryType(itemName) else null
    )
    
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
    
    private fun getOutfitUnlockLevel(outfit: OutfitType): Int = when (outfit) {
        OutfitType.DEFAULT -> 1
        OutfitType.CASUAL -> 2
        OutfitType.SPORTY -> 5
        OutfitType.COZY -> 8
        OutfitType.FANCY -> 12
    }
    
    private fun getOutfitPrice(outfit: OutfitType): Int = when (outfit) {
        OutfitType.DEFAULT -> 0
        OutfitType.CASUAL -> 50
        OutfitType.SPORTY -> 100
        OutfitType.COZY -> 150
        OutfitType.FANCY -> 250
    }
    
    private fun getAccessoryUnlockLevel(accessory: AccessoryType): Int = when (accessory) {
        AccessoryType.NONE -> 1
        AccessoryType.BOW -> 3
        AccessoryType.GLASSES -> 5
        AccessoryType.HAT -> 7
        AccessoryType.HEADPHONES -> 10
        AccessoryType.CROWN -> 15
    }
    
    private fun getAccessoryPrice(accessory: AccessoryType): Int = when (accessory) {
        AccessoryType.NONE -> 0
        AccessoryType.BOW -> 75
        AccessoryType.GLASSES -> 100
        AccessoryType.HAT -> 125
        AccessoryType.HEADPHONES -> 175
        AccessoryType.CROWN -> 300
    }
}
