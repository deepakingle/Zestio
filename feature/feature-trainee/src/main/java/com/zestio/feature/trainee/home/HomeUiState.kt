package com.zestio.feature.trainee.home

import com.zestio.feature.trainee.domain.DailyNutrition
import com.zestio.feature.trainee.domain.WorkoutSummary

data class HomeUiState(
    val isLoading: Boolean = true,
    val gymName: String = "IronPeak Fitness",
    val userName: String = "",
    val currentStreak: Int = 0,
    val todayWorkout: WorkoutSummary? = null,
    val todayNutrition: DailyNutrition? = null,
    // Steps — sourced from Health Connect when available, mock otherwise
    val stepsToday: Int = 0,
    val stepsGoal: Int = 10_000,
    // Health Connect extras (may be null if HC unavailable / no permissions)
    val healthConnectAvailable: Boolean = false,
    val caloriesBurnedHc: Int? = null,
    val heartRateBpm: Int? = null,
    val error: String? = null
)
