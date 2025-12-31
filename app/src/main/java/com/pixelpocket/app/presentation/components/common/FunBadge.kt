package com.pixelpocket.app.presentation.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelpocket.app.presentation.theme.BrightOrange
import com.pixelpocket.app.presentation.theme.NewBadgeGreen
import com.pixelpocket.app.presentation.theme.SellingFastRed
import com.pixelpocket.app.presentation.theme.SoldOutGray
import com.pixelpocket.app.presentation.theme.VividYellow

enum class BadgeType {
    Default,      
    Accent,       
    Success,      
    Warning,      
    Urgent,       
    Muted         
}

@Composable
fun FunBadge(
    text: String,
    icon: ImageVector? = null,
    type: BadgeType = BadgeType.Default,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when (type) {
        BadgeType.Default -> Color.Transparent
        BadgeType.Accent -> BrightOrange
        BadgeType.Success -> NewBadgeGreen
        BadgeType.Warning -> VividYellow
        BadgeType.Urgent -> SellingFastRed
        BadgeType.Muted -> SoldOutGray
    }
    
    val contentColor = when (type) {
        BadgeType.Default -> MaterialTheme.colorScheme.onSurface
        BadgeType.Warning -> Color.Black
        else -> Color.White
    }
    
    val borderModifier = if (type == BadgeType.Default) {
        Modifier.border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(50))
    } else {
        Modifier
    }
    
    Box(
        modifier = modifier
            .then(borderModifier)
            .clip(RoundedCornerShape(50))
            .background(backgroundColor)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp
                ),
                color = contentColor
            )
        }
    }
}
