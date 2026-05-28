package com.zestio.feature.trainee.meal

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zestio.core.ui.components.ZestioCard
import com.zestio.core.ui.components.ZestioLoadingScreen
import com.zestio.core.ui.components.ZestioProgressRing
import com.zestio.core.ui.components.ZestioTopBar
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioBorder
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioSecondary
import com.zestio.core.ui.theme.ZestioSurface
import com.zestio.core.ui.theme.ZestioTertiary
import com.zestio.core.ui.theme.ZestioTextHint
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.core.ui.theme.ZestioTheme
import com.zestio.core.ui.theme.ZestioWarning
import com.zestio.feature.trainee.domain.DailyNutrition
import com.zestio.feature.trainee.domain.Meal
import com.zestio.feature.trainee.domain.MealType

@Composable
fun MealLoggerScreen(
    viewModel: MealViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Dialog state
    var showAddDialog by remember { mutableStateOf(false) }
    var dialogMealType by remember { mutableStateOf(MealType.BREAKFAST) }

    if (uiState.isLoading) {
        ZestioLoadingScreen()
        return
    }

    if (showAddDialog) {
        AddFoodDialog(
            mealType = dialogMealType,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, calories, protein, carbs, fat ->
                viewModel.addMeal(dialogMealType, name, calories, protein, carbs, fat)
                showAddDialog = false
            }
        )
    }

    Scaffold(
        containerColor = ZestioBackground,
        topBar = {
            ZestioTopBar(
                title = "Nutrition Log",
                subtitle = "Today, May 25"
            )
        }
    ) { paddingValues ->
        uiState.nutrition?.let { nutrition ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ZestioBackground)
                    .padding(paddingValues),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                // Daily macro summary
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    DailyMacroSummaryCard(nutrition = nutrition)
                }

                // Water tracker
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    WaterTrackerCard(
                        waterMl = nutrition.waterMl,
                        targetWaterMl = nutrition.targetWaterMl,
                        onAddWater = { viewModel.addWater(250) }
                    )
                }

                // Meal sections
                MealType.entries.forEach { mealType ->
                    val mealsForType = nutrition.meals.filter { it.type == mealType }
                    val totalCalories = mealsForType.sumOf { it.calories }

                    item {
                        Spacer(modifier = Modifier.height(20.dp))
                        MealSectionHeader(
                            mealType = mealType,
                            totalCalories = totalCalories
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    if (mealsForType.isEmpty()) {
                        item {
                            EmptyMealCard(
                                mealType = mealType,
                                onClick = {
                                    dialogMealType = mealType
                                    showAddDialog = true
                                }
                            )
                        }
                    } else {
                        items(mealsForType) { meal ->
                            MealItemCard(meal = meal)
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        item {
                            AddFoodButton(
                                mealType = mealType,
                                onClick = {
                                    dialogMealType = mealType
                                    showAddDialog = true
                                }
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun AddFoodDialog(
    mealType: MealType,
    onDismiss: () -> Unit,
    onConfirm: (name: String, calories: Int, protein: Float, carbs: Float, fat: Float) -> Unit
) {
    var foodName by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val mealLabel = mealType.name.lowercase().replaceFirstChar { it.uppercase() }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ZestioPrimary,
        unfocusedBorderColor = ZestioBorder,
        focusedLabelColor = ZestioPrimary,
        unfocusedLabelColor = ZestioTextHint,
        cursorColor = ZestioPrimary,
        focusedTextColor = ZestioTextPrimary,
        unfocusedTextColor = ZestioTextPrimary,
        focusedContainerColor = ZestioSurface,
        unfocusedContainerColor = ZestioSurface
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ZestioSurface,
        title = {
            Text(
                text = "Add to $mealLabel",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = ZestioTextPrimary
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = foodName,
                    onValueChange = { foodName = it; error = null },
                    label = { Text("Food name *") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = calories,
                    onValueChange = { calories = it; error = null },
                    label = { Text("Calories (kcal) *") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = protein,
                        onValueChange = { protein = it },
                        label = { Text("Protein (g)") },
                        modifier = Modifier.weight(1f),
                        colors = fieldColors,
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = it },
                        label = { Text("Carbs (g)") },
                        modifier = Modifier.weight(1f),
                        colors = fieldColors,
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it },
                        label = { Text("Fat (g)") },
                        modifier = Modifier.weight(1f),
                        colors = fieldColors,
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
                if (error != null) {
                    Text(
                        text = error!!,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = com.zestio.core.ui.theme.ZestioError
                        )
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (foodName.isBlank()) { error = "Food name is required"; return@TextButton }
                val cal = calories.toIntOrNull()
                if (cal == null || cal <= 0) { error = "Enter valid calories"; return@TextButton }
                onConfirm(
                    foodName.trim(),
                    cal,
                    protein.toFloatOrNull() ?: 0f,
                    carbs.toFloatOrNull() ?: 0f,
                    fat.toFloatOrNull() ?: 0f
                )
            }) {
                Text("Add", color = ZestioPrimary, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = ZestioTextSecondary)
            }
        }
    )
}

@Composable
private fun DailyMacroSummaryCard(nutrition: DailyNutrition) {
    ZestioCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Daily Summary",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = ZestioTextPrimary
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MacroProgressItem(
                    label = "Calories",
                    consumed = nutrition.consumedCalories.toFloat(),
                    target = nutrition.targetCalories.toFloat(),
                    unit = "kcal",
                    color = ZestioTertiary,
                    ringSize = 85.dp
                )
                MacroProgressItem(
                    label = "Protein",
                    consumed = nutrition.consumedProtein,
                    target = nutrition.targetProtein,
                    unit = "g",
                    color = ZestioPrimary,
                    ringSize = 72.dp
                )
                MacroProgressItem(
                    label = "Carbs",
                    consumed = nutrition.consumedCarbs,
                    target = nutrition.targetCarbs,
                    unit = "g",
                    color = ZestioSecondary,
                    ringSize = 72.dp
                )
                MacroProgressItem(
                    label = "Fat",
                    consumed = nutrition.consumedFat,
                    target = nutrition.targetFat,
                    unit = "g",
                    color = ZestioWarning,
                    ringSize = 72.dp
                )
            }
        }
    }
}

@Composable
private fun MacroProgressItem(
    label: String,
    consumed: Float,
    target: Float,
    unit: String,
    color: Color,
    ringSize: Dp
) {
    val progress = if (target > 0f) (consumed / target).coerceIn(0f, 1f) else 0f
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ZestioProgressRing(
            progress = progress,
            size = ringSize,
            strokeWidth = 7.dp,
            color = color,
            value = "${consumed.toInt()}",
            label = unit
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = ZestioTextSecondary,
                fontWeight = FontWeight.SemiBold
            )
        )
        Text(
            text = "/ ${target.toInt()}$unit",
            style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
        )
    }
}

@Composable
private fun WaterTrackerCard(waterMl: Int, targetWaterMl: Int, onAddWater: () -> Unit = {}) {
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
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Water",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = ZestioTextPrimary
                        )
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${waterMl}ml / ${targetWaterMl}ml",
                        style = MaterialTheme.typography.labelMedium.copy(color = ZestioTextSecondary)
                    )
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(ZestioSecondary.copy(alpha = 0.15f))
                            .clickable(onClick = onAddWater),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Add 250ml water",
                            tint = ZestioSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            val progress =
                if (targetWaterMl > 0) (waterMl.toFloat() / targetWaterMl).coerceIn(0f, 1f) else 0f
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = ZestioSecondary,
                trackColor = ZestioSecondary.copy(alpha = 0.15f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${(progress * 100).toInt()}% of ${targetWaterMl}ml goal",
                    style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
                )
                Text(
                    text = "Tap + to add 250ml",
                    style = MaterialTheme.typography.labelSmall.copy(color = ZestioSecondary)
                )
            }
        }
    }
}

