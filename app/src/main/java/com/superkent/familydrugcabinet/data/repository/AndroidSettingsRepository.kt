package com.superkent.familydrugcabinet.data.repository

import com.superkent.familydrugcabinet.data.SettingsStore
import com.superkent.familydrugcabinet.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class AndroidSettingsRepository(
    private val settingsStore: SettingsStore
) : SettingsRepository {
    override val onboardingCompleted: Flow<Boolean>
        get() = settingsStore.onboardingCompleted

    override val notificationsEnabled: Flow<Boolean>
        get() = settingsStore.notificationsEnabled

    override val language: Flow<String>
        get() = settingsStore.language

    override val selectedCabinetId: Flow<Long?>
        get() = settingsStore.selectedCabinetId

    override val selectedFilter: Flow<String>
        get() = settingsStore.selectedFilter

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        settingsStore.setOnboardingCompleted(completed)
    }

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        settingsStore.setNotificationsEnabled(enabled)
    }

    override suspend fun setLanguage(lang: String) {
        settingsStore.setLanguage(lang)
    }

    override suspend fun setSelectedCabinetId(cabinetId: Long?) {
        settingsStore.setSelectedCabinetId(cabinetId)
    }

    override suspend fun setSelectedFilter(filter: String) {
        settingsStore.setSelectedFilter(filter)
    }
}
