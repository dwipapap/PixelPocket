package com.pixelpocket.app.presentation.components.character

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pixelpocket.app.presentation.theme.PixelCyan
import com.pixelpocket.app.presentation.theme.PixelGreen
import com.pixelpocket.app.presentation.theme.PixelOrange
import com.pixelpocket.app.presentation.theme.PixelPinkLight
import com.pixelpocket.app.presentation.theme.PixelPurple
import com.pixelpocket.app.presentation.theme.PastelYellow

enum class CharacterType {
    SAKURA, LUNA, MOCHI, KIRA
}

enum class OutfitType {
    DEFAULT, CASUAL, FANCY, SPORTY, COZY
}

enum class AccessoryType {
    NONE, BOW, HAT, GLASSES, CROWN, HEADPHONES
}

@Immutable
data class CharacterAppearance(
    val characterType: CharacterType = CharacterType.SAKURA,
    val outfit: OutfitType = OutfitType.DEFAULT,
    val accessory: AccessoryType = AccessoryType.NONE,
    val backgroundColor: Color = PixelPinkLight.copy(alpha = 0.3f)
)

@Composable
fun CharacterCanvas(
    appearance: CharacterAppearance,
    modifier: Modifier = Modifier,
    size: Dp = 150.dp,
    animationState: CharacterAnimationState = CharacterAnimationState.IDLE,
    showBackground: Boolean = true
) {
    val animationDuration = remember(animationState) {
        when (animationState) {
            CharacterAnimationState.IDLE -> 2000
            CharacterAnimationState.HAPPY -> 1000
            CharacterAnimationState.CELEBRATE -> 500
        }
    }
    
    val bounceTarget = remember(animationState) {
        when (animationState) {
            CharacterAnimationState.IDLE -> 3f
            CharacterAnimationState.HAPPY -> 6f
            CharacterAnimationState.CELEBRATE -> 10f
        }
    }
    
    val infiniteTransition = rememberInfiniteTransition(label = "char")
    
    val bounceOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = bounceTarget,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = animationDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounce"
    )
    
    val colors = remember(appearance.characterType) { getCharacterColors(appearance.characterType) }
    val outfitColor = remember(appearance.outfit) { getOutfitColor(appearance.outfit) }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (showBackground) {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(RoundedCornerShape(16.dp))
                    .background(appearance.backgroundColor)
            )
        }
        
        Canvas(
            modifier = Modifier
                .size(size * 0.8f)
        ) {
            val canvasSize = this.size
            val pixelSize = canvasSize.width / 16f
            
            drawCharacterOptimized(
                characterType = appearance.characterType,
                outfit = appearance.outfit,
                accessory = appearance.accessory,
                pixelSize = pixelSize,
                bounceOffset = bounceOffset,
                colors = colors,
                outfitColor = outfitColor
            )
        }
    }
}

private fun DrawScope.drawCharacterOptimized(
    characterType: CharacterType,
    outfit: OutfitType,
    accessory: AccessoryType,
    pixelSize: Float,
    bounceOffset: Float,
    colors: CharacterColors,
    outfitColor: Color
) {
    drawBody(colors.skin, outfitColor, pixelSize, bounceOffset)
    drawFaceOptimized(colors.skin, colors.hair, colors.eyes, pixelSize, bounceOffset)
    drawHair(colors.hair, characterType, pixelSize, bounceOffset)
    drawAccessory(accessory, pixelSize, bounceOffset)
}

