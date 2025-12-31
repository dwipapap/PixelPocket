package com.pixelpocket.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pixelpocket.app.domain.repository.ExportFormat
import com.pixelpocket.app.domain.repository.UserPreferences
import com.pixelpocket.app.domain.repository.UserPreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferencesRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : UserPreferencesRepository {
    
    private object PreferencesKeys {
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val HABIT_REMINDER_TIME = stringPreferencesKey("habit_reminder_time")
        val DAILY_SUMMARY_ENABLED = booleanPreferencesKey("daily_summary_enabled")
        val DARK_MODE_ENABLED = booleanPreferencesKey("dark_mode_enabled")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val EXPORT_FORMAT = stringPreferencesKey("export_format")
    }
    
    override fun getPreferences(): Flow<UserPreferences> {
        return context.dataStore.data.map { preferences ->
            UserPreferences(
                notificationsEnabled = preferences[PreferencesKeys.NOTIFICATIONS_ENABLED] ?: true,
                habitReminderTime = preferences[PreferencesKeys.HABIT_REMINDER_TIME] ?: "09:00",
                dailySummaryEnabled = preferences[PreferencesKeys.DAILY_SUMMARY_ENABLED] ?: false,
                darkModeEnabled = preferences[PreferencesKeys.DARK_MODE_ENABLED] ?: false,
                currencySymbol = preferences[PreferencesKeys.CURRENCY_SYMBOL] ?: "Rp",
                exportFormat = preferences[PreferencesKeys.EXPORT_FORMAT]?.let { 
                    ExportFormat.valueOf(it) 
                } ?: ExportFormat.CSV
            )
        }
    }
    
    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.NOTIFICATIONS_ENABLED] = enabled
        }
    }
    
    override suspend fun setHabitReminderTime(time: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.HABIT_REMINDER_TIME] = time
        }
    }
    
    override suspend fun setDailySummaryEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DAILY_SUMMARY_ENABLED] = enabled
        }
    }
    
    override suspend fun setDarkModeEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DARK_MODE_ENABLED] = enabled
        }
    }
    
    override suspend fun setCurrencySymbol(symbol: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.CURRENCY_SYMBOL] = symbol
        }
    }
    
    override suspend fun setExportFormat(format: ExportFormat) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.EXPORT_FORMAT] = format.name
        }
    }
}
