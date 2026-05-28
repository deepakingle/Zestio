package com.zestio.feature.trainee.domain

data class ProgressData(
    val currentWeight: Float,
    val startWeight: Float,
    val targetWeight: Float,
    val weightUnit: String,
    val weeklyWeightLog: List<WeightEntry>,
    val currentStreak: Int,
    val longestStreak: Int,
    val totalWorkoutsCompleted: Int,
    val thisWeekWorkouts: Int,
    val bodyMeasurements: BodyMeasurements
)

data class WeightEntry(val date: String, val weight: Float)

data class BodyMeasurements(
    val chest: Float?,
    val waist: Float?,
    val hips: Float?,
    val leftArm: Float?,
    val rightArm: Float?,
    val leftThigh: Float?,
    val rightThigh: Float?
)
