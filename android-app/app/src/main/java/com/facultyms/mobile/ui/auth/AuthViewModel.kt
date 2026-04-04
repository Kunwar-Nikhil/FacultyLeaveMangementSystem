package com.facultyms.mobile.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.facultyms.mobile.core.AppResult
import com.facultyms.mobile.data.remote.dto.SignupRequest
import com.facultyms.mobile.data.repository.FacultyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false,
)

class AuthViewModel(
    private val repository: FacultyRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String, asAdmin: Boolean) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(loading = true)
            when (val result = repository.login(email, password, asAdmin)) {
                is AppResult.Success -> _uiState.value = AuthUiState(success = true)
                is AppResult.Error -> _uiState.value = AuthUiState(error = result.message)
            }
        }
    }

    fun signup(request: SignupRequest) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(loading = true)
            when (val result = repository.signup(request)) {
                is AppResult.Success -> _uiState.value = AuthUiState(success = true)
                is AppResult.Error -> _uiState.value = AuthUiState(error = result.message)
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
