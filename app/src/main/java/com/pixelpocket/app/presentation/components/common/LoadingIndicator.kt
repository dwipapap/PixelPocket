package com.pixelpocket.app.presentation.components.common

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pixelpocket.app.presentation.theme.PixelBlue
import com.pixelpocket.app.presentation.theme.PixelOrange
import com.pixelpocket.app.presentation.theme.PixelSurfaceDark
import com.pixelpocket.app.presentation.theme.PixelTextPrimary
import com.pixelpocket.app.presentation.theme.PixelXpPurple

// ============================================
// PIXEL LOADING TYPES
// ============================================

enum class LoadingType {
    Circular,
    Dots,
    Bouncing,
    PixelBlock
}

// ============================================
// PIXEL LOADING INDICATOR - Retro Game Style
// ============================================

@Composable
fun PixelLoadingIndicator(
    modifier: Modifier = Modifier,
    type: LoadingType = LoadingType.PixelBlock,
    size: Dp = 48.dp,
    color: Color = MaterialTheme.colorScheme.primary
) {
    when (type) {
        LoadingType.Circular -> {
            Box(
                modifier = modifier
                    .size(size)
                    .background(Color.Transparent)
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(size - 8.dp)
                        .background(
                            color.copy(alpha = 0.2f),
                            MaterialTheme.shapes.small
                        )
                )
                Box(
                    modifier = Modifier
                        .size((size - 8.dp) * 0.6f)
                        .background(color, MaterialTheme.shapes.small)
                )
            }
        }
        LoadingType.Dots -> {
            DotsLoadingIndicator(
                modifier = modifier,
                dotSize = size / 4,
                color = color
            )
        }
        LoadingType.Bouncing -> {
            BouncingDotsIndicator(
                modifier = modifier,
                dotSize = size / 4
            )
        }
        LoadingType.PixelBlock -> {
            PixelBlockLoadingIndicator(
                modifier = modifier,
                blockSize = size / 3,
                color = color
            )
        }
    }
}

@Composable
private fun DotsLoadingIndicator(
    modifier: Modifier = Modifier,
    dotSize: Dp = 12.dp,
    color: Color = MaterialTheme.colorScheme.primary
) {
    val infiniteTransition = rememberInfiniteTransition(label = "dots_loading")

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { index ->
            val alpha by infiniteTransition.animateFloat(
                initialValue = 0.3f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 600,
                        delayMillis = index * 200,
                        easing = LinearEasing
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot_alpha_$index"
            )

            Box(
                modifier = Modifier
                    .size(dotSize)
                    .alpha(alpha)
                    .background(color, MaterialTheme.shapes.small)
            )
        }
    }
}

@Composable
private fun BouncingDotsIndicator(
    modifier: Modifier = Modifier,
    dotSize: Dp = 12.dp
) {
    val colors = listOf(MaterialTheme.colorScheme.primary, PixelOrange, PixelXpPurple)
    val infiniteTransition = rememberInfiniteTransition(label = "bouncing_dots")

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        colors.forEachIndexed { index, color ->
            val scale by infiniteTransition.animateFloat(
                initialValue = 0.5f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 400,
                        delayMillis = index * 150,
                        easing = LinearEasing
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot_scale_$index"
            )

            Box(
                modifier = Modifier
                    .size(dotSize)
                    .scale(scale)
                    .background(color, MaterialTheme.shapes.small)
            )
        }
    }
}

@Composable
private fun PixelBlockLoadingIndicator(
    modifier: Modifier = Modifier,
    blockSize: Dp = 12.dp,
    color: Color = MaterialTheme.colorScheme.primary
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pixel_blocks")

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(5) { index ->
            val offset by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 300,
                        delayMillis = index * 50,
                        easing = LinearEasing
                    ),
                    repeatMode = RepeatMode.Restart
                ),
                label = "block_offset_$index"
            )

            val alpha by infiniteTransition.animateFloat(
                initialValue = 0.3f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 300,
                        delayMillis = index * 50,
                        easing = LinearEasing
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "block_alpha_$index"
            )

            Box(
                modifier = Modifier
                    .size(blockSize)
                    .alpha(alpha)
                    .background(color, MaterialTheme.shapes.small)
            )
        }
    }
}

@Composable
fun FullScreenLoading(
    modifier: Modifier = Modifier,
    message: String? = null
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PixelSurfaceDark),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PixelLoadingIndicator(
                type = LoadingType.PixelBlock,
                size = 64.dp
            )

            if (message != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PixelTextPrimary
                )
            }
        }
    }
}

@Composable
fun InlineLoading(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    color: Color = MaterialTheme.colorScheme.primary
) {
    PixelLoadingIndicator(
        modifier = modifier,
        type = LoadingType.PixelBlock,
        size = size,
        color = color
    )
}
