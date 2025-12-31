package com.pixelpocket.app.presentation.components.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pixelpocket.app.presentation.theme.PixelBorderDark
import com.pixelpocket.app.presentation.theme.PixelBorderLight
import com.pixelpocket.app.presentation.theme.PixelGreenDark
import com.pixelpocket.app.presentation.theme.PixelSurfaceMedium
import com.pixelpocket.app.presentation.theme.PixelTextPrimary
import com.pixelpocket.app.presentation.theme.PixelTextSecondary
import com.pixelpocket.app.presentation.theme.PixelYellowDark

// ============================================
// PIXEL CARD TYPES
// ============================================

enum class PixelCardType {
    Default,    // Simple bordered card (dark)
    Hero,       // Large gradient card for headers
    Success,    // Green themed success card
    Warning,    // Yellow themed warning card
    Error,      // Red themed error card
    Elevated,   // Shadowed card for emphasis
    Compact,    // Small compact card
    Outlined    // Transparent with border
}

// ============================================
// PIXEL CARD - Retro Game Style
// ============================================

@Composable
fun PixelCard(
    modifier: Modifier = Modifier,
    type: PixelCardType = PixelCardType.Default,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardShadow = when (type) {
        PixelCardType.Hero -> 8.dp
        PixelCardType.Elevated -> 6.dp
        else -> 2.dp
    }

    val cardColors = when (type) {
        PixelCardType.Default -> CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
        PixelCardType.Hero -> CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        )
        PixelCardType.Success -> CardDefaults.cardColors(
            containerColor = PixelGreenDark
        )
        PixelCardType.Warning -> CardDefaults.cardColors(
            containerColor = PixelYellowDark
        )
        PixelCardType.Error -> CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.error
        )
        PixelCardType.Elevated -> CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
        PixelCardType.Compact -> CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
        PixelCardType.Outlined -> CardDefaults.cardColors(
            containerColor = Color.Transparent
        )
    }

    val cardModifier = modifier
        .shadow(cardShadow, MaterialTheme.shapes.small)
        .clip(MaterialTheme.shapes.small)
        .background(cardColors.containerColor)
        .border(
            BorderStroke(
                width = when (type) {
                    PixelCardType.Hero -> 3.dp
                    PixelCardType.Elevated -> 2.dp
                    else -> 1.dp
                },
                color = when (type) {
                    PixelCardType.Hero -> PixelBorderLight
                    PixelCardType.Outlined -> MaterialTheme.colorScheme.outline
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
            ),
            MaterialTheme.shapes.small
        )

    if (onClick != null) {
        Card(
            modifier = cardModifier.clickable(onClick = onClick),
            shape = MaterialTheme.shapes.small,
            colors = cardColors
        ) {
            Column(modifier = Modifier.padding(contentPadding)) {
                content()
            }
        }
    } else {
        Card(
            modifier = cardModifier,
            shape = MaterialTheme.shapes.small,
            colors = cardColors
        ) {
            Column(modifier = Modifier.padding(contentPadding)) {
                content()
            }
        }
    }
}

@Composable
fun PixelCard(
    text: String,
    modifier: Modifier = Modifier,
    type: PixelCardType = PixelCardType.Default,
    icon: ImageVector? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null
) {
    PixelCard(
        modifier = modifier,
        type = type,
        contentPadding = contentPadding,
        onClick = onClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun PixelCardWithTitle(
    title: String,
    modifier: Modifier = Modifier,
    type: PixelCardType = PixelCardType.Default,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    PixelCard(
        modifier = modifier,
        type = type,
        onClick = onClick
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        content()
    }
}

// ============================================
// PIXEL INFO CARD - For stats/values
// ============================================

@Composable
fun PixelInfoCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    valueColor: Color = MaterialTheme.colorScheme.primary,
    iconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    PixelCard(
        modifier = modifier,
        type = PixelCardType.Elevated,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    color = valueColor
                )
            }
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

// ============================================
// PIXEL STAT CARD - For statistics display
// ============================================

@Composable
fun PixelStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(
                BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                MaterialTheme.shapes.small
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium,
                    color = accentColor
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}
