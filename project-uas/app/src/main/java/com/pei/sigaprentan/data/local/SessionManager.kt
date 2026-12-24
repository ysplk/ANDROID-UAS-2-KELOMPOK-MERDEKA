package com.pei.sigaprentan.data.local

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("sigap_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_TOKEN = "jwt_token"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_ROLE = "user_role" // citizen, admin, volunteer
    }

    fun saveAuthToken(token: String) {
        prefs.edit().putString(KEY_TOKEN, token).apply()
    }

    fun fetchAuthToken(): String? {
        val token = prefs.getString(KEY_TOKEN, null)
        return if (token.isNullOrEmpty() || token == "bearer_token_sigap_default") null else token
    }

    fun isLoggedIn(): Boolean {
        return fetchAuthToken() != null
    }

    fun saveUser(name: String, email: String, role: String) {
        prefs.edit()
            .putString(KEY_USER_NAME, name)
            .putString(KEY_USER_EMAIL, email)
            .putString(KEY_USER_ROLE, role)
            .apply()
    }

    fun getUserName(): String {
        return prefs.getString(KEY_USER_NAME, "Warga Pelapor") ?: "Warga Pelapor"
    }

    fun getUserEmail(): String {
        return prefs.getString(KEY_USER_EMAIL, "warga@sigap.com") ?: "warga@sigap.com"
    }

    fun getUserRole(): String {
        return prefs.getString(KEY_USER_ROLE, "citizen") ?: "citizen" // citizen or admin/volunteer
    }

    fun logout() {
        prefs.edit().clear().apply()
    }
}
