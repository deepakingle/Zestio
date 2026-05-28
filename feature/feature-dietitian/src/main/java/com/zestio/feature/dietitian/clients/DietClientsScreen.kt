package com.zestio.feature.dietitian.clients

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.zestio.core.ui.components.ZestioTextField
import com.zestio.core.ui.components.ZestioTopBar
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioError
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioSecondary
import com.zestio.core.ui.theme.ZestioSuccess
import com.zestio.core.ui.theme.ZestioTextHint
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.core.ui.theme.ZestioWarning
import com.zestio.feature.dietitian.domain.DietClient
import com.zestio.feature.dietitian.domain.DietClientStatus

@Composable
fun DietClientsScreen(
    onLogout: () -> Unit = {},
    viewModel: DietClientsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is DietClientsEvent.LoggedOut -> onLogout()
            }
        }
    }

    Scaffold(
        containerColor = ZestioBackground,
        topBar = {
            ZestioTopBar(
                title = uiState.gymName,
                subtitle = "Dietitian Dashboard",
                actions = {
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
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                ZestioTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.onSearch(it) },
                    label = "Search clients",
                    placeholder = "Name or goal…",
                    leadingIcon = Icons.Default.Search,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                val clients = uiState.clients
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item { StatusChip("${clients.size} Total", ZestioTextSecondary) }
                    item { StatusChip("${clients.count { it.status == DietClientStatus.ACTIVE }} Active", ZestioSuccess) }
                    item { StatusChip("${clients.count { it.status == DietClientStatus.NEEDS_REVIEW }} Review", ZestioWarning) }
                    item { StatusChip("${clients.count { it.status == DietClientStatus.NEW }} New", ZestioSecondary) }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Needs review alert
            val reviewClients = uiState.filtered.filter { it.status == DietClientStatus.NEEDS_REVIEW }
            if (reviewClients.isNotEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ZestioWarning.copy(alpha = 0.1f),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = ZestioWarning, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${reviewClients.size} client${if (reviewClients.size > 1) "s" else ""} need review",
                                style = MaterialTheme.typography.labelMedium.copy(color = ZestioWarning)
                            )
                        }
                    }
                }
            }

            items(uiState.filtered) { client ->
                DietClientCard(
                    client = client,
                    modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 12.dp)
                )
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
private fun DietClientCard(client: DietClient, modifier: Modifier = Modifier) {
    val statusColor = when (client.status) {
        DietClientStatus.ACTIVE -> ZestioSuccess
        DietClientStatus.NEEDS_REVIEW -> ZestioWarning
        DietClientStatus.NEW -> ZestioSecondary
        DietClientStatus.PAUSED -> ZestioTextSecondary
    }
    val initials = client.name.split(" ").filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
    val weightProgress = if (client.currentWeight != client.targetWeight) {
        val startWeight = client.currentWeight + 5f  // simulated start
        ((startWeight - client.currentWeight) / (startWeight - client.targetWeight)).coerceIn(0f, 1f)
    } else 1f

    ZestioCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(44.dp).clip(CircleShape)
                        .background(ZestioSecondary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold, color = ZestioSecondary
                        )
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = client.name,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.SemiBold, color = ZestioTextPrimary
                            )
                        )
                        StatusPill(client.status.display, statusColor)
                    }
                    Text(
                        text = "${client.age}y · ${client.gender} · ${client.goal}",
                        style = MaterialTheme.typography.bodySmall.copy(color = ZestioTextSecondary)
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${client.compliancePercent}%",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (client.compliancePercent >= 75) ZestioSuccess else ZestioWarning
                        )
                    )
                    Text(
                        text = "compliance",
                        style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint, fontSize = 10.sp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = client.assignedPlanName,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = ZestioSecondary, fontWeight = FontWeight.SemiBold
                )
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Weight progress
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LinearProgressIndicator(
                    progress = { weightProgress },
                    modifier = Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp)),
                    color = ZestioSecondary,
                    trackColor = ZestioSecondary.copy(alpha = 0.15f)
                )
                Text(
                    text = "${client.currentWeight}→${client.targetWeight}kg",
                    style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint, fontSize = 10.sp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MiniStat("Last check-in", client.lastCheckIn)
                if (client.medicalNotes != "None") {
                    MiniStat("Notes", client.medicalNotes, ZestioError)
                }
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
private fun MiniStat(label: String, value: String, valueColor: Color = ZestioTextSecondary) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint, fontSize = 10.sp))
        Text(text = value, style = MaterialTheme.typography.labelSmall.copy(color = valueColor, fontWeight = FontWeight.Medium))
    }
}
