package com.zestio.feature.owner.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.zestio.core.data.repository.GymBranding
import com.zestio.core.ui.components.ZestioCard as ZestioCardComponent
import com.zestio.core.ui.components.ZestioLoadingScreen
import com.zestio.core.ui.components.ZestioProgressRing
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
import com.zestio.core.ui.theme.ZestioTheme
import com.zestio.core.ui.theme.ZestioWarning
import com.zestio.feature.owner.data.OwnerMockData
import com.zestio.feature.owner.domain.ActivityItem
import com.zestio.feature.owner.domain.ActivityType
import com.zestio.feature.owner.domain.CheckedInMember
import com.zestio.feature.owner.domain.GymKpis
import com.zestio.feature.owner.domain.OwnerDashboardData
import com.zestio.feature.owner.domain.RevenueEntry

@Composable
fun DashboardScreen(
    onLogout: () -> Unit = {},
    onAtRiskClick: () -> Unit = {},
    onBrandingClick: () -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is DashboardEvent.LoggedOut -> onLogout()
                is DashboardEvent.NavigateToBranding -> onBrandingClick()
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text(
                    "Logout",
                    style = MaterialTheme.typography.titleMedium.copy(color = ZestioTextPrimary)
                )
            },
            text = {
                Text(
                    "Are you sure you want to logout?",
                    style = MaterialTheme.typography.bodyMedium.copy(color = ZestioTextSecondary)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    viewModel.logout()
                }) {
                    Text("Logout", color = ZestioError)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = ZestioTextSecondary)
                }
            },
            containerColor = ZestioSurface
        )
    }

    if (uiState.isLoading) {
        ZestioLoadingScreen()
        return
    }

    val data = uiState.data ?: return

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ZestioBackground),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // ── Header ─────────────────────────────────────────────────────────
        item {
            DashboardHeader(
                gymBranding = uiState.gymBranding,
                onLogoutClick = { showLogoutDialog = true },
                onBrandingClick = { viewModel.navigateToBranding() }
            )
        }

        // ── KPI Cards Row ──────────────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(16.dp))
            KpiCardsRow(kpis = data.kpis, onAtRiskClick = onAtRiskClick)
        }

        // ── Floor Occupancy ────────────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(16.dp))
            FloorOccupancyCard(
                todayCheckins = data.todayCheckins,
                currentOccupancy = data.currentOccupancy,
                floorCapacity = data.floorCapacity,
                checkedInMembers = data.checkedInMembers,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // ── Revenue Chart ──────────────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(16.dp))
            RevenueChartCard(
                entries = data.revenueChart,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // ── Recent Activity ────────────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Recent Activity",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = ZestioTextPrimary
                ),
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(data.recentActivity) { activity ->
            ActivityRow(activity = activity)
            if (activity != data.recentActivity.last()) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = ZestioBorder,
                    thickness = 0.5.dp
                )
            }
        }
    }
}

// ─── Header ──────────────────────────────────────────────────────────────────
@Composable
private fun DashboardHeader(
    gymBranding: GymBranding,
    onLogoutClick: () -> Unit,
    onBrandingClick: () -> Unit
) {
    val brandColor = remember(gymBranding.brandColorHex) {
        runCatching { Color(android.graphics.Color.parseColor(gymBranding.brandColorHex)) }
            .getOrDefault(ZestioPrimary)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ZestioSurface)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Gym logo circle — shows uploaded image or a fallback initials badge
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(brandColor.copy(alpha = 0.18f))
                .border(1.5.dp, brandColor.copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (gymBranding.logoUri != null) {
                AsyncImage(
                    model = java.io.File(gymBranding.logoUri),
                    contentDescription = "Gym logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            } else {
                // Initials fallback — first letter of gym name
                Text(
                    text = gymBranding.gymName.firstOrNull()?.uppercaseChar()?.toString() ?: "G",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = brandColor
                    )
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = gymBranding.gymName,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = ZestioTextPrimary
                )
            )
            if (gymBranding.tagline.isNotBlank()) {
                Text(
                    text = gymBranding.tagline,
                    style = MaterialTheme.typography.bodySmall.copy(color = brandColor)
                )
            }
        }
        // Branding settings gear
        IconButton(onClick = onBrandingClick) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Branding Settings",
                tint = ZestioTextSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
        IconButton(onClick = {}) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = "Notifications",
                tint = ZestioTextSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
        IconButton(onClick = onLogoutClick) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Logout,
                contentDescription = "Logout",
                tint = ZestioTextSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

// ─── KPI Cards ────────────────────────────────────────────────────────────────
@Composable
private fun KpiCardsRow(kpis: GymKpis, onAtRiskClick: () -> Unit = {}) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            KpiCard(
                emoji = "💳",
                value = "${kpis.activeMembers}",
                changeText = "+${kpis.activeMembersChange}% vs last month",
                label = "Active Members",
                changePositive = true
            )
        }
        item {
            KpiCard(
                emoji = "💰",
                value = "₹${formatRevenue(kpis.mrr)}",
                changeText = "+${kpis.mrrChange}%",
                label = "Monthly Revenue",
                changePositive = true
            )
        }
        item {
            KpiCard(
                emoji = "⚠️",
                value = "${kpis.churnRisk}",
                changeText = "Tap to view →",
                label = "At-Risk Members",
                changePositive = false,
                onClick = onAtRiskClick
            )
        }
        item {
            KpiCard(
                emoji = "🆕",
                value = "${kpis.newMembersThisMonth}",
                changeText = "This Month",
                label = "New Members",
                changePositive = true
            )
        }
    }
}

