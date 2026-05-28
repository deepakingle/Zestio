package com.zestio.feature.owner.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zestio.core.data.repository.GymBrandingRepository
import com.zestio.core.domain.repository.AuthRepository
import com.zestio.feature.owner.data.OwnerMockData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class DashboardEvent {
    object LoggedOut : DashboardEvent()
    object NavigateToBranding : DashboardEvent()
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val gymBrandingRepo: GymBrandingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val _events = Channel<DashboardEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        // Keep branding in sync whenever the owner saves changes
        viewModelScope.launch {
            gymBrandingRepo.branding.collect { branding ->
                _uiState.update { it.copy(gymBranding = branding) }
            }
        }
        viewModelScope.launch {
            delay(500)
            _uiState.update { it.copy(isLoading = false, data = OwnerMockData.dashboard) }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _events.send(DashboardEvent.LoggedOut)
        }
    }

    fun navigateToBranding() {
        viewModelScope.launch {
            _events.send(DashboardEvent.NavigateToBranding)
        }
    }
}
