package com.zestio.feature.dietitian.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zestio.feature.dietitian.data.DietitianMockData
import com.zestio.feature.dietitian.domain.FoodCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    init {
        loadLibrary()
    }

    private fun loadLibrary() {
        viewModelScope.launch {
            delay(400)
            val items = DietitianMockData.foodLibrary
            _uiState.update { it.copy(isLoading = false, items = items, filtered = items) }
        }
    }

    fun onSearch(query: String) {
        _uiState.update { state ->
            val filtered = applyFilters(state.items, query, state.selectedCategory)
            state.copy(searchQuery = query, filtered = filtered)
        }
    }

    fun onCategorySelected(category: FoodCategory?) {
        _uiState.update { state ->
            val filtered = applyFilters(state.items, state.searchQuery, category)
            state.copy(selectedCategory = category, filtered = filtered)
        }
    }

    private fun applyFilters(
        items: List<com.zestio.feature.dietitian.domain.FoodItem>,
        query: String,
        category: FoodCategory?
    ) = items.filter { item ->
        val matchesSearch = query.isBlank() || item.name.contains(query, ignoreCase = true) ||
                item.tags.any { it.contains(query, ignoreCase = true) }
        val matchesCategory = category == null || item.category == category
        matchesSearch && matchesCategory
    }
}
