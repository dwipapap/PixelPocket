package com.pixelpocket.app.presentation.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pixelpocket.app.domain.repository.ExportFormat
import com.pixelpocket.app.presentation.components.common.PixelButton
import com.pixelpocket.app.presentation.components.common.PixelCard
import com.pixelpocket.app.presentation.components.common.PixelCardType
import com.pixelpocket.app.presentation.theme.PixelBlue
import com.pixelpocket.app.presentation.theme.PixelBorderLight
import com.pixelpocket.app.presentation.theme.PixelGreen
import com.pixelpocket.app.presentation.theme.PixelOrange
import com.pixelpocket.app.presentation.theme.PixelPurple
import com.pixelpocket.app.presentation.theme.PixelTextPrimary
import com.pixelpocket.app.presentation.theme.PixelTextSecondary
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    
    LaunchedEffect(Unit) {
        viewModel.effects.collectLatest { effect ->
            when (effect) {
                is SettingsEffect.ExportSuccess -> {
                    snackbarHostState.showSnackbar("Exported to: ${effect.filePath}")
                }
                is SettingsEffect.ExportError -> {
                    snackbarHostState.showSnackbar("Export failed: ${effect.message}")
                }
                is SettingsEffect.ShowMessage -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings",
                        fontWeight = FontWeight.Bold,
                        color = PixelTextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = PixelTextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            
            ProfileSection(
                playerName = uiState.playerName,
                onPlayerNameClick = {
                    viewModel.onEvent(SettingsEvent.ShowPlayerNameDialog)
                }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            NotificationsSection(
                notificationsEnabled = uiState.notificationsEnabled,
                habitReminderTime = uiState.habitReminderTime,
                dailySummaryEnabled = uiState.dailySummaryEnabled,
                onNotificationsEnabledChange = {
                    viewModel.onEvent(SettingsEvent.SetNotificationsEnabled(it))
                },
                onReminderTimeClick = {
                    viewModel.onEvent(SettingsEvent.ShowTimePicker)
                },
                onDailySummaryChange = {
                    viewModel.onEvent(SettingsEvent.SetDailySummaryEnabled(it))
                }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            AppearanceSection(
                darkModeEnabled = uiState.darkModeEnabled,
                currencySymbol = uiState.currencySymbol,
                onDarkModeChange = {
                    viewModel.onEvent(SettingsEvent.SetDarkModeEnabled(it))
                },
                onCurrencyClick = {
                    viewModel.onEvent(SettingsEvent.ShowCurrencyDialog)
                }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            DataSection(
                exportFormat = uiState.exportFormat,
                isExporting = uiState.isExporting,
                onExportFormatChange = {
                    viewModel.onEvent(SettingsEvent.SetExportFormat(it))
                },
                onExportClick = {
                    viewModel.onEvent(SettingsEvent.ExportData)
                }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            AboutSection(
                appVersion = uiState.appVersion
            )
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
    
    if (uiState.showTimePickerDialog) {
        TimePickerDialog(
            currentTime = uiState.habitReminderTime,
            onConfirm = { time ->
                viewModel.onEvent(SettingsEvent.SetHabitReminderTime(time))
            },
            onDismiss = {
                viewModel.onEvent(SettingsEvent.HideTimePicker)
            }
        )
    }
    
    if (uiState.showCurrencyDialog) {
        CurrencyDialog(
            currentCurrency = uiState.currencySymbol,
            onConfirm = { currency ->
                viewModel.onEvent(SettingsEvent.SetCurrencySymbol(currency))
            },
            onDismiss = {
                viewModel.onEvent(SettingsEvent.HideCurrencyDialog)
            }
        )
    }
    
    if (uiState.showPlayerNameDialog) {
        PlayerNameDialog(
            currentName = uiState.playerName,
            onConfirm = { name ->
                viewModel.onEvent(SettingsEvent.SetPlayerName(name))
            },
            onDismiss = {
                viewModel.onEvent(SettingsEvent.HidePlayerNameDialog)
            }
        )
    }
}

@Composable
private fun ProfileSection(
    playerName: String,
    onPlayerNameClick: () -> Unit
) {
    SettingsSection(
        title = "Profile",
        icon = Icons.Default.Person,
        iconColor = PixelBlue
    ) {
        ClickableSettingItem(
            title = "Player Name",
            subtitle = playerName,
            onClick = onPlayerNameClick
        )
    }
}

@Composable
private fun PlayerNameDialog(
    currentName: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Change Player Name",
                fontWeight = FontWeight.Bold,
                color = PixelTextPrimary
            )
        },
        text = {
            Column {
                Text(
                    text = "Enter your new player name:",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 16.dp),
                    color = PixelTextSecondary
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Enter name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PixelOrange,
                        cursorColor = PixelOrange,
                        focusedTextColor = PixelTextPrimary,
                        unfocusedTextColor = PixelTextPrimary
                    )
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(name.trim())
                    }
                },
                enabled = name.isNotBlank()
            ) {
                Text("SAVE", color = if (name.isNotBlank()) PixelOrange else PixelTextSecondary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = PixelTextSecondary)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
private fun NotificationsSection(
    notificationsEnabled: Boolean,
    habitReminderTime: String,
    dailySummaryEnabled: Boolean,
    onNotificationsEnabledChange: (Boolean) -> Unit,
    onReminderTimeClick: () -> Unit,
    onDailySummaryChange: (Boolean) -> Unit
) {
    SettingsSection(
        title = "Notifications",
        icon = Icons.Default.Notifications,
        iconColor = PixelOrange
    ) {
        SwitchSettingItem(
            title = "Enable Notifications",
            subtitle = "Receive habit reminders and updates",
            checked = notificationsEnabled,
            onCheckedChange = onNotificationsEnabledChange
        )
        
        if (notificationsEnabled) {
            ClickableSettingItem(
                title = "Reminder Time",
                subtitle = habitReminderTime,
                onClick = onReminderTimeClick
            )
            
            SwitchSettingItem(
                title = "Daily Summary",
                subtitle = "Get a summary of your daily progress",
                checked = dailySummaryEnabled,
                onCheckedChange = onDailySummaryChange
            )
        }
    }
}

@Composable
private fun AppearanceSection(
    darkModeEnabled: Boolean,
    currencySymbol: String,
    onDarkModeChange: (Boolean) -> Unit,
    onCurrencyClick: () -> Unit
) {
    SettingsSection(
        title = "Appearance",
        icon = Icons.Default.DarkMode,
        iconColor = PixelPurple
    ) {
        SwitchSettingItem(
            title = "Dark Mode",
            subtitle = "Use dark theme (coming soon)",
            checked = darkModeEnabled,
            onCheckedChange = onDarkModeChange,
            enabled = false
        )
        
        ClickableSettingItem(
            title = "Currency",
            subtitle = currencySymbol,
            onClick = onCurrencyClick
        )
    }
}

@Composable
private fun DataSection(
    exportFormat: ExportFormat,
    isExporting: Boolean,
    onExportFormatChange: (ExportFormat) -> Unit,
    onExportClick: () -> Unit
) {
    SettingsSection(
        title = "Data",
        icon = Icons.Default.Download,
        iconColor = PixelGreen
    ) {
        Text(
            text = "Export Format",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = PixelTextPrimary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ExportFormat.entries.forEach { format ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onExportFormatChange(format) }
                ) {
                    RadioButton(
                        selected = exportFormat == format,
                        onClick = { onExportFormatChange(format) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = PixelOrange,
                            unselectedColor = PixelTextSecondary
                        )
                    )
                    Text(
                        text = format.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PixelTextPrimary
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        PixelButton(
            text = if (isExporting) "EXPORTING..." else "EXPORT DATA",
            onClick = onExportClick,
            enabled = !isExporting,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AboutSection(
    appVersion: String
) {
    SettingsSection(
        title = "About",
        icon = Icons.Default.Info,
        iconColor = PixelBlue
    ) {
        PixelCard(type = PixelCardType.Hero, contentPadding = PaddingValues(16.dp)) {
            Column(modifier = Modifier.padding(0.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "PixelPocket",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = PixelTextPrimary
                    )
                    Text(
                        text = "v$appVersion",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PixelTextSecondary
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Projek ngga jelas yang dibikin dengan vibe coding. Dibikin buat tracker di tahun 2026 ini oleh Dwipapap",
                    style = MaterialTheme.typography.bodySmall,
                    color = PixelTextSecondary
                )
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    icon: ImageVector,
    iconColor: Color,
    content: @Composable () -> Unit
) {
    PixelCard(type = PixelCardType.Default) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PixelTextPrimary
                )
            }
            
            content()
        }
    }
}

@Composable
private fun SwitchSettingItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = if (enabled) PixelTextPrimary else PixelTextPrimary.copy(alpha = 0.5f)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (enabled) PixelTextSecondary else PixelTextSecondary.copy(alpha = 0.3f)
            )
        }
        
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PixelOrange,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )
    }
}

@Composable
private fun ClickableSettingItem(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = PixelTextPrimary
        )
        
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = PixelOrange
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = PixelTextSecondary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    currentTime: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val parts = currentTime.split(":")
    val hour = parts.getOrNull(0)?.toIntOrNull() ?: 9
    val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
    
    val timePickerState = rememberTimePickerState(
        initialHour = hour,
        initialMinute = minute,
        is24Hour = true
    )
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Set Reminder Time",
                fontWeight = FontWeight.Bold,
                color = PixelTextPrimary
            )
        },
        text = {
            TimePicker(
                state = timePickerState,
                colors = TimePickerDefaults.colors(
                    selectorColor = PixelOrange,
                    timeSelectorSelectedContainerColor = PixelOrange.copy(alpha = 0.3f),
                    timeSelectorUnselectedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    clockDialColor = MaterialTheme.colorScheme.surface,
                    periodSelectorBorderColor = MaterialTheme.colorScheme.outline,
                    periodSelectorSelectedContainerColor = PixelOrange.copy(alpha = 0.3f),
                    periodSelectorUnselectedContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val formattedTime = String.format(
                        "%02d:%02d",
                        timePickerState.hour,
                        timePickerState.minute
                    )
                    onConfirm(formattedTime)
                }
            ) {
                Text("CONFIRM", color = PixelOrange)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = PixelTextSecondary)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
private fun CurrencyDialog(
    currentCurrency: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val currencies = listOf(
        "Rp" to "Indonesian Rupiah",
        "$" to "US Dollar",
        "€" to "Euro",
        "£" to "British Pound",
        "¥" to "Japanese Yen",
        "₩" to "Korean Won",
        "₹" to "Indian Rupee"
    )
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Select Currency",
                fontWeight = FontWeight.Bold,
                color = PixelTextPrimary
            )
        },
        text = {
            Column {
                currencies.forEach { (symbol, name) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onConfirm(symbol) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = currentCurrency == symbol,
                            onClick = { onConfirm(symbol) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = PixelOrange,
                                unselectedColor = PixelTextSecondary
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$symbol - $name",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PixelTextPrimary
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = PixelTextSecondary)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}
