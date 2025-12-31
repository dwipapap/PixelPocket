package com.pixelpocket.app.domain.model

data class Character(
    val id: Long = 0,
    val name: String,
    val spriteAssetPath: String,
    val isUnlocked: Boolean = false,
    val unlockLevel: Int = 1,
    val customizations: List<Customization> = emptyList()
)

data class Customization(
    val id: Long = 0,
    val characterId: Long,
    val itemType: ItemType,
    val itemName: String,
    val itemAssetPath: String,
    val isEquipped: Boolean = false,
    val unlockLevel: Int = 1,
    val isUnlocked: Boolean = false
)

enum class ItemType {
    OUTFIT, ACCESSORY, BACKGROUND
}
