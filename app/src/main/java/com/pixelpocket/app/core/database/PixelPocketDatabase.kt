package com.pixelpocket.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.pixelpocket.app.core.database.converter.Converters
import com.pixelpocket.app.core.database.dao.AchievementDao
import com.pixelpocket.app.core.database.dao.BudgetDao
import com.pixelpocket.app.core.database.dao.CategoryDao
import com.pixelpocket.app.core.database.dao.CharacterDao
import com.pixelpocket.app.core.database.dao.HabitDao
import com.pixelpocket.app.core.database.dao.TransactionDao
import com.pixelpocket.app.core.database.dao.UserDao
import com.pixelpocket.app.core.database.dao.WishlistDao
import com.pixelpocket.app.core.database.entity.AchievementEntity
import com.pixelpocket.app.core.database.entity.BudgetEntity
import com.pixelpocket.app.core.database.entity.CategoryEntity
import com.pixelpocket.app.core.database.entity.CharacterEntity
import com.pixelpocket.app.core.database.entity.CustomizationEntity
import com.pixelpocket.app.core.database.entity.HabitCompletionEntity
import com.pixelpocket.app.core.database.entity.HabitEntity
import com.pixelpocket.app.core.database.entity.TransactionEntity
import com.pixelpocket.app.core.database.entity.UserEntity
import com.pixelpocket.app.core.database.entity.WishlistItemEntity

@Database(
    entities = [
        UserEntity::class,
        CharacterEntity::class,
        CustomizationEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        BudgetEntity::class,
        WishlistItemEntity::class,
        HabitEntity::class,
        HabitCompletionEntity::class,
        AchievementEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class PixelPocketDatabase : RoomDatabase() {
    
    abstract fun userDao(): UserDao
    abstract fun characterDao(): CharacterDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao
    abstract fun wishlistDao(): WishlistDao
    abstract fun habitDao(): HabitDao
    abstract fun achievementDao(): AchievementDao
    
    companion object {
        const val DATABASE_NAME = "pixelpocket_database"
    }
}
