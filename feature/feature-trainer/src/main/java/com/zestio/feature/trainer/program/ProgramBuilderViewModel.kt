package com.zestio.feature.trainer.program

import androidx.lifecycle.ViewModel
import com.zestio.core.data.repository.AssignedDay
import com.zestio.core.data.repository.ProgramAssignment
import com.zestio.core.data.repository.ProgramAssignmentRepository
import com.zestio.feature.trainer.data.TrainerMockData
import com.zestio.feature.trainer.domain.ProgramCategory
import com.zestio.feature.trainer.domain.ProgramDay
import com.zestio.feature.trainer.domain.WorkoutProgram
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ProgramBuilderViewModel @Inject constructor(
    private val programAssignmentRepo: ProgramAssignmentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProgramBuilderUiState())
    val uiState: StateFlow<ProgramBuilderUiState> = _uiState.asStateFlow()

    init {
        _uiState.update { it.copy(isLoading = false, programs = TrainerMockData.programs) }
    }

    fun selectProgram(id: String?) {
        _uiState.update { it.copy(selectedProgramId = id) }
    }

    fun createProgram(
        name: String,
        goal: String,
        category: ProgramCategory,
        durationWeeks: Int,
        daysPerWeek: Int
    ) {
        val newProgram = WorkoutProgram(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            goal = goal.trim(),
            durationWeeks = durationWeeks,
            daysPerWeek = daysPerWeek,
            assignedCount = 0,
            category = category,
            days = emptyList()
        )
        _uiState.update { state ->
            state.copy(
                programs = listOf(newProgram) + state.programs,
                selectedProgramId = newProgram.id
            )
        }
    }

    fun updateProgram(id: String, name: String, goal: String, days: List<ProgramDay>) {
        _uiState.update { state ->
            val updated = state.programs.map { p ->
                if (p.id == id) p.copy(name = name.trim(), goal = goal.trim(), days = days) else p
            }
            state.copy(programs = updated)
        }
    }

    fun assignProgramToTrainees(programId: String, programName: String, programGoal: String, selectedTrainees: List<Pair<String, String>>, programDays: List<ProgramDay>) {
        val assignedDays = programDays.map { day ->
            AssignedDay(
                dayLabel = day.dayLabel,
                focus = day.focus,
                exerciseCount = day.exercises.size
            )
        }
        selectedTrainees.forEach { (id, name) ->
            programAssignmentRepo.assign(
                ProgramAssignment(
                    traineeId = id,
                    traineeName = name,
                    programId = programId,
                    programName = programName,
                    programGoal = programGoal,
                    days = assignedDays
                )
            )
        }
        // Update assignedCount on the program
        _uiState.update { state ->
            state.copy(programs = state.programs.map { p ->
                if (p.id == programId) p.copy(assignedCount = programAssignmentRepo.getAssignmentsForProgram(programId).size) else p
            })
        }
    }
}
