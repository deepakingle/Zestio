package com.zestio.feature.trainee.healthconnect

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.health.connect.client.PermissionController
import androidx.hilt.navigation.compose.hiltViewModel
import com.zestio.core.health.model.DailyHealthSnapshot
import com.zestio.core.health.model.HEALTH_PERMISSIONS
import com.zestio.core.health.model.HealthConnectAvailability
import com.zestio.core.ui.components.ZestioCard
import com.zestio.core.ui.components.ZestioLoadingScreen
import com.zestio.core.ui.components.ZestioProgressRing
import com.zestio.core.ui.components.ZestioTopBar
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioCard
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioSecondary
import com.zestio.core.ui.theme.ZestioSuccess
import com.zestio.core.ui.theme.ZestioTertiary
import com.zestio.core.ui.theme.ZestioTextHint
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.core.ui.theme.ZestioWarning

@Composable
fun HealthConnectScreen(
    onBack: () -> Unit = {},
    viewModel: HealthConnectViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Android 14+ (API 34+): HC permissions are standard runtime permissions —
    // RequestMultiplePermissions is more reliable than the HC SDK contract for sideloaded apps.
    // Android 13 and below: must use HC SDK contract (standalone HC app).
    val androidPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { viewModel.checkStatus() }

    val hcPermissionLauncher = rememberLauncherForActivityResult(
        PermissionController.createRequestPermissionResultContract()
    ) { viewModel.checkStatus() }

    Scaffold(
        containerColor = ZestioBackground,
        topBar = {
            ZestioTopBar(title = "Health Connect", onBackClick = onBack)
        }
    ) { paddingValues ->
        AnimatedContent(
            targetState = uiState.isLoading,
            transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(200)) },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            label = "hc_content"
        ) { isLoading ->
            if (isLoading) {
                ZestioLoadingScreen()
            } else {
                when (uiState.availability) {
                    HealthConnectAvailability.NOT_SUPPORTED,
                    HealthConnectAvailability.NOT_INSTALLED -> NotAvailableScreen(uiState.availability)

                    HealthConnectAvailability.AVAILABLE -> {
                        if (!uiState.hasPermissions) {
                            PermissionRequestScreen(
                                missingPermissions = uiState.missingPermissions,
                                onGrantClick = {
                                    try {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                                            androidPermissionLauncher.launch(HEALTH_PERMISSIONS.toTypedArray())
                                        } else {
                                            hcPermissionLauncher.launch(HEALTH_PERMISSIONS)
                                        }
                                    } catch (_: ActivityNotFoundException) {
                                        openHealthConnectSettings(context)
                                    }
                                },
                                onOpenSettingsClick = { openHealthConnectSettings(context) }
                            )
                        } else {
                            HealthDashboard(snapshot = uiState.snapshot)
                        }
                    }
                }
            }
        }
    }
}

private fun openHealthConnectSettings(context: android.content.Context) {
    val intents = listOf(
        // Android 14+ (OS-integrated HC)
        Intent("android.health.connect.action.HEALTH_HOME_SETTINGS"),
        // Android ≤13 (standalone HC app)
        Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse("market://details?id=com.google.android.apps.healthdata")
        }
    )
    for (intent in intents) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try { context.startActivity(intent); return } catch (_: ActivityNotFoundException) { }
    }
}

// ─── Not available ────────────────────────────────────────────────────────────

@Composable
private fun NotAvailableScreen(availability: HealthConnectAvailability) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ZestioBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Text(text = "🏥", fontSize = 56.sp)
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = if (availability == HealthConnectAvailability.NOT_INSTALLED)
                    "Health Connect Not Installed"
                else "Device Not Supported",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = ZestioTextPrimary
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (availability == HealthConnectAvailability.NOT_INSTALLED)
                    "Install Health Connect from the Play Store to sync your fitness and nutrition data with Zestio."
                else "Health Connect requires Android 9+.",
                style = MaterialTheme.typography.bodyMedium.copy(color = ZestioTextSecondary),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            if (availability == HealthConnectAvailability.NOT_INSTALLED) {
                Spacer(modifier = Modifier.height(28.dp))
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            data = Uri.parse("market://details?id=com.google.android.apps.healthdata")
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        try {
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            // Fallback to browser if Play Store app not present
                            val browserIntent = Intent(Intent.ACTION_VIEW,
                                Uri.parse("https://play.google.com/store/apps/details?id=com.google.android.apps.healthdata"))
                            browserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(browserIntent)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ZestioPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Install Health Connect",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }
        }
    }
}

// ─── Permission request ───────────────────────────────────────────────────────

