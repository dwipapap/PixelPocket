package com.pixelpocket.app.presentation.screens.wishlist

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.pixelpocket.app.domain.model.Priority
import com.pixelpocket.app.presentation.components.common.BadgeType
import com.pixelpocket.app.presentation.components.common.FunBadge
import com.pixelpocket.app.presentation.components.common.PixelButton
import com.pixelpocket.app.presentation.components.common.PixelButtonType
import com.pixelpocket.app.presentation.components.common.PixelCard
import com.pixelpocket.app.presentation.components.common.PixelCardType
import com.pixelpocket.app.presentation.components.common.PixelNumberField
import com.pixelpocket.app.presentation.theme.BrightOrange
import com.pixelpocket.app.presentation.theme.ExpenseRed
import com.pixelpocket.app.presentation.theme.NewBadgeGreen
import com.pixelpocket.app.presentation.theme.PixelCyan
import com.pixelpocket.app.presentation.theme.PixelSurfaceDark
import com.pixelpocket.app.presentation.theme.PixelTextPrimary
import com.pixelpocket.app.presentation.theme.PixelTextSecondary
import com.pixelpocket.app.presentation.theme.WarningOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WishlistDetailScreen(
    viewModel: WishlistDetailViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Long) -> Unit
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.deleteSuccess) {
        if (state.deleteSuccess) {
            onNavigateBack()
        }
    }

    if (state.showAddSavingsDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.onEvent(WishlistDetailEvent.HideAddSavingsDialog) },
            title = {
                Text(
                    text = "Add Savings",
                    style = MaterialTheme.typography.titleMedium,
                    color = PixelTextPrimary
                )
            },
            text = {
                Column {
                    Text(
                        text = "How much have you saved for \"${state.name}\"?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PixelTextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Remaining: ${state.remainingAmount}",
                        style = MaterialTheme.typography.labelMedium,
                        color = PixelTextSecondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    PixelNumberField(
                        value = state.savingsAmount,
                        onValueChange = { viewModel.onEvent(WishlistDetailEvent.SetSavingsAmount(it)) },
                        label = "Amount",
                        placeholder = "Enter amount",
                        prefix = "Rp",
                        isError = state.savingsError != null,
                        errorMessage = state.savingsError
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.onEvent(WishlistDetailEvent.ConfirmAddSavings) }) {
                    Text("Add", color = NewBadgeGreen)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onEvent(WishlistDetailEvent.HideAddSavingsDialog) }) {
                    Text("Cancel", color = PixelTextSecondary)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    if (state.showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.onEvent(WishlistDetailEvent.HideDeleteDialog) },
            title = {
                Text(
                    text = "Delete Item",
                    style = MaterialTheme.typography.titleMedium,
                    color = PixelTextPrimary
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete \"${state.name}\"? This action cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PixelTextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.onEvent(WishlistDetailEvent.ConfirmDelete) }) {
                    Text("Delete", color = ExpenseRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onEvent(WishlistDetailEvent.HideDeleteDialog) }) {
                    Text("Cancel", color = PixelTextSecondary)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Wishlist Detail") },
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
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = BrightOrange)
            }
        } else if (state.error != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = state.error ?: "Error loading item",
                    color = ExpenseRed
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .background(PixelSurfaceDark),
                    contentAlignment = Alignment.Center
                ) {
                    if (state.imageUrl != null) {
                        AsyncImage(
                            model = state.imageUrl,
                            contentDescription = state.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = "No image",
                                modifier = Modifier.size(64.dp),
                                tint = PixelTextSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No image added",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PixelTextSecondary
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = PixelTextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        FunBadge(
                            text = if (state.isCompleted) "ACQUIRED" else state.priorityLabel.uppercase(),
                            type = when {
                                state.isCompleted -> BadgeType.Success
                                state.priority == Priority.HIGH -> BadgeType.Urgent
                                state.priority == Priority.MEDIUM -> BadgeType.Warning
                                else -> BadgeType.Muted
                            }
                        )
                    }

                    PixelCard(
                        modifier = Modifier.fillMaxWidth(),
                        type = if (state.isCompleted) PixelCardType.Hero else PixelCardType.Elevated,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Saved",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (state.isCompleted) Color.White.copy(alpha = 0.7f) else PixelTextSecondary
                                    )
                                    Text(
                                        text = state.savedAmount,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = NewBadgeGreen
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Goal",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (state.isCompleted) Color.White.copy(alpha = 0.7f) else PixelTextSecondary
                                    )
                                    Text(
                                        text = state.targetAmount,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (state.isCompleted) Color.White else PixelTextPrimary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            LinearProgressIndicator(
                                progress = { state.progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(6.dp)),
                                color = if (state.isCompleted) NewBadgeGreen else BrightOrange,
                                trackColor = if (state.isCompleted) Color.White.copy(alpha = 0.2f) else BrightOrange.copy(alpha = 0.2f)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = state.progressPercent,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (state.isCompleted) Color.White else BrightOrange
                                )
                                if (!state.isCompleted) {
                                    Text(
                                        text = "${state.remainingAmount} to go",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PixelTextSecondary
                                    )
                                } else {
                                    Text(
                                        text = "Goal reached!",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    if (!state.notes.isNullOrBlank()) {
                        PixelCard(
                            modifier = Modifier.fillMaxWidth(),
                            type = PixelCardType.Default,
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            Column {
                                Text(
                                    text = "Notes",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PixelTextSecondary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = state.notes!!,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PixelTextPrimary
                                )
                            }
                        }
                    }

                    PixelCard(
                        modifier = Modifier.fillMaxWidth(),
                        type = PixelCardType.Default,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (state.targetDate != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarToday,
                                        contentDescription = null,
                                        tint = WarningOrange,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Target Date",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PixelTextSecondary
                                        )
                                        Text(
                                            text = state.targetDate!!,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = PixelTextPrimary
                                        )
                                    }
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = PixelCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "Created",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PixelTextSecondary
                                    )
                                    Text(
                                        text = state.createdAt,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = PixelTextPrimary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (!state.isCompleted) {
                        PixelButton(
                            text = "Add Savings",
                            onClick = { viewModel.onEvent(WishlistDetailEvent.ShowAddSavingsDialog) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PixelButton(
                            text = "Edit",
                            onClick = { onNavigateToEdit(state.id) },
                            modifier = Modifier.weight(1f)
                        )
                        PixelButton(
                            text = "Delete",
                            onClick = { viewModel.onEvent(WishlistDetailEvent.ShowDeleteDialog) },
                            modifier = Modifier.weight(1f),
                            type = PixelButtonType.Danger
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
