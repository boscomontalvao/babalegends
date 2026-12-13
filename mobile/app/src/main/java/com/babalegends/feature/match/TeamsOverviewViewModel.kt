package com.babalegends.feature.match

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babalegends.core.network.ApiError
import com.babalegends.core.ui.UiText
import com.babalegends.data.repository.AuthRepository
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

@HiltViewModel(assistedFactory = TeamsOverviewViewModel.Factory::class)
class TeamsOverviewViewModel @AssistedInject constructor(
    @Assisted private val matchId: String,
    private val authRepository: AuthRepository,
    private val teamRepository: TeamRepository,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(matchId: String): TeamsOverviewViewModel
    }

    private val _uiState = MutableStateFlow(TeamsOverviewUiState(matchId = matchId))
    val uiState: StateFlow<TeamsOverviewUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadTeams()
    }

    fun loadTeams() {
        loadJob?.cancel()
        _uiState.update {
            it.copy(
                isLoading = true,
                isNotFound = false,
                errorMessage = null,
            )
        }

        loadJob = viewModelScope.launch {
            try {
                val (user, teams) = coroutineScope {
                    val userDeferred = async { authRepository.getLoggedUser() }
                    val teamsDeferred = async { teamRepository.getMatchTeams(matchId = matchId) }
                    userDeferred.await() to teamsDeferred.await()
                }
                val sortedTeams = teams.map { team ->
                    team.copy(players = team.players.sortedByDescending { it.overall })
                }

                _uiState.update { currentState ->
                    val clampedIndex = if (sortedTeams.isEmpty()) {
                        0
                    } else {
                        currentState.selectedTeamIndex.coerceIn(sortedTeams.indices)
                    }
                    currentState.copy(
                        isLoading = false,
                        isNotFound = false,
                        errorMessage = null,
                        currentUserId = user.id,
                        teams = sortedTeams,
                        selectedTeamIndex = clampedIndex,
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

    fun selectTeam(index: Int) {
        _uiState.update { state ->
            if (index !in state.teams.indices || index == state.selectedTeamIndex) {
                state
            } else {
                state.copy(selectedTeamIndex = index)
            }
        }
    }

    private fun ApiError.toUiText(): UiText =
        detailMessage?.let(UiText::DynamicString) ?: UiText.StringResource(messageResId)
}
