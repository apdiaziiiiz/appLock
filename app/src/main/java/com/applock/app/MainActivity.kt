package com.applock.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalLifecycleOwner
import com.applock.app.platform.BiometricHelper
import com.applock.app.presentation.apps.ApplicationsScreen
import com.applock.app.presentation.apps.AppsViewModel
import com.applock.app.presentation.auth.AuthViewModel
import com.applock.app.presentation.auth.AuthenticationScreen
import com.applock.app.presentation.auth.PinConfirmationScreen
import com.applock.app.presentation.auth.PinSetupScreen
import com.applock.app.presentation.dashboard.HomeDashboardScreen
import com.applock.app.presentation.dashboard.HomeDashboardViewModel
import com.applock.app.presentation.settings.*
import com.applock.app.ui.theme.AppLockTheme
import kotlinx.coroutines.flow.first

sealed class Screen {
    object Loading : Screen()
    object Dashboard : Screen()
    object Applications : Screen()
    object PinSetup : Screen()
    object PinConfirmation : Screen()
    object Authentication : Screen()
    object Settings : Screen()
    object SecuritySettings : Screen()
    object Permissions : Screen()
    object About : Screen()
}

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val settingsViewModel: SettingsViewModel = viewModel()
            val settingsState by settingsViewModel.state.collectAsState()

            AppLockTheme(darkTheme = settingsState.isDarkThemeEnabled) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val dashboardViewModel: HomeDashboardViewModel = viewModel()
                    val appsViewModel: AppsViewModel = viewModel()
                    val authViewModel: AuthViewModel = viewModel()

                    var currentScreen by remember { mutableStateOf<Screen>(Screen.Loading) }
                    var tempPin by remember { mutableStateOf("") }
                    var isChangingPin by remember { mutableStateOf(false) }

                    LaunchedEffect(Unit) {
                        val hasPin = authViewModel.hasPinSet.first()
                        currentScreen = if (hasPin) Screen.Authentication else Screen.PinSetup
                    }

                    val lifecycleOwner = LocalLifecycleOwner.current
                    val lockBehavior = settingsState.lockBehavior
                    DisposableEffect(lifecycleOwner, lockBehavior) {
                        val observer = LifecycleEventObserver { _, event ->
                            if (event == Lifecycle.Event.ON_STOP && lockBehavior == "immediate") {
                                val shouldRelock = currentScreen !is Screen.Loading &&
                                    currentScreen !is Screen.Authentication &&
                                    currentScreen !is Screen.PinSetup &&
                                    currentScreen !is Screen.PinConfirmation &&
                                    currentScreen !is Screen.Permissions
                                if (shouldRelock) {
                                    authViewModel.resetPin()
                                    currentScreen = Screen.Authentication
                                }
                            }
                        }
                        lifecycleOwner.lifecycle.addObserver(observer)
                        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                    }

                    val isBiometricEnabled by authViewModel.isBiometricEnabled.collectAsState(initial = true)
                    val biometricAvailable = BiometricHelper.isBiometricAvailable(this) && isBiometricEnabled

                    when (currentScreen) {
                        is Screen.Loading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            }
                        }

                        is Screen.Authentication -> {
                            LaunchedEffect(biometricAvailable) {
                                if (biometricAvailable) {
                                    BiometricHelper.showBiometricPrompt(
                                        activity = this@MainActivity,
                                        title = "Unlock AppLock",
                                        subtitle = "Authenticate to access AppLock",
                                        onSuccess = {
                                            authViewModel.markAuthenticated()
                                            currentScreen = Screen.Dashboard
                                        },
                                        onError = { /* Fallback to PIN */ }
                                    )
                                }
                            }
                            AuthenticationScreen(
                                viewModel = authViewModel,
                                targetPackageName = null,
                                targetAppName = "AppLock",
                                showFingerprint = biometricAvailable,
                                onAuthenticateSuccess = {
                                    currentScreen = Screen.Dashboard
                                },
                                onFingerprintClick = {
                                    if (biometricAvailable) {
                                        BiometricHelper.showBiometricPrompt(
                                            activity = this@MainActivity,
                                            title = "Unlock AppLock",
                                            subtitle = "Authenticate to access AppLock",
                                            onSuccess = {
                                                authViewModel.markAuthenticated()
                                                currentScreen = Screen.Dashboard
                                            },
                                            onError = { /* Fallback to PIN */ }
                                        )
                                    }
                                },
                                onCancelClick = {
                                    finish()
                                }
                            )
                        }

                        is Screen.PinSetup -> {
                            PinSetupScreen(
                                viewModel = authViewModel,
                                isChangingPin = isChangingPin,
                                onPinEntered = { pin ->
                                    tempPin = pin
                                    currentScreen = Screen.PinConfirmation
                                },
                                onCancel = if (isChangingPin) {
                                    {
                                        isChangingPin = false
                                        currentScreen = Screen.Dashboard
                                    }
                                } else null
                            )
                        }

                        is Screen.PinConfirmation -> {
                            PinConfirmationScreen(
                                viewModel = authViewModel,
                                originalPin = tempPin,
                                onSuccess = {
                                    isChangingPin = false
                                    currentScreen = Screen.Dashboard
                                },
                                onBack = {
                                    currentScreen = Screen.PinSetup
                                }
                            )
                        }

                        is Screen.Dashboard -> {
                            HomeDashboardScreen(
                                viewModel = dashboardViewModel,
                                onNavigateToApplications = { currentScreen = Screen.Applications },
                                onNavigateToSettings = { currentScreen = Screen.Settings },
                                onNavigateToChangePin = {
                                    isChangingPin = true
                                    authViewModel.resetPin()
                                    currentScreen = Screen.PinSetup
                                },
                                onNavigateToSecuritySettings = { currentScreen = Screen.SecuritySettings },
                                onNavigateToPermissions = { currentScreen = Screen.Permissions }
                            )
                        }

                        is Screen.Applications -> {
                            ApplicationsScreen(
                                viewModel = appsViewModel,
                                onNavigateToHome = { currentScreen = Screen.Dashboard },
                                onNavigateToSettings = { currentScreen = Screen.Settings }
                            )
                        }

                        is Screen.Settings -> {
                            SettingsScreen(
                                viewModel = settingsViewModel,
                                onNavigateToHome = { currentScreen = Screen.Dashboard },
                                onNavigateToApplications = { currentScreen = Screen.Applications },
                                onNavigateToSecurity = { currentScreen = Screen.SecuritySettings },
                                onNavigateToPermissions = { currentScreen = Screen.Permissions },
                                onNavigateToAbout = { currentScreen = Screen.About }
                            )
                        }

                        is Screen.SecuritySettings -> {
                            SecuritySettingsScreen(
                                viewModel = settingsViewModel,
                                onChangePinClick = {
                                    isChangingPin = true
                                    authViewModel.resetPin()
                                    currentScreen = Screen.PinSetup
                                },
                                onBack = { currentScreen = Screen.Settings }
                            )
                        }

                        is Screen.Permissions -> {
                            PermissionManagementScreen(
                                viewModel = settingsViewModel,
                                onBack = { currentScreen = Screen.Settings }
                            )
                        }

                        is Screen.About -> {
                            AboutScreen(
                                onBack = { currentScreen = Screen.Settings }
                            )
                        }
                    }
                }
            }
        }
    }
}
