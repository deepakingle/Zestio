package com.zestio.feature.trainer.domain

data class TrainerClient(
    val id: String,
    val name: String,
    val goal: String,
    val programName: String,
    val sessionsCompleted: Int,
    val sessionsTotal: Int,
    val attendancePercent: Int,
    val lastSession: String,
    val nextSession: String,
    val status: ClientStatus,
    val bodyWeight: Float,
    val targetWeight: Float
)

enum class ClientStatus(val display: String) {
    ON_TRACK("On Track"),
    NEEDS_ATTENTION("Needs Attention"),
    INACTIVE("Inactive"),
    NEW("New")
}
