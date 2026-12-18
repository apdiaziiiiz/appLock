package com.applock.app.presentation.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.applock.app.R
import com.applock.app.presentation.common.AppIconImage
import com.applock.app.ui.theme.DarkSurfaceVariant
import com.applock.app.ui.theme.DarkText
import com.applock.app.ui.theme.DarkTextSecondary
import com.applock.app.ui.theme.DeepGreen
import com.applock.app.ui.theme.ElectricPurple
import com.applock.app.ui.theme.ErrorRed
import com.applock.app.ui.theme.ForestGreen
import com.applock.app.ui.theme.LightGreen
import com.applock.app.ui.theme.SandBeige
import com.applock.app.ui.theme.SecondaryText
import com.applock.app.ui.theme.WarmWhite
import com.applock.app.ui.theme.White

@Composable
fun PinSetupScreen(
    viewModel: AuthViewModel,
    isChangingPin: Boolean = false,
    onPinEntered: (String) -> Unit,
    onCancel: (() -> Unit)? = null
) {
    val state by viewModel.state.collectAsState()

    PinSetupSheetLayout(
        stepLabel = "STEP 1 OF 2",
        title = if (isChangingPin) "Create new PIN" else "Create your PIN",
        subtitle = "Choose a secure PIN to protect your applications.",
        pinInput = state.pinInput,
        pinLength = state.pinLength,
        showLengthToggle = true,
        onLengthChange = viewModel::setPinLength,
        errorMessage = null,
        primaryButtonText = "Continue",
        secondaryButtonText = if (onCancel != null) "Cancel" else null,
        onDigitClick = viewModel::appendSetupDigit,
        onClearClick = viewModel::clearPinInput,
        onDeleteClick = viewModel::deleteDigit,
        onPrimaryClick = {
            val pin = state.pinInput
            viewModel.clearPinInput()
            onPinEntered(pin)
        },
        onSecondaryClick = {
            viewModel.resetPin()
            onCancel?.invoke()
        }
    )
}

@Composable
fun PinConfirmationScreen(
    viewModel: AuthViewModel,
    originalPin: String,
    onSuccess: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    PinSetupSheetLayout(
        stepLabel = "STEP 2 OF 2",
        title = "Confirm your PIN",
        subtitle = "Re-enter your ${originalPin.length}-digit PIN to confirm.",
        pinInput = state.pinInput,
        pinLength = originalPin.length,
        showLengthToggle = false,
        onLengthChange = {},
        errorMessage = state.errorMessage,
        primaryButtonText = "Save PIN",
        secondaryButtonText = "Back",
        onDigitClick = viewModel::appendSetupDigit,
        onClearClick = viewModel::clearPinInput,
        onDeleteClick = viewModel::deleteDigit,
        onPrimaryClick = {
            if (state.pinInput == originalPin) {
                viewModel.savePin(originalPin) {
                    onSuccess()
                }
            } else {
                viewModel.setMismatchError()
            }
        },
        onSecondaryClick = {
            viewModel.clearPinInput()
            onBack()
        }
    )
}

