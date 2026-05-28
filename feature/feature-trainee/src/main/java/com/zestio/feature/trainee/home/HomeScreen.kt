package com.zestio.feature.trainee.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.WaterDrop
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zestio.core.ui.components.ZestioCard
import com.zestio.core.ui.components.ZestioGradientCard
import com.zestio.core.ui.components.ZestioLoadingScreen
import com.zestio.core.ui.components.ZestioProgressRing
import com.zestio.core.ui.components.ZestioTopBar
import com.zestio.core.ui.theme.GradientPrimarySecondary
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioSecondary
import com.zestio.core.ui.theme.ZestioTertiary
import com.zestio.core.ui.theme.ZestioTextHint
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.core.ui.theme.ZestioTheme
import com.zestio.core.ui.theme.ZestioWarning
import com.zestio.feature.trainee.domain.DailyNutrition
import com.zestio.feature.trainee.domain.WorkoutSummary

@Composable
fun HomeScreen(
    onStartWorkout: () -> Unit = {},
    onLogout: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is HomeEvent.LoggedOut -> onLogout()
            }
        }
    }

    if (uiState.isLoading) {
        ZestioLoadingScreen()
        return
    }

    Scaffold(
        containerColor = ZestioBackground,
        topBar = {
            ZestioTopBar(
                title = uiState.gymName,
                subtitle = "Member App",
                actions = {
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = "Notifications",
                            tint = ZestioTextSecondary
                        )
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(ZestioBackground)
                .padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            item {
                GreetingSection(
                    userName = uiState.userName,
                    streak = uiState.currentStreak
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                QuickStatsRow(
                    workout = uiState.todayWorkout,
                    nutrition = uiState.todayNutrition,
                    stepsToday = uiState.stepsToday,
                    stepsGoal = uiState.stepsGoal,
                    healthConnectAvailable = uiState.healthConnectAvailable
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
                SectionHeader(title = "Today's Workout", showChevron = true)
                Spacer(modifier = Modifier.height(12.dp))
                uiState.todayWorkout?.let { workout ->
                    WorkoutSummaryCard(workout = workout, onStartWorkout = onStartWorkout)
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
                SectionHeader(title = "Nutrition Summary", showChevron = true)
                Spacer(modifier = Modifier.height(12.dp))
                uiState.todayNutrition?.let { nutrition ->
                    NutritionSummarySection(nutrition = nutrition)
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
                uiState.todayNutrition?.let { nutrition ->
                    WaterTrackerCard(
                        waterMl = nutrition.waterMl,
                        targetWaterMl = nutrition.targetWaterMl
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun GreetingSection(userName: String, streak: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Text(
            text = "Good morning, $userName 👋",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = ZestioTextPrimary,
                fontSize = 24.sp
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(50),
            color = ZestioWarning.copy(alpha = 0.15f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.LocalFireDepartment,
                    contentDescription = null,
                    tint = ZestioWarning,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "🔥 $streak day streak",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = ZestioWarning,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }
}

@Composable
private fun QuickStatsRow(
    workout: WorkoutSummary?,
    nutrition: DailyNutrition?,
    stepsToday: Int,
    stepsGoal: Int,
    healthConnectAvailable: Boolean = false
) {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        workout?.let { w ->
            QuickStatCard(
                title = "Today's Workout",
                subtitle = "${w.completedSets}/${w.totalSets} sets",
                progress = if (w.totalSets > 0) w.completedSets.toFloat() / w.totalSets else 0f,
                progressColor = ZestioPrimary,
                actionLabel = "Start"
            )
        }

        nutrition?.let { n ->
            val calProgress =
                if (n.targetCalories > 0) n.consumedCalories.toFloat() / n.targetCalories else 0f
            QuickStatRingCard(
                title = "Calories",
                progress = calProgress,
                centerValue = "${n.consumedCalories}",
                centerLabel = "/ ${n.targetCalories} kcal",
                ringColor = ZestioTertiary
            )
        }

        val stepsProgress = if (stepsGoal > 0) stepsToday.toFloat() / stepsGoal else 0f
        QuickStatRingCard(
            title = if (healthConnectAvailable) "Steps 📡" else "Steps (sample)",
            progress = stepsProgress,
            centerValue = formatNumber(stepsToday),
            centerLabel = "/ ${formatNumber(stepsGoal)}",
            ringColor = ZestioSecondary
        )
    }
}

@Composable
private fun QuickStatCard(
    title: String,
    subtitle: String,
    progress: Float,
    progressColor: Color,
    actionLabel: String
) {
    ZestioCard(
        modifier = Modifier
            .width(200.dp)
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(color = ZestioTextSecondary)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = ZestioTextPrimary
                )
            )
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = progressColor,
                trackColor = progressColor.copy(alpha = 0.2f)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Brush.horizontalGradient(GradientPrimarySecondary)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }
}

@Composable
private fun QuickStatRingCard(
    title: String,
    progress: Float,
    centerValue: String,
    centerLabel: String,
    ringColor: Color
) {
    ZestioCard(
        modifier = Modifier
            .width(180.dp)
            .padding(vertical = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(color = ZestioTextSecondary)
            )
            Spacer(modifier = Modifier.height(8.dp))
            ZestioProgressRing(
                progress = progress,
                size = 90.dp,
                strokeWidth = 8.dp,
                color = ringColor,
                value = centerValue,
                label = centerLabel
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String, showChevron: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = ZestioTextPrimary
            )
        )
        if (showChevron) {
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = ZestioTextHint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun WorkoutSummaryCard(workout: WorkoutSummary, onStartWorkout: () -> Unit) {
    ZestioGradientCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        gradientColors = listOf(
            ZestioPrimary.copy(alpha = 0.85f),
            ZestioSecondary.copy(alpha = 0.65f)
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = workout.name,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                WorkoutStatChip(label = "Duration", value = "${workout.durationMinutes} min")
                WorkoutStatChip(label = "Exercises", value = "${workout.exerciseCount}")
                WorkoutStatChip(label = "Calories", value = "${workout.caloriesBurned} kcal")
            }
            Spacer(modifier = Modifier.height(16.dp))
            val setProgress =
                if (workout.totalSets > 0) workout.completedSets.toFloat() / workout.totalSets else 0f
            LinearProgressIndicator(
                progress = { setProgress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.3f)
            )
            Text(
                text = "${workout.completedSets}/${workout.totalSets} sets completed",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.White.copy(alpha = 0.8f)
                ),
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.25f))
                    .clickable(onClick = onStartWorkout),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Start Workout →",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }
        }
    }
}

@Composable
private fun WorkoutStatChip(label: String, value: String) {
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color.White.copy(alpha = 0.7f)
            )
        )
    }
}

@Composable
private fun NutritionSummarySection(nutrition: DailyNutrition) {
    ZestioCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MacroRingItem(
                    label = "Protein",
                    consumed = nutrition.consumedProtein,
                    target = nutrition.targetProtein,
                    unit = "g",
                    color = ZestioTertiary
                )
                MacroRingItem(
                    label = "Carbs",
                    consumed = nutrition.consumedCarbs,
                    target = nutrition.targetCarbs,
                    unit = "g",
                    color = ZestioSecondary
                )
                MacroRingItem(
                    label = "Fat",
                    consumed = nutrition.consumedFat,
                    target = nutrition.targetFat,
                    unit = "g",
                    color = ZestioWarning
                )
            }
        }
    }
}

