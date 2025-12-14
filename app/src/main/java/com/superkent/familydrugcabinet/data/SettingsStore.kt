package com.superkent.familydrugcabinet.data
import android.annotation.SuppressLint

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extension property for DataStore
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * SettingsStore - DataStore preferences for app settings
 */
class SettingsStore(private val context: Context) {
    
    companion object {
        private val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        private val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        private val LANGUAGE = stringPreferencesKey("language")
        private val SELECTED_CABINET_ID = longPreferencesKey("selected_cabinet_id")
        private val SELECTED_FILTER = stringPreferencesKey("selected_filter")
        
        @Volatile
        private var INSTANCE: SettingsStore? = null

        @SuppressLint("StaticFieldLeak")
        fun getInstance(context: Context): SettingsStore {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SettingsStore(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    // Onboarding completed state
    val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[ONBOARDING_COMPLETED] ?: false
    }
    
    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[ONBOARDING_COMPLETED] = completed
        }
    }
    
    // Notifications enabled state
    val notificationsEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[NOTIFICATIONS_ENABLED] ?: true
    }
    
    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[NOTIFICATIONS_ENABLED] = enabled
        }
    }
    
    // Language preference (default: Vietnamese)
    val language: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[LANGUAGE] ?: "vi"
    }
    
    suspend fun setLanguage(lang: String) {
        context.dataStore.edit { preferences ->
            preferences[LANGUAGE] = lang
        }
    }
    
    // Selected Cabinet ID (null = all cabinets)
    val selectedCabinetId: Flow<Long?> = context.dataStore.data.map { preferences ->
        preferences[SELECTED_CABINET_ID]?.takeIf { it > 0 }
    }
    
    suspend fun setSelectedCabinetId(cabinetId: Long?) {
        context.dataStore.edit { preferences ->
            if (cabinetId != null && cabinetId > 0) {
                preferences[SELECTED_CABINET_ID] = cabinetId
            } else {
                preferences.remove(SELECTED_CABINET_ID)
            }
        }
    }
    
    // Selected Filter (default: ALL)
    val selectedFilter: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[SELECTED_FILTER] ?: "ALL"
    }
    
    suspend fun setSelectedFilter(filter: String) {
        context.dataStore.edit { preferences ->
            preferences[SELECTED_FILTER] = filter
        }
    }
}