@Composable
private fun PinSetupSheetLayout(
    stepLabel: String,
    title: String,
    subtitle: String,
    pinInput: String,
    pinLength: Int,
    showLengthToggle: Boolean,
    onLengthChange: (Int) -> Unit,
    errorMessage: String?,
    primaryButtonText: String,
    secondaryButtonText: String?,
    onDigitClick: (String) -> Unit,
    onClearClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ForestGreen)
            .statusBarsPadding()
    ) {
        // Top Forest Green Zone: Step, Length Selector, Title & Tactile PIN Slots
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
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
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(DeepGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_foreground_img),
                            contentDescription = "AppLock",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Text(
                        text = stepLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = LightGreen
                    )
                }

                if (showLengthToggle) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(DeepGreen)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        PinLengthChip(
                            label = "4-Digit",
                            selected = pinLength == 4,
                            onClick = { onLengthChange(4) }
                        )
                        PinLengthChip(
                            label = "6-Digit",
                            selected = pinLength == 6,
                            onClick = { onLengthChange(6) }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = White
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = LightGreen
                )
            }

            // Tactile Rounded-Square PIN Slots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(if (pinLength == 6) 8.dp else 12.dp)
            ) {
                repeat(pinLength) { index ->
                    val isFilled = index < pinInput.length
                    val isActive = index == pinInput.length
                    val slotShape = RoundedCornerShape(14.dp)

                    val slotBg = when {
                        isFilled -> White
                        isActive -> DeepGreen
                        else -> DeepGreen.copy(alpha = 0.70f)
                    }

                    val slotModifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .clip(slotShape)
                        .background(slotBg)
                        .then(
                            when {
                                isActive -> Modifier.border(2.dp, ElectricPurple, slotShape)
                                !isFilled -> Modifier.border(1.dp, DarkSurfaceVariant, slotShape)
                                else -> Modifier
                            }
                        )

                    Box(
                        modifier = slotModifier,
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            isFilled -> Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(ForestGreen)
                            )
                            isActive -> Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(ElectricPurple)
                            )
                        }
                    }
                }
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFFFB4AB)
                )
            }
        }

        // Bottom Warm White Sheet: Rectangular Sand-Beige Keypad + Continue
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = WarmWhite,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Sand-beige keypad container
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(SandBeige)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val rows = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9")
                    )
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { digit ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(56.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onDigitClick(digit) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = digit,
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = DarkText
                                    )
                                }
                            }
                        }
                    }

                    // Bottom row: Clear | 0 | Backspace
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onClearClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Clear",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = DarkText
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onDigitClick("0") },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "0",
                                style = MaterialTheme.typography.headlineLarge,
                                color = DarkText
                            )
                        }

                        Surface(
                            onClick = onDeleteClick,
                            shape = RoundedCornerShape(14.dp),
                            color = White,
                            shadowElevation = 1.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Backspace,
                                    contentDescription = "Delete digit",
                                    tint = ForestGreen,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = onPrimaryClick,
                        enabled = pinInput.length == pinLength,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ForestGreen,
                            contentColor = White,
                            disabledContainerColor = ForestGreen.copy(alpha = 0.45f),
                            disabledContentColor = White.copy(alpha = 0.8f)
                        )
                    ) {
                        Text(
                            text = primaryButtonText,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    if (secondaryButtonText != null) {
                        TextButton(
                            onClick = onSecondaryClick,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = secondaryButtonText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SecondaryText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PinLengthChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) White else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) DarkText else LightGreen
        )
    }
}

@Composable
fun AuthenticationScreen(
    viewModel: AuthViewModel,
    targetPackageName: String? = null,
    targetAppName: String = "AppLock",
    showFingerprint: Boolean = true,
    onAuthenticateSuccess: () -> Unit,
    onFingerprintClick: () -> Unit,
    onCancelClick: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepGreen)
            .statusBarsPadding()
    ) {
        // Top Privacy Shield & Biometric Hero Zone
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Locked App Pill
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(ForestGreen)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (targetPackageName != null) {
                    AppIconImage(
                        packageName = targetPackageName,
                        appName = targetAppName,
                        size = 20.dp,
                        cornerRadius = 6.dp
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_foreground_img),
                        contentDescription = "AppLock",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(20.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                }
                Text(
                    text = "$targetAppName is locked",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmWhite
                )
            }

            // Biometric-First Electric Purple Focal Trigger
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(DarkSurfaceVariant)
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        onClick = { if (showFingerprint) onFingerprintClick() },
                        shape = CircleShape,
                        color = if (showFingerprint) ElectricPurple else ForestGreen,
                        shadowElevation = 6.dp,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (showFingerprint) Icons.Default.Fingerprint else Icons.Default.Lock,
                                contentDescription = if (showFingerprint) "Unlock with fingerprint" else "App locked",
                                tint = White,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (state.isLockedOut) "Locked out" else "App locked",
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmWhite
                    )
                    Text(
                        text = if (showFingerprint) "Touch fingerprint sensor or enter PIN" else "Enter your PIN to continue",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DarkTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Segmented PIN Pill Indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(state.pinLength) { index ->
                    val isFilled = index < state.pinInput.length
                    Box(
                        modifier = Modifier
                            .width(if (state.pinLength == 6) 24.dp else 32.dp)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(if (isFilled) ElectricPurple else DarkSurfaceVariant)
                    )
                }
            }
        }

        // Bottom Sleek PIN Entry Sheet
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = WarmWhite,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Subtle Error / Status Slot
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (state.errorMessage != null) {
                        Text(
                            text = state.errorMessage!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ErrorRed,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Clean Typographic 3x4 Keypad
                Column(
                    modifier = Modifier
                        .widthIn(max = 320.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val rows = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9")
                    )
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            row.forEach { digit ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(58.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            viewModel.appendDigit(digit, onSuccess = onAuthenticateSuccess)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = digit,
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = DarkText
                                    )
                                }
                            }
                        }
                    }

                    // Bottom row: Cancel | 0 | Backspace
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(58.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onCancelClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Cancel",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SecondaryText
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(58.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    viewModel.appendDigit("0", onSuccess = onAuthenticateSuccess)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "0",
                                style = MaterialTheme.typography.headlineLarge,
                                color = DarkText
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(58.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = viewModel::deleteDigit),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                contentDescription = "Delete digit",
                                tint = DarkText,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}
