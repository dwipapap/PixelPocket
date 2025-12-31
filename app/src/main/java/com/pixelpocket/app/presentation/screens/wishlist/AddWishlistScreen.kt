package com.pixelpocket.app.presentation.screens.wishlist

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.pixelpocket.app.core.util.CurrencyUtils
import com.pixelpocket.app.domain.model.Priority
import com.pixelpocket.app.presentation.components.common.FullScreenLoading
import com.pixelpocket.app.presentation.components.common.PixelButton
import com.pixelpocket.app.presentation.components.common.PixelCard
import com.pixelpocket.app.presentation.components.common.PixelCardType
import com.pixelpocket.app.presentation.components.common.PixelDatePicker
import com.pixelpocket.app.presentation.components.common.PixelNumberField
import com.pixelpocket.app.presentation.components.common.PixelTextField
import com.pixelpocket.app.presentation.components.common.SavingsProgressBar
import com.pixelpocket.app.presentation.theme.ExpenseRed
import com.pixelpocket.app.presentation.theme.IncomeGreen
import com.pixelpocket.app.presentation.theme.PixelBorderLight
import com.pixelpocket.app.presentation.theme.PixelCyan
import com.pixelpocket.app.presentation.theme.PixelSurfaceDark
import com.pixelpocket.app.presentation.theme.PixelTextSecondary
import com.pixelpocket.app.presentation.theme.WarningOrange
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWishlistScreen(
    onNavigateBack: () -> Unit,
    viewModel: AddWishlistViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    
    LaunchedEffect(state.saveSuccess) {
        if (state.saveSuccess) {
            onNavigateBack()
            viewModel.onEvent(AddWishlistEvent.ResetSaveSuccess)
        }
    }
    
    LaunchedEffect(state.error) {
        state.error?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.onEvent(AddWishlistEvent.ClearError)
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (state.isEditMode) "Edit Wishlist" else "Add Wishlist",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (state.isLoading) {
                FullScreenLoading()
            } else {
                AddWishlistContent(
                    state = state,
                    onEvent = viewModel::onEvent
                )
            }
            
            if (state.isSaving) {
                FullScreenLoading(message = "Saving...")
            }
        }
    }
}

@Composable
private fun AddWishlistContent(
    state: AddWishlistState,
    onEvent: (AddWishlistEvent) -> Unit
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { onEvent(AddWishlistEvent.SetImageUrl(it.toString())) }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(PixelSurfaceDark)
                .clickable {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            if (state.imageUrl != null) {
                AsyncImage(
                    model = state.imageUrl,
                    contentDescription = "Item image",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                IconButton(
                    onClick = { onEvent(AddWishlistEvent.SetImageUrl(null)) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(32.dp)
                        .background(
                            color = Color.Black.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(16.dp)
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remove image",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AddAPhoto,
                        contentDescription = "Add photo",
                        modifier = Modifier.size(48.dp),
                        tint = PixelTextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tap to add image (optional)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PixelTextSecondary
                    )
                }
            }
        }
        
        BalanceInfoCard(currentBalance = state.currentBalance)
        
        PixelCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PixelTextField(
                    value = state.name,
                    onValueChange = { onEvent(AddWishlistEvent.SetName(it)) },
                    label = "Item Name",
                    placeholder = "What do you want to save for?",
                    isError = state.nameError != null,
                    errorMessage = state.nameError,
                    imeAction = ImeAction.Next
                )
                
                PixelNumberField(
                    value = state.targetAmount,
                    onValueChange = { onEvent(AddWishlistEvent.SetTargetAmount(it)) },
                    label = "Target Amount",
                    placeholder = "0",
                    prefix = "Rp",
                    isError = state.targetAmountError != null,
                    errorMessage = state.targetAmountError
                )
                
                PixelNumberField(
                    value = state.savedAmount,
                    onValueChange = { onEvent(AddWishlistEvent.SetSavedAmount(it)) },
                    label = "Already Saved",
                    placeholder = "0",
                    prefix = "Rp",
                    isError = state.savedAmountError != null,
                    errorMessage = state.savedAmountError
                )
                
                val targetAmount = state.targetAmount.replace(",", ".").toDoubleOrNull()?.toLong() ?: 0L
                val savedAmount = state.savedAmount.replace(",", ".").toDoubleOrNull()?.toLong() ?: 0L
                
                if (targetAmount > 0) {
                    SavingsProgressBar(
                        saved = savedAmount,
                        target = targetAmount,
                        itemName = "Progress"
                    )
                }
            }
        }
        
        PixelCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Priority",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                PrioritySelector(
                    selectedPriority = state.priority,
                    onPrioritySelected = { onEvent(AddWishlistEvent.SetPriority(it)) }
                )
            }
        }
        
        PixelCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Target Date (Optional)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (state.targetDate != null) {
                        IconButton(
                            onClick = { onEvent(AddWishlistEvent.SetTargetDate(null)) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear date",
                                tint = PixelTextSecondary
                            )
                        }
                    }
                }
                
                PixelDatePicker(
                    selectedDate = state.targetDate ?: Clock.System.now()
                        .toLocalDateTime(TimeZone.currentSystemDefault()).date,
                    onDateSelected = { onEvent(AddWishlistEvent.SetTargetDate(it)) }
                )
            }
        }
        
        PixelCard {
            PixelTextField(
                value = state.notes,
                onValueChange = { onEvent(AddWishlistEvent.SetNotes(it)) },
                label = "Notes (Optional)",
                placeholder = "Any additional details...",
                singleLine = false,
                maxLines = 4
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        PixelButton(
            text = if (state.isEditMode) "Update" else "Save",
            onClick = { onEvent(AddWishlistEvent.SaveWishlistItem) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isSaving
        )
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun BalanceInfoCard(currentBalance: Long) {
    PixelCard(type = PixelCardType.Elevated) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AccountBalance,
                contentDescription = null,
                tint = IncomeGreen,
                modifier = Modifier.size(32.dp)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column {
                Text(
                    text = "Current Balance",
                    style = MaterialTheme.typography.bodySmall,
                    color = PixelTextSecondary
                )
                Text(
                    text = CurrencyUtils.formatRupiah(currentBalance),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (currentBalance >= 0) IncomeGreen else ExpenseRed
                )
            }
        }
    }
}

@Composable
private fun PrioritySelector(
    selectedPriority: Priority,
    onPrioritySelected: (Priority) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Priority.entries.forEach { priority ->
            val isSelected = priority == selectedPriority
            val (color, label) = when (priority) {
                Priority.HIGH -> ExpenseRed to "High"
                Priority.MEDIUM -> WarningOrange to "Medium"
                Priority.LOW -> PixelCyan to "Low"
            }
            
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) color.copy(alpha = 0.2f) else Color.Transparent)
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) color else PixelBorderLight,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onPrioritySelected(priority) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) color else PixelTextSecondary
                )
            }
        }
    }
}
