package com.babalegends.feature.vote

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babalegends.core.network.ApiError
import com.babalegends.core.ui.HomeDateTimeFormatter
import com.babalegends.core.ui.UiText
import com.babalegends.data.dto.AttendanceStatus
import com.babalegends.data.dto.GroupResponseDto
import com.babalegends.data.dto.MatchDetailResponseDto
import com.babalegends.data.dto.MatchStatus
import com.babalegends.data.dto.PlayerRatingRequestDto
import com.babalegends.data.dto.VoteCategory
import com.babalegends.data.dto.VotingStatusResponseDto
import com.babalegends.data.repository.AuthRepository
import com.babalegends.data.repository.GroupRepository
import com.babalegends.data.repository.MatchRepository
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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.Collator
import java.util.Locale

@HiltViewModel(assistedFactory = VoteViewModel.Factory::class)
class VoteViewModel @AssistedInject constructor(
    @Assisted private val matchId: String,
    private val authRepository: AuthRepository,
    private val groupRepository: GroupRepository,
    private val matchRepository: MatchRepository,
    private val voteRepository: VoteRepository,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(matchId: String): VoteViewModel
    }

    private val _uiState = MutableStateFlow(VoteUiState())
    val uiState: StateFlow<VoteUiState> = _uiState.asStateFlow()

    private val ptBrCollator: Collator = Collator.getInstance(Locale.forLanguageTag("pt-BR"))
    private var loadJob: Job? = null

    init {
        loadVotingData()
    }

    fun loadVotingData() {
        loadJob?.cancel()
        _uiState.update {
            it.copy(
                isLoading = true,
                isNotFound = false,
                errorMessage = null,
                unavailableReason = null,
            )
        }

        loadJob = viewModelScope.launch {
            try {
                val bundle = coroutineScope {
                    val userDeferred = async { authRepository.getLoggedUser() }
                    val groupsDeferred = async { groupRepository.listMyGroups() }
                    val detailDeferred = async { matchRepository.getMatch(matchId = matchId) }
                    val votingStatusDeferred = async { voteRepository.getMyVotingStatus(matchId = matchId) }
                    LoadedVotingBundle(
                        userId = userDeferred.await().id,
                        groups = groupsDeferred.await(),
                        detail = detailDeferred.await(),
                        votingStatus = votingStatusDeferred.await(),
                    )
                }

                val matchGroup = bundle.groups.firstOrNull { it.id == bundle.detail.match.groupId }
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

                val scheduledAt = HomeDateTimeFormatter.parseScheduledLocalDateTime(bundle.detail.match.scheduledAt)
                val shortDateLabel = HomeDateTimeFormatter.formatShortDayMonth(scheduledAt)
                val deadlineLabel = bundle.votingStatus.votingClosesAt?.let(HomeDateTimeFormatter::formatVotingDeadline)

                val eligiblePlayers = bundle.detail.attendances
                    .asSequence()
                    .filter { it.status == AttendanceStatus.CONFIRMED && it.userId != bundle.userId }
                    .sortedWith { first, second -> ptBrCollator.compare(first.name, second.name) }
                    .map { attendee ->
                        VotePlayerUiModel(
                            userId = attendee.userId,
                            name = attendee.name,
                            pictureUrl = attendee.picture,
                            isRated = false,
                        )
                    }
                    .toList()

                val unavailableReason = resolveUnavailableReason(
                    detail = bundle.detail,
                    votingStatus = bundle.votingStatus,
                    hasEligiblePlayers = eligiblePlayers.isNotEmpty(),
                )

                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        isNotFound = false,
                        errorMessage = null,
                        unavailableReason = unavailableReason,
                        groupName = matchGroup.name,
                        matchShortDateLabel = shortDateLabel,
                        votingDeadlineLabel = deadlineLabel,
                        players = eligiblePlayers,
                        drafts = emptyMap(),
                        activeSheet = null,
                        showSubmitDialog = false,
                        showDiscardDialog = false,
                        submitErrorMessage = null,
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

    fun openPlayerSheet(playerId: String) {
        val state = _uiState.value
        if (state.isSubmitting || state.unavailableReason != null) return
        val player = state.players.firstOrNull { it.userId == playerId } ?: return
        val existingDraft = state.drafts[playerId]

        val sheetState = when (existingDraft) {
            is PlayerVoteDraft.Overall -> RatingSheetState(
                playerId = player.userId,
                playerName = player.name,
                playerPictureUrl = player.pictureUrl,
                isEditing = true,
                selectedTab = VoteRatingTab.OVERALL,
                overallScore = existingDraft.score,
                attributeScores = emptyMap(),
            )
            is PlayerVoteDraft.Attributes -> RatingSheetState(
                playerId = player.userId,
                playerName = player.name,
                playerPictureUrl = player.pictureUrl,
                isEditing = true,
                selectedTab = VoteRatingTab.ATTRIBUTES,
                overallScore = null,
                attributeScores = existingDraft.scores,
            )
            null -> RatingSheetState(
                playerId = player.userId,
                playerName = player.name,
                playerPictureUrl = player.pictureUrl,
                isEditing = false,
                selectedTab = VoteRatingTab.OVERALL,
                overallScore = null,
                attributeScores = emptyMap(),
            )
        }

        _uiState.update { it.copy(activeSheet = sheetState) }
    }

    fun dismissPlayerSheet() {
        _uiState.update { it.copy(activeSheet = null) }
    }

    fun selectSheetTab(tab: VoteRatingTab) {
        _uiState.update { state ->
            val currentSheet = state.activeSheet ?: return@update state
            state.copy(activeSheet = currentSheet.copy(selectedTab = tab))
        }
    }

    fun updateSheetOverallScore(score: Int) {
        val clamped = score.coerceIn(MIN_SCORE, MAX_SCORE)
        _uiState.update { state ->
            val currentSheet = state.activeSheet ?: return@update state
            state.copy(activeSheet = currentSheet.copy(overallScore = clamped))
        }
    }

    fun updateSheetAttributeScore(category: VoteCategory, score: Int) {
        if (category == VoteCategory.OVERALL) return
        val clamped = score.coerceIn(MIN_SCORE, MAX_SCORE)
        _uiState.update { state ->
            val currentSheet = state.activeSheet ?: return@update state
            val updatedAttributes = currentSheet.attributeScores.toMutableMap().apply {
                put(category, clamped)
            }
            state.copy(activeSheet = currentSheet.copy(attributeScores = updatedAttributes))
        }
    }

    fun clearSheetAttributeScore(category: VoteCategory) {
        _uiState.update { state ->
            val currentSheet = state.activeSheet ?: return@update state
            if (category !in currentSheet.attributeScores) return@update state
            val updatedAttributes = currentSheet.attributeScores.toMutableMap().apply {
                remove(category)
            }
            state.copy(activeSheet = currentSheet.copy(attributeScores = updatedAttributes))
        }
    }

    fun saveSheetRating() {
        _uiState.update { state ->
            val sheet = state.activeSheet ?: return@update state
            if (!sheet.canSave) return@update state

            val draft: PlayerVoteDraft = when (sheet.selectedTab) {
                VoteRatingTab.OVERALL -> PlayerVoteDraft.Overall(
                    score = sheet.overallScore ?: return@update state,
                )
                VoteRatingTab.ATTRIBUTES -> PlayerVoteDraft.Attributes(
                    scores = sheet.attributeScores.toMap(),
                )
            }

            val updatedDrafts = state.drafts.toMutableMap().apply {
                put(sheet.playerId, draft)
            }

            state.copy(
                drafts = updatedDrafts,
                players = state.players.map { player ->
                    if (player.userId == sheet.playerId) player.copy(isRated = true) else player
                },
                activeSheet = null,
                submitErrorMessage = null,
            )
        }
    }

    fun removeSheetRating() {
        _uiState.update { state ->
            val sheet = state.activeSheet ?: return@update state
            val updatedDrafts = state.drafts.toMutableMap().apply {
                remove(sheet.playerId)
            }
            state.copy(
                drafts = updatedDrafts,
                players = state.players.map { player ->
                    if (player.userId == sheet.playerId) player.copy(isRated = false) else player
                },
                activeSheet = null,
                submitErrorMessage = null,
            )
        }
    }

    fun openSubmitDialog() {
        val state = _uiState.value
        if (!state.canSubmit) return
        _uiState.update {
            it.copy(
                showSubmitDialog = true,
                submitErrorMessage = null,
            )
        }
    }

    fun dismissSubmitDialog() {
        if (_uiState.value.isSubmitting) return
        _uiState.update {
            it.copy(
                showSubmitDialog = false,
                submitErrorMessage = null,
            )
        }
    }

    fun confirmSubmitVotes() {
        val state = _uiState.value
        if (!state.canSubmit) return

        val ratings = state.players.mapNotNull { player ->
            when (val draft = state.drafts[player.userId]) {
                is PlayerVoteDraft.Overall -> PlayerRatingRequestDto(
                    playerId = player.userId,
                    overall = draft.score,
                )
                is PlayerVoteDraft.Attributes -> PlayerRatingRequestDto(
                    playerId = player.userId,
                    attributes = draft.scores,
                )
                null -> null
            }
        }
        if (ratings.isEmpty()) return

        _uiState.update {
            it.copy(
                isSubmitting = true,
                submitErrorMessage = null,
            )
        }

        viewModelScope.launch {
            try {
                voteRepository.castVotes(
                    matchId = matchId,
                    ratings = ratings,
                )
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        showSubmitDialog = false,
                        submitErrorMessage = null,
                        hasSubmittedSuccessfully = true,
                    )
                }
            } catch (error: ApiError) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        submitErrorMessage = error.toUiText(),
                    )
                }
            }
        }
    }

    fun openDiscardDialog() {
        val state = _uiState.value
        if (state.isSubmitting) return
        _uiState.update { it.copy(showDiscardDialog = true) }
    }

    fun dismissDiscardDialog() {
        _uiState.update { it.copy(showDiscardDialog = false) }
    }

    private fun resolveUnavailableReason(
        detail: MatchDetailResponseDto,
        votingStatus: VotingStatusResponseDto,
        hasEligiblePlayers: Boolean,
    ): VoteUnavailableReason? {
        if (detail.myStatus != AttendanceStatus.CONFIRMED) {
            return VoteUnavailableReason.NOT_PARTICIPANT
        }
        if (votingStatus.hasVoted) {
            return VoteUnavailableReason.ALREADY_VOTED
        }
        if (!votingStatus.open || detail.match.status != MatchStatus.COMPLETED) {
            return VoteUnavailableReason.CLOSED
        }
        if (!hasEligiblePlayers) {
            return VoteUnavailableReason.NO_PLAYERS
        }
        return null
    }

    private fun ApiError.toUiText(): UiText =
        detailMessage?.let(UiText::DynamicString) ?: UiText.StringResource(messageResId)

    private data class LoadedVotingBundle(
        val userId: String,
        val groups: List<GroupResponseDto>,
        val detail: MatchDetailResponseDto,
        val votingStatus: VotingStatusResponseDto,
    )

    companion object {
        private const val MIN_SCORE = 0
        private const val MAX_SCORE = 10
    }
}
