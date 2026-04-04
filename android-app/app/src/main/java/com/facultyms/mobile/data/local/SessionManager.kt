package com.facultyms.mobile.data.local

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.facultyms.mobile.data.remote.dto.UserDto

class SessionManager(context: Context) {
    private val prefs by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            context,
            PREF_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    fun saveSession(token: String, user: UserDto, isAdmin: Boolean) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_USER_ID, user.id)
            .putString(KEY_NAME, user.fullName)
            .putString(KEY_EMAIL, user.email)
            .putString(KEY_DEPARTMENT, user.department)
            .putString(KEY_PHOTO_URL, user.photoUrl)
            .putBoolean(KEY_IS_ADMIN, isAdmin)
            .apply()
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun isLoggedIn(): Boolean = !getToken().isNullOrBlank()

    fun getCachedUser(): UserDto? {
        val id = prefs.getString(KEY_USER_ID, null) ?: return null
        val name = prefs.getString(KEY_NAME, null) ?: return null
        val email = prefs.getString(KEY_EMAIL, null) ?: return null
        val department = prefs.getString(KEY_DEPARTMENT, null) ?: ""
        return UserDto(
            id = id,
            fullName = name,
            email = email,
            phoneNo = "",
            age = 0,
            gender = "",
            department = department,
            subjects = emptyList(),
            photoUrl = prefs.getString(KEY_PHOTO_URL, null),
        )
    }

    fun isAdmin(): Boolean = prefs.getBoolean(KEY_IS_ADMIN, false)

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREF_NAME = "faculty_session"
        private const val KEY_TOKEN = "token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_NAME = "name"
        private const val KEY_EMAIL = "email"
        private const val KEY_DEPARTMENT = "department"
        private const val KEY_PHOTO_URL = "photo_url"
        private const val KEY_IS_ADMIN = "is_admin"
    }
}
