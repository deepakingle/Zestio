package com.zestio.core.auth

import javax.inject.Inject
import javax.inject.Singleton

/**
 * In-memory holder for the current tenant (gym) and user context.
 * This is populated after a successful login and cleared on logout.
 *
 * Note: This data is not persisted across process restarts intentionally.
 * [TokenManager] handles persistence, and this context is re-populated from
 * the stored tokens on app start.
 */
@Singleton
class TenantContext @Inject constructor() {

    private var _gymId: String = ""
    private var _userId: String = ""
    private var _gymName: String = ""

    val gymId: String get() = _gymId
    val userId: String get() = _userId
    val gymName: String get() = _gymName

    val isInitialized: Boolean
        get() = _gymId.isNotBlank() && _userId.isNotBlank()

    /**
     * Updates the tenant context with new gym and user information.
     */
    fun update(gymId: String, userId: String, gymName: String = "") {
        _gymId = gymId
        _userId = userId
        _gymName = gymName
    }

    /**
     * Clears all tenant context data (call on logout).
     */
    fun clear() {
        _gymId = ""
        _userId = ""
        _gymName = ""
    }
}
