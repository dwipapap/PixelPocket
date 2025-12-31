package com.pixelpocket.app.domain.repository

import com.pixelpocket.app.domain.model.WishlistItem
import kotlinx.coroutines.flow.Flow

interface WishlistRepository {
    fun getActiveWishlistItems(): Flow<List<WishlistItem>>
    fun getCompletedWishlistItems(): Flow<List<WishlistItem>>
    fun getAllWishlistItems(): Flow<List<WishlistItem>>
    suspend fun getWishlistItemById(id: Long): WishlistItem?
    suspend fun addWishlistItem(item: WishlistItem): Long
    suspend fun updateWishlistItem(item: WishlistItem)
    suspend fun deleteWishlistItem(item: WishlistItem)
    suspend fun addSavings(id: Long, amount: Long)
    suspend fun markAsCompleted(id: Long)
}
