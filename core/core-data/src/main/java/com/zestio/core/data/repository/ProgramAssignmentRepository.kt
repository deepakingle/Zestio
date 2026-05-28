package com.zestio.core.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class AssignedDay(
    val dayLabel: String,
    val focus: String,
    val exerciseCount: Int
)

data class ProgramAssignment(
    val traineeId: String,
    val traineeName: String,
    val programId: String,
    val programName: String,
    val programGoal: String = "",
    val days: List<AssignedDay> = emptyList(),
    val assignedAt: Long = System.currentTimeMillis()
)

@Singleton
class ProgramAssignmentRepository @Inject constructor() {
    private val _assignments = MutableStateFlow<List<ProgramAssignment>>(emptyList())
    val assignments: StateFlow<List<ProgramAssignment>> = _assignments.asStateFlow()

    fun assign(assignment: ProgramAssignment) {
        // Replace any existing assignment for this trainee
        _assignments.value = _assignments.value.filter { it.traineeId != assignment.traineeId } + assignment
    }

    fun getAssignmentForTrainee(traineeId: String): ProgramAssignment? {
        return _assignments.value.find { it.traineeId == traineeId }
    }

    fun getAssignmentsForProgram(programId: String): List<ProgramAssignment> {
        return _assignments.value.filter { it.programId == programId }
    }
}
