package com.applock.app.presentation.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.applock.app.presentation.common.*

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateToSecurity: () -> Unit,
    onNavigateToPermissions: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = { AppLockTopBar(title = "Settings", onBackClick = onBack) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            item {
                SettingsItem(
                    title = "Security & PIN",
                    subtitle = "Manage PIN and Biometrics",
                    icon = Icons.Default.Lock,
                    onClick = onNavigateToSecurity
                )
            }
            item {
                SettingsItem(
                    title = "Permissions",
                    subtitle = "Usage Access and Accessibility",
                    icon = Icons.Default.CheckCircle,
                    onClick = onNavigateToPermissions
                )
            }
            item {
                SettingsItem(
                    title = "About AppLock",
                    subtitle = "Version 1.0.0 - Offline Secure",
                    icon = Icons.Default.Info,
                    onClick = onNavigateToAbout
                )
            }
        }
    }
}

@Composable
fun SecuritySettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = { AppLockTopBar(title = "Security Settings", onBackClick = onBack) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "Biometric Unlock", style = MaterialTheme.typography.titleMedium)
                        Text(text = "Use fingerprint to unlock apps", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                    }
                    Switch(checked = state.isBiometricEnabled, onCheckedChange = viewModel::toggleBiometric)
                }
            }
        }
    }
}

@Composable
fun PermissionManagementScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = { AppLockTopBar(title = "Permissions", onBackClick = onBack) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PermissionStatusCard(
                    title = "Usage Access",
                    description = "Required to detect when protected apps are launched.",
                    isGranted = state.isUsageStatsGranted,
                    onRequestPermission = { viewModel.updateUsageStatsGranted(true) }
                )
            }
            item {
                PermissionStatusCard(
                    title = "Accessibility Service",
                    description = "Ensures instant app locking detection over running tasks.",
                    isGranted = state.isAccessibilityGranted,
                    onRequestPermission = { viewModel.updateAccessibilityGranted(true) }
                )
            }
        }
    }
}

@Composable
fun AboutApplicationScreen(
    onBack: () -> Unit
) {
    Scaffold(
        topBar = { AppLockTopBar(title = "About AppLock", onBackClick = onBack) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "AppLock", style = MaterialTheme.typography.headlineLarge)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Version 1.0.0", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "A complete, modern, secure, offline-first Android App Lock application.", style = MaterialTheme.typography.bodyLarge)
        }
    }
}
