package com.zestio.feature.owner.dashboard

import com.zestio.core.data.repository.GymBranding
import com.zestio.feature.owner.domain.OwnerDashboardData

data class DashboardUiState(
    val isLoading: Boolean = true,
    val data: OwnerDashboardData? = null,
    val error: String? = null,
    val gymBranding: GymBranding = GymBranding()
)
