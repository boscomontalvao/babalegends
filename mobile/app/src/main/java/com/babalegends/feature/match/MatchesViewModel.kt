package com.babalegends.feature.match

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babalegends.R
import com.babalegends.core.network.ApiError
import com.babalegends.core.ui.GroupOptionUiModel
import com.babalegends.core.ui.HomeDateTimeFormatter
import com.babalegends.core.ui.UiText
import com.babalegends.data.dto.GroupRole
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
import java.time.LocalDateTime
import javax.inject.Inject

@HiltViewModel
class MatchesViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val groupRepository: GroupRepository,
    private val matchRepository: MatchRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MatchesUiState())
    val uiState: StateFlow<MatchesUiState> = _uiState.asStateFlow()

    private var allGroupMatches: List<MatchResponseDto> = emptyList()
    private var groupLoadJob: Job? = null

    init {
        loadMatchesData()
        observeActiveGroupChanges()
        observeGroupUpdates()
        observeMatchUpdates()
        observeLoggedUserUpdates()
    }

    fun loadMatchesData() {
        groupLoadJob?.cancel()
        _uiState.update {
            it.copy(
                isLoading = true,
                isSwitchingGroup = false,
                errorMessage = null,
            )
        }

        groupLoadJob = viewModelScope.launch {
            try {
                val user = authRepository.getLoggedUser()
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
                    allGroupMatches = emptyList()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            userFullName = user.name,
                            userPictureUrl = user.picture,
                            groups = emptyList(),
                            activeGroupId = null,
                            activeGroupName = null,
                            activeGroupRole = null,
                            canScheduleMatches = false,
                            totalCount = 0,
                            scheduledCount = 0,
                            completedCount = 0,
                            cancelledCount = 0,
                            filteredMatches = emptyList(),
                        )
                    }
                    return@launch
                }

                val currentGroupId = groupRepository.activeGroupId.value ?: _uiState.value.activeGroupId
                val activeGroup = groupOptions.firstOrNull { it.id == currentGroupId } ?: groupOptions.first()
                groupRepository.selectActiveGroup(activeGroup.id)

                val matches = matchRepository.listGroupMatches(groupId = activeGroup.id)
                allGroupMatches = matches

                _uiState.update { state ->
                    applyMatchesToState(
                        state = state.copy(
                            isLoading = false,
                            errorMessage = null,
                            userFullName = user.name,
                            userPictureUrl = user.picture,
                            groups = groupOptions,
                            activeGroupId = activeGroup.id,
                            activeGroupName = activeGroup.name,
                            activeGroupRole = activeGroup.myRole,
                            canScheduleMatches = canGroupSchedule(activeGroup),
                        ),
                        matches = matches,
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

    fun selectFilter(filter: MatchListFilter) {
        _uiState.update { state ->
            if (state.selectedFilter == filter) {
                state
            } else {
                state.copy(
                    selectedFilter = filter,
                    filteredMatches = buildFilteredAndSortedMatches(
                        matches = allGroupMatches,
                        filter = filter,
                        sortDirection = state.sortDirection,
                    ),
                )
            }
        }
    }

    fun toggleSortDirection() {
        _uiState.update { state ->
            val nextDirection = when (state.sortDirection) {
                MatchSortDirection.DESC -> MatchSortDirection.ASC
                MatchSortDirection.ASC -> MatchSortDirection.DESC
            }
            state.copy(
                sortDirection = nextDirection,
                filteredMatches = buildFilteredAndSortedMatches(
                    matches = allGroupMatches,
                    filter = state.selectedFilter,
                    sortDirection = nextDirection,
                ),
            )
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
                canScheduleMatches = canGroupSchedule(selectedGroup),
                isSwitchingGroup = true,
                errorMessage = null,
            )
        }

        groupLoadJob = viewModelScope.launch {
            try {
                val matches = matchRepository.listGroupMatches(groupId = selectedGroup.id)
                allGroupMatches = matches
                _uiState.update { currentState ->
                    applyMatchesToState(
                        state = currentState.copy(
                            isSwitchingGroup = false,
                            errorMessage = null,
                        ),
                        matches = matches,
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
                allGroupMatches = emptyList()
                _uiState.update {
                    it.copy(
                        groups = it.groups + newOption,
                        activeGroupId = createdGroup.id,
                        activeGroupName = createdGroup.name,
                        activeGroupRole = createdGroup.myRole,
                        canScheduleMatches = true,
                        selectedFilter = MatchListFilter.ALL,
                        totalCount = 0,
                        scheduledCount = 0,
                        completedCount = 0,
                        cancelledCount = 0,
                        filteredMatches = emptyList(),
                        isSwitchingGroup = false,
                        isCreatingGroup = false,
                        isCreateGroupSheetVisible = false,
                        createGroupName = "",
                        createGroupAllowMemberScheduling = false,
                        createGroupNameError = null,
                        createGroupGeneralError = null,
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
                    loadMatchesData()
                }
            }
        }
    }

    private fun observeMatchUpdates() {
        viewModelScope.launch {
            matchRepository.matchUpdates.collect {
                val state = _uiState.value
                val activeGroupId = state.activeGroupId ?: return@collect
                if (state.isLoading || state.isSwitchingGroup) {
                    return@collect
                }
                try {
                    val matches = matchRepository.listGroupMatches(groupId = activeGroupId)
                    if (_uiState.value.activeGroupId != activeGroupId) {
                        return@collect
                    }
                    allGroupMatches = matches
                    _uiState.update { currentState ->
                        if (currentState.activeGroupId != activeGroupId) {
                            return@update currentState
                        }
                        applyMatchesToState(state = currentState, matches = matches)
                    }
                } catch (_: ApiError) {
                    // Keep the last loaded matches list if background refresh fails.
                }
            }
        }
    }

    private fun observeGroupUpdates() {
        viewModelScope.launch {
            groupRepository.groupUpdates.collect { updatedGroup ->
                _uiState.update { state ->
                    val updatedOptions = state.groups.map { option ->
                        if (option.id == updatedGroup.id) {
                            option.copy(
                                name = updatedGroup.name,
                                myRole = updatedGroup.myRole,
                                allowMemberScheduling = updatedGroup.allowMemberScheduling,
                            )
                        } else {
                            option
                        }
                    }
                    val activeOption = updatedOptions.firstOrNull { it.id == state.activeGroupId }
                    state.copy(
                        groups = updatedOptions,
                        activeGroupName = activeOption?.name ?: state.activeGroupName,
                        activeGroupRole = activeOption?.myRole ?: state.activeGroupRole,
                        canScheduleMatches = activeOption?.let(::canGroupSchedule) ?: state.canScheduleMatches,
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
                        userFullName = updatedUser.name,
                        userPictureUrl = updatedUser.picture,
                    )
                }
            }
        }
    }

    private fun applyMatchesToState(
        state: MatchesUiState,
        matches: List<MatchResponseDto>,
    ): MatchesUiState {
        var scheduledCount = 0
        var completedCount = 0
        var cancelledCount = 0

        for (match in matches) {
            when (match.status) {
                MatchStatus.SCHEDULED -> scheduledCount += 1
                MatchStatus.COMPLETED -> completedCount += 1
                MatchStatus.CANCELLED -> cancelledCount += 1
            }
        }

        return state.copy(
            totalCount = matches.size,
            scheduledCount = scheduledCount,
            completedCount = completedCount,
            cancelledCount = cancelledCount,
            filteredMatches = buildFilteredAndSortedMatches(
                matches = matches,
                filter = state.selectedFilter,
                sortDirection = state.sortDirection,
            ),
        )
    }

    private fun buildFilteredAndSortedMatches(
        matches: List<MatchResponseDto>,
        filter: MatchListFilter,
        sortDirection: MatchSortDirection,
    ): List<MatchCardUiModel> {
        val parsedMatches = matches
            .filter { match -> filter.matchesStatus(match.status) }
            .map { dto ->
                ParsedMatch(
                    dto = dto,
                    scheduledAt = HomeDateTimeFormatter.parseScheduledLocalDateTime(dto.scheduledAt),
                )
            }

        val comparator = when (sortDirection) {
            MatchSortDirection.DESC -> compareByDescending<ParsedMatch> { it.scheduledAt }.thenBy { it.dto.id }
            MatchSortDirection.ASC -> compareBy<ParsedMatch> { it.scheduledAt }.thenBy { it.dto.id }
        }

        return parsedMatches
            .sortedWith(comparator)
            .map { parsed ->
                MatchCardUiModel(
                    id = parsed.dto.id,
                    scheduleLabel = HomeDateTimeFormatter.formatMatchSchedule(parsed.scheduledAt),
                    location = parsed.dto.location,
                    status = parsed.dto.status,
                    confirmedCount = parsed.dto.confirmedCount.toInt(),
                    slots = parsed.dto.slots,
                )
            }
    }

    private fun MatchListFilter.matchesStatus(status: MatchStatus): Boolean = when (this) {
        MatchListFilter.ALL -> true
        MatchListFilter.SCHEDULED -> status == MatchStatus.SCHEDULED
        MatchListFilter.COMPLETED -> status == MatchStatus.COMPLETED
        MatchListFilter.CANCELLED -> status == MatchStatus.CANCELLED
    }

    private fun canGroupSchedule(group: GroupOptionUiModel): Boolean =
        group.myRole == GroupRole.ADMIN || group.allowMemberScheduling

    private fun ApiError.toUiText(): UiText =
        detailMessage?.let(UiText::DynamicString) ?: UiText.StringResource(messageResId)

    private data class ParsedMatch(
        val dto: MatchResponseDto,
        val scheduledAt: LocalDateTime,
    )

    companion object {
        private const val GROUP_NAME_MAX_LENGTH = 150
        private const val FIELD_NAME = "name"
    }
}
