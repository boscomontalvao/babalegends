package com.babalegends.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babalegends.R
import com.babalegends.core.network.ApiError
import com.babalegends.core.ui.GroupOptionUiModel
import com.babalegends.core.ui.HomeDateTimeFormatter
import com.babalegends.core.ui.UiText
import com.babalegends.data.dto.AttendanceStatus
import com.babalegends.data.dto.MatchDetailResponseDto
import com.babalegends.data.dto.MatchResponseDto
import com.babalegends.data.dto.MatchStatus
import com.babalegends.data.repository.AuthRepository
import com.babalegends.data.repository.GroupRepository
import com.babalegends.data.repository.MatchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.Collator
import java.time.LocalDateTime
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val groupRepository: GroupRepository,
    private val matchRepository: MatchRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var currentUserId: String? = null
    private var groupLoadJob: Job? = null
    private val ptBrCollator: Collator = Collator.getInstance(Locale.forLanguageTag("pt-BR"))

    init {
        loadHomeData()
        observeActiveGroupChanges()
        observeGroupUpdates()
        observeMatchUpdates()
        observeLoggedUserUpdates()
    }

    fun loadHomeData() {
        groupLoadJob?.cancel()
        _uiState.update {
            it.copy(
                isLoading = true,
                isSwitchingGroup = false,
                errorMessage = null,
                attendanceErrorMessage = null,
            )
        }

        groupLoadJob = viewModelScope.launch {
            try {
                val user = authRepository.getLoggedUser()
                currentUserId = user.id
                val firstName = extractFirstName(user.name)
                val groups = groupRepository.listMyGroups()
                val groupOptions = groups.map { group ->
                    GroupOptionUiModel(
                        id = group.id,
                        name = group.name,
                        myRole = group.myRole,
                        allowMemberScheduling = group.allowMemberScheduling,
                    )
                }

                if (groupOptions.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            userFirstName = firstName,
                            userFullName = user.name,
                            userPictureUrl = user.picture,
                            groups = emptyList(),
                            activeGroupId = null,
                            activeGroupName = null,
                            activeGroupRole = null,
                            nextMatch = null,
                            recentMatches = emptyList(),
                        )
                    }
                    return@launch
                }

                val currentGroupId = groupRepository.activeGroupId.value ?: _uiState.value.activeGroupId
                val activeGroup = groupOptions.firstOrNull { it.id == currentGroupId } ?: groupOptions.first()
                groupRepository.selectActiveGroup(activeGroup.id)
                val (nextMatchModel, recentMatchModels) = loadGroupMatchesForUi(
                    groupId = activeGroup.id,
                    userId = user.id,
                )

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        userFirstName = firstName,
                        userFullName = user.name,
                        userPictureUrl = user.picture,
                        groups = groupOptions,
                        activeGroupId = activeGroup.id,
                        activeGroupName = activeGroup.name,
                        activeGroupRole = activeGroup.myRole,
                        nextMatch = nextMatchModel,
                        recentMatches = recentMatchModels,
                    )
                }
            } catch (error: ApiError) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.toUiText(),
                    )
                }
            }
        }
    }

    fun openGroupSelectorSheet() {
        if (_uiState.value.groups.isEmpty()) return
        _uiState.update { it.copy(isGroupSelectorSheetVisible = true) }
    }

    fun dismissGroupSelectorSheet() {
        _uiState.update { it.copy(isGroupSelectorSheetVisible = false) }
    }

    fun selectActiveGroup(groupId: String) {
        val state = _uiState.value
        val selectedGroup = state.groups.firstOrNull { it.id == groupId } ?: return
        _uiState.update { it.copy(isGroupSelectorSheetVisible = false) }

        if (groupId == state.activeGroupId && state.errorMessage == null && !state.isSwitchingGroup) {
            return
        }

        groupRepository.selectActiveGroup(selectedGroup.id)
        groupLoadJob?.cancel()
        _uiState.update {
            it.copy(
                activeGroupId = selectedGroup.id,
                activeGroupName = selectedGroup.name,
                activeGroupRole = selectedGroup.myRole,
                isSwitchingGroup = true,
                errorMessage = null,
                attendanceErrorMessage = null,
            )
        }

        groupLoadJob = viewModelScope.launch {
            try {
                val userId = currentUserId ?: authRepository.getLoggedUser().also { currentUserId = it.id }.id
                val (nextMatchModel, recentMatchModels) = loadGroupMatchesForUi(
                    groupId = selectedGroup.id,
                    userId = userId,
                )
                _uiState.update {
                    it.copy(
                        isSwitchingGroup = false,
                        errorMessage = null,
                        nextMatch = nextMatchModel,
                        recentMatches = recentMatchModels,
                    )
                }
            } catch (error: ApiError) {
                _uiState.update {
                    it.copy(
                        isSwitchingGroup = false,
                        errorMessage = error.toUiText(),
                    )
                }
            }
        }
    }

    fun openCreateGroupSheet() {
        _uiState.update {
            it.copy(
                isGroupSelectorSheetVisible = false,
                isCreateGroupSheetVisible = true,
                createGroupName = "",
                createGroupAllowMemberScheduling = false,
                createGroupNameError = null,
                createGroupGeneralError = null,
            )
        }
    }

    fun dismissCreateGroupSheet() {
        if (_uiState.value.isCreatingGroup) return
        _uiState.update {
            it.copy(
                isCreateGroupSheetVisible = false,
                createGroupNameError = null,
                createGroupGeneralError = null,
            )
        }
    }

    fun updateCreateGroupName(name: String) {
        _uiState.update {
            it.copy(
                createGroupName = name,
                createGroupNameError = null,
                createGroupGeneralError = null,
            )
        }
    }

    fun updateCreateGroupAllowMemberScheduling(allowed: Boolean) {
        if (_uiState.value.isCreatingGroup) return
        _uiState.update { it.copy(createGroupAllowMemberScheduling = allowed) }
    }

    fun submitCreateGroup() {
        val state = _uiState.value
        if (state.isCreatingGroup) return

        val trimmedName = state.createGroupName.trim()
        val nameValidationError = when {
            trimmedName.isEmpty() -> UiText.StringResource(R.string.validation_group_name_required)
            trimmedName.length > GROUP_NAME_MAX_LENGTH -> UiText.StringResource(R.string.validation_name_max_length)
            else -> null
        }
        if (nameValidationError != null) {
            _uiState.update { it.copy(createGroupNameError = nameValidationError) }
            return
        }

        _uiState.update {
            it.copy(
                isCreatingGroup = true,
                createGroupNameError = null,
                createGroupGeneralError = null,
            )
        }

        viewModelScope.launch {
            try {
                val createdGroup = groupRepository.createGroup(
                    name = trimmedName,
                    allowMemberScheduling = state.createGroupAllowMemberScheduling,
                )
                val newOption = GroupOptionUiModel(
                    id = createdGroup.id,
                    name = createdGroup.name,
                    myRole = createdGroup.myRole,
                    allowMemberScheduling = createdGroup.allowMemberScheduling,
                )
                _uiState.update {
                    it.copy(
                        groups = it.groups + newOption,
                        activeGroupId = createdGroup.id,
                        activeGroupName = createdGroup.name,
                        activeGroupRole = createdGroup.myRole,
                        nextMatch = null,
                        recentMatches = emptyList(),
                        isSwitchingGroup = false,
                        isCreatingGroup = false,
                        isCreateGroupSheetVisible = false,
                        createGroupName = "",
                        createGroupAllowMemberScheduling = false,
                        createGroupNameError = null,
                        createGroupGeneralError = null,
                        attendanceErrorMessage = null,
                    )
                }
            } catch (error: ApiError) {
                val serverNameError = (error as? ApiError.Validation)?.fieldErrors?.get(FIELD_NAME)
                _uiState.update {
                    if (serverNameError != null) {
                        it.copy(
                            isCreatingGroup = false,
                            createGroupNameError = UiText.DynamicString(serverNameError),
                        )
                    } else {
                        it.copy(
                            isCreatingGroup = false,
                            createGroupGeneralError = error.toUiText(),
                        )
                    }
                }
            }
        }
    }

    fun respondToNextMatch(status: AttendanceStatus) {
        val nextMatch = _uiState.value.nextMatch ?: return
        val loggedUserId = currentUserId ?: return
        if (_uiState.value.isSubmittingAttendance) return

        _uiState.update {
            it.copy(
                isSubmittingAttendance = true,
                attendanceErrorMessage = null,
            )
        }

        viewModelScope.launch {
            try {
                matchRepository.respondToMatchAttendance(
                    matchId = nextMatch.id,
                    status = status,
                )
                val refreshedDetail = matchRepository.getMatch(matchId = nextMatch.id)
                val refreshedModel = buildNextMatchModel(
                    detail = refreshedDetail,
                    currentUserId = loggedUserId,
                    now = LocalDateTime.now(),
                )
                _uiState.update {
                    it.copy(
                        nextMatch = refreshedModel,
                        isSubmittingAttendance = false,
                        attendanceErrorMessage = null,
                        isAttendanceSheetVisible = false,
                    )
                }
            } catch (error: ApiError) {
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
        val currentStatus = _uiState.value.nextMatch?.myStatus ?: return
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
        val nextMatch = state.nextMatch ?: return
        if (state.sheetSelectedStatus == nextMatch.myStatus) {
            dismissAttendanceSheet()
            return
        }
        respondToNextMatch(state.sheetSelectedStatus)
    }

    fun logoutUser() {
        if (_uiState.value.isLoggingOut) return
        _uiState.update { it.copy(isLoggingOut = true) }
        viewModelScope.launch {
            groupRepository.clearActiveGroup()
            authRepository.logoutUser()
        }
    }

    private fun observeActiveGroupChanges() {
        viewModelScope.launch {
            groupRepository.activeGroupId.collect { newGroupId ->
                val state = _uiState.value
                if (state.isLoading || newGroupId == null || newGroupId == state.activeGroupId) {
                    return@collect
                }
                if (state.groups.any { it.id == newGroupId }) {
                    selectActiveGroup(newGroupId)
                } else {
                    loadHomeData()
                }
            }
        }
    }

    private fun observeMatchUpdates() {
        viewModelScope.launch {
            matchRepository.matchUpdates.collect {
                val state = _uiState.value
                val activeGroupId = state.activeGroupId ?: return@collect
                val userId = currentUserId ?: return@collect
                if (state.isLoading || state.isSwitchingGroup) {
                    return@collect
                }
                try {
                    val (nextMatchModel, recentMatchModels) = loadGroupMatchesForUi(
                        groupId = activeGroupId,
                        userId = userId,
                    )
                    _uiState.update { currentState ->
                        if (currentState.activeGroupId != activeGroupId) {
                            return@update currentState
                        }
                        currentState.copy(
                            nextMatch = nextMatchModel,
                            recentMatches = recentMatchModels,
                        )
                    }
                } catch (_: ApiError) {
                    // Keep the last loaded home state if background refresh fails.
                }
            }
        }
    }

    private suspend fun loadGroupMatchesForUi(
        groupId: String,
        userId: String,
    ): Pair<HomeNextMatchUiModel?, List<HomeRecentMatchUiModel>> {
        val matches = matchRepository.listGroupMatches(groupId = groupId)
        val now = LocalDateTime.now()
        val nextMatchSummary = findNextScheduledMatch(matches = matches, now = now)
        val recentMatchModels = buildRecentMatches(matches = matches)
        val nextMatchModel = nextMatchSummary?.let { summary ->
            val detail = matchRepository.getMatch(matchId = summary.id)
            buildNextMatchModel(detail = detail, currentUserId = userId, now = now)
        }
        return nextMatchModel to recentMatchModels
    }

    private fun observeGroupUpdates() {
        viewModelScope.launch {
            groupRepository.groupUpdates.collect { updatedGroup ->
                _uiState.update { state ->
                    state.copy(
                        groups = state.groups.map { option ->
                            if (option.id == updatedGroup.id) {
                                option.copy(
                                    name = updatedGroup.name,
                                    myRole = updatedGroup.myRole,
                                    allowMemberScheduling = updatedGroup.allowMemberScheduling,
                                )
                            } else {
                                option
                            }
                        },
                        activeGroupName = if (state.activeGroupId == updatedGroup.id) {
                            updatedGroup.name
                        } else {
                            state.activeGroupName
                        },
                        activeGroupRole = if (state.activeGroupId == updatedGroup.id) {
                            updatedGroup.myRole
                        } else {
                            state.activeGroupRole
                        },
                    )
                }
            }
        }
    }

    private fun observeLoggedUserUpdates() {
        viewModelScope.launch {
            authRepository.loggedUserUpdates.collect { updatedUser ->
                _uiState.update {
                    it.copy(
                        userFirstName = extractFirstName(updatedUser.name),
                        userFullName = updatedUser.name,
                        userPictureUrl = updatedUser.picture,
                    )
                }
            }
        }
    }

    private fun extractFirstName(fullName: String): String =
        fullName.trim().split(Regex("\\s+")).firstOrNull().orEmpty()

    private fun findNextScheduledMatch(
        matches: List<MatchResponseDto>,
        now: LocalDateTime,
    ): MatchResponseDto? =
        matches
            .filter { match ->
                match.status == MatchStatus.SCHEDULED &&
                    HomeDateTimeFormatter.parseScheduledLocalDateTime(match.scheduledAt).isAfter(now)
            }
            .minByOrNull { it.scheduledAt }

    private fun buildRecentMatches(matches: List<MatchResponseDto>): List<HomeRecentMatchUiModel> =
        matches
            .filter { it.status != MatchStatus.SCHEDULED }
            .sortedByDescending { it.scheduledAt }
            .take(RECENT_MATCHES_LIMIT)
            .map { match ->
                val scheduledAt = HomeDateTimeFormatter.parseScheduledLocalDateTime(match.scheduledAt)
                HomeRecentMatchUiModel(
                    id = match.id,
                    scheduleLabel = HomeDateTimeFormatter.formatMatchSchedule(scheduledAt),
                    status = match.status,
                    confirmedCount = match.confirmedCount.toInt(),
                    slots = match.slots,
                )
            }

    private fun buildNextMatchModel(
        detail: MatchDetailResponseDto,
        currentUserId: String,
        now: LocalDateTime,
    ): HomeNextMatchUiModel {
        val scheduledAt = HomeDateTimeFormatter.parseScheduledLocalDateTime(detail.match.scheduledAt)
        val confirmedList = detail.attendances.filter { it.status == AttendanceStatus.CONFIRMED }
        val pendingCount = detail.attendances.count { it.status == AttendanceStatus.PENDING }
        val declinedCount = detail.attendances.count { it.status == AttendanceStatus.DECLINED }

        val sortedConfirmedAttendees = confirmedList
            .sortedWith { first, second ->
                when {
                    first.userId == currentUserId && second.userId != currentUserId -> -1
                    second.userId == currentUserId && first.userId != currentUserId -> 1
                    else -> ptBrCollator.compare(first.name, second.name)
                }
            }
            .map { attendee ->
                HomeAttendeeUiModel(
                    userId = attendee.userId,
                    name = attendee.name,
                    pictureUrl = attendee.picture,
                    isCurrentUser = attendee.userId == currentUserId,
                )
            }

        val myRespondedAtLabel = detail.attendances
            .firstOrNull { it.userId == currentUserId }
            ?.respondedAt
            ?.let(HomeDateTimeFormatter::formatRespondedInstant)

        return HomeNextMatchUiModel(
            id = detail.match.id,
            scheduleLabel = HomeDateTimeFormatter.formatMatchSchedule(scheduledAt),
            location = detail.match.location,
            countdown = HomeDateTimeFormatter.computeCountdown(scheduledAt = scheduledAt, now = now),
            confirmedCount = detail.match.confirmedCount.toInt(),
            slots = detail.match.slots,
            pendingCount = pendingCount,
            declinedCount = declinedCount,
            myStatus = detail.myStatus ?: AttendanceStatus.PENDING,
            myRespondedAtLabel = myRespondedAtLabel,
            confirmedAttendees = sortedConfirmedAttendees,
        )
    }

    private fun ApiError.toUiText(): UiText =
        detailMessage?.let(UiText::DynamicString) ?: UiText.StringResource(messageResId)

    companion object {
        private const val RECENT_MATCHES_LIMIT = 3
        private const val GROUP_NAME_MAX_LENGTH = 150
        private const val FIELD_NAME = "name"
    }
}
