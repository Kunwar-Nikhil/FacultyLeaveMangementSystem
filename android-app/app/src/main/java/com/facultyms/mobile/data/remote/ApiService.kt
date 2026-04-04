package com.facultyms.mobile.data.remote

import com.facultyms.mobile.data.remote.dto.AdminLeavesResponse
import com.facultyms.mobile.data.remote.dto.ApiMessageResponse
import com.facultyms.mobile.data.remote.dto.ApplyLeaveRequest
import com.facultyms.mobile.data.remote.dto.AuthResponse
import com.facultyms.mobile.data.remote.dto.CurrentUserResponse
import com.facultyms.mobile.data.remote.dto.LeaveCountsResponse
import com.facultyms.mobile.data.remote.dto.LeaveTypeResponse
import com.facultyms.mobile.data.remote.dto.LoginRequest
import com.facultyms.mobile.data.remote.dto.MyLeavesResponse
import com.facultyms.mobile.data.remote.dto.NotificationsResponse
import com.facultyms.mobile.data.remote.dto.RemainingLeaveResponse
import com.facultyms.mobile.data.remote.dto.SignupRequest
import com.facultyms.mobile.data.remote.dto.UpdatePhotoRequest
import com.facultyms.mobile.data.remote.dto.UpdatePhotoResponse
import com.facultyms.mobile.data.remote.dto.UpdateLeaveStatusRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @POST("login")
    suspend fun login(@Body body: LoginRequest): Response<AuthResponse>

    @POST("signup")
    suspend fun signup(@Body body: SignupRequest): Response<AuthResponse>

    @GET("user")
    suspend fun getCurrentUser(): Response<CurrentUserResponse>

    @PUT("user/photo")
    suspend fun updateProfilePhoto(@Body body: UpdatePhotoRequest): Response<UpdatePhotoResponse>

    @POST("logout")
    suspend fun logout(): Response<ApiMessageResponse>

    @GET("leaves/my/counts")
    suspend fun getMyLeaveCounts(): Response<LeaveCountsResponse>

    @GET("leaves/my")
    suspend fun getMyLeaves(): Response<MyLeavesResponse>

    @GET("leave-types")
    suspend fun getLeaveTypes(): Response<LeaveTypeResponse>

    @GET("leaves/notifications/pending")
    suspend fun getNotifications(): Response<NotificationsResponse>

    @GET("leaves/remaining/{typeId}")
    suspend fun getRemainingLeave(@Path("typeId") typeId: String): Response<RemainingLeaveResponse>

    @POST("leaves/apply")
    suspend fun applyLeave(@Body body: ApplyLeaveRequest): Response<ApiMessageResponse>

    @GET("leaves")
    suspend fun getAdminLeaves(): Response<AdminLeavesResponse>

    @PUT("leaves/{id}/status")
    suspend fun updateLeaveStatus(
        @Path("id") leaveId: String,
        @Body body: UpdateLeaveStatusRequest,
    ): Response<ApiMessageResponse>

    @PUT("leaves/{id}/mark-notified")
    suspend fun markNotificationShown(@Path("id") leaveId: String): Response<ApiMessageResponse>
}
