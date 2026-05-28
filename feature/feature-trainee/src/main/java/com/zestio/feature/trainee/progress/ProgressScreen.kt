package com.zestio.feature.trainee.progress

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zestio.core.ui.components.ZestioCard as ZestioCardComponent
import com.zestio.core.ui.components.ZestioLoadingScreen
import com.zestio.core.ui.components.ZestioTopBar
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioBorder
import com.zestio.core.ui.theme.ZestioCard
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioSecondary
import com.zestio.core.ui.theme.ZestioSurface
import com.zestio.core.ui.theme.ZestioTertiary
import com.zestio.core.ui.theme.ZestioTextHint
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.core.ui.theme.ZestioTheme
import com.zestio.core.ui.theme.ZestioWarning
import com.zestio.feature.trainee.domain.BodyMeasurements
import com.zestio.feature.trainee.domain.ProgressData
import com.zestio.feature.trainee.domain.WeightEntry

@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showLogWeightDialog by remember { mutableStateOf(false) }
    var showLogMeasurementsDialog by remember { mutableStateOf(false) }

    if (uiState.isLoading) {
        ZestioLoadingScreen()
        return
    }

    if (showLogWeightDialog) {
        LogWeightDialog(
            onDismiss = { showLogWeightDialog = false },
            onConfirm = { weight ->
                viewModel.logWeight(weight)
                showLogWeightDialog = false
            }
        )
    }

    if (showLogMeasurementsDialog) {
        uiState.data?.let { data ->
            LogMeasurementsDialog(
                current = data.bodyMeasurements,
                onDismiss = { showLogMeasurementsDialog = false },
                onConfirm = { chest, waist, hips, leftArm, rightArm, leftThigh, rightThigh ->
                    viewModel.logMeasurements(chest, waist, hips, leftArm, rightArm, leftThigh, rightThigh)
                    showLogMeasurementsDialog = false
                }
            )
        }
    }

    Scaffold(
        containerColor = ZestioBackground,
        topBar = {
            ZestioTopBar(title = "My Progress")
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showLogWeightDialog = true },
                containerColor = ZestioPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Log Weight", tint = Color.White)
            }
        }
    ) { paddingValues ->
        uiState.data?.let { data ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ZestioBackground)
                    .padding(paddingValues),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    WeightSummaryCard(data = data)
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    WeightChartCard(entries = data.weeklyWeightLog)
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    StreakSection(
                        currentStreak = data.currentStreak,
                        longestStreak = data.longestStreak
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    StatsSection(
                        totalWorkouts = data.totalWorkoutsCompleted,
                        thisWeek = data.thisWeekWorkouts
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    BodyMeasurementsSection(
                        measurements = data.bodyMeasurements,
                        onUpdateMeasurements = { showLogMeasurementsDialog = true }
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun LogWeightDialog(
    onDismiss: () -> Unit,
    onConfirm: (Float) -> Unit
) {
    var weightText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ZestioSurface,
        title = {
            Text(
                "Log Weight",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = ZestioTextPrimary
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it; error = null },
                    label = { Text("Weight (kg)") },
                    placeholder = { Text("e.g. 74.5") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ZestioPrimary,
                        unfocusedBorderColor = ZestioBorder,
                        focusedLabelColor = ZestioPrimary,
                        unfocusedLabelColor = ZestioTextHint,
                        cursorColor = ZestioPrimary,
                        focusedTextColor = ZestioTextPrimary,
                        unfocusedTextColor = ZestioTextPrimary,
                        focusedContainerColor = ZestioSurface,
                        unfocusedContainerColor = ZestioSurface
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                if (error != null) {
                    Text(
                        text = error!!,
                        style = MaterialTheme.typography.labelSmall.copy(color = com.zestio.core.ui.theme.ZestioError)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val weight = weightText.toFloatOrNull()
                if (weight == null || weight <= 0f) {
                    error = "Enter a valid weight"
                    return@TextButton
                }
                onConfirm(weight)
            }) {
                Text("Save", color = ZestioPrimary, fontWeight = FontWeight.SemiBold)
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
private fun LogMeasurementsDialog(
    current: BodyMeasurements,
    onDismiss: () -> Unit,
    onConfirm: (chest: Float?, waist: Float?, hips: Float?, leftArm: Float?, rightArm: Float?, leftThigh: Float?, rightThigh: Float?) -> Unit
) {
    var chest by remember { mutableStateOf(current.chest?.toString() ?: "") }
    var waist by remember { mutableStateOf(current.waist?.toString() ?: "") }
    var hips by remember { mutableStateOf(current.hips?.toString() ?: "") }
    var leftArm by remember { mutableStateOf(current.leftArm?.toString() ?: "") }
    var rightArm by remember { mutableStateOf(current.rightArm?.toString() ?: "") }
    var leftThigh by remember { mutableStateOf(current.leftThigh?.toString() ?: "") }
    var rightThigh by remember { mutableStateOf(current.rightThigh?.toString() ?: "") }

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
                "Update Measurements",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = ZestioTextPrimary
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = chest,
                        onValueChange = { chest = it },
                        label = { Text("Chest (cm)") },
                        modifier = Modifier.weight(1f),
                        colors = fieldColors,
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    OutlinedTextField(
                        value = waist,
                        onValueChange = { waist = it },
                        label = { Text("Waist (cm)") },
                        modifier = Modifier.weight(1f),
                        colors = fieldColors,
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hips,
                        onValueChange = { hips = it },
                        label = { Text("Hips (cm)") },
                        modifier = Modifier.weight(1f),
                        colors = fieldColors,
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    OutlinedTextField(
                        value = leftArm,
                        onValueChange = { leftArm = it },
                        label = { Text("Left Arm (cm)") },
                        modifier = Modifier.weight(1f),
                        colors = fieldColors,
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = rightArm,
                        onValueChange = { rightArm = it },
                        label = { Text("Right Arm (cm)") },
                        modifier = Modifier.weight(1f),
                        colors = fieldColors,
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    OutlinedTextField(
                        value = leftThigh,
                        onValueChange = { leftThigh = it },
                        label = { Text("Left Thigh (cm)") },
                        modifier = Modifier.weight(1f),
                        colors = fieldColors,
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
                OutlinedTextField(
                    value = rightThigh,
                    onValueChange = { rightThigh = it },
                    label = { Text("Right Thigh (cm)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirm(
                    chest.toFloatOrNull(),
                    waist.toFloatOrNull(),
                    hips.toFloatOrNull(),
                    leftArm.toFloatOrNull(),
                    rightArm.toFloatOrNull(),
                    leftThigh.toFloatOrNull(),
                    rightThigh.toFloatOrNull()
                )
            }) {
                Text("Save", color = ZestioPrimary, fontWeight = FontWeight.SemiBold)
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
private fun WeightSummaryCard(data: ProgressData) {
    ZestioCardComponent(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Current Weight",
                style = MaterialTheme.typography.labelMedium.copy(color = ZestioTextSecondary)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${data.currentWeight}",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = ZestioTextPrimary
                    )
                )
                Text(
                    text = data.weightUnit,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = ZestioTextSecondary,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            val lostWeight = data.startWeight - data.currentWeight
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ZestioSecondary.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "↓ ${String.format("%.1f", lostWeight)} ${data.weightUnit} from start",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = ZestioSecondary,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ZestioTertiary.copy(alpha = 0.10f)
                ) {
                    Text(
                        text = "Target: ${data.targetWeight}${data.weightUnit}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = ZestioTertiary,
                            fontWeight = FontWeight.Medium
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WeightChartCard(entries: List<WeightEntry>) {
    ZestioCardComponent(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Weight This Week",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = ZestioTextPrimary
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            WeightLineChart(
                entries = entries,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            )
        }
    }
}

@Composable
private fun WeightLineChart(entries: List<WeightEntry>, modifier: Modifier = Modifier) {
    if (entries.isEmpty()) return

    val textMeasurer = rememberTextMeasurer()
    val primaryColor = ZestioPrimary
    val secondaryColor = ZestioSecondary
    val hintColor = ZestioTextHint
    val cardColor = ZestioCard

    Canvas(modifier = modifier) {
        val paddingLeft = 44.dp.toPx()
        val paddingRight = 12.dp.toPx()
        val paddingTop = 12.dp.toPx()
        val paddingBottom = 28.dp.toPx()

        val chartWidth = size.width - paddingLeft - paddingRight
        val chartHeight = size.height - paddingTop - paddingBottom

        val minWeight = entries.minOf { it.weight } - 0.5f
        val maxWeight = entries.maxOf { it.weight } + 0.5f
        val weightRange = maxWeight - minWeight

        fun xOf(index: Int): Float {
            return paddingLeft + (index.toFloat() / (entries.size - 1).coerceAtLeast(1)) * chartWidth
        }

        fun yOf(weight: Float): Float {
            val normalized = (weight - minWeight) / weightRange.coerceAtLeast(0.001f)
            return paddingTop + chartHeight * (1f - normalized)
        }

        // Draw grid lines
        val gridCount = 4
        for (i in 0..gridCount) {
            val y = paddingTop + chartHeight * (i.toFloat() / gridCount)
            drawLine(
                color = hintColor.copy(alpha = 0.15f),
                start = Offset(paddingLeft, y),
                end = Offset(size.width - paddingRight, y),
                strokeWidth = 1.dp.toPx()
            )
            // Y-axis label
            val weightVal = maxWeight - (weightRange * i.toFloat() / gridCount)
            val labelText = String.format("%.1f", weightVal)
            val measured = textMeasurer.measure(
                labelText,
                style = TextStyle(
                    color = hintColor,
                    fontSize = 9.sp
                )
            )
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(
                    x = paddingLeft - measured.size.width - 4.dp.toPx(),
                    y = y - measured.size.height / 2f
                )
            )
        }

        // Build path for gradient fill
        val fillPath = Path()
        fillPath.moveTo(xOf(0), paddingTop + chartHeight) // bottom-left
        entries.forEachIndexed { index, entry ->
            fillPath.lineTo(xOf(index), yOf(entry.weight))
        }
        fillPath.lineTo(xOf(entries.size - 1), paddingTop + chartHeight)
        fillPath.close()

        // Draw gradient fill under the line
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    primaryColor.copy(alpha = 0.35f),
                    primaryColor.copy(alpha = 0f)
                ),
                startY = paddingTop,
                endY = paddingTop + chartHeight
            )
        )

        // Build line path
        val linePath = Path()
        entries.forEachIndexed { index, entry ->
            if (index == 0) {
                linePath.moveTo(xOf(index), yOf(entry.weight))
            } else {
                val prevX = xOf(index - 1)
                val prevY = yOf(entries[index - 1].weight)
                val currX = xOf(index)
                val currY = yOf(entry.weight)
                val ctrlX = (prevX + currX) / 2f
                linePath.cubicTo(ctrlX, prevY, ctrlX, currY, currX, currY)
            }
        }

        // Draw line stroke
        drawPath(
            path = linePath,
            color = primaryColor,
            style = Stroke(
                width = 2.5.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Draw data points and x-axis labels
        entries.forEachIndexed { index, entry ->
            val cx = xOf(index)
            val cy = yOf(entry.weight)

            // Outer circle
            drawCircle(
                color = cardColor,
                radius = 5.dp.toPx(),
                center = Offset(cx, cy)
            )
            // Inner dot
            drawCircle(
                color = primaryColor,
                radius = 3.5.dp.toPx(),
                center = Offset(cx, cy)
            )

            // X-axis day label
            val dayLabel = textMeasurer.measure(
                entry.date,
                style = TextStyle(
                    color = hintColor,
                    fontSize = 9.sp
                )
            )
            drawText(
                textLayoutResult = dayLabel,
                topLeft = Offset(
                    x = cx - dayLabel.size.width / 2f,
                    y = paddingTop + chartHeight + 6.dp.toPx()
                )
            )
        }
    }
}

@Composable
private fun StreakSection(currentStreak: Int, longestStreak: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StreakCard(
            icon = Icons.Filled.LocalFireDepartment,
            iconTint = ZestioWarning,
            title = "Current Streak",
            value = "$currentStreak days",
            containerColor = ZestioWarning.copy(alpha = 0.08f),
            modifier = Modifier.weight(1f)
        )
        StreakCard(
            icon = Icons.Filled.EmojiEvents,
            iconTint = ZestioSecondary,
            title = "Best Streak",
            value = "$longestStreak days",
            containerColor = ZestioSecondary.copy(alpha = 0.08f),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StreakCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    value: String,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        modifier = modifier.height(100.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = ZestioTextPrimary
                    )
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextSecondary)
                )
            }
        }
    }
}

@Composable
private fun StatsSection(totalWorkouts: Int, thisWeek: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(
            label = "Total Workouts",
            value = "$totalWorkouts",
            color = ZestioPrimary,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "This Week",
            value = "$thisWeek",
            color = ZestioSecondary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    ZestioCardComponent(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = color,
                    fontSize = 36.sp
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
private fun BodyMeasurementsSection(
    measurements: BodyMeasurements,
    onUpdateMeasurements: () -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Body Measurements",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = ZestioTextPrimary
                )
            )
            TextButton(onClick = onUpdateMeasurements) {
                Text(
                    "Update",
                    color = ZestioPrimary,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        val items = buildList {
            measurements.chest?.let { add("Chest" to it) }
            measurements.waist?.let { add("Waist" to it) }
            measurements.hips?.let { add("Hips" to it) }
            measurements.leftArm?.let { add("Left Arm" to it) }
            measurements.rightArm?.let { add("Right Arm" to it) }
            measurements.leftThigh?.let { add("Left Thigh" to it) }
            measurements.rightThigh?.let { add("Right Thigh" to it) }
        }
        // Pair items into rows of 2
        items.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { (label, value) ->
                    MeasurementCard(
                        label = label,
                        value = value,
                        modifier = Modifier.weight(1f)
                    )
                }
                // If odd number, fill remaining space
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun MeasurementCard(label: String, value: Float, modifier: Modifier = Modifier) {
    ZestioCardComponent(modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = String.format("%.1f", value),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = ZestioTextPrimary
                )
            )
            Text(
                text = "cm",
                style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextSecondary)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0F)
@Composable
private fun ProgressScreenPreview() {
    ZestioTheme {
        ProgressScreen()
    }
}
