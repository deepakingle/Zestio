package com.zestio.feature.trainer.roster

import com.zestio.core.data.repository.InAppNotification
import com.zestio.feature.trainer.domain.TrainerClient

data class RosterUiState(
    val isLoading: Boolean = true,
    val gymName: String = "IronPeak Fitness",
    val clients: List<TrainerClient> = emptyList(),
    val filtered: List<TrainerClient> = emptyList(),
    val searchQuery: String = "",
    val notifications: List<InAppNotification> = emptyList(),
    val unreadCount: Int = 0
)
