package com.zestio.feature.trainee.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zestio.feature.trainee.data.TraineeMockData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WorkoutViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(WorkoutUiState())
    val uiState: StateFlow<WorkoutUiState> = _uiState.asStateFlow()
    private var restTimerJob: Job? = null

    init {
        _uiState.value = WorkoutUiState(
            isLoading = false,
            workout = TraineeMockData.todayWorkout,
            exercises = TraineeMockData.exercises
        )
    }

    fun completeSet(exerciseIndex: Int, setIndex: Int) {
        val exercises = _uiState.value.exercises.toMutableList()
        val exercise = exercises[exerciseIndex]
        val sets = exercise.sets.toMutableList()
        val set = sets[setIndex]
        sets[setIndex] = set.copy(
            completedReps = set.targetReps,
            completedWeight = set.targetWeight,
            isCompleted = true
        )
        exercises[exerciseIndex] = exercise.copy(sets = sets)
        _uiState.update { it.copy(exercises = exercises) }
        startRestTimer(exercise.restSeconds)
    }

    fun nextExercise() {
        val next = _uiState.value.currentExerciseIndex + 1
        if (next < _uiState.value.exercises.size) {
            restTimerJob?.cancel()
            _uiState.update {
                it.copy(
                    currentExerciseIndex = next,
                    isResting = false,
                    restSecondsRemaining = 0
                )
            }
        }
    }

    fun previousExercise() {
        val prev = _uiState.value.currentExerciseIndex - 1
        if (prev >= 0) {
            restTimerJob?.cancel()
            _uiState.update {
                it.copy(
                    currentExerciseIndex = prev,
                    isResting = false,
                    restSecondsRemaining = 0
                )
            }
        }
    }

    fun skipRest() {
        restTimerJob?.cancel()
        _uiState.update { it.copy(isResting = false, restSecondsRemaining = 0) }
    }

    private fun startRestTimer(seconds: Int) {
        restTimerJob?.cancel()
        _uiState.update { it.copy(isResting = true, restSecondsRemaining = seconds) }
        restTimerJob = viewModelScope.launch {
            for (remaining in seconds downTo 1) {
                _uiState.update { it.copy(restSecondsRemaining = remaining) }
                delay(1000)
            }
            _uiState.update { it.copy(isResting = false, restSecondsRemaining = 0) }
        }
    }
}
