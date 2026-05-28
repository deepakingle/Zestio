package com.zestio.feature.trainer.program

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zestio.core.ui.components.ZestioCard
import com.zestio.core.ui.components.ZestioLoadingScreen
import com.zestio.core.ui.components.ZestioTopBar
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioBorder
import com.zestio.core.ui.theme.ZestioCard as ZestioCardColor
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioSecondary
import com.zestio.core.ui.theme.ZestioSuccess
import com.zestio.core.ui.theme.ZestioSurface
import com.zestio.core.ui.theme.ZestioTextHint
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.core.ui.theme.ZestioWarning
import com.zestio.feature.trainer.data.TrainerMockData
import com.zestio.feature.trainer.domain.ProgramCategory
import com.zestio.feature.trainer.domain.ProgramDay
import com.zestio.feature.trainer.domain.WorkoutProgram

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgramBuilderScreen(
    onEditProgram: (String) -> Unit = {},
    viewModel: ProgramBuilderViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }

    if (showCreateDialog) {
        CreateProgramDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, goal, category, durationWeeks, daysPerWeek ->
                viewModel.createProgram(name, goal, category, durationWeeks, daysPerWeek)
                showCreateDialog = false
            }
        )
    }

    Scaffold(
        containerColor = ZestioBackground,
        topBar = { ZestioTopBar(title = "Programs") },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = ZestioPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "New Program", tint = Color.White)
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
                // Summary
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryCard("${uiState.programs.size}", "Programs", ZestioPrimary, Modifier.weight(1f))
                    SummaryCard(
                        "${uiState.programs.sumOf { it.assignedCount }}", "Assigned", ZestioSecondary, Modifier.weight(1f)
                    )
                    SummaryCard(
                        "${uiState.programs.sumOf { it.daysPerWeek }}",
                        "Days/wk total", ZestioSuccess, Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            items(uiState.programs) { program ->
                ProgramCard(
                    program = program,
                    isSelected = uiState.selectedProgramId == program.id,
                    onToggle = {
                        viewModel.selectProgram(
                            if (uiState.selectedProgramId == program.id) null else program.id
                        )
                    },
                    onEdit = { onEditProgram(program.id) },
                    onAssign = { selectedTrainees ->
                        viewModel.assignProgramToTrainees(
                            programId = program.id,
                            programName = program.name,
                            programGoal = program.goal,
                            selectedTrainees = selectedTrainees,
                            programDays = program.days
                        )
                    },
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateProgramDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, goal: String, category: ProgramCategory, durationWeeks: Int, daysPerWeek: Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var goal by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ProgramCategory.STRENGTH) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var durationWeeks by remember { mutableStateOf("8") }
    var daysPerWeek by remember { mutableStateOf("4") }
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
                text = "Create New Program",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = ZestioTextPrimary
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Program name *") },
                    placeholder = { Text("e.g. 8-Week Strength Builder") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = goal,
                    onValueChange = { goal = it; error = null },
                    label = { Text("Goal *") },
                    placeholder = { Text("e.g. Build muscle & strength") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
                // Category dropdown
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = "${selectedCategory.emoji} ${selectedCategory.display}",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        colors = fieldColors,
                        shape = RoundedCornerShape(10.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false },
                        modifier = Modifier.background(ZestioSurface)
                    ) {
                        ProgramCategory.entries.forEach { cat ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "${cat.emoji} ${cat.display}",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = ZestioTextPrimary)
                                    )
                                },
                                onClick = {
                                    selectedCategory = cat
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = durationWeeks,
                        onValueChange = { durationWeeks = it },
                        label = { Text("Weeks") },
                        modifier = Modifier.weight(1f),
                        colors = fieldColors,
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        )
                    )
                    OutlinedTextField(
                        value = daysPerWeek,
                        onValueChange = { daysPerWeek = it },
                        label = { Text("Days/week") },
                        modifier = Modifier.weight(1f),
                        colors = fieldColors,
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        )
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
                if (name.isBlank()) { error = "Program name is required"; return@TextButton }
                if (goal.isBlank()) { error = "Goal is required"; return@TextButton }
                val weeks = durationWeeks.toIntOrNull()
                if (weeks == null || weeks < 1) { error = "Enter valid duration (weeks)"; return@TextButton }
                val days = daysPerWeek.toIntOrNull()
                if (days == null || days < 1 || days > 7) { error = "Enter days per week (1–7)"; return@TextButton }
                onConfirm(name, goal, selectedCategory, weeks, days)
            }) {
                Text("Create", color = ZestioPrimary, fontWeight = FontWeight.SemiBold)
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
private fun AssignProgramDialog(
    programName: String,
    onDismiss: () -> Unit,
    onConfirm: (List<Pair<String, String>>) -> Unit
) {
    val clients = TrainerMockData.clients
    val checkedMap = remember { mutableStateOf(clients.associate { it.id to false }) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ZestioSurface,
        title = {
            Text(
                "Assign \"$programName\"",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = ZestioTextPrimary
                )
            )
        },
        text = {
            Column {
                Text(
                    "Select clients to assign this program to:",
                    style = MaterialTheme.typography.bodySmall.copy(color = ZestioTextSecondary)
                )
                Spacer(modifier = Modifier.height(8.dp))
                clients.forEach { client ->
                    val checked = checkedMap.value[client.id] == true
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                checkedMap.value = checkedMap.value.toMutableMap().also {
                                    it[client.id] = !checked
                                }
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { isChecked ->
                                checkedMap.value = checkedMap.value.toMutableMap().also {
                                    it[client.id] = isChecked
                                }
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = ZestioPrimary,
                                uncheckedColor = ZestioBorder
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = client.name,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = ZestioTextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Text(
                                text = client.goal,
                                style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val selected = clients
                    .filter { checkedMap.value[it.id] == true }
                    .map { it.id to it.name }
                onConfirm(selected)
            }) {
                Text("Assign", color = ZestioPrimary, fontWeight = FontWeight.SemiBold)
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
private fun SummaryCard(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    ZestioCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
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
private fun ProgramCard(
    program: WorkoutProgram,
    isSelected: Boolean,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onAssign: (List<Pair<String, String>>) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAssignDialog by remember { mutableStateOf(false) }

    if (showAssignDialog) {
        AssignProgramDialog(
            programName = program.name,
            onDismiss = { showAssignDialog = false },
            onConfirm = { selected ->
                onAssign(selected)
                showAssignDialog = false
            }
        )
    }

    val categoryColor = when (program.category) {
        ProgramCategory.STRENGTH -> ZestioPrimary
        ProgramCategory.FAT_LOSS -> ZestioWarning
        ProgramCategory.MUSCLE_GAIN -> ZestioSecondary
        ProgramCategory.ENDURANCE -> ZestioSuccess
        ProgramCategory.REHAB -> Color(0xFF9C27B0)
        ProgramCategory.SPORT_SPECIFIC -> Color(0xFFFF5722)
    }

    ZestioCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category emoji box
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(categoryColor.copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = program.category.emoji, fontSize = 18.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = program.name,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.SemiBold, color = ZestioTextPrimary
                        )
                    )
                    Text(
                        text = program.goal,
                        style = MaterialTheme.typography.bodySmall.copy(color = ZestioTextSecondary)
                    )
                }
                // Stats
                Column(horizontalAlignment = Alignment.End) {
                    CategoryPill(program.category.display, categoryColor)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${program.assignedCount} clients",
                        style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = if (isSelected) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = ZestioTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Meta row
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MetaStat("${program.durationWeeks}w", "duration")
                MetaStat("${program.daysPerWeek}x", "per week")
                MetaStat("${program.days.sumOf { it.exercises.size }}", "exercises")
            }

            // Expandable day breakdown
            AnimatedVisibility(visible = isSelected, enter = expandVertically(), exit = shrinkVertically()) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(ZestioBorder))
                    Spacer(modifier = Modifier.height(12.dp))
                    if (program.days.isEmpty()) {
                        Text(
                            text = "No workout days added yet. Edit this program to add training days.",
                            style = MaterialTheme.typography.bodySmall.copy(color = ZestioTextHint),
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        program.days.forEach { day ->
                            DayRow(day = day)
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    // Edit Program button
                    Button(
                        onClick = onEdit,
                        colors = ButtonDefaults.buttonColors(containerColor = ZestioPrimary),
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Edit Program", fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    // Assign to Client button
                    Button(
                        onClick = { showAssignDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = ZestioSuccess),
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Assign to Client", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryPill(label: String, color: Color) {
    Surface(shape = RoundedCornerShape(20.dp), color = color.copy(alpha = 0.15f)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = color, fontWeight = FontWeight.SemiBold, fontSize = 10.sp
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun MetaStat(value: String, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold, color = ZestioTextSecondary
            )
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
        )
    }
}

@Composable
private fun DayRow(day: ProgramDay) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = ZestioSurface
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.FitnessCenter,
                contentDescription = null,
                tint = ZestioPrimary,
                modifier = Modifier.size(14.dp).padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = day.dayLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold, color = ZestioTextPrimary
                        )
                    )
                    Text(
                        text = "·",
                        style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
                    )
                    Text(
                        text = day.focus,
                        style = MaterialTheme.typography.labelMedium.copy(color = ZestioPrimary)
                    )
                }
                if (day.exercises.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    day.exercises.forEach { ex ->
                        Text(
                            text = "• ${ex.name}  ${ex.sets}×${ex.repsOrDuration}",
                            style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
                        )
                    }
                } else {
                    Text(
                        text = "Rest day",
                        style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
                    )
                }
            }
        }
    }
}
