package com.applock.app.presentation.apps

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.applock.app.data.local.AppDatabase
import com.applock.app.data.repository.ProtectedAppRepository
import com.applock.app.domain.model.AppModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AppsState(
    val protectedApps: List<AppModel> = emptyList(),
    val allInstalledApps: List<AppModel> = listOf(
        AppModel("com.whatsapp", "WhatsApp", isProtected = false, category = "Social"),
        AppModel("com.google.android.gm", "Gmail", isProtected = false, category = "Productivity"),
        AppModel("com.google.android.apps.photos", "Photos", isProtected = false, category = "Media"),
        AppModel("com.instagram.android", "Instagram", isProtected = false, category = "Social"),
        AppModel("com.spotify.music", "Spotify", isProtected = false, category = "Media")
    ),
    val searchQuery: String = ""
)

class AppsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ProtectedAppRepository(
        AppDatabase.getDatabase(application).protectedAppDao()
    )

    private val _state = MutableStateFlow(AppsState())
    val state: StateFlow<AppsState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.allProtectedApps.collect { dbApps ->
                _state.update { currentState ->
                    val updatedAll = currentState.allInstalledApps.map { installed ->
                        val found = dbApps.find { it.packageName == installed.packageName }
                        if (found != null) installed.copy(isProtected = found.isProtected) else installed
                    }
                    currentState.copy(
                        allInstalledApps = updatedAll,
                        protectedApps = updatedAll.filter { it.isProtected }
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
