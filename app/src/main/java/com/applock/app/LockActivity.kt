package com.applock.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.applock.app.data.local.PreferencesManager
import com.applock.app.platform.AppLockAccessibilityService
import com.applock.app.platform.BiometricHelper
import com.applock.app.platform.PackageManagerHelper
import com.applock.app.presentation.auth.AuthViewModel
import com.applock.app.presentation.auth.AuthenticationScreen
import com.applock.app.ui.theme.AppLockTheme

class LockActivity : FragmentActivity() {

    companion object {
        const val EXTRA_TARGET_PACKAGE = "extra_target_package"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val targetPackage = intent.getStringExtra(EXTRA_TARGET_PACKAGE)
        val targetAppName = if (targetPackage != null) {
            PackageManagerHelper.getAppLabel(this, targetPackage)
        } else {
            "AppLock"
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_HOME)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                startActivity(homeIntent)
                finish()
            }
        })

        val preferencesManager = PreferencesManager(this)

        setContent {
            val themeMode by preferencesManager.themeMode.collectAsState(initial = "light")
            val authViewModel: AuthViewModel = viewModel()
            val isBiometricEnabled by authViewModel.isBiometricEnabled.collectAsState(initial = true)
            val biometricAvailable = BiometricHelper.isBiometricAvailable(this) && isBiometricEnabled

            LaunchedEffect(biometricAvailable) {
                if (biometricAvailable) {
                    BiometricHelper.showBiometricPrompt(
                        activity = this@LockActivity,
                        title = "Unlock $targetAppName",
                        subtitle = "Authenticate to continue",
                        onSuccess = {
                            unlockAndFinish(targetPackage)
                        },
                        onError = { /* User can enter PIN */ }
                    )
                }
            }

            AppLockTheme(darkTheme = themeMode == "dark") {
                AuthenticationScreen(
                    viewModel = authViewModel,
                    targetPackageName = targetPackage,
                    targetAppName = targetAppName,
                    showFingerprint = biometricAvailable,
                    onAuthenticateSuccess = {
                        unlockAndFinish(targetPackage)
                    },
                    onFingerprintClick = {
                        if (biometricAvailable) {
                            BiometricHelper.showBiometricPrompt(
                                activity = this@LockActivity,
                                title = "Unlock $targetAppName",
                                subtitle = "Authenticate to continue",
                                onSuccess = {
                                    unlockAndFinish(targetPackage)
                                },
                                onError = { /* Fallback to PIN */ }
                            )
                        }
                    },
                    onCancelClick = {
                        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                            addCategory(Intent.CATEGORY_HOME)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        startActivity(homeIntent)
                        finish()
                    }
                )
            }
        }
    }

    private fun unlockAndFinish(targetPackage: String?) {
        if (targetPackage != null) {
            AppLockAccessibilityService.markPackageUnlocked(targetPackage)
        }
        finish()
    }
}
