package com.zestio.feature.auth.login

import com.zestio.core.domain.model.UserRole

sealed class LoginUiState {
    object Idle : LoginUiState()
    object Loading : LoginUiState()
    data class Success(val role: UserRole) : LoginUiState()
    data class Error(val message: String) : LoginUiState()
}
