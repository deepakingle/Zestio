package com.zestio.feature.trainee.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zestio.core.data.repository.GymBrandingRepository
import com.zestio.core.domain.repository.AuthRepository
import com.zestio.core.health.model.HealthConnectAvailability
import com.zestio.core.health.repository.HealthRepository
import com.zestio.feature.trainee.data.TraineeMockData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class HomeEvent {
    object LoggedOut : HomeEvent()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val healthRepo: HealthRepository,
    private val authRepository: AuthRepository,
    private val gymBrandingRepo: GymBrandingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _events = Channel<HomeEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadHomeData()
    }

    fun refresh() = loadHomeData()

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _events.send(HomeEvent.LoggedOut)
        }
    }

    private fun loadHomeData() {
        viewModelScope.launch {
            val healthDeferred = async {
                try {
                    if (healthRepo.availability == HealthConnectAvailability.AVAILABLE
                        && healthRepo.hasAllPermissions()
                    ) {
                        healthRepo.getTodaySnapshot()
                    } else null
                } catch (_: Exception) { null }
            }

            val healthSnapshot = healthDeferred.await()
            val branding = gymBrandingRepo.getBranding()

            _uiState.value = HomeUiState(
                isLoading = false,
                gymName = branding.gymName,
                userName = "Rahul",
                currentStreak = TraineeMockData.progressData.currentStreak,
                todayWorkout = TraineeMockData.todayWorkout,
                todayNutrition = TraineeMockData.todayNutrition,
                stepsToday = healthSnapshot?.stepsToday?.toInt() ?: 0,
                stepsGoal = healthSnapshot?.stepsGoal?.toInt() ?: 10_000,
                healthConnectAvailable = healthRepo.availability == HealthConnectAvailability.AVAILABLE,
                caloriesBurnedHc = healthSnapshot?.caloriesBurned?.toInt(),
                heartRateBpm = healthSnapshot?.heartRateAvgBpm
            )
        }
    }
}
