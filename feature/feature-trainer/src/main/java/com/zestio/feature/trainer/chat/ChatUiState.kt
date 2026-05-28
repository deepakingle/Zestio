package com.zestio.feature.trainer.chat

import com.zestio.feature.trainer.domain.ChatConversation

data class ChatUiState(
    val isLoading: Boolean = true,
    val conversations: List<ChatConversation> = emptyList(),
    val activeConversationId: String? = null,
    val draftMessage: String = ""
) {
    val activeConversation get() = conversations.find { it.id == activeConversationId }
}
