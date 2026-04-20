package com.grievease.app.data

import android.content.Context
import android.content.SharedPreferences
import com.grievease.app.models.UserRole

/**
 * AppPreferences - Manages user session and app settings via SharedPreferences.
 * In production, sensitive data would be encrypted using EncryptedSharedPreferences.
 */
class AppPreferences(context: Context) {

    companion object {
        private const val PREFS_NAME = "grievease_prefs"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_REMEMBER_ME = "remember_me"
        private const val KEY_PUSH_NOTIFICATIONS = "push_notifications"
        private const val KEY_EMAIL_ALERTS = "email_alerts"
        private const val KEY_IN_APP_ALERTS = "in_app_alerts"
        private const val KEY_THEME = "app_theme"
        private const val KEY_LANGUAGE = "app_language"
    }

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var userId: String
        get() = prefs.getString(KEY_USER_ID, "") ?: ""
        set(value) = prefs.edit().putString(KEY_USER_ID, value).apply()

    var userName: String
        get() = prefs.getString(KEY_USER_NAME, "User") ?: "User"
        set(value) = prefs.edit().putString(KEY_USER_NAME, value).apply()

    var userEmail: String
        get() = prefs.getString(KEY_USER_EMAIL, "") ?: ""
        set(value) = prefs.edit().putString(KEY_USER_EMAIL, value).apply()

    var userRole: UserRole
        get() {
            val role = prefs.getString(KEY_USER_ROLE, UserRole.STUDENT.name) ?: UserRole.STUDENT.name
            return UserRole.valueOf(role)
        }
        set(value) = prefs.edit().putString(KEY_USER_ROLE, value.name).apply()

    var isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        set(value) = prefs.edit().putBoolean(KEY_IS_LOGGED_IN, value).apply()

    var rememberMe: Boolean
        get() = prefs.getBoolean(KEY_REMEMBER_ME, false)
        set(value) = prefs.edit().putBoolean(KEY_REMEMBER_ME, value).apply()

    var pushNotifications: Boolean
        get() = prefs.getBoolean(KEY_PUSH_NOTIFICATIONS, true)
        set(value) = prefs.edit().putBoolean(KEY_PUSH_NOTIFICATIONS, value).apply()

    var emailAlerts: Boolean
        get() = prefs.getBoolean(KEY_EMAIL_ALERTS, true)
        set(value) = prefs.edit().putBoolean(KEY_EMAIL_ALERTS, value).apply()

    var inAppAlerts: Boolean
        get() = prefs.getBoolean(KEY_IN_APP_ALERTS, true)
        set(value) = prefs.edit().putBoolean(KEY_IN_APP_ALERTS, value).apply()

    var appTheme: String
        get() = prefs.getString(KEY_THEME, "Light") ?: "Light"
        set(value) = prefs.edit().putString(KEY_THEME, value).apply()

    var appLanguage: String
        get() = prefs.getString(KEY_LANGUAGE, "English") ?: "English"
        set(value) = prefs.edit().putString(KEY_LANGUAGE, value).apply()

    fun saveUserSession(id: String, name: String, email: String, role: UserRole) {
        prefs.edit().apply {
            putString(KEY_USER_ID, id)
            putString(KEY_USER_NAME, name)
            putString(KEY_USER_EMAIL, email)
            putString(KEY_USER_ROLE, role.name)
            putBoolean(KEY_IS_LOGGED_IN, true)
            apply()
        }
    }

    fun clearSession() {
        val remember = rememberMe
        prefs.edit().clear().apply()
        rememberMe = remember
    }
}
