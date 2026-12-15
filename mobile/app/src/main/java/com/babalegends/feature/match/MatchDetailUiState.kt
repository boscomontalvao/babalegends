package com.babalegends.feature.match

import com.babalegends.core.ui.UiText
import com.babalegends.data.dto.AttendanceStatus
import com.babalegends.data.dto.MatchStatus

enum class MatchConfirmationAction {
    COMPLETE_MATCH,
    CANCEL_MATCH,
    DELETE_TEAMS,
    REDRAW_TEAMS,
}

sealed interface MatchVotingBannerUiModel {
    data class OpenToVote(val remainingHours: Long) : MatchVotingBannerUiModel
    data object AlreadyVoted : MatchVotingBannerUiModel
}

data class MatchAttendeeRowUiModel(
    val userId: String,
    val name: String,
    val pictureUrl: String?,
    val status: AttendanceStatus,
    val respondedAtLabel: String?,
    val isCurrentUser: Boolean,
)

data class MatchTeamPlayerUiModel(
    val userId: String,
    val name: String,
    val pictureUrl: String?,
)

data class MatchDrawnTeamUiModel(
    val id: String,
    val name: String,
    val players: List<MatchTeamPlayerUiModel>,
)

data class MatchDetailUiState(
    val isLoading: Boolean = true,
    val isNotFound: Boolean = false,
    val errorMessage: UiText? = null,
    val matchId: String = "",
    val fullScheduleLabel: String = "",
    val shortScheduleLabel: String = "",
    val location: String = "",
    val status: MatchStatus = MatchStatus.SCHEDULED,
    val confirmedCount: Int = 0,
    val slots: Int = 0,
    val isPastMatchTime: Boolean = false,
    val isAdmin: Boolean = false,
    val canScheduleMatches: Boolean = false,
    val myStatus: AttendanceStatus = AttendanceStatus.PENDING,
    val myRespondedAtLabel: String? = null,
    val isSubmittingAttendance: Boolean = false,
    val attendanceErrorMessage: UiText? = null,
    val isAttendanceSheetVisible: Boolean = false,
    val sheetSelectedStatus: AttendanceStatus = AttendanceStatus.CONFIRMED,
    val selectedTeamCount: Int = 2,
    val maxTeamCount: Int = 0,
    val isDrawingTeams: Boolean = false,
    val drawErrorMessage: UiText? = null,
    val teams: List<MatchDrawnTeamUiModel> = emptyList(),
    val revealedTeamIdsSignature: String? = null,
    val attendees: List<MatchAttendeeRowUiModel> = emptyList(),
    val activeConfirmationAction: MatchConfirmationAction? = null,
    val isSubmittingConfirmation: Boolean = false,
    val confirmationErrorMessage: UiText? = null,
    val votingBanner: MatchVotingBannerUiModel? = null,
) {
    val isMatchFull: Boolean
        get() = slots > 0 && confirmedCount >= slots

    val canManageMatch: Boolean
        get() = status == MatchStatus.SCHEDULED && canScheduleMatches

    val showTeamDrawPanel: Boolean
        get() = status == MatchStatus.SCHEDULED && isAdmin

    val isDrawAvailable: Boolean
        get() = !isPastMatchTime && maxTeamCount >= MIN_TEAM_COUNT

    val canDeleteTeams: Boolean
        get() = showTeamDrawPanel && teams.isNotEmpty() && !isPastMatchTime

    val isCurrentUserConfirmedInTeams: Boolean
        get() {
            if (myStatus != AttendanceStatus.CONFIRMED) return false
            val currentUserId = attendees.firstOrNull { it.isCurrentUser }?.userId ?: return false
            return teams.any { team -> team.players.any { it.userId == currentUserId } }
        }

    val currentTeamsSignature: String
        get() = teams
            .map { it.id.trim() }
            .filter { it.isNotEmpty() }
            .sorted()
            .joinToString(TEAM_SIGNATURE_SEPARATOR)

    val hasRevealedCurrentTeams: Boolean
        get() = currentTeamsSignature.isNotEmpty() &&
            currentTeamsSignature == revealedTeamIdsSignature

    val showMemberViewTeamsInsteadOfReveal: Boolean
        get() = !isAdmin && (!isCurrentUserConfirmedInTeams || hasRevealedCurrentTeams)

    companion object {
        private const val MIN_TEAM_COUNT = 2
        private const val TEAM_SIGNATURE_SEPARATOR = ","
    }
}
