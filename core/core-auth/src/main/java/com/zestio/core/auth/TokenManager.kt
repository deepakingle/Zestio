package com.zestio.core.auth

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenManager @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {

    companion object {
        private val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val KEY_USER_ID = stringPreferencesKey("user_id")
        private val KEY_GYM_ID = stringPreferencesKey("gym_id")
    }

    /**
     * Saves the access and refresh tokens along with user and gym identifiers.
     */
    suspend fun saveTokens(
        accessToken: String,
        refreshToken: String,
        userId: String,
        gymId: String
    ) {
        dataStore.edit { preferences ->
            preferences[KEY_ACCESS_TOKEN] = accessToken
            preferences[KEY_REFRESH_TOKEN] = refreshToken
            preferences[KEY_USER_ID] = userId
            preferences[KEY_GYM_ID] = gymId
        }
    }

    /**
     * Returns the stored access token, or null if not present.
     */
    suspend fun getAccessToken(): String? {
        return dataStore.data.map { it[KEY_ACCESS_TOKEN] }.firstOrNull()
    }

    /**
     * Returns the stored refresh token, or null if not present.
     */
    suspend fun getRefreshToken(): String? {
        return dataStore.data.map { it[KEY_REFRESH_TOKEN] }.firstOrNull()
    }

    /**
     * Returns the stored user ID, or null if not present.
     */
    suspend fun getUserId(): String? {
        return dataStore.data.map { it[KEY_USER_ID] }.firstOrNull()
    }

    /**
     * Returns the stored gym ID, or null if not present.
     */
    suspend fun getGymId(): String? {
        return dataStore.data.map { it[KEY_GYM_ID] }.firstOrNull()
    }

    /**
     * Observes the access token as a Flow.
     */
    fun observeAccessToken(): Flow<String?> {
        return dataStore.data.map { it[KEY_ACCESS_TOKEN] }
    }

    /**
     * Returns true if an access token is currently stored.
     */
    fun isLoggedIn(): Flow<Boolean> {
        return dataStore.data.map { preferences ->
            preferences[KEY_ACCESS_TOKEN]?.isNotBlank() == true
        }
    }

    /**
     * Clears all stored tokens and session data.
     */
    suspend fun clearTokens() {
        dataStore.edit { preferences ->
            preferences.remove(KEY_ACCESS_TOKEN)
            preferences.remove(KEY_REFRESH_TOKEN)
            preferences.remove(KEY_USER_ID)
            preferences.remove(KEY_GYM_ID)
        }
    }
}
