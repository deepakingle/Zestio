package com.zestio.feature.owner.data

import com.zestio.feature.owner.domain.Member
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MemberRepository @Inject constructor() {
    private val _members = MutableStateFlow<List<Member>>(OwnerMockData.members)
    val members: StateFlow<List<Member>> = _members.asStateFlow()

    fun addMember(member: Member) {
        _members.value = _members.value + member
    }
}
