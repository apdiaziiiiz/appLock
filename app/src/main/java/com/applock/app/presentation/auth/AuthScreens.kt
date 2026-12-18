package com.applock.app.presentation.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.applock.app.R
import com.applock.app.presentation.common.*
import com.applock.app.ui.theme.AppLockThemeTokens

@Composable
fun PinSetupScreen(
    viewModel: AuthViewModel,
    isChangingPin: Boolean = false,
    onPinEntered: (String) -> Unit,
    onCancel: (() -> Unit)? = null
) {
    val state by viewModel.state.collectAsState()
    val colors = AppLockThemeTokens.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.pinSetupBg)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Branding & Prompt
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(top = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .shadow(2.dp, RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground_img),
                    contentDescription = "AppLock",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(46.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (isChangingPin) "Create new PIN" else "Create your PIN",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.onPinSetupBg,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Choose a secure 4-digit PIN to protect your applications.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onPinSetupBg.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
            }

            PinIndicator(
                length = state.pinLength,
                filledCount = state.pinInput.length,
                unfilledBorderColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Numeric Keypad
        NumericKeypad(
            onNumberClick = viewModel::appendSetupDigit,
            onDeleteClick = viewModel::deleteDigit,
            backspaceContainerColor = MaterialTheme.colorScheme.background,
            backspaceContentColor = MaterialTheme.colorScheme.onBackground
        )

        // Continue & optional Cancel
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PrimaryActionButton(
                text = "Continue",
                enabled = state.pinInput.length == state.pinLength,
                onClick = {
                    val pin = state.pinInput
                    viewModel.resetPin()
                    onPinEntered(pin)
                }
            )
            if (onCancel != null) {
                TextButton(
                    onClick = {
                        viewModel.resetPin()
                        onCancel()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onPinSetupBg
                    )
                }
            }
        }
    }
}

@Composable
fun PinConfirmationScreen(
    viewModel: AuthViewModel,
    originalPin: String,
    onSuccess: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val colors = AppLockThemeTokens.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.pinSetupBg)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(top = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .shadow(2.dp, RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground_img),
                    contentDescription = "AppLock",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(46.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Confirm your PIN",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.onPinSetupBg,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Re-enter your 4-digit PIN to confirm.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onPinSetupBg.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
            }

            PinIndicator(
                length = state.pinLength,
                filledCount = state.pinInput.length,
                unfilledBorderColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )

            Box(modifier = Modifier.heightIn(min = 24.dp), contentAlignment = Alignment.Center) {
                if (state.errorMessage != null) {
                    Text(
                        text = state.errorMessage!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        NumericKeypad(
            onNumberClick = viewModel::appendSetupDigit,
            onDeleteClick = viewModel::deleteDigit,
            backspaceContainerColor = MaterialTheme.colorScheme.background,
            backspaceContentColor = MaterialTheme.colorScheme.onBackground
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PrimaryActionButton(
                text = "Save PIN",
                enabled = state.pinInput.length == state.pinLength,
                onClick = {
                    if (state.pinInput == originalPin) {
                        viewModel.savePin(originalPin) {
                            onSuccess()
                        }
                    } else {
                        viewModel.setMismatchError()
                    }
                }
            )
            TextButton(
                onClick = {
                    viewModel.resetPin()
                    onBack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Change PIN",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onPinSetupBg
                )
            }
        }
    }
}

@Composable
fun AuthenticationScreen(
    viewModel: AuthViewModel,
    targetPackageName: String? = null,
    targetAppName: String = "AppLock",
    showFingerprint: Boolean = true,
    onAuthenticateSuccess: () -> Unit,
    onFingerprintClick: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val colors = AppLockThemeTokens.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Protected App Identity & Prompt
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(top = 16.dp)
        ) {
            if (targetPackageName != null) {
                AppIconImage(
                    packageName = targetPackageName,
                    appName = targetAppName,
                    size = 64.dp,
                    cornerRadius = 20.dp
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .shadow(2.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_foreground_img),
                        contentDescription = "AppLock",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(54.dp)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = targetAppName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
                Text(
                    text = if (state.isLockedOut) "Locked out" else "App locked",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Authenticate to continue.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textSecondary
                )
            }

            PinIndicator(
                length = state.pinLength,
                filledCount = state.pinInput.length,
                unfilledBorderColor = colors.outline,
                modifier = Modifier.padding(top = 8.dp)
            )

            Box(
                modifier = Modifier.heightIn(min = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                if (state.errorMessage != null) {
                    Text(
                        text = state.errorMessage!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Fast Numeric Keypad + Electric Purple Fingerprint Trigger
        NumericKeypad(
            onNumberClick = { digit ->
                viewModel.appendDigit(digit, onSuccess = onAuthenticateSuccess)
            },
            onDeleteClick = viewModel::deleteDigit,
            showFingerprint = showFingerprint,
            onFingerprintClick = onFingerprintClick,
            backspaceContainerColor = MaterialTheme.colorScheme.secondary,
            backspaceContentColor = MaterialTheme.colorScheme.onSecondary,
            modifier = Modifier.padding(bottom = 16.dp)
        )
    }
}
