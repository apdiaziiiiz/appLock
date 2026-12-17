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
    val isConfirmed: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val securityRepository = SecurityRepository(
        AppDatabase.getDatabase(application).securityDao()
    )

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

    fun savePin(pin: String) {
        viewModelScope.launch {
            securityRepository.savePin(pin, true, 0L)
        }
    }

    fun resetPin() {
        _state.update { AuthState() }
    }
}
