package com.zestio.feature.trainee.data

import com.zestio.feature.trainee.R
import com.zestio.feature.trainee.domain.BodyMeasurements
import com.zestio.feature.trainee.domain.DailyNutrition
import com.zestio.feature.trainee.domain.Exercise
import com.zestio.feature.trainee.domain.ExerciseSet
import com.zestio.feature.trainee.domain.Meal
import com.zestio.feature.trainee.domain.MealType
import com.zestio.feature.trainee.domain.ProgressData
import com.zestio.feature.trainee.domain.WeightEntry
import com.zestio.feature.trainee.domain.WorkoutSummary

object TraineeMockData {

    val exercises = listOf(
        Exercise(
            id = "e1",
            name = "Bench Press",
            muscleGroup = "Chest",
            sets = listOf(
                ExerciseSet(1, 10, 60f, null, null, false),
                ExerciseSet(2, 10, 60f, null, null, false),
                ExerciseSet(3, 8, 65f, null, null, false)
            ),
            restSeconds = 90,
            videoUrl = null,
            formCues = listOf(
                "Keep shoulder blades retracted",
                "Bar path slightly diagonal",
                "Full ROM — touch chest"
            ),
            imageEmoji = "🏋️",
            imageResId = R.drawable.exercise_benchpress,
            movementHint = "Lie flat · Grip barbell shoulder-width · Press up"
        ),
        Exercise(
            id = "e2",
            name = "Push Ups",
            muscleGroup = "Chest",
            sets = listOf(
                ExerciseSet(1, 15, 0f, 15, 0f, true),
                ExerciseSet(2, 15, 0f, 15, 0f, true),
                ExerciseSet(3, 12, 0f, null, null, false)
            ),
            restSeconds = 60,
            videoUrl = null,
            formCues = listOf("Keep body straight", "Elbows at 45°", "Full range of motion"),
            imageEmoji = "💪",
            imageResId = R.drawable.exercise_pushups,
            videoResId = R.raw.exercise_pushups,
            movementHint = "Hands shoulder-width · Lower chest to floor · Press up"
        ),
        Exercise(
            id = "e3",
            name = "Incline Dumbbell Press",
            muscleGroup = "Upper Chest",
            sets = listOf(
                ExerciseSet(1, 12, 24f, null, null, false),
                ExerciseSet(2, 12, 24f, null, null, false),
                ExerciseSet(3, 10, 26f, null, null, false)
            ),
            restSeconds = 75,
            videoUrl = null,
            formCues = listOf("45° incline bench", "Control the descent", "Keep elbows at 45°"),
            imageEmoji = "📐",
            imageResId = R.drawable.exercise_incline_dumbbell_press,
            movementHint = "45° incline · Dumbbells at chest · Press up and slightly in"
        ),
        Exercise(
            id = "e4",
            name = "Lateral Raises",
            muscleGroup = "Side Delts",
            sets = listOf(
                ExerciseSet(1, 15, 10f, null, null, false),
                ExerciseSet(2, 15, 10f, null, null, false),
                ExerciseSet(3, 12, 12f, null, null, false)
            ),
            restSeconds = 60,
            videoUrl = null,
            formCues = listOf("Lead with elbows", "Slight forward lean", "Raise to shoulder height only"),
            imageEmoji = "🦋",
            imageResId = R.drawable.exercise_lateral_raises,
            movementHint = "Stand with dumbbells · Raise arms out to sides · Elbows slightly bent"
        )
    )

    // Synced with exercises above: 4 exercises × 3 sets = 12 total, OHP has 2 completed
    val todayWorkout = WorkoutSummary(
        id = "w1",
        name = "Push Day — Chest & Shoulders",
        durationMinutes = 55,
        exerciseCount = exercises.size,
        completedSets = exercises.sumOf { ex -> ex.sets.count { it.isCompleted } },
        totalSets = exercises.sumOf { it.sets.size },
        caloriesBurned = 320,
        isCompleted = false
    )

    val todayNutrition = DailyNutrition(
        date = "Today",
        targetCalories = 2400,
        consumedCalories = 1640,
        targetProtein = 180f,
        consumedProtein = 112f,
        targetCarbs = 240f,
        consumedCarbs = 198f,
        targetFat = 70f,
        consumedFat = 45f,
        waterMl = 1800,
        targetWaterMl = 3000,
        meals = listOf(
            Meal("m1", MealType.BREAKFAST, "Oats + Eggs + Banana", 520, 32f, 78f, 12f, "07:30"),
            Meal("m2", MealType.LUNCH, "Chicken Rice Bowl", 680, 52f, 82f, 18f, "13:00"),
            Meal("m3", MealType.SNACK, "Protein Shake + Almonds", 440, 28f, 38f, 15f, "16:30")
        )
    )

    val progressData = ProgressData(
        currentWeight = 74.2f,
        startWeight = 82f,
        targetWeight = 70f,
        weightUnit = "kg",
        weeklyWeightLog = listOf(
            WeightEntry("Mon", 74.8f),
            WeightEntry("Tue", 74.5f),
            WeightEntry("Wed", 74.6f),
            WeightEntry("Thu", 75.1f)
        ),
        currentStreak = 12,
        longestStreak = 23,
        totalWorkoutsCompleted = 87,
        thisWeekWorkouts = 4,
        bodyMeasurements = BodyMeasurements(
            chest = 98f,
            waist = 84f,
            hips = 96f,
            leftArm = 34f,
            rightArm = 34.5f,
            leftThigh = 56f,
            rightThigh = 56.5f
        )
    )
}
