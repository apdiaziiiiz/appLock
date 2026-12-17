package com.applock.app.presentation.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.applock.app.data.local.AppDatabase
import com.applock.app.data.local.PreferencesManager
import com.applock.app.data.repository.PreferencesRepository
import com.applock.app.data.repository.ProtectedAppRepository
import com.applock.app.data.repository.SecurityRepository
import com.applock.app.domain.model.AppModel
import com.applock.app.platform.PackageManagerHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeDashboardState(
    val isProtectionEnabled: Boolean = true,
    val hasPin: Boolean = false,
    val isAccessibilityGranted: Boolean = false,
    val isOverlayGranted: Boolean = false,
    val protectedApps: List<AppModel> = emptyList(),
    val protectedCount: Int = 0
) {
    val isServiceReady: Boolean
        get() = isAccessibilityGranted && isOverlayGranted
    val isActive: Boolean
        get() = isProtectionEnabled && hasPin && isServiceReady
}

class HomeDashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val protectedAppRepository = ProtectedAppRepository(db.protectedAppDao())
    private val securityRepository = SecurityRepository(db.securityDao())
    private val preferencesRepository = PreferencesRepository(PreferencesManager(application))

    private val _state = MutableStateFlow(HomeDashboardState())
    val state: StateFlow<HomeDashboardState> = _state.asStateFlow()

    init {
        refreshPermissions()
        viewModelScope.launch {
            combine(
                protectedAppRepository.allProtectedApps,
                securityRepository.securitySettings,
                preferencesRepository.protectionEnabled
            ) { allApps, security, protectionEnabled ->
                val locked = allApps.filter { it.isProtected }
                Triple(locked, security != null, protectionEnabled)
            }.collect { (lockedApps, hasPin, protectionEnabled) ->
                _state.update {
                    it.copy(
                        isProtectionEnabled = protectionEnabled,
                        hasPin = hasPin,
                        protectedApps = lockedApps,
                        protectedCount = lockedApps.size
                    )
                }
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

    fun toggleProtection(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setProtectionEnabled(enabled)
        }
    }

    fun toggleAppProtection(app: AppModel, isProtected: Boolean) {
        viewModelScope.launch {
            protectedAppRepository.insertOrUpdateApp(app.copy(isProtected = isProtected))
        }
    }
}
