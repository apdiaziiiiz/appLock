package com.applock.app.presentation.apps

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.applock.app.data.local.AppDatabase
import com.applock.app.data.repository.ProtectedAppRepository
import com.applock.app.domain.model.AppModel
import com.applock.app.platform.PackageManagerHelper
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AppsState(
    val protectedApps: List<AppModel> = emptyList(),
    val allInstalledApps: List<AppModel> = emptyList(),
    val searchQuery: String = ""
)

class AppsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ProtectedAppRepository(
        AppDatabase.getDatabase(application).protectedAppDao()
    )

    private val _state = MutableStateFlow(AppsState())
    val state: StateFlow<AppsState> = _state.asStateFlow()

    init {
        loadInstalledApps()
    }

    private fun loadInstalledApps() {
        viewModelScope.launch {
            val installed = PackageManagerHelper.getInstalledApps(getApplication())
            repository.allProtectedApps.collect { dbApps ->
                val updatedAll = installed.map { app ->
                    val found = dbApps.find { it.packageName == app.packageName }
                    if (found != null) app.copy(isProtected = found.isProtected) else app
                }
                _state.update {
                    it.copy(
                        allInstalledApps = updatedAll,
                        protectedApps = updatedAll.filter { a -> a.isProtected }
                    )
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _state.update { it.copy(searchQuery = query) }
    }

    fun toggleAppProtection(packageName: String, isProtected: Boolean) {
        viewModelScope.launch {
            val app = _state.value.allInstalledApps.find { it.packageName == packageName }
            if (app != null) {
                val updatedApp = app.copy(isProtected = isProtected)
                repository.insertOrUpdateApp(updatedApp)
            }
        }
    }
}
