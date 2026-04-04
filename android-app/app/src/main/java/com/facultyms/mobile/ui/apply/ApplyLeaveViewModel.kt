package com.facultyms.mobile.ui.apply

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.facultyms.mobile.core.AppResult
import com.facultyms.mobile.data.remote.dto.ApplyLeaveRequest
import com.facultyms.mobile.data.remote.dto.LeaveTypeDto
import com.facultyms.mobile.data.repository.FacultyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ApplyLeaveUiState(
    val loading: Boolean = false,
    val submitting: Boolean = false,
    val leaveTypes: List<LeaveTypeDto> = emptyList(),
    val selectedTypeId: String? = null,
    val remainingInfo: String = "",
    val successMessage: String? = null,
    val error: String? = null,
)

class ApplyLeaveViewModel(
    private val repository: FacultyRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ApplyLeaveUiState())
    val uiState: StateFlow<ApplyLeaveUiState> = _uiState.asStateFlow()

    fun loadInitial() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = null)

            when (val typesResult = repository.getLeaveTypes()) {
                is AppResult.Success -> {
                    val leaveTypes = typesResult.data.leaveTypes
                    val selectedId = leaveTypes.firstOrNull()?.id
                    if (leaveTypes.isEmpty()) {
                        _uiState.value = _uiState.value.copy(
                            loading = false,
                            leaveTypes = emptyList(),
                            selectedTypeId = null,
                            remainingInfo = "No leave types configured. Please ask admin to add leave types.",
                            error = "No leave types available",
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            loading = false,
                            leaveTypes = leaveTypes,
                            selectedTypeId = selectedId,
                            error = null,
                        )
                    }

                    if (selectedId != null) {
                        fetchRemaining(selectedId)
                    }
                }

                is AppResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        loading = false,
                        error = typesResult.message,
                    )
                }
            }
        }
    }

    fun onTypeSelected(position: Int) {
        val types = _uiState.value.leaveTypes
        val selectedId = types.getOrNull(position)?.id ?: return
        _uiState.value = _uiState.value.copy(selectedTypeId = selectedId)
        fetchRemaining(selectedId)
    }

    fun submit(fromDate: String, toDate: String, reason: String, attachment: String?) {
        val typeId = _uiState.value.selectedTypeId
        if (typeId.isNullOrBlank()) {
            _uiState.value = _uiState.value.copy(error = "Please select leave type")
            return
        }

        if (!fromDate.matches(DATE_REGEX) || !toDate.matches(DATE_REGEX)) {
            _uiState.value = _uiState.value.copy(error = "Dates must follow yyyy-mm-dd")
            return
        }

        if (reason.trim().length < 5) {
            _uiState.value = _uiState.value.copy(error = "Reason must be at least 5 characters")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(submitting = true, error = null, successMessage = null)

            when (
                val result = repository.applyLeave(
                    ApplyLeaveRequest(
                        leaveType = typeId,
                        fromDate = fromDate,
                        toDate = toDate,
                        reason = reason.trim(),
                        attachmentUrl = attachment?.trim()?.ifBlank { null },
                    ),
                )
            ) {
                is AppResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        submitting = false,
                        successMessage = result.data,
                    )
                    fetchRemaining(typeId)
                }

                is AppResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        submitting = false,
                        error = result.message,
                    )
                }
            }
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(error = null, successMessage = null)
    }

    private fun fetchRemaining(typeId: String) {
        viewModelScope.launch {
            when (val result = repository.getRemainingLeave(typeId)) {
                is AppResult.Success -> {
                    val r = result.data
                    _uiState.value = _uiState.value.copy(
                        remainingInfo = "Remaining: ${r.remainingDays}/${r.maxDays} days (Used: ${r.usedDays})",
                    )
                }

                is AppResult.Error -> {
                    _uiState.value = _uiState.value.copy(error = result.message)
                }
            }
        }
    }

    companion object {
        private val DATE_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")
    }
}
