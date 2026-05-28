package com.zestio.feature.dietitian.clients

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zestio.core.data.repository.GymBrandingRepository
import com.zestio.core.domain.repository.AuthRepository
import com.zestio.feature.dietitian.data.DietitianMockData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class DietClientsEvent {
    object LoggedOut : DietClientsEvent()
}

@HiltViewModel
class DietClientsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val gymBrandingRepo: GymBrandingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DietClientsUiState())
    val uiState: StateFlow<DietClientsUiState> = _uiState.asStateFlow()

    private val _events = Channel<DietClientsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadClients()
    }

    private fun loadClients() {
        val clients = DietitianMockData.clients
        val branding = gymBrandingRepo.getBranding()
        _uiState.update {
            it.copy(
                isLoading = false,
                gymName = branding.gymName,
                clients = clients,
                filtered = clients
            )
        }
    }

    fun onSearch(query: String) {
        _uiState.update { state ->
            val filtered = if (query.isBlank()) state.clients
            else state.clients.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.goal.contains(query, ignoreCase = true)
            }
            state.copy(searchQuery = query, filtered = filtered)
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _events.send(DietClientsEvent.LoggedOut)
        }
    }
}
