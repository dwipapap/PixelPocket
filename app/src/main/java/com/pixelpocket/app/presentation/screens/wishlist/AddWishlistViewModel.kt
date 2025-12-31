package com.pixelpocket.app.presentation.screens.wishlist

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelpocket.app.domain.model.Priority
import com.pixelpocket.app.domain.model.WishlistItem
import com.pixelpocket.app.domain.repository.TransactionRepository
import com.pixelpocket.app.domain.repository.WishlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject

data class AddWishlistState(
    val name: String = "",
    val targetAmount: String = "",
    val savedAmount: String = "",
    val priority: Priority = Priority.MEDIUM,
    val notes: String = "",
    val targetDate: LocalDate? = null,
    val imageUrl: String? = null,
    val currentBalance: Long = 0,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isEditMode: Boolean = false,
    val editItemId: Long? = null,
    val saveSuccess: Boolean = false,
    val nameError: String? = null,
    val targetAmountError: String? = null,
    val savedAmountError: String? = null,
    val error: String? = null
)

sealed class AddWishlistEvent {
    data class SetName(val name: String) : AddWishlistEvent()
    data class SetTargetAmount(val amount: String) : AddWishlistEvent()
    data class SetSavedAmount(val amount: String) : AddWishlistEvent()
    data class SetPriority(val priority: Priority) : AddWishlistEvent()
    data class SetNotes(val notes: String) : AddWishlistEvent()
    data class SetTargetDate(val date: LocalDate?) : AddWishlistEvent()
    data class SetImageUrl(val url: String?) : AddWishlistEvent()
    object SaveWishlistItem : AddWishlistEvent()
    object ClearError : AddWishlistEvent()
    object ResetSaveSuccess : AddWishlistEvent()
}

@HiltViewModel
class AddWishlistViewModel @Inject constructor(
    private val wishlistRepository: WishlistRepository,
    private val transactionRepository: TransactionRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val _state = MutableStateFlow(AddWishlistState())
    val state: StateFlow<AddWishlistState> = _state.asStateFlow()
    
    private val editItemId: Long? = savedStateHandle.get<Long>("wishlistId")
    
    init {
        loadCurrentBalance()
        editItemId?.let { id ->
            if (id > 0) {
                loadWishlistItem(id)
            }
        }
    }
    
    fun onEvent(event: AddWishlistEvent) {
        when (event) {
            is AddWishlistEvent.SetName -> {
                _state.update { it.copy(name = event.name, nameError = null) }
            }
            is AddWishlistEvent.SetTargetAmount -> {
                _state.update { it.copy(targetAmount = event.amount, targetAmountError = null) }
            }
            is AddWishlistEvent.SetSavedAmount -> {
                _state.update { it.copy(savedAmount = event.amount, savedAmountError = null) }
            }
            is AddWishlistEvent.SetPriority -> {
                _state.update { it.copy(priority = event.priority) }
            }
            is AddWishlistEvent.SetNotes -> {
                _state.update { it.copy(notes = event.notes) }
            }
            is AddWishlistEvent.SetTargetDate -> {
                _state.update { it.copy(targetDate = event.date) }
            }
            is AddWishlistEvent.SetImageUrl -> {
                _state.update { it.copy(imageUrl = event.url) }
            }
            is AddWishlistEvent.SaveWishlistItem -> saveWishlistItem()
            is AddWishlistEvent.ClearError -> {
                _state.update { it.copy(error = null) }
            }
            is AddWishlistEvent.ResetSaveSuccess -> {
                _state.update { it.copy(saveSuccess = false) }
            }
        }
    }
    
    private fun loadCurrentBalance() {
        viewModelScope.launch {
            transactionRepository.getBalance().collect { balance ->
                _state.update { it.copy(currentBalance = balance ?: 0L) }
            }
        }
    }
    
    private fun loadWishlistItem(id: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val item = wishlistRepository.getWishlistItemById(id)
            if (item != null) {
                val targetDate = item.targetDate?.let { millis ->
                    kotlinx.datetime.Instant.fromEpochMilliseconds(millis)
                        .toLocalDateTime(TimeZone.currentSystemDefault()).date
                }
                
                _state.update {
                    it.copy(
                        isEditMode = true,
                        editItemId = id,
                        name = item.name,
                        targetAmount = item.targetAmount.toString(),
                        savedAmount = item.savedAmount.toString(),
                        priority = item.priority,
                        notes = item.notes ?: "",
                        targetDate = targetDate,
                        imageUrl = item.imageUrl,
                        isLoading = false
                    )
                }
            } else {
                _state.update { it.copy(isLoading = false, error = "Item not found") }
            }
        }
    }
    
    private fun saveWishlistItem() {
        val currentState = _state.value
        var hasError = false
        
        if (currentState.name.isBlank()) {
            _state.update { it.copy(nameError = "Please enter a name") }
            hasError = true
        }
        
        val targetAmountValue = currentState.targetAmount.replace(",", ".").toDoubleOrNull()
        if (targetAmountValue == null || targetAmountValue <= 0) {
            _state.update { it.copy(targetAmountError = "Please enter a valid target amount") }
            hasError = true
        }
        
        val savedAmountValue = currentState.savedAmount.replace(",", ".").toDoubleOrNull() ?: 0.0
        if (savedAmountValue < 0) {
            _state.update { it.copy(savedAmountError = "Saved amount cannot be negative") }
            hasError = true
        }
        
        if (hasError) return
        
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, error = null) }
            
            try {
                val targetAmountRupiah = targetAmountValue!!.toLong()
                val savedAmountRupiah = savedAmountValue.toLong()
                val targetDateMillis = currentState.targetDate?.atStartOfDayIn(TimeZone.currentSystemDefault())
                    ?.toEpochMilliseconds()
                
                val item = WishlistItem(
                    id = currentState.editItemId ?: 0,
                    name = currentState.name.trim(),
                    targetAmount = targetAmountRupiah,
                    savedAmount = savedAmountRupiah,
                    priority = currentState.priority,
                    imageUrl = currentState.imageUrl,
                    notes = currentState.notes.trim().ifBlank { null },
                    targetDate = targetDateMillis,
                    isCompleted = savedAmountRupiah >= targetAmountRupiah
                )
                
                if (currentState.isEditMode) {
                    wishlistRepository.updateWishlistItem(item)
                } else {
                    wishlistRepository.addWishlistItem(item)
                }
                
                _state.update { it.copy(isSaving = false, saveSuccess = true) }
            } catch (e: Exception) {
                _state.update { 
                    it.copy(isSaving = false, error = e.message ?: "Failed to save wishlist item") 
                }
            }
        }
    }
}
