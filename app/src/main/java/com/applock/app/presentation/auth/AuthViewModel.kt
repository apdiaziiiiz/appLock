package com.applock.app.presentation.auth

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AuthState(
    val pinInput: String = "",
    val pinLength: Int = 4,
    val isConfirmed: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel : ViewModel() {
    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    fun appendDigit(digit: String) {
        _state.update { currentState ->
            if (currentState.pinInput.length < 4) {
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

    fun resetPin() {
        _state.update { AuthState() }
    }
}
