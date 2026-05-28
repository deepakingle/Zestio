package com.zestio.feature.trainer.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zestio.core.ui.components.ZestioCard
import com.zestio.core.ui.components.ZestioLoadingScreen
import com.zestio.core.ui.components.ZestioTopBar
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioCard as ZestioCardColor
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioPrimaryContainer
import com.zestio.core.ui.theme.ZestioSurface
import com.zestio.core.ui.theme.ZestioTextHint
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.core.ui.theme.ZestioWarning
import com.zestio.feature.trainer.domain.ChatConversation
import com.zestio.feature.trainer.domain.ChatMessage

@Composable
fun ChatScreen(
    viewModel: ChatViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.activeConversation != null) {
        MessageThreadScreen(
            conversation = uiState.activeConversation!!,
            draft = uiState.draftMessage,
            onDraftChange = viewModel::onDraftChange,
            onSend = viewModel::sendMessage,
            onBack = viewModel::closeConversation
        )
    } else {
        ConversationListScreen(
            isLoading = uiState.isLoading,
            conversations = uiState.conversations,
            onOpen = viewModel::openConversation
        )
    }
}

@Composable
private fun ConversationListScreen(
    isLoading: Boolean,
    conversations: List<ChatConversation>,
    onOpen: (String) -> Unit
) {
    Scaffold(
        containerColor = ZestioBackground,
        topBar = { ZestioTopBar(title = "Messages") }
    ) { paddingValues ->
        if (isLoading) {
            ZestioLoadingScreen(modifier = Modifier.padding(paddingValues))
            return@Scaffold
        }

        val totalUnread = conversations.sumOf { it.unreadCount }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            if (totalUnread > 0) {
                item {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ZestioWarning.copy(alpha = 0.1f),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 12.dp)
                    ) {
                        Text(
                            text = "$totalUnread unread message${if (totalUnread > 1) "s" else ""}",
                            style = MaterialTheme.typography.labelMedium.copy(color = ZestioWarning),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            items(conversations) { conv ->
                ConversationRow(
                    conversation = conv,
                    onClick = { onOpen(conv.id) },
                    modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun ConversationRow(
    conversation: ChatConversation,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val initials = conversation.clientName.split(" ").filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }

    ZestioCard(modifier = modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            // Avatar
            Box(
                modifier = Modifier.size(46.dp).clip(CircleShape)
                    .background(ZestioPrimary.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold, color = ZestioPrimary
                    )
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = conversation.clientName,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (conversation.unreadCount > 0) FontWeight.Bold else FontWeight.SemiBold,
                            color = ZestioTextPrimary
                        )
                    )
                    Text(
                        text = conversation.lastMessageTime,
                        style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint, fontSize = 10.sp)
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = conversation.lastMessage,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (conversation.unreadCount > 0) ZestioTextSecondary else ZestioTextHint
                        ),
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    if (conversation.unreadCount > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier.size(18.dp).clip(CircleShape).background(ZestioPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = conversation.unreadCount.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageThreadScreen(
    conversation: ChatConversation,
    draft: String,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onBack: () -> Unit
) {
    val listState = rememberLazyListState()
    LaunchedEffect(conversation.messages.size) {
        if (conversation.messages.isNotEmpty()) {
            listState.animateScrollToItem(conversation.messages.lastIndex)
        }
    }

    Scaffold(
        containerColor = ZestioBackground,
        topBar = {
            ZestioTopBar(title = conversation.clientName, onBackClick = onBack)
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ZestioSurface)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .imePadding()
                    .navigationBarsPadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = onDraftChange,
                    placeholder = {
                        Text("Type a message…", color = ZestioTextHint, fontSize = 14.sp)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ZestioPrimary,
                        unfocusedBorderColor = ZestioTextHint.copy(alpha = 0.3f),
                        focusedTextColor = ZestioTextPrimary,
                        unfocusedTextColor = ZestioTextPrimary,
                        cursorColor = ZestioPrimary,
                        focusedContainerColor = ZestioCardColor,
                        unfocusedContainerColor = ZestioCardColor
                    ),
                    singleLine = false,
                    maxLines = 3,
                    textStyle = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = onSend,
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(ZestioPrimary)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(conversation.messages) { msg ->
                MessageBubble(message = msg)
            }
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    val isTrainer = message.isFromTrainer
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isTrainer) Arrangement.End else Arrangement.Start
    ) {
        Column(
            horizontalAlignment = if (isTrainer) Alignment.End else Alignment.Start
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isTrainer) 16.dp else 4.dp,
                    bottomEnd = if (isTrainer) 4.dp else 16.dp
                ),
                color = if (isTrainer) ZestioPrimaryContainer else ZestioSurface,
                modifier = Modifier.widthIn(max = 280.dp)
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = if (isTrainer) ZestioPrimary.copy(alpha = 0.9f) else ZestioTextPrimary
                    ),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = message.timestamp,
                style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint, fontSize = 10.sp)
            )
        }
    }
}
