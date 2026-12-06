package com.babalegends.feature.home

import com.babalegends.core.ui.UiText

data class HomeUiState(
    val userName: String? = null,
    val isLoading: Boolean = true,
    val errorMessage: UiText? = null,
    val isLoggingOut: Boolean = false,
)
