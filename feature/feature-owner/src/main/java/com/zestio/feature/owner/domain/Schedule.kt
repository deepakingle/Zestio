package com.zestio.feature.owner.domain

data class ScheduleClass(
    val id: String,
    val name: String,
    val trainerName: String,
    val startTime: String,
    val durationMinutes: Int,
    val dayOfWeek: String,   // "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"
    val enrolledCount: Int,
    val maxCapacity: Int,
    val category: ClassCategory
) {
    val isFull: Boolean get() = enrolledCount >= maxCapacity
    val spotsLeft: Int get() = maxCapacity - enrolledCount
}

enum class ClassCategory(val display: String, val emoji: String) {
    YOGA("Yoga", "🧘"),
    HIIT("HIIT", "🔥"),
    CYCLING("Cycling", "🚴"),
    STRENGTH("Strength", "💪"),
    DANCE("Zumba", "💃"),
    MEDITATION("Meditation", "🌙")
}
