package com.pixelpocket.app.data.repository

import com.pixelpocket.app.core.database.dao.BudgetDao
import com.pixelpocket.app.core.database.dao.CategoryDao
import com.pixelpocket.app.core.database.dao.TransactionDao
import com.pixelpocket.app.core.database.entity.BudgetEntity
import com.pixelpocket.app.core.database.entity.CategoryEntity
import com.pixelpocket.app.core.database.entity.TransactionEntity
import com.pixelpocket.app.core.util.Constants
import com.pixelpocket.app.domain.model.Budget
import com.pixelpocket.app.domain.model.BudgetPeriod
import com.pixelpocket.app.domain.model.Category
import com.pixelpocket.app.domain.model.Transaction
import com.pixelpocket.app.domain.model.TransactionType
import com.pixelpocket.app.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao,
    private val budgetDao: BudgetDao
) : TransactionRepository {
    
    override fun getAllTransactions(): Flow<List<Transaction>> {
        return combine(
            transactionDao.getAllTransactions(),
            categoryDao.getAllCategories()
        ) { transactions, categories ->
            val categoryMap = categories.associateBy { it.id }
            transactions.map { it.toDomain(categoryMap[it.categoryId]?.toDomain()) }
        }
    }
    
    override fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<Transaction>> {
        return combine(
            transactionDao.getTransactionsByDateRange(startDate, endDate),
            categoryDao.getAllCategories()
        ) { transactions, categories ->
            val categoryMap = categories.associateBy { it.id }
            transactions.map { it.toDomain(categoryMap[it.categoryId]?.toDomain()) }
        }
    }
    
    override suspend fun getTransactionById(id: Long): Transaction? {
        val entity = transactionDao.getTransactionById(id) ?: return null
        val category = entity.categoryId?.let { categoryDao.getCategoryById(it) }
        return entity.toDomain(category?.toDomain())
    }
    
    override fun getTotalIncome(startDate: Long, endDate: Long): Flow<Long> {
        return transactionDao.getTotalIncome(startDate, endDate).map { it ?: 0L }
    }
    
    override fun getTotalExpense(startDate: Long, endDate: Long): Flow<Long> {
        return transactionDao.getTotalExpense(startDate, endDate).map { it ?: 0L }
    }
    
    override fun getTotalIncomeAll(): Flow<Long> {
        return transactionDao.getTotalIncomeAll().map { it ?: 0L }
    }
    
    override fun getTotalExpenseAll(): Flow<Long> {
        return transactionDao.getTotalExpenseAll().map { it ?: 0L }
    }
    
    override fun getBalance(): Flow<Long> {
        return combine(
            getTotalIncomeAll(),
            getTotalExpenseAll()
        ) { income, expense -> income - expense }
    }
    
    override fun getExpenseByCategory(startDate: Long, endDate: Long): Flow<Map<Category, Long>> {
        return combine(
            transactionDao.getExpenseByCategory(startDate, endDate),
            categoryDao.getAllCategories()
        ) { categoryTotals, categories ->
            val categoryMap = categories.associateBy { it.id }
            categoryTotals.mapNotNull { total ->
                val category = total.categoryId?.let { categoryMap[it] }
                category?.toDomain()?.let { it to total.total }
            }.toMap()
        }
    }
    
    override suspend fun addTransaction(transaction: Transaction): Long {
        return transactionDao.insertTransaction(transaction.toEntity())
    }
    
    override suspend fun updateTransaction(transaction: Transaction) {
        transactionDao.updateTransaction(transaction.toEntity())
    }
    
    override suspend fun deleteTransaction(id: Long) {
        transactionDao.deleteTransactionById(id)
    }
    
    override fun getAllCategories(): Flow<List<Category>> {
        return categoryDao.getAllCategories().map { list ->
            list.map { it.toDomain() }
        }
    }
    
    override fun getCategoriesByType(type: TransactionType): Flow<List<Category>> {
        val typeString = when (type) {
            TransactionType.INCOME -> Constants.TransactionType.INCOME
            TransactionType.EXPENSE -> Constants.TransactionType.EXPENSE
        }
        return categoryDao.getCategoriesByType(typeString).map { list ->
            list.map { it.toDomain() }
        }
    }
    
    override suspend fun getCategoryById(id: Long): Category? {
        return categoryDao.getCategoryById(id)?.toDomain()
    }
    
    override suspend fun addCategory(category: Category): Long {
        return categoryDao.insertCategory(category.toEntity())
    }
    
    override suspend fun updateCategory(category: Category) {
        categoryDao.updateCategory(category.toEntity())
    }
    
    override suspend fun deleteCategory(category: Category) {
        categoryDao.deleteCategory(category.toEntity())
    }
    
    override fun getAllBudgets(): Flow<List<Budget>> {
        return combine(
            budgetDao.getAllBudgets(),
            categoryDao.getAllCategories()
        ) { budgets, categories ->
            val categoryMap = categories.associateBy { it.id }
            budgets.map { it.toDomain(categoryMap[it.categoryId]?.toDomain()) }
        }
    }
    
    override fun getBudgetByCategory(categoryId: Long): Flow<Budget?> {
        return combine(
            budgetDao.getBudgetByCategory(categoryId),
            categoryDao.getAllCategories()
        ) { budget, categories ->
            val categoryMap = categories.associateBy { it.id }
            budget?.toDomain(categoryMap[budget.categoryId]?.toDomain())
        }
    }
    
    override suspend fun addBudget(budget: Budget): Long {
        return budgetDao.insertBudget(budget.toEntity())
    }
    
    override suspend fun updateBudget(budget: Budget) {
        budgetDao.updateBudget(budget.toEntity())
    }
    
    override suspend fun deleteBudget(categoryId: Long) {
        budgetDao.deleteBudgetByCategory(categoryId)
    }
    
    override fun getBudgetsWithSpent(startDate: Long, endDate: Long): Flow<List<Budget>> {
        return combine(
            budgetDao.getAllBudgets(),
            categoryDao.getAllCategories(),
            transactionDao.getExpenseByCategory(startDate, endDate)
        ) { budgets, categories, expenses ->
            val categoryMap = categories.associateBy { it.id }
            val expenseMap = expenses.associate { it.categoryId to it.total }
            
            budgets.map { budget ->
                budget.toDomain(
                    category = categoryMap[budget.categoryId]?.toDomain(),
                    spent = expenseMap[budget.categoryId] ?: 0L
                )
            }
        }
    }
    
    private fun TransactionEntity.toDomain(category: Category?): Transaction = Transaction(
        id = id,
        amount = amount,
        type = if (type == Constants.TransactionType.INCOME) TransactionType.INCOME else TransactionType.EXPENSE,
        categoryId = categoryId,
        category = category,
        description = description,
        date = date,
        createdAt = createdAt
    )
    
    private fun Transaction.toEntity(): TransactionEntity = TransactionEntity(
        id = id,
        amount = amount,
        type = when (type) {
            TransactionType.INCOME -> Constants.TransactionType.INCOME
            TransactionType.EXPENSE -> Constants.TransactionType.EXPENSE
        },
        categoryId = categoryId,
        description = description,
        date = date,
        createdAt = createdAt
    )
    
    private fun CategoryEntity.toDomain(): Category = Category(
        id = id,
        name = name,
        icon = icon,
        color = color,
        type = if (type == Constants.TransactionType.INCOME) TransactionType.INCOME else TransactionType.EXPENSE,
        isDefault = isDefault
    )
    
    private fun Category.toEntity(): CategoryEntity = CategoryEntity(
        id = id,
        name = name,
        icon = icon,
        color = color,
        type = when (type) {
            TransactionType.INCOME -> Constants.TransactionType.INCOME
            TransactionType.EXPENSE -> Constants.TransactionType.EXPENSE
        },
        isDefault = isDefault
    )
    
    private fun BudgetEntity.toDomain(category: Category?, spent: Long = 0L): Budget = Budget(
        id = id,
        categoryId = categoryId,
        category = category,
        amount = amount,
        period = if (period == Constants.BudgetPeriod.WEEKLY) BudgetPeriod.WEEKLY else BudgetPeriod.MONTHLY,
        startDate = startDate,
        spent = spent
    )
    
    private fun Budget.toEntity(): BudgetEntity = BudgetEntity(
        id = id,
        categoryId = categoryId,
        amount = amount,
        period = when (period) {
            BudgetPeriod.WEEKLY -> Constants.BudgetPeriod.WEEKLY
            BudgetPeriod.MONTHLY -> Constants.BudgetPeriod.MONTHLY
        },
        startDate = startDate
    )
}
