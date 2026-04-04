package com.facultyms.mobile.core

import android.content.Context
import com.facultyms.mobile.data.local.SessionManager
import com.facultyms.mobile.data.remote.ApiClient
import com.facultyms.mobile.data.repository.FacultyRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val sessionManager: SessionManager = SessionManager(appContext)
    private val apiService = ApiClient.create(sessionManager)
    val repository: FacultyRepository = FacultyRepository(apiService, sessionManager)
}
