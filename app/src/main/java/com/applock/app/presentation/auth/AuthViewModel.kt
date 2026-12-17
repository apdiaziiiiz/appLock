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
    val errorMessage: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val securityRepository = SecurityRepository(
        AppDatabase.getDatabase(application).securityDao()
    )

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    fun setPinLength(length: Int) {
        _state.update { it.copy(pinLength = length, pinInput = "") }
    }

    fun appendDigit(digit: String) {
        _state.update { currentState ->
            if (!currentState.isLockedOut && currentState.pinInput.length < currentState.pinLength) {
                currentState.copy(pinInput = currentState.pinInput + digit, errorMessage = null)
            } else {
                currentState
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
