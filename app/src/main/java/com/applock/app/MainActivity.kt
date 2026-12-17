package com.applock.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.applock.app.platform.BiometricHelper
import com.applock.app.presentation.apps.*
import com.applock.app.presentation.auth.*
import com.applock.app.presentation.dashboard.*
import com.applock.app.presentation.settings.*
import com.applock.app.ui.theme.AppLockTheme

sealed class Screen {
    object Dashboard : Screen()
    object ProtectedApps : Screen()
    object AddApps : Screen()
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
            AppLockTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var currentScreen by remember { mutableStateOf<Screen>(Screen.Dashboard) }
                    var tempPin by remember { mutableStateOf("") }

                    val appsViewModel: AppsViewModel = viewModel()
                    val authViewModel: AuthViewModel = viewModel()
                    val settingsViewModel: SettingsViewModel = viewModel()

                    when (val screen = currentScreen) {
                        is Screen.Dashboard -> {
                            HomeDashboardScreen(
                                onNavigateToProtectedApps = { currentScreen = Screen.ProtectedApps },
                                onNavigateToAddApps = { currentScreen = Screen.AddApps },
                                onNavigateToSettings = { currentScreen = Screen.Settings }
                            )
                        }
                        is Screen.ProtectedApps -> {
                            ProtectedAppsScreen(
                                viewModel = appsViewModel,
                                onBack = { currentScreen = Screen.Dashboard }
                            )
                        }
                        is Screen.AddApps -> {
                            AddApplicationsScreen(
                                viewModel = appsViewModel,
                                onBack = { currentScreen = Screen.Dashboard }
                            )
                        }
                        is Screen.PinSetup -> {
                            PinSetupScreen(
                                viewModel = authViewModel,
                                onPinComplete = { pin ->
                                    tempPin = pin
                                    authViewModel.resetPin()
                                    currentScreen = Screen.PinConfirmation
                                }
                            )
                        }
                        is Screen.PinConfirmation -> {
                            PinConfirmationScreen(
                                viewModel = authViewModel,
                                originalPin = tempPin,
                                onSuccess = {
                                    authViewModel.resetPin()
                                    currentScreen = Screen.Dashboard
                                },
                                onError = {
                                    // Handle incorrect PIN confirmation retry or reset
                                }
                            )
                        }
                        is Screen.Authentication -> {
                            AuthenticationScreen(
                                viewModel = authViewModel,
                                onAuthenticateSuccess = {
                                    authViewModel.resetPin()
                                    currentScreen = Screen.Dashboard
                                },
                                onFingerprintClick = {
                                    if (BiometricHelper.isBiometricAvailable(this@MainActivity)) {
                                        BiometricHelper.showBiometricPrompt(
                                            activity = this@MainActivity,
                                            title = "Unlock AppLock",
                                            subtitle = "Authenticate with fingerprint",
                                            onSuccess = {
                                                currentScreen = Screen.Dashboard
                                            },
                                            onError = { _ ->
                                                // Fallback to PIN entry on screen
                                            }
                                        )
                                    }
                                }
                            )
                        }
                        is Screen.Settings -> {
                            SettingsScreen(
                                viewModel = settingsViewModel,
                                onNavigateToSecurity = { currentScreen = Screen.SecuritySettings },
                                onNavigateToPermissions = { currentScreen = Screen.Permissions },
                                onNavigateToAbout = { currentScreen = Screen.About },
                                onBack = { currentScreen = Screen.Dashboard }
                            )
                        }
                        is Screen.SecuritySettings -> {
                            SecuritySettingsScreen(
                                viewModel = settingsViewModel,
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
                            AboutApplicationScreen(
                                onBack = { currentScreen = Screen.Settings }
                            )
                        }
                    }
                }
            }
        }
    }
}
