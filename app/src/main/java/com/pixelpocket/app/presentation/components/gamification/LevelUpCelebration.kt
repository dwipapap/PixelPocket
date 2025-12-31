package com.pixelpocket.app.presentation.components.gamification

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelpocket.app.presentation.theme.GoldCoin
import com.pixelpocket.app.presentation.theme.PixelOrange
import com.pixelpocket.app.presentation.theme.PixelPurple
import com.pixelpocket.app.presentation.theme.XpPurple
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun LevelUpCelebration(
    newLevel: Int,
    coinsAwarded: Int,
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showContent by remember { mutableStateOf(false) }
    
    LaunchedEffect(visible) {
        if (visible) {
            showContent = true
            delay(3500)
            showContent = false
            delay(300)
            onDismiss()
        }
    }
    
    AnimatedVisibility(
        visible = visible && showContent,
        enter = fadeIn(tween(300)) + scaleIn(tween(400)),
        exit = fadeOut(tween(300)) + scaleOut(tween(300)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) {
            ConfettiEffect()
            
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                PulsingStarEffect()
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "LEVEL UP!",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = GoldCoin
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                ShimmeringText(
                    text = "Level $newLevel",
                    fontSize = 48
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = GoldCoin,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "+$coinsAwarded coins",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldCoin
                    )
                }
            }
        }
    }
}

@Composable
private fun PulsingStarEffect() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_scale"
    )
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "star_rotation"
    )
    
    Box(
        modifier = Modifier
            .size(120.dp)
            .scale(scale),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            rotate(rotation) {
                val center = Offset(size.width / 2, size.height / 2)
                val colors = listOf(GoldCoin, PixelOrange, PixelPurple, GoldCoin)
                
                for (i in 0 until 8) {
                    val angle = i * 45f
                    rotate(angle, center) {
                        drawLine(
                            brush = Brush.linearGradient(colors),
                            start = center,
                            end = Offset(center.x, 0f),
                            strokeWidth = 4f
                        )
                    }
                }
            }
        }
        
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = GoldCoin,
            modifier = Modifier.size(64.dp)
        )
    }
}

@Composable
private fun ShimmeringText(
    text: String,
    fontSize: Int
) {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val shimmerProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_progress"
    )
    
    val shimmerColors = listOf(
        GoldCoin,
        Color.White,
        GoldCoin
    )

    Text(
        text = text,
        fontSize = fontSize.sp,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.displayLarge.copy(
            brush = Brush.linearGradient(
                colors = shimmerColors,
                start = Offset(shimmerProgress * 1000f - 500f, 0f),
                end = Offset(shimmerProgress * 1000f, 0f)
            )
        )
    )
}


@Composable
private fun ConfettiEffect() {
    val particles = remember {
        List(50) {
            ConfettiParticle(
                x = Random.nextFloat(),
                y = Random.nextFloat() * -0.5f,
                size = Random.nextFloat() * 10f + 5f,
                color = listOf(GoldCoin, PixelOrange, PixelPurple, XpPurple, Color.White).random(),
                speed = Random.nextFloat() * 0.3f + 0.2f,
                rotation = Random.nextFloat() * 360f,
                rotationSpeed = Random.nextFloat() * 10f - 5f
            )
        }
    }
    
    val progress = remember { Animatable(0f) }
    
    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(3000, easing = LinearEasing)
        )
    }
    
    Canvas(modifier = Modifier.fillMaxSize()) {
        particles.forEach { particle ->
            val currentY = particle.y + progress.value * particle.speed * 3f
            val currentRotation = particle.rotation + progress.value * particle.rotationSpeed * 100f
            
            if (currentY <= 1.2f) {
                rotate(currentRotation, Offset(particle.x * size.width, currentY * size.height)) {
                    drawRect(
                        color = particle.color,
                        topLeft = Offset(
                            particle.x * size.width - particle.size / 2,
                            currentY * size.height - particle.size / 2
                        ),
                        size = androidx.compose.ui.geometry.Size(particle.size, particle.size)
                    )
                }
            }
        }
    }
}

private data class ConfettiParticle(
    val x: Float,
    val y: Float,
    val size: Float,
    val color: Color,
    val speed: Float,
    val rotation: Float,
    val rotationSpeed: Float
)
