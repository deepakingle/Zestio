package com.zestio.feature.dietitian.clients

import com.zestio.feature.dietitian.domain.DietClient

data class DietClientsUiState(
    val isLoading: Boolean = true,
    val gymName: String = "IronPeak Fitness",
    val clients: List<DietClient> = emptyList(),
    val filtered: List<DietClient> = emptyList(),
    val searchQuery: String = ""
)
