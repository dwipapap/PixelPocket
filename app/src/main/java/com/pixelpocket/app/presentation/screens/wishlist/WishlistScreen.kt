package com.pixelpocket.app.presentation.screens.wishlist

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pixelpocket.app.presentation.components.common.PixelCard
import com.pixelpocket.app.presentation.components.common.PixelCardType
import com.pixelpocket.app.presentation.components.common.BadgeType
import com.pixelpocket.app.presentation.components.common.FunBadge
import com.pixelpocket.app.presentation.components.common.PixelTextField
import com.pixelpocket.app.presentation.theme.BrightOrange
import com.pixelpocket.app.presentation.theme.CreamBackground
import com.pixelpocket.app.presentation.theme.DeepCharcoal
import com.pixelpocket.app.presentation.theme.ElectricBlue
import com.pixelpocket.app.presentation.theme.NewBadgeGreen
import com.pixelpocket.app.presentation.theme.PixelExpenseRed
import com.pixelpocket.app.presentation.theme.PixelTextPrimary
import com.pixelpocket.app.presentation.theme.PixelTextSecondary
import com.pixelpocket.app.presentation.theme.SellingFastRed
import com.pixelpocket.app.presentation.theme.SoldOutGray
import com.pixelpocket.app.presentation.theme.VividYellow

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WishlistScreen(
    viewModel: WishlistViewModel = hiltViewModel(),
    onNavigateToAddWishlist: () -> Unit,
    onNavigateToEditWishlist: (Long) -> Unit,
    onNavigateToDetail: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    if (uiState.showDeleteDialog && uiState.itemToDelete != null) {
        AlertDialog(
            onDismissRequest = { viewModel.onEvent(WishlistEvent.HideDeleteDialog) },
            title = {
                Text(
                    text = "Delete Wishlist Item",
                    style = MaterialTheme.typography.titleMedium,
                    color = PixelTextPrimary
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete \"${uiState.itemToDelete?.name}\"?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PixelTextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.onEvent(WishlistEvent.ConfirmDelete) }) {
                    Text("Delete", color = PixelExpenseRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onEvent(WishlistEvent.HideDeleteDialog) }) {
                    Text("Cancel", color = PixelTextSecondary)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
    
    if (uiState.showAddSavingsDialog && uiState.selectedItemForSavings != null) {
        AlertDialog(
            onDismissRequest = { viewModel.onEvent(WishlistEvent.HideAddSavingsDialog) },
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
                        text = "How much have you saved for \"${uiState.selectedItemForSavings?.name}\"?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PixelTextSecondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Remaining: ${uiState.selectedItemForSavings?.remainingAmount}",
                        style = MaterialTheme.typography.labelMedium,
                        color = PixelTextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    PixelTextField(
                        value = uiState.savingsAmount,
                        onValueChange = { viewModel.onEvent(WishlistEvent.SetSavingsAmount(it)) },
                        label = "Amount",
                        placeholder = "Enter amount",
                        keyboardType = KeyboardType.Decimal,
                        isError = uiState.savingsError != null,
                        errorMessage = uiState.savingsError
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.onEvent(WishlistEvent.ConfirmAddSavings) }) {
                    Text("Add", color = NewBadgeGreen)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onEvent(WishlistEvent.HideAddSavingsDialog) }) {
                    Text("Cancel", color = PixelTextSecondary)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
    
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddWishlist,
                containerColor = BrightOrange,
                contentColor = Color.White,
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Wishlist")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = "Wishlist",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            if (uiState.activeItems.isEmpty()) {
                PixelCard(
                    modifier = Modifier.fillMaxWidth(),
                    type = PixelCardType.Default
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Wishlist",
                            modifier = Modifier.size(48.dp),
                            tint = VividYellow
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No wishlist items yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap + to add your dream items",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(
                        items = uiState.activeItems,
                        key = { it.id }
                    ) { item ->
                        val isGoalReached = item.progress >= 1f
                        
                        PixelCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .combinedClickable(
                                    onClick = { onNavigateToDetail(item.id) },
                                    onLongClick = { onNavigateToEditWishlist(item.id) }
                                ),
                            type = if (isGoalReached) PixelCardType.Hero else PixelCardType.Elevated,
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isGoalReached) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (isGoalReached) {
                                                 FunBadge(
                                                    text = "ACQUIRED",
                                                    type = BadgeType.Success
                                                )
                                            } else {
                                                FunBadge(
                                                    text = item.priorityLabel,
                                                    type = when (item.priorityLabel.uppercase()) {
                                                        "HIGH" -> BadgeType.Urgent
                                                        "MEDIUM" -> BadgeType.Warning
                                                        else -> BadgeType.Muted
                                                    }
                                                )
                                            }
                                        }
                                    }
                                    
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(
                                                if (isGoalReached) Color.White.copy(alpha = 0.2f) else ElectricBlue.copy(alpha = 0.1f), 
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CardGiftcard,
                                            contentDescription = "Gift",
                                            modifier = Modifier.size(24.dp),
                                            tint = if (isGoalReached) Color.White else ElectricBlue
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column {
                                        Text(
                                            text = "Saved",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isGoalReached) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                        Text(
                                            text = "${item.savedAmount}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = NewBadgeGreen
                                        )
                                    }
                                    
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "Goal",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isGoalReached) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                        Text(
                                            text = "${item.targetAmount}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isGoalReached) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                
                                LinearProgressIndicator(
                                    progress = { item.progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(12.dp)
                                        .clip(RoundedCornerShape(6.dp)),
                                    color = if (isGoalReached) NewBadgeGreen else BrightOrange,
                                    trackColor = if (isGoalReached) Color.White.copy(alpha = 0.2f) else BrightOrange.copy(alpha = 0.2f)
                                )
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                Text(
                                    text = if (item.progress < 1f) "Need ${item.remainingAmount} more" else "Goal reached!",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isGoalReached) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                    modifier = Modifier.align(Alignment.End)
                                )
                                if (item.progress >= 1f) {
                                     Icon(
                                        imageVector = Icons.Default.Celebration,
                                        contentDescription = "Celebration",
                                        modifier = Modifier.size(16.dp).align(Alignment.End),
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
