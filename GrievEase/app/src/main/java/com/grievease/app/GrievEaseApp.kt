package com.grievease.app

import android.app.Application
import com.grievease.app.data.TokenManager
import com.grievease.app.network.RetrofitClient
import com.grievease.app.viewmodels.ViewModelFactory
import com.grievease.app.socket.SocketManager

/**
 * Application class — initialises singletons in the correct order:
 * 1. TokenManager (DataStore)
 * 2. RetrofitClient (needs TokenManager for interceptor)
 * 3. SocketManager (global real-time client)
 *
 * Access everywhere via: (application as GrievEaseApp).vmFactory
 */
class GrievEaseApp : Application() {

    lateinit var tokenManager: TokenManager
    lateinit var vmFactory: ViewModelFactory

    override fun onCreate() {
        super.onCreate()

        tokenManager = TokenManager(applicationContext)

        // Init Retrofit with the token manager
        RetrofitClient.init(tokenManager)

        // ViewModel factory — passed to every Activity/Fragment
        vmFactory = ViewModelFactory(RetrofitClient.apiService, tokenManager)

        // Initialise Socket.io (connects lazily on first use)
        SocketManager.init(tokenManager)
    }
}
