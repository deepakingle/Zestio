package com.zestio.feature.trainee.domain

data class DailyNutrition(
    val date: String,
    val targetCalories: Int,
    val consumedCalories: Int,
    val targetProtein: Float,
    val consumedProtein: Float,
    val targetCarbs: Float,
    val consumedCarbs: Float,
    val targetFat: Float,
    val consumedFat: Float,
    val waterMl: Int,
    val targetWaterMl: Int,
    val meals: List<Meal>
)

data class Meal(
    val id: String,
    val type: MealType,
    val name: String,
    val calories: Int,
    val protein: Float,
    val carbs: Float,
    val fat: Float,
    val timeLogged: String
)

enum class MealType { BREAKFAST, LUNCH, DINNER, SNACK }
