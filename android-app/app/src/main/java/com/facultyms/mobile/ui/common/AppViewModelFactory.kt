package com.facultyms.mobile.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.facultyms.mobile.data.repository.FacultyRepository
import com.facultyms.mobile.ui.admin.AdminViewModel
import com.facultyms.mobile.ui.apply.ApplyLeaveViewModel
import com.facultyms.mobile.ui.auth.AuthViewModel
import com.facultyms.mobile.ui.dashboard.DashboardViewModel
import com.facultyms.mobile.ui.leaves.MyLeavesViewModel
import com.facultyms.mobile.ui.main.MainViewModel

class AppViewModelFactory(
    private val repository: FacultyRepository,
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(repository) as T
            modelClass.isAssignableFrom(MainViewModel::class.java) -> MainViewModel(repository) as T
            modelClass.isAssignableFrom(DashboardViewModel::class.java) -> DashboardViewModel(repository) as T
            modelClass.isAssignableFrom(MyLeavesViewModel::class.java) -> MyLeavesViewModel(repository) as T
            modelClass.isAssignableFrom(ApplyLeaveViewModel::class.java) -> ApplyLeaveViewModel(repository) as T
            modelClass.isAssignableFrom(AdminViewModel::class.java) -> AdminViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
