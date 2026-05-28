package com.zestio.feature.dietitian.domain

data class MealPlan(
    val id: String,
    val name: String,
    val goal: String,
    val totalCalories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val assignedCount: Int,
    val days: List<MealPlanDay>
)

data class MealPlanDay(
    val dayLabel: String,
    val meals: List<PlannedMeal>
)

data class PlannedMeal(
    val mealType: String,      // "Breakfast", "Lunch", "Dinner", "Snack"
    val time: String,
    val items: List<MealItem>
)

data class MealItem(
    val name: String,
    val quantity: String,
    val calories: Int,
    val proteinG: Float
)
