package com.applock.app.presentation.apps

import androidx.lifecycle.ViewModel
import com.applock.app.domain.model.AppModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AppsState(
    val protectedApps: List<AppModel> = listOf(
        AppModel("com.whatsapp", "WhatsApp", isProtected = true, category = "Social"),
        AppModel("com.google.android.gm", "Gmail", isProtected = true, category = "Productivity"),
        AppModel("com.google.android.apps.photos", "Photos", isProtected = true, category = "Media")
    ),
    val allInstalledApps: List<AppModel> = listOf(
        AppModel("com.whatsapp", "WhatsApp", isProtected = true, category = "Social"),
        AppModel("com.google.android.gm", "Gmail", isProtected = true, category = "Productivity"),
        AppModel("com.google.android.apps.photos", "Photos", isProtected = true, category = "Media"),
        AppModel("com.instagram.android", "Instagram", isProtected = false, category = "Social"),
        AppModel("com.spotify.music", "Spotify", isProtected = false, category = "Media")
    ),
    val searchQuery: String = ""
)

class AppsViewModel : ViewModel() {
    private val _state = MutableStateFlow(AppsState())
    val state: StateFlow<AppsState> = _state.asStateFlow()

    fun updateSearchQuery(query: String) {
        _state.update { it.copy(searchQuery = query) }
    }

    fun toggleAppProtection(packageName: String, isProtected: Boolean) {
        _state.update { currentState ->
            val updatedAll = currentState.allInstalledApps.map {
                if (it.packageName == packageName) it.copy(isProtected = isProtected) else it
            }
            val updatedProtected = updatedAll.filter { it.isProtected }
            currentState.copy(allInstalledApps = updatedAll, protectedApps = updatedProtected)
        }
    }
}
