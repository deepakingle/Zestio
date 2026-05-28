package com.zestio.core.auth

import com.zestio.core.data.local.dao.UserDao
import com.zestio.core.data.local.entity.UserEntity
import com.zestio.core.data.network.ZestioApiService
import com.zestio.core.data.network.dto.LoginRequestDto
import com.zestio.core.domain.model.User
import com.zestio.core.domain.model.UserRole
import com.zestio.core.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val apiService: ZestioApiService,
    private val tokenManager: TokenManager,
    private val tenantContext: TenantContext,
    private val userDao: UserDao
) : AuthRepository {

    // ─── Demo accounts (no backend required) ─────────────────────────────────
    // Password for all demo accounts: demo123
    private val demoAccounts: Map<String, User> = mapOf(
        "owner@zestio.com" to User(
            id = "demo-owner-001", name = "Alex Kumar", email = "owner@zestio.com",
            phone = "+91-9876543210", role = UserRole.OWNER,
            gymId = "gym-demo-001", profilePhotoUrl = null,
            isActive = true, createdAt = System.currentTimeMillis()
        ),
        "trainer@zestio.com" to User(
            id = "demo-trainer-001", name = "Priya Sharma", email = "trainer@zestio.com",
            phone = "+91-9876543211", role = UserRole.TRAINER,
            gymId = "gym-demo-001", profilePhotoUrl = null,
            isActive = true, createdAt = System.currentTimeMillis()
        ),
        "dietitian@zestio.com" to User(
            id = "demo-diet-001", name = "Dr. Meera Iyer", email = "dietitian@zestio.com",
            phone = "+91-9876543212", role = UserRole.DIETITIAN,
            gymId = "gym-demo-001", profilePhotoUrl = null,
            isActive = true, createdAt = System.currentTimeMillis()
        ),
        "trainee@zestio.com" to User(
            id = "demo-trainee-001", name = "Rahul Verma", email = "trainee@zestio.com",
            phone = "+91-9876543213", role = UserRole.TRAINEE,
            gymId = "gym-demo-001", profilePhotoUrl = null,
            isActive = true, createdAt = System.currentTimeMillis()
        )
    )
    private val demoPassword = "demo123"

    override suspend fun login(email: String, password: String): Result<User> {
        // ── Demo login (offline, no network) ──────────────────────────────────
        val demoUser = demoAccounts[email.lowercase()]
        if (demoUser != null) {
            if (password != demoPassword) {
                return Result.failure(Exception("Incorrect password. Use: demo123"))
            }
            tokenManager.saveTokens(
                accessToken  = "demo-token-${demoUser.role.name.lowercase()}",
                refreshToken = "demo-refresh-${demoUser.role.name.lowercase()}",
                userId = demoUser.id,
                gymId  = demoUser.gymId
            )
            tenantContext.update(gymId = demoUser.gymId, userId = demoUser.id)
            userDao.insertUser(UserEntity.fromDomain(demoUser))
            return Result.success(demoUser)
        }

        // ── Real network login ─────────────────────────────────────────────────
        return try {
            val response = apiService.login(
                LoginRequestDto(email = email, password = password)
            )

            val user = response.user.toDomain()

            // Persist tokens
            tokenManager.saveTokens(
                accessToken = response.accessToken,
                refreshToken = response.refreshToken,
                userId = user.id,
                gymId = user.gymId
            )

            // Update in-memory tenant context
            tenantContext.update(gymId = user.gymId, userId = user.id)

            // Cache user in local database
            userDao.insertUser(UserEntity.fromDomain(user))

            Result.success(user)
        } catch (e: java.io.IOException) {
            Result.failure(
                Exception("Network error. Please check your connection.")
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout() {
        try {
            apiService.logout()
        } catch (_: Exception) {
            // Ignore API errors on logout — always clear local state
        } finally {
            tokenManager.clearTokens()
            tenantContext.clear()
            userDao.clearAllUsers()
        }
    }

    override suspend fun getCurrentUser(): User? {
        // First try local cache
        val cachedUser = userDao.getCurrentUser()
        if (cachedUser != null) return cachedUser.toDomain()

        // Fall back to network if we have a token
        val token = tokenManager.getAccessToken() ?: return null

        return try {
            val userDto = apiService.getCurrentUser()
            val user = userDto.toDomain()
            userDao.insertUser(UserEntity.fromDomain(user))

            // Refresh tenant context
            tenantContext.update(gymId = user.gymId, userId = user.id)

            user
        } catch (_: Exception) {
            null
        }
    }

    override fun isLoggedIn(): Flow<Boolean> {
        return tokenManager.isLoggedIn()
    }

    override suspend fun getRole(): UserRole? {
        return getCurrentUser()?.role
    }
}
