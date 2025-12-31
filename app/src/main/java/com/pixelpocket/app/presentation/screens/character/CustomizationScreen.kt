package com.pixelpocket.app.presentation.screens.character

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Watch
import androidx.compose.ui.graphics.vector.ImageVector

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pixelpocket.app.presentation.components.character.AnimatedCharacter
import com.pixelpocket.app.presentation.components.character.CharacterAnimationState
import com.pixelpocket.app.presentation.components.common.PixelButton
import com.pixelpocket.app.presentation.theme.GoldCoin
import com.pixelpocket.app.presentation.theme.PixelBorderLight
import com.pixelpocket.app.presentation.theme.PixelGreen
import com.pixelpocket.app.presentation.theme.PixelOrange
import com.pixelpocket.app.presentation.theme.PixelPurple
import com.pixelpocket.app.presentation.theme.PixelSurfaceMedium
import com.pixelpocket.app.presentation.theme.PixelTextPrimary
import com.pixelpocket.app.presentation.theme.PixelTextSecondary
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomizationScreen(
    onNavigateBack: () -> Unit,
    viewModel: CustomizationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    
    LaunchedEffect(Unit) {
        viewModel.effects.collectLatest { effect ->
            when (effect) {
                is CustomizationEffect.ShowMessage -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
                is CustomizationEffect.ItemEquipped -> {
                    snackbarHostState.showSnackbar("Item equipped!")
                }
                is CustomizationEffect.ItemPurchased -> {
                    snackbarHostState.showSnackbar("Item purchased!")
                }
                is CustomizationEffect.InsufficientCoins -> {
                    snackbarHostState.showSnackbar("Not enough coins!")
                }
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Customize",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Paid,
                            contentDescription = "Coins",
                            tint = GoldCoin,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${uiState.userCoins}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = GoldCoin
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            CharacterPreviewSection(
                appearance = uiState.previewAppearance,
                characterName = uiState.characterName,
                modifier = Modifier.padding(16.dp)
            )
            
            CustomizationTabs(
                selectedTab = uiState.selectedTab,
                onTabSelected = { viewModel.onEvent(CustomizationEvent.SelectTab(it)) }
            )
            
            ItemGrid(
                items = when (uiState.selectedTab) {
                    CustomizationTab.OUTFITS -> uiState.outfits
                    CustomizationTab.ACCESSORIES -> uiState.accessories
                },
                userLevel = uiState.userLevel,
                onItemClick = { item ->
                    if (item.isUnlocked) {
                        viewModel.onEvent(CustomizationEvent.PreviewItem(item))
                    }
                },
                onEquipClick = { item ->
                    viewModel.onEvent(CustomizationEvent.EquipItem(item))
                },
                onPurchaseClick = { item ->
                    viewModel.onEvent(CustomizationEvent.PurchaseItem(item))
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            )
        }
    }
    
    if (uiState.showPurchaseDialog && uiState.itemToPurchase != null) {
        PurchaseDialog(
            item = uiState.itemToPurchase!!,
            userCoins = uiState.userCoins,
            onConfirm = { viewModel.onEvent(CustomizationEvent.ConfirmPurchase) },
            onDismiss = { viewModel.onEvent(CustomizationEvent.DismissPurchaseDialog) }
        )
    }
}

@Composable
private fun CharacterPreviewSection(
    appearance: com.pixelpocket.app.presentation.components.character.CharacterAppearance,
    characterName: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = PixelSurfaceMedium),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedCharacter(
                appearance = appearance,
                size = 150.dp,
                animationState = CharacterAnimationState.IDLE
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = characterName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = PixelTextPrimary
            )
        }
    }
}

@Composable
private fun CustomizationTabs(
    selectedTab: CustomizationTab,
    onTabSelected: (CustomizationTab) -> Unit
) {
    TabRow(
        selectedTabIndex = selectedTab.ordinal,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = PixelOrange,
        indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab.ordinal]),
                color = PixelOrange
            )
        }
    ) {
        CustomizationTab.entries.forEach { tab ->
            Tab(
                selected = selectedTab == tab,
                onClick = { onTabSelected(tab) },
                text = {
                    Text(
                        text = when (tab) {
                            CustomizationTab.OUTFITS -> "👗 Outfits"
                            CustomizationTab.ACCESSORIES -> "🎀 Accessories"
                        },
                        fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal
                    )
                }
            )
        }
    }
}

