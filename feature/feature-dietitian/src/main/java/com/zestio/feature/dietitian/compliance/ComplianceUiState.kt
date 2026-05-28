package com.zestio.feature.dietitian.compliance

import com.zestio.feature.dietitian.domain.ClientCompliance

data class ComplianceUiState(
    val isLoading: Boolean = true,
    val records: List<ClientCompliance> = emptyList()
)
