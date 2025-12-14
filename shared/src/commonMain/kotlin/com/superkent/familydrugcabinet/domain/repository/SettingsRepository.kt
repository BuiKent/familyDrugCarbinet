package com.superkent.familydrugcabinet.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val onboardingCompleted: Flow<Boolean>
    val notificationsEnabled: Flow<Boolean>
    val language: Flow<String>
    val selectedCabinetId: Flow<Long?>
    val selectedFilter: Flow<String>
    
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun setNotificationsEnabled(enabled: Boolean)
    suspend fun setLanguage(lang: String)
    suspend fun setSelectedCabinetId(cabinetId: Long?)
    suspend fun setSelectedFilter(filter: String)
}
