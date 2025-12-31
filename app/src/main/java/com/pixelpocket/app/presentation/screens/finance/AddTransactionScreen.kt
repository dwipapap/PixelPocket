package com.pixelpocket.app.presentation.screens.finance

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pixelpocket.app.domain.model.TransactionType
import com.pixelpocket.app.presentation.components.common.CategorySelector
import com.pixelpocket.app.presentation.components.common.FullScreenLoading
import com.pixelpocket.app.presentation.components.common.PixelButton
import com.pixelpocket.app.presentation.components.common.PixelCard
import com.pixelpocket.app.presentation.components.common.PixelCardType
import com.pixelpocket.app.presentation.components.common.PixelDatePicker
import com.pixelpocket.app.presentation.components.common.PixelTextField
import com.pixelpocket.app.presentation.theme.ExpenseRed
import com.pixelpocket.app.presentation.theme.IncomeGreen
import com.pixelpocket.app.presentation.theme.PixelOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    onNavigateBack: () -> Unit,
    viewModel: AddTransactionViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    
    LaunchedEffect(state.saveSuccess) {
        if (state.saveSuccess) {
            onNavigateBack()
            viewModel.onEvent(AddTransactionEvent.ResetSaveSuccess)
        }
    }
    
    LaunchedEffect(state.error) {
        state.error?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.onEvent(AddTransactionEvent.ClearError)
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (state.isEditMode) "Edit Transaction" else "Add Transaction",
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
                AddTransactionContent(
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
private fun AddTransactionContent(
    state: AddTransactionState,
    onEvent: (AddTransactionEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TransactionTypeSelector(
            selectedType = state.transactionType,
            onTypeSelected = { onEvent(AddTransactionEvent.SetTransactionType(it)) }
        )
        
        PixelCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PixelTextField(
                    value = state.amount,
                    onValueChange = { onEvent(AddTransactionEvent.SetAmount(it)) },
                    label = "Amount (Rp)",
                    placeholder = "0",
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next,
                    isError = state.amountError != null,
                    errorMessage = state.amountError,
                    leadingIcon = {
                        Text(
                            text = "Rp",
                            style = MaterialTheme.typography.bodyLarge,
                            color = PixelOrange,
                            modifier = Modifier.padding(start = 16.dp)
                        )
                    }
                )
                
                PixelTextField(
                    value = state.description,
                    onValueChange = { onEvent(AddTransactionEvent.SetDescription(it)) },
                    label = "Description",
                    placeholder = "What was this for?",
                    singleLine = false,
                    maxLines = 3,
                    imeAction = ImeAction.Done
                )
                
                PixelDatePicker(
                    selectedDate = state.selectedDate,
                    onDateSelected = { onEvent(AddTransactionEvent.SetDate(it)) },
                    label = "Date"
                )
            }
        }
        
        PixelCard {
            Column {
                if (state.categoryError != null) {
                    Text(
                        text = state.categoryError,
                        style = MaterialTheme.typography.bodySmall,
                        color = ExpenseRed,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                
                CategorySelector(
                    categories = state.categories,
                    selectedCategoryId = state.selectedCategoryId,
                    onCategorySelected = { onEvent(AddTransactionEvent.SetCategory(it)) }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        PixelButton(
            text = if (state.isEditMode) "Update" else "Save",
            onClick = { onEvent(AddTransactionEvent.SaveTransaction) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isSaving
        )
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun TransactionTypeSelector(
    selectedType: TransactionType,
    onTypeSelected: (TransactionType) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TransactionTypeTab(
            text = "Expense",
            isSelected = selectedType == TransactionType.EXPENSE,
            color = ExpenseRed,
            modifier = Modifier.weight(1f),
            onClick = { onTypeSelected(TransactionType.EXPENSE) }
        )
        
        TransactionTypeTab(
            text = "Income",
            isSelected = selectedType == TransactionType.INCOME,
            color = IncomeGreen,
            modifier = Modifier.weight(1f),
            onClick = { onTypeSelected(TransactionType.INCOME) }
        )
    }
}

@Composable
private fun TransactionTypeTab(
    text: String,
    isSelected: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) color else color.copy(alpha = 0.1f))
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) Color.White else color
        )
    }
}
