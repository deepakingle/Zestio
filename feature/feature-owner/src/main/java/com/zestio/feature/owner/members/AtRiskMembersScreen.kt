package com.zestio.feature.owner.members

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zestio.core.ui.components.ZestioLoadingScreen
import com.zestio.core.ui.components.ZestioTopBar
import com.zestio.core.ui.components.ZestioCard
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioError
import com.zestio.core.ui.theme.ZestioSuccess
import com.zestio.core.ui.theme.ZestioTextHint
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.core.ui.theme.ZestioWarning
import com.zestio.feature.owner.domain.Member
import com.zestio.feature.owner.domain.MemberStatus

@Composable
fun AtRiskMembersScreen(
    onBack: () -> Unit,
    viewModel: MembersViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = ZestioBackground,
        topBar = {
            ZestioTopBar(title = "At-Risk Members", onBackClick = onBack)
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            ZestioLoadingScreen(modifier = Modifier.padding(paddingValues))
            return@Scaffold
        }

        val atRisk = uiState.members.filter { it.status.isAtRisk }

        if (atRisk.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "✅", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No at-risk members",
                        style = MaterialTheme.typography.titleMedium.copy(color = ZestioTextPrimary)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "All members are in good standing",
                        style = MaterialTheme.typography.bodySmall.copy(color = ZestioTextSecondary)
                    )
                }
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = ZestioWarning,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${atRisk.size} members need attention",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = ZestioWarning,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
            items(atRisk) { member ->
                AtRiskMemberCard(member = member)
            }
        }
    }
}

@Composable
private fun AtRiskMemberCard(member: Member) {
    val accentColor = when (member.status) {
        MemberStatus.EXPIRING_SOON -> ZestioWarning
        MemberStatus.OVERDUE -> ZestioError
        else -> ZestioWarning
    }
    val initials = member.name.split(" ").filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }

    ZestioCard(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Colored left stripe
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(100.dp)
                    .background(accentColor)
            )
            Column(modifier = Modifier.padding(14.dp).weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = member.name,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = ZestioTextPrimary
                            )
                        )
                        Text(
                            text = member.planName,
                            style = MaterialTheme.typography.bodySmall.copy(color = ZestioTextSecondary)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = accentColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = member.status.display,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = accentColor,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    InfoLabel(label = "Expires", value = member.planExpiryDate)
                    InfoLabel(label = "Last visit", value = member.lastVisit)
                    if (member.amountDue > 0) {
                        InfoLabel(label = "Due", value = "₹${member.amountDue.toInt()}", color = ZestioError)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        tint = ZestioTextHint,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = member.phone,
                        style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextSecondary)
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoLabel(label: String, value: String, color: androidx.compose.ui.graphics.Color = ZestioTextPrimary) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = color
            )
        )
    }
}
