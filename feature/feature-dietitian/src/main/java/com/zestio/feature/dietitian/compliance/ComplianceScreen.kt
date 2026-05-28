package com.zestio.feature.dietitian.compliance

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
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.zestio.core.ui.theme.ZestioError
import com.zestio.core.ui.theme.ZestioSecondary
import com.zestio.core.ui.theme.ZestioSuccess
import com.zestio.core.ui.theme.ZestioSurface
import com.zestio.core.ui.theme.ZestioTextHint
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.core.ui.theme.ZestioWarning
import com.zestio.feature.dietitian.domain.ClientCompliance
import com.zestio.feature.dietitian.domain.DayCompliance
import com.zestio.feature.dietitian.domain.DayStatus

@Composable
fun ComplianceScreen(
    viewModel: ComplianceViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = ZestioBackground,
        topBar = { ZestioTopBar(title = "Compliance") }
    ) { paddingValues ->
        if (uiState.isLoading) {
            ZestioLoadingScreen(modifier = Modifier.padding(paddingValues))
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = PaddingValues(bottom = 24.dp, top = 12.dp)
        ) {
            item {
                // Overall summary
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val avg = if (uiState.records.isEmpty()) 0
                    else uiState.records.sumOf { it.overallPercent } / uiState.records.size
                    SummaryBox("${uiState.records.size}", "Clients", ZestioSecondary, Modifier.weight(1f))
                    SummaryBox("$avg%", "Avg Compliance", if (avg >= 75) ZestioSuccess else ZestioWarning, Modifier.weight(1f))
                    SummaryBox(
                        "${uiState.records.count { it.overallPercent < 60 }}",
                        "Need Attention", ZestioError, Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            items(uiState.records) { record ->
                ComplianceCard(
                    record = record,
                    modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 14.dp)
                )
            }
        }
    }
}

@Composable
private fun SummaryBox(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    ZestioCard(modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = color))
            Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint))
        }
    }
}

@Composable
private fun ComplianceCard(record: ClientCompliance, modifier: Modifier = Modifier) {
    val overallColor = when {
        record.overallPercent >= 80 -> ZestioSuccess
        record.overallPercent >= 60 -> ZestioWarning
        else -> ZestioError
    }

    ZestioCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Name + overall
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = record.clientName,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.SemiBold, color = ZestioTextPrimary
                        )
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Whatshot,
                            contentDescription = null,
                            tint = ZestioWarning,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${record.streakDays}-day streak",
                            style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextSecondary)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${record.overallPercent}%",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold, color = overallColor
                        )
                    )
                    Text(
                        text = "this week",
                        style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint, fontSize = 10.sp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Heatmap row
            Text(
                text = "Weekly Heatmap",
                style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                record.weeklyRecords.forEach { day ->
                    DayHeatCell(day = day, modifier = Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Detailed row
            Text(
                text = "Daily Detail",
                style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
            )
            Spacer(modifier = Modifier.height(8.dp))
            record.weeklyRecords.filter { it.status != DayStatus.FUTURE }.forEach { day ->
                DayDetailRow(day = day)
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun DayHeatCell(day: DayCompliance, modifier: Modifier = Modifier) {
    val bgColor = when (day.status) {
        DayStatus.COMPLIANT -> ZestioSuccess.copy(alpha = 0.8f)
        DayStatus.PARTIAL -> ZestioWarning.copy(alpha = 0.7f)
        DayStatus.MISSED -> ZestioError.copy(alpha = 0.7f)
        DayStatus.FUTURE -> ZestioSurface
    }
    val shortDay = day.date.take(3)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            if (day.status != DayStatus.FUTURE) {
                Text(
                    text = "${day.compliancePercent}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White, fontWeight = FontWeight.Bold, fontSize = 9.sp
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = shortDay,
            style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint, fontSize = 9.sp)
        )
    }
}

@Composable
private fun DayDetailRow(day: DayCompliance) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val statusColor = when (day.status) {
            DayStatus.COMPLIANT -> ZestioSuccess
            DayStatus.PARTIAL -> ZestioWarning
            DayStatus.MISSED -> ZestioError
            DayStatus.FUTURE -> ZestioTextHint
        }
        Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(statusColor))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = day.date,
            style = MaterialTheme.typography.labelSmall.copy(
                color = ZestioTextSecondary, fontWeight = FontWeight.Medium
            ),
            modifier = Modifier.width(52.dp)
        )
        Text(
            text = "${day.mealsLogged}/${day.mealsPlanned} meals",
            style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint),
            modifier = Modifier.width(80.dp)
        )
        Text(
            text = "${day.caloriesConsumed}/${day.caloriesTarget} kcal",
            style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint),
            modifier = Modifier.width(100.dp)
        )
        Text(
            text = "💧×${day.waterGlasses}",
            style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
        )
    }
}
