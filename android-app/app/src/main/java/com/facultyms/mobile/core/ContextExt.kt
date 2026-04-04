package com.facultyms.mobile.core

import android.content.Context
import com.facultyms.mobile.FacultyApplication

fun Context.appContainer(): AppContainer =
    (applicationContext as FacultyApplication).appContainer
