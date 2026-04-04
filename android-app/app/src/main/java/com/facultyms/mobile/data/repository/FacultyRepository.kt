package com.facultyms.mobile.data.repository

import com.facultyms.mobile.data.local.SessionManager
import com.facultyms.mobile.core.AppResult
import com.facultyms.mobile.data.remote.ApiService
import com.facultyms.mobile.data.remote.dto.AdminLeavesResponse
import com.facultyms.mobile.data.remote.dto.ApplyLeaveRequest
import com.facultyms.mobile.data.remote.dto.LeaveCountsResponse
import com.facultyms.mobile.data.remote.dto.LeaveTypeResponse
import com.facultyms.mobile.data.remote.dto.LoginRequest
import com.facultyms.mobile.data.remote.dto.MyLeavesResponse
import com.facultyms.mobile.data.remote.dto.NotificationsResponse
import com.facultyms.mobile.data.remote.dto.RemainingLeaveResponse
import com.facultyms.mobile.data.remote.dto.SignupRequest
import com.facultyms.mobile.data.remote.dto.UpdatePhotoRequest
import com.facultyms.mobile.data.remote.dto.UpdateLeaveStatusRequest
import com.facultyms.mobile.data.remote.dto.UserDto
import com.facultyms.mobile.domain.model.UserSession
import org.json.JSONObject
import retrofit2.Response

class FacultyRepository(
    private val api: ApiService,
    private val sessionManager: SessionManager,
) {
    suspend fun login(
        email: String,
        password: String,
        asAdmin: Boolean,
    ): AppResult<UserSession> {
        val response = safeApiCall {
            api.login(
                LoginRequest(
                    email = email,
                    password = password,
                    role = if (asAdmin) "admin" else null,
                ),
            )
        }

        return when (response) {
            is AppResult.Error -> response
            is AppResult.Success -> {
                val body = response.data
                val user = body.user
                val token = body.token
                if (!body.success || user == null || token.isNullOrBlank()) {
                    AppResult.Error(body.message ?: "Login failed")
                } else {
                    val isAdmin = fetchVerifiedAdminFlag()
                    sessionManager.saveSession(token, user, isAdmin)
                    AppResult.Success(UserSession(user, token, isAdmin))
                }
            }
        }
    }

    suspend fun signup(body: SignupRequest): AppResult<UserSession> {
        val response = safeApiCall { api.signup(body) }

        return when (response) {
            is AppResult.Error -> response
            is AppResult.Success -> {
                val data = response.data
                val user = data.user
                val token = data.token
                if (!data.success || user == null || token.isNullOrBlank()) {
                    AppResult.Error(data.message ?: "Signup failed")
                } else {
                    sessionManager.saveSession(token, user, false)
                    AppResult.Success(UserSession(user, token, false))
                }
            }
        }
    }

    suspend fun restoreSession(): AppResult<UserSession> {
        if (!sessionManager.isLoggedIn()) {
            return AppResult.Error("No active session")
        }

        val response = safeApiCall { api.getCurrentUser() }
        return when (response) {
            is AppResult.Error -> {
                if (response.code == 401) {
                    sessionManager.clear()
                }
                response
            }

            is AppResult.Success -> {
                val body = response.data
                val user = body.user ?: return AppResult.Error("User not found")
                val token = sessionManager.getToken().orEmpty()
                val isAdmin = body.isAdmin == true
                sessionManager.saveSession(token, user, isAdmin)
                AppResult.Success(UserSession(user, token, isAdmin))
            }
        }
    }

    fun getCachedSession(): UserSession? {
        val user = sessionManager.getCachedUser() ?: return null
        val token = sessionManager.getToken() ?: return null
        return UserSession(user, token, sessionManager.isAdmin())
    }

    suspend fun logout(): AppResult<String> {
        safeApiCall { api.logout() }
        sessionManager.clear()
        return AppResult.Success("Logged out")
    }

    suspend fun updateProfilePhoto(photoUrl: String): AppResult<UserDto> {
        val response = safeApiCall { api.updateProfilePhoto(UpdatePhotoRequest(photoUrl = photoUrl)) }
        return when (response) {
            is AppResult.Error -> response
            is AppResult.Success -> {
                val user = response.data.user
                if (!response.data.success || user == null) {
                    AppResult.Error(response.data.message ?: "Failed to update photo")
                } else {
                    val token = sessionManager.getToken().orEmpty()
                    sessionManager.saveSession(token, user, sessionManager.isAdmin())
                    AppResult.Success(user)
                }
            }
        }
    }

    suspend fun getMyLeaveCounts(): AppResult<LeaveCountsResponse> = safeApiCall { api.getMyLeaveCounts() }

    suspend fun getMyLeaves(): AppResult<MyLeavesResponse> = safeApiCall { api.getMyLeaves() }

    suspend fun getLeaveTypes(): AppResult<LeaveTypeResponse> = safeApiCall { api.getLeaveTypes() }

    suspend fun getNotifications(): AppResult<NotificationsResponse> = safeApiCall { api.getNotifications() }

    suspend fun getRemainingLeave(typeId: String): AppResult<RemainingLeaveResponse> =
        safeApiCall { api.getRemainingLeave(typeId) }

    suspend fun applyLeave(request: ApplyLeaveRequest): AppResult<String> {
        val response = safeApiCall { api.applyLeave(request) }
        return when (response) {
            is AppResult.Error -> response
            is AppResult.Success -> {
                AppResult.Success(response.data.message ?: "Leave applied successfully")
            }
        }
    }

    suspend fun getAdminLeaves(): AppResult<AdminLeavesResponse> = safeApiCall { api.getAdminLeaves() }

    suspend fun updateLeaveStatus(leaveId: String, status: String): AppResult<String> {
        val response = safeApiCall {
            api.updateLeaveStatus(leaveId, UpdateLeaveStatusRequest(status))
        }
        return when (response) {
            is AppResult.Error -> response
            is AppResult.Success -> AppResult.Success(response.data.message ?: "Updated")
        }
    }

    suspend fun markNotificationShown(leaveId: String): AppResult<String> {
        val response = safeApiCall { api.markNotificationShown(leaveId) }
        return when (response) {
            is AppResult.Error -> response
            is AppResult.Success -> AppResult.Success(response.data.message ?: "Updated")
        }
    }

    private suspend fun fetchVerifiedAdminFlag(): Boolean {
        val meResponse = safeApiCall { api.getCurrentUser() }
        return (meResponse as? AppResult.Success)?.data?.isAdmin == true
    }

    private suspend fun <T> safeApiCall(call: suspend () -> Response<T>): AppResult<T> {
        return try {
            val response = call()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                AppResult.Success(body)
            } else {
                AppResult.Error(
                    message = extractError(response),
                    code = response.code(),
                )
            }
        } catch (e: Exception) {
            AppResult.Error(
                message = e.message ?: "Network error",
                throwable = e,
            )
        }
    }

    private fun <T> extractError(response: Response<T>): String {
        val errorRaw = response.errorBody()?.string().orEmpty()
        if (errorRaw.isBlank()) return "Request failed (${response.code()})"

        return try {
            val json = JSONObject(errorRaw)
            json.optString("message")
                .ifBlank { json.optString("error") }
                .ifBlank { "Request failed (${response.code()})" }
        } catch (_: Exception) {
            "Request failed (${response.code()})"
        }
    }
}
