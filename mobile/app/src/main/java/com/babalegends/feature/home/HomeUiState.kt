package com.babalegends.feature.home

import com.babalegends.core.ui.GroupOptionUiModel
import com.babalegends.core.ui.MatchCountdown
import com.babalegends.core.ui.UiText
import com.babalegends.data.dto.AttendanceStatus
import com.babalegends.data.dto.GroupRole
import com.babalegends.data.dto.MatchStatus

data class HomeAttendeeUiModel(
    val userId: String,
    val name: String,
    val pictureUrl: String?,
    val isCurrentUser: Boolean,
)

data class HomeNextMatchUiModel(
    val id: String,
    val scheduleLabel: String,
    val location: String,
    val countdown: MatchCountdown,
    val confirmedCount: Int,
    val slots: Int,
    val pendingCount: Int,
    val declinedCount: Int,
    val myStatus: AttendanceStatus,
    val myRespondedAtLabel: String?,
    val confirmedAttendees: List<HomeAttendeeUiModel>,
)

data class HomeRecentMatchUiModel(
    val id: String,
    val scheduleLabel: String,
    val status: MatchStatus,
    val confirmedCount: Int,
    val slots: Int,
)

data class HomeUiState(
    val isLoading: Boolean = true,
    val errorMessage: UiText? = null,
    val userFirstName: String = "",
    val userFullName: String = "",
    val userPictureUrl: String? = null,
    val groups: List<GroupOptionUiModel> = emptyList(),
    val activeGroupId: String? = null,
    val activeGroupName: String? = null,
    val activeGroupRole: GroupRole? = null,
    val isSwitchingGroup: Boolean = false,
    val nextMatch: HomeNextMatchUiModel? = null,
    val recentMatches: List<HomeRecentMatchUiModel> = emptyList(),
    val isSubmittingAttendance: Boolean = false,
    val attendanceErrorMessage: UiText? = null,
    val isAttendanceSheetVisible: Boolean = false,
    val sheetSelectedStatus: AttendanceStatus = AttendanceStatus.CONFIRMED,
    val isGroupSelectorSheetVisible: Boolean = false,
    val isCreateGroupSheetVisible: Boolean = false,
    val createGroupName: String = "",
    val createGroupAllowMemberScheduling: Boolean = false,
    val createGroupNameError: UiText? = null,
    val createGroupGeneralError: UiText? = null,
    val isCreatingGroup: Boolean = false,
    val isLoggingOut: Boolean = false,
)
