package com.zestio.feature.trainer.domain

data class PayrollSummary(
    val currentMonthEarnings: Float,
    val pendingAmount: Float,
    val totalSessionsThisMonth: Int,
    val ratePerSession: Float,
    val bonusAmount: Float,
    val entries: List<PayrollEntry>
)

data class PayrollEntry(
    val id: String,
    val clientName: String,
    val sessionDate: String,
    val sessionType: String,         // "PT Session", "Group Class", "Online"
    val durationMinutes: Int,
    val amount: Float,
    val status: PaymentStatus
)

enum class PaymentStatus(val display: String) {
    PAID("Paid"),
    PENDING("Pending"),
    PROCESSING("Processing")
}
