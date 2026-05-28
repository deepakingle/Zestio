package com.zestio.feature.owner.pos

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zestio.core.payment.PaymentProvider
import com.zestio.core.payment.PaymentResultBus
import com.zestio.core.payment.model.PaymentOrder
import com.zestio.core.payment.model.PaymentResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PosPaymentViewModel @Inject constructor(
    private val paymentProvider: PaymentProvider,
    private val paymentResultBus: PaymentResultBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(PosPaymentUiState())
    val uiState: StateFlow<PosPaymentUiState> = _uiState.asStateFlow()

    init {
        observePaymentResults()
    }

    fun onMemberNameChange(value: String) {
        _uiState.value = _uiState.value.copy(memberName = value)
    }

    fun onMemberPhoneChange(value: String) {
        _uiState.value = _uiState.value.copy(memberPhone = value)
    }

    fun onMemberEmailChange(value: String) {
        _uiState.value = _uiState.value.copy(memberEmail = value)
    }

    fun onPlanSelected(plan: MembershipPlan) {
        _uiState.value = _uiState.value.copy(selectedPlan = plan, error = null)
    }

    fun onCustomAmountChange(value: String) {
        _uiState.value = _uiState.value.copy(customAmountRupees = value)
    }

    fun dismissResult() {
        _uiState.value = _uiState.value.copy(lastResult = null, awaitingPayment = false, error = null)
    }

    /**
     * Initiates Razorpay checkout.
     *
     * In production, [orderId] comes from your backend (POST /orders to Razorpay API).
     * Here we use a placeholder; wire up the real backend call before going live.
     */
    fun startPayment(activity: Activity) {
        val state = _uiState.value
        val amountRupees = when {
            state.selectedPlan == MembershipPlan.CUSTOM -> state.customAmountRupees.toIntOrNull() ?: 0
            else -> state.selectedPlan.amountRupees
        }

        if (amountRupees <= 0) {
            _uiState.value = state.copy(error = "Please enter a valid amount")
            return
        }

        // TODO: Call backend to create Razorpay order and get real orderId
        val mockOrderId = "order_${System.currentTimeMillis()}"

        val order = PaymentOrder(
            orderId = mockOrderId,
            amountPaise = amountRupees * 100,
            description = "${state.selectedPlan.label} — Zestio",
            prefillName = state.memberName,
            prefillEmail = state.memberEmail,
            prefillPhone = state.memberPhone
        )

        _uiState.value = _uiState.value.copy(awaitingPayment = true, error = null)
        paymentProvider.startPayment(activity, order)
    }

    private fun observePaymentResults() {
        viewModelScope.launch {
            paymentResultBus.results.collect { result ->
                _uiState.value = _uiState.value.copy(
                    awaitingPayment = false,
                    lastResult = result,
                    error = when (result) {
                        is PaymentResult.Error -> result.description
                        PaymentResult.Cancelled -> "Payment cancelled"
                        is PaymentResult.Success -> null
                    }
                )
                // On success: trigger WhatsApp confirmation (TODO: inject WhatsAppRepo here)
            }
        }
    }
}
