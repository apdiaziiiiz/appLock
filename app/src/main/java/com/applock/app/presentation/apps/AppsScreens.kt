package com.applock.app.presentation.apps

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.applock.app.presentation.common.AppLockTopBar
import com.applock.app.presentation.common.AppSelectionItem
import com.applock.app.presentation.common.ProtectedAppItem
import com.applock.app.presentation.common.SearchBar

@Composable
fun ProtectedAppsScreen(
    viewModel: AppsViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = { AppLockTopBar(title = "Protected Applications", onBackClick = onBack) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SearchBar(
                query = state.searchQuery,
                onQueryChange = viewModel::updateSearchQuery,
                placeholder = "Search protected apps..."
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filtered = state.protectedApps.filter {
                    it.appName.contains(state.searchQuery, ignoreCase = true)
                }
                items(filtered) { app ->
                    ProtectedAppItem(
                        appName = app.appName,
                        category = app.category,
                        isLocked = app.isProtected,
                        onToggleLock = { locked ->
                            viewModel.toggleAppProtection(app.packageName, locked)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AddApplicationsScreen(
    viewModel: AppsViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = { AppLockTopBar(title = "Add Applications", onBackClick = onBack) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SearchBar(
                query = state.searchQuery,
                onQueryChange = viewModel::updateSearchQuery,
                placeholder = "Search installed apps..."
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filtered = state.allInstalledApps.filter {
                    it.appName.contains(state.searchQuery, ignoreCase = true)
                }
                items(filtered) { app ->
                    AppSelectionItem(
                        appName = app.appName,
                        packageName = app.packageName,
                        isSelected = app.isProtected,
                        onSelectChange = { selected ->
                            viewModel.toggleAppProtection(app.packageName, selected)
                        }
                    )
                }
            }
        }
    }
}
