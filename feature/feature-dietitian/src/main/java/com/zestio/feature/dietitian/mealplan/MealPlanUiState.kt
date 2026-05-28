package com.zestio.feature.dietitian.mealplan

import com.zestio.feature.dietitian.domain.MealPlan

data class MealPlanUiState(
    val isLoading: Boolean = true,
    val plans: List<MealPlan> = emptyList(),
    val selectedPlanId: String? = null,
    val selectedDayIndex: Int = 0
) {
    val selectedPlan get() = plans.find { it.id == selectedPlanId }
}
