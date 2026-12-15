package com.babalegends.feature.vote

import com.babalegends.core.ui.UiText
import com.babalegends.data.dto.VoteCategory

enum class VoteRatingTab {
    OVERALL,
    ATTRIBUTES,
}

enum class VoteUnavailableReason {
    CLOSED,
    ALREADY_VOTED,
    NOT_PARTICIPANT,
    NO_PLAYERS,
}

sealed interface PlayerVoteDraft {
    data class Overall(val score: Int) : PlayerVoteDraft
    data class Attributes(val scores: Map<VoteCategory, Int>) : PlayerVoteDraft
}

data class VotePlayerUiModel(
    val userId: String,
    val name: String,
    val pictureUrl: String?,
    val isRated: Boolean,
)

data class RatingSheetState(
    val playerId: String,
    val playerName: String,
    val playerPictureUrl: String?,
    val isEditing: Boolean,
    val selectedTab: VoteRatingTab,
    val overallScore: Int? = null,
    val attributeScores: Map<VoteCategory, Int> = emptyMap(),
) {
    val canSave: Boolean
        get() = when (selectedTab) {
            VoteRatingTab.OVERALL -> overallScore != null
            VoteRatingTab.ATTRIBUTES -> attributeScores.isNotEmpty()
        }
}

data class VoteUiState(
    val isLoading: Boolean = true,
    val isNotFound: Boolean = false,
    val errorMessage: UiText? = null,
    val unavailableReason: VoteUnavailableReason? = null,
    val groupName: String = "",
    val matchShortDateLabel: String = "",
    val votingDeadlineLabel: String? = null,
    val players: List<VotePlayerUiModel> = emptyList(),
    val drafts: Map<String, PlayerVoteDraft> = emptyMap(),
    val activeSheet: RatingSheetState? = null,
    val showSubmitDialog: Boolean = false,
    val isSubmitting: Boolean = false,
    val submitErrorMessage: UiText? = null,
    val showDiscardDialog: Boolean = false,
    val hasSubmittedSuccessfully: Boolean = false,
) {
    val ratedCount: Int
        get() = drafts.size

    val totalPlayers: Int
        get() = players.size

    val hasUnsavedDrafts: Boolean
        get() = drafts.isNotEmpty()

    val canSubmit: Boolean
        get() = ratedCount > 0 && !isSubmitting
}
