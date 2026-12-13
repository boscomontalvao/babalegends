package com.babalegends.feature.match

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babalegends.core.network.ApiError
import com.babalegends.core.ui.UiText
import com.babalegends.data.dto.CardResponseDto
import com.babalegends.data.dto.GroupRole
import com.babalegends.data.repository.AuthRepository
import com.babalegends.data.repository.GroupRepository
import com.babalegends.data.repository.MatchRepository
import com.babalegends.data.repository.TeamRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = TeamRevealViewModel.Factory::class)
class TeamRevealViewModel @AssistedInject constructor(
    @Assisted private val matchId: String,
    private val authRepository: AuthRepository,
    private val groupRepository: GroupRepository,
    private val matchRepository: MatchRepository,
    private val teamRepository: TeamRepository,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(matchId: String): TeamRevealViewModel
    }

    private val _uiState = MutableStateFlow(TeamRevealUiState(matchId = matchId))
    val uiState: StateFlow<TeamRevealUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var initialLoadedTeamIds: List<String> = emptyList()
    private var isCurrentUserGroupAdmin: Boolean = false
    private var hasRecordedRevealForSession: Boolean = false

    init {
        loadRevealData()
    }

    fun loadRevealData() {
        loadJob?.cancel()
        initialLoadedTeamIds = emptyList()
        isCurrentUserGroupAdmin = false
        hasRecordedRevealForSession = false
        _uiState.update {
            it.copy(
                isLoading = true,
                isNotFound = false,
                shouldRedirectToOverview = false,
                errorMessage = null,
            )
        }

        loadJob = viewModelScope.launch {
            try {
                val (user, teams, detail, groups) = coroutineScope {
                    val userDeferred = async { authRepository.getLoggedUser() }
                    val teamsDeferred = async { teamRepository.getMatchTeams(matchId = matchId) }
                    val detailDeferred = async { matchRepository.getMatch(matchId = matchId) }
                    val groupsDeferred = async { groupRepository.listMyGroups() }
                    LoadedRevealBundle(
                        user = userDeferred.await(),
                        teams = teamsDeferred.await(),
                        detail = detailDeferred.await(),
                        groups = groupsDeferred.await(),
                    )
                }

                val matchGroup = groups.firstOrNull { it.id == detail.match.groupId }
                if (matchGroup == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isNotFound = true,
                            errorMessage = null,
                        )
                    }
                    return@launch
                }

                val orderedTeams = teams
                    .sortedBy { it.name }
                    .map { team ->
                        team.copy(
                            players = team.players.sortedWith(
                                compareBy<CardResponseDto> { it.overall }.thenBy { it.name },
                            ),
                        )
                    }

                isCurrentUserGroupAdmin = matchGroup.myRole == GroupRole.ADMIN
                initialLoadedTeamIds = orderedTeams.map { it.id }

                val isUserInDrawnTeams = orderedTeams.any { team ->
                    team.players.any { it.userId == user.id }
                }

                if (orderedTeams.isNotEmpty() && !isUserInDrawnTeams) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            shouldRedirectToOverview = true,
                            currentUserId = user.id,
                            teams = orderedTeams,
                        )
                    }
                    return@launch
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isNotFound = false,
                        shouldRedirectToOverview = false,
                        errorMessage = null,
                        currentUserId = user.id,
                        teams = orderedTeams,
                        step = TeamRevealStep.TeamIntro(teamIndex = 0),
                    )
                }
            } catch (error: ApiError) {
                if (error is ApiError.NotFound) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isNotFound = true,
                            errorMessage = null,
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isNotFound = false,
                            errorMessage = error.toUiText(),
                        )
                    }
                }
            }
        }
    }

    fun advanceFromIntro() {
        _uiState.update { state ->
            val currentStep = state.step as? TeamRevealStep.TeamIntro ?: return@update state
            val team = state.teams.getOrNull(currentStep.teamIndex) ?: return@update state
            val nextStep = if (team.players.isNotEmpty()) {
                TeamRevealStep.CardReveal(teamIndex = currentStep.teamIndex, playerIndex = 0)
            } else {
                TeamRevealStep.TeamComplete(teamIndex = currentStep.teamIndex)
            }
            state.copy(step = nextStep)
        }
    }

    fun advanceFromCard() {
        _uiState.update { state ->
            val currentStep = state.step as? TeamRevealStep.CardReveal ?: return@update state
            val team = state.teams.getOrNull(currentStep.teamIndex) ?: return@update state
            val nextPlayerIndex = currentStep.playerIndex + 1
            val nextStep = if (nextPlayerIndex < team.players.size) {
                TeamRevealStep.CardReveal(
                    teamIndex = currentStep.teamIndex,
                    playerIndex = nextPlayerIndex,
                )
            } else {
                TeamRevealStep.TeamComplete(teamIndex = currentStep.teamIndex)
            }
            state.copy(step = nextStep)
        }
    }

    fun advanceFromTeamComplete() {
        var enteredFinal = false
        _uiState.update { state ->
            val currentStep = state.step as? TeamRevealStep.TeamComplete ?: return@update state
            val nextTeamIndex = currentStep.teamIndex + 1
            val nextStep = if (nextTeamIndex < state.teams.size) {
                TeamRevealStep.TeamIntro(teamIndex = nextTeamIndex)
            } else {
                enteredFinal = true
                TeamRevealStep.Final
            }
            state.copy(step = nextStep)
        }
        if (enteredFinal) {
            recordRevealIfEligible()
        }
    }

    fun skipToFinal() {
        var enteredFinal = false
        _uiState.update { state ->
            if (state.myTeam == null) {
                state
            } else {
                enteredFinal = true
                state.copy(step = TeamRevealStep.Final)
            }
        }
        if (enteredFinal) {
            recordRevealIfEligible()
        }
    }

    private fun recordRevealIfEligible() {
        if (isCurrentUserGroupAdmin || hasRecordedRevealForSession) return
        val userId = _uiState.value.currentUserId ?: return
        val teamIds = initialLoadedTeamIds
        if (teamIds.isEmpty()) return

        hasRecordedRevealForSession = true
        viewModelScope.launch {
            teamRepository.markTeamsRevealed(
                userId = userId,
                matchId = matchId,
                teamIds = teamIds,
            )
        }
    }

    private data class LoadedRevealBundle(
        val user: com.babalegends.data.dto.UserResponseDto,
        val teams: List<com.babalegends.data.dto.TeamResponseDto>,
        val detail: com.babalegends.data.dto.MatchDetailResponseDto,
        val groups: List<com.babalegends.data.dto.GroupResponseDto>,
    )

    private fun ApiError.toUiText(): UiText =
        detailMessage?.let(UiText::DynamicString) ?: UiText.StringResource(messageResId)
}
