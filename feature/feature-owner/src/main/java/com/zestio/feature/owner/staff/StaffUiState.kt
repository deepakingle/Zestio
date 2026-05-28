package com.zestio.feature.owner.staff

import com.zestio.feature.owner.domain.StaffMember

data class StaffUiState(
    val isLoading: Boolean = true,
    val staff: List<StaffMember> = emptyList(),
    val error: String? = null
)
