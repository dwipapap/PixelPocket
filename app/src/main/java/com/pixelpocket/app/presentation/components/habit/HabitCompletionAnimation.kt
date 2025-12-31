package com.pixelpocket.app.presentation.components.habit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.pixelpocket.app.presentation.theme.GoldCoin
import com.pixelpocket.app.presentation.theme.PixelOrange
import com.pixelpocket.app.presentation.theme.PixelPurple
import com.pixelpocket.app.presentation.theme.PastelYellow
import com.pixelpocket.app.presentation.theme.XpPurple
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class ConfettiParticle(
    val x: Float,
    val y: Float,
    val velocityX: Float,
    val velocityY: Float,
    val rotation: Float,
    val rotationSpeed: Float,
    val color: Color,
    val size: Float
)

@Composable
fun HabitCompletionAnimation(
    isVisible: Boolean,
    onAnimationEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isVisible) return

    val animationProgress = remember { Animatable(0f) }
    val particles = remember {
        generateConfettiParticles(50)
    }

    LaunchedEffect(isVisible) {
        if (isVisible) {
            animationProgress.snapTo(0f)
            animationProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 1500,
                    easing = LinearEasing
                )
            )
            onAnimationEnd()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val progress = animationProgress.value
            val canvasWidth = size.width
            val canvasHeight = size.height

            particles.forEach { particle ->
                val time = progress * 2f
                val gravity = 500f * time * time

                val currentX = canvasWidth / 2 + particle.x + particle.velocityX * time * canvasWidth
                val currentY = canvasHeight / 3 + particle.y + particle.velocityY * time * canvasHeight + gravity

                if (currentY < canvasHeight && progress < 1f) {
                    val alpha = 1f - progress
                    val currentRotation = particle.rotation + particle.rotationSpeed * time * 360f
                    
                    drawCircle(
                        color = particle.color.copy(alpha = alpha),
                        radius = particle.size * (1f - progress * 0.3f),
                        center = Offset(currentX, currentY)
                    )
                }
            }
        }
    }
}

@Composable
fun SparkleAnimation(
    isVisible: Boolean,
    centerX: Float,
    centerY: Float,
    onAnimationEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isVisible) return

    val animationProgress = remember { Animatable(0f) }

    LaunchedEffect(isVisible) {
        if (isVisible) {
            animationProgress.snapTo(0f)
            animationProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 500,
                    easing = FastOutSlowInEasing
                )
            )
            onAnimationEnd()
        }
    }

    Canvas(modifier = modifier) {
        val progress = animationProgress.value
        val sparkleCount = 8
        val maxRadius = 60f

        for (i in 0 until sparkleCount) {
            val angle = (i * 360f / sparkleCount) * (Math.PI / 180f)
            val radius = maxRadius * progress
            val alpha = 1f - progress

            val sparkleX = centerX + (radius * cos(angle)).toFloat()
            val sparkleY = centerY + (radius * sin(angle)).toFloat()

            drawCircle(
                color = GoldCoin.copy(alpha = alpha.toFloat()),
                radius = 4f * (1f - progress * 0.5f),
                center = Offset(sparkleX, sparkleY)
            )
        }
    }
}

private fun generateConfettiParticles(count: Int): List<ConfettiParticle> {
    val colors = listOf(
        PixelOrange,
        PixelPurple,
        PastelYellow,
        GoldCoin,
        XpPurple
    )

    return List(count) {
        ConfettiParticle(
            x = Random.nextFloat() * 100f - 50f,
            y = Random.nextFloat() * 50f - 25f,
            velocityX = Random.nextFloat() * 0.6f - 0.3f,
            velocityY = Random.nextFloat() * -0.4f - 0.1f,
            rotation = Random.nextFloat() * 360f,
            rotationSpeed = Random.nextFloat() * 2f - 1f,
            color = colors.random(),
            size = Random.nextFloat() * 8f + 4f
        )
    }
}
