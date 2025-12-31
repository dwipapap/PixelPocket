package com.pixelpocket.app.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.pixelpocket.app.core.database.entity.WishlistItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WishlistDao {
    
    @Query("SELECT * FROM wishlist_items WHERE isCompleted = 0 ORDER BY priority ASC, createdAt DESC")
    fun getActiveWishlistItems(): Flow<List<WishlistItemEntity>>
    
    @Query("SELECT * FROM wishlist_items WHERE isCompleted = 1 ORDER BY createdAt DESC")
    fun getCompletedWishlistItems(): Flow<List<WishlistItemEntity>>
    
    @Query("SELECT * FROM wishlist_items ORDER BY priority ASC, createdAt DESC")
    fun getAllWishlistItems(): Flow<List<WishlistItemEntity>>
    
    @Query("SELECT * FROM wishlist_items WHERE id = :id")
    suspend fun getWishlistItemById(id: Long): WishlistItemEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWishlistItem(item: WishlistItemEntity): Long
    
    @Update
    suspend fun updateWishlistItem(item: WishlistItemEntity)
    
    @Delete
    suspend fun deleteWishlistItem(item: WishlistItemEntity)
    
    @Query("UPDATE wishlist_items SET savedAmount = savedAmount + :amount WHERE id = :id")
    suspend fun addSavings(id: Long, amount: Long)
    
    @Query("UPDATE wishlist_items SET isCompleted = 1 WHERE id = :id")
    suspend fun markAsCompleted(id: Long)
}
