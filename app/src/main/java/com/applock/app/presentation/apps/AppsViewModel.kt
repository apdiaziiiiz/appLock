package com.applock.app.presentation.apps

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.applock.app.data.local.AppDatabase
import com.applock.app.data.repository.ProtectedAppRepository
import com.applock.app.domain.model.AppModel
import com.applock.app.platform.PackageManagerHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AppsState(
    val protectedApps: List<AppModel> = emptyList(),
    val allInstalledApps: List<AppModel> = emptyList(),
    val searchQuery: String = "",
    val showProtectedOnly: Boolean = false,
    val isLoading: Boolean = true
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
            val installed = withContext(Dispatchers.IO) {
                PackageManagerHelper.getInstalledApps(getApplication())
            }
            repository.allProtectedApps.collect { dbApps ->
                val dbMap = dbApps.associateBy { it.packageName }
                val updatedAll = installed.map { app ->
                    val found = dbMap[app.packageName]
                    if (found != null) app.copy(isProtected = found.isProtected) else app
                }
                _state.update {
                    it.copy(
                        allInstalledApps = updatedAll,
                        protectedApps = updatedAll.filter { a -> a.isProtected },
                        isLoading = false
                    )
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _state.update { it.copy(searchQuery = query) }
    }

    fun toggleProtectedOnlyFilter() {
        _state.update { it.copy(showProtectedOnly = !it.showProtectedOnly) }
    }

    fun toggleAppProtection(packageName: String, isProtected: Boolean) {
        viewModelScope.launch {
            val app = _state.value.allInstalledApps.find { it.packageName == packageName }
            if (app != null) {
                repository.insertOrUpdateApp(app.copy(isProtected = isProtected))
            }
        }
    }
}