@Composable
private fun KpiCard(
    emoji: String,
    value: String,
    changeText: String,
    label: String,
    changePositive: Boolean,
    onClick: (() -> Unit)? = null
) {
    val clickModifier = if (onClick != null) Modifier.clickable { onClick() } else Modifier
    ZestioCardComponent(
        modifier = Modifier
            .width(160.dp)
            .height(120.dp)
            .then(clickModifier)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = emoji, fontSize = 20.sp)
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = ZestioTextPrimary
                )
            )
            Text(
                text = changeText,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (changePositive) ZestioSuccess else ZestioWarning
                )
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = ZestioTextSecondary
                )
            )
        }
    }
}

// ─── Floor Occupancy ─────────────────────────────────────────────────────────
@Composable
private fun FloorOccupancyCard(
    todayCheckins: Int,
    currentOccupancy: Int,
    floorCapacity: Int,
    checkedInMembers: List<CheckedInMember> = emptyList(),
    modifier: Modifier = Modifier
) {
    val occupancyFraction = currentOccupancy.toFloat() / floorCapacity.toFloat()
    val barColor = when {
        occupancyFraction < 0.5f -> ZestioSuccess
        occupancyFraction < 0.8f -> ZestioWarning
        else -> ZestioError
    }
    var showMemberList by remember { mutableStateOf(false) }

    ZestioCardComponent(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Live Occupancy",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = ZestioTextPrimary
                )
            )
            Text(
                text = "Today's check-ins: $todayCheckins",
                style = MaterialTheme.typography.bodySmall.copy(color = ZestioTextSecondary)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ZestioProgressRing(
                    progress = occupancyFraction,
                    size = 100.dp,
                    strokeWidth = 10.dp,
                    color = barColor,
                    value = "$currentOccupancy / $floorCapacity",
                    label = "Current / Capacity",
                    modifier = Modifier.size(100.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Current / Capacity",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = ZestioTextSecondary
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    // Linear occupancy bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(ZestioCard)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(occupancyFraction)
                                .height(12.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(ZestioSuccess, ZestioWarning, ZestioError),
                                        startX = 0f,
                                        endX = Float.POSITIVE_INFINITY
                                    )
                                )
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${(occupancyFraction * 100).toInt()}% full",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = barColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${floorCapacity - currentOccupancy} spots available",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = ZestioTextHint
                        )
                    )
                }
            }

            // Expand/collapse members list
            if (checkedInMembers.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showMemberList = !showMemberList }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Currently on floor (${checkedInMembers.size})",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = ZestioSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Icon(
                        imageVector = if (showMemberList) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = ZestioSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                AnimatedVisibility(
                    visible = showMemberList,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(8.dp))
                        checkedInMembers.forEach { member ->
                            CheckedInMemberRow(member = member)
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckedInMemberRow(member: CheckedInMember) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(ZestioSuccess.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = member.initials,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = ZestioSuccess
                )
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = member.name,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium,
                    color = ZestioTextPrimary
                )
            )
            Text(
                text = member.planName,
                style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
            )
        }
        Text(
            text = member.checkedInAt,
            style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
        )
    }
}

