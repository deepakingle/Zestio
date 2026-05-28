package com.zestio.feature.trainer.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zestio.feature.trainer.data.TrainerMockData
import com.zestio.feature.trainer.domain.ChatMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        loadConversations()
    }

    private fun loadConversations() {
        viewModelScope.launch {
            delay(400)
            _uiState.update {
                it.copy(isLoading = false, conversations = TrainerMockData.conversations)
            }
        }
    }

    fun openConversation(id: String) {
        _uiState.update { it.copy(activeConversationId = id) }
    }

    fun closeConversation() {
        _uiState.update { it.copy(activeConversationId = null, draftMessage = "") }
    }

    fun onDraftChange(text: String) {
        _uiState.update { it.copy(draftMessage = text) }
    }

    fun sendMessage() {
        val state = _uiState.value
        val convId = state.activeConversationId ?: return
        val text = state.draftMessage.trim()
        if (text.isBlank()) return

        val now = LocalTime.now().format(DateTimeFormatter.ofPattern("h:mm a"))
        val newMsg = ChatMessage(
            id = "sent_${System.currentTimeMillis()}",
            text = text,
            timestamp = now,
            isFromTrainer = true
        )

        _uiState.update { s ->
            val updatedConvs = s.conversations.map { conv ->
                if (conv.id == convId) conv.copy(
                    messages = conv.messages + newMsg,
                    lastMessage = text,
                    lastMessageTime = "Just now"
                ) else conv
            }
            s.copy(conversations = updatedConvs, draftMessage = "")
        }
    }
}
