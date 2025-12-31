package com.pixelpocket.app.presentation.components.character

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@Composable
fun AnimatedCharacter(
    appearance: CharacterAppearance,
    modifier: Modifier = Modifier,
    size: Dp = 150.dp,
    animationState: CharacterAnimationState = CharacterAnimationState.IDLE,
    onCelebrationComplete: (() -> Unit)? = null
) {
    var currentAnimation by remember { mutableStateOf(animationState) }
    
    LaunchedEffect(animationState) {
        currentAnimation = animationState
        if (animationState == CharacterAnimationState.CELEBRATE) {
            delay(2000)
            currentAnimation = CharacterAnimationState.HAPPY
            delay(1000)
            currentAnimation = CharacterAnimationState.IDLE
            onCelebrationComplete?.invoke()
        }
    }
    
    val scale by animateFloatAsState(
        targetValue = when (currentAnimation) {
            CharacterAnimationState.IDLE -> 1f
            CharacterAnimationState.HAPPY -> 1.05f
            CharacterAnimationState.CELEBRATE -> 1.1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )
    
    Box(
        modifier = modifier.scale(scale),
        contentAlignment = Alignment.Center
    ) {
        CharacterCanvas(
            appearance = appearance,
            size = size,
            animationState = currentAnimation
        )
    }
}

@Composable
fun CharacterWithReaction(
    appearance: CharacterAppearance,
    modifier: Modifier = Modifier,
    size: Dp = 150.dp,
    showReaction: Boolean = false,
    reactionType: ReactionType = ReactionType.HEART,
    onReactionComplete: () -> Unit = {}
) {
    var animState by remember { mutableStateOf(CharacterAnimationState.IDLE) }
    
    LaunchedEffect(showReaction) {
        if (showReaction) {
            animState = CharacterAnimationState.HAPPY
            delay(1500)
            animState = CharacterAnimationState.IDLE
            onReactionComplete()
        }
    }
    
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        AnimatedCharacter(
            appearance = appearance,
            size = size,
            animationState = animState
        )
        
        AnimatedVisibility(
            visible = showReaction,
            enter = scaleIn(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ) + fadeIn(),
            exit = scaleOut() + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 20.dp, y = (-10).dp)
        ) {
            ReactionBubble(reactionType = reactionType)
        }
    }
}

@Composable
fun JumpingCharacter(
    appearance: CharacterAppearance,
    modifier: Modifier = Modifier,
    size: Dp = 150.dp,
    isJumping: Boolean = false,
    onJumpComplete: () -> Unit = {}
) {
    val jumpOffset = remember { Animatable(0f) }
    
    LaunchedEffect(isJumping) {
        if (isJumping) {
            jumpOffset.animateTo(
                targetValue = -30f,
                animationSpec = tween(200, easing = FastOutSlowInEasing)
            )
            jumpOffset.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
            onJumpComplete()
        }
    }
    
    Box(
        modifier = modifier.offset { IntOffset(0, jumpOffset.value.roundToInt()) },
        contentAlignment = Alignment.Center
    ) {
        CharacterCanvas(
            appearance = appearance,
            size = size,
            animationState = if (isJumping) CharacterAnimationState.HAPPY else CharacterAnimationState.IDLE
        )
    }
}

@Composable
fun FloatingCharacter(
    appearance: CharacterAppearance,
    modifier: Modifier = Modifier,
    size: Dp = 150.dp
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        CharacterCanvas(
            appearance = appearance,
            size = size,
            animationState = CharacterAnimationState.IDLE,
            showBackground = false
        )
    }
}

enum class ReactionType {
    HEART, STAR, SPARKLE, COIN, XP
}

@Composable
private fun ReactionBubble(
    reactionType: ReactionType,
    modifier: Modifier = Modifier
) {
    val (vector, color) = remember(reactionType) {
        when (reactionType) {
            ReactionType.HEART -> Icons.Default.Favorite to Color(0xFFFF6B6B)
            ReactionType.STAR -> Icons.Default.Star to Color(0xFFFFD93D)
            ReactionType.SPARKLE -> Icons.Default.AutoAwesome to Color(0xFF6C5CE7)
            ReactionType.COIN -> Icons.Default.Paid to Color(0xFFFFD700)
            ReactionType.XP -> Icons.Default.Bolt to Color(0xFF00B894)
        }
    }
    
    Box(
        modifier = modifier.size(40.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = vector,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(32.dp)
        )
    }
}
