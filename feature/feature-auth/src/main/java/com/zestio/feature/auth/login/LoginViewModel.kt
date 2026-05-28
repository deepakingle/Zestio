package com.zestio.feature.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zestio.core.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (_uiState.value is LoginUiState.Loading) return

        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading

            val trimmedEmail = email.trim()
            val trimmedPassword = password.trim()

            // Basic validation
            if (trimmedEmail.isBlank()) {
                _uiState.value = LoginUiState.Error("Please enter your email address")
                return@launch
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
                _uiState.value = LoginUiState.Error("Please enter a valid email address")
                return@launch
            }

            if (trimmedPassword.isBlank()) {
                _uiState.value = LoginUiState.Error("Please enter your password")
                return@launch
            }

            if (trimmedPassword.length < 6) {
                _uiState.value = LoginUiState.Error("Password must be at least 6 characters")
                return@launch
            }

            authRepository.login(trimmedEmail, trimmedPassword)
                .onSuccess { user ->
                    _uiState.value = LoginUiState.Success(user.role)
                }
                .onFailure { throwable ->
                    _uiState.value = LoginUiState.Error(
                        throwable.message ?: "Login failed. Please try again."
                    )
                }
        }
    }

    fun clearError() {
        if (_uiState.value is LoginUiState.Error) {
            _uiState.value = LoginUiState.Idle
        }
    }
}
