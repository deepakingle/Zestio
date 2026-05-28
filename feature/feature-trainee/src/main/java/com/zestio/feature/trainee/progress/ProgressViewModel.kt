package com.zestio.feature.trainee.progress

import androidx.lifecycle.ViewModel
import com.zestio.feature.trainee.data.TraineeMockData
import com.zestio.feature.trainee.domain.WeightEntry
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class ProgressViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(ProgressUiState())
    val uiState: StateFlow<ProgressUiState> = _uiState.asStateFlow()

    init {
        _uiState.value = ProgressUiState(
            isLoading = false,
            data = TraineeMockData.progressData.copy(
                weeklyWeightLog = TraineeMockData.progressData.weeklyWeightLog.toMutableList()
            )
        )
    }

    fun logWeight(weightKg: Float) {
        val current = _uiState.value.data ?: return
        val today = java.time.LocalDate.now()
        val dayLabel = today.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() }
        val newEntry = WeightEntry(dayLabel, weightKg)
        // Replace today's entry if it exists, otherwise append
        val updatedLog = current.weeklyWeightLog.toMutableList()
        val todayIndex = updatedLog.indexOfFirst { it.date == dayLabel }
        if (todayIndex >= 0) updatedLog[todayIndex] = newEntry else updatedLog.add(newEntry)
        // Keep last 7 entries
        val trimmed = if (updatedLog.size > 7) updatedLog.takeLast(7) else updatedLog
        _uiState.update { it.copy(data = current.copy(currentWeight = weightKg, weeklyWeightLog = trimmed)) }
    }

    fun logMeasurements(
        chest: Float?,
        waist: Float?,
        hips: Float?,
        leftArm: Float?,
        rightArm: Float?,
        leftThigh: Float?,
        rightThigh: Float?
    ) {
        val current = _uiState.value.data ?: return
        val updated = current.bodyMeasurements.copy(
            chest = chest ?: current.bodyMeasurements.chest,
            waist = waist ?: current.bodyMeasurements.waist,
            hips = hips ?: current.bodyMeasurements.hips,
            leftArm = leftArm ?: current.bodyMeasurements.leftArm,
            rightArm = rightArm ?: current.bodyMeasurements.rightArm,
            leftThigh = leftThigh ?: current.bodyMeasurements.leftThigh,
            rightThigh = rightThigh ?: current.bodyMeasurements.rightThigh
        )
        _uiState.update { it.copy(data = current.copy(bodyMeasurements = updated)) }
    }
}
