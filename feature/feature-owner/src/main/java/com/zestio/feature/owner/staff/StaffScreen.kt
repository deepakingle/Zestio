package com.zestio.feature.owner.staff

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zestio.core.ui.components.ZestioLoadingScreen
import com.zestio.core.ui.components.ZestioTopBar
import com.zestio.core.ui.components.ZestioCard as ZestioCardComponent
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioBorder
import com.zestio.core.ui.theme.ZestioError
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioSecondary
import com.zestio.core.ui.theme.ZestioSuccess
import com.zestio.core.ui.theme.ZestioSurface
import com.zestio.core.ui.theme.ZestioTextHint
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.core.ui.theme.ZestioTheme
import com.zestio.core.ui.theme.ZestioWarning
import com.zestio.feature.owner.data.OwnerMockData
import com.zestio.feature.owner.domain.StaffMember
import com.zestio.feature.owner.domain.StaffRole

@Composable
fun StaffScreen(
    onBack: () -> Unit,
    onAddStaff: () -> Unit = {},
    viewModel: StaffViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = ZestioBackground,
        topBar = {
            ZestioTopBar(
                title = "Staff",
                onBackClick = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddStaff,
                containerColor = ZestioPrimary,
                contentColor = androidx.compose.ui.graphics.Color.White
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Staff")
            }
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            ZestioLoadingScreen(modifier = Modifier.padding(paddingValues))
            return@Scaffold
        }

        val staffList = uiState.staff
        val trainers = staffList.count { it.role == StaffRole.TRAINER }
        val dietitians = staffList.count { it.role == StaffRole.DIETITIAN }
        val receptionists = staffList.count { it.role == StaffRole.RECEPTIONIST }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Summary chips
            item {
                Spacer(modifier = Modifier.height(12.dp))
                SummaryChipsRow(
                    total = staffList.size,
                    trainers = trainers,
                    dietitians = dietitians,
                    receptionists = receptionists
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            items(staffList) { staffMember ->
                StaffMemberCard(
                    staffMember = staffMember,
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp)
                )
            }
        }
    }
}

// ─── Summary Chips ────────────────────────────────────────────────────────────
@Composable
private fun SummaryChipsRow(
    total: Int,
    trainers: Int,
    dietitians: Int,
    receptionists: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SummaryChip(label = "$total Total", color = ZestioTextSecondary)
        SummaryChip(label = "$trainers Trainers", color = ZestioPrimary)
        SummaryChip(label = "$dietitians Dietitian", color = ZestioSuccess)
        SummaryChip(label = "$receptionists Reception", color = ZestioSecondary)
    }
}

@Composable
private fun SummaryChip(label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = color.copy(alpha = 0.15f),
        modifier = Modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = color,
                fontWeight = FontWeight.Medium
            ),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

// ─── Staff Member Card ────────────────────────────────────────────────────────
@Composable
private fun StaffMemberCard(
    staffMember: StaffMember,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    val roleColor = when (staffMember.role) {
        StaffRole.TRAINER -> ZestioPrimary
        StaffRole.DIETITIAN -> ZestioSuccess
        StaffRole.RECEPTIONIST -> ZestioSecondary
        StaffRole.MANAGER -> ZestioWarning
    }

    val avatarColor = roleColor
    val initials = staffMember.name
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }

    ZestioCardComponent(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (staffMember.isActive) 1f else 0.55f)
            .clickable { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar circle with initials
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(avatarColor.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = avatarColor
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
                            text = staffMember.name,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = ZestioTextPrimary
                            )
                        )
                        // Active / Inactive badge
                        if (!staffMember.isActive) {
                            RolePill(label = "Inactive", color = ZestioError)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RolePill(label = staffMember.role.display, color = roleColor)
                    }
                }
                // Rating
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Rating",
                        tint = ZestioWarning,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = staffMember.rating.toString(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = ZestioTextSecondary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Stats row
            if (staffMember.role != StaffRole.RECEPTIONIST) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatLabel(label = "${staffMember.clientCount} clients")
                    StatLabel(label = "${staffMember.sessionsThisMonth} sessions this month")
                }
            }
            Text(
                text = "Joined ${staffMember.joinDate}",
                style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
            )

            // Expanded contact details
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(ZestioBorder)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    ContactRow(
                        icon = Icons.Default.Email,
                        text = staffMember.email
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    ContactRow(
                        icon = Icons.Default.Phone,
                        text = staffMember.phone
                    )
                }
            }
        }
    }
}

@Composable
private fun RolePill(label: String, color: Color) {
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
private fun StatLabel(label: String) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(
            color = ZestioTextSecondary
        )
    )
}

@Composable
private fun ContactRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ZestioTextHint,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                color = ZestioTextSecondary
            )
        )
    }
}

// ─── Preview ─────────────────────────────────────────────────────────────────
@Preview(showBackground = true, backgroundColor = 0xFF0A0A0F)
@Composable
private fun StaffScreenPreview() {
    ZestioTheme {
        val staffList = OwnerMockData.staff
        val trainers = staffList.count { it.role == StaffRole.TRAINER }
        val dietitians = staffList.count { it.role == StaffRole.DIETITIAN }
        val receptionists = staffList.count { it.role == StaffRole.RECEPTIONIST }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ZestioBackground)
        ) {
            ZestioTopBar(title = "Staff", onBackClick = {})
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    SummaryChipsRow(
                        total = staffList.size,
                        trainers = trainers,
                        dietitians = dietitians,
                        receptionists = receptionists
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
                items(staffList) { member ->
                    StaffMemberCard(
                        staffMember = member,
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 12.dp)
                    )
                }
            }
        }
    }
}
