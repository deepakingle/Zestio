package com.zestio.feature.auth.roleselect

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zestio.core.domain.model.UserRole
import com.zestio.core.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoleSelectViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<RoleSelectUiState>(RoleSelectUiState.Idle)
    val uiState: StateFlow<RoleSelectUiState> = _uiState.asStateFlow()

    private val _selectedRole = MutableStateFlow<UserRole?>(null)
    val selectedRole: StateFlow<UserRole?> = _selectedRole.asStateFlow()

    fun selectRole(role: UserRole) {
        _selectedRole.update { role }
        if (_uiState.value is RoleSelectUiState.Error) {
            _uiState.value = RoleSelectUiState.Idle
        }
    }

    fun confirmRoleSelection() {
        val role = _selectedRole.value ?: run {
            _uiState.value = RoleSelectUiState.Error("Please select a role to continue")
            return
        }

        viewModelScope.launch {
            _uiState.value = RoleSelectUiState.Loading
            // In a real implementation, this would call an API to save the role.
            // For now, emit success directly.
            _uiState.value = RoleSelectUiState.Success(role)
        }
    }

    fun clearError() {
        if (_uiState.value is RoleSelectUiState.Error) {
            _uiState.value = RoleSelectUiState.Idle
        }
    }
}
