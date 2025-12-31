package com.pixelpocket.app.domain.repository

import com.pixelpocket.app.domain.model.Budget
import com.pixelpocket.app.domain.model.Category
import com.pixelpocket.app.domain.model.Transaction
import com.pixelpocket.app.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun getAllTransactions(): Flow<List<Transaction>>
    fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<Transaction>>
    suspend fun getTransactionById(id: Long): Transaction?
    fun getTotalIncome(startDate: Long, endDate: Long): Flow<Long>
    fun getTotalExpense(startDate: Long, endDate: Long): Flow<Long>
    fun getTotalIncomeAll(): Flow<Long>
    fun getTotalExpenseAll(): Flow<Long>
    fun getBalance(): Flow<Long>
    fun getExpenseByCategory(startDate: Long, endDate: Long): Flow<Map<Category, Long>>
    suspend fun addTransaction(transaction: Transaction): Long
    suspend fun updateTransaction(transaction: Transaction)
    suspend fun deleteTransaction(id: Long)
    
    fun getAllCategories(): Flow<List<Category>>
    fun getCategoriesByType(type: TransactionType): Flow<List<Category>>
    suspend fun getCategoryById(id: Long): Category?
    suspend fun addCategory(category: Category): Long
    suspend fun updateCategory(category: Category)
    suspend fun deleteCategory(category: Category)
    
    fun getAllBudgets(): Flow<List<Budget>>
    fun getBudgetByCategory(categoryId: Long): Flow<Budget?>
    suspend fun addBudget(budget: Budget): Long
    suspend fun updateBudget(budget: Budget)
    suspend fun deleteBudget(categoryId: Long)
    fun getBudgetsWithSpent(startDate: Long, endDate: Long): Flow<List<Budget>>
}
