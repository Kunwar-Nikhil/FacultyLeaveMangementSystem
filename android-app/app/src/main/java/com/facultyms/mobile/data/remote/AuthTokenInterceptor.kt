package com.facultyms.mobile.data.remote

import com.facultyms.mobile.data.local.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthTokenInterceptor(
    private val sessionManager: SessionManager,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = sessionManager.getToken()
        val original = chain.request()

        val request = if (token.isNullOrBlank()) {
            original
        } else {
            original.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        }

        return chain.proceed(request)
    }
}
