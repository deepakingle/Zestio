package com.zestio.feature.trainee.meal

import androidx.lifecycle.ViewModel
import com.zestio.feature.trainee.data.TraineeMockData
import com.zestio.feature.trainee.domain.Meal
import com.zestio.feature.trainee.domain.MealType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class MealViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(MealUiState())
    val uiState: StateFlow<MealUiState> = _uiState.asStateFlow()

    init {
        _uiState.value = MealUiState(
            isLoading = false,
            nutrition = TraineeMockData.todayNutrition
        )
    }

    fun addWater(ml: Int = 250) {
        val current = _uiState.value.nutrition ?: return
        _uiState.update {
            it.copy(
                nutrition = current.copy(
                    waterMl = minOf(current.waterMl + ml, current.targetWaterMl)
                )
            )
        }
    }

    fun addMeal(
        mealType: MealType,
        name: String,
        calories: Int,
        protein: Float,
        carbs: Float,
        fat: Float
    ) {
        val currentNutrition = _uiState.value.nutrition ?: return
        val timeStr = try {
            LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        } catch (_: Exception) { "Now" }
        val newMeal = Meal(
            id = UUID.randomUUID().toString(),
            type = mealType,
            name = name,
            calories = calories,
            protein = protein,
            carbs = carbs,
            fat = fat,
            timeLogged = timeStr
        )
        val updatedMeals = currentNutrition.meals + newMeal
        val updatedNutrition = currentNutrition.copy(
            meals = updatedMeals,
            consumedCalories = currentNutrition.consumedCalories + calories,
            consumedProtein = currentNutrition.consumedProtein + protein,
            consumedCarbs = currentNutrition.consumedCarbs + carbs,
            consumedFat = currentNutrition.consumedFat + fat
        )
        _uiState.update { it.copy(nutrition = updatedNutrition) }
    }
}
