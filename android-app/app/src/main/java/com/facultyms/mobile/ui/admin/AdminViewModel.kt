package com.facultyms.mobile.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.facultyms.mobile.core.AppResult
import com.facultyms.mobile.data.remote.dto.LeaveDto
import com.facultyms.mobile.data.repository.FacultyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AdminUiState(
    val loading: Boolean = false,
    val leaves: List<LeaveDto> = emptyList(),
    val error: String? = null,
    val actionMessage: String? = null,
)

class AdminViewModel(
    private val repository: FacultyRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = null)
            when (val result = repository.getAdminLeaves()) {
                is AppResult.Success -> {
                    _uiState.value = AdminUiState(leaves = result.data.leaves)
                }

                is AppResult.Error -> {
                    _uiState.value = AdminUiState(error = result.message)
                }
            }
        }
    }

    fun updateStatus(leaveId: String, status: String) {
        viewModelScope.launch {
            when (val result = repository.updateLeaveStatus(leaveId, status)) {
                is AppResult.Success -> {
                    _uiState.value = _uiState.value.copy(actionMessage = result.data)
                    refresh()
                }

                is AppResult.Error -> {
                    _uiState.value = _uiState.value.copy(error = result.message)
                }
            }
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(actionMessage = null, error = null)
    }
}
