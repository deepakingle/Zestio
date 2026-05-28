package com.zestio.feature.trainee.domain

data class WorkoutSummary(
    val id: String,
    val name: String,
    val durationMinutes: Int,
    val exerciseCount: Int,
    val completedSets: Int,
    val totalSets: Int,
    val caloriesBurned: Int,
    val isCompleted: Boolean
)
