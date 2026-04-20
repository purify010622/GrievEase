package com.grievease.app.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.grievease.app.GrievEaseApp
import com.grievease.app.activities.AdminMainActivity
import com.grievease.app.activities.FacultyMainActivity
import com.grievease.app.activities.LoginActivity
import com.grievease.app.activities.StudentMainActivity
import kotlinx.coroutines.runBlocking

/**
 * AppNavigator - Role-based navigation using TokenManager (DataStore).
 * Reads the role saved during verifyOtp() to route to the correct main activity.
 */
object AppNavigator {

    /**
     * Navigates to the appropriate MainActivity based on the role stored in DataStore.
     * Called after successful OTP verification (tokens are already saved).
     */
    fun navigateToMain(context: Context) {
        val tokenManager = (context.applicationContext as GrievEaseApp).tokenManager

        // runBlocking is safe here — we're on the main thread just after OTP success animation
        val role = runBlocking { tokenManager.getUserRole() } ?: "student"

        val intent = when (role.lowercase()) {
            "faculty" -> Intent(context, FacultyMainActivity::class.java)
            "admin"   -> Intent(context, AdminMainActivity::class.java)
            else      -> Intent(context, StudentMainActivity::class.java)
        }
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        context.startActivity(intent)
        if (context is Activity) {
            context.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }

    /**
     * Clears all tokens and redirects to Login.
     */
    fun logout(context: Context) {
        val tokenManager = (context.applicationContext as GrievEaseApp).tokenManager
        runBlocking { tokenManager.clearTokens() }

        val intent = Intent(context, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        context.startActivity(intent)
        if (context is Activity) {
            context.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }

    /**
     * Checks DataStore to determine if the user is already logged in.
     * Used by SplashActivity to auto-navigate.
     */
    fun isLoggedIn(context: Context): Boolean {
        val tokenManager = (context.applicationContext as GrievEaseApp).tokenManager
        return runBlocking { tokenManager.isLoggedIn() }
    }
}
