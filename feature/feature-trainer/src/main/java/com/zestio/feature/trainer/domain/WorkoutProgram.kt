package com.zestio.feature.trainer.domain

data class WorkoutProgram(
    val id: String,
    val name: String,
    val goal: String,
    val durationWeeks: Int,
    val daysPerWeek: Int,
    val assignedCount: Int,
    val category: ProgramCategory,
    val days: List<ProgramDay>
)

data class ProgramDay(
    val dayLabel: String,      // "Day 1", "Day 2" etc.
    val focus: String,         // "Chest & Triceps", "Rest", etc.
    val exercises: List<ProgramExercise>
)

data class ProgramExercise(
    val name: String,
    val sets: Int,
    val repsOrDuration: String,   // "12 reps", "60s"
    val restSeconds: Int,
    val muscleGroup: String
)

enum class ProgramCategory(val display: String, val emoji: String) {
    STRENGTH("Strength", "💪"),
    FAT_LOSS("Fat Loss", "🔥"),
    MUSCLE_GAIN("Muscle Gain", "🏋️"),
    ENDURANCE("Endurance", "🏃"),
    REHAB("Rehab", "🩹"),
    SPORT_SPECIFIC("Sport Specific", "⚽")
}
