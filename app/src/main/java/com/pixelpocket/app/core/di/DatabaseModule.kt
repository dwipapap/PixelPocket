package com.pixelpocket.app.core.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.pixelpocket.app.core.database.PixelPocketDatabase
import com.pixelpocket.app.core.database.dao.AchievementDao
import com.pixelpocket.app.core.database.dao.BudgetDao
import com.pixelpocket.app.core.database.dao.CategoryDao
import com.pixelpocket.app.core.database.dao.CharacterDao
import com.pixelpocket.app.core.database.dao.HabitDao
import com.pixelpocket.app.core.database.dao.TransactionDao
import com.pixelpocket.app.core.database.dao.UserDao
import com.pixelpocket.app.core.database.dao.WishlistDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PixelPocketDatabase {
        return Room.databaseBuilder(
            context,
            PixelPocketDatabase::class.java,
            PixelPocketDatabase.DATABASE_NAME
        )
        .addCallback(object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                insertDefaultCategories(db)
                insertDefaultCharacters(db)
                insertDefaultAchievements(db)
            }
        })
        .build()
    }
    
    private fun insertDefaultCategories(db: SupportSQLiteDatabase) {
        val categories = listOf(
            Triple("Salary", "💰", "INCOME"),
            Triple("Gift/Bonus", "🎁", "INCOME"),
            Triple("Food & Drinks", "🍔", "EXPENSE"),
            Triple("Transportation", "🚗", "EXPENSE"),
            Triple("Shopping", "🛒", "EXPENSE"),
            Triple("Entertainment", "🎬", "EXPENSE"),
            Triple("Bills & Utilities", "💡", "EXPENSE"),
            Triple("Healthcare", "🏥", "EXPENSE"),
            Triple("Education", "📚", "EXPENSE"),
            Triple("Personal Care", "💄", "EXPENSE"),
            Triple("Housing", "🏠", "EXPENSE"),
            Triple("Others", "❓", "EXPENSE")
        )
        
        categories.forEachIndexed { index, (name, icon, type) ->
            db.execSQL(
                """
                INSERT INTO categories (id, name, icon, color, type, isDefault) 
                VALUES (${index + 1}, '$name', '$icon', '#FFADD8E6', '$type', 1)
                """.trimIndent()
            )
        }
    }
    
    private fun insertDefaultCharacters(db: SupportSQLiteDatabase) {
        val characters = listOf(
            Triple("Sakura", "characters/sakura.png", 1),
            Triple("Luna", "characters/luna.png", 5),
            Triple("Mika", "characters/mika.png", 10),
            Triple("Yuki", "characters/yuki.png", 15),
            Triple("Hana", "characters/hana.png", 20)
        )
        
        characters.forEachIndexed { index, (name, path, unlockLevel) ->
            val isUnlocked = if (index == 0) 1 else 0
            db.execSQL(
                """
                INSERT INTO characters (id, name, spriteAssetPath, isUnlocked, unlockLevel) 
                VALUES (${index + 1}, '$name', '$path', $isUnlocked, $unlockLevel)
                """.trimIndent()
            )
        }
    }
    
    private fun insertDefaultAchievements(db: SupportSQLiteDatabase) {
        val achievements = listOf(
            listOf("First Step", "Complete your first habit", "achievements/first_step.png", "HABIT_COMPLETE_1", 50),
            listOf("Saver", "Add your first wishlist item", "achievements/saver.png", "WISHLIST_ADD_1", 30),
            listOf("Week Warrior", "Achieve 7-day streak", "achievements/week_warrior.png", "STREAK_7", 100),
            listOf("Budget Master", "Stay under budget for a week", "achievements/budget_master.png", "BUDGET_WEEK", 200),
            listOf("Dream Buyer", "Complete a wishlist item", "achievements/dream_buyer.png", "WISHLIST_COMPLETE_1", 150),
            listOf("Habit Champion", "Complete 100 habits", "achievements/habit_champion.png", "HABIT_COMPLETE_100", 500),
            listOf("Level 10", "Reach level 10", "achievements/level_10.png", "LEVEL_10", 300),
            listOf("Money Tracker", "Record 50 transactions", "achievements/money_tracker.png", "TRANSACTION_50", 100),
            listOf("Streak Master", "Achieve 30-day streak", "achievements/streak_master.png", "STREAK_30", 500),
            listOf("Level 25", "Reach level 25", "achievements/level_25.png", "LEVEL_25", 750)
        )
        
        achievements.forEachIndexed { index, data ->
            db.execSQL(
                """
                INSERT INTO achievements (id, name, description, iconAssetPath, requirement, xpReward, isUnlocked, unlockedAt) 
                VALUES (${index + 1}, '${data[0]}', '${data[1]}', '${data[2]}', '${data[3]}', ${data[4]}, 0, NULL)
                """.trimIndent()
            )
        }
    }
    
    @Provides
    @Singleton
    fun provideUserDao(database: PixelPocketDatabase): UserDao = database.userDao()
    
    @Provides
    @Singleton
    fun provideCharacterDao(database: PixelPocketDatabase): CharacterDao = database.characterDao()
    
    @Provides
    @Singleton
    fun provideCategoryDao(database: PixelPocketDatabase): CategoryDao = database.categoryDao()
    
    @Provides
    @Singleton
    fun provideTransactionDao(database: PixelPocketDatabase): TransactionDao = database.transactionDao()
    
    @Provides
    @Singleton
    fun provideBudgetDao(database: PixelPocketDatabase): BudgetDao = database.budgetDao()
    
    @Provides
    @Singleton
    fun provideWishlistDao(database: PixelPocketDatabase): WishlistDao = database.wishlistDao()
    
    @Provides
    @Singleton
    fun provideHabitDao(database: PixelPocketDatabase): HabitDao = database.habitDao()
    
    @Provides
    @Singleton
    fun provideAchievementDao(database: PixelPocketDatabase): AchievementDao = database.achievementDao()
}
