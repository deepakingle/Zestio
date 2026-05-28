package com.zestio.feature.trainer.roster

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zestio.core.data.repository.InAppNotification
import com.zestio.core.ui.components.ZestioCard
import com.zestio.core.ui.components.ZestioLoadingScreen
import com.zestio.core.ui.components.ZestioTextField
import com.zestio.core.ui.components.ZestioTopBar
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioBorder
import com.zestio.core.ui.theme.ZestioCard
import com.zestio.core.ui.theme.ZestioError
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioSecondary
import com.zestio.core.ui.theme.ZestioSuccess
import com.zestio.core.ui.theme.ZestioSurface
import com.zestio.core.ui.theme.ZestioTextHint
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.core.ui.theme.ZestioWarning
import com.zestio.feature.trainer.domain.ClientStatus
import com.zestio.feature.trainer.domain.TrainerClient
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RosterScreen(
    onLogout: () -> Unit = {},
    viewModel: RosterViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showNotifications by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is RosterEvent.LoggedOut -> onLogout()
            }
        }
    }

    // Notification bottom sheet
    if (showNotifications) {
        ModalBottomSheet(
            onDismissRequest = {
                showNotifications = false
                viewModel.markAllNotificationsRead()
            },
            sheetState = sheetState,
            containerColor = ZestioSurface
        ) {
            NotificationPanel(
                notifications = uiState.notifications,
                onDismiss = {
                    showNotifications = false
                    viewModel.markAllNotificationsRead()
                }
            )
        }
    }

    Scaffold(
        containerColor = ZestioBackground,
        topBar = {
            ZestioTopBar(
                title = uiState.gymName,
                subtitle = "Trainer Dashboard",
                actions = {
                    // Notification bell with unread badge
                    Box {
                        IconButton(onClick = { showNotifications = true }) {
                            Icon(
                                imageVector = if (uiState.unreadCount > 0)
                                    Icons.Default.Notifications
                                else
                                    Icons.Default.NotificationsNone,
                                contentDescription = "Notifications",
                                tint = if (uiState.unreadCount > 0) ZestioPrimary
                                       else ZestioTextSecondary
                            )
                        }
                        if (uiState.unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(ZestioError)
                                    .align(Alignment.TopEnd),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (uiState.unreadCount > 9) "9+" else uiState.unreadCount.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                    IconButton(onClick = { viewModel.logout() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Logout",
                            tint = ZestioTextSecondary
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            ZestioLoadingScreen(modifier = Modifier.padding(paddingValues))
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                ZestioTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.onSearch(it) },
                    label = "Search clients",
                    placeholder = "Name, goal, or program…",
                    leadingIcon = Icons.Default.Search,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Status summary chips
            item {
                val clients = uiState.clients
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item { StatusChip("${clients.size} Total", ZestioTextSecondary) }
                    item { StatusChip("${clients.count { it.status == ClientStatus.ON_TRACK }} On Track", ZestioSuccess) }
                    item { StatusChip("${clients.count { it.status == ClientStatus.NEEDS_ATTENTION }} Attention", ZestioWarning) }
                    item { StatusChip("${clients.count { it.status == ClientStatus.NEW }} New", ZestioSecondary) }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (uiState.filtered.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No clients found", color = ZestioTextHint, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else {
                items(uiState.filtered) { client ->
                    ClientCard(
                        client = client,
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusChip(label: String, color: Color) {
    Surface(shape = RoundedCornerShape(20.dp), color = color.copy(alpha = 0.15f)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = color, fontWeight = FontWeight.Medium),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ClientCard(client: TrainerClient, modifier: Modifier = Modifier) {
    val statusColor = when (client.status) {
        ClientStatus.ON_TRACK -> ZestioSuccess
        ClientStatus.NEEDS_ATTENTION -> ZestioWarning
        ClientStatus.INACTIVE -> ZestioError
        ClientStatus.NEW -> ZestioSecondary
    }
    val initials = client.name.split(" ").filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
    val progressFraction = client.sessionsCompleted.toFloat() / client.sessionsTotal.toFloat()

    ZestioCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Avatar
                Box(
                    modifier = Modifier.size(44.dp).clip(CircleShape)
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = client.name,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.SemiBold, color = ZestioTextPrimary
                            )
                        )
                        StatusPill(label = client.status.display, color = statusColor)
                    }
                    Text(
                        text = client.goal,
                        style = MaterialTheme.typography.bodySmall.copy(color = ZestioTextSecondary)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Program name
            Text(
                text = client.programName,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = ZestioPrimary, fontWeight = FontWeight.SemiBold
                )
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Progress bar
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp)),
                    color = statusColor,
                    trackColor = statusColor.copy(alpha = 0.15f)
                )
                Text(
                    text = "${client.sessionsCompleted}/${client.sessionsTotal}",
                    style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint, fontSize = 10.sp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Stats row
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MiniStat("${client.attendancePercent}%", "attendance")
                MiniStat(client.lastSession, "last session")
                MiniStat(client.nextSession, "next session")
            }
        }
    }
}

@Composable
private fun StatusPill(label: String, color: Color) {
    Surface(shape = RoundedCornerShape(20.dp), color = color.copy(alpha = 0.15f)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = color, fontWeight = FontWeight.SemiBold, fontSize = 10.sp
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun MiniStat(value: String, label: String) {
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(
                color = ZestioTextSecondary, fontWeight = FontWeight.SemiBold
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint, fontSize = 10.sp)
        )
    }
}

// ─── Notification panel (bottom sheet content) ───────────────────────────────

@Composable
private fun NotificationPanel(
    notifications: List<InAppNotification>,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp)
    ) {
        // Sheet handle + header row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Notifications",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ZestioTextPrimary,
                modifier = Modifier.weight(1f)
            )
            if (notifications.isNotEmpty()) {
                Text(
                    text = "Mark all read",
                    style = MaterialTheme.typography.labelMedium,
                    color = ZestioPrimary,
                    modifier = Modifier.clickable { onDismiss() }
                )
            }
        }

        HorizontalDivider(color = ZestioBorder, thickness = 0.5.dp)

        if (notifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "🔔", fontSize = 32.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No notifications yet",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ZestioTextSecondary
                    )
                }
            }
        } else {
            notifications.forEach { notification ->
                NotificationItem(notification = notification)
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = ZestioBorder,
                    thickness = 0.5.dp
                )
            }
        }
    }
}

@Composable
private fun NotificationItem(notification: InAppNotification) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (!notification.isRead) ZestioPrimary.copy(alpha = 0.06f)
                else Color.Transparent
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Icon circle
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(ZestioPrimary.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "🎉", fontSize = 18.sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = notification.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = ZestioTextPrimary
                )
                Text(
                    text = timeAgo(notification.timestampMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = ZestioTextSecondary
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = notification.body,
                style = MaterialTheme.typography.bodySmall,
                color = ZestioTextSecondary
            )
        }
        // Unread dot
        if (!notification.isRead) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(ZestioPrimary)
            )
        }
    }
}

private fun timeAgo(timestampMs: Long): String {
    val diff = System.currentTimeMillis() - timestampMs
    return when {
        diff < TimeUnit.MINUTES.toMillis(1) -> "Just now"
        diff < TimeUnit.HOURS.toMillis(1)   -> "${TimeUnit.MILLISECONDS.toMinutes(diff)}m ago"
        diff < TimeUnit.DAYS.toMillis(1)    -> "${TimeUnit.MILLISECONDS.toHours(diff)}h ago"
        else                                -> "${TimeUnit.MILLISECONDS.toDays(diff)}d ago"
    }
}
