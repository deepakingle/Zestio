package com.zestio.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zestio.core.domain.model.UserRole
import com.zestio.core.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class SplashState {
    object Loading : SplashState()
    data class Authenticated(val role: UserRole) : SplashState()
    data class Unauthenticated(val showOnboarding: Boolean) : SplashState()
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow<SplashState>(SplashState.Loading)
    val state: StateFlow<SplashState> = _state.asStateFlow()

    init {
        checkAuthState()
    }

    private fun checkAuthState() {
        viewModelScope.launch {
            try {
                val isLoggedIn = authRepository.isLoggedIn().first()
                if (isLoggedIn) {
                    val role = authRepository.getRole()
                    if (role != null) {
                        _state.value = SplashState.Authenticated(role)
                    } else {
                        _state.value = SplashState.Unauthenticated(showOnboarding = false)
                    }
                } else {
                    // Check if this is first launch (show onboarding)
                    // For now, always show onboarding on first unauthenticated launch
                    _state.value = SplashState.Unauthenticated(showOnboarding = false)
                }
            } catch (e: Exception) {
                _state.value = SplashState.Unauthenticated(showOnboarding = false)
            }
        }
    }
}
