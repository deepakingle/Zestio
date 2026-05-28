package com.zestio.feature.dietitian.mealplan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zestio.feature.dietitian.data.DietitianMockData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MealPlanViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(MealPlanUiState())
    val uiState: StateFlow<MealPlanUiState> = _uiState.asStateFlow()

    init {
        loadPlans()
    }

    private fun loadPlans() {
        viewModelScope.launch {
            delay(500)
            _uiState.update {
                it.copy(isLoading = false, plans = DietitianMockData.mealPlans)
            }
        }
    }

    fun selectPlan(id: String?) {
        _uiState.update { it.copy(selectedPlanId = id, selectedDayIndex = 0) }
    }

    fun selectDay(index: Int) {
        _uiState.update { it.copy(selectedDayIndex = index) }
    }
}
