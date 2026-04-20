package com.grievease.app.network

import com.grievease.app.BuildConfig
import com.grievease.app.data.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * STEP 1 — RetrofitClient
 * Singleton Retrofit instance with:
 * - AuthInterceptor: attaches Bearer JWT to every request
 * - TokenAuthenticator: auto-refreshes token on 401 and retries
 * - HttpLoggingInterceptor: full request/response logging in debug
 */
object RetrofitClient {

    // Use 10.0.2.2 for emulator (maps to localhost on host machine)
    // Use your LAN IP (e.g. 192.168.1.5) for physical device
    private val BASE_URL = BuildConfig.BASE_URL

    private lateinit var tokenManager: TokenManager

    fun init(tm: TokenManager) {
        tokenManager = tm
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
        else HttpLoggingInterceptor.Level.NONE
    }

    /**
     * AuthInterceptor — Adds "Authorization: Bearer <token>" header to every request
     */
    private val authInterceptor = okhttp3.Interceptor { chain ->
        val token = runBlocking { tokenManager.getAccessToken() }
        val request = chain.request().newBuilder().apply {
            if (!token.isNullOrBlank()) {
                addHeader("Authorization", "Bearer $token")
            }
            addHeader("Content-Type", "application/json")
            addHeader("Accept", "application/json")
        }.build()
        chain.proceed(request)
    }

    /**
     * TokenAuthenticator — Called automatically on 401 Unauthorized.
     * Attempts to refresh the access token using the refresh token,
     * then retries the original request with the new token.
     */
    private val tokenAuthenticator = Authenticator { _, response ->
        // Avoid infinite loop: if refresh itself returns 401, give up
        if (response.request.header("X-Retry-With-Refresh") != null) return@Authenticator null

        val newAccessToken = runBlocking {
            try {
                val refreshToken = tokenManager.getRefreshToken() ?: return@runBlocking null
                val refreshResponse = getUnauthenticatedService()
                    .refreshToken(RefreshRequest(refreshToken))
                if (refreshResponse.isSuccessful && refreshResponse.body()?.success == true) {
                    val tokens = refreshResponse.body()?.data
                    tokens?.accessToken?.also { tokenManager.saveAccessToken(it) }
                    tokens?.refreshToken?.also { tokenManager.saveRefreshToken(it) }
                    tokens?.accessToken
                } else {
                    tokenManager.clearTokens()
                    null
                }
            } catch (e: Exception) {
                tokenManager.clearTokens()
                null
            }
        }

        newAccessToken?.let {
            response.request.newBuilder()
                .header("Authorization", "Bearer $it")
                .header("X-Retry-With-Refresh", "true")
                .build()
        }
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    // The primary authenticated service
    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    // Unauthenticated client for login / token refresh
    private fun getUnauthenticatedService(): ApiService {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(
                OkHttpClient.Builder()
                    .addInterceptor(loggingInterceptor)
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .build()
            )
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}

// Simple request wrapper used internally by TokenAuthenticator
data class RefreshRequest(val refreshToken: String)
