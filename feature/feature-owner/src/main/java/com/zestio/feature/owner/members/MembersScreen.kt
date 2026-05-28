package com.zestio.feature.owner.members

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zestio.core.ui.components.ZestioLoadingScreen
import com.zestio.core.ui.components.ZestioTextField
import com.zestio.core.ui.components.ZestioTopBar
import com.zestio.core.ui.components.ZestioCard as ZestioCardComponent
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioBorder
import com.zestio.core.ui.theme.ZestioCard
import com.zestio.core.ui.theme.ZestioError
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioSecondary
import com.zestio.core.ui.theme.ZestioSuccess
import com.zestio.core.ui.theme.ZestioTextHint
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.core.ui.theme.ZestioTheme
import com.zestio.core.ui.theme.ZestioWarning
import com.zestio.feature.owner.data.OwnerMockData
import com.zestio.feature.owner.domain.Member
import com.zestio.feature.owner.domain.MemberStatus

private enum class MemberFilter(val label: String) {
    ALL("All"),
    ACTIVE("Active"),
    EXPIRING("Expiring"),
    OVERDUE("Overdue")
}

@Composable
fun MembersScreen(
    onBack: () -> Unit,
    onAddMember: () -> Unit = {},
    viewModel: MembersViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedFilter by remember { mutableStateOf(MemberFilter.ALL) }

    Scaffold(
        containerColor = ZestioBackground,
        topBar = {
            ZestioTopBar(
                title = "Members",
                onBackClick = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddMember,
                containerColor = ZestioPrimary,
                contentColor = androidx.compose.ui.graphics.Color.White
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Member")
            }
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            ZestioLoadingScreen(modifier = Modifier.padding(paddingValues))
            return@Scaffold
        }

        val allMembers = uiState.filtered
        val displayedMembers = when (selectedFilter) {
            MemberFilter.ALL -> allMembers
            MemberFilter.ACTIVE -> allMembers.filter { it.status == MemberStatus.ACTIVE }
            MemberFilter.EXPIRING -> allMembers.filter { it.status == MemberStatus.EXPIRING_SOON }
            MemberFilter.OVERDUE -> allMembers.filter { it.status == MemberStatus.OVERDUE }
        }

        val atRiskCount = uiState.members.count { it.status.isAtRisk }
        val newThisMonth = uiState.members.count {
            it.status == MemberStatus.ACTIVE && it.totalSessions <= 5
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Search bar
            item {
                Spacer(modifier = Modifier.height(12.dp))
                ZestioTextField(
                    value = uiState.filterQuery,
                    onValueChange = { viewModel.onSearch(it) },
                    label = "Search members",
                    placeholder = "Search by name...",
                    leadingIcon = Icons.Default.Search,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }

            // Filter chips
            item {
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(MemberFilter.entries) { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = {
                                Text(
                                    text = filter.label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ZestioCard,
                                labelColor = ZestioTextSecondary,
                                selectedContainerColor = ZestioPrimary.copy(alpha = 0.2f),
                                selectedLabelColor = ZestioPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedFilter == filter,
                                borderColor = ZestioBorder,
                                selectedBorderColor = ZestioPrimary
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Stats bar
            item {
                StatsBar(
                    total = uiState.members.size,
                    atRisk = atRiskCount,
                    newThisMonth = newThisMonth
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Member cards
            items(displayedMembers) { member ->
                MemberCard(
                    member = member,
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 10.dp)
                )
            }

            if (displayedMembers.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No members found",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = ZestioTextHint
                            )
                        )
                    }
                }
            }
        }
    }
}

// ─── Stats Bar ────────────────────────────────────────────────────────────────
@Composable
private fun StatsBar(
    total: Int,
    atRisk: Int,
    newThisMonth: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StatItem(value = "$total", label = "total", color = ZestioTextSecondary)
        StatItem(value = "$atRisk", label = "at risk", color = ZestioWarning)
        StatItem(value = "$newThisMonth", label = "new this month", color = ZestioSuccess)
    }
}

@Composable
private fun StatItem(value: String, label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = color
            )
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = ZestioTextHint
            )
        )
    }
}

// ─── Member Card ──────────────────────────────────────────────────────────────
@Composable
private fun MemberCard(
    member: Member,
    modifier: Modifier = Modifier
) {
    val statusColor = when (member.status) {
        MemberStatus.ACTIVE -> ZestioSuccess
        MemberStatus.EXPIRING_SOON -> ZestioWarning
        MemberStatus.OVERDUE -> ZestioError
        MemberStatus.FROZEN -> ZestioSecondary
        MemberStatus.CANCELLED -> ZestioTextHint
    }

    val showLeftBorder = member.status == MemberStatus.EXPIRING_SOON ||
            member.status == MemberStatus.OVERDUE

    Box(modifier = modifier.fillMaxWidth()) {
        ZestioCardComponent(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                // Colored left border for at-risk
                if (showLeftBorder) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .fillMaxHeight()
                            .background(statusColor)
                    )
                }
                Column(
                    modifier = Modifier
                        .padding(14.dp)
                        .weight(1f)
                ) {
                    // Name + Status chip
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = member.name,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = ZestioTextPrimary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        StatusChip(
                            label = member.status.display,
                            color = statusColor
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    // Plan info
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = member.planName,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = ZestioTextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        )
                        Text(
                            text = "·",
                            style = MaterialTheme.typography.bodySmall.copy(color = ZestioTextHint)
                        )
                        Text(
                            text = "Expires ${member.planExpiryDate}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = ZestioTextHint
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    // Visit + sessions
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Last visit: ${member.lastVisit}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = ZestioTextHint
                            )
                        )
                        Text(
                            text = "${member.totalSessions} sessions",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = ZestioTextHint
                            )
                        )
                    }
                    // Amount due badge
                    if (member.amountDue > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        AmountDueBadge(amount = member.amountDue)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusChip(label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = color.copy(alpha = 0.15f)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = color,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun AmountDueBadge(amount: Float) {
    val formatted = "₹${amount.toInt().toLocaleString()}"
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = ZestioError.copy(alpha = 0.15f),
        modifier = Modifier
            .border(1.dp, ZestioError.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
    ) {
        Text(
            text = "$formatted due",
            style = MaterialTheme.typography.labelSmall.copy(
                color = ZestioError,
                fontWeight = FontWeight.SemiBold
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

private fun Int.toLocaleString(): String = "%,d".format(this)

// ─── Preview ─────────────────────────────────────────────────────────────────
@Preview(showBackground = true, backgroundColor = 0xFF0A0A0F)
@Composable
private fun MembersScreenPreview() {
    ZestioTheme {
        val members = OwnerMockData.members
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ZestioBackground)
        ) {
            ZestioTopBar(title = "Members", onBackClick = {})
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    ZestioTextField(
                        value = "",
                        onValueChange = {},
                        label = "Search members",
                        placeholder = "Search by name...",
                        leadingIcon = Icons.Default.Search,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    StatsBar(
                        total = members.size,
                        atRisk = members.count { it.status.isAtRisk },
                        newThisMonth = 2
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
                items(members) { member ->
                    MemberCard(
                        member = member,
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 10.dp)
                    )
                }
            }
        }
    }
}
