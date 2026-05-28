package com.zestio.core.data.network.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.zestio.core.domain.model.User
import com.zestio.core.domain.model.UserRole

@JsonClass(generateAdapter = true)
data class UserDto(
    @Json(name = "id")
    val id: String,
    @Json(name = "name")
    val name: String,
    @Json(name = "email")
    val email: String,
    @Json(name = "phone")
    val phone: String?,
    @Json(name = "role")
    val role: String,
    @Json(name = "gym_id")
    val gymId: String,
    @Json(name = "profile_photo_url")
    val profilePhotoUrl: String?,
    @Json(name = "is_active")
    val isActive: Boolean,
    @Json(name = "created_at")
    val createdAt: Long
) {

    fun toDomain(): User = User(
        id = id,
        name = name,
        email = email,
        phone = phone,
        role = UserRole.valueOf(role.uppercase()),
        gymId = gymId,
        profilePhotoUrl = profilePhotoUrl,
        isActive = isActive,
        createdAt = createdAt
    )
}
