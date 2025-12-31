package com.pixelpocket.app.presentation.screens.character

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pixelpocket.app.presentation.components.character.AnimatedCharacter
import com.pixelpocket.app.presentation.components.character.CharacterAnimationState
import com.pixelpocket.app.presentation.components.character.CharacterAppearance
import com.pixelpocket.app.presentation.components.character.CharacterCanvas
import com.pixelpocket.app.presentation.components.common.PixelButton
import com.pixelpocket.app.presentation.components.common.PixelCard
import com.pixelpocket.app.presentation.components.common.PixelCardType
import com.pixelpocket.app.presentation.theme.GoldCoin
import com.pixelpocket.app.presentation.theme.PixelBorderLight
import com.pixelpocket.app.presentation.theme.PixelOrange
import com.pixelpocket.app.presentation.theme.PixelPurple
import com.pixelpocket.app.presentation.theme.PixelSurfaceMedium
import com.pixelpocket.app.presentation.theme.PixelTextPrimary
import com.pixelpocket.app.presentation.theme.PixelTextSecondary
import com.pixelpocket.app.presentation.theme.XpPurple

@Composable
fun CharacterScreen(
    viewModel: CharacterViewModel = hiltViewModel(),
    onNavigateToCustomization: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "My Character",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = PixelTextPrimary
        )
        
        Spacer(modifier = Modifier.height(20.dp))
        
        CharacterDisplayCard(
            appearance = uiState.appearance,
            characterName = uiState.characterName,
            level = uiState.level,
            currentXp = uiState.currentXp,
            xpToNextLevel = uiState.xpToNextLevel,
            xpProgress = uiState.xpProgress,
            onCustomizeClick = onNavigateToCustomization
        )
        
        Spacer(modifier = Modifier.height(20.dp))
        
        StatsCard(
            coins = uiState.coins,
            totalXp = uiState.totalXp,
            habitsCompleted = uiState.habitsCompleted
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Characters",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = PixelTextPrimary
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        CharacterSelector(
            characters = uiState.characters,
            selectedCharacterId = uiState.currentCharacter?.id,
            onCharacterSelect = { viewModel.onEvent(CharacterEvent.SelectCharacter(it)) }
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        AchievementsCard(
            unlockedCount = uiState.unlockedAchievements,
            totalCount = uiState.totalAchievements
        )
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun CharacterDisplayCard(
    appearance: CharacterAppearance,
    characterName: String,
    level: Int,
    currentXp: Int,
    xpToNextLevel: Int,
    xpProgress: Float,
    onCustomizeClick: () -> Unit
) {
    PixelCard(
        modifier = Modifier.fillMaxWidth(),
        type = PixelCardType.Elevated,
        contentPadding = PaddingValues(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                AnimatedCharacter(
                    appearance = appearance,
                    size = 180.dp,
                    animationState = CharacterAnimationState.IDLE
                )
                
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clip(CircleShape)
                        .background(PixelOrange)
                        .clickable(onClick = onCustomizeClick)
                        .padding(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Customize",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = characterName,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = PixelTextPrimary
            )
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = GoldCoin,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Level $level",
                    style = MaterialTheme.typography.titleMedium,
                    color = PixelTextPrimary.copy(alpha = 0.8f)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "XP Progress",
                        style = MaterialTheme.typography.bodySmall,
                        color = PixelTextPrimary.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "$currentXp / $xpToNextLevel",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = XpPurple
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                LinearProgressIndicator(
                    progress = { xpProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = XpPurple,
                    trackColor = XpPurple.copy(alpha = 0.1f)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            PixelButton(
                text = "Customize Appearance",
                onClick = onCustomizeClick,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun StatsCard(
    coins: Int,
    totalXp: Int,
    habitsCompleted: Int
) {
    PixelCard(
        modifier = Modifier.fillMaxWidth(),
        type = PixelCardType.Default
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(
                icon = Icons.Default.Paid,
                iconColor = GoldCoin,
                value = coins.toString(),
                label = "Coins"
            )
            StatItem(
                icon = Icons.Default.Star,
                iconColor = XpPurple,
                value = totalXp.toString(),
                label = "Total XP"
            )
            StatItem(
                icon = Icons.Default.CheckCircle,
                iconColor = com.pixelpocket.app.presentation.theme.NewBadgeGreen,
                value = habitsCompleted.toString(),
                label = "Habits Done"
            )
        }
    }
}

@Composable
private fun StatItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    value: String,
    label: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconColor,
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = PixelTextPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = PixelTextPrimary.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun CharacterSelector(
    characters: List<CharacterUiItem>,
    selectedCharacterId: Long?,
    onCharacterSelect: (Long) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        items(characters) { character ->
            CharacterSelectorItem(
                character = character,
                isSelected = character.id == selectedCharacterId,
                onClick = { onCharacterSelect(character.id) }
            )
        }
    }
}

@Composable
private fun CharacterSelectorItem(
    character: CharacterUiItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (character.isUnlocked) {
        if (isSelected) PixelOrange.copy(alpha = 0.1f) else PixelSurfaceMedium
    } else {
        PixelBorderLight.copy(alpha = 0.2f)
    }
    
    val borderColor = if (isSelected) PixelOrange else if (character.isUnlocked) PixelBorderLight.copy(alpha = 0.5f) else Color.Transparent
    
    Card(
        modifier = Modifier
            .size(110.dp)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(enabled = character.isUnlocked, onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            if (character.isUnlocked) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CharacterCanvas(
                        appearance = CharacterAppearance(characterType = character.characterType),
                        size = 60.dp,
                        showBackground = false
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = character.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = PixelTextPrimary,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
                
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(16.dp)
                            .background(PixelOrange, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = Color.White,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = PixelTextPrimary.copy(alpha = 0.4f),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Lv.${character.unlockLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PixelTextPrimary.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}

@Composable
private fun AchievementsCard(
    unlockedCount: Int,
    totalCount: Int
) {
    PixelCard(
        modifier = Modifier.fillMaxWidth(),
        type = PixelCardType.Default
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Achievements",
                        modifier = Modifier.size(24.dp),
                        tint = PixelPurple
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Achievements",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PixelTextPrimary
                    )
                }
                Text(
                    text = "$unlockedCount / $totalCount",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PixelTextPrimary.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Medium
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            LinearProgressIndicator(
                progress = { if (totalCount > 0) unlockedCount.toFloat() / totalCount else 0f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = PixelPurple,
                trackColor = PixelPurple.copy(alpha = 0.1f)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(minOf(unlockedCount, 6)) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(PixelPurple.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                         Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Unlocked",
                            tint = PixelPurple,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                if (unlockedCount < totalCount) {
                    repeat(minOf(totalCount - unlockedCount, 6 - minOf(unlockedCount, 6))) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(PixelBorderLight.copy(alpha = 0.3f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Locked",
                                tint = PixelTextPrimary.copy(alpha = 0.3f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
