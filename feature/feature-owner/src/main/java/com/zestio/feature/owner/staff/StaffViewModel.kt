package com.zestio.feature.owner.staff

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zestio.feature.owner.data.StaffRepository
import com.zestio.feature.owner.domain.StaffMember
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StaffViewModel @Inject constructor(
    private val staffRepository: StaffRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StaffUiState(isLoading = true))
    val uiState: StateFlow<StaffUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            staffRepository.staff.collect { staff ->
                _uiState.update { it.copy(isLoading = false, staff = staff) }
            }
        }
    }

    fun addStaff(member: StaffMember) {
        staffRepository.addStaff(member)
    }
}
