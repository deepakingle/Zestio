package com.zestio.feature.auth.roleselect

import com.zestio.core.domain.model.UserRole

sealed class RoleSelectUiState {
    object Idle : RoleSelectUiState()
    object Loading : RoleSelectUiState()
    data class Success(val role: UserRole) : RoleSelectUiState()
    data class Error(val message: String) : RoleSelectUiState()
}