@Composable
private fun ItemGrid(
    items: List<CustomizationItem>,
    userLevel: Int,
    onItemClick: (CustomizationItem) -> Unit,
    onEquipClick: (CustomizationItem) -> Unit,
    onPurchaseClick: (CustomizationItem) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier,
        contentPadding = PaddingValues(vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items) { item ->
            ItemCard(
                item = item,
                userLevel = userLevel,
                onClick = { onItemClick(item) },
                onEquipClick = { onEquipClick(item) },
                onPurchaseClick = { onPurchaseClick(item) }
            )
        }
    }
}

@Composable
private fun ItemCard(
    item: CustomizationItem,
    userLevel: Int,
    onClick: () -> Unit,
    onEquipClick: () -> Unit,
    onPurchaseClick: () -> Unit
) {
    val isLocked = !item.isUnlocked && item.unlockLevel > userLevel
    val canPurchase = item.unlockLevel <= userLevel && !item.isUnlocked
    
    val backgroundColor by animateColorAsState(
        targetValue = when {
            item.isEquipped -> PixelGreen.copy(alpha = 0.3f)
            isLocked -> PixelBorderLight
            else -> PixelSurfaceMedium
        },
        label = "bg_color"
    )
    
    val borderColor = if (item.isEquipped) PixelGreen else Color.Transparent
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .border(
                width = if (item.isEquipped) 2.dp else 0.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(enabled = !isLocked, onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(if (isLocked) PixelBorderLight else PixelPurple.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                if (isLocked) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = PixelTextPrimary.copy(alpha = 0.5f),
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Icon(
                        imageVector = getItemIcon(item),
                        contentDescription = item.name,
                        tint = PixelTextPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = if (isLocked) PixelTextPrimary.copy(alpha = 0.5f) else PixelTextPrimary,
                textAlign = TextAlign.Center
            )
            
            when {
                item.isEquipped -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = PixelGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Equipped",
                            style = MaterialTheme.typography.labelSmall,
                            color = PixelGreen
                        )
                    }
                }
                isLocked -> {
                    Text(
                        text = "Lv.${item.unlockLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PixelTextPrimary.copy(alpha = 0.5f)
                    )
                }
                canPurchase -> {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(GoldCoin.copy(alpha = 0.2f))
                            .clickable(onClick = onPurchaseClick)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            tint = GoldCoin,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${item.price}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldCoin,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                else -> {
                    PixelButton(
                        text = "Equip",
                        onClick = onEquipClick,
                        modifier = Modifier.height(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PurchaseDialog(
    item: CustomizationItem,
    userCoins: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val canAfford = userCoins >= item.price
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Purchase ${item.name}?",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Price: ")
                    Icon(
                        imageVector = Icons.Default.Paid,
                        contentDescription = "Coins",
                        tint = GoldCoin,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = " ${item.price}",
                        fontWeight = FontWeight.Bold,
                        color = GoldCoin
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Your coins: ")
                    Icon(
                        imageVector = Icons.Default.Paid,
                        contentDescription = "Coins",
                        tint = GoldCoin,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = " $userCoins",
                        fontWeight = FontWeight.Bold,
                        color = if (canAfford) GoldCoin else Color.Red
                    )
                }
                if (!canAfford) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Not enough coins!",
                        color = Color.Red,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = canAfford
            ) {
                Text(
                    text = "Purchase",
                    color = if (canAfford) PixelOrange else PixelBorderLight
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

private fun getItemIcon(item: CustomizationItem): ImageVector {
    return when (item.name.lowercase()) {
        "default", "basic" -> Icons.Default.Checkroom
        "casual" -> Icons.Default.ShoppingBag
        "fancy", "formal" -> Icons.Default.Style
        "sporty", "athletic" -> Icons.Default.FitnessCenter
        "cozy", "comfy" -> Icons.Default.Checkroom
        "bow", "ribbon" -> Icons.Default.AutoAwesome
        "hat", "cap" -> Icons.Default.Face
        "glasses", "specs" -> Icons.Default.Visibility
        "crown", "tiara" -> Icons.Default.AutoAwesome
        "headphones", "earphones" -> Icons.Default.Headphones
        else -> Icons.Default.AutoAwesome
    }
}
