package com.zestio.feature.trainer.domain

data class ChatConversation(
    val id: String,
    val clientName: String,
    val lastMessage: String,
    val lastMessageTime: String,
    val unreadCount: Int,
    val messages: List<ChatMessage>
)

data class ChatMessage(
    val id: String,
    val text: String,
    val timestamp: String,
    val isFromTrainer: Boolean
)
