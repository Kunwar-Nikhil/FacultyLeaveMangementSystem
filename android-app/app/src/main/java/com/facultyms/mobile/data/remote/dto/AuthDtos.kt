package com.facultyms.mobile.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String,
    val role: String? = null,
)

data class SignupRequest(
    val fullName: String,
    val email: String,
    val phoneNo: String,
    val age: Int,
    val gender: String,
    val department: String,
    val subjects: List<String>,
    val password: String,
    val photoUrl: String? = null,
)

data class AuthResponse(
    val success: Boolean,
    val message: String? = null,
    val token: String? = null,
    val user: UserDto? = null,
)

data class CurrentUserResponse(
    val success: Boolean,
    val user: UserDto? = null,
    val isAdmin: Boolean? = false,
)

data class UpdatePhotoRequest(
    val photoUrl: String,
)

data class UpdatePhotoResponse(
    val success: Boolean,
    val message: String? = null,
    val user: UserDto? = null,
)

data class UserDto(
    @SerializedName("_id")
    val id: String,
    val fullName: String,
    val email: String,
    val phoneNo: String,
    val age: Int,
    val gender: String,
    val department: String,
    val subjects: List<String> = emptyList(),
    val photoUrl: String? = null,
)
