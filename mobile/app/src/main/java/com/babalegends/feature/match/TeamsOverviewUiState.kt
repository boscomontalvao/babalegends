package com.babalegends.feature.match

import com.babalegends.core.ui.UiText
import com.babalegends.data.dto.TeamResponseDto

data class TeamsOverviewUiState(
    val matchId: String = "",
    val isLoading: Boolean = true,
    val isNotFound: Boolean = false,
    val errorMessage: UiText? = null,
    val currentUserId: String? = null,
    val teams: List<TeamResponseDto> = emptyList(),
    val selectedTeamIndex: Int = 0,
) {
    val selectedTeam: TeamResponseDto?
        get() = teams.getOrNull(selectedTeamIndex)
}
