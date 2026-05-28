package com.zestio.core.domain.model

data class User(
    val id: String,
    val name: String,
    val email: String,
    val phone: String?,
    val role: UserRole,
    val gymId: String,
    val profilePhotoUrl: String?,
    val isActive: Boolean,
    val createdAt: Long
)
