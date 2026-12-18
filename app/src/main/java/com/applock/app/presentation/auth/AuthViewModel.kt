package com.applock.app.presentation.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.applock.app.data.local.AppDatabase
import com.applock.app.data.local.PreferencesManager
import com.applock.app.data.repository.SecurityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthState(
    val pinInput: String = "",
    val pinLength: Int = 4,
    val incorrectAttempts: Int = 0,
    val isLockedOut: Boolean = false,
    val errorMessage: String? = null,
    val isAuthenticated: Boolean = false
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val securityRepository = SecurityRepository(
        AppDatabase.getDatabase(application).securityDao()
    )
    private val preferencesManager = PreferencesManager(application)

    val hasPinSet: Flow<Boolean> = securityRepository.securitySettings.map { it != null }
    val isBiometricEnabled: Flow<Boolean> = securityRepository.securitySettings.map { it?.isBiometricEnabled ?: false }

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val savedLength = preferencesManager.pinLength.first()
            _state.update { it.copy(pinLength = savedLength) }
        }
    }

    fun setPinLength(length: Int) {
        if (length != 4 && length != 6) return
        _state.update { it.copy(pinLength = length, pinInput = "", errorMessage = null) }
    }

    fun appendDigit(digit: String, onSuccess: () -> Unit = {}) {
        val current = _state.value
        if (current.isLockedOut || current.pinInput.length >= current.pinLength) return

        val newPin = current.pinInput + digit
        _state.update { it.copy(pinInput = newPin, errorMessage = null) }

        if (newPin.length == current.pinLength) {
            verifyEnteredPin(newPin, onSuccess)
        }
    }

    fun appendSetupDigit(digit: String) {
        val current = _state.value
        if (current.pinInput.length >= current.pinLength) return
        _state.update { it.copy(pinInput = current.pinInput + digit, errorMessage = null) }
    }

    fun clearPinInput() {
        _state.update { it.copy(pinInput = "", errorMessage = null) }
    }

    private fun verifyEnteredPin(enteredPin: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val settings = securityRepository.securitySettings.firstOrNull()
            if (settings != null) {
                val isValid = securityRepository.verifyPin(enteredPin, settings)
                if (isValid) {
                    _state.update {
                        it.copy(
                            isAuthenticated = true,
                            incorrectAttempts = 0,
                            errorMessage = null,
                            pinInput = ""
                        )
                    }
                    onSuccess()
                } else {
                    handleIncorrectPin()
                }
            }
        }
    }

    fun deleteDigit() {
        _state.update { currentState ->
            if (currentState.pinInput.isNotEmpty()) {
                currentState.copy(pinInput = currentState.pinInput.dropLast(1), errorMessage = null)
            } else {
                currentState
            }
        }
    }

    fun savePin(pin: String, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            val current = securityRepository.securitySettings.firstOrNull()
            preferencesManager.setPinLength(pin.length)
            securityRepository.savePin(pin, current?.isBiometricEnabled ?: true, current?.lockTimeout ?: 0L)
            _state.update { AuthState(pinLength = pin.length) }
            onSaved()
        }
    }

    fun setMismatchError() {
        _state.update {
            it.copy(
                pinInput = "",
                errorMessage = "PINs do not match. Please try again."
            )
        }
    }

    fun handleIncorrectPin() {
        _state.update { currentState ->
            val attempts = currentState.incorrectAttempts + 1
            if (attempts >= 5) {
                currentState.copy(
                    incorrectAttempts = attempts,
                    isLockedOut = true,
                    errorMessage = "Too many incorrect attempts. Try biometric unlock.",
                    pinInput = ""
                )
            } else {
                currentState.copy(
                    incorrectAttempts = attempts,
                    errorMessage = "Incorrect PIN. ${5 - attempts} attempts remaining.",
                    pinInput = ""
                )
            }
        }
    }

    fun markAuthenticated() {
        _state.update {
            it.copy(
                isAuthenticated = true,
                incorrectAttempts = 0,
                isLockedOut = false,
                errorMessage = null,
                pinInput = ""
            )
        }
    }

    fun resetPin() {
        viewModelScope.launch {
            val savedLength = preferencesManager.pinLength.first()
            _state.update { AuthState(pinLength = savedLength) }
        }
    }
}
