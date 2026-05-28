package com.zestio.feature.trainer.payroll

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zestio.feature.trainer.data.TrainerMockData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PayrollViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(PayrollUiState())
    val uiState: StateFlow<PayrollUiState> = _uiState.asStateFlow()

    init {
        loadPayroll()
    }

    private fun loadPayroll() {
        viewModelScope.launch {
            delay(500)
            _uiState.update {
                it.copy(isLoading = false, summary = TrainerMockData.payrollSummary)
            }
        }
    }
}
