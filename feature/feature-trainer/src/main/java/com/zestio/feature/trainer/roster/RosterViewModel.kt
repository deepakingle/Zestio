package com.zestio.feature.trainer.roster

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zestio.core.data.repository.GymBrandingRepository
import com.zestio.core.data.repository.InAppNotificationRepository
import com.zestio.core.domain.repository.AuthRepository
import com.zestio.feature.trainer.data.TrainerMockData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class RosterEvent {
    object LoggedOut : RosterEvent()
}

@HiltViewModel
class RosterViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val gymBrandingRepo: GymBrandingRepository,
    private val inAppNotificationRepo: InAppNotificationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RosterUiState())
    val uiState: StateFlow<RosterUiState> = _uiState.asStateFlow()

    private val _events = Channel<RosterEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadClients()
        // Keep notification bell in sync — new notifications appear in real-time
        viewModelScope.launch {
            inAppNotificationRepo.notifications.collect { list ->
                _uiState.update {
                    it.copy(
                        notifications = list,
                        unreadCount = list.count { n -> !n.isRead }
                    )
                }
            }
        }
    }

    private fun loadClients() {
        val clients = TrainerMockData.clients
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
                        it.goal.contains(query, ignoreCase = true) ||
                        it.programName.contains(query, ignoreCase = true)
            }
            state.copy(searchQuery = query, filtered = filtered)
        }
    }

    fun markAllNotificationsRead() {
        inAppNotificationRepo.markAllRead()
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _events.send(RosterEvent.LoggedOut)
        }
    }
}