@Composable
private fun MealSectionHeader(mealType: MealType, totalCalories: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = mealTypeEmoji(mealType),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = mealType.name.lowercase()
                    .replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = ZestioTextPrimary
                )
            )
        }
        if (totalCalories > 0) {
            Surface(
                shape = RoundedCornerShape(50),
                color = ZestioPrimary.copy(alpha = 0.12f)
            ) {
                Text(
                    text = "$totalCalories kcal",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = ZestioPrimary,
                        fontWeight = FontWeight.SemiBold
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun MealItemCard(meal: Meal) {
    ZestioCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = meal.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = ZestioTextPrimary
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = meal.timeLogged,
                        style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
                    )
                }
                Text(
                    text = "${meal.calories} kcal",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = ZestioTertiary
                    )
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = ZestioBorder.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MacroChip(label = "P", value = "${meal.protein.toInt()}g", color = ZestioPrimary)
                MacroChip(label = "C", value = "${meal.carbs.toInt()}g", color = ZestioSecondary)
                MacroChip(label = "F", value = "${meal.fat.toInt()}g", color = ZestioWarning)
            }
        }
    }
}

@Composable
private fun MacroChip(label: String, value: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = "$label: $value",
            style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextSecondary)
        )
    }
}

@Composable
private fun EmptyMealCard(mealType: MealType, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(72.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = 1.dp,
                color = ZestioBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .background(ZestioSurface.copy(alpha = 0.5f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                tint = ZestioTextHint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Log ${
                    mealType.name.lowercase()
                        .replaceFirstChar { it.uppercase() }
                }",
                style = MaterialTheme.typography.bodyMedium.copy(color = ZestioTextHint)
            )
        }
    }
}

@Composable
private fun AddFoodButton(mealType: MealType, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(ZestioPrimary.copy(alpha = 0.08f))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = null,
            tint = ZestioPrimary,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = "Add food to ${
                mealType.name.lowercase()
                    .replaceFirstChar { it.uppercase() }
            }",
            style = MaterialTheme.typography.labelMedium.copy(
                color = ZestioPrimary,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

private fun mealTypeEmoji(mealType: MealType): String = when (mealType) {
    MealType.BREAKFAST -> "🌅"
    MealType.LUNCH -> "🥗"
    MealType.DINNER -> "🍽️"
    MealType.SNACK -> "🍎"
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0F)
@Composable
private fun MealLoggerScreenPreview() {
    ZestioTheme {
        MealLoggerScreen()
    }
}
