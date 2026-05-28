package com.zestio.feature.dietitian.mealplan

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zestio.core.ui.components.ZestioCard
import com.zestio.core.ui.components.ZestioLoadingScreen
import com.zestio.core.ui.components.ZestioTopBar
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioBorder
import com.zestio.core.ui.theme.ZestioSecondary
import com.zestio.core.ui.theme.ZestioSurface
import com.zestio.core.ui.theme.ZestioTextHint
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.core.ui.theme.ZestioWarning
import com.zestio.feature.dietitian.domain.MealPlan
import com.zestio.feature.dietitian.domain.PlannedMeal

@Composable
fun MealPlanScreen(
    viewModel: MealPlanViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = ZestioBackground,
        topBar = { ZestioTopBar(title = "Meal Plans") },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* TODO Phase 4 */ },
                containerColor = ZestioSecondary
            ) {
                Icon(Icons.Default.Add, contentDescription = "New Plan", tint = Color.Black)
            }
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            ZestioLoadingScreen(modifier = Modifier.padding(paddingValues))
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = PaddingValues(bottom = 88.dp, top = 12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MacroSummaryCard("${uiState.plans.size}", "Plans", ZestioSecondary, Modifier.weight(1f))
                    MacroSummaryCard(
                        "${uiState.plans.sumOf { it.assignedCount }}", "Assigned", ZestioWarning, Modifier.weight(1f)
                    )
                    MacroSummaryCard(
                        "${uiState.plans.firstOrNull()?.totalCalories ?: 0}", "Avg kcal", Color(0xFF4CAF50), Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            items(uiState.plans) { plan ->
                MealPlanCard(
                    plan = plan,
                    isExpanded = uiState.selectedPlanId == plan.id,
                    selectedDayIndex = if (uiState.selectedPlanId == plan.id) uiState.selectedDayIndex else 0,
                    onToggle = { viewModel.selectPlan(if (uiState.selectedPlanId == plan.id) null else plan.id) },
                    onDaySelect = viewModel::selectDay,
                    modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun MacroSummaryCard(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    ZestioCard(modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = color)
            )
            Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint))
        }
    }
}

@Composable
private fun MealPlanCard(
    plan: MealPlan,
    isExpanded: Boolean,
    selectedDayIndex: Int,
    onToggle: () -> Unit,
    onDaySelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    ZestioCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = plan.name,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.SemiBold, color = ZestioTextPrimary
                        )
                    )
                    Text(
                        text = plan.goal,
                        style = MaterialTheme.typography.bodySmall.copy(color = ZestioTextSecondary)
                    )
                }
                Text(
                    text = "${plan.assignedCount} clients",
                    style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = ZestioTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Macro row
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MacroChip("${plan.totalCalories} kcal", ZestioSecondary)
                MacroChip("P ${plan.proteinG}g", Color(0xFF4CAF50))
                MacroChip("C ${plan.carbsG}g", ZestioWarning)
                MacroChip("F ${plan.fatG}g", Color(0xFFFF6B6B))
            }

            // Expandable day view
            AnimatedVisibility(visible = isExpanded, enter = expandVertically(), exit = shrinkVertically()) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(ZestioBorder))
                    Spacer(modifier = Modifier.height(12.dp))

                    // Day selector
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        plan.days.forEachIndexed { index, day ->
                            DayChip(
                                label = day.dayLabel,
                                selected = selectedDayIndex == index,
                                onClick = { onDaySelect(index) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Meals for selected day
                    if (plan.days.isNotEmpty()) {
                        val day = plan.days[selectedDayIndex.coerceIn(0, plan.days.lastIndex)]
                        day.meals.forEach { meal ->
                            MealBlock(meal = meal)
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroChip(label: String, color: Color) {
    Surface(shape = RoundedCornerShape(8.dp), color = color.copy(alpha = 0.12f)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = color, fontWeight = FontWeight.SemiBold),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun DayChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (selected) ZestioSecondary.copy(alpha = 0.2f) else ZestioSurface,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (selected) ZestioSecondary else ZestioTextSecondary,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            ),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun MealBlock(meal: PlannedMeal) {
    Surface(shape = RoundedCornerShape(8.dp), color = ZestioSurface) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = meal.mealType,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold, color = ZestioSecondary
                    )
                )
                Text(
                    text = meal.time,
                    style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            val totalCal = meal.items.sumOf { it.calories }
            val totalProtein = meal.items.sumOf { it.proteinG.toDouble() }.toFloat()
            Text(
                text = "${totalCal} kcal · ${totalProtein.toInt()}g protein",
                style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextSecondary)
            )
            Spacer(modifier = Modifier.height(4.dp))
            meal.items.forEach { item ->
                Text(
                    text = "• ${item.name}  (${item.quantity})",
                    style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
                )
            }
        }
    }
}