// ─── Revenue Chart ────────────────────────────────────────────────────────────
@Composable
private fun RevenueChartCard(
    entries: List<RevenueEntry>,
    modifier: Modifier = Modifier
) {
    ZestioCardComponent(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Revenue (₹)",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = ZestioTextPrimary
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            if (entries.isNotEmpty()) {
                val maxAmount = entries.maxOf { it.amount }
                val barColor1 = ZestioPrimary
                val barColor2 = ZestioSecondary
                val gridLineColor = ZestioBorder
                val labelColor = ZestioTextSecondary
                val amountLabelColor = ZestioTextHint

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    drawRevenueChart(
                        entries = entries,
                        maxAmount = maxAmount,
                        barColor1 = barColor1,
                        barColor2 = barColor2,
                        gridLineColor = gridLineColor
                    )
                }
                // Month labels row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    entries.forEach { entry ->
                        Text(
                            text = entry.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = labelColor,
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawRevenueChart(
    entries: List<RevenueEntry>,
    maxAmount: Float,
    barColor1: Color,
    barColor2: Color,
    gridLineColor: Color
) {
    val totalWidth = size.width
    val totalHeight = size.height
    val barCount = entries.size
    val barWidth = totalWidth / (barCount * 2f)
    val chartHeight = totalHeight - 20.dp.toPx()
    val gridLines = 4

    // Draw horizontal grid lines
    for (i in 0..gridLines) {
        val y = chartHeight - (chartHeight * i / gridLines)
        drawLine(
            color = gridLineColor,
            start = Offset(0f, y),
            end = Offset(totalWidth, y),
            strokeWidth = 1.dp.toPx()
        )
    }

    // Draw bars
    entries.forEachIndexed { index, entry ->
        val barHeight = if (maxAmount > 0) (entry.amount / maxAmount) * chartHeight else 0f
        val xCenter = (index + 0.5f) * (totalWidth / barCount)
        val left = xCenter - barWidth / 2f
        val top = chartHeight - barHeight

        // Gradient bar
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(barColor2, barColor1),
                startY = top,
                endY = chartHeight
            ),
            topLeft = Offset(left, top),
            size = Size(barWidth, barHeight),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )

        // (amount labels are rendered as Compose Text in the Row overlay below the Canvas)
    }
}

// ─── Activity Row ────────────────────────────────────────────────────────────
@Composable
private fun ActivityRow(activity: ActivityItem) {
    val (iconColor, iconEmoji) = when (activity.type) {
        ActivityType.CHECK_IN -> ZestioSuccess to "✅"
        ActivityType.NEW_MEMBER -> ZestioSecondary to "🆕"
        ActivityType.RENEWAL -> ZestioPrimary to "🔄"
        ActivityType.PAYMENT -> ZestioWarning to "💳"
        ActivityType.CANCELLATION -> ZestioError to "❌"
        ActivityType.EXPIRY -> ZestioWarning to "⏰"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon circle
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = iconEmoji, fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = activity.memberName,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = ZestioTextPrimary
                )
            )
            Text(
                text = activity.detail,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = ZestioTextSecondary
                )
            )
        }
        Text(
            text = activity.timeAgo,
            style = MaterialTheme.typography.labelSmall.copy(
                color = ZestioTextHint
            )
        )
    }
}

// ─── Helpers ─────────────────────────────────────────────────────────────────
private fun formatRevenue(amount: Float): String {
    return when {
        amount >= 100000 -> "${String.format("%.2f", amount / 100000)}L"
        amount >= 1000 -> "${String.format("%.1f", amount / 1000)}K"
        else -> "${amount.toInt()}"
    }
}

private fun formatRevenueShort(amount: Float): String {
    return when {
        amount >= 100000 -> "${String.format("%.1f", amount / 100000)}L"
        amount >= 1000 -> "${(amount / 1000).toInt()}K"
        else -> "${amount.toInt()}"
    }
}

// ─── Preview ─────────────────────────────────────────────────────────────────
@Preview(showBackground = true, backgroundColor = 0xFF0A0A0F)
@Composable
private fun DashboardScreenPreview() {
    ZestioTheme {
        val data = OwnerMockData.dashboard
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(ZestioBackground),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item { DashboardHeader(gymBranding = GymBranding(gymName = data.gymName), onLogoutClick = {}, onBrandingClick = {}) }
            item {
                Spacer(modifier = Modifier.height(16.dp))
                KpiCardsRow(kpis = data.kpis)
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
                FloorOccupancyCard(
                    todayCheckins = data.todayCheckins,
                    currentOccupancy = data.currentOccupancy,
                    floorCapacity = data.floorCapacity,
                    checkedInMembers = data.checkedInMembers,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
                RevenueChartCard(
                    entries = data.revenueChart,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Recent Activity",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = ZestioTextPrimary
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            items(data.recentActivity) { activity ->
                ActivityRow(activity = activity)
                if (activity != data.recentActivity.last()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = ZestioBorder,
                        thickness = 0.5.dp
                    )
                }
            }
        }
    }
}
