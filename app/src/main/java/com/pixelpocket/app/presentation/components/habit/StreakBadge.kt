package com.pixelpocket.app.presentation.components.habit

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelpocket.app.presentation.theme.ExpenseRed
import com.pixelpocket.app.presentation.theme.PastelOrange
import com.pixelpocket.app.presentation.theme.WarningOrange

@Composable
fun StreakBadge(
    streak: Int,
    modifier: Modifier = Modifier,
    animate: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "streak_fire")

    val fireScale by if (animate && streak > 0) {
        infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.2f,
            animationSpec = infiniteRepeatable(
                animation = tween(500),
                repeatMode = RepeatMode.Reverse
            ),
            label = "fire_scale"
        )
    } else {
        animateFloatAsState(
            targetValue = 1f,
            animationSpec = tween(0),
            label = "fire_static"
        )
    }

    val fireColor by animateColorAsState(
        targetValue = when {
            streak >= 30 -> ExpenseRed
            streak >= 14 -> WarningOrange
            streak >= 7 -> PastelOrange
            else -> WarningOrange.copy(alpha = 0.7f)
        },
        animationSpec = tween(300),
        label = "fire_color"
    )

    val backgroundColor by animateColorAsState(
        targetValue = when {
            streak >= 30 -> ExpenseRed.copy(alpha = 0.15f)
            streak >= 14 -> WarningOrange.copy(alpha = 0.15f)
            streak >= 7 -> PastelOrange.copy(alpha = 0.15f)
            else -> Color.Gray.copy(alpha = 0.1f)
        },
        animationSpec = tween(300),
        label = "bg_color"
    )

    Box(
        modifier = modifier
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "\uD83D\uDD25",
                fontSize = 14.sp,
                modifier = Modifier.scale(fireScale)
            )
            Text(
                text = "$streak",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (streak > 0) fireColor else Color.Gray
            )
        }
    }
}

@Composable
fun LargeStreakBadge(
    currentStreak: Int,
    longestStreak: Int,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "large_streak")

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        StreakStatItem(
            emoji = "\uD83D\uDD25",
            label = "Current Streak",
            value = "$currentStreak days",
            animate = currentStreak > 0,
            pulseScale = pulseScale
        )

        StreakStatItem(
            emoji = "\uD83C\uDFC6",
            label = "Longest",
            value = "$longestStreak days",
            animate = false,
            pulseScale = 1f
        )
    }
}

@Composable
private fun StreakStatItem(
    emoji: String,
    label: String,
    value: String,
    animate: Boolean,
    pulseScale: Float,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = emoji,
            fontSize = 24.sp,
            modifier = Modifier.scale(if (animate) pulseScale else 1f)
        )
        
        androidx.compose.foundation.layout.Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
