package com.applock.app.presentation.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AddModerator
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.applock.app.presentation.common.*
import com.applock.app.ui.theme.AppLockThemeTokens
import com.applock.app.ui.theme.DeepGreen

@Composable
fun HomeDashboardScreen(
    viewModel: HomeDashboardViewModel,
    onNavigateToApplications: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToChangePin: () -> Unit,
    onNavigateToSecuritySettings: () -> Unit,
    onNavigateToPermissions: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val colors = AppLockThemeTokens.colors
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
            AppLockBrandHeader(onSettingsClick = onNavigateToSettings)
        },
        bottomBar = {
            AppLockBottomNav(
                selectedTab = BottomNavTab.HOME,
                onTabSelected = { tab ->
                    when (tab) {
                        BottomNavTab.HOME -> Unit
                        BottomNavTab.APPLICATIONS -> onNavigateToApplications()
                        BottomNavTab.SETTINGS -> onNavigateToSettings()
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
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Security Status Hero Card
            item {
                SecurityHeroCard(
                    isActive = state.isActive,
                    isServiceReady = state.isServiceReady,
                    isProtectionEnabled = state.isProtectionEnabled,
                    onClick = {
                        if (!state.isServiceReady) {
                            onNavigateToPermissions()
                        } else {
                            viewModel.toggleProtection(!state.isProtectionEnabled)
                        }
                    }
                )
            }

            // Compact Statistics (2-column grid)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        icon = Icons.Default.Apps,
                        dotColor = colors.accent,
                        value = state.protectedCount.toString(),
                        label = "Protected Apps",
                        onClick = onNavigateToApplications,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    StatCard(
                        icon = Icons.Default.Shield,
                        dotColor = if (state.isActive) colors.success else MaterialTheme.colorScheme.error,
                        value = when {
                            state.isActive -> "Active"
                            !state.isServiceReady -> "Setup"
                            else -> "Paused"
                        },
                        label = "Security Status",
                        onClick = {
                            if (!state.isServiceReady) onNavigateToPermissions() else onNavigateToSecuritySettings()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }

            // Protected Applications Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Protected Applications",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        TextButton(onClick = onNavigateToApplications) {
                            Text(
                                text = "Manage all",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (state.protectedApps.isEmpty()) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(onClick = onNavigateToApplications),
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 2.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "No apps protected yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Tap Add Applications to choose apps to lock.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            if (state.protectedApps.isNotEmpty()) {
                items(state.protectedApps.take(4), key = { it.packageName }) { app ->
                    ProtectedAppItem(
                        packageName = app.packageName,
                        appName = app.appName,
                        category = app.category,
                        isLocked = app.isProtected,
                        onToggleLock = { locked ->
                            viewModel.toggleAppProtection(app, locked)
                        }
                    )
                }
            }

            // Quick Actions Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Quick Actions",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    // Primary full-width Add Applications button
                    Button(
                        onClick = onNavigateToApplications,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddModerator,
                                    contentDescription = null
                                )
                                Text(
                                    text = "Add Applications",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null
                            )
                        }
                    }

                    // 2-column Secondary Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickSecondaryButton(
                            text = "Change PIN",
                            icon = Icons.Default.Pin,
                            onClick = onNavigateToChangePin,
                            modifier = Modifier.weight(1f)
                        )
                        QuickSecondaryButton(
                            text = "Security Settings",
                            icon = Icons.Default.Tune,
                            onClick = onNavigateToSecuritySettings,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SecurityHeroCard(
    isActive: Boolean,
    isServiceReady: Boolean,
    isProtectionEnabled: Boolean,
    onClick: () -> Unit
) {
    val colors = AppLockThemeTokens.colors
    val statusLabel = when {
        isActive -> "Active"
        !isServiceReady -> "Setup needed"
        else -> "Paused"
    }
    val statusDotColor = when {
        isActive -> colors.success
        !isServiceReady -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.secondary
    }
    val headline = when {
        isActive -> "Your privacy is protected"
        !isServiceReady -> "Complete setup to lock apps"
        else -> "App protection is paused"
    }
    val subtitle = when {
        isActive -> "Your selected apps are secured."
        !isServiceReady -> "Tap here to enable Accessibility & Overlay permissions."
        else -> "Tap here to resume app protection."
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colors.heroCard)
            .clickable(onClick = onClick)
    ) {
        // Subtle abstract shield geometry on bottom-right
        Canvas(
            modifier = Modifier
                .size(160.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 24.dp, y = 24.dp)
        ) {
            val w = size.width
            val h = size.height
            val outer = Path().apply {
                moveTo(w * 0.5f, h * 0.08f)
                lineTo(w * 0.85f, h * 0.22f)
                lineTo(w * 0.85f, h * 0.48f)
                cubicTo(w * 0.85f, h * 0.71f, w * 0.70f, h * 0.89f, w * 0.5f, h * 0.93f)
                cubicTo(w * 0.30f, h * 0.89f, w * 0.15f, h * 0.71f, w * 0.15f, h * 0.48f)
                lineTo(w * 0.15f, h * 0.22f)
                close()
            }
            val inner = Path().apply {
                moveTo(w * 0.5f, h * 0.20f)
                lineTo(w * 0.73f, h * 0.29f)
                lineTo(w * 0.73f, h * 0.47f)
                cubicTo(w * 0.73f, h * 0.64f, w * 0.63f, h * 0.77f, w * 0.5f, h * 0.80f)
                cubicTo(w * 0.37f, h * 0.77f, w * 0.27f, h * 0.64f, w * 0.27f, h * 0.47f)
                lineTo(w * 0.27f, h * 0.29f)
                close()
            }
            drawPath(outer, color = DeepGreen.copy(alpha = 0.40f), style = Stroke(width = 4f))
            drawPath(inner, color = DeepGreen.copy(alpha = 0.40f))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(DeepGreen.copy(alpha = 0.60f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = colors.onHeroCard,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.heroBadgeBg)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(statusDotColor)
                    )
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onHeroCard
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = headline,
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.onHeroCard
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.heroSubtext
                )
            }
        }
    }
}

@Composable
private fun StatCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    dotColor: androidx.compose.ui.graphics.Color,
    value: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppLockThemeTokens.colors
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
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
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun QuickSecondaryButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondary
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSecondary,
                maxLines = 1
            )
        }
    }
}
