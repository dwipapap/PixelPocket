package com.pixelpocket.app.presentation.components.common

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pixelpocket.app.presentation.theme.PixelBorderLight
import com.pixelpocket.app.presentation.theme.PixelTextPrimary

// ============================================
// PIXEL FILTER CHIP - Retro Game Style
// ============================================

@Composable
fun PixelFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        label = "chipBackground"
    )

    val contentColor by animateColorAsState(
        targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        label = "chipContent"
    )

    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else PixelBorderLight,
        label = "chipBorder"
    )

    Box(
        modifier = modifier
            .padding(end = 8.dp)
            .clip(MaterialTheme.shapes.small)
            .background(backgroundColor)
            .border(
                BorderStroke(2.dp, borderColor),
                MaterialTheme.shapes.small
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp).padding(end = 4.dp),
                    tint = contentColor
                )
            } else if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp).padding(end = 4.dp),
                    tint = contentColor
                )
            }

            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = contentColor
            )
        }
    }
}

// ============================================
// PIXEL CHIP GROUP - For multiple filters
// ============================================

@JvmName("PixelChipGroupSimple")
@Composable
fun PixelChipGroup(
    chips: List<String>,
    selectedIndex: Int?,
    onChipSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        chips.forEachIndexed { index, chip ->
            PixelFilterChip(
                selected = selectedIndex == index,
                onClick = { onChipSelected(index) },
                label = chip
            )
        }
    }
}

@JvmName("PixelChipGroupWithIcon")
@Composable
fun PixelChipGroup(
    chips: List<Pair<String, ImageVector?>>,
    selectedIndex: Int?,
    onChipSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        chips.forEachIndexed { index, (chip, icon) ->
            PixelFilterChip(
                selected = selectedIndex == index,
                onClick = { onChipSelected(index) },
                label = chip,
                leadingIcon = icon
            )
        }
    }
}
