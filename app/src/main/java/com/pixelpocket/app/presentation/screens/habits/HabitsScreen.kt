package com.pixelpocket.app.presentation.screens.habits

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pixelpocket.app.presentation.components.common.BadgeType
import com.pixelpocket.app.presentation.components.common.FunBadge
import com.pixelpocket.app.presentation.components.common.PixelFilterChip
import com.pixelpocket.app.presentation.components.common.PixelCard
import com.pixelpocket.app.presentation.components.common.PixelCardType
import com.pixelpocket.app.presentation.components.habit.HabitCompletionAnimation
import com.pixelpocket.app.presentation.components.habit.LargeStreakBadge
import com.pixelpocket.app.presentation.components.habit.StreakBadge
import com.pixelpocket.app.presentation.components.habit.XpPopup
import com.pixelpocket.app.presentation.theme.BrightOrange
import com.pixelpocket.app.presentation.theme.PixelCategoryColors
import com.pixelpocket.app.presentation.theme.PixelExpenseRed
import com.pixelpocket.app.presentation.theme.PixelSurfaceMedium
import com.pixelpocket.app.presentation.theme.DarkNavy
import com.pixelpocket.app.presentation.theme.DeepCharcoal
import com.pixelpocket.app.presentation.theme.NewBadgeGreen
import com.pixelpocket.app.presentation.theme.PixelTextPrimary
import com.pixelpocket.app.presentation.theme.PixelTextSecondary
import com.pixelpocket.app.presentation.theme.SellingFastRed
import com.pixelpocket.app.presentation.theme.SoldOutGray
import com.pixelpocket.app.presentation.theme.VividYellow
import kotlin.math.roundToInt

