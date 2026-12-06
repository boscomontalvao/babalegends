package com.babalegends.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babalegends.core.network.ApiError
import com.babalegends.core.ui.UiText
import com.babalegends.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadLoggedUser()
    }

    fun loadLoggedUser() {
        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null,
            )
        }

        viewModelScope.launch {
            try {
                val user = authRepository.getLoggedUser()
                _uiState.update {
                    it.copy(
                        userName = user.name,
                        isLoading = false,
                        errorMessage = null,
                    )
                }
            } catch (error: ApiError) {
                val message = error.detailMessage?.let(UiText::DynamicString)
                    ?: UiText.StringResource(error.messageResId)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = message,
                    )
                }
            }
        }
    }

    fun logoutUser() {
        if (_uiState.value.isLoggingOut) return
        _uiState.update { it.copy(isLoggingOut = true) }
        viewModelScope.launch {
            authRepository.logoutUser()
        }
    }
}
