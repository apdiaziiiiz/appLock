package com.applock.app.data.repository

import com.applock.app.data.local.PreferencesManager
import kotlinx.coroutines.flow.Flow

class PreferencesRepository(private val preferencesManager: PreferencesManager) {

    val themeMode: Flow<String> = preferencesManager.themeMode
    val onboardingCompleted: Flow<Boolean> = preferencesManager.onboardingCompleted
    val autoProtectNewApps: Flow<Boolean> = preferencesManager.autoProtectNewApps
    val protectionEnabled: Flow<Boolean> = preferencesManager.protectionEnabled

    suspend fun setThemeMode(mode: String) {
        preferencesManager.setThemeMode(mode)
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        preferencesManager.setOnboardingCompleted(completed)
    }

    suspend fun setAutoProtectNewApps(autoProtect: Boolean) {
        preferencesManager.setAutoProtectNewApps(autoProtect)
    }

    suspend fun setProtectionEnabled(enabled: Boolean) {
        preferencesManager.setProtectionEnabled(enabled)
    }
}
