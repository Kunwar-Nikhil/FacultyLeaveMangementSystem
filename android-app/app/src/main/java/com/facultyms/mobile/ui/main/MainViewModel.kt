package com.facultyms.mobile.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.facultyms.mobile.core.AppResult
import com.facultyms.mobile.data.remote.dto.UserDto
import com.facultyms.mobile.data.repository.FacultyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MainUiState(
    val loading: Boolean = false,
    val profileUpdating: Boolean = false,
    val user: UserDto? = null,
    val isAdmin: Boolean = false,
    val profileMessage: String? = null,
    val error: String? = null,
    val loggedOut: Boolean = false,
)

class MainViewModel(
    private val repository: FacultyRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun loadUser() {
        val cached = repository.getCachedSession()
        if (cached != null) {
            _uiState.value = _uiState.value.copy(
                user = cached.user,
                isAdmin = cached.isAdmin,
                loading = true,
            )
        } else {
            _uiState.value = _uiState.value.copy(loading = true)
        }

        viewModelScope.launch {
            when (val result = repository.restoreSession()) {
                is AppResult.Success -> {
                    _uiState.value = MainUiState(
                        user = result.data.user,
                        isAdmin = result.data.isAdmin,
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

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _uiState.value = MainUiState(loggedOut = true)
        }
    }

    fun updateProfilePhoto(photoUrl: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(profileUpdating = true, profileMessage = null)

            when (val result = repository.updateProfilePhoto(photoUrl)) {
                is AppResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        profileUpdating = false,
                        user = result.data,
                        profileMessage = "Profile photo updated",
                    )
                }

                is AppResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        profileUpdating = false,
                        profileMessage = result.message,
                    )
                }
            }
        }
    }

    fun clearProfileMessage() {
        _uiState.value = _uiState.value.copy(profileMessage = null)
    }
}
