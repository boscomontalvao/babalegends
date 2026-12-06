package com.babalegends.core.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babalegends.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

sealed interface AppSessionUiState {
    data object Loading : AppSessionUiState
    data object Unauthenticated : AppSessionUiState
    data object Authenticated : AppSessionUiState
}

@HiltViewModel
class AppSessionViewModel @Inject constructor(
    authRepository: AuthRepository,
) : ViewModel() {

    val uiState: StateFlow<AppSessionUiState> = authRepository.isAuthenticated
        .map { authenticated ->
            if (authenticated) AppSessionUiState.Authenticated else AppSessionUiState.Unauthenticated
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = AppSessionUiState.Loading,
        )

    companion object {
        private const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
