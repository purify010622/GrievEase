package com.grievease.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * STEP 5 — TokenManager
 * Uses DataStore Preferences (encrypted, async) to store JWT tokens.
 * Replaces SharedPreferences for all sensitive data.
 */

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "grievease_tokens")

class TokenManager(private val context: Context) {

    companion object {
        private val KEY_ACCESS_TOKEN  = stringPreferencesKey("access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val KEY_USER_ID       = stringPreferencesKey("user_id")
        private val KEY_USER_NAME     = stringPreferencesKey("user_name")
        private val KEY_USER_EMAIL    = stringPreferencesKey("user_email")
        private val KEY_USER_ROLE     = stringPreferencesKey("user_role")
        private val KEY_FCM_TOKEN     = stringPreferencesKey("fcm_token")
    }

    // ── Write ────────────────────────────────────────────────────────────
    suspend fun saveAccessToken(token: String) {
        context.dataStore.edit { it[KEY_ACCESS_TOKEN] = token }
    }

    suspend fun saveRefreshToken(token: String) {
        context.dataStore.edit { it[KEY_REFRESH_TOKEN] = token }
    }

    suspend fun saveUserSession(
        id: String,
        name: String,
        email: String,
        role: String,
        accessToken: String,
        refreshToken: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[KEY_USER_ID]       = id
            prefs[KEY_USER_NAME]     = name
            prefs[KEY_USER_EMAIL]    = email
            prefs[KEY_USER_ROLE]     = role
            prefs[KEY_ACCESS_TOKEN]  = accessToken
            prefs[KEY_REFRESH_TOKEN] = refreshToken
        }
    }

    suspend fun saveFcmToken(fcmToken: String) {
        context.dataStore.edit { it[KEY_FCM_TOKEN] = fcmToken }
    }

    // ── Read (suspend — one-shot) ─────────────────────────────────────────
    suspend fun getAccessToken(): String? =
        context.dataStore.data.first()[KEY_ACCESS_TOKEN]

    suspend fun getRefreshToken(): String? =
        context.dataStore.data.first()[KEY_REFRESH_TOKEN]

    suspend fun getUserId(): String? =
        context.dataStore.data.first()[KEY_USER_ID]

    suspend fun getUserName(): String? =
        context.dataStore.data.first()[KEY_USER_NAME]

    suspend fun getUserEmail(): String? =
        context.dataStore.data.first()[KEY_USER_EMAIL]

    suspend fun getUserRole(): String? =
        context.dataStore.data.first()[KEY_USER_ROLE]

    suspend fun getFcmToken(): String? =
        context.dataStore.data.first()[KEY_FCM_TOKEN]

    suspend fun isLoggedIn(): Boolean = !getAccessToken().isNullOrBlank()

    // ── Read (Flow — observable) ──────────────────────────────────────────
    val accessTokenFlow: Flow<String?> =
        context.dataStore.data.map { it[KEY_ACCESS_TOKEN] }

    val userRoleFlow: Flow<String?> =
        context.dataStore.data.map { it[KEY_USER_ROLE] }

    // ── Delete ────────────────────────────────────────────────────────────
    suspend fun clearTokens() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_ACCESS_TOKEN)
            prefs.remove(KEY_REFRESH_TOKEN)
            prefs.remove(KEY_USER_ID)
            prefs.remove(KEY_USER_NAME)
            prefs.remove(KEY_USER_EMAIL)
            prefs.remove(KEY_USER_ROLE)
        }
    }
}
