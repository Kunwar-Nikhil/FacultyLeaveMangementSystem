package com.facultyms.mobile.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.facultyms.mobile.core.AppResult
import com.facultyms.mobile.data.remote.dto.LeaveCountsDto
import com.facultyms.mobile.data.remote.dto.LeaveDto
import com.facultyms.mobile.data.repository.FacultyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AdminRole {
    HOD,
    DEAN,
    FACULTY,
}

data class DashboardDecisionEvent(
    val leaveId: String,
    val facultyName: String,
    val department: String,
    val leaveType: String,
    val fromDate: String,
    val toDate: String,
    val status: String,
    val actedAtMillis: Long = System.currentTimeMillis(),
)

data class DashboardUiState(
    val loading: Boolean = false,
    val counts: LeaveCountsDto? = null,
    val notifications: List<LeaveDto> = emptyList(),
    val adminLeaves: List<LeaveDto> = emptyList(),
    val recentDecisions: List<DashboardDecisionEvent> = emptyList(),
    val actionInProgressLeaveId: String? = null,
    val actionMessage: String? = null,
    val lastUpdatedAtMillis: Long? = null,
    val error: String? = null,
)

class DashboardViewModel(
    private val repository: FacultyRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    fun refresh(isAdmin: Boolean) {
        if (isAdmin) refreshAdminData() else refreshFacultyData()
    }

    private fun refreshFacultyData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = null)

            val countsResult = repository.getMyLeaveCounts()
            val notificationsResult = repository.getNotifications()

            val counts = if (countsResult is AppResult.Success) countsResult.data.counts else null
            val notifications =
                if (notificationsResult is AppResult.Success) notificationsResult.data.notifications
                else emptyList()

            val error = when {
                countsResult is AppResult.Error -> countsResult.message
                notificationsResult is AppResult.Error -> notificationsResult.message
                else -> null
            }

            _uiState.value = DashboardUiState(
                loading = false,
                counts = counts,
                notifications = notifications,
                recentDecisions = _uiState.value.recentDecisions,
                lastUpdatedAtMillis = System.currentTimeMillis(),
                error = error,
            )
        }
    }

    private fun refreshAdminData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = null)
            when (val result = repository.getAdminLeaves()) {
                is AppResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        loading = false,
                        adminLeaves = result.data.leaves,
                        lastUpdatedAtMillis = System.currentTimeMillis(),
                    )
                }

                is AppResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        loading = false,
                        error = result.message,
                    )
                }
            }
        }
    }

    fun updateLeaveStatus(leaveId: String, status: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                actionInProgressLeaveId = leaveId,
                error = null,
                actionMessage = null,
            )

            when (val result = repository.updateLeaveStatus(leaveId, status)) {
                is AppResult.Success -> {
                    val targetLeave = _uiState.value.adminLeaves.firstOrNull { it.id == leaveId }
                    val nextDecision = targetLeave?.let {
                        DashboardDecisionEvent(
                            leaveId = it.id,
                            facultyName = it.user?.fullName ?: "Faculty",
                            department = it.user?.department ?: "-",
                            leaveType = it.leaveType?.name ?: "Leave",
                            fromDate = it.fromDate,
                            toDate = it.toDate,
                            status = status,
                        )
                    }

                    _uiState.value = _uiState.value.copy(
                        actionInProgressLeaveId = null,
                        actionMessage = result.data,
                        recentDecisions = if (nextDecision != null) {
                            listOf(nextDecision) + _uiState.value.recentDecisions
                        } else {
                            _uiState.value.recentDecisions
                        }.take(24),
                    )

                    refreshAdminData()
                }

                is AppResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        actionInProgressLeaveId = null,
                        error = result.message,
                    )
                }
            }
        }
    }

    fun markNotificationShown(leaveId: String) {
        viewModelScope.launch {
            repository.markNotificationShown(leaveId)
            _uiState.value = _uiState.value.copy(
                notifications = _uiState.value.notifications.filterNot { it.id == leaveId },
            )
            refreshFacultyData()
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            error = null,
            actionMessage = null,
        )
    }
}