@Composable
private fun MacroRingItem(
    label: String,
    consumed: Float,
    target: Float,
    unit: String,
    color: Color
) {
    val progress = if (target > 0f) (consumed / target).coerceIn(0f, 1f) else 0f
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ZestioProgressRing(
            progress = progress,
            size = 80.dp,
            strokeWidth = 7.dp,
            color = color,
            value = "${consumed.toInt()}",
            label = unit
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextSecondary)
        )
        Text(
            text = "/ ${target.toInt()}$unit",
            style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
        )
    }
}

@Composable
private fun WaterTrackerCard(waterMl: Int, targetWaterMl: Int) {
    ZestioCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.WaterDrop,
                        contentDescription = null,
                        tint = ZestioSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Water Intake",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = ZestioTextPrimary
                        )
                    )
                }
                Text(
                    text = "${waterMl}ml / ${targetWaterMl}ml",
                    style = MaterialTheme.typography.labelMedium.copy(color = ZestioTextSecondary)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            val waterProgress =
                if (targetWaterMl > 0) (waterMl.toFloat() / targetWaterMl).coerceIn(0f, 1f) else 0f
            LinearProgressIndicator(
                progress = { waterProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = ZestioSecondary,
                trackColor = ZestioSecondary.copy(alpha = 0.15f)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${(waterProgress * 100).toInt()}% of daily goal",
                style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
            )
        }
    }
}

private fun formatNumber(n: Int): String {
    return if (n >= 1000) "${n / 1000},${(n % 1000).toString().padStart(3, '0')}" else n.toString()
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0F)
@Composable
private fun HomeScreenPreview() {
    ZestioTheme {
        HomeScreen()
    }
}
