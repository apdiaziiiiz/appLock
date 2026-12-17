package com.applock.app.presentation.dashboard

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class HomeDashboardState(
    val isProtected: Boolean = true,
    val protectedCount: Int = 12,
    val recentActivityCount: Int = 45
)

class HomeDashboardViewModel : ViewModel() {
    private val _state = MutableStateFlow(HomeDashboardState())
    val state: StateFlow<HomeDashboardState> = _state.asStateFlow()

    fun toggleProtection(enabled: Boolean) {
        _state.update { it.copy(isProtected = enabled) }
    }
}
