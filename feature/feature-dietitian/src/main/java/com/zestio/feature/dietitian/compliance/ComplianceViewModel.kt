package com.zestio.feature.dietitian.compliance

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
class ComplianceViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(ComplianceUiState())
    val uiState: StateFlow<ComplianceUiState> = _uiState.asStateFlow()

    init {
        loadCompliance()
    }

    private fun loadCompliance() {
        viewModelScope.launch {
            delay(500)
            _uiState.update {
                it.copy(isLoading = false, records = DietitianMockData.complianceData)
            }
        }
    }
}
