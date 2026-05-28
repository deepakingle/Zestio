package com.zestio.feature.owner.pos

import com.zestio.core.payment.model.PaymentResult

data class PosPaymentUiState(
    val isLoading: Boolean = false,
    /** Populated while waiting for the Razorpay checkout result. */
    val awaitingPayment: Boolean = false,
    val lastResult: PaymentResult? = null,
    val error: String? = null,
    // Form fields
    val memberName: String = "",
    val memberPhone: String = "",
    val memberEmail: String = "",
    val selectedPlan: MembershipPlan = MembershipPlan.MONTHLY,
    val customAmountRupees: String = ""
)

enum class MembershipPlan(val label: String, val amountRupees: Int) {
    MONTHLY("Monthly — ₹999", 999),
    QUARTERLY("Quarterly — ₹2,499", 2499),
    HALF_YEARLY("6 Months — ₹4,499", 4499),
    ANNUAL("Annual — ₹7,999", 7999),
    CUSTOM("Custom Amount", 0)
}
