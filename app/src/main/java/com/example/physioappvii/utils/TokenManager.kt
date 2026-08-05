package com.example.physioappvii.utils

import android.content.Context
import android.content.SharedPreferences
import android.util.Log

class TokenManager(private val context: Context) {
    companion object {
        private const val PREFS_NAME = "auth_prefs"
        private const val KEY_AUTH_TOKEN = "auth_token"
        private const val KEY_USER_TYPE = "user_type"
    }

    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun saveAuthData(token: String, userType:String) {
        Log.d(
            "TOKEN_DEBUG",
            "Saving Token = $token"
        )

        Log.d(
            "TOKEN_DEBUG",
            "Saving UserType = $userType"
        )
        prefs.edit().apply {
            putString(KEY_AUTH_TOKEN, token)
            putString(KEY_USER_TYPE, userType)
            apply()
        }
    }

    fun getUserType(): String? {
        return prefs.getString(KEY_USER_TYPE, null)
    }

    fun getToken(): String? {
        return prefs.getString(KEY_AUTH_TOKEN, null)
    }

    fun clearAuthData() {
        prefs.edit().clear().apply()
    }

    fun isLoggedIn(): Boolean {
        return !getToken().isNullOrEmpty()
    }
}