package com.zestio.feature.dietitian.domain

data class FoodItem(
    val id: String,
    val name: String,
    val category: FoodCategory,
    val caloriesPer100g: Int,
    val proteinPer100g: Float,
    val carbsPer100g: Float,
    val fatPer100g: Float,
    val fiberPer100g: Float,
    val servingSize: String,
    val tags: List<String>
)

enum class FoodCategory(val display: String, val emoji: String) {
    PROTEIN("Protein", "🥩"),
    CARBS("Carbohydrates", "🍚"),
    FAT("Healthy Fats", "🥑"),
    VEGETABLE("Vegetables", "🥦"),
    FRUIT("Fruits", "🍎"),
    DAIRY("Dairy", "🥛"),
    SUPPLEMENT("Supplements", "💊"),
    BEVERAGE("Beverages", "☕")
}
