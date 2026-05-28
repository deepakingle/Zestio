package com.zestio.feature.owner.domain

data class OwnerDashboardData(
    val gymName: String,
    val kpis: GymKpis,
    val revenueChart: List<RevenueEntry>,
    val recentActivity: List<ActivityItem>,
    val todayCheckins: Int,
    val floorCapacity: Int,
    val currentOccupancy: Int,
    val checkedInMembers: List<CheckedInMember> = emptyList()
)

data class CheckedInMember(
    val name: String,
    val initials: String,
    val checkedInAt: String,
    val planName: String
)

data class GymKpis(
    val activeMembers: Int,
    val activeMembersChange: Float,   // % change vs last month
    val mrr: Float,                   // Monthly Recurring Revenue in ₹
    val mrrChange: Float,
    val churnRisk: Int,               // count of at-risk members
    val newMembersThisMonth: Int,
    val avgSessionDuration: Int       // minutes
)

data class RevenueEntry(val label: String, val amount: Float)

data class ActivityItem(
    val id: String,
    val type: ActivityType,
    val memberName: String,
    val detail: String,
    val timeAgo: String
)

enum class ActivityType { CHECK_IN, NEW_MEMBER, RENEWAL, PAYMENT, CANCELLATION, EXPIRY }
