package com.pixelpocket.app.presentation.screens.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelpocket.app.domain.model.Budget
import com.pixelpocket.app.domain.model.BudgetPeriod
import com.pixelpocket.app.domain.model.Category
import com.pixelpocket.app.domain.model.TransactionType
import com.pixelpocket.app.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject

data class BudgetWithProgress(
    val budget: Budget,
    val category: Category,
    val spent: Long,
    val remaining: Long,
    val progress: Float,
    val isOverBudget: Boolean
)

data class BudgetState(
    val budgets: List<BudgetWithProgress> = emptyList(),
    val expenseCategories: List<Category> = emptyList(),
    val totalBudget: Long = 0,
    val totalSpent: Long = 0,
    val isLoading: Boolean = true,
    val showAddDialog: Boolean = false,
    val showEditDialog: Boolean = false,
    val editingBudget: BudgetWithProgress? = null,
    val dialogAmount: String = "",
    val dialogCategoryId: Long? = null,
    val dialogError: String? = null,
    val error: String? = null
)

sealed class BudgetEvent {
    object LoadBudgets : BudgetEvent()
    object ShowAddDialog : BudgetEvent()
    object HideAddDialog : BudgetEvent()
    data class ShowEditDialog(val budget: BudgetWithProgress) : BudgetEvent()
    object HideEditDialog : BudgetEvent()
    data class SetDialogAmount(val amount: String) : BudgetEvent()
    data class SetDialogCategory(val categoryId: Long) : BudgetEvent()
    object SaveBudget : BudgetEvent()
    object UpdateBudget : BudgetEvent()
    data class DeleteBudget(val categoryId: Long) : BudgetEvent()
    object ClearError : BudgetEvent()
}

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
) : ViewModel() {
    
    private val _state = MutableStateFlow(BudgetState())
    val state: StateFlow<BudgetState> = _state.asStateFlow()
    
    init {
        loadBudgets()
        loadExpenseCategories()
    }
    
    fun onEvent(event: BudgetEvent) {
        when (event) {
            is BudgetEvent.LoadBudgets -> loadBudgets()
            is BudgetEvent.ShowAddDialog -> {
                _state.update { 
                    it.copy(
                        showAddDialog = true, 
                        dialogAmount = "", 
                        dialogCategoryId = null,
                        dialogError = null
                    ) 
                }
            }
            is BudgetEvent.HideAddDialog -> {
                _state.update { it.copy(showAddDialog = false) }
            }
            is BudgetEvent.ShowEditDialog -> {
                _state.update { 
                    it.copy(
                        showEditDialog = true,
                        editingBudget = event.budget,
                        dialogAmount = (event.budget.budget.amount / 100.0).toString(),
                        dialogCategoryId = event.budget.category.id,
                        dialogError = null
                    ) 
                }
            }
            is BudgetEvent.HideEditDialog -> {
                _state.update { it.copy(showEditDialog = false, editingBudget = null) }
            }
            is BudgetEvent.SetDialogAmount -> {
                _state.update { it.copy(dialogAmount = event.amount, dialogError = null) }
            }
            is BudgetEvent.SetDialogCategory -> {
                _state.update { it.copy(dialogCategoryId = event.categoryId, dialogError = null) }
            }
            is BudgetEvent.SaveBudget -> saveBudget()
            is BudgetEvent.UpdateBudget -> updateBudget()
            is BudgetEvent.DeleteBudget -> deleteBudget(event.categoryId)
            is BudgetEvent.ClearError -> {
                _state.update { it.copy(error = null) }
            }
        }
    }
    
    private fun loadBudgets() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            
            val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            val startOfMonth = LocalDate(now.year, now.monthNumber, 1)
            val endOfMonth = if (now.monthNumber == 12) {
                LocalDate(now.year + 1, 1, 1)
            } else {
                LocalDate(now.year, now.monthNumber + 1, 1)
            }
            
            val startMillis = startOfMonth.atStartOfDayIn(TimeZone.currentSystemDefault()).toEpochMilliseconds()
            val endMillis = endOfMonth.atStartOfDayIn(TimeZone.currentSystemDefault()).toEpochMilliseconds()
            
            combine(
                transactionRepository.getBudgetsWithSpent(startMillis, endMillis),
                transactionRepository.getCategoriesByType(TransactionType.EXPENSE)
            ) { budgets, categories ->
                val categoryMap = categories.associateBy { it.id }
                
                budgets.mapNotNull { budget ->
                    val category = categoryMap[budget.categoryId] ?: return@mapNotNull null
                    val spent = budget.spent ?: 0L
                    val remaining = budget.amount - spent
                    val progress = if (budget.amount > 0) spent.toFloat() / budget.amount else 0f
                    
                    BudgetWithProgress(
                        budget = budget,
                        category = category,
                        spent = spent,
                        remaining = remaining,
                        progress = progress,
                        isOverBudget = spent > budget.amount
                    )
                }
            }.collect { budgetsWithProgress ->
                val totalBudget = budgetsWithProgress.sumOf { it.budget.amount }
                val totalSpent = budgetsWithProgress.sumOf { it.spent }
                
                _state.update { 
                    it.copy(
                        budgets = budgetsWithProgress,
                        totalBudget = totalBudget,
                        totalSpent = totalSpent,
                        isLoading = false
                    ) 
                }
            }
        }
    }
    
    private fun loadExpenseCategories() {
        viewModelScope.launch {
            transactionRepository.getCategoriesByType(TransactionType.EXPENSE).collect { categories ->
                _state.update { it.copy(expenseCategories = categories) }
            }
        }
    }
    
    private fun saveBudget() {
        val currentState = _state.value
        
        val amountValue = currentState.dialogAmount.replace(",", ".").toDoubleOrNull()
        if (amountValue == null || amountValue <= 0) {
            _state.update { it.copy(dialogError = "Please enter a valid amount") }
            return
        }
        
        val categoryId = currentState.dialogCategoryId
        if (categoryId == null) {
            _state.update { it.copy(dialogError = "Please select a category") }
            return
        }
        
        if (currentState.budgets.any { it.category.id == categoryId }) {
            _state.update { it.copy(dialogError = "Budget already exists for this category") }
            return
        }
        
        viewModelScope.launch {
            try {
                val amountInCents = (amountValue * 100).toLong()
                val budget = Budget(
                    categoryId = categoryId,
                    amount = amountInCents,
                    period = BudgetPeriod.MONTHLY,
                    startDate = System.currentTimeMillis()
                )
                transactionRepository.addBudget(budget)
                _state.update { it.copy(showAddDialog = false) }
            } catch (e: Exception) {
                _state.update { it.copy(dialogError = e.message ?: "Failed to save budget") }
            }
        }
    }
    
    private fun updateBudget() {
        val currentState = _state.value
        val editingBudget = currentState.editingBudget ?: return
        
        val amountValue = currentState.dialogAmount.replace(",", ".").toDoubleOrNull()
        if (amountValue == null || amountValue <= 0) {
            _state.update { it.copy(dialogError = "Please enter a valid amount") }
            return
        }
        
        viewModelScope.launch {
            try {
                val amountInCents = (amountValue * 100).toLong()
                val updatedBudget = editingBudget.budget.copy(amount = amountInCents)
                transactionRepository.updateBudget(updatedBudget)
                _state.update { it.copy(showEditDialog = false, editingBudget = null) }
            } catch (e: Exception) {
                _state.update { it.copy(dialogError = e.message ?: "Failed to update budget") }
            }
        }
    }
    
    private fun deleteBudget(categoryId: Long) {
        viewModelScope.launch {
            try {
                transactionRepository.deleteBudget(categoryId)
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Failed to delete budget") }
            }
        }
    }
}
