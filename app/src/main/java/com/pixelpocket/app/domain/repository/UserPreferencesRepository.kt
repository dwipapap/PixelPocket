package com.pixelpocket.app.domain.repository

import kotlinx.coroutines.flow.Flow

data class UserPreferences(
    val notificationsEnabled: Boolean = true,
    val habitReminderTime: String = "09:00",
    val dailySummaryEnabled: Boolean = false,
    val darkModeEnabled: Boolean = false,
    val currencySymbol: String = "Rp",
    val exportFormat: ExportFormat = ExportFormat.CSV
)

enum class ExportFormat {
    CSV, JSON
}

interface UserPreferencesRepository {
    fun getPreferences(): Flow<UserPreferences>
    suspend fun setNotificationsEnabled(enabled: Boolean)
    suspend fun setHabitReminderTime(time: String)
    suspend fun setDailySummaryEnabled(enabled: Boolean)
    suspend fun setDarkModeEnabled(enabled: Boolean)
    suspend fun setCurrencySymbol(symbol: String)
    suspend fun setExportFormat(format: ExportFormat)
}
