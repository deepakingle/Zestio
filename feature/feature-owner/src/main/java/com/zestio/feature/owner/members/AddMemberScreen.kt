package com.zestio.feature.owner.members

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
import com.zestio.feature.owner.domain.Member
import com.zestio.feature.owner.domain.MemberStatus
import kotlinx.coroutines.launch
import java.util.UUID

private val membershipPlans = listOf(
    "Basic Monthly",
    "Premium Monthly",
    "Quarterly",
    "Premium Quarterly",
    "Annual",
    "Premium Annual"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMemberScreen(
    onBack: () -> Unit,
    viewModel: MembersViewModel = hiltViewModel()
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedPlan by remember { mutableStateOf(membershipPlans[0]) }
    var planExpiry by remember { mutableStateOf("") }
    var planDropdownExpanded by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = ZestioBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ZestioTopBar(title = "Add Member", onBackClick = onBack)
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
                text = "Member Details",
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
                colors = fieldColors(),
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
                colors = fieldColors(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Email
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                leadingIcon = {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null,
                        tint = ZestioTextHint
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Plan dropdown
            ExposedDropdownMenuBox(
                expanded = planDropdownExpanded,
                onExpandedChange = { planDropdownExpanded = it },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedPlan,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Membership Plan *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = planDropdownExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    colors = fieldColors(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = planDropdownExpanded,
                    onDismissRequest = { planDropdownExpanded = false },
                    modifier = Modifier.background(ZestioSurface)
                ) {
                    membershipPlans.forEach { plan ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    plan,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = ZestioTextPrimary)
                                )
                            },
                            onClick = {
                                selectedPlan = plan
                                planDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            // Plan expiry date
            OutlinedTextField(
                value = planExpiry,
                onValueChange = { planExpiry = it },
                label = { Text("Plan Expiry (e.g. Dec 2025)") },
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors(),
                shape = RoundedCornerShape(12.dp),
                placeholder = { Text("MMM YYYY", color = ZestioTextHint) },
                singleLine = true
            )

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
                        if (phone.isBlank()) {
                            scope.launch { snackbarHostState.showSnackbar("Phone is required") }
                            return@Button
                        }
                        val newMember = Member(
                            id = UUID.randomUUID().toString(),
                            name = name.trim(),
                            email = email.trim(),
                            phone = phone.trim(),
                            planName = selectedPlan,
                            planExpiryDate = planExpiry.ifBlank { "N/A" },
                            totalSessions = 0,
                            lastVisit = "Never",
                            status = MemberStatus.ACTIVE,
                            amountDue = 0f
                        )
                        viewModel.addMember(newMember)
                        scope.launch { snackbarHostState.showSnackbar("Member added successfully!") }
                        onBack()
                    },
                    modifier = Modifier.weight(1f).height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ZestioPrimary),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Add Member", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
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
