package com.babalegends.feature.match

import com.babalegends.core.ui.UiText
import com.babalegends.data.dto.CardResponseDto
import com.babalegends.data.dto.TeamResponseDto

sealed interface TeamRevealStep {
    data class TeamIntro(val teamIndex: Int) : TeamRevealStep
    data class CardReveal(val teamIndex: Int, val playerIndex: Int) : TeamRevealStep
    data class TeamComplete(val teamIndex: Int) : TeamRevealStep
    data object Final : TeamRevealStep
}

data class TeamRevealUiState(
    val matchId: String = "",
    val isLoading: Boolean = true,
    val isNotFound: Boolean = false,
    val shouldRedirectToOverview: Boolean = false,
    val errorMessage: UiText? = null,
    val currentUserId: String? = null,
    val teams: List<TeamResponseDto> = emptyList(),
    val step: TeamRevealStep = TeamRevealStep.TeamIntro(teamIndex = 0),
) {
    val myTeamIndex: Int
        get() = if (currentUserId == null) {
            -1
        } else {
            teams.indexOfFirst { team -> team.players.any { it.userId == currentUserId } }
        }

    val myTeam: TeamResponseDto?
        get() = teams.getOrNull(myTeamIndex)

    val myCard: CardResponseDto?
        get() = myTeam?.players?.firstOrNull { it.userId == currentUserId }

    val myTeammates: List<CardResponseDto>
        get() = myTeam?.players?.filter { it.userId != currentUserId }.orEmpty()
}
