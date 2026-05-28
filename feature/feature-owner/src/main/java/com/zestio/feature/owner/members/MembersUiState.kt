package com.zestio.feature.owner.members

import com.zestio.feature.owner.domain.Member

data class MembersUiState(
    val isLoading: Boolean = true,
    val members: List<Member> = emptyList(),
    val filterQuery: String = "",
    val error: String? = null
) {
    val filtered get() = if (filterQuery.isBlank()) members
    else members.filter { it.name.contains(filterQuery, ignoreCase = true) }
}
