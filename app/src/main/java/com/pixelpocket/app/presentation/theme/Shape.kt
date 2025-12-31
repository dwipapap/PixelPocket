package com.pixelpocket.app.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp

// ============================================
// PIXEL ART SHAPES - Sharp, Blocky Design
// ============================================

// No rounded corners for true pixel art look
val Shapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(0.dp),
    extraLarge = RoundedCornerShape(0.dp)
)

// Custom pixel shapes
val PixelCornerSmall = RoundedCornerShape(2.dp)
val PixelCornerMedium = RoundedCornerShape(4.dp)
val PixelCornerLarge = RoundedCornerShape(8.dp)

// Block shapes for game-like UI
val PixelRect = RectangleShape
val PixelBox = RoundedCornerShape(0.dp)

// Helper extension to get pixel corner radius
fun pixelCorner(radius: Int): RoundedCornerShape = RoundedCornerShape(radius.dp)

// Extension to get border stroke width for pixel effect
val PixelBorderThin: Dp = 1.dp
val PixelBorderNormalShape: Dp = 2.dp
val PixelBorderThick: Dp = 3.dp

