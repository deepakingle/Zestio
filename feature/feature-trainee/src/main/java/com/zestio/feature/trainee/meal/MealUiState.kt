package com.zestio.feature.trainee.meal

import com.zestio.feature.trainee.domain.DailyNutrition

data class MealUiState(
    val isLoading: Boolean = true,
    val nutrition: DailyNutrition? = null,
    val error: String? = null
)
