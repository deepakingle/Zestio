package com.zestio.feature.dietitian.library

import com.zestio.feature.dietitian.domain.FoodCategory
import com.zestio.feature.dietitian.domain.FoodItem

data class LibraryUiState(
    val isLoading: Boolean = true,
    val items: List<FoodItem> = emptyList(),
    val filtered: List<FoodItem> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: FoodCategory? = null
)
