package com.facultyms.mobile.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LeaveTypeResponse(
    val success: Boolean,
    val leaveTypes: List<LeaveTypeDto> = emptyList(),
)

data class LeaveTypeDto(
    @SerializedName("_id")
    val id: String,
    val name: String,
    val description: String? = null,
    val maxDays: Int,
    val requiresAttachment: Boolean = false,
)

data class LeaveCountsResponse(
    val success: Boolean,
    val counts: LeaveCountsDto,
)

data class LeaveCountsDto(
    val total: Int,
    val pending: Int,
    val approved: Int,
    val rejected: Int,
)

data class MyLeavesResponse(
    val success: Boolean,
    val count: Int? = null,
    val leaves: List<LeaveDto> = emptyList(),
)

data class NotificationsResponse(
    val success: Boolean,
    val notifications: List<LeaveDto> = emptyList(),
)

data class AdminLeavesResponse(
    val success: Boolean,
    val count: Int? = null,
    val leaves: List<LeaveDto> = emptyList(),
)

data class LeaveDto(
    @SerializedName("_id")
    val id: String,
    val user: UserLiteDto? = null,
    val leaveType: LeaveTypeLiteDto? = null,
    val fromDate: String,
    val toDate: String,
    val totalDays: Int,
    val reason: String,
    val status: String,
    val hodStatus: String? = null,
    val deanStatus: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

data class UserLiteDto(
    @SerializedName("_id")
    val id: String? = null,
    val fullName: String? = null,
    val email: String? = null,
    val department: String? = null,
)

data class LeaveTypeLiteDto(
    @SerializedName("_id")
    val id: String? = null,
    val name: String? = null,
    val maxDays: Int? = null,
    val requiresAttachment: Boolean? = null,
)

data class ApplyLeaveRequest(
    val leaveType: String,
    val fromDate: String,
    val toDate: String,
    val reason: String,
    val attachmentUrl: String? = null,
)

data class RemainingLeaveResponse(
    val success: Boolean,
    val maxDays: Int,
    val usedDays: Int,
    val remainingDays: Int,
)

data class UpdateLeaveStatusRequest(
    val status: String,
)
