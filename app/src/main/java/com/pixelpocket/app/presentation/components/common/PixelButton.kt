package com.pixelpocket.app.presentation.components.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pixelpocket.app.presentation.theme.PixelBorderDark
import com.pixelpocket.app.presentation.theme.PixelBorderLight
import com.pixelpocket.app.presentation.theme.PixelHighlight
import com.pixelpocket.app.presentation.theme.PixelOrange
import com.pixelpocket.app.presentation.theme.PixelOrangeDark
import com.pixelpocket.app.presentation.theme.PixelShadow
import com.pixelpocket.app.presentation.theme.PixelSurfaceMedium

// ============================================
// PIXEL BUTTON TYPES
// ============================================

enum class PixelButtonType {
    Primary,   // Blue gradient with 3D effect
    Secondary, // Orange gradient for actions
    Success,   // Green for confirm/save
    Danger,    // Red for delete/cancel
    Outline,   // Transparent with border
    Ghost      // Transparent, no border
}

// ============================================
// PIXEL BUTTON - Retro Game Style
// ============================================

@Composable
fun PixelButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    type: PixelButtonType = PixelButtonType.Primary,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    height: Dp = 48.dp,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val isEnabled = enabled && !isPressed

    val (containerColor, borderColor, contentColor) = when (type) {
        PixelButtonType.Primary -> Triple(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimary
        )
        PixelButtonType.Secondary -> Triple(
            PixelOrange,
            PixelOrangeDark,
            Color.White
        )
        PixelButtonType.Success -> Triple(
            com.pixelpocket.app.presentation.theme.PixelGreen,
            com.pixelpocket.app.presentation.theme.PixelGreenDark,
            Color.White
        )
        PixelButtonType.Danger -> Triple(
            com.pixelpocket.app.presentation.theme.PixelError,
            com.pixelpocket.app.presentation.theme.PixelError.copy(alpha = 0.7f),
            Color.White
        )
        PixelButtonType.Outline -> Triple(
            Color.Transparent,
            if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
            MaterialTheme.colorScheme.primary
        )
        PixelButtonType.Ghost -> Triple(
            Color.Transparent,
            Color.Transparent,
            MaterialTheme.colorScheme.primary
        )
    }

    val buttonShadow = if (type != PixelButtonType.Outline && type != PixelButtonType.Ghost) {
        if (isEnabled) 4.dp else 0.dp
    } else 0.dp

    Box(
        modifier = modifier
            .shadow(buttonShadow, shape = MaterialTheme.shapes.small)
            .clip(MaterialTheme.shapes.small)
            .background(
                when {
                    type == PixelButtonType.Outline || type == PixelButtonType.Ghost -> Color.Transparent
                    else -> containerColor
                }
            )
            .then(
                if (type == PixelButtonType.Outline) {
                    Modifier.border(
                        BorderStroke(2.dp, borderColor),
                        MaterialTheme.shapes.small
                    )
                } else Modifier
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(
                if (isPressed && type != PixelButtonType.Outline && type != PixelButtonType.Ghost) {
                    PaddingValues(top = 4.dp, bottom = 0.dp)
                } else PaddingValues(0.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    when {
                        type == PixelButtonType.Outline || type == PixelButtonType.Ghost -> Color.Transparent
                        else -> containerColor
                    }
                )
                .padding(contentPadding)
                .height(height - if (isPressed && type != PixelButtonType.Outline && type != PixelButtonType.Ghost) 4.dp else 0.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            content()
        }
    }
}

@Composable
fun PixelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    type: PixelButtonType = PixelButtonType.Primary,
    enabled: Boolean = true,
    height: Dp = 48.dp
) {
    PixelButton(
        onClick = onClick,
        modifier = modifier,
        type = type,
        enabled = enabled,
        height = height
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = when (type) {
                PixelButtonType.Outline, PixelButtonType.Ghost -> MaterialTheme.colorScheme.primary
                else -> Color.White
            }
        )
    }
}

// ============================================
// PIXEL ICON BUTTON
// ============================================

@Composable
fun PixelIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Dp = 48.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(
                if (enabled) MaterialTheme.colorScheme.surfaceVariant
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
            .border(
                BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                MaterialTheme.shapes.small
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

// ============================================
// PIXEL ACTION BUTTON (FAB alternative)
// ============================================

@Composable
fun PixelActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .shadow(6.dp, MaterialTheme.shapes.small)
            .clip(MaterialTheme.shapes.small)
            .background(
                if (enabled) PixelOrange
                else PixelSurfaceMedium
            )
            .border(
                BorderStroke(3.dp, PixelBorderLight),
                MaterialTheme.shapes.small
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
