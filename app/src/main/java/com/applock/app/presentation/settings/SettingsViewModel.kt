package com.applock.app.presentation.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.applock.app.data.local.AppDatabase
import com.applock.app.data.local.PreferencesManager
import com.applock.app.data.repository.PreferencesRepository
import com.applock.app.data.repository.SecurityRepository
import com.applock.app.platform.AppLockAccessibilityService
import com.applock.app.platform.PackageManagerHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsState(
    val isBiometricEnabled: Boolean = true,
    val isDarkThemeEnabled: Boolean = false,
    val isAccessibilityGranted: Boolean = false,
    val isOverlayGranted: Boolean = false,
    val isProtectionEnabled: Boolean = true,
    val autoProtectNewApps: Boolean = false,
    val lockBehavior: String = "immediate",
    val hasPin: Boolean = false
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val preferencesRepository = PreferencesRepository(PreferencesManager(application))
    private val securityRepository = SecurityRepository(AppDatabase.getDatabase(application).securityDao())

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    init {
        refreshPermissions()
        viewModelScope.launch {
            combine(
                preferencesRepository.autoProtectNewApps,
                preferencesRepository.themeMode,
                preferencesRepository.protectionEnabled,
                preferencesRepository.lockBehavior,
                securityRepository.securitySettings
            ) { autoProtect, themeMode, protectionEnabled, lockBehavior, security ->
                SettingsState(
                    isBiometricEnabled = security?.isBiometricEnabled ?: true,
                    isDarkThemeEnabled = themeMode == "dark",
                    isAccessibilityGranted = _state.value.isAccessibilityGranted,
                    isOverlayGranted = _state.value.isOverlayGranted,
                    isProtectionEnabled = protectionEnabled,
                    autoProtectNewApps = autoProtect,
                    lockBehavior = lockBehavior,
                    hasPin = security != null
                )
            }.collect { updated ->
                _state.value = updated
            }
        }
    }

    fun refreshPermissions() {
        val ctx = getApplication<Application>()
        _state.update {
            it.copy(
                isAccessibilityGranted = PackageManagerHelper.isAccessibilityServiceEnabled(ctx),
                isOverlayGranted = PackageManagerHelper.isOverlayPermissionGranted(ctx)
            )
        }
    }

    fun toggleBiometric(enabled: Boolean) {
        _state.update { it.copy(isBiometricEnabled = enabled) }
        viewModelScope.launch {
            securityRepository.updateBiometricEnabled(enabled)
        }
    }

    fun toggleDarkTheme(enabled: Boolean) {
        _state.update { it.copy(isDarkThemeEnabled = enabled) }
        viewModelScope.launch {
            preferencesRepository.setThemeMode(if (enabled) "dark" else "light")
        }
    }

    fun toggleProtection(enabled: Boolean) {
        _state.update { it.copy(isProtectionEnabled = enabled) }
        if (!enabled) {
            AppLockAccessibilityService.clearUnlockedSession()
        }
        viewModelScope.launch {
            preferencesRepository.setProtectionEnabled(enabled)
        }
    }

    fun toggleAutoProtect(autoProtect: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoProtectNewApps(autoProtect)
        }
    }

    fun setLockBehavior(behavior: String) {
        _state.update { it.copy(lockBehavior = behavior) }
        AppLockAccessibilityService.clearUnlockedSession()
        viewModelScope.launch {
            preferencesRepository.setLockBehavior(behavior)
        }
    }
}
