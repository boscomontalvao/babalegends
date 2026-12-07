package com.babalegends.feature.match

import com.babalegends.core.ui.GroupOptionUiModel
import com.babalegends.core.ui.UiText
import com.babalegends.data.dto.GroupRole
import com.babalegends.data.dto.MatchStatus

enum class MatchListFilter {
    ALL,
    SCHEDULED,
    COMPLETED,
    CANCELLED,
}

enum class MatchSortDirection {
    DESC,
    ASC,
}

data class MatchCardUiModel(
    val id: String,
    val scheduleLabel: String,
    val location: String,
    val status: MatchStatus,
    val confirmedCount: Int,
    val slots: Int,
)

data class MatchesUiState(
    val isLoading: Boolean = true,
    val errorMessage: UiText? = null,
    val userFullName: String = "",
    val userPictureUrl: String? = null,
    val groups: List<GroupOptionUiModel> = emptyList(),
    val activeGroupId: String? = null,
    val activeGroupName: String? = null,
    val activeGroupRole: GroupRole? = null,
    val canScheduleMatches: Boolean = false,
    val isSwitchingGroup: Boolean = false,
    val selectedFilter: MatchListFilter = MatchListFilter.ALL,
    val sortDirection: MatchSortDirection = MatchSortDirection.DESC,
    val totalCount: Int = 0,
    val scheduledCount: Int = 0,
    val completedCount: Int = 0,
    val cancelledCount: Int = 0,
    val filteredMatches: List<MatchCardUiModel> = emptyList(),
    val isGroupSelectorSheetVisible: Boolean = false,
    val isCreateGroupSheetVisible: Boolean = false,
    val createGroupName: String = "",
    val createGroupAllowMemberScheduling: Boolean = false,
    val createGroupNameError: UiText? = null,
    val createGroupGeneralError: UiText? = null,
    val isCreatingGroup: Boolean = false,
    val isLoggingOut: Boolean = false,
)
