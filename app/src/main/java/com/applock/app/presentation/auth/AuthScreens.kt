package com.applock.app.presentation.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.applock.app.presentation.common.*

@Composable
fun PinSetupScreen(
    viewModel: AuthViewModel,
    onPinComplete: (String) -> Unit
) {
    val state by viewModel.state.collectAsState()

    if (state.pinInput.length == state.pinLength) {
        onPinComplete(state.pinInput)
    }

    Scaffold(
        topBar = { AppLockTopBar(title = "Set PIN Code") }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(24.dp))
                Text(text = "Enter a ${state.pinLength}-digit security PIN", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(32.dp))
                PinIndicator(length = state.pinLength, filledCount = state.pinInput.length)
            }

            NumericKeypad(
                onNumberClick = viewModel::appendDigit,
                onDeleteClick = viewModel::deleteDigit
            )
        }
    }
}

@Composable
fun PinConfirmationScreen(
    viewModel: AuthViewModel,
    originalPin: String,
    onSuccess: () -> Unit,
    onError: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    if (state.pinInput.length == state.pinLength) {
        if (state.pinInput == originalPin) {
            viewModel.savePin(originalPin)
            onSuccess()
        } else {
            viewModel.handleIncorrectPin()
            onError()
        }
    }

    Scaffold(
        topBar = { AppLockTopBar(title = "Confirm PIN Code") }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(24.dp))
                Text(text = "Re-enter your ${state.pinLength}-digit PIN", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(32.dp))
                PinIndicator(length = state.pinLength, filledCount = state.pinInput.length)
                if (state.errorMessage != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = state.errorMessage!!, color = MaterialTheme.colorScheme.error)
                }
            }

            NumericKeypad(
                onNumberClick = viewModel::appendDigit,
                onDeleteClick = viewModel::deleteDigit
            )
        }
    }
}

@Composable
fun AuthenticationScreen(
    viewModel: AuthViewModel,
    onAuthenticateSuccess: () -> Unit,
    onFingerprintClick: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = { AppLockTopBar(title = "Unlock Application") }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(24.dp))
                Text(text = if (state.isLockedOut) "Locked Out" else "App is Locked", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = state.errorMessage ?: "Enter PIN or use fingerprint",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (state.isLockedOut) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.height(32.dp))
                PinIndicator(length = state.pinLength, filledCount = state.pinInput.length)
                Spacer(modifier = Modifier.height(24.dp))
                if (!state.isLockedOut) {
                    FingerprintButton(onClick = onFingerprintClick)
                }
            }

            if (!state.isLockedOut) {
                NumericKeypad(
                    onNumberClick = viewModel::appendDigit,
                    onDeleteClick = viewModel::deleteDigit
                )
            }
        }
    }
}
