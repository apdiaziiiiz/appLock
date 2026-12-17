package com.applock.app.presentation.settings

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SettingsState(
    val isBiometricEnabled: Boolean = true,
    val isDarkThemeEnabled: Boolean = false,
    val isAccessibilityGranted: Boolean = false,
    val isUsageStatsGranted: Boolean = false
)

class SettingsViewModel : ViewModel() {
    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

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
}
