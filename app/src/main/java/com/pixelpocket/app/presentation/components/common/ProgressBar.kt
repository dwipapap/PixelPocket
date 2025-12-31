package com.pixelpocket.app.presentation.components.common

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pixelpocket.app.presentation.theme.PixelBorderLight
import com.pixelpocket.app.presentation.theme.PixelCoinGold
import com.pixelpocket.app.presentation.theme.PixelError
import com.pixelpocket.app.presentation.theme.PixelExpenseRed
import com.pixelpocket.app.presentation.theme.PixelIncomeGreen
import com.pixelpocket.app.presentation.theme.PixelSurfaceMedium
import com.pixelpocket.app.presentation.theme.PixelXpPurple
import com.pixelpocket.app.presentation.theme.PixelYellow

// ============================================
// PIXEL PROGRESS BAR TYPES
// ============================================

enum class ProgressBarType {
    Default,
    Xp,
    Budget,
    Savings,
    Streak
}

// ============================================
// PIXEL PROGRESS BAR - Retro Game Style
// ============================================

@Composable
fun PixelProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    type: ProgressBarType = ProgressBarType.Default,
    height: Dp = 12.dp,
    showPercentage: Boolean = false,
    animate: Boolean = true,
    label: String? = null,
    sublabel: String? = null
) {
    val clampedProgress = progress.coerceIn(0f, 1f)

    val animatedProgress by animateFloatAsState(
        targetValue = if (animate) clampedProgress else clampedProgress,
        animationSpec = tween(
            durationMillis = 500,
            easing = FastOutSlowInEasing
        ),
        label = "progress_animation"
    )

    val progressColors = when (type) {
        ProgressBarType.Default -> listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primary)
        ProgressBarType.Xp -> listOf(PixelXpPurple, PixelXpPurple.copy(alpha = 0.7f))
        ProgressBarType.Budget -> when {
            clampedProgress > 0.9f -> listOf(PixelError, PixelError.copy(alpha = 0.7f))
            clampedProgress > 0.75f -> listOf(PixelYellow, PixelYellow.copy(alpha = 0.7f))
            else -> listOf(PixelIncomeGreen, PixelIncomeGreen.copy(alpha = 0.7f))
        }
        ProgressBarType.Savings -> listOf(PixelCoinGold, PixelCoinGold.copy(alpha = 0.7f))
        ProgressBarType.Streak -> listOf(PixelYellow, PixelIncomeGreen)
    }

    Column(modifier = modifier) {
        if (label != null || sublabel != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                label?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                sublabel?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(MaterialTheme.shapes.small)
                .background(PixelSurfaceMedium)
                .border(
                    BorderStroke(1.dp, PixelBorderLight),
                    MaterialTheme.shapes.small
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxHeight()
                    .clip(MaterialTheme.shapes.small)
                    .background(
                        brush = Brush.horizontalGradient(progressColors)
                    )
            )

            if (showPercentage) {
                Text(
                    text = "${(clampedProgress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (clampedProgress > 0.5f) Color.White else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

// ============================================
// XP PROGRESS BAR - For levels
// ============================================

@Composable
fun XpProgressBar(
    currentXp: Int,
    requiredXp: Int,
    modifier: Modifier = Modifier,
    showLabel: Boolean = true
) {
    val progress = if (requiredXp > 0) currentXp.toFloat() / requiredXp else 0f

    PixelProgressBar(
        progress = progress,
        modifier = modifier,
        type = ProgressBarType.Xp,
        height = 16.dp,
        label = if (showLabel) "XP" else null,
        sublabel = if (showLabel) "$currentXp / $requiredXp" else null
    )
}

// ============================================
// BUDGET PROGRESS BAR - For spending tracking
// ============================================

@Composable
fun BudgetProgressBar(
    spent: Long,
    budget: Long,
    modifier: Modifier = Modifier,
    showLabel: Boolean = true,
    categoryName: String? = null
) {
    val progress = if (budget > 0) spent.toFloat() / budget else 0f

    PixelProgressBar(
        progress = progress,
        modifier = modifier,
        type = ProgressBarType.Budget,
        height = 10.dp,
        label = categoryName ?: if (showLabel) "Budget" else null,
        sublabel = if (showLabel) "${(progress * 100).toInt()}%" else null
    )
}

// ============================================
// SAVINGS PROGRESS BAR - For wishlist items
// ============================================

@Composable
fun SavingsProgressBar(
    saved: Long,
    target: Long,
    modifier: Modifier = Modifier,
    showLabel: Boolean = true,
    itemName: String? = null
) {
    val progress = if (target > 0) saved.toFloat() / target else 0f

    PixelProgressBar(
        progress = progress,
        modifier = modifier,
        type = ProgressBarType.Savings,
        height = 14.dp,
        showPercentage = true,
        label = itemName ?: if (showLabel) "Savings" else null
    )
}