private fun DrawScope.drawFaceOptimized(
    skinColor: Color,
    hairColor: Color,
    eyeColor: Color,
    pixelSize: Float,
    bounceOffset: Float
) {
    val centerX = size.width / 2
    val headY = size.height * 0.15f + bounceOffset
    
    for (row in 0..7) {
        val rowWidth = when (row) {
            0 -> 6
            1, 2 -> 8
            3, 4, 5 -> 10
            6 -> 8
            7 -> 6
            else -> 4
        }
        val startX = centerX - (rowWidth / 2f) * pixelSize
        
        drawRect(
            color = skinColor,
            topLeft = Offset(startX, headY + row * pixelSize),
            size = Size(rowWidth * pixelSize, pixelSize)
        )
    }
    
    val eyeY = headY + 3 * pixelSize
    val eyeWidth = pixelSize * 1.5f
    
    drawRect(
        color = eyeColor,
        topLeft = Offset(centerX - 3 * pixelSize, eyeY),
        size = Size(eyeWidth, pixelSize * 2)
    )
    drawRect(
        color = eyeColor,
        topLeft = Offset(centerX + 1.5f * pixelSize, eyeY),
        size = Size(eyeWidth, pixelSize * 2)
    )
    
    drawRect(
        color = Color.White,
        topLeft = Offset(centerX - 2.5f * pixelSize, eyeY + pixelSize * 0.3f),
        size = Size(pixelSize * 0.6f, pixelSize * 0.6f)
    )
    drawRect(
        color = Color.White,
        topLeft = Offset(centerX + 2f * pixelSize, eyeY + pixelSize * 0.3f),
        size = Size(pixelSize * 0.6f, pixelSize * 0.6f)
    )
    
    val blushColor = PixelPinkLight.copy(alpha = 0.5f)
    drawRect(
        color = blushColor,
        topLeft = Offset(centerX - 4.5f * pixelSize, eyeY + 2 * pixelSize),
        size = Size(pixelSize * 1.5f, pixelSize)
    )
    drawRect(
        color = blushColor,
        topLeft = Offset(centerX + 3 * pixelSize, eyeY + 2 * pixelSize),
        size = Size(pixelSize * 1.5f, pixelSize)
    )
    
    val mouthY = headY + 6 * pixelSize
    drawRect(
        color = PixelPinkLight,
        topLeft = Offset(centerX - pixelSize, mouthY),
        size = Size(pixelSize * 2, pixelSize * 0.8f)
    )
}

private fun DrawScope.drawBody(
    skinColor: Color,
    outfitColor: Color,
    pixelSize: Float,
    bounceOffset: Float
) {
    val centerX = size.width / 2
    val startY = size.height * 0.45f + bounceOffset
    
    for (row in 0..5) {
        val rowWidth = when (row) {
            0 -> 6
            1 -> 8
            2, 3 -> 10
            4, 5 -> 8
            else -> 6
        }
        val startX = centerX - (rowWidth / 2f) * pixelSize
        
        for (col in 0 until rowWidth) {
            drawRect(
                color = outfitColor,
                topLeft = Offset(startX + col * pixelSize, startY + row * pixelSize),
                size = Size(pixelSize, pixelSize)
            )
        }
    }
    
    val armY = startY + pixelSize
    drawRect(
        color = skinColor,
        topLeft = Offset(centerX - 6 * pixelSize, armY),
        size = Size(pixelSize, pixelSize * 2)
    )
    drawRect(
        color = skinColor,
        topLeft = Offset(centerX + 5 * pixelSize, armY),
        size = Size(pixelSize, pixelSize * 2)
    )
}

