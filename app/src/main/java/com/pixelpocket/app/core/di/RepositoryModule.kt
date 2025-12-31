package com.pixelpocket.app.core.di

import com.pixelpocket.app.core.database.dao.AchievementDao
import com.pixelpocket.app.core.database.dao.BudgetDao
import com.pixelpocket.app.core.database.dao.CategoryDao
import com.pixelpocket.app.core.database.dao.CharacterDao
import com.pixelpocket.app.core.database.dao.HabitDao
import com.pixelpocket.app.core.database.dao.TransactionDao
import com.pixelpocket.app.core.database.dao.UserDao
import com.pixelpocket.app.core.database.dao.WishlistDao
import com.pixelpocket.app.data.repository.AchievementRepositoryImpl
import com.pixelpocket.app.data.repository.CharacterRepositoryImpl
import com.pixelpocket.app.data.repository.HabitRepositoryImpl
import com.pixelpocket.app.data.repository.TransactionRepositoryImpl
import com.pixelpocket.app.data.repository.UserRepositoryImpl
import com.pixelpocket.app.data.repository.WishlistRepositoryImpl
import com.pixelpocket.app.domain.repository.AchievementRepository
import com.pixelpocket.app.domain.repository.CharacterRepository
import com.pixelpocket.app.domain.repository.HabitRepository
import com.pixelpocket.app.domain.repository.TransactionRepository
import com.pixelpocket.app.domain.repository.UserRepository
import com.pixelpocket.app.domain.repository.UserPreferencesRepository
import com.pixelpocket.app.domain.repository.WishlistRepository
import com.pixelpocket.app.data.repository.UserPreferencesRepositoryImpl
import android.content.Context
import dagger.Module
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    
    @Provides
    @Singleton
    fun provideUserRepository(userDao: UserDao): UserRepository {
        return UserRepositoryImpl(userDao)
    }
    
    @Provides
    @Singleton
    fun provideCharacterRepository(characterDao: CharacterDao): CharacterRepository {
        return CharacterRepositoryImpl(characterDao)
    }
    
    @Provides
    @Singleton
    fun provideTransactionRepository(
        transactionDao: TransactionDao,
        categoryDao: CategoryDao,
        budgetDao: BudgetDao
    ): TransactionRepository {
        return TransactionRepositoryImpl(transactionDao, categoryDao, budgetDao)
    }
    
    @Provides
    @Singleton
    fun provideWishlistRepository(wishlistDao: WishlistDao): WishlistRepository {
        return WishlistRepositoryImpl(wishlistDao)
    }
    
    @Provides
    @Singleton
    fun provideHabitRepository(habitDao: HabitDao): HabitRepository {
        return HabitRepositoryImpl(habitDao)
    }
    
    @Provides
    @Singleton
    fun provideAchievementRepository(achievementDao: AchievementDao): AchievementRepository {
        return AchievementRepositoryImpl(achievementDao)
    }
    
    @Provides
    @Singleton
    fun provideUserPreferencesRepository(
        @ApplicationContext context: Context
    ): UserPreferencesRepository {
        return UserPreferencesRepositoryImpl(context)
    }
}
