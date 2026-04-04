package com.facultyms.mobile.ui.leaves

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.facultyms.mobile.core.AppResult
import com.facultyms.mobile.data.remote.dto.LeaveDto
import com.facultyms.mobile.data.repository.FacultyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MyLeavesUiState(
    val loading: Boolean = false,
    val leaves: List<LeaveDto> = emptyList(),
    val error: String? = null,
)

class MyLeavesViewModel(
    private val repository: FacultyRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyLeavesUiState())
    val uiState: StateFlow<MyLeavesUiState> = _uiState.asStateFlow()

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = null)
            when (val result = repository.getMyLeaves()) {
                is AppResult.Success -> {
                    _uiState.value = MyLeavesUiState(leaves = result.data.leaves)
                }

                is AppResult.Error -> {
                    _uiState.value = MyLeavesUiState(error = result.message)
                }
            }
        }
    }
}
