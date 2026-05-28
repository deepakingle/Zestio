package com.zestio.feature.trainer.program

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zestio.core.ui.components.ZestioTopBar
import com.zestio.core.ui.theme.*
import com.zestio.feature.trainer.domain.ProgramDay
import com.zestio.feature.trainer.domain.ProgramExercise

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProgramScreen(
    programId: String,
    onBack: () -> Unit,
    viewModel: ProgramBuilderViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val program = uiState.programs.find { it.id == programId }

    var name by remember(program) { mutableStateOf(program?.name ?: "") }
    var goal by remember(program) { mutableStateOf(program?.goal ?: "") }
    var days by remember(program) { mutableStateOf(program?.days ?: emptyList()) }

    var showAddExerciseForDay by remember { mutableStateOf<Int?>(null) }
    var showAddDayDialog by remember { mutableStateOf(false) }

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

    // AddExercise dialog
    showAddExerciseForDay?.let { dayIndex ->
        AddExerciseDialog(
            onDismiss = { showAddExerciseForDay = null },
            onConfirm = { exercise ->
                val updatedDays = days.toMutableList()
                val oldDay = updatedDays[dayIndex]
                updatedDays[dayIndex] = oldDay.copy(exercises = oldDay.exercises + exercise)
                days = updatedDays
                showAddExerciseForDay = null
            }
        )
    }

    // AddDay dialog
    if (showAddDayDialog) {
        AddDayDialog(
            currentDayCount = days.size,
            onDismiss = { showAddDayDialog = false },
            onConfirm = { label, focus ->
                days = days + ProgramDay(dayLabel = label, focus = focus, exercises = emptyList())
                showAddDayDialog = false
            }
        )
    }

    Scaffold(
        containerColor = ZestioBackground,
        topBar = {
            ZestioTopBar(title = "Edit Program", onBackClick = onBack)
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 24.dp, top = 16.dp)
        ) {
            // Form fields
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Program Name") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors,
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = goal,
                        onValueChange = { goal = it },
                        label = { Text("Goal") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors,
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Training Days",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = ZestioTextPrimary
                        )
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Day cards
            itemsIndexed(days) { index, day ->
                EditDayCard(
                    day = day,
                    onAddExercise = { showAddExerciseForDay = index },
                    onRemoveExercise = { exerciseIndex ->
                        val updatedDays = days.toMutableList()
                        val oldDay = updatedDays[index]
                        val updatedExercises = oldDay.exercises.toMutableList().also { it.removeAt(exerciseIndex) }
                        updatedDays[index] = oldDay.copy(exercises = updatedExercises)
                        days = updatedDays
                    },
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 10.dp)
                )
            }

            // Add Training Day button
            item {
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = { showAddDayDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ZestioPrimary)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = ZestioPrimary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add Training Day", color = ZestioPrimary, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Save Changes button
            item {
                Button(
                    onClick = {
                        viewModel.updateProgram(programId, name, goal, days)
                        onBack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ZestioPrimary)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Save Changes", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun EditDayCard(
    day: ProgramDay,
    onAddExercise: () -> Unit,
    onRemoveExercise: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ZestioCard
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = day.dayLabel,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = ZestioTextPrimary
                        )
                    )
                    Text(
                        text = day.focus,
                        style = MaterialTheme.typography.labelMedium.copy(color = ZestioPrimary)
                    )
                }
                Text(
                    text = "${day.exercises.size} ex",
                    style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
                )
            }
            if (day.exercises.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                day.exercises.forEachIndexed { idx, ex ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ex.name,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = ZestioTextPrimary
                                )
                            )
                            Text(
                                text = "${ex.sets} sets × ${ex.repsOrDuration}  |  ${ex.restSeconds}s rest  |  ${ex.muscleGroup}",
                                style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
                            )
                        }
                        IconButton(
                            onClick = { onRemoveExercise(idx) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Remove",
                                tint = ZestioError,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            TextButton(
                onClick = onAddExercise,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = ZestioPrimary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add Exercise", color = ZestioPrimary, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun AddExerciseDialog(
    onDismiss: () -> Unit,
    onConfirm: (ProgramExercise) -> Unit
) {
    var exerciseName by remember { mutableStateOf("") }
    var sets by remember { mutableStateOf("3") }
    var repsOrDuration by remember { mutableStateOf("12 reps") }
    var restSeconds by remember { mutableStateOf("60") }
    var muscleGroup by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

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
                "Add Exercise",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = ZestioTextPrimary
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = exerciseName,
                    onValueChange = { exerciseName = it; error = null },
                    label = { Text("Exercise name *") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sets,
                        onValueChange = { sets = it },
                        label = { Text("Sets") },
                        modifier = Modifier.weight(1f),
                        colors = fieldColors,
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = repsOrDuration,
                        onValueChange = { repsOrDuration = it },
                        label = { Text("Reps/Duration") },
                        modifier = Modifier.weight(1f),
                        colors = fieldColors,
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = restSeconds,
                        onValueChange = { restSeconds = it },
                        label = { Text("Rest (sec)") },
                        modifier = Modifier.weight(1f),
                        colors = fieldColors,
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = muscleGroup,
                        onValueChange = { muscleGroup = it },
                        label = { Text("Muscle Group") },
                        modifier = Modifier.weight(1f),
                        colors = fieldColors,
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }
                if (error != null) {
                    Text(
                        text = error!!,
                        style = MaterialTheme.typography.labelSmall.copy(color = ZestioError)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (exerciseName.isBlank()) {
                    error = "Exercise name is required"
                    return@TextButton
                }
                val setsInt = sets.toIntOrNull() ?: 3
                val restInt = restSeconds.toIntOrNull() ?: 60
                onConfirm(
                    ProgramExercise(
                        name = exerciseName.trim(),
                        sets = setsInt,
                        repsOrDuration = repsOrDuration.trim().ifBlank { "12 reps" },
                        restSeconds = restInt,
                        muscleGroup = muscleGroup.trim()
                    )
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
private fun AddDayDialog(
    currentDayCount: Int,
    onDismiss: () -> Unit,
    onConfirm: (label: String, focus: String) -> Unit
) {
    var label by remember { mutableStateOf("Day ${currentDayCount + 1}") }
    var focus by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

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
                "Add Training Day",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = ZestioTextPrimary
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it; error = null },
                    label = { Text("Day Label") },
                    placeholder = { Text("e.g. Day 1") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = focus,
                    onValueChange = { focus = it; error = null },
                    label = { Text("Focus *") },
                    placeholder = { Text("e.g. Chest & Triceps") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                if (error != null) {
                    Text(
                        text = error!!,
                        style = MaterialTheme.typography.labelSmall.copy(color = ZestioError)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (focus.isBlank()) { error = "Focus is required"; return@TextButton }
                onConfirm(label.trim().ifBlank { "Day ${currentDayCount + 1}" }, focus.trim())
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
