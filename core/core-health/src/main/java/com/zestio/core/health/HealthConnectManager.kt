package com.zestio.core.health

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.DistanceRecord
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.TotalCaloriesBurnedRecord
import androidx.health.connect.client.records.WeightRecord
import androidx.health.connect.client.records.metadata.Metadata as HcMetadata
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.zestio.core.health.model.DailyHealthSnapshot
import com.zestio.core.health.model.HealthConnectAvailability
import com.zestio.core.health.model.HEALTH_PERMISSIONS
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HealthConnectManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    val client: HealthConnectClient? by lazy {
        if (availability == HealthConnectAvailability.AVAILABLE) {
            HealthConnectClient.getOrCreate(context)
        } else null
    }

    val availability: HealthConnectAvailability by lazy {
        when (HealthConnectClient.getSdkStatus(context)) {
            HealthConnectClient.SDK_AVAILABLE -> HealthConnectAvailability.AVAILABLE
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED ->
                HealthConnectAvailability.NOT_INSTALLED
            else -> HealthConnectAvailability.NOT_SUPPORTED
        }
    }

    /** The full set of permissions this app requests. */
    val permissions: Set<String> = HEALTH_PERMISSIONS

    /**
     * Returns the subset of [permissions] that have already been granted.
     */
    suspend fun getGrantedPermissions(): Set<String> {
        return client?.permissionController?.getGrantedPermissions() ?: emptySet()
    }

    /** True if all required permissions are granted. */
    suspend fun hasAllPermissions(): Boolean =
        getGrantedPermissions().containsAll(permissions)

    /**
     * Reads today's aggregated health data.
     * Falls back to zeros if Health Connect is unavailable or permissions are missing.
     */
    suspend fun readTodaySnapshot(): DailyHealthSnapshot {
        val c = client ?: return DailyHealthSnapshot()
        if (!hasAllPermissions()) return DailyHealthSnapshot()

        val midnight = ZonedDateTime.now(ZoneId.systemDefault())
            .toLocalDate()
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
        val now = Instant.now()
        val timeFilter = TimeRangeFilter.between(midnight, now)

        return try {
            // Steps
            val stepsResult = c.aggregate(
                AggregateRequest(
                    metrics = setOf(StepsRecord.COUNT_TOTAL),
                    timeRangeFilter = timeFilter
                )
            )
            val steps = stepsResult[StepsRecord.COUNT_TOTAL] ?: 0L

            // Active calories
            val calResult = c.aggregate(
                AggregateRequest(
                    metrics = setOf(ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL),
                    timeRangeFilter = timeFilter
                )
            )
            val calories = calResult[ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL]
                ?.inKilocalories ?: 0.0

            // Distance
            val distResult = c.aggregate(
                AggregateRequest(
                    metrics = setOf(DistanceRecord.DISTANCE_TOTAL),
                    timeRangeFilter = timeFilter
                )
            )
            val distance = distResult[DistanceRecord.DISTANCE_TOTAL]?.inMeters ?: 0.0

            // Latest weight (read single record)
            val weightRecords = c.readRecords(
                ReadRecordsRequest(
                    recordType = WeightRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(
                        midnight.minusSeconds(30L * 24 * 3600), // last 30 days
                        now
                    ),
                    ascendingOrder = false
                )
            ).records
            val latestWeight = weightRecords.firstOrNull()?.weight?.inKilograms

            // Latest heart rate (last sample today)
            val hrRecords = c.readRecords(
                ReadRecordsRequest(
                    recordType = HeartRateRecord::class,
                    timeRangeFilter = timeFilter,
                    ascendingOrder = false
                )
            ).records
            val avgHr = if (hrRecords.isNotEmpty()) {
                hrRecords.flatMap { it.samples }.map { it.beatsPerMinute }.average().toInt()
            } else null

            // Sleep last night: from yesterday's 18:00 to now
            val sleepStart = midnight.minusSeconds(6 * 3600)
            val sleepRecords = c.readRecords(
                ReadRecordsRequest(
                    recordType = SleepSessionRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(sleepStart, now)
                )
            ).records
            val sleepHours = if (sleepRecords.isNotEmpty()) {
                sleepRecords.sumOf {
                    (it.endTime.epochSecond - it.startTime.epochSecond) / 3600.0
                }
            } else null

            DailyHealthSnapshot(
                stepsToday = steps,
                caloriesBurned = calories,
                distanceMeters = distance,
                heartRateAvgBpm = avgHr,
                sleepHours = sleepHours,
                latestWeightKg = latestWeight
            )
        } catch (e: Exception) {
            // Gracefully degrade — return zeros rather than crashing the UI
            DailyHealthSnapshot()
        }
    }

    /**
     * Writes a body weight measurement to Health Connect.
     */
    suspend fun writeWeight(weightKg: Double, time: Instant = Instant.now()) {
        val c = client ?: return
        try {
            c.insertRecords(
                listOf(
                    WeightRecord(
                        weight = androidx.health.connect.client.units.Mass.kilograms(weightKg),
                        time = time,
                        zoneOffset = ZoneId.systemDefault().rules.getOffset(time),
                        metadata = HcMetadata.manualEntry()
                    )
                )
            )
        } catch (_: Exception) { /* no-op */ }
    }
}
