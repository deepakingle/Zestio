package com.zestio.core.domain.repository

import com.zestio.core.domain.model.User
import com.zestio.core.domain.model.UserRole
import kotlinx.coroutines.flow.Flow

interface AuthRepository {

    /**
     * Authenticates the user with email and password.
     * Returns [Result.success] with [User] on success, or [Result.failure] with an exception on error.
     */
    suspend fun login(email: String, password: String): Result<User>

    /**
     * Logs out the current user, clearing all tokens and session data.
     */
    suspend fun logout()

    /**
     * Returns the currently authenticated user, or null if not logged in.
     */
    suspend fun getCurrentUser(): User?

    /**
     * Returns a [Flow] that emits the current login state.
     * Emits true when the user is logged in, false otherwise.
     */
    fun isLoggedIn(): Flow<Boolean>

    /**
     * Returns the role of the currently authenticated user, or null if not logged in.
     */
    suspend fun getRole(): UserRole?
}
