package com.zestio.feature.owner.members

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zestio.feature.owner.data.MemberRepository
import com.zestio.feature.owner.domain.Member
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MembersViewModel @Inject constructor(
    private val memberRepository: MemberRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MembersUiState(isLoading = true))
    val uiState: StateFlow<MembersUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            memberRepository.members.collect { members ->
                _uiState.update { it.copy(isLoading = false, members = members) }
            }
        }
    }

    fun onSearch(q: String) {
        _uiState.update { it.copy(filterQuery = q) }
    }

    fun addMember(member: Member) {
        memberRepository.addMember(member)
    }
}
