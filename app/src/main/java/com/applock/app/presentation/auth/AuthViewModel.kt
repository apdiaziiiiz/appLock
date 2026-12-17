package com.applock.app.presentation.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.applock.app.data.local.AppDatabase
import com.applock.app.data.repository.SecurityRepository
import kotlinx.coroutines.flow.*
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

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    fun appendDigit(digit: String, onSuccess: () -> Unit = {}) {
        _state.update { currentState ->
            if (!currentState.isLockedOut && currentState.pinInput.length < currentState.pinLength) {
                val newPin = currentState.pinInput + digit
                if (newPin.length == currentState.pinLength) {
                    verifyEnteredPin(newPin, onSuccess)
                }
                currentState.copy(pinInput = newPin, errorMessage = null)
            } else {
                currentState
            }
        }
    }

    private fun verifyEnteredPin(enteredPin: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            securityRepository.securitySettings.collect { settings ->
                if (settings != null) {
                    val isValid = securityRepository.verifyPin(enteredPin, settings)
                    if (isValid) {
                        _state.update { it.copy(isAuthenticated = true, incorrectAttempts = 0) }
                        onSuccess()
                    } else {
                        handleIncorrectPin()
                    }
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

    fun savePin(pin: String) {
        viewModelScope.launch {
            securityRepository.savePin(pin, true, 0L)
        }
    }

    fun handleIncorrectPin() {
        _state.update { currentState ->
            val attempts = currentState.incorrectAttempts + 1
            if (attempts >= 5) {
                currentState.copy(
                    incorrectAttempts = attempts,
                    isLockedOut = true,
                    errorMessage = "Too many incorrect attempts. Locked out.",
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

    fun resetPin() {
        _state.update { AuthState(pinLength = it.pinLength) }
    }
}
