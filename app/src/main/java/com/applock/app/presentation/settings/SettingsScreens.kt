package com.applock.app.presentation.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.applock.app.R
import com.applock.app.presentation.common.*
import com.applock.app.ui.theme.AppLockThemeTokens

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateToHome: () -> Unit,
    onNavigateToApplications: () -> Unit,
    onNavigateToSecurity: () -> Unit,
    onNavigateToPermissions: () -> Unit,
    onNavigateToAbout: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val colors = AppLockThemeTokens.colors

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppLockBrandHeader(onSettingsClick = {})
        },
        bottomBar = {
            AppLockBottomNav(
                selectedTab = BottomNavTab.SETTINGS,
                onTabSelected = { tab ->
                    when (tab) {
                        BottomNavTab.HOME -> onNavigateToHome()
                        BottomNavTab.APPLICATIONS -> onNavigateToApplications()
                        BottomNavTab.SETTINGS -> Unit
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Manage security, permissions, and preferences.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textSecondary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                SettingsRowCard(
                    title = "App Protection",
                    subtitle = if (state.isProtectionEnabled) "Active for locked apps" else "Paused",
                    icon = Icons.Default.Shield,
                    onClick = { viewModel.toggleProtection(!state.isProtectionEnabled) },
                    trailing = {
                        Switch(
                            checked = state.isProtectionEnabled,
                            onCheckedChange = viewModel::toggleProtection,
                            colors = appLockSwitchColors()
                        )
                    }
                )
            }

            item {
                SettingsRowCard(
                    title = "Security & PIN",
                    subtitle = "Change PIN and biometric unlock",
                    icon = Icons.Default.Lock,
                    onClick = onNavigateToSecurity,
                    trailing = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.textSecondary
                        )
                    }
                )
            }

            item {
                SettingsRowCard(
                    title = "Permissions",
                    subtitle = if (state.isAccessibilityGranted && state.isOverlayGranted) {
                        "All required permissions granted"
                    } else {
                        "Setup required to lock apps"
                    },
                    icon = Icons.Default.VerifiedUser,
                    onClick = onNavigateToPermissions,
                    trailing = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.textSecondary
                        )
                    }
                )
            }

            item {
                SettingsRowCard(
                    title = "Dark Theme",
                    subtitle = if (state.isDarkThemeEnabled) "Deep forest dark mode" else "Warm white light mode",
                    icon = Icons.Default.DarkMode,
                    onClick = { viewModel.toggleDarkTheme(!state.isDarkThemeEnabled) },
                    trailing = {
                        Switch(
                            checked = state.isDarkThemeEnabled,
                            onCheckedChange = viewModel::toggleDarkTheme,
                            colors = appLockSwitchColors()
                        )
                    }
                )
            }

            item {
                SettingsRowCard(
                    title = "About AppLock",
                    subtitle = "Version 1.1.0 · Offline Secure",
                    icon = Icons.Default.Info,
                    onClick = onNavigateToAbout,
                    trailing = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.textSecondary
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun SecuritySettingsScreen(
    viewModel: SettingsViewModel,
    onChangePinClick: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val colors = AppLockThemeTokens.colors

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppLockSubTopBar(title = "Security & PIN", onBackClick = onBack)
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SettingsRowCard(
                title = "Change PIN Code",
                subtitle = "Update your 4-digit security PIN",
                icon = Icons.Default.Pin,
                onClick = onChangePinClick,
                trailing = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = colors.textSecondary
                    )
                }
            )

            SettingsRowCard(
                title = "Biometric Unlock",
                subtitle = "Use fingerprint to unlock protected apps",
                icon = Icons.Default.Fingerprint,
                onClick = { viewModel.toggleBiometric(!state.isBiometricEnabled) },
                trailing = {
                    Switch(
                        checked = state.isBiometricEnabled,
                        onCheckedChange = viewModel::toggleBiometric,
                        colors = appLockSwitchColors()
                    )
                }
            )

            SettingsRowCard(
                title = "Auto-Protect New Apps",
                subtitle = "Automatically lock newly installed apps",
                icon = Icons.Default.AddModerator,
                onClick = { viewModel.toggleAutoProtect(!state.autoProtectNewApps) },
                trailing = {
                    Switch(
                        checked = state.autoProtectNewApps,
                        onCheckedChange = viewModel::toggleAutoProtect,
                        colors = appLockSwitchColors()
                    )
                }
            )

            LockBehaviorSelectorCard(
                selectedBehavior = state.lockBehavior,
                onSelect = viewModel::setLockBehavior
            )
        }
    }
}

@Composable
private fun LockBehaviorSelectorCard(
    selectedBehavior: String,
    onSelect: (String) -> Unit
) {
    val colors = AppLockThemeTokens.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surfaceSelected),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = colors.onSurfaceSelected,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = "Lock Session",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Choose when AppLock asks for your PIN again",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }

            LockBehaviorOption(
                title = "Immediate",
                description = "Always ask for PIN when returning to AppLock or a locked app.",
                selected = selectedBehavior == "immediate",
                onClick = { onSelect("immediate") }
            )

            LockBehaviorOption(
                title = "This Session",
                description = "Ask once per session (no PIN on second visit).",
                selected = selectedBehavior == "session",
                onClick = { onSelect("session") }
            )
        }
    }
}

@Composable
private fun LockBehaviorOption(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = AppLockThemeTokens.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) colors.surfaceSelected else MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (selected) colors.onSurfaceSelected else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = MaterialTheme.colorScheme.primary,
                    unselectedColor = colors.outline
                )
            )
        }
    }
}

@Composable
fun PermissionManagementScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppLockSubTopBar(title = "Permissions", onBackClick = onBack)
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PermissionCard(
                    title = "Accessibility Service",
                    description = "Detects when a protected app opens so AppLock can show the lock screen.",
                    isGranted = state.isAccessibilityGranted,
                    onRequest = {
                        context.startActivity(
                            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                        )
                    }
                )
            }
            item {
                PermissionCard(
                    title = "Display Over Other Apps",
                    description = "Allows AppLock to display the PIN and fingerprint screen over locked apps.",
                    isGranted = state.isOverlayGranted,
                    onRequest = {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${context.packageName}")
                            ).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun PermissionCard(
    title: String,
    description: String,
    isGranted: Boolean,
    onRequest: () -> Unit
) {
    val colors = AppLockThemeTokens.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (isGranted) colors.surfaceSelected
                            else MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isGranted) colors.success else MaterialTheme.colorScheme.error)
                    )
                    Text(
                        text = if (isGranted) "Granted" else "Required",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isGranted) colors.onSurfaceSelected else MaterialTheme.colorScheme.error
                    )
                }
            }

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )

            if (!isGranted) {
                PrimaryActionButton(
                    text = "Grant Permission",
                    onClick = onRequest
                )
            }
        }
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val colors = AppLockThemeTokens.colors
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppLockSubTopBar(title = "About AppLock", onBackClick = onBack)
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground_img),
                    contentDescription = "AppLock",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(60.dp)
                )
            }
            Text(
                text = "AppLock",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Version 1.1.0 · Offline Secure",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "AppLock protects your installed applications locally on your device using salted PIN hashing, Android BiometricPrompt, and local accessibility monitoring. No data leaves your device.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(20.dp)
                )
            }
        }
    }
}
