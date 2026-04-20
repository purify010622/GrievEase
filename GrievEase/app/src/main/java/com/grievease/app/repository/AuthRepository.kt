package com.grievease.app.repository

import com.grievease.app.data.TokenManager
import com.grievease.app.models.UserRole
import com.grievease.app.network.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * STEP 2 — AuthRepository
 * Handles login, OTP verification, logout, token refresh, and FCM token registration.
 */
class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) : BaseRepository() {

    suspend fun login(universityId: String, password: String, role: String): Resource<LoginResponseDto> =
        withContext(Dispatchers.IO) {
            safeApiCall {
                api.login(LoginRequest(universityId, password, role))
            }
        }

    suspend fun verifyOtp(universityId: String, otp: String): Resource<AuthData> =
        withContext(Dispatchers.IO) {
            val result = safeApiCall {
                api.verifyOtp(OtpVerifyRequest(universityId, otp))
            }
            // On success, persist tokens
            if (result is Resource.Success) {
                val data = result.data
                tokenManager.saveUserSession(
                    id = data.user.id,
                    name = data.user.name,
                    email = data.user.email,
                    role = data.user.role,
                    accessToken = data.accessToken,
                    refreshToken = data.refreshToken
                )
            }
            result
        }

    suspend fun resendOtp(universityId: String): Resource<MessageData> =
        withContext(Dispatchers.IO) {
            safeApiCall { api.resendOtp(ResendOtpRequest(universityId)) }
        }

    suspend fun logout(): Resource<MessageData> =
        withContext(Dispatchers.IO) {
            val result = safeApiCall { api.logout() }
            tokenManager.clearTokens()
            result
        }

    suspend fun changePassword(current: String, new: String): Resource<MessageData> =
        withContext(Dispatchers.IO) {
            safeApiCall { api.changePassword(ChangePasswordRequest(current, new)) }
        }

    suspend fun registerFcmToken(fcmToken: String): Resource<MessageData> =
        withContext(Dispatchers.IO) {
            tokenManager.saveFcmToken(fcmToken)
            safeApiCall { api.registerFcmToken(FcmTokenRequest(fcmToken)) }
        }

    suspend fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()

    suspend fun getUserRole(): String? = tokenManager.getUserRole()
}
