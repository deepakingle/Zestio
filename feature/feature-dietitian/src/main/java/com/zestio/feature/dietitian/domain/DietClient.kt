package com.zestio.feature.dietitian.domain

data class DietClient(
    val id: String,
    val name: String,
    val age: Int,
    val gender: String,
    val goal: String,
    val currentWeight: Float,
    val targetWeight: Float,
    val heightCm: Int,
    val assignedPlanName: String,
    val compliancePercent: Int,
    val lastCheckIn: String,
    val medicalNotes: String,
    val status: DietClientStatus
)

enum class DietClientStatus(val display: String) {
    ACTIVE("Active"),
    NEEDS_REVIEW("Needs Review"),
    NEW("New"),
    PAUSED("Paused")
}
