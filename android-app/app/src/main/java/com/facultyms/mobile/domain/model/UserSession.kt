package com.facultyms.mobile.domain.model

import com.facultyms.mobile.data.remote.dto.UserDto

data class UserSession(
    val user: UserDto,
    val token: String,
    val isAdmin: Boolean,
)
