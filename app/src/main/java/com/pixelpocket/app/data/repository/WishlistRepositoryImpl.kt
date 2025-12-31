package com.pixelpocket.app.data.repository

import com.pixelpocket.app.core.database.dao.WishlistDao
import com.pixelpocket.app.core.database.entity.WishlistItemEntity
import com.pixelpocket.app.core.util.Constants
import com.pixelpocket.app.domain.model.Priority
import com.pixelpocket.app.domain.model.WishlistItem
import com.pixelpocket.app.domain.repository.WishlistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class WishlistRepositoryImpl @Inject constructor(
    private val wishlistDao: WishlistDao
) : WishlistRepository {
    
    override fun getActiveWishlistItems(): Flow<List<WishlistItem>> {
        return wishlistDao.getActiveWishlistItems().map { list ->
            list.map { it.toDomain() }
        }
    }
    
    override fun getCompletedWishlistItems(): Flow<List<WishlistItem>> {
        return wishlistDao.getCompletedWishlistItems().map { list ->
            list.map { it.toDomain() }
        }
    }
    
    override fun getAllWishlistItems(): Flow<List<WishlistItem>> {
        return wishlistDao.getAllWishlistItems().map { list ->
            list.map { it.toDomain() }
        }
    }
    
    override suspend fun getWishlistItemById(id: Long): WishlistItem? {
        return wishlistDao.getWishlistItemById(id)?.toDomain()
    }
    
    override suspend fun addWishlistItem(item: WishlistItem): Long {
        return wishlistDao.insertWishlistItem(item.toEntity())
    }
    
    override suspend fun updateWishlistItem(item: WishlistItem) {
        wishlistDao.updateWishlistItem(item.toEntity())
    }
    
    override suspend fun deleteWishlistItem(item: WishlistItem) {
        wishlistDao.deleteWishlistItem(item.toEntity())
    }
    
    override suspend fun addSavings(id: Long, amount: Long) {
        wishlistDao.addSavings(id, amount)
    }
    
    override suspend fun markAsCompleted(id: Long) {
        wishlistDao.markAsCompleted(id)
    }
    
    private fun WishlistItemEntity.toDomain(): WishlistItem = WishlistItem(
        id = id,
        name = name,
        targetAmount = targetAmount,
        savedAmount = savedAmount,
        priority = Priority.valueOf(priority),
        imageUrl = imageUrl,
        notes = notes,
        targetDate = targetDate,
        isCompleted = isCompleted,
        createdAt = createdAt
    )
    
    private fun WishlistItem.toEntity(): WishlistItemEntity = WishlistItemEntity(
        id = id,
        name = name,
        targetAmount = targetAmount,
        savedAmount = savedAmount,
        priority = priority.name,
        imageUrl = imageUrl,
        notes = notes,
        targetDate = targetDate,
        isCompleted = isCompleted,
        createdAt = createdAt
    )
}
