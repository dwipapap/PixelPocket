package com.pixelpocket.app.presentation.screens.wishlist

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelpocket.app.core.util.CurrencyUtils
import com.pixelpocket.app.domain.model.Priority
import com.pixelpocket.app.domain.model.WishlistItem
import com.pixelpocket.app.domain.repository.WishlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject

data class WishlistDetailState(
    val id: Long = 0,
    val name: String = "",
    val targetAmount: String = "",
    val targetAmountRaw: Long = 0,
    val savedAmount: String = "",
    val savedAmountRaw: Long = 0,
    val remainingAmount: String = "",
    val progress: Float = 0f,
    val progressPercent: String = "0%",
    val priority: Priority = Priority.MEDIUM,
    val priorityLabel: String = "Medium",
    val notes: String? = null,
    val imageUrl: String? = null,
    val targetDate: String? = null,
    val isCompleted: Boolean = false,
    val createdAt: String = "",
    val isLoading: Boolean = true,
    val error: String? = null,
    val showAddSavingsDialog: Boolean = false,
    val savingsAmount: String = "",
    val savingsError: String? = null,
    val showDeleteDialog: Boolean = false,
    val deleteSuccess: Boolean = false
)

sealed class WishlistDetailEvent {
    object ShowAddSavingsDialog : WishlistDetailEvent()
    object HideAddSavingsDialog : WishlistDetailEvent()
    data class SetSavingsAmount(val amount: String) : WishlistDetailEvent()
    object ConfirmAddSavings : WishlistDetailEvent()
    object ShowDeleteDialog : WishlistDetailEvent()
    object HideDeleteDialog : WishlistDetailEvent()
    object ConfirmDelete : WishlistDetailEvent()
    object ClearError : WishlistDetailEvent()
}

@HiltViewModel
class WishlistDetailViewModel @Inject constructor(
    private val wishlistRepository: WishlistRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(WishlistDetailState())
    val state: StateFlow<WishlistDetailState> = _state.asStateFlow()

    private val wishlistId: Long = savedStateHandle.get<Long>("wishlistId") ?: 0L
    private var currentItem: WishlistItem? = null

    init {
        loadWishlistItem()
    }

    fun onEvent(event: WishlistDetailEvent) {
        when (event) {
            is WishlistDetailEvent.ShowAddSavingsDialog -> {
                _state.update { it.copy(showAddSavingsDialog = true, savingsAmount = "", savingsError = null) }
            }
            is WishlistDetailEvent.HideAddSavingsDialog -> {
                _state.update { it.copy(showAddSavingsDialog = false) }
            }
            is WishlistDetailEvent.SetSavingsAmount -> {
                _state.update { it.copy(savingsAmount = event.amount, savingsError = null) }
            }
            is WishlistDetailEvent.ConfirmAddSavings -> addSavings()
            is WishlistDetailEvent.ShowDeleteDialog -> {
                _state.update { it.copy(showDeleteDialog = true) }
            }
            is WishlistDetailEvent.HideDeleteDialog -> {
                _state.update { it.copy(showDeleteDialog = false) }
            }
            is WishlistDetailEvent.ConfirmDelete -> deleteItem()
            is WishlistDetailEvent.ClearError -> {
                _state.update { it.copy(error = null) }
            }
        }
    }

    private fun loadWishlistItem() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val item = wishlistRepository.getWishlistItemById(wishlistId)
            if (item != null) {
                currentItem = item
                val targetDateFormatted = item.targetDate?.let { millis ->
                    val date = Instant.fromEpochMilliseconds(millis)
                        .toLocalDateTime(TimeZone.currentSystemDefault()).date
                    "${date.dayOfMonth}/${date.monthNumber}/${date.year}"
                }
                val createdAtFormatted = Instant.fromEpochMilliseconds(item.createdAt)
                    .toLocalDateTime(TimeZone.currentSystemDefault()).date.let { date ->
                        "${date.dayOfMonth}/${date.monthNumber}/${date.year}"
                    }

                _state.update {
                    it.copy(
                        id = item.id,
                        name = item.name,
                        targetAmount = CurrencyUtils.formatRupiah(item.targetAmount),
                        targetAmountRaw = item.targetAmount,
                        savedAmount = CurrencyUtils.formatRupiah(item.savedAmount),
                        savedAmountRaw = item.savedAmount,
                        remainingAmount = CurrencyUtils.formatRupiah(item.remaining),
                        progress = item.progress,
                        progressPercent = "${(item.progress * 100).toInt()}%",
                        priority = item.priority,
                        priorityLabel = item.priority.name.lowercase().replaceFirstChar { c -> c.uppercase() },
                        notes = item.notes,
                        imageUrl = item.imageUrl,
                        targetDate = targetDateFormatted,
                        isCompleted = item.isCompleted,
                        createdAt = createdAtFormatted,
                        isLoading = false
                    )
                }
            } else {
                _state.update { it.copy(isLoading = false, error = "Item not found") }
            }
        }
    }

    private fun addSavings() {
        val amountValue = _state.value.savingsAmount.replace(",", ".").toDoubleOrNull()
        if (amountValue == null || amountValue <= 0) {
            _state.update { it.copy(savingsError = "Please enter a valid amount") }
            return
        }

        val amountRupiah = amountValue.toLong()

        viewModelScope.launch {
            try {
                wishlistRepository.addSavings(wishlistId, amountRupiah)
                _state.update { it.copy(showAddSavingsDialog = false) }
                loadWishlistItem()
            } catch (e: Exception) {
                _state.update { it.copy(savingsError = e.message ?: "Failed to add savings") }
            }
        }
    }

    private fun deleteItem() {
        viewModelScope.launch {
            try {
                currentItem?.let { wishlistRepository.deleteWishlistItem(it) }
                _state.update { it.copy(showDeleteDialog = false, deleteSuccess = true) }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Failed to delete item") }
            }
        }
    }
}
