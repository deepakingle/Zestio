package com.zestio.feature.dietitian.domain

data class ClientCompliance(
    val clientId: String,
    val clientName: String,
    val weeklyRecords: List<DayCompliance>,
    val overallPercent: Int,
    val streakDays: Int
)

data class DayCompliance(
    val date: String,          // "Mon 19", "Tue 20" etc.
    val mealsLogged: Int,
    val mealsPlanned: Int,
    val caloriesConsumed: Int,
    val caloriesTarget: Int,
    val waterGlasses: Int,
    val status: DayStatus
) {
    val compliancePercent: Int get() = if (mealsPlanned == 0) 0
    else (mealsLogged * 100) / mealsPlanned
}

enum class DayStatus { COMPLIANT, PARTIAL, MISSED, FUTURE }
