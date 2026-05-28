package com.zestio.feature.owner.staff

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zestio.core.ui.components.ZestioTopBar
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioBorder
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioSurface
import com.zestio.core.ui.theme.ZestioTextHint
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.feature.owner.domain.StaffMember
import com.zestio.feature.owner.domain.StaffRole
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStaffScreen(
    onBack: () -> Unit,
    viewModel: StaffViewModel = hiltViewModel()
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(StaffRole.TRAINER) }
    var roleDropdownExpanded by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val roleOptions = listOf(StaffRole.TRAINER, StaffRole.DIETITIAN, StaffRole.RECEPTIONIST, StaffRole.MANAGER)

    Scaffold(
        containerColor = ZestioBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ZestioTopBar(title = "Add Staff Member", onBackClick = onBack)
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Staff Details",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = ZestioTextPrimary
                )
            )

            // Name
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name *") },
                leadingIcon = {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = ZestioTextHint
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                colors = staffFieldColors(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Email
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address *") },
                leadingIcon = {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null,
                        tint = ZestioTextHint
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                colors = staffFieldColors(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Phone
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number *") },
                leadingIcon = {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        tint = ZestioTextHint
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                colors = staffFieldColors(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Role dropdown
            ExposedDropdownMenuBox(
                expanded = roleDropdownExpanded,
                onExpandedChange = { roleDropdownExpanded = it },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedRole.display,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Role *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleDropdownExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    colors = staffFieldColors(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = roleDropdownExpanded,
                    onDismissRequest = { roleDropdownExpanded = false },
                    modifier = Modifier.background(ZestioSurface)
                ) {
                    roleOptions.forEach { role ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    role.display,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = ZestioTextPrimary)
                                )
                            },
                            onClick = {
                                selectedRole = role
                                roleDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onBack,
                    modifier = Modifier.weight(1f).height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ZestioBorder),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Cancel", color = ZestioTextSecondary)
                }
                Button(
                    onClick = {
                        if (name.isBlank()) {
                            scope.launch { snackbarHostState.showSnackbar("Name is required") }
                            return@Button
                        }
                        if (email.isBlank()) {
                            scope.launch { snackbarHostState.showSnackbar("Email is required") }
                            return@Button
                        }
                        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
                            scope.launch { snackbarHostState.showSnackbar("Please enter a valid email address") }
                            return@Button
                        }
                        if (phone.isBlank()) {
                            scope.launch { snackbarHostState.showSnackbar("Phone is required") }
                            return@Button
                        }
                        if (phone.trim().length < 10) {
                            scope.launch { snackbarHostState.showSnackbar("Enter a valid 10-digit phone number") }
                            return@Button
                        }
                        val joinMonth = try {
                            LocalDate.now().format(DateTimeFormatter.ofPattern("MMM yyyy"))
                        } catch (_: Exception) { "Today" }
                        val newStaff = StaffMember(
                            id = UUID.randomUUID().toString(),
                            name = name.trim(),
                            role = selectedRole,
                            email = email.trim(),
                            phone = phone.trim(),
                            clientCount = 0,
                            sessionsThisMonth = 0,
                            rating = 0f,
                            isActive = true,
                            joinDate = joinMonth
                        )
                        viewModel.addStaff(newStaff)
                        scope.launch { snackbarHostState.showSnackbar("Staff member added!") }
                        onBack()
                    },
                    modifier = Modifier.weight(1f).height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ZestioPrimary),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Add Staff", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun staffFieldColors() = OutlinedTextFieldDefaults.colors(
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
