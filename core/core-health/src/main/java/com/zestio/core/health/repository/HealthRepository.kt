package com.zestio.core.health.repository

import com.zestio.core.health.model.DailyHealthSnapshot
import com.zestio.core.health.model.HealthConnectAvailability
import kotlinx.coroutines.flow.Flow

interface HealthRepository {

    /** Current SDK availability on this device. */
    val availability: HealthConnectAvailability

    /** Whether all required permissions have been granted. */
    suspend fun hasAllPermissions(): Boolean

    /** Returns the set of not-yet-granted Health Connect permissions. */
    suspend fun getMissingPermissions(): Set<String>

    /** Polls today's health snapshot (steps, calories, HR, sleep, weight). */
    suspend fun getTodaySnapshot(): DailyHealthSnapshot

    /**
     * Emits a fresh [DailyHealthSnapshot] whenever the caller collects.
     * Use in a ViewModel that wants to keep the UI live.
     */
    fun observeTodaySnapshot(): Flow<DailyHealthSnapshot>

    /** Persists a new body weight reading to Health Connect. */
    suspend fun recordWeight(weightKg: Double)
}
