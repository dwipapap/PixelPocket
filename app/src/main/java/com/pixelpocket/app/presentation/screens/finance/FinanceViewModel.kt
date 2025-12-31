package com.pixelpocket.app.presentation.screens.finance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelpocket.app.core.util.CurrencyUtils
import com.pixelpocket.app.core.util.DateUtils
import com.pixelpocket.app.domain.model.Category
import com.pixelpocket.app.domain.model.Transaction
import com.pixelpocket.app.domain.model.TransactionType
import com.pixelpocket.app.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TransactionUiItem(
    val id: Long,
    val description: String,
    val formattedAmount: String,
    val category: Category?,
    val isIncome: Boolean,
    val date: Long
)

data class FinanceUiState(
    val balance: String = "Rp 0",
    val weeklyIncome: String = "Rp 0",
    val weeklyExpense: String = "Rp 0",
    val transactions: List<TransactionUiItem> = emptyList(),
    val filteredTransactions: List<TransactionUiItem> = emptyList(),
    val selectedFilter: TransactionFilter = TransactionFilter.ALL,
    val isLoading: Boolean = true,
    val transactionToDelete: TransactionUiItem? = null,
    val showDeleteDialog: Boolean = false
)

enum class TransactionFilter {
    ALL, INCOME, EXPENSE
}

@HiltViewModel
class FinanceViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(FinanceUiState())
    val uiState: StateFlow<FinanceUiState> = _uiState.asStateFlow()
    
    init {
        loadFinanceData()
    }
    
    private fun loadFinanceData() {
        val weekStart = DateUtils.weekStartMillis()
        val weekEnd = DateUtils.weekEndMillis()
        
        combine(
            transactionRepository.getBalance(),
            transactionRepository.getTotalIncome(weekStart, weekEnd),
            transactionRepository.getTotalExpense(weekStart, weekEnd),
            transactionRepository.getAllTransactions()
        ) { balance, weeklyIncome, weeklyExpense, transactions ->
            val allTransactions = transactions.map { it.toUiItem() }
            val currentFilter = _uiState.value.selectedFilter
            FinanceUiState(
                balance = CurrencyUtils.formatRupiah(balance),
                weeklyIncome = CurrencyUtils.formatRupiah(weeklyIncome),
                weeklyExpense = CurrencyUtils.formatRupiah(weeklyExpense),
                transactions = allTransactions,
                filteredTransactions = applyFilter(allTransactions, currentFilter),
                selectedFilter = currentFilter,
                isLoading = false
            )
        }.onEach { state ->
            _uiState.value = state
        }.launchIn(viewModelScope)
    }
    
    fun onFilterSelected(filter: TransactionFilter) {
        _uiState.update { currentState ->
            currentState.copy(
                selectedFilter = filter,
                filteredTransactions = applyFilter(currentState.transactions, filter)
            )
        }
    }
    
    private fun applyFilter(transactions: List<TransactionUiItem>, filter: TransactionFilter): List<TransactionUiItem> {
        return when (filter) {
            TransactionFilter.ALL -> transactions
            TransactionFilter.INCOME -> transactions.filter { it.isIncome }
            TransactionFilter.EXPENSE -> transactions.filter { !it.isIncome }
        }
    }
    
    private fun Transaction.toUiItem(): TransactionUiItem {
        val prefix = if (type == TransactionType.INCOME) "+ " else "- "
        return TransactionUiItem(
            id = id,
            description = description,
            formattedAmount = prefix + CurrencyUtils.formatRupiah(amount),
            category = category,
            isIncome = type == TransactionType.INCOME,
            date = date
        )
    }
    
    fun onTransactionLongPress(transaction: TransactionUiItem) {
        _uiState.update { it.copy(transactionToDelete = transaction, showDeleteDialog = true) }
    }
    
    fun onDismissDeleteDialog() {
        _uiState.update { it.copy(transactionToDelete = null, showDeleteDialog = false) }
    }
    
    fun onConfirmDelete() {
        val transaction = _uiState.value.transactionToDelete ?: return
        viewModelScope.launch {
            transactionRepository.deleteTransaction(transaction.id)
            _uiState.update { it.copy(transactionToDelete = null, showDeleteDialog = false) }
        }
    }
}
