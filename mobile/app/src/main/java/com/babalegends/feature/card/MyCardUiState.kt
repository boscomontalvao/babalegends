package com.babalegends.feature.card

import com.babalegends.core.ui.GroupContextUiState
import com.babalegends.core.ui.UiText
import com.babalegends.data.dto.CardResponseDto

data class MyCardUiState(
    val isLoading: Boolean = true,
    val errorMessage: UiText? = null,
    val isNotFound: Boolean = false,
    val card: CardResponseDto? = null,
    val groupContext: GroupContextUiState = GroupContextUiState(),
)
