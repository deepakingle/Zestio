package com.zestio.feature.trainer.payroll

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timelapse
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zestio.core.ui.components.ZestioCard
import com.zestio.core.ui.components.ZestioLoadingScreen
import com.zestio.core.ui.components.ZestioTopBar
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
import com.zestio.core.ui.theme.ZestioWarning
import com.zestio.feature.trainer.domain.PaymentStatus
import com.zestio.feature.trainer.domain.PayrollEntry
import com.zestio.feature.trainer.domain.PayrollSummary

@Composable
fun PayrollScreen(
    viewModel: PayrollViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = ZestioBackground,
        topBar = { ZestioTopBar(title = "Payroll") }
    ) { paddingValues ->
        if (uiState.isLoading || uiState.summary == null) {
            ZestioLoadingScreen(modifier = Modifier.padding(paddingValues))
            return@Scaffold
        }

        val summary = uiState.summary!!

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = PaddingValues(bottom = 24.dp, top = 12.dp)
        ) {
            item {
                EarningsBanner(summary = summary)
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                // Stats row
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PayrollStatCard(
                        label = "Sessions",
                        value = "${summary.totalSessionsThisMonth}",
                        icon = Icons.Default.Schedule,
                        color = ZestioSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    PayrollStatCard(
                        label = "Rate/session",
                        value = "₹${summary.ratePerSession.toInt()}",
                        icon = Icons.Default.AccountBalanceWallet,
                        color = ZestioPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    PayrollStatCard(
                        label = "Pending",
                        value = "₹${summary.pendingAmount.toInt()}",
                        icon = Icons.Default.Timelapse,
                        color = ZestioWarning,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            item {
                Text(
                    text = "Session Log — May 2026",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold, color = ZestioTextPrimary
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            items(summary.entries) { entry ->
                PayrollEntryRow(
                    entry = entry,
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun EarningsBanner(summary: PayrollSummary) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .background(
                color = ZestioPrimary.copy(alpha = 0.12f),
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "May 2026 Earnings",
                style = MaterialTheme.typography.labelMedium.copy(color = ZestioTextSecondary)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "₹${"%,d".format(summary.currentMonthEarnings.toInt())}",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.ExtraBold, color = ZestioPrimary
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = ZestioSuccess,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "₹${"%,d".format((summary.currentMonthEarnings - summary.pendingAmount).toInt())} paid",
                    style = MaterialTheme.typography.labelMedium.copy(color = ZestioSuccess)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Icon(
                    imageVector = Icons.Default.Timelapse,
                    contentDescription = null,
                    tint = ZestioWarning,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "₹${"%,d".format(summary.pendingAmount.toInt())} pending",
                    style = MaterialTheme.typography.labelMedium.copy(color = ZestioWarning)
                )
            }
        }
    }
}

@Composable
private fun PayrollStatCard(
    label: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    ZestioCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold, color = color
                )
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
            )
        }
    }
}

@Composable
private fun PayrollEntryRow(entry: PayrollEntry, modifier: Modifier = Modifier) {
    val statusColor = when (entry.status) {
        PaymentStatus.PAID -> ZestioSuccess
        PaymentStatus.PENDING -> ZestioWarning
        PaymentStatus.PROCESSING -> ZestioSecondary
    }
    val statusIcon = when (entry.status) {
        PaymentStatus.PAID -> Icons.Default.CheckCircle
        PaymentStatus.PENDING -> Icons.Default.Timelapse
        PaymentStatus.PROCESSING -> Icons.Default.Schedule
    }

    ZestioCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.clientName,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold, color = ZestioTextPrimary
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = entry.sessionDate,
                        style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
                    )
                    Text(
                        text = "·",
                        style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
                    )
                    Text(
                        text = entry.sessionType,
                        style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextSecondary)
                    )
                    Text(
                        text = "·",
                        style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
                    )
                    Text(
                        text = "${entry.durationMinutes}min",
                        style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "₹${entry.amount.toInt()}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold, color = ZestioTextPrimary
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(statusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(12.dp))
                    Text(
                        text = entry.status.display,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = statusColor, fontSize = 10.sp
                        )
                    )
                }
            }
        }
    }
}
