package com.pixelpocket.app.presentation.screens.wishlist

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelpocket.app.core.util.CurrencyUtils
import com.pixelpocket.app.domain.model.Priority
import com.pixelpocket.app.domain.model.WishlistItem
import com.pixelpocket.app.domain.repository.TransactionRepository
import com.pixelpocket.app.domain.repository.WishlistRepository
import com.pixelpocket.app.presentation.theme.ExpenseRed
import com.pixelpocket.app.presentation.theme.GoldCoin
import com.pixelpocket.app.presentation.theme.IncomeGreen
import com.pixelpocket.app.presentation.theme.PixelCyan
import com.pixelpocket.app.presentation.theme.WarningOrange
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WishlistUiItem(
    val id: Long,
    val name: String,
    val savedAmount: String,
    val savedAmountRaw: Long,
    val targetAmount: String,
    val targetAmountRaw: Long,
    val remainingAmount: String,
    val progress: Float,
    val priorityLabel: String,
    val priorityColor: Color,
    val priority: Priority,
    val notes: String?,
    val isCompleted: Boolean
)

data class WishlistUiState(
    val activeItems: List<WishlistUiItem> = emptyList(),
    val completedItems: List<WishlistUiItem> = emptyList(),
    val currentBalance: Long = 0,
    val totalSavingsNeeded: Long = 0,
    val isLoading: Boolean = true,
    val showCompletedSection: Boolean = false,
    val showAddSavingsDialog: Boolean = false,
    val selectedItemForSavings: WishlistUiItem? = null,
    val savingsAmount: String = "",
    val savingsError: String? = null,
    val showDeleteDialog: Boolean = false,
    val itemToDelete: WishlistUiItem? = null,
    val error: String? = null
)

sealed class WishlistEvent {
    object ToggleCompletedSection : WishlistEvent()
    data class ShowAddSavingsDialog(val item: WishlistUiItem) : WishlistEvent()
    object HideAddSavingsDialog : WishlistEvent()
    data class SetSavingsAmount(val amount: String) : WishlistEvent()
    object ConfirmAddSavings : WishlistEvent()
    data class ShowDeleteDialog(val item: WishlistUiItem) : WishlistEvent()
    object HideDeleteDialog : WishlistEvent()
    object ConfirmDelete : WishlistEvent()
    data class MarkAsCompleted(val itemId: Long) : WishlistEvent()
    object ClearError : WishlistEvent()
}

@HiltViewModel
class WishlistViewModel @Inject constructor(
    private val wishlistRepository: WishlistRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(WishlistUiState())
    val uiState: StateFlow<WishlistUiState> = _uiState.asStateFlow()
    
    init {
        loadData()
    }
    
    fun onEvent(event: WishlistEvent) {
        when (event) {
            is WishlistEvent.ToggleCompletedSection -> {
                _uiState.update { it.copy(showCompletedSection = !it.showCompletedSection) }
            }
            is WishlistEvent.ShowAddSavingsDialog -> {
                _uiState.update { 
                    it.copy(
                        showAddSavingsDialog = true, 
                        selectedItemForSavings = event.item,
                        savingsAmount = "",
                        savingsError = null
                    ) 
                }
            }
            is WishlistEvent.HideAddSavingsDialog -> {
                _uiState.update { it.copy(showAddSavingsDialog = false, selectedItemForSavings = null) }
            }
            is WishlistEvent.SetSavingsAmount -> {
                _uiState.update { it.copy(savingsAmount = event.amount, savingsError = null) }
            }
            is WishlistEvent.ConfirmAddSavings -> addSavings()
            is WishlistEvent.ShowDeleteDialog -> {
                _uiState.update { it.copy(showDeleteDialog = true, itemToDelete = event.item) }
            }
            is WishlistEvent.HideDeleteDialog -> {
                _uiState.update { it.copy(showDeleteDialog = false, itemToDelete = null) }
            }
            is WishlistEvent.ConfirmDelete -> deleteItem()
            is WishlistEvent.MarkAsCompleted -> markAsCompleted(event.itemId)
            is WishlistEvent.ClearError -> {
                _uiState.update { it.copy(error = null) }
            }
        }
    }
    
    private fun loadData() {
        viewModelScope.launch {
            combine(
                wishlistRepository.getActiveWishlistItems(),
                wishlistRepository.getCompletedWishlistItems(),
                transactionRepository.getBalance()
            ) { active, completed, balance ->
                val activeUiItems = active.sortedWith(
                    compareBy<WishlistItem> { it.priority.ordinal }
                        .thenByDescending { it.progress }
                ).map { it.toUiItem() }
                
                val completedUiItems = completed.map { it.toUiItem() }
                val totalNeeded = active.sumOf { it.remaining }
                
                Triple(activeUiItems to completedUiItems, balance ?: 0L, totalNeeded)
            }.collect { (items, balance, totalNeeded) ->
                _uiState.update {
                    it.copy(
                        activeItems = items.first,
                        completedItems = items.second,
                        currentBalance = balance,
                        totalSavingsNeeded = totalNeeded,
                        isLoading = false
                    )
                }
            }
        }
    }
    
    private fun addSavings() {
        val currentState = _uiState.value
        val item = currentState.selectedItemForSavings ?: return
        
        val amountValue = currentState.savingsAmount.replace(",", ".").toDoubleOrNull()
        if (amountValue == null || amountValue <= 0) {
            _uiState.update { it.copy(savingsError = "Please enter a valid amount") }
            return
        }
        
        val amountRupiah = amountValue.toLong()
        
        viewModelScope.launch {
            try {
                wishlistRepository.addSavings(item.id, amountRupiah)
                _uiState.update { it.copy(showAddSavingsDialog = false, selectedItemForSavings = null) }
            } catch (e: Exception) {
                _uiState.update { it.copy(savingsError = e.message ?: "Failed to add savings") }
            }
        }
    }
    
    private fun deleteItem() {
        val item = _uiState.value.itemToDelete ?: return
        
        viewModelScope.launch {
            try {
                val wishlistItem = wishlistRepository.getWishlistItemById(item.id)
                if (wishlistItem != null) {
                    wishlistRepository.deleteWishlistItem(wishlistItem)
                }
                _uiState.update { it.copy(showDeleteDialog = false, itemToDelete = null) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Failed to delete item") }
            }
        }
    }
    
    private fun markAsCompleted(itemId: Long) {
        viewModelScope.launch {
            try {
                wishlistRepository.markAsCompleted(itemId)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Failed to mark as completed") }
            }
        }
    }
    
    private fun WishlistItem.toUiItem(): WishlistUiItem {
        val (label, color) = when (priority) {
            Priority.HIGH -> "HIGH" to ExpenseRed
            Priority.MEDIUM -> "MEDIUM" to WarningOrange
            Priority.LOW -> "LOW" to PixelCyan
        }
        
        return WishlistUiItem(
            id = id,
            name = name,
            savedAmount = CurrencyUtils.formatRupiah(savedAmount),
            savedAmountRaw = savedAmount,
            targetAmount = CurrencyUtils.formatRupiah(targetAmount),
            targetAmountRaw = targetAmount,
            remainingAmount = CurrencyUtils.formatRupiah(remaining),
            progress = progress,
            priorityLabel = label,
            priorityColor = color,
            priority = priority,
            notes = notes,
            isCompleted = isCompleted
        )
    }
}
