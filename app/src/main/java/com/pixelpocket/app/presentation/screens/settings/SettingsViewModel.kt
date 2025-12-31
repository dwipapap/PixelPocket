package com.pixelpocket.app.presentation.screens.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelpocket.app.core.worker.HabitReminderWorker
import com.pixelpocket.app.domain.repository.ExportFormat
import com.pixelpocket.app.domain.repository.UserPreferences
import com.pixelpocket.app.domain.repository.UserPreferencesRepository
import com.pixelpocket.app.domain.repository.UserRepository
import com.pixelpocket.app.domain.usecase.DataExportUseCase
import com.pixelpocket.app.domain.usecase.ExportResult
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val notificationsEnabled: Boolean = true,
    val habitReminderTime: String = "09:00",
    val dailySummaryEnabled: Boolean = false,
    val darkModeEnabled: Boolean = false,
    val currencySymbol: String = "Rp",
    val exportFormat: ExportFormat = ExportFormat.CSV,
    val isExporting: Boolean = false,
    val showTimePickerDialog: Boolean = false,
    val showCurrencyDialog: Boolean = false,
    val showPlayerNameDialog: Boolean = false,
    val playerName: String = "Player",
    val appVersion: String = "1.0.0"
)

sealed class SettingsEvent {
    data class SetNotificationsEnabled(val enabled: Boolean) : SettingsEvent()
    data class SetHabitReminderTime(val time: String) : SettingsEvent()
    data class SetDailySummaryEnabled(val enabled: Boolean) : SettingsEvent()
    data class SetDarkModeEnabled(val enabled: Boolean) : SettingsEvent()
    data class SetCurrencySymbol(val symbol: String) : SettingsEvent()
    data class SetExportFormat(val format: ExportFormat) : SettingsEvent()
    data class SetPlayerName(val name: String) : SettingsEvent()
    data object ExportData : SettingsEvent()
    data object ShowTimePicker : SettingsEvent()
    data object HideTimePicker : SettingsEvent()
    data object ShowCurrencyDialog : SettingsEvent()
    data object HideCurrencyDialog : SettingsEvent()
    data object ShowPlayerNameDialog : SettingsEvent()
    data object HidePlayerNameDialog : SettingsEvent()
}

sealed class SettingsEffect {
    data class ExportSuccess(val filePath: String) : SettingsEffect()
    data class ExportError(val message: String) : SettingsEffect()
    data class ShowMessage(val message: String) : SettingsEffect()
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val userRepository: UserRepository,
    private val dataExportUseCase: DataExportUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()
    
    private val _effects = MutableSharedFlow<SettingsEffect>()
    val effects: SharedFlow<SettingsEffect> = _effects.asSharedFlow()
    
    init {
        loadPreferences()
        loadUser()
    }
    
    private fun loadUser() {
        userRepository.getUser()
            .onEach { user ->
                _uiState.value = _uiState.value.copy(
                    playerName = user?.username ?: "Player"
                )
            }
            .launchIn(viewModelScope)
    }
    
    fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.SetNotificationsEnabled -> setNotificationsEnabled(event.enabled)
            is SettingsEvent.SetHabitReminderTime -> setHabitReminderTime(event.time)
            is SettingsEvent.SetDailySummaryEnabled -> setDailySummaryEnabled(event.enabled)
            is SettingsEvent.SetDarkModeEnabled -> setDarkModeEnabled(event.enabled)
            is SettingsEvent.SetCurrencySymbol -> setCurrencySymbol(event.symbol)
            is SettingsEvent.SetExportFormat -> setExportFormat(event.format)
            is SettingsEvent.SetPlayerName -> setPlayerName(event.name)
            is SettingsEvent.ExportData -> exportData()
            is SettingsEvent.ShowTimePicker -> showTimePicker()
            is SettingsEvent.HideTimePicker -> hideTimePicker()
            is SettingsEvent.ShowCurrencyDialog -> showCurrencyDialog()
            is SettingsEvent.HideCurrencyDialog -> hideCurrencyDialog()
            is SettingsEvent.ShowPlayerNameDialog -> showPlayerNameDialog()
            is SettingsEvent.HidePlayerNameDialog -> hidePlayerNameDialog()
        }
    }
    
    private fun loadPreferences() {
        userPreferencesRepository.getPreferences()
            .onEach { preferences ->
                _uiState.value = _uiState.value.copy(
                    notificationsEnabled = preferences.notificationsEnabled,
                    habitReminderTime = preferences.habitReminderTime,
                    dailySummaryEnabled = preferences.dailySummaryEnabled,
                    darkModeEnabled = preferences.darkModeEnabled,
                    currencySymbol = preferences.currencySymbol,
                    exportFormat = preferences.exportFormat
                )
            }
            .launchIn(viewModelScope)
    }
    
    private fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setNotificationsEnabled(enabled)
            
            if (enabled) {
                HabitReminderWorker.schedule(context, _uiState.value.habitReminderTime)
            } else {
                HabitReminderWorker.cancel(context)
            }
        }
    }
    
    private fun setHabitReminderTime(time: String) {
        viewModelScope.launch {
            userPreferencesRepository.setHabitReminderTime(time)
            
            if (_uiState.value.notificationsEnabled) {
                HabitReminderWorker.schedule(context, time)
            }
            
            _uiState.value = _uiState.value.copy(showTimePickerDialog = false)
        }
    }
    
    private fun setDailySummaryEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setDailySummaryEnabled(enabled)
        }
    }
    
    private fun setDarkModeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setDarkModeEnabled(enabled)
            _effects.emit(SettingsEffect.ShowMessage("Theme will apply on next app restart"))
        }
    }
    
    private fun setCurrencySymbol(symbol: String) {
        viewModelScope.launch {
            userPreferencesRepository.setCurrencySymbol(symbol)
            _uiState.value = _uiState.value.copy(showCurrencyDialog = false)
        }
    }
    
    private fun setExportFormat(format: ExportFormat) {
        viewModelScope.launch {
            userPreferencesRepository.setExportFormat(format)
        }
    }
    
    private fun exportData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isExporting = true)
            
            when (val result = dataExportUseCase(_uiState.value.exportFormat)) {
                is ExportResult.Success -> {
                    _effects.emit(SettingsEffect.ExportSuccess(result.filePath))
                }
                is ExportResult.Error -> {
                    _effects.emit(SettingsEffect.ExportError(result.message))
                }
            }
            
            _uiState.value = _uiState.value.copy(isExporting = false)
        }
    }
    
    private fun showTimePicker() {
        _uiState.value = _uiState.value.copy(showTimePickerDialog = true)
    }
    
    private fun hideTimePicker() {
        _uiState.value = _uiState.value.copy(showTimePickerDialog = false)
    }
    
    private fun showCurrencyDialog() {
        _uiState.value = _uiState.value.copy(showCurrencyDialog = true)
    }
    
    private fun hideCurrencyDialog() {
        _uiState.value = _uiState.value.copy(showCurrencyDialog = false)
    }
    
    private fun showPlayerNameDialog() {
        _uiState.value = _uiState.value.copy(showPlayerNameDialog = true)
    }
    
    private fun hidePlayerNameDialog() {
        _uiState.value = _uiState.value.copy(showPlayerNameDialog = false)
    }
    
    private fun setPlayerName(name: String) {
        viewModelScope.launch {
            val user = userRepository.getUser().first()
            if (user != null) {
                userRepository.updateUser(user.copy(username = name))
            } else {
                userRepository.createUser(name)
            }
            _uiState.value = _uiState.value.copy(
                playerName = name,
                showPlayerNameDialog = false
            )
            _effects.emit(SettingsEffect.ShowMessage("Player name updated!"))
        }
    }
}
