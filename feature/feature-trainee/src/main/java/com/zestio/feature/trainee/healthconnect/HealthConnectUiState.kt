package com.zestio.feature.trainee.healthconnect

import com.zestio.core.health.model.DailyHealthSnapshot
import com.zestio.core.health.model.HealthConnectAvailability

data class HealthConnectUiState(
    val availability: HealthConnectAvailability = HealthConnectAvailability.NOT_SUPPORTED,
    val hasPermissions: Boolean = false,
    val isLoading: Boolean = true,
    val snapshot: DailyHealthSnapshot = DailyHealthSnapshot(),
    val missingPermissions: Set<String> = emptySet(),
    val error: String? = null
)
