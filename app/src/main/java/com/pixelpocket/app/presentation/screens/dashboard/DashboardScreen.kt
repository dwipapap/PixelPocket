package com.pixelpocket.app.presentation.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pixelpocket.app.presentation.components.character.CharacterAnimationState
import com.pixelpocket.app.presentation.components.character.CharacterCanvas
import com.pixelpocket.app.presentation.components.common.BadgeType
import com.pixelpocket.app.presentation.components.common.FunBadge
import com.pixelpocket.app.presentation.components.common.PixelCard
import com.pixelpocket.app.presentation.components.common.PixelCardType
import com.pixelpocket.app.presentation.components.common.PixelProgressBar
import com.pixelpocket.app.presentation.theme.PixelBorderLight
import com.pixelpocket.app.presentation.theme.PixelBlue
import com.pixelpocket.app.presentation.theme.PixelCharcoal
import com.pixelpocket.app.presentation.theme.PixelCoinGold
import com.pixelpocket.app.presentation.theme.PixelExpenseRed
import com.pixelpocket.app.presentation.theme.PixelIncomeGreen
import com.pixelpocket.app.presentation.theme.PixelOrange
import com.pixelpocket.app.presentation.theme.PixelSurfaceMedium
import com.pixelpocket.app.presentation.theme.PixelTextPrimary
import com.pixelpocket.app.presentation.theme.PixelTextSecondary
import com.pixelpocket.app.presentation.theme.PixelYellowLight

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    onNavigateToFinance: () -> Unit,
    onNavigateToHabits: () -> Unit,
    onNavigateToWishlist: () -> Unit,
    onNavigateToCharacter: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Welcome back,",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PixelTextSecondary
                )
                Text(
                    text = uiState.username.ifEmpty { "Player" },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = PixelTextPrimary
                )
            }
            IconButton(
                onClick = onNavigateToSettings,
                modifier = Modifier
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(2.dp, PixelBorderLight, MaterialTheme.shapes.small)
            ) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = PixelTextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Character Card with XP
        PixelCard(
            modifier = Modifier.fillMaxWidth(),
            type = PixelCardType.Hero,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    CharacterCanvas(
                        appearance = uiState.characterAppearance,
                        size = 140.dp,
                        animationState = if (uiState.completedHabits == uiState.totalHabits && uiState.totalHabits > 0) {
                            CharacterAnimationState.CELEBRATE
                        } else if (uiState.completedHabits > 0) {
                            CharacterAnimationState.HAPPY
                        } else {
                            CharacterAnimationState.IDLE
                        },
                        showBackground = false
                    )

                    FunBadge(
                        text = "LVL ${uiState.level}",
                        type = BadgeType.Accent,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = uiState.username.ifEmpty { "Player" },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PixelTextPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "${uiState.currentXp}/${uiState.xpToNextLevel} XP",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PixelTextSecondary
                )

                Spacer(modifier = Modifier.height(12.dp))

                PixelProgressBar(
                    progress = uiState.xpProgress,
                    type = com.pixelpocket.app.presentation.components.common.ProgressBarType.Xp,
                    height = 16.dp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.small)
                        .background(PixelSurfaceMedium)
                        .border(2.dp, PixelBorderLight, MaterialTheme.shapes.small)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Paid,
                        contentDescription = "Coins",
                        tint = PixelCoinGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${uiState.coins} Coins",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PixelTextPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Today's Summary",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = PixelTextPrimary
            )
            Text(
                text = "SEE ALL >",
                style = MaterialTheme.typography.labelMedium,
                color = PixelBlue,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onNavigateToFinance() }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Income Card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(MaterialTheme.shapes.small)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                PixelIncomeGreen.copy(alpha = 0.15f),
                                MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    )
                    .border(2.dp, PixelIncomeGreen.copy(alpha = 0.5f), MaterialTheme.shapes.small)
                    .clickable { onNavigateToFinance() }
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(MaterialTheme.shapes.small)
                                .background(PixelIncomeGreen.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PixelIncomeGreen
                            )
                        }
                        Text(
                            text = "INCOME",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = PixelIncomeGreen
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = uiState.todayIncome,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = PixelTextPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Pixel indicator bars
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(5) {
                            Box(
                                modifier = Modifier
                                    .size(width = 10.dp, height = 6.dp)
                                    .clip(MaterialTheme.shapes.small)
                                    .background(PixelIncomeGreen.copy(alpha = 0.5f))
                            )
                        }
                    }
                }
            }

            // Expense Card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(MaterialTheme.shapes.small)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                PixelExpenseRed.copy(alpha = 0.15f),
                                MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    )
                    .border(2.dp, PixelExpenseRed.copy(alpha = 0.5f), MaterialTheme.shapes.small)
                    .clickable { onNavigateToFinance() }
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(MaterialTheme.shapes.small)
                                .background(PixelExpenseRed.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "-",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PixelExpenseRed
                            )
                        }
                        Text(
                            text = "EXPENSE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = PixelExpenseRed
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = uiState.todayExpense,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = PixelTextPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Pixel indicator bars
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(5) {
                            Box(
                                modifier = Modifier
                                    .size(width = 10.dp, height = 6.dp)
                                    .clip(MaterialTheme.shapes.small)
                                    .background(PixelExpenseRed.copy(alpha = 0.5f))
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Today's Habits",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = PixelTextPrimary
            )

            if (uiState.currentStreak > 0) {
                FunBadge(
                    text = "${uiState.currentStreak} DAY STREAK",
                    icon = Icons.Default.LocalFireDepartment,
                    type = BadgeType.Warning
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        PixelCard(
            modifier = Modifier.fillMaxWidth(),
            type = PixelCardType.Elevated
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daily Progress",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = PixelTextPrimary
                    )
                    Text(
                        text = "${uiState.completedHabits}/${uiState.totalHabits}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = PixelYellowLight
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                PixelProgressBar(
                    progress = if (uiState.totalHabits > 0) {
                        uiState.completedHabits.toFloat() / uiState.totalHabits.toFloat()
                    } else 0f,
                    type = com.pixelpocket.app.presentation.components.common.ProgressBarType.Streak,
                    height = 12.dp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (uiState.completedHabits == uiState.totalHabits && uiState.totalHabits > 0)
                            "All habits completed! Great job!"
                        else
                            "Keep going! You're doing great!",
                        style = MaterialTheme.typography.bodySmall,
                        color = PixelTextSecondary
                    )
                    if (uiState.completedHabits == uiState.totalHabits && uiState.totalHabits > 0) {
                        Icon(
                            Icons.Default.Celebration,
                            contentDescription = null,
                            tint = PixelYellowLight,
                            modifier = Modifier.padding(start = 4.dp).size(16.dp)
                        )
                    } else {
                        Icon(
                            Icons.Default.FitnessCenter,
                            contentDescription = null,
                            tint = PixelYellowLight,
                            modifier = Modifier.padding(start = 4.dp).size(16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
