package com.applock.app.presentation.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.applock.app.presentation.common.AppLockTopBar
import com.applock.app.presentation.common.PrimaryButton
import com.applock.app.presentation.common.SecurityStatusCard

@Composable
fun HomeDashboardScreen(
    viewModel: HomeDashboardViewModel = HomeDashboardViewModel(),
    onNavigateToProtectedApps: () -> Unit,
    onNavigateToAddApps: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = { AppLockTopBar(title = "AppLock Dashboard") }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SecurityStatusCard(
                    isProtected = state.isProtected,
                    protectedCount = state.protectedCount
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        PrimaryButton(text = "Protected Apps", onClick = onNavigateToProtectedApps)
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        PrimaryButton(text = "Add Apps", onClick = onNavigateToAddApps)
                    }
                }
            }
            item {
                OutlinedButton(
                    onClick = onNavigateToSettings,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Settings & Security")
                }
            }
        }
    }
}
