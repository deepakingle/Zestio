package com.zestio.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.zestio.core.domain.model.User
import com.zestio.core.domain.model.UserRole

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val email: String,
    val phone: String?,
    val role: String,
    val gymId: String,
    val profilePhotoUrl: String?,
    val isActive: Boolean,
    val createdAt: Long
) {

    fun toDomain(): User = User(
        id = id,
        name = name,
        email = email,
        phone = phone,
        role = UserRole.valueOf(role),
        gymId = gymId,
        profilePhotoUrl = profilePhotoUrl,
        isActive = isActive,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(user: User): UserEntity = UserEntity(
            id = user.id,
            name = user.name,
            email = user.email,
            phone = user.phone,
            role = user.role.name,
            gymId = user.gymId,
            profilePhotoUrl = user.profilePhotoUrl,
            isActive = user.isActive,
            createdAt = user.createdAt
        )
    }
}
