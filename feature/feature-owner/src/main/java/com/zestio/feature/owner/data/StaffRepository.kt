package com.zestio.feature.owner.data

import com.zestio.feature.owner.domain.StaffMember
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StaffRepository @Inject constructor() {
    private val _staff = MutableStateFlow<List<StaffMember>>(OwnerMockData.staff)
    val staff: StateFlow<List<StaffMember>> = _staff.asStateFlow()

    fun addStaff(member: StaffMember) {
        _staff.value = _staff.value + member
    }
}
