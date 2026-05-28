package com.zestio.feature.trainee.domain

data class Exercise(
    val id: String,
    val name: String,
    val muscleGroup: String,
    val sets: List<ExerciseSet>,
    val restSeconds: Int,
    val videoUrl: String?,
    val formCues: List<String>,
    val imageEmoji: String = "💪",
    val imageResId: Int? = null,
    val videoResId: Int? = null,
    val movementHint: String = ""
)

data class ExerciseSet(
    val setNumber: Int,
    val targetReps: Int,
    val targetWeight: Float,
    val completedReps: Int?,
    val completedWeight: Float?,
    val isCompleted: Boolean
)
