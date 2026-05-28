package com.zestio.feature.owner.pos

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.zestio.core.payment.model.PaymentResult
import com.zestio.core.ui.components.ZestioCard
import com.zestio.core.ui.components.ZestioTopBar
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioBorder
import com.zestio.core.ui.theme.ZestioCard as ZestioCardColor
import com.zestio.core.ui.theme.ZestioError
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioSuccess
import com.zestio.core.ui.theme.ZestioSurface
import com.zestio.core.ui.theme.ZestioTextHint
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary

@Composable
fun PosPaymentScreen(
    onBack: () -> Unit = {},
    viewModel: PosPaymentViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val activity = LocalContext.current as? Activity

    Scaffold(
        containerColor = ZestioBackground,
        topBar = {
            ZestioTopBar(title = "Collect Payment", onBackClick = onBack)
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(ZestioBackground)
                .padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            // Member details
            item {
                Spacer(modifier = Modifier.height(16.dp))
                SectionLabel("Member Details")
                Spacer(modifier = Modifier.height(8.dp))
                MemberDetailsCard(uiState, viewModel)
            }

            // Plan selection
            item {
                Spacer(modifier = Modifier.height(20.dp))
                SectionLabel("Membership Plan")
                Spacer(modifier = Modifier.height(8.dp))
                PlanSelectionCard(uiState, viewModel)
            }

            // Custom amount (visible only for CUSTOM plan)
            if (uiState.selectedPlan == MembershipPlan.CUSTOM) {
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    CustomAmountCard(uiState, viewModel)
                }
            }

            // Error
            uiState.error?.let { err ->
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    ErrorBanner(err)
                }
            }

            // Pay button
            item {
                Spacer(modifier = Modifier.height(24.dp))
                PayButton(
                    isLoading = uiState.awaitingPayment,
                    amountRupees = when {
                        uiState.selectedPlan == MembershipPlan.CUSTOM ->
                            uiState.customAmountRupees.toIntOrNull() ?: 0
                        else -> uiState.selectedPlan.amountRupees
                    },
                    onClick = {
                        if (activity != null) viewModel.startPayment(activity)
                    }
                )
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    // Payment result dialog
    uiState.lastResult?.let { result ->
        PaymentResultDialog(
            result = result,
            onDismiss = viewModel::dismissResult
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(
            color = ZestioTextSecondary,
            fontWeight = FontWeight.SemiBold
        ),
        modifier = Modifier.padding(horizontal = 20.dp)
    )
}

@Composable
private fun MemberDetailsCard(state: PosPaymentUiState, vm: PosPaymentViewModel) {
    ZestioCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ZestioTextField(
                value = state.memberName,
                onValueChange = vm::onMemberNameChange,
                label = "Member Name",
                placeholder = "e.g. Rahul Sharma"
            )
            ZestioTextField(
                value = state.memberPhone,
                onValueChange = vm::onMemberPhoneChange,
                label = "Phone (for WhatsApp receipt)",
                placeholder = "10-digit mobile number",
                keyboardType = KeyboardType.Phone
            )
            ZestioTextField(
                value = state.memberEmail,
                onValueChange = vm::onMemberEmailChange,
                label = "Email (optional)",
                placeholder = "member@email.com",
                keyboardType = KeyboardType.Email
            )
        }
    }
}

@Composable
private fun ZestioTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodySmall.copy(color = ZestioTextHint)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ZestioPrimary,
            unfocusedBorderColor = ZestioBorder,
            focusedTextColor = ZestioTextPrimary,
            unfocusedTextColor = ZestioTextPrimary,
            cursorColor = ZestioPrimary,
            focusedLabelColor = ZestioPrimary,
            unfocusedLabelColor = ZestioTextSecondary,
            unfocusedContainerColor = ZestioSurface,
            focusedContainerColor = ZestioSurface
        )
    )
}

@Composable
private fun PlanSelectionCard(state: PosPaymentUiState, vm: PosPaymentViewModel) {
    ZestioCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        Column(modifier = Modifier.padding(8.dp)) {
            MembershipPlan.entries.forEach { plan ->
                PlanRow(
                    plan = plan,
                    isSelected = state.selectedPlan == plan,
                    onSelect = { vm.onPlanSelected(plan) }
                )
            }
        }
    }
}

@Composable
private fun PlanRow(plan: MembershipPlan, isSelected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onSelect)
            .background(if (isSelected) ZestioPrimary.copy(alpha = 0.10f) else Color.Transparent)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .border(
                    width = 2.dp,
                    color = if (isSelected) ZestioPrimary else ZestioBorder,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(ZestioPrimary)
                )
            }
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = plan.label,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = if (isSelected) ZestioTextPrimary else ZestioTextSecondary,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
            )
        )
    }
}

@Composable
private fun CustomAmountCard(state: PosPaymentUiState, vm: PosPaymentViewModel) {
    ZestioCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            ZestioTextField(
                value = state.customAmountRupees,
                onValueChange = vm::onCustomAmountChange,
                label = "Amount (₹)",
                placeholder = "e.g. 1500",
                keyboardType = KeyboardType.Number
            )
        }
    }
}

@Composable
private fun ErrorBanner(error: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(ZestioError.copy(alpha = 0.12f))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Error,
            contentDescription = null,
            tint = ZestioError,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = error,
            style = MaterialTheme.typography.bodySmall.copy(color = ZestioError)
        )
    }
}

@Composable
private fun PayButton(isLoading: Boolean, amountRupees: Int, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !isLoading && amountRupees > 0,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ZestioPrimary)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = Color.White,
                strokeWidth = 2.dp
            )
        } else {
            Icon(
                imageVector = Icons.Filled.Payment,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (amountRupees > 0) "Collect ₹$amountRupees via UPI / Card"
                else "Select a plan first",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            )
        }
    }
}

// ─── Payment result dialog ────────────────────────────────────────────────────

@Composable
private fun PaymentResultDialog(result: PaymentResult, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(ZestioCardColor)
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AnimatedVisibility(
                    visible = true,
                    enter = scaleIn() + fadeIn(),
                    exit = scaleOut() + fadeOut()
                ) {
                    when (result) {
                        is PaymentResult.Success -> {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = ZestioSuccess,
                                modifier = Modifier.size(64.dp)
                            )
                        }
                        else -> {
                            Icon(
                                imageVector = Icons.Filled.Error,
                                contentDescription = null,
                                tint = ZestioError,
                                modifier = Modifier.size(64.dp)
                            )
                        }
                    }
                }

                Text(
                    text = when (result) {
                        is PaymentResult.Success -> "Payment Successful! 🎉"
                        is PaymentResult.Error -> "Payment Failed"
                        PaymentResult.Cancelled -> "Payment Cancelled"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = ZestioTextPrimary
                    )
                )

                when (result) {
                    is PaymentResult.Success -> {
                        Text(
                            text = "ID: ${result.razorpayPaymentId}",
                            style = MaterialTheme.typography.bodySmall.copy(color = ZestioTextSecondary)
                        )
                        Text(
                            text = "Receipt sent via WhatsApp ✅",
                            style = MaterialTheme.typography.bodySmall.copy(color = ZestioSuccess)
                        )
                    }
                    is PaymentResult.Error -> {
                        Text(
                            text = result.description,
                            style = MaterialTheme.typography.bodySmall.copy(color = ZestioTextSecondary)
                        )
                    }
                    PaymentResult.Cancelled -> {}
                }

                TextButton(onClick = onDismiss) {
                    Text(
                        text = "Close",
                        style = MaterialTheme.typography.labelLarge.copy(color = ZestioPrimary)
                    )
                }
            }
        }
    }
}
