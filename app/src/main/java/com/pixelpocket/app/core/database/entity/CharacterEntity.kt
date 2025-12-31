package com.pixelpocket.app.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "characters")
data class CharacterEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val spriteAssetPath: String,
    val isUnlocked: Boolean = false,
    val unlockLevel: Int = 1
)