private fun DrawScope.drawHair(
    hairColor: Color,
    characterType: CharacterType,
    pixelSize: Float,
    bounceOffset: Float
) {
    val centerX = size.width / 2
    val hairY = size.height * 0.08f + bounceOffset
    
    when (characterType) {
        CharacterType.SAKURA -> {
            for (row in 0..3) {
                val rowWidth = when (row) {
                    0 -> 8
                    1 -> 10
                    2 -> 12
                    3 -> 10
                    else -> 8
                }
                val startX = centerX - (rowWidth / 2f) * pixelSize
                for (col in 0 until rowWidth) {
                    drawRect(
                        color = hairColor,
                        topLeft = Offset(startX + col * pixelSize, hairY + row * pixelSize),
                        size = Size(pixelSize, pixelSize)
                    )
                }
            }
            for (row in 0..4) {
                drawRect(
                    color = hairColor,
                    topLeft = Offset(centerX - 6.5f * pixelSize, hairY + 2 * pixelSize + row * pixelSize),
                    size = Size(pixelSize * 1.5f, pixelSize)
                )
                drawRect(
                    color = hairColor,
                    topLeft = Offset(centerX + 5 * pixelSize, hairY + 2 * pixelSize + row * pixelSize),
                    size = Size(pixelSize * 1.5f, pixelSize)
                )
            }
        }
        CharacterType.LUNA -> {
            for (row in 0..4) {
                val rowWidth = when (row) {
                    0 -> 6
                    1 -> 10
                    2 -> 12
                    3, 4 -> 14
                    else -> 8
                }
                val startX = centerX - (rowWidth / 2f) * pixelSize
                for (col in 0 until rowWidth) {
                    drawRect(
                        color = hairColor,
                        topLeft = Offset(startX + col * pixelSize, hairY + row * pixelSize),
                        size = Size(pixelSize, pixelSize)
                    )
                }
            }
        }
        CharacterType.MOCHI -> {
            for (row in 0..2) {
                val rowWidth = when (row) {
                    0 -> 10
                    1 -> 12
                    2 -> 10
                    else -> 8
                }
                val startX = centerX - (rowWidth / 2f) * pixelSize
                for (col in 0 until rowWidth) {
                    drawRect(
                        color = hairColor,
                        topLeft = Offset(startX + col * pixelSize, hairY + row * pixelSize),
                        size = Size(pixelSize, pixelSize)
                    )
                }
            }
            drawCircle(
                color = hairColor,
                radius = pixelSize * 2.5f,
                center = Offset(centerX - 5 * pixelSize, hairY + 3 * pixelSize)
            )
            drawCircle(
                color = hairColor,
                radius = pixelSize * 2.5f,
                center = Offset(centerX + 5 * pixelSize, hairY + 3 * pixelSize)
            )
        }
        CharacterType.KIRA -> {
            for (row in 0..3) {
                val rowWidth = when (row) {
                    0 -> 4
                    1 -> 8
                    2 -> 10
                    3 -> 8
                    else -> 6
                }
                val startX = centerX - (rowWidth / 2f) * pixelSize
                for (col in 0 until rowWidth) {
                    drawRect(
                        color = hairColor,
                        topLeft = Offset(startX + col * pixelSize, hairY + row * pixelSize),
                        size = Size(pixelSize, pixelSize)
                    )
                }
            }
            val spikeColor = hairColor.copy(alpha = 0.8f)
            for (i in 0..2) {
                val path = Path().apply {
                    moveTo(centerX - 3 * pixelSize + i * 3 * pixelSize, hairY)
                    lineTo(centerX - 2 * pixelSize + i * 3 * pixelSize, hairY - 2 * pixelSize)
                    lineTo(centerX - 1 * pixelSize + i * 3 * pixelSize, hairY)
                    close()
                }
                drawPath(path, spikeColor)
            }
        }
    }
}

