package com.applock.app.presentation.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.applock.app.data.local.PreferencesManager
import com.applock.app.data.repository.PreferencesRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SettingsState(
    val isBiometricEnabled: Boolean = true,
    val isDarkThemeEnabled: Boolean = false,
    val isAccessibilityGranted: Boolean = false,
    val isUsageStatsGranted: Boolean = false,
    val autoProtectNewApps: Boolean = false
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val preferencesRepository = PreferencesRepository(
        PreferencesManager(application)
    )

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.autoProtectNewApps.collect { autoProtect ->
                _state.update { it.copy(autoProtectNewApps = autoProtect) }
            }
        }
    }

    fun toggleBiometric(enabled: Boolean) {
        _state.update { it.copy(isBiometricEnabled = enabled) }
    }

    fun toggleDarkTheme(enabled: Boolean) {
        _state.update { it.copy(isDarkThemeEnabled = enabled) }
    }

    fun updateAccessibilityGranted(granted: Boolean) {
        _state.update { it.copy(isAccessibilityGranted = granted) }
    }

    fun updateUsageStatsGranted(granted: Boolean) {
        _state.update { it.copy(isUsageStatsGranted = granted) }
    }

    fun toggleAutoProtect(autoProtect: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoProtectNewApps(autoProtect)
        }
    }
}
