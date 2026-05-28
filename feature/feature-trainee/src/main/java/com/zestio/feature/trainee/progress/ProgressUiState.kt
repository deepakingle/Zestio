package com.zestio.feature.trainee.progress

import com.zestio.feature.trainee.domain.ProgressData

data class ProgressUiState(
    val isLoading: Boolean = true,
    val data: ProgressData? = null,
    val error: String? = null
)
