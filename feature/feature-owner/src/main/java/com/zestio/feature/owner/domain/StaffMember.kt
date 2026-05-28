package com.zestio.feature.owner.domain

data class StaffMember(
    val id: String,
    val name: String,
    val role: StaffRole,
    val email: String,
    val phone: String,
    val clientCount: Int,
    val sessionsThisMonth: Int,
    val rating: Float,
    val isActive: Boolean,
    val joinDate: String
)

enum class StaffRole(val display: String) {
    TRAINER("Trainer"),
    DIETITIAN("Dietitian"),
    RECEPTIONIST("Receptionist"),
    MANAGER("Manager")
}
