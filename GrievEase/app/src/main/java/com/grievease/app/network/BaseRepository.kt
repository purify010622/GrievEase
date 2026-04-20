package com.grievease.app.network

import com.grievease.app.data.TokenManager
import com.grievease.app.models.UserRole
import kotlinx.coroutines.runBlocking

/**
 * STEP 2 — Repositories
 * Each repository handles API calls, maps DTOs → domain models, and
 * surfaces a sealed Result to ViewModels.
 */

// ─────────────────────────────────────────────────────────────────────────────
// Base Repository — safe API call wrapper
// ─────────────────────────────────────────────────────────────────────────────
abstract class BaseRepository {

    protected suspend fun <T> safeApiCall(apiCall: suspend () -> retrofit2.Response<ApiResponse<T>>): Resource<T> {
        return try {
            val response = apiCall()
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.success == true && body.data != null) {
                    Resource.Success(body.data)
                } else {
                    Resource.Error(body?.message ?: body?.error ?: "Unknown error")
                }
            } else {
                when (response.code()) {
                    401 -> Resource.Unauthorized
                    403 -> Resource.Error("Access denied")
                    404 -> Resource.Error("Not found")
                    422 -> Resource.Error("Validation error")
                    500 -> Resource.Error("Server error, please try again")
                    else -> Resource.Error("Error ${response.code()}: ${response.message()}")
                }
            }
        } catch (e: java.net.UnknownHostException) {
            Resource.NetworkError("No internet connection")
        } catch (e: java.net.SocketTimeoutException) {
            Resource.NetworkError("Connection timed out")
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Unexpected error")
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Resource sealed class — UI state carrier
// ─────────────────────────────────────────────────────────────────────────────
sealed class Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val message: String) : Resource<Nothing>()
    data class NetworkError(val message: String) : Resource<Nothing>()
    object Unauthorized : Resource<Nothing>()
    object Loading : Resource<Nothing>()
}
