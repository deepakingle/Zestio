package com.zestio.feature.owner.domain

data class Member(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val planName: String,
    val planExpiryDate: String,
    val totalSessions: Int,
    val lastVisit: String,
    val status: MemberStatus,
    val amountDue: Float
)

enum class MemberStatus(val display: String, val isAtRisk: Boolean) {
    ACTIVE("Active", false),
    EXPIRING_SOON("Expiring Soon", true),
    OVERDUE("Overdue", true),
    FROZEN("Frozen", false),
    CANCELLED("Cancelled", false)
}
