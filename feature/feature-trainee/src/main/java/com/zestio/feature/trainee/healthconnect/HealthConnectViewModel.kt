package com.zestio.feature.trainee.healthconnect

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zestio.core.health.model.HealthConnectAvailability
import com.zestio.core.health.repository.HealthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HealthConnectViewModel @Inject constructor(
    private val healthRepo: HealthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HealthConnectUiState())
    val uiState: StateFlow<HealthConnectUiState> = _uiState.asStateFlow()

    init {
        checkStatus()
    }

    /** Call after the permission launcher returns to re-evaluate status. */
    fun checkStatus() {
        viewModelScope.launch {
            val avail = healthRepo.availability
            if (avail != HealthConnectAvailability.AVAILABLE) {
                _uiState.value = HealthConnectUiState(
                    availability = avail,
                    isLoading = false
                )
                return@launch
            }

            val hasPerms = healthRepo.hasAllPermissions()
            val missing = if (!hasPerms) healthRepo.getMissingPermissions() else emptySet()

            val snapshot = if (hasPerms) {
                try { healthRepo.getTodaySnapshot() }
                catch (e: Exception) { com.zestio.core.health.model.DailyHealthSnapshot() }
            } else {
                com.zestio.core.health.model.DailyHealthSnapshot()
            }

            _uiState.value = HealthConnectUiState(
                availability = avail,
                hasPermissions = hasPerms,
                isLoading = false,
                snapshot = snapshot,
                missingPermissions = missing
            )
        }
    }

    /** Triggered after user logs a new weight from the UI. */
    fun recordWeight(weightKg: Double) {
        viewModelScope.launch {
            try {
                healthRepo.recordWeight(weightKg)
                checkStatus() // refresh snapshot
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
}
