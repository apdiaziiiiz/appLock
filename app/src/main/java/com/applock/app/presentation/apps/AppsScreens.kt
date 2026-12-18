package com.applock.app.presentation.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.applock.app.presentation.common.*
import com.applock.app.ui.theme.AppLockThemeTokens

@Composable
fun ApplicationsScreen(
    viewModel: AppsViewModel,
    onNavigateToHome: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val colors = AppLockThemeTokens.colors

    val filteredApps = state.allInstalledApps.filter { app ->
        val matchesSearch = app.appName.contains(state.searchQuery, ignoreCase = true) ||
            app.packageName.contains(state.searchQuery, ignoreCase = true)
        val matchesFilter = !state.showProtectedOnly || app.isProtected
        matchesSearch && matchesFilter
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppLockBrandHeader(onSettingsClick = onNavigateToSettings)
        },
        bottomBar = {
            AppLockBottomNav(
                selectedTab = BottomNavTab.APPLICATIONS,
                onTabSelected = { tab ->
                    when (tab) {
                        BottomNavTab.HOME -> onNavigateToHome()
                        BottomNavTab.APPLICATIONS -> Unit
                        BottomNavTab.SETTINGS -> onNavigateToSettings()
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Protect your apps",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Choose which applications require authentication.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            AppSearchBar(
                query = state.searchQuery,
                onQueryChange = viewModel::updateSearchQuery,
                placeholder = "Search installed apps..."
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Selection count & filter pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${state.protectedApps.size} of ${state.allInstalledApps.size} apps selected",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )

                val pillBg = if (state.showProtectedOnly) MaterialTheme.colorScheme.primary else colors.surfaceSelected
                val pillText = if (state.showProtectedOnly) MaterialTheme.colorScheme.onPrimary else colors.onSurfaceSelected
                val dotColor = if (state.showProtectedOnly) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary

                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(pillBg)
                        .clickable { viewModel.toggleProtectedOnlyFilter() }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    Text(
                        text = "Protected",
                        style = MaterialTheme.typography.labelSmall,
                        color = pillText
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        AppSelectionItem(
                            packageName = app.packageName,
                            appName = app.appName,
                            isSelected = app.isProtected,
                            onSelectChange = { selected ->
                                viewModel.toggleAppProtection(app.packageName, selected)
                            }
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                PrimaryActionButton(
                    text = "Save Selection",
                    onClick = onNavigateToHome
                )
            }
        }
    }
}