enum class HabitFilter {
    ALL, TODAY, COMPLETED
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HabitsScreen(
    viewModel: HabitsViewModel = hiltViewModel(),
    onNavigateToAddHabit: () -> Unit,
    onNavigateToEditHabit: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedFilter by remember { mutableStateOf(HabitFilter.ALL) }
    var showConfetti by remember { mutableStateOf(false) }
    var rewardPopup by remember { mutableStateOf<RewardPopupState?>(null) }

    val filteredHabits = when (selectedFilter) {
        HabitFilter.ALL -> uiState.habits
        HabitFilter.TODAY -> uiState.habits.filter { !it.isCompleted }
        HabitFilter.COMPLETED -> uiState.habits.filter { it.isCompleted }
    }
    
    if (uiState.showDeleteDialog && uiState.habitToDelete != null) {
        AlertDialog(
            onDismissRequest = { viewModel.onDismissDeleteDialog() },
            title = {
                Text(
                    text = "Delete Habit",
                    style = MaterialTheme.typography.titleMedium,
                    color = PixelTextPrimary
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete \"${uiState.habitToDelete?.name}\"? This will also delete all completion history.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PixelTextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.onConfirmDelete() }) {
                    Text("Delete", color = PixelExpenseRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onDismissDeleteDialog() }) {
                    Text("Cancel", color = PixelTextSecondary)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddHabit,
                containerColor = BrightOrange,
                contentColor = Color.White,
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Habit")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            PullToRefreshBox(
                isRefreshing = uiState.isLoading,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Habits",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    PixelCard(
                        modifier = Modifier.fillMaxWidth(),
                        type = PixelCardType.Hero,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                             LargeStreakBadge(
                                currentStreak = uiState.currentStreak,
                                longestStreak = uiState.longestStreak,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    FilterTabs(
                        selectedFilter = selectedFilter,
                        onFilterSelected = { selectedFilter = it }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (uiState.habits.isEmpty()) {
                        EmptyHabitsState()
                    } else if (filteredHabits.isEmpty()) {
                        EmptyFilterState(selectedFilter)
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            items(
                                items = filteredHabits,
                                key = { it.id }
                            ) { habit ->
                                SwipeableHabitCard(
                                    habit = habit,
                                    onComplete = { completed ->
                                        viewModel.toggleHabitCompletion(habit.id, completed)
                                        if (completed) {
                                            showConfetti = true
                                            rewardPopup = RewardPopupState(
                                                habitId = habit.id,
                                                xp = habit.xpReward,
                                                coins = habit.coinReward
                                            )
                                        }
                                    },
                                    onClick = { onNavigateToEditHabit(habit.id) },
                                    onLongPress = { viewModel.onHabitLongPress(habit) }
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = showConfetti,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                HabitCompletionAnimation(
                    isVisible = showConfetti,
                    onAnimationEnd = { showConfetti = false },
                    modifier = Modifier.fillMaxSize()
                )
            }

            rewardPopup?.let { popup ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    XpPopup(
                        xpAmount = popup.xp,
                        coinAmount = popup.coins,
                        isVisible = true,
                        onAnimationEnd = { rewardPopup = null }
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterTabs(
    selectedFilter: HabitFilter,
    onFilterSelected: (HabitFilter) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HabitFilter.entries.forEach { filter ->
            PixelFilterChip(
                selected = selectedFilter == filter,
                onClick = { onFilterSelected(filter) },
                label = when (filter) {
                    HabitFilter.ALL -> "ALL"
                    HabitFilter.TODAY -> "TODAY"
                    HabitFilter.COMPLETED -> "DONE"
                }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SwipeableHabitCard(
    habit: HabitUiItem,
    onComplete: (Boolean) -> Unit,
    onClick: () -> Unit,
    onLongPress: () -> Unit
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    val swipeThreshold = 150f

    val animatedOffset by animateFloatAsState(
        targetValue = if (habit.isCompleted) 0f else offsetX,
        animationSpec = tween(if (offsetX == 0f) 300 else 0),
        label = "swipe_offset"
    )

    val scale by animateFloatAsState(
        targetValue = if (offsetX > swipeThreshold * 0.7f) 1.02f else 1f,
        animationSpec = tween(150),
        label = "card_scale"
    )

    val habitColor = habit.colorIndex?.let { 
        PixelCategoryColors.getOrNull(it) 
    } ?: BrightOrange

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        if (offsetX > 0 && !habit.isCompleted) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(MaterialTheme.shapes.medium)
                    .background(NewBadgeGreen),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.padding(start = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Complete",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "COMPLETE",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        PixelCard(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                .scale(scale)
                .pointerInput(habit.isCompleted) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (!habit.isCompleted && offsetX > swipeThreshold) {
                                onComplete(true)
                            }
                            offsetX = 0f
                        },
                        onDragCancel = {
                            offsetX = 0f
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            if (!habit.isCompleted) {
                                offsetX = (offsetX + dragAmount).coerceIn(0f, 200f)
                            }
                        }
                    )
                }
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongPress
                ),
            type = if (habit.isCompleted) PixelCardType.Default else PixelCardType.Elevated,
            contentPadding = PaddingValues(0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(
                                if (habit.isCompleted) SoldOutGray.copy(alpha = 0.2f)
                                else habitColor.copy(alpha = 0.2f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (habit.isCompleted) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Completed",
                                tint = SoldOutGray,
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            Text(
                                text = habit.icon,
                                fontSize = 24.sp
                            )
                        }
                    }

                    Column {
                        Text(
                            text = habit.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (habit.isCompleted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface,
                            textDecoration = if (habit.isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StreakBadge(
                                streak = habit.streak,
                                animate = habit.streak > 0
                            )
                            if (!habit.isCompleted) {
                                FunBadge(
                                    text = "+${habit.xpReward} XP",
                                    type = BadgeType.Warning
                                )
                            }
                        }
                    }
                }

                if (!habit.isCompleted) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Swipe",
                            style = MaterialTheme.typography.labelSmall,
                            color = NewBadgeGreen.copy(alpha = 0.7f)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Swipe right to complete",
                            tint = NewBadgeGreen.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHabitsState() {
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
            Text(
                text = "\uD83D\uDCCB",
                style = MaterialTheme.typography.displayMedium
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No habits yet",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tap + to create your first habit",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyFilterState(filter: HabitFilter) {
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
            Text(
                text = when (filter) {
                    HabitFilter.TODAY -> "\uD83C\uDF89"
                    HabitFilter.COMPLETED -> "\uD83D\uDCAA"
                    else -> "\uD83D\uDCCB"
                },
                style = MaterialTheme.typography.displayMedium
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = when (filter) {
                    HabitFilter.TODAY -> "All habits completed!"
                    HabitFilter.COMPLETED -> "No completed habits yet"
                    else -> "No habits"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private data class RewardPopupState(
    val habitId: Long,
    val xp: Int,
    val coins: Int
)


