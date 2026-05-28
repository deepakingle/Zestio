package com.zestio.core.health.model

/**
 * Aggregated daily health snapshot read from Health Connect.
 */
data class DailyHealthSnapshot(
    val stepsToday: Long = 0L,
    val stepsGoal: Long = 10_000L,
    val caloriesBurned: Double = 0.0,
    val distanceMeters: Double = 0.0,
    val heartRateAvgBpm: Int? = null,
    val sleepHours: Double? = null,
    val latestWeightKg: Double? = null
)

/** Availability of the Health Connect SDK on this device/OS version. */
enum class HealthConnectAvailability {
    AVAILABLE,
    NOT_INSTALLED,   // App not installed — send user to Play Store
    NOT_SUPPORTED    // API < 26 (should never happen given minSdk=26)
}

/** Set of permissions Zestio requires from Health Connect. */
val HEALTH_PERMISSIONS = setOf(
    "android.permission.health.READ_STEPS",
    "android.permission.health.READ_HEART_RATE",
    "android.permission.health.READ_SLEEP",
    "android.permission.health.READ_WEIGHT",
    "android.permission.health.READ_TOTAL_CALORIES_BURNED",
    "android.permission.health.READ_ACTIVE_CALORIES_BURNED",
    "android.permission.health.READ_DISTANCE",
    "android.permission.health.WRITE_WEIGHT"
)
