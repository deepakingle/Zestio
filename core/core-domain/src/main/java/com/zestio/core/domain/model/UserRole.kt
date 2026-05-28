package com.zestio.core.domain.model

enum class UserRole(val displayName: String, val description: String) {
    OWNER(
        displayName = "Gym Owner",
        description = "Manage your gym, staff, memberships, and revenue"
    ),
    TRAINER(
        displayName = "Trainer",
        description = "Build programs, manage clients, and track payroll"
    ),
    DIETITIAN(
        displayName = "Dietitian",
        description = "Create meal plans, track compliance, and guide nutrition"
    ),
    TRAINEE(
        displayName = "Trainee",
        description = "Log workouts, track meals, and monitor your progress"
    )
}
