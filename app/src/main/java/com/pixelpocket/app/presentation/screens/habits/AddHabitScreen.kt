package com.pixelpocket.app.presentation.screens.habits

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pixelpocket.app.domain.model.Difficulty
import com.pixelpocket.app.domain.model.HabitFrequency
import com.pixelpocket.app.presentation.components.common.FullScreenLoading
import com.pixelpocket.app.presentation.components.common.PixelButton
import com.pixelpocket.app.presentation.components.common.PixelCard
import com.pixelpocket.app.presentation.components.common.PixelTextField
import com.pixelpocket.app.presentation.theme.PixelCategoryColors
import com.pixelpocket.app.presentation.theme.ExpenseRed
import com.pixelpocket.app.presentation.theme.GoldCoin
import com.pixelpocket.app.presentation.theme.PixelBorderLight
import com.pixelpocket.app.presentation.theme.PixelOrange
import com.pixelpocket.app.presentation.theme.PixelTextPrimary
import com.pixelpocket.app.presentation.theme.PixelTextSecondary
import com.pixelpocket.app.presentation.theme.XpPurple

private val habitIcons = listOf(
    "\uD83D\uDCAA", "\uD83C\uDFC3\u200D\u2642\uFE0F", "\uD83D\uDCDA", "\uD83E\uDDD8\u200D\u2640\uFE0F",
    "\uD83D\uDCA7", "\uD83C\uDF4E", "\uD83D\uDECF\uFE0F", "\u270D\uFE0F", "\uD83C\uDFAF", "\uD83E\uDDE0"
)

private val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddHabitScreen(
    onNavigateBack: () -> Unit,
    viewModel: AddHabitViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.saveSuccess) {
        if (state.saveSuccess) {
            onNavigateBack()
            viewModel.onEvent(AddHabitEvent.ResetSaveSuccess)
        }
    }

    LaunchedEffect(state.error) {
        state.error?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.onEvent(AddHabitEvent.ClearError)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (state.isEditMode) "Edit Habit" else "Add Habit",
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
                AddHabitContent(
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddHabitContent(
    state: AddHabitState,
    onEvent: (AddHabitEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PixelCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PixelTextField(
                    value = state.name,
                    onValueChange = { onEvent(AddHabitEvent.SetName(it)) },
                    label = "Habit Name",
                    placeholder = "e.g., Morning Exercise",
                    imeAction = ImeAction.Next,
                    isError = state.nameError != null,
                    errorMessage = state.nameError
                )

                PixelTextField(
                    value = state.description,
                    onValueChange = { onEvent(AddHabitEvent.SetDescription(it)) },
                    label = "Description (optional)",
                    placeholder = "Add notes about this habit",
                    singleLine = false,
                    maxLines = 3,
                    imeAction = ImeAction.Done
                )
            }
        }

        PixelCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Choose Icon",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    habitIcons.forEach { icon ->
                        val isSelected = state.selectedIcon == icon
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) PixelOrange.copy(alpha = 0.3f)
                                    else PixelBorderLight.copy(alpha = 0.5f)
                                )
                                .border(
                                    width = if (isSelected) 2.dp else 0.dp,
                                    color = if (isSelected) PixelOrange else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { onEvent(AddHabitEvent.SetIcon(icon)) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = icon,
                                fontSize = 24.sp
                            )
                        }
                    }
                }
            }
        }

        PixelCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Choose Color",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PixelCategoryColors.forEachIndexed { index, color ->
                        val isSelected = state.selectedColor == index
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 3.dp else 0.dp,
                                    color = if (isSelected) PixelTextPrimary else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { onEvent(AddHabitEvent.SetColor(index)) }
                        )
                    }
                }
            }
        }

        PixelCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Frequency",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )

                val frequencyIndex = when (state.frequency) {
                    HabitFrequency.DAILY -> 0
                    HabitFrequency.WEEKLY -> 1
                    HabitFrequency.CUSTOM -> 2
                }

                TabRow(
                    selectedTabIndex = frequencyIndex,
                    containerColor = Color.Transparent,
                    contentColor = PixelOrange,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[frequencyIndex]),
                            color = PixelOrange
                        )
                    }
                ) {
                    Tab(
                        selected = state.frequency == HabitFrequency.DAILY,
                        onClick = { onEvent(AddHabitEvent.SetFrequency(HabitFrequency.DAILY)) },
                        text = { Text("Daily") }
                    )
                    Tab(
                        selected = state.frequency == HabitFrequency.WEEKLY,
                        onClick = { onEvent(AddHabitEvent.SetFrequency(HabitFrequency.WEEKLY)) },
                        text = { Text("Weekly") }
                    )
                    Tab(
                        selected = state.frequency == HabitFrequency.CUSTOM,
                        onClick = { onEvent(AddHabitEvent.SetFrequency(HabitFrequency.CUSTOM)) },
                        text = { Text("Custom") }
                    )
                }

                if (state.frequency == HabitFrequency.CUSTOM) {
                    Spacer(modifier = Modifier.height(8.dp))

                    if (state.customDaysError != null) {
                        Text(
                            text = state.customDaysError,
                            style = MaterialTheme.typography.bodySmall,
                            color = ExpenseRed
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        dayNames.forEachIndexed { index, dayName ->
                            val dayOfWeek = index + 1
                            val isSelected = dayOfWeek in state.customDays

                            FilterChip(
                                selected = isSelected,
                                onClick = { onEvent(AddHabitEvent.ToggleDay(dayOfWeek)) },
                                label = {
                                    Text(
                                        text = dayName.take(2),
                                        style = MaterialTheme.typography.labelSmall,
                                        textAlign = TextAlign.Center
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PixelOrange,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.width(44.dp)
                            )
                        }
                    }
                }
            }
        }

        PixelCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Difficulty",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Difficulty.entries.forEach { difficulty ->
                        val isSelected = state.difficulty == difficulty
                        DifficultyChip(
                            difficulty = difficulty,
                            isSelected = isSelected,
                            onClick = { onEvent(AddHabitEvent.SetDifficulty(difficulty)) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = PixelBorderLight.copy(alpha = 0.3f),
                            shape = MaterialTheme.shapes.medium
                        )
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "XP Reward",
                            style = MaterialTheme.typography.labelMedium,
                            color = PixelTextSecondary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "\u2B50",
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "+${state.xpReward}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = XpPurple
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(32.dp)
                            .background(PixelBorderLight)
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Coin Reward",
                            style = MaterialTheme.typography.labelMedium,
                            color = PixelTextSecondary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "\uD83D\uDCB0",
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "+${state.coinReward}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = GoldCoin
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        PixelButton(
            text = if (state.isEditMode) "Update Habit" else "Create Habit",
            onClick = { onEvent(AddHabitEvent.SaveHabit) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isSaving
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun DifficultyChip(
    difficulty: Difficulty,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (label, emoji) = when (difficulty) {
        Difficulty.EASY -> "Easy" to "\uD83C\uDF3F"
        Difficulty.MEDIUM -> "Medium" to "\uD83D\uDD25"
        Difficulty.HARD -> "Hard" to "\uD83D\uDCAA"
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected) PixelOrange else PixelBorderLight.copy(alpha = 0.5f)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = emoji,
                fontSize = 20.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (isSelected) Color.White else PixelTextPrimary,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}
