package com.example.data.local

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("maha_athithi_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_ACCESS_TOKEN = "jwt_access_token"
        private const val KEY_REFRESH_TOKEN = "jwt_refresh_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_FULL_NAME = "full_name"
        private const val KEY_ROLE = "role"
        private const val KEY_ASSIGNED_DISTRICTS = "assigned_districts"
        private const val KEY_BACKEND_URL = "backend_base_url"
        private const val DEFAULT_BACKEND_URL = "https://ais-dev-rcvq3yxxvkhlbn5otjlkrs-871688916025.asia-east1.run.app"
    }

    fun saveSession(
        accessToken: String,
        refreshToken: String,
        userId: String,
        fullName: String,
        role: String,
        assignedDistricts: String,
        backendUrl: String? = null
    ) {
        prefs.edit().apply {
            putString(KEY_ACCESS_TOKEN, accessToken)
            putString(KEY_REFRESH_TOKEN, refreshToken)
            putString(KEY_USER_ID, userId)
            putString(KEY_FULL_NAME, fullName)
            putString(KEY_ROLE, role)
            putString(KEY_ASSIGNED_DISTRICTS, assignedDistricts)
            if (backendUrl != null) {
                putString(KEY_BACKEND_URL, backendUrl)
            }
            apply()
        }
    }

    fun hasValidSession(): Boolean {
        return getAccessToken() != null
    }

    fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)
    
    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)
    
    fun getUserId(): String? = prefs.getString(KEY_USER_ID, null)
    
    fun getFullName(): String? = prefs.getString(KEY_FULL_NAME, "Field Agent")
    
    fun getRole(): String? = prefs.getString(KEY_ROLE, "ENUMERATOR")
    
    fun getAssignedDistrictsString(): String = prefs.getString(KEY_ASSIGNED_DISTRICTS, "[\"Mumbai City\"]") ?: "[]"

    fun getAssignedDistrictsList(): List<String> {
        val str = getAssignedDistrictsString()
        return try {
            // Simple parse list of strings
            str.replace("[", "").replace("]", "").replace("\"", "").split(",")
                .map { it.trim() }.filter { it.isNotEmpty() }
        } catch (e: Exception) {
            listOf("Mumbai City")
        }
    }

    fun getBackendUrl(): String {
        return prefs.getString(KEY_BACKEND_URL, DEFAULT_BACKEND_URL) ?: DEFAULT_BACKEND_URL
    }

    fun updateBackendUrl(url: String) {
        prefs.edit().putString(KEY_BACKEND_URL, url).apply()
    }

    fun logout() {
        prefs.edit().clear().apply()
    }
}
