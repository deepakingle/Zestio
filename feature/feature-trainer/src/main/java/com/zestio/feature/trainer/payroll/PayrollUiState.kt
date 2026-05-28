package com.zestio.feature.trainer.payroll

import com.zestio.feature.trainer.domain.PayrollSummary

data class PayrollUiState(
    val isLoading: Boolean = true,
    val summary: PayrollSummary? = null
)