@Composable
private fun PermissionRequestScreen(
    missingPermissions: Set<String>,
    onGrantClick: () -> Unit,
    onOpenSettingsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ZestioBackground)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "🔗", fontSize = 56.sp)
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Connect Health Data",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = ZestioTextPrimary
            )
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Grant Zestio access to Health Connect — Google's unified fitness platform that automatically syncs data from Google Fit, Fitbit, and other apps.",
            style = MaterialTheme.typography.bodyMedium.copy(color = ZestioTextSecondary),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        androidx.compose.material3.Surface(
            shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
            color = ZestioSuccess.copy(alpha = 0.10f)
        ) {
            Text(
                text = "✅  Steps · Heart Rate · Sleep · Weight · Calories",
                style = MaterialTheme.typography.labelSmall.copy(color = ZestioSuccess),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onGrantClick,
            colors = ButtonDefaults.buttonColors(containerColor = ZestioPrimary),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "Grant Health Permissions",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onOpenSettingsClick,
            colors = ButtonDefaults.buttonColors(containerColor = ZestioCard),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "Open Health Connect Settings",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = ZestioTextSecondary
                )
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "${missingPermissions.size} permission(s) needed",
            style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
        )
    }
}

// ─── Health dashboard (permissions granted) ────────────────────────────────────

@Composable
private fun HealthDashboard(snapshot: DailyHealthSnapshot) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ZestioBackground),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            StepsCard(stepsToday = snapshot.stepsToday, stepsGoal = snapshot.stepsGoal)
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            HealthMetricsRow(snapshot = snapshot)
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            snapshot.sleepHours?.let { hours ->
                SleepCard(sleepHours = hours)
            }
        }

        item {
            snapshot.latestWeightKg?.let { weight ->
                Spacer(modifier = Modifier.height(16.dp))
                WeightCard(weightKg = weight)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StepsCard(stepsToday: Long, stepsGoal: Long) {
    ZestioCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Steps Today",
                style = MaterialTheme.typography.labelMedium.copy(color = ZestioTextSecondary)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val progress = if (stepsGoal > 0) (stepsToday.toFloat() / stepsGoal).coerceIn(0f, 1f) else 0f
                val animatedProgress by animateFloatAsState(
                    targetValue = progress,
                    animationSpec = tween(durationMillis = 900),
                    label = "steps_progress"
                )
                ZestioProgressRing(
                    progress = animatedProgress,
                    size = 110.dp,
                    strokeWidth = 10.dp,
                    color = ZestioSecondary,
                    value = formatSteps(stepsToday),
                    label = "steps"
                )
                Column {
                    Text(
                        text = formatSteps(stepsToday),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = ZestioTextPrimary,
                            fontSize = 32.sp
                        )
                    )
                    Text(
                        text = "/ ${formatSteps(stepsGoal)} goal",
                        style = MaterialTheme.typography.bodySmall.copy(color = ZestioTextSecondary)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .width(140.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = ZestioSecondary,
                        trackColor = ZestioSecondary.copy(alpha = 0.15f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${(progress * 100).toInt()}% of daily goal",
                        style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
                    )
                }
            }
        }
    }
}

@Composable
private fun HealthMetricsRow(snapshot: DailyHealthSnapshot) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HealthMetricCard(
            icon = Icons.Filled.Bolt,
            iconColor = ZestioWarning,
            label = "Calories",
            value = "${snapshot.caloriesBurned.toInt()} kcal",
            modifier = Modifier.weight(1f)
        )
        HealthMetricCard(
            icon = Icons.Filled.DirectionsRun,
            iconColor = ZestioSuccess,
            label = "Distance",
            value = "%.2f km".format(snapshot.distanceMeters / 1000.0),
            modifier = Modifier.weight(1f)
        )
        snapshot.heartRateAvgBpm?.let { hr ->
            HealthMetricCard(
                icon = Icons.Filled.Favorite,
                iconColor = ZestioTertiary,
                label = "Avg HR",
                value = "$hr bpm",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun HealthMetricCard(
    icon: ImageVector,
    iconColor: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    ZestioCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = ZestioTextPrimary
                )
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextSecondary)
            )
        }
    }
}

@Composable
private fun SleepCard(sleepHours: Double) {
    ZestioCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(ZestioPrimary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.NightsStay,
                    contentDescription = null,
                    tint = ZestioPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column {
                Text(
                    text = "Last Night's Sleep",
                    style = MaterialTheme.typography.labelMedium.copy(color = ZestioTextSecondary)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "%.1f hours".format(sleepHours),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = when {
                            sleepHours >= 7.0 -> ZestioSuccess
                            sleepHours >= 5.5 -> ZestioWarning
                            else -> ZestioTertiary
                        }
                    )
                )
                Text(
                    text = if (sleepHours >= 7.0) "Well rested ✅"
                    else if (sleepHours >= 5.5) "Could be better 😴"
                    else "Sleep debt ⚠️",
                    style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
                )
            }
        }
    }
}

@Composable
private fun WeightCard(weightKg: Double) {
    ZestioCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(ZestioSecondary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.MonitorWeight,
                    contentDescription = null,
                    tint = ZestioSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column {
                Text(
                    text = "Latest Weight",
                    style = MaterialTheme.typography.labelMedium.copy(color = ZestioTextSecondary)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "%.1f kg".format(weightKg),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = ZestioTextPrimary
                    )
                )
                Text(
                    text = "Synced from Health Connect",
                    style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
                )
            }
        }
    }
}

private fun formatSteps(steps: Long): String {
    return if (steps >= 1000) "${steps / 1000},${(steps % 1000).toString().padStart(3, '0')}" else steps.toString()
}
