package com.zestio.feature.trainee.workout

import com.zestio.feature.trainee.domain.Exercise
import com.zestio.feature.trainee.domain.WorkoutSummary

data class WorkoutUiState(
    val isLoading: Boolean = true,
    val workout: WorkoutSummary? = null,
    val exercises: List<Exercise> = emptyList(),
    val currentExerciseIndex: Int = 0,
    val isResting: Boolean = false,
    val restSecondsRemaining: Int = 0,
    val error: String? = null
) {
    val currentExercise: Exercise? get() = exercises.getOrNull(currentExerciseIndex)

    val progress: Float
        get() {
            val total = exercises.sumOf { it.sets.size }
            val done = exercises.sumOf { ex -> ex.sets.count { it.isCompleted } }
            return if (total == 0) 0f else done.toFloat() / total
        }
}