private fun DrawScope.drawAccessory(
    accessory: AccessoryType,
    pixelSize: Float,
    bounceOffset: Float
) {
    val centerX = size.width / 2
    val accessoryY = size.height * 0.05f + bounceOffset
    
    when (accessory) {
        AccessoryType.NONE -> {}
        AccessoryType.BOW -> {
            val bowColor = PixelPinkLight
            drawCircle(
                color = bowColor,
                radius = pixelSize * 2f,
                center = Offset(centerX + 4 * pixelSize, accessoryY + 3 * pixelSize)
            )
            drawCircle(
                color = bowColor,
                radius = pixelSize * 2f,
                center = Offset(centerX + 7 * pixelSize, accessoryY + 3 * pixelSize)
            )
            drawCircle(
                color = bowColor.copy(alpha = 0.8f),
                radius = pixelSize,
                center = Offset(centerX + 5.5f * pixelSize, accessoryY + 3 * pixelSize)
            )
        }
        AccessoryType.HAT -> {
            val hatColor = PixelPurple
            drawRect(
                color = hatColor,
                topLeft = Offset(centerX - 5 * pixelSize, accessoryY),
                size = Size(pixelSize * 10, pixelSize * 3)
            )
            drawRect(
                color = hatColor,
                topLeft = Offset(centerX - 7 * pixelSize, accessoryY + 3 * pixelSize),
                size = Size(pixelSize * 14, pixelSize * 1.5f)
            )
        }
        AccessoryType.GLASSES -> {
            val glassesColor = Color(0xFF4A4A4A)
            val glassesY = size.height * 0.25f + bounceOffset
            drawRect(
                color = glassesColor,
                topLeft = Offset(centerX - 4.5f * pixelSize, glassesY),
                size = Size(pixelSize * 3, pixelSize * 2)
            )
            drawRect(
                color = glassesColor,
                topLeft = Offset(centerX + 1.5f * pixelSize, glassesY),
                size = Size(pixelSize * 3, pixelSize * 2)
            )
            drawRect(
                color = glassesColor,
                topLeft = Offset(centerX - 1.5f * pixelSize, glassesY + pixelSize * 0.5f),
                size = Size(pixelSize * 3, pixelSize * 0.5f)
            )
        }
        AccessoryType.CROWN -> {
            val crownColor = PastelYellow
            val crownY = accessoryY - pixelSize
            drawRect(
                color = crownColor,
                topLeft = Offset(centerX - 4 * pixelSize, crownY + 2 * pixelSize),
                size = Size(pixelSize * 8, pixelSize * 2)
            )
            for (i in 0..2) {
                val path = Path().apply {
                    moveTo(centerX - 3 * pixelSize + i * 3 * pixelSize, crownY + 2 * pixelSize)
                    lineTo(centerX - 2 * pixelSize + i * 3 * pixelSize, crownY)
                    lineTo(centerX - 1 * pixelSize + i * 3 * pixelSize, crownY + 2 * pixelSize)
                    close()
                }
                drawPath(path, crownColor)
            }
            drawCircle(
                color = PixelPinkLight,
                radius = pixelSize * 0.6f,
                center = Offset(centerX - 2 * pixelSize, crownY + pixelSize)
            )
            drawCircle(
                color = PixelCyan,
                radius = pixelSize * 0.6f,
                center = Offset(centerX + 1 * pixelSize, crownY + pixelSize)
            )
        }
        AccessoryType.HEADPHONES -> {
            val hpColor = PixelCyan
            val hpY = size.height * 0.12f + bounceOffset
            drawRect(
                color = hpColor,
                topLeft = Offset(centerX - 6 * pixelSize, hpY),
                size = Size(pixelSize * 12, pixelSize * 1.5f)
            )
            drawCircle(
                color = hpColor,
                radius = pixelSize * 2f,
                center = Offset(centerX - 5.5f * pixelSize, hpY + 4 * pixelSize)
            )
            drawCircle(
                color = hpColor,
                radius = pixelSize * 2f,
                center = Offset(centerX + 5.5f * pixelSize, hpY + 4 * pixelSize)
            )
        }
    }
}

private data class CharacterColors(
    val skin: Color,
    val hair: Color,
    val eyes: Color
)

private fun getCharacterColors(type: CharacterType): CharacterColors = when (type) {
    CharacterType.SAKURA -> CharacterColors(
        skin = Color(0xFFFFE4D6),
        hair = Color(0xFFE91E63),
        eyes = Color(0xFF5D4037)
    )
    CharacterType.LUNA -> CharacterColors(
        skin = Color(0xFFFFF0E6),
        hair = Color(0xFF9C27B0),
        eyes = Color(0xFF3F51B5)
    )
    CharacterType.MOCHI -> CharacterColors(
        skin = Color(0xFFFFE8D0),
        hair = Color(0xFFFFA726),
        eyes = Color(0xFF4CAF50)
    )
    CharacterType.KIRA -> CharacterColors(
        skin = Color(0xFFF5E6D3),
        hair = Color(0xFF00BCD4),
        eyes = Color(0xFFFF5722)
    )
}

private fun getOutfitColor(outfit: OutfitType): Color = when (outfit) {
    OutfitType.DEFAULT -> PixelPinkLight
    OutfitType.CASUAL -> PixelCyan
    OutfitType.FANCY -> PixelPurple
    OutfitType.SPORTY -> PixelGreen
    OutfitType.COZY -> PixelOrange
}

enum class CharacterAnimationState {
    IDLE, HAPPY, CELEBRATE
}
