package com.pixelpocket.app.presentation.screens.finance

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelpocket.app.domain.model.Category
import com.pixelpocket.app.domain.model.Transaction
import com.pixelpocket.app.domain.model.TransactionType
import com.pixelpocket.app.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject

data class AddTransactionState(
    val transactionType: TransactionType = TransactionType.EXPENSE,
    val amount: String = "",
    val description: String = "",
    val selectedDate: LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date,
    val selectedCategoryId: Long? = null,
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val isEditMode: Boolean = false,
    val editTransactionId: Long? = null,
    val saveSuccess: Boolean = false,
    val amountError: String? = null,
    val categoryError: String? = null
)

sealed class AddTransactionEvent {
    data class SetTransactionType(val type: TransactionType) : AddTransactionEvent()
    data class SetAmount(val amount: String) : AddTransactionEvent()
    data class SetDescription(val description: String) : AddTransactionEvent()
    data class SetDate(val date: LocalDate) : AddTransactionEvent()
    data class SetCategory(val categoryId: Long) : AddTransactionEvent()
    object SaveTransaction : AddTransactionEvent()
    object ClearError : AddTransactionEvent()
    object ResetSaveSuccess : AddTransactionEvent()
}

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val _state = MutableStateFlow(AddTransactionState())
    val state: StateFlow<AddTransactionState> = _state.asStateFlow()
    
    private val editTransactionId: Long? = savedStateHandle.get<Long>("transactionId")
    
    init {
        loadCategories()
        editTransactionId?.let { id ->
            if (id > 0) {
                loadTransaction(id)
            }
        }
    }
    
    fun onEvent(event: AddTransactionEvent) {
        when (event) {
            is AddTransactionEvent.SetTransactionType -> {
                _state.update { it.copy(transactionType = event.type, selectedCategoryId = null) }
                loadCategoriesForType(event.type)
            }
            is AddTransactionEvent.SetAmount -> {
                _state.update { it.copy(amount = event.amount, amountError = null) }
            }
            is AddTransactionEvent.SetDescription -> {
                _state.update { it.copy(description = event.description) }
            }
            is AddTransactionEvent.SetDate -> {
                _state.update { it.copy(selectedDate = event.date) }
            }
            is AddTransactionEvent.SetCategory -> {
                _state.update { it.copy(selectedCategoryId = event.categoryId, categoryError = null) }
            }
            is AddTransactionEvent.SaveTransaction -> saveTransaction()
            is AddTransactionEvent.ClearError -> {
                _state.update { it.copy(error = null) }
            }
            is AddTransactionEvent.ResetSaveSuccess -> {
                _state.update { it.copy(saveSuccess = false) }
            }
        }
    }
    
    private fun loadCategories() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            transactionRepository.getCategoriesByType(_state.value.transactionType).collect { categories ->
                _state.update { it.copy(categories = categories, isLoading = false) }
            }
        }
    }
    
    private fun loadCategoriesForType(type: TransactionType) {
        viewModelScope.launch {
            transactionRepository.getCategoriesByType(type).collect { categories ->
                _state.update { it.copy(categories = categories) }
            }
        }
    }
    
    private fun loadTransaction(id: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val transaction = transactionRepository.getTransactionById(id)
            if (transaction != null) {
                val date = kotlinx.datetime.Instant.fromEpochMilliseconds(transaction.date)
                    .toLocalDateTime(TimeZone.currentSystemDefault()).date
                
                _state.update {
                    it.copy(
                        isEditMode = true,
                        editTransactionId = id,
                        transactionType = transaction.type,
                        amount = transaction.amount.toString(),
                        description = transaction.description,
                        selectedDate = date,
                        selectedCategoryId = transaction.categoryId,
                        isLoading = false
                    )
                }
                loadCategoriesForType(transaction.type)
            } else {
                _state.update { it.copy(isLoading = false, error = "Transaction not found") }
            }
        }
    }
    
    private fun saveTransaction() {
        val currentState = _state.value
        var hasError = false
        
        val amountValue = currentState.amount.replace(",", ".").toDoubleOrNull()
        if (amountValue == null || amountValue <= 0) {
            _state.update { it.copy(amountError = "Please enter a valid amount") }
            hasError = true
        }
        
        if (currentState.selectedCategoryId == null) {
            _state.update { it.copy(categoryError = "Please select a category") }
            hasError = true
        }
        
        if (hasError) return
        
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, error = null) }
            
            try {
                val amountInRupiah = amountValue!!.toLong()
                val dateMillis = currentState.selectedDate
                    .atStartOfDayIn(TimeZone.currentSystemDefault())
                    .toEpochMilliseconds()
                
                val transaction = Transaction(
                    id = currentState.editTransactionId ?: 0,
                    amount = amountInRupiah,
                    type = currentState.transactionType,
                    categoryId = currentState.selectedCategoryId,
                    description = currentState.description.trim(),
                    date = dateMillis
                )
                
                if (currentState.isEditMode) {
                    transactionRepository.updateTransaction(transaction)
                } else {
                    transactionRepository.addTransaction(transaction)
                }
                
                _state.update { it.copy(isSaving = false, saveSuccess = true) }
            } catch (e: Exception) {
                _state.update { 
                    it.copy(
                        isSaving = false, 
                        error = e.message ?: "Failed to save transaction"
                    ) 
                }
            }
        }
    }
}
