package com.babalegends.feature.match

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babalegends.core.network.ApiError
import com.babalegends.core.ui.HomeDateTimeFormatter
import com.babalegends.core.ui.UiText
import com.babalegends.data.dto.AttendanceStatus
import com.babalegends.data.dto.GroupRole
import com.babalegends.data.dto.MatchDetailResponseDto
import com.babalegends.data.dto.MatchStatus
import com.babalegends.data.dto.TeamResponseDto
import com.babalegends.data.dto.VotingStatusResponseDto
import com.babalegends.data.repository.AuthRepository
import com.babalegends.data.repository.GroupRepository
import com.babalegends.data.repository.MatchRepository
import com.babalegends.data.repository.TeamRepository
import com.babalegends.data.repository.VoteRepository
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.Collator
import java.time.LocalDateTime
import java.util.Locale

@HiltViewModel(assistedFactory = MatchDetailViewModel.Factory::class)
class MatchDetailViewModel @AssistedInject constructor(
    @Assisted private val matchId: String,
    private val authRepository: AuthRepository,
    private val groupRepository: GroupRepository,
    private val matchRepository: MatchRepository,
    private val teamRepository: TeamRepository,
    private val voteRepository: VoteRepository,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(matchId: String): MatchDetailViewModel
    }

    private val _uiState = MutableStateFlow(MatchDetailUiState(matchId = matchId))
    val uiState: StateFlow<MatchDetailUiState> = _uiState.asStateFlow()

    private val ptBrCollator: Collator = Collator.getInstance(Locale.forLanguageTag("pt-BR"))
    private var currentUserId: String? = null
    private var loadJob: Job? = null
    private var revealSignatureObserverJob: Job? = null
    private var observedRevealUserId: String? = null

    init {
        loadMatchDetail()
        observeMatchUpdates()
        observeVoteUpdates()
    }

    fun loadMatchDetail() {
        loadJob?.cancel()
        _uiState.update {
            it.copy(
                isLoading = true,
                isNotFound = false,
                errorMessage = null,
                attendanceErrorMessage = null,
                drawErrorMessage = null,
            )
        }

        loadJob = viewModelScope.launch {
            try {
                val loadedData = coroutineScope {
                    val user = authRepository.getLoggedUser()
                    val groupsDeferred = async { groupRepository.listMyGroups() }
                    val detailDeferred = async { matchRepository.getMatch(matchId = matchId) }
                    val teamsDeferred = async { teamRepository.getMatchTeams(matchId = matchId) }
                    val signatureDeferred = async {
                        teamRepository.observeRevealedTeamIdsSignature(
                            userId = user.id,
                            matchId = matchId,
                        ).first()
                    }
                    LoadedMatchBundle(
                        userId = user.id,
                        groups = groupsDeferred.await(),
                        detail = detailDeferred.await(),
                        teams = teamsDeferred.await(),
                        revealedTeamIdsSignature = signatureDeferred.await(),
                    )
                }

                currentUserId = loadedData.userId
                observeRevealedSignature(userId = loadedData.userId)
                val matchGroup = loadedData.groups.firstOrNull { it.id == loadedData.detail.match.groupId }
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

                val isAdmin = matchGroup.myRole == GroupRole.ADMIN
                val canSchedule = isAdmin || matchGroup.allowMemberScheduling
                val votingStatus = fetchVotingStatusIfEligible(
                    status = loadedData.detail.match.status,
                    myStatus = loadedData.detail.myStatus,
                )

                _uiState.update { currentState ->
                    applyLoadedDataToState(
                        state = currentState.copy(
                            isLoading = false,
                            isNotFound = false,
                            errorMessage = null,
                            isAdmin = isAdmin,
                            canScheduleMatches = canSchedule,
                            revealedTeamIdsSignature = loadedData.revealedTeamIdsSignature,
                            votingBanner = resolveVotingBanner(
                                matchStatus = loadedData.detail.match.status,
                                myStatus = loadedData.detail.myStatus,
                                votingStatus = votingStatus,
                            ),
                        ),
                        detail = loadedData.detail,
                        teams = loadedData.teams,
                        loggedUserId = loadedData.userId,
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

    fun respondToAttendance(status: AttendanceStatus) {
        val state = _uiState.value
        val loggedUserId = currentUserId ?: return
        if (state.isSubmittingAttendance || state.isPastMatchTime) return

        _uiState.update {
            it.copy(
                isSubmittingAttendance = true,
                attendanceErrorMessage = null,
            )
        }

        viewModelScope.launch {
            try {
                matchRepository.respondToMatchAttendance(
                    matchId = matchId,
                    status = status,
                )
                val (refreshedDetail, refreshedTeams) = fetchMatchAndTeams()
                _uiState.update { currentState ->
                    applyLoadedDataToState(
                        state = currentState.copy(
                            isSubmittingAttendance = false,
                            attendanceErrorMessage = null,
                            isAttendanceSheetVisible = false,
                        ),
                        detail = refreshedDetail,
                        teams = refreshedTeams,
                        loggedUserId = loggedUserId,
                    )
                }
            } catch (error: ApiError) {
                if (error is ApiError.Conflict) {
                    refreshSilentlyAfterConflict(loggedUserId = loggedUserId)
                }
                _uiState.update {
                    it.copy(
                        isSubmittingAttendance = false,
                        attendanceErrorMessage = error.toUiText(),
                    )
                }
            }
        }
    }

    fun openAttendanceSheet() {
        val state = _uiState.value
        if (state.isPastMatchTime) return
        val currentStatus = state.myStatus
        val defaultSelection = if (currentStatus == AttendanceStatus.CONFIRMED) {
            AttendanceStatus.DECLINED
        } else {
            AttendanceStatus.CONFIRMED
        }
        _uiState.update {
            it.copy(
                isAttendanceSheetVisible = true,
                sheetSelectedStatus = defaultSelection,
                attendanceErrorMessage = null,
            )
        }
    }

    fun dismissAttendanceSheet() {
        if (_uiState.value.isSubmittingAttendance) return
        _uiState.update {
            it.copy(
                isAttendanceSheetVisible = false,
                attendanceErrorMessage = null,
            )
        }
    }

    fun selectSheetAttendanceStatus(status: AttendanceStatus) {
        if (_uiState.value.isSubmittingAttendance) return
        _uiState.update { it.copy(sheetSelectedStatus = status) }
    }

    fun confirmSheetAttendanceChange() {
        val state = _uiState.value
        if (state.sheetSelectedStatus == state.myStatus) {
            dismissAttendanceSheet()
            return
        }
        respondToAttendance(state.sheetSelectedStatus)
    }

    fun selectTeamCount(teamCount: Int) {
        val state = _uiState.value
        if (state.isPastMatchTime || state.isDrawingTeams) return
        if (teamCount !in MIN_TEAMS..MAX_TEAMS || teamCount > state.maxTeamCount) return
        _uiState.update {
            it.copy(
                selectedTeamCount = teamCount,
                drawErrorMessage = null,
            )
        }
    }

    fun onDrawTeamsClick() {
        val state = _uiState.value
        if (!state.isDrawAvailable || state.isDrawingTeams) return

        if (state.teams.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    activeConfirmationAction = MatchConfirmationAction.REDRAW_TEAMS,
                    confirmationErrorMessage = null,
                )
            }
        } else {
            executeDrawTeams(fromConfirmationDialog = false)
        }
    }

    fun openCompleteMatchDialog() {
        if (!_uiState.value.canManageMatch) return
        _uiState.update {
            it.copy(
                activeConfirmationAction = MatchConfirmationAction.COMPLETE_MATCH,
                confirmationErrorMessage = null,
            )
        }
    }

    fun openCancelMatchDialog() {
        if (!_uiState.value.canManageMatch) return
        _uiState.update {
            it.copy(
                activeConfirmationAction = MatchConfirmationAction.CANCEL_MATCH,
                confirmationErrorMessage = null,
            )
        }
    }

    fun openDeleteTeamsDialog() {
        if (!_uiState.value.canDeleteTeams) return
        _uiState.update {
            it.copy(
                activeConfirmationAction = MatchConfirmationAction.DELETE_TEAMS,
                confirmationErrorMessage = null,
            )
        }
    }

    fun dismissConfirmationDialog() {
        if (_uiState.value.isSubmittingConfirmation) return
        _uiState.update {
            it.copy(
                activeConfirmationAction = null,
                confirmationErrorMessage = null,
            )
        }
    }

    fun confirmDialogAction() {
        val state = _uiState.value
        val action = state.activeConfirmationAction ?: return
        if (state.isSubmittingConfirmation) return

        when (action) {
            MatchConfirmationAction.COMPLETE_MATCH -> executeCompleteOrCancel(isComplete = true)
            MatchConfirmationAction.CANCEL_MATCH -> executeCompleteOrCancel(isComplete = false)
            MatchConfirmationAction.DELETE_TEAMS -> executeDeleteTeams()
            MatchConfirmationAction.REDRAW_TEAMS -> executeDrawTeams(fromConfirmationDialog = true)
        }
    }

    private fun executeDrawTeams(fromConfirmationDialog: Boolean) {
        val state = _uiState.value
        val teamCount = state.selectedTeamCount
        _uiState.update {
            if (fromConfirmationDialog) {
                it.copy(
                    isSubmittingConfirmation = true,
                    confirmationErrorMessage = null,
                    drawErrorMessage = null,
                )
            } else {
                it.copy(
                    isDrawingTeams = true,
                    drawErrorMessage = null,
                )
            }
        }

        viewModelScope.launch {
            try {
                val drawnTeams = teamRepository.drawMatchTeams(
                    matchId = matchId,
                    teamCount = teamCount,
                )
                _uiState.update { currentState ->
                    currentState.copy(
                        isDrawingTeams = false,
                        isSubmittingConfirmation = false,
                        activeConfirmationAction = null,
                        confirmationErrorMessage = null,
                        drawErrorMessage = null,
                        teams = mapTeams(drawnTeams),
                    )
                }
            } catch (error: ApiError) {
                if (error is ApiError.Conflict) {
                    currentUserId?.let { refreshSilentlyAfterConflict(loggedUserId = it) }
                }
                _uiState.update { currentState ->
                    if (fromConfirmationDialog) {
                        currentState.copy(
                            isDrawingTeams = false,
                            isSubmittingConfirmation = false,
                            confirmationErrorMessage = error.toUiText(),
                        )
                    } else {
                        currentState.copy(
                            isDrawingTeams = false,
                            drawErrorMessage = error.toUiText(),
                        )
                    }
                }
            }
        }
    }

    private fun executeCompleteOrCancel(isComplete: Boolean) {
        val loggedUserId = currentUserId ?: return
        _uiState.update {
            it.copy(
                isSubmittingConfirmation = true,
                confirmationErrorMessage = null,
            )
        }

        viewModelScope.launch {
            try {
                if (isComplete) {
                    matchRepository.completeMatch(matchId = matchId)
                } else {
                    matchRepository.cancelMatch(matchId = matchId)
                }
                val (refreshedDetail, refreshedTeams) = fetchMatchAndTeams()
                val votingStatus = fetchVotingStatusIfEligible(
                    status = refreshedDetail.match.status,
                    myStatus = refreshedDetail.myStatus,
                )
                _uiState.update { currentState ->
                    applyLoadedDataToState(
                        state = currentState.copy(
                            isSubmittingConfirmation = false,
                            activeConfirmationAction = null,
                            confirmationErrorMessage = null,
                            votingBanner = resolveVotingBanner(
                                matchStatus = refreshedDetail.match.status,
                                myStatus = refreshedDetail.myStatus,
                                votingStatus = votingStatus,
                            ),
                        ),
                        detail = refreshedDetail,
                        teams = refreshedTeams,
                        loggedUserId = loggedUserId,
                    )
                }
            } catch (error: ApiError) {
                if (error is ApiError.Conflict) {
                    refreshSilentlyAfterConflict(loggedUserId = loggedUserId)
                }
                _uiState.update {
                    it.copy(
                        isSubmittingConfirmation = false,
                        confirmationErrorMessage = error.toUiText(),
                    )
                }
            }
        }
    }

    private fun executeDeleteTeams() {
        _uiState.update {
            it.copy(
                isSubmittingConfirmation = true,
                confirmationErrorMessage = null,
            )
        }

        viewModelScope.launch {
            try {
                teamRepository.deleteMatchTeams(matchId = matchId)
                _uiState.update {
                    it.copy(
                        teams = emptyList(),
                        isSubmittingConfirmation = false,
                        activeConfirmationAction = null,
                        confirmationErrorMessage = null,
                    )
                }
            } catch (error: ApiError) {
                if (error is ApiError.Conflict) {
                    currentUserId?.let { refreshSilentlyAfterConflict(loggedUserId = it) }
                }
                _uiState.update {
                    it.copy(
                        isSubmittingConfirmation = false,
                        confirmationErrorMessage = error.toUiText(),
                    )
                }
            }
        }
    }

    private suspend fun fetchMatchAndTeams(): Pair<MatchDetailResponseDto, List<TeamResponseDto>> =
        coroutineScope {
            val detailDeferred = async { matchRepository.getMatch(matchId = matchId) }
            val teamsDeferred = async { teamRepository.getMatchTeams(matchId = matchId) }
            detailDeferred.await() to teamsDeferred.await()
        }

    private suspend fun refreshSilentlyAfterConflict(loggedUserId: String) {
        runCatching { fetchMatchAndTeams() }.onSuccess { (refreshedDetail, refreshedTeams) ->
            _uiState.update { currentState ->
                applyLoadedDataToState(
                    state = currentState,
                    detail = refreshedDetail,
                    teams = refreshedTeams,
                    loggedUserId = loggedUserId,
                )
            }
        }
    }

    private fun applyLoadedDataToState(
        state: MatchDetailUiState,
        detail: MatchDetailResponseDto,
        teams: List<TeamResponseDto>,
        loggedUserId: String,
    ): MatchDetailUiState {
        val scheduledAt = HomeDateTimeFormatter.parseScheduledLocalDateTime(detail.match.scheduledAt)
        val now = LocalDateTime.now()
        val isPastMatchTime = !scheduledAt.isAfter(now)
        val confirmedCount = detail.match.confirmedCount.toInt()
        val maxTeamCount = (confirmedCount / MIN_PLAYERS_PER_TEAM).coerceAtMost(MAX_TEAMS)
        val clampedTeamCount = if (maxTeamCount < MIN_TEAMS) {
            MIN_TEAMS
        } else {
            state.selectedTeamCount.coerceIn(MIN_TEAMS, maxTeamCount)
        }

        val sortedAttendees = detail.attendances
            .sortedWith { first, second ->
                when {
                    first.userId == loggedUserId && second.userId != loggedUserId -> -1
                    second.userId == loggedUserId && first.userId != loggedUserId -> 1
                    else -> ptBrCollator.compare(first.name, second.name)
                }
            }
            .map { attendee ->
                MatchAttendeeRowUiModel(
                    userId = attendee.userId,
                    name = attendee.name,
                    pictureUrl = attendee.picture,
                    status = attendee.status,
                    respondedAtLabel = attendee.respondedAt?.let(HomeDateTimeFormatter::formatRespondedInstant),
                    isCurrentUser = attendee.userId == loggedUserId,
                )
            }

        val myRespondedAtLabel = detail.attendances
            .firstOrNull { it.userId == loggedUserId }
            ?.respondedAt
            ?.let(HomeDateTimeFormatter::formatRespondedInstant)

        return state.copy(
            matchId = detail.match.id,
            fullScheduleLabel = HomeDateTimeFormatter.formatMatchFullWeekdaySchedule(scheduledAt),
            shortScheduleLabel = HomeDateTimeFormatter.formatMatchSchedule(scheduledAt),
            location = detail.match.location,
            status = detail.match.status,
            confirmedCount = confirmedCount,
            slots = detail.match.slots,
            isPastMatchTime = isPastMatchTime,
            isAttendanceSheetVisible = if (isPastMatchTime) false else state.isAttendanceSheetVisible,
            myStatus = detail.myStatus ?: AttendanceStatus.PENDING,
            myRespondedAtLabel = myRespondedAtLabel,
            selectedTeamCount = clampedTeamCount,
            maxTeamCount = maxTeamCount,
            teams = mapTeams(teams),
            attendees = sortedAttendees,
        )
    }

    private fun mapTeams(teams: List<TeamResponseDto>): List<MatchDrawnTeamUiModel> =
        teams.map { team ->
            MatchDrawnTeamUiModel(
                id = team.id,
                name = team.name,
                players = team.players.map { player ->
                    MatchTeamPlayerUiModel(
                        userId = player.userId,
                        name = player.name,
                        pictureUrl = player.pictureUrl,
                    )
                },
            )
        }

    private fun observeRevealedSignature(userId: String) {
        if (observedRevealUserId == userId && revealSignatureObserverJob?.isActive == true) {
            return
        }
        revealSignatureObserverJob?.cancel()
        observedRevealUserId = userId
        revealSignatureObserverJob = viewModelScope.launch {
            teamRepository.observeRevealedTeamIdsSignature(
                userId = userId,
                matchId = matchId,
            ).collect { signature ->
                _uiState.update { it.copy(revealedTeamIdsSignature = signature) }
            }
        }
    }

    private fun observeMatchUpdates() {
        viewModelScope.launch {
            matchRepository.matchUpdates.collect {
                val loggedUserId = currentUserId ?: return@collect
                val state = _uiState.value
                if (
                    state.isLoading ||
                    state.isNotFound ||
                    state.isSubmittingAttendance ||
                    state.isSubmittingConfirmation
                ) {
                    return@collect
                }
                try {
                    val (refreshedDetail, refreshedTeams) = fetchMatchAndTeams()
                    val votingStatus = fetchVotingStatusIfEligible(
                        status = refreshedDetail.match.status,
                        myStatus = refreshedDetail.myStatus,
                    )
                    _uiState.update { currentState ->
                        applyLoadedDataToState(
                            state = currentState.copy(
                                votingBanner = resolveVotingBanner(
                                    matchStatus = refreshedDetail.match.status,
                                    myStatus = refreshedDetail.myStatus,
                                    votingStatus = votingStatus,
                                ),
                            ),
                            detail = refreshedDetail,
                            teams = refreshedTeams,
                            loggedUserId = loggedUserId,
                        )
                    }
                } catch (error: ApiError) {
                    if (error is ApiError.Unauthorized) throw error
                    // Keep the last loaded match detail if background refresh fails.
                }
            }
        }
    }

    private fun observeVoteUpdates() {
        viewModelScope.launch {
            voteRepository.voteUpdates.collect { updatedMatchId ->
                if (updatedMatchId == matchId) {
                    refreshVotingStatus()
                }
            }
        }
    }

    private suspend fun refreshVotingStatus() {
        val currentState = _uiState.value
        val votingStatus = fetchVotingStatusIfEligible(
            status = currentState.status,
            myStatus = currentState.myStatus,
        )
        _uiState.update { state ->
            state.copy(
                votingBanner = resolveVotingBanner(
                    matchStatus = state.status,
                    myStatus = state.myStatus,
                    votingStatus = votingStatus,
                ),
            )
        }
    }

    private suspend fun fetchVotingStatusIfEligible(
        status: MatchStatus,
        myStatus: AttendanceStatus?,
    ): VotingStatusResponseDto? {
        if (status != MatchStatus.COMPLETED || myStatus != AttendanceStatus.CONFIRMED) {
            return null
        }
        return try {
            voteRepository.getMyVotingStatus(matchId = matchId)
        } catch (error: ApiError) {
            if (error is ApiError.Unauthorized) throw error
            null
        }
    }

    private fun resolveVotingBanner(
        matchStatus: MatchStatus,
        myStatus: AttendanceStatus?,
        votingStatus: VotingStatusResponseDto?,
    ): MatchVotingBannerUiModel? {
        if (matchStatus != MatchStatus.COMPLETED || myStatus != AttendanceStatus.CONFIRMED) {
            return null
        }
        if (votingStatus == null || !votingStatus.open) {
            return null
        }
        if (votingStatus.hasVoted) {
            return MatchVotingBannerUiModel.AlreadyVoted
        }
        val remainingHours = HomeDateTimeFormatter.computeVotingRemainingHours(votingStatus.votingClosesAt)
            ?: return null
        return MatchVotingBannerUiModel.OpenToVote(remainingHours = remainingHours)
    }

    private fun ApiError.toUiText(): UiText =
        detailMessage?.let(UiText::DynamicString) ?: UiText.StringResource(messageResId)

    private data class LoadedMatchBundle(
        val userId: String,
        val groups: List<com.babalegends.data.dto.GroupResponseDto>,
        val detail: MatchDetailResponseDto,
        val teams: List<TeamResponseDto>,
        val revealedTeamIdsSignature: String?,
    )

    companion object {
        private const val MIN_TEAMS = 2
        private const val MAX_TEAMS = 4
        private const val MIN_PLAYERS_PER_TEAM = 5
    }
}
