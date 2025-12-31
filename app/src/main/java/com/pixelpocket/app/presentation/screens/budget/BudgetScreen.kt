package com.pixelpocket.app.presentation.screens.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pixelpocket.app.core.util.CurrencyUtils
import com.pixelpocket.app.presentation.components.common.BudgetProgressBar
import com.pixelpocket.app.presentation.components.common.CategorySelector
import com.pixelpocket.app.presentation.components.common.EmptyState
import com.pixelpocket.app.presentation.components.common.FullScreenLoading
import com.pixelpocket.app.presentation.components.common.PixelButton
import com.pixelpocket.app.presentation.components.common.PixelCard
import com.pixelpocket.app.presentation.components.common.PixelCardType
import com.pixelpocket.app.presentation.components.common.PixelNumberField
import com.pixelpocket.app.presentation.theme.ExpenseRed
import com.pixelpocket.app.presentation.theme.IncomeGreen
import com.pixelpocket.app.presentation.theme.PixelOrange
import com.pixelpocket.app.presentation.theme.PixelTextSecondary
import com.pixelpocket.app.presentation.theme.WarningOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(
    onNavigateBack: () -> Unit,
    viewModel: BudgetViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    
    LaunchedEffect(state.error) {
        state.error?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.onEvent(BudgetEvent.ClearError)
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Budget",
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
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.onEvent(BudgetEvent.ShowAddDialog) },
                containerColor = PixelOrange
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Budget",
                    tint = androidx.compose.ui.graphics.Color.White
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                state.isLoading -> FullScreenLoading()
                state.budgets.isEmpty() -> {
                    EmptyState(
                        icon = Icons.Default.Analytics,
                        title = "No Budgets Yet",
                        message = "Set budgets for your expense categories to track spending",
                        actionText = "Add Budget",
                        onAction = { viewModel.onEvent(BudgetEvent.ShowAddDialog) }
                    )
                }
                else -> BudgetContent(state = state, onEvent = viewModel::onEvent)
            }
        }
        
        if (state.showAddDialog) {
            BudgetDialog(
                title = "Add Budget",
                amount = state.dialogAmount,
                selectedCategoryId = state.dialogCategoryId,
                categories = state.expenseCategories.filter { cat ->
                    state.budgets.none { it.category.id == cat.id }
                },
                error = state.dialogError,
                onAmountChange = { viewModel.onEvent(BudgetEvent.SetDialogAmount(it)) },
                onCategorySelected = { viewModel.onEvent(BudgetEvent.SetDialogCategory(it)) },
                onConfirm = { viewModel.onEvent(BudgetEvent.SaveBudget) },
                onDismiss = { viewModel.onEvent(BudgetEvent.HideAddDialog) }
            )
        }
        
        if (state.showEditDialog && state.editingBudget != null) {
            BudgetDialog(
                title = "Edit Budget - ${state.editingBudget!!.category.name}",
                amount = state.dialogAmount,
                selectedCategoryId = state.dialogCategoryId,
                categories = emptyList(),
                showCategorySelector = false,
                error = state.dialogError,
                onAmountChange = { viewModel.onEvent(BudgetEvent.SetDialogAmount(it)) },
                onCategorySelected = {},
                onConfirm = { viewModel.onEvent(BudgetEvent.UpdateBudget) },
                onDismiss = { viewModel.onEvent(BudgetEvent.HideEditDialog) }
            )
        }
    }
}

@Composable
private fun BudgetContent(
    state: BudgetState,
    onEvent: (BudgetEvent) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            BudgetSummaryCard(
                totalBudget = state.totalBudget,
                totalSpent = state.totalSpent
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        items(state.budgets, key = { it.category.id }) { budgetWithProgress ->
            BudgetItemCard(
                budgetWithProgress = budgetWithProgress,
                onEdit = { onEvent(BudgetEvent.ShowEditDialog(budgetWithProgress)) },
                onDelete = { onEvent(BudgetEvent.DeleteBudget(budgetWithProgress.category.id)) }
            )
        }
        
        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun BudgetSummaryCard(
    totalBudget: Long,
    totalSpent: Long
) {
    val remaining = totalBudget - totalSpent
    val progress = if (totalBudget > 0) totalSpent.toFloat() / totalBudget else 0f
    
    PixelCard(type = PixelCardType.Elevated, contentPadding = PaddingValues(20.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = "Overview",
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Monthly Overview",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Total Budget",
                        style = MaterialTheme.typography.bodySmall,
                        color = PixelTextSecondary
                    )
                    Text(
                        text = CurrencyUtils.formatRupiah(totalBudget),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Remaining",
                        style = MaterialTheme.typography.bodySmall,
                        color = PixelTextSecondary
                    )
                    Text(
                        text = CurrencyUtils.formatRupiah(remaining),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (remaining >= 0) IncomeGreen else ExpenseRed
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            BudgetProgressBar(
                spent = totalSpent,
                budget = totalBudget,
                showLabel = false
            )
            
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${(progress * 100).toInt()}% used",
                    style = MaterialTheme.typography.bodySmall,
                    color = when {
                        progress > 0.9f -> ExpenseRed
                        progress > 0.75f -> WarningOrange
                        else -> PixelTextSecondary
                    }
                )
                
                if (progress > 1f) {
                    Text(
                        text = "Over Budget!",
                        style = MaterialTheme.typography.bodySmall,
                        color = ExpenseRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun BudgetItemCard(
    budgetWithProgress: BudgetWithProgress,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    PixelCard(type = PixelCardType.Default) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(PixelOrange.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = budgetWithProgress.category.icon,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Column {
                        Text(
                            text = budgetWithProgress.category.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${CurrencyUtils.formatRupiah(budgetWithProgress.spent)} / ${CurrencyUtils.formatRupiah(budgetWithProgress.budget.amount)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = PixelTextSecondary
                        )
                    }
                }
                
                Row {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = PixelOrange,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = ExpenseRed.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            BudgetProgressBar(
                spent = budgetWithProgress.spent,
                budget = budgetWithProgress.budget.amount,
                showLabel = false
            )
            
            if (budgetWithProgress.isOverBudget) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(ExpenseRed.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = ExpenseRed,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Over budget by ${CurrencyUtils.formatRupiah(-budgetWithProgress.remaining)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ExpenseRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun BudgetDialog(
    title: String,
    amount: String,
    selectedCategoryId: Long?,
    categories: List<com.pixelpocket.app.domain.model.Category>,
    showCategorySelector: Boolean = true,
    error: String?,
    onAmountChange: (String) -> Unit,
    onCategorySelected: (Long) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PixelNumberField(
                    value = amount,
                    onValueChange = onAmountChange,
                    label = "Monthly Budget (Rp)",
                    placeholder = "0",
                    prefix = "Rp"
                )
                
                if (showCategorySelector && categories.isNotEmpty()) {
                    CategorySelector(
                        categories = categories,
                        selectedCategoryId = selectedCategoryId,
                        onCategorySelected = onCategorySelected
                    )
                }
                
                if (error != null) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = ExpenseRed
                    )
                }
            }
        },
        confirmButton = {
            PixelButton(
                text = "Save",
                onClick = onConfirm
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = PixelTextSecondary)
            }
        }
    )
}
