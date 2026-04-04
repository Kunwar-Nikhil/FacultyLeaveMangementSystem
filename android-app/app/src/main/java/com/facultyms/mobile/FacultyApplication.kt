package com.facultyms.mobile

import android.app.Application
import com.facultyms.mobile.core.AppContainer

class FacultyApplication : Application() {
    lateinit var appContainer: AppContainer

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }
}
