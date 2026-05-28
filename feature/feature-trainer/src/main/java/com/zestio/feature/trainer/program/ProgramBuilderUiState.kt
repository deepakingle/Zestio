package com.zestio.feature.trainer.program

import com.zestio.feature.trainer.domain.WorkoutProgram

data class ProgramBuilderUiState(
    val isLoading: Boolean = true,
    val programs: List<WorkoutProgram> = emptyList(),
    val selectedProgramId: String? = null
) {
    val selectedProgram get() = programs.find { it.id == selectedProgramId }
}
