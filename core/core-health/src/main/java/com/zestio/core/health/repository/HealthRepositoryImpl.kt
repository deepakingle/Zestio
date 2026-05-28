package com.zestio.core.health.repository

import com.zestio.core.health.HealthConnectManager
import com.zestio.core.health.model.DailyHealthSnapshot
import com.zestio.core.health.model.HealthConnectAvailability
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HealthRepositoryImpl @Inject constructor(
    private val manager: HealthConnectManager
) : HealthRepository {

    override val availability: HealthConnectAvailability
        get() = manager.availability

    override suspend fun hasAllPermissions(): Boolean =
        manager.hasAllPermissions()

    override suspend fun getMissingPermissions(): Set<String> {
        val granted = manager.getGrantedPermissions()
        return manager.permissions - granted
    }

    override suspend fun getTodaySnapshot(): DailyHealthSnapshot =
        manager.readTodaySnapshot()

    override fun observeTodaySnapshot(): Flow<DailyHealthSnapshot> = flow {
        emit(manager.readTodaySnapshot())
    }

    override suspend fun recordWeight(weightKg: Double) {
        manager.writeWeight(weightKg)
    }
}
