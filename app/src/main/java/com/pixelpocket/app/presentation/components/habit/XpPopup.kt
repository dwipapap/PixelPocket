package com.pixelpocket.app.presentation.components.habit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelpocket.app.presentation.theme.GoldCoin
import com.pixelpocket.app.presentation.theme.XpPurple
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun XpPopup(
    xpAmount: Int,
    coinAmount: Int,
    isVisible: Boolean,
    onAnimationEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isVisible) return

    val offsetY = remember { Animatable(0f) }
    val alpha = remember { Animatable(1f) }
    val scale = remember { Animatable(0.5f) }

    LaunchedEffect(isVisible) {
        if (isVisible) {
            offsetY.snapTo(0f)
            alpha.snapTo(1f)
            scale.snapTo(0.5f)

            scale.animateTo(
                targetValue = 1.2f,
                animationSpec = tween(150, easing = FastOutSlowInEasing)
            )
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(100, easing = FastOutSlowInEasing)
            )

            launch {
                offsetY.animateTo(
                    targetValue = -80f,
                    animationSpec = tween(800, easing = FastOutSlowInEasing)
                )
            }

            delay(400)

            alpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(400, easing = FastOutSlowInEasing)
            )

            onAnimationEnd()
        }
    }

    Box(
        modifier = modifier
            .offset { IntOffset(0, offsetY.value.toInt()) }
            .alpha(alpha.value)
            .scale(scale.value)
            .background(
                color = Color.White.copy(alpha = 0.95f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "\u2B50",
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "+$xpAmount",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = XpPurple
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "\uD83D\uDCB0",
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "+$coinAmount",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = GoldCoin
            )
        }
    }
}

@Composable
fun SingleRewardPopup(
    amount: Int,
    emoji: String,
    color: Color,
    isVisible: Boolean,
    onAnimationEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isVisible) return

    val offsetY = remember { Animatable(0f) }
    val alpha = remember { Animatable(1f) }
    val scale = remember { Animatable(0.5f) }

    LaunchedEffect(isVisible) {
        if (isVisible) {
            offsetY.snapTo(0f)
            alpha.snapTo(1f)
            scale.snapTo(0.5f)

            scale.animateTo(
                targetValue = 1.3f,
                animationSpec = tween(150, easing = FastOutSlowInEasing)
            )
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(100, easing = FastOutSlowInEasing)
            )

            launch {
                offsetY.animateTo(
                    targetValue = -60f,
                    animationSpec = tween(600, easing = FastOutSlowInEasing)
                )
            }

            delay(300)

            alpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(300, easing = FastOutSlowInEasing)
            )

            onAnimationEnd()
        }
    }

    Box(
        modifier = modifier
            .offset { IntOffset(0, offsetY.value.toInt()) }
            .alpha(alpha.value)
            .scale(scale.value),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = emoji,
                fontSize = 20.sp
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "+$amount",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}
