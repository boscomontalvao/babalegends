package com.babalegends.core.ui

import com.babalegends.R
import com.babalegends.core.network.ApiError
import com.babalegends.data.dto.GroupRole
import com.babalegends.data.repository.AuthRepository
import com.babalegends.data.repository.GroupRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Shared UI state for screens displaying the authenticated user, active group selector,
 * group creation sheet, and logout action.
 */
data class GroupContextUiState(
    val userId: String = "",
    val userFullName: String = "",
    val userPictureUrl: String? = null,
    val groups: List<GroupOptionUiModel> = emptyList(),
    val activeGroupId: String? = null,
    val activeGroupName: String? = null,
    val activeGroupRole: GroupRole? = null,
    val isSwitchingGroup: Boolean = false,
    val isGroupSelectorSheetVisible: Boolean = false,
    val isCreateGroupSheetVisible: Boolean = false,
    val createGroupName: String = "",
    val createGroupAllowMemberScheduling: Boolean = false,
    val createGroupNameError: UiText? = null,
    val createGroupGeneralError: UiText? = null,
    val isCreatingGroup: Boolean = false,
    val isLoggingOut: Boolean = false,
)

/**
 * Coordinates shared group selection, group creation, active group synchronization, and logout
 * for ViewModels using [GroupContextUiState].
 */
class GroupContextController(
    private val scope: CoroutineScope,
    private val authRepository: AuthRepository,
    private val groupRepository: GroupRepository,
    private val readState: () -> GroupContextUiState,
    private val updateState: ((GroupContextUiState) -> GroupContextUiState) -> Unit,
    private val onReloadRequested: () -> Unit,
    private val onActiveGroupSelected: (GroupOptionUiModel) -> Unit,
    private val onGroupCreated: (GroupOptionUiModel) -> Unit,
) {
    suspend fun loadUserAndGroups(): GroupOptionUiModel? {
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
            updateState {
                it.copy(
                    userId = user.id,
                    userFullName = user.name,
                    userPictureUrl = user.picture,
                    groups = emptyList(),
                    activeGroupId = null,
                    activeGroupName = null,
                    activeGroupRole = null,
                    isSwitchingGroup = false,
                )
            }
            return null
        }

        val currentGroupId = groupRepository.activeGroupId.value ?: readState().activeGroupId
        val activeGroup = groupOptions.firstOrNull { it.id == currentGroupId } ?: groupOptions.first()
        groupRepository.selectActiveGroup(activeGroup.id)

        updateState {
            it.copy(
                userId = user.id,
                userFullName = user.name,
                userPictureUrl = user.picture,
                groups = groupOptions,
                activeGroupId = activeGroup.id,
                activeGroupName = activeGroup.name,
                activeGroupRole = activeGroup.myRole,
            )
        }
        return activeGroup
    }

    fun startObservingActiveGroupChanges(isLoading: () -> Boolean) {
        scope.launch {
            groupRepository.activeGroupId.collect { newGroupId ->
                val state = readState()
                if (isLoading() || state.isCreatingGroup || newGroupId == null || newGroupId == state.activeGroupId) {
                    return@collect
                }
                if (state.groups.any { it.id == newGroupId }) {
                    selectActiveGroup(groupId = newGroupId)
                } else {
                    onReloadRequested()
                }
            }
        }
        scope.launch {
            groupRepository.groupUpdates.collect { updatedGroup ->
                updateState { state ->
                    state.copy(
                        groups = state.groups.map { option ->
                            if (option.id == updatedGroup.id) {
                                option.copy(
                                    name = updatedGroup.name,
                                    allowMemberScheduling = updatedGroup.allowMemberScheduling,
                                    myRole = updatedGroup.myRole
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
                        }
                    )
                }
            }
        }
        scope.launch {
            authRepository.loggedUserUpdates.collect { updatedUser ->
                updateState {
                    it.copy(
                        userId = updatedUser.id,
                        userFullName = updatedUser.name,
                        userPictureUrl = updatedUser.picture,
                    )
                }
            }
        }
        scope.launch {
            groupRepository.groupMembershipUpdates.collect {
                if (!isLoading() && !readState().isCreatingGroup) {
                    onReloadRequested()
                }
            }
        }
    }

    fun updateGroupRole(groupId: String, newRole: GroupRole) {
        updateState { state ->
            state.copy(
                groups = state.groups.map { option ->
                    if (option.id == groupId) option.copy(myRole = newRole) else option
                },
                activeGroupRole = if (state.activeGroupId == groupId) newRole else state.activeGroupRole,
            )
        }
    }

    fun openGroupSelectorSheet() {
        if (readState().groups.isEmpty()) return
        updateState { it.copy(isGroupSelectorSheetVisible = true) }
    }

    fun dismissGroupSelectorSheet() {
        updateState { it.copy(isGroupSelectorSheetVisible = false) }
    }

    fun selectActiveGroup(
        groupId: String,
        forceReload: Boolean = false,
    ) {
        val state = readState()
        val selectedGroup = state.groups.firstOrNull { it.id == groupId } ?: return
        updateState { it.copy(isGroupSelectorSheetVisible = false) }

        if (groupId == state.activeGroupId && !forceReload && !state.isSwitchingGroup) {
            return
        }

        groupRepository.selectActiveGroup(selectedGroup.id)
        updateState {
            it.copy(
                activeGroupId = selectedGroup.id,
                activeGroupName = selectedGroup.name,
                activeGroupRole = selectedGroup.myRole,
                isSwitchingGroup = true,
            )
        }
        onActiveGroupSelected(selectedGroup)
    }

    fun openCreateGroupSheet() {
        updateState {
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
        if (readState().isCreatingGroup) return
        updateState {
            it.copy(
                isCreateGroupSheetVisible = false,
                createGroupNameError = null,
                createGroupGeneralError = null,
            )
        }
    }

    fun updateCreateGroupName(name: String) {
        updateState {
            it.copy(
                createGroupName = name,
                createGroupNameError = null,
                createGroupGeneralError = null,
            )
        }
    }

    fun updateCreateGroupAllowMemberScheduling(allowed: Boolean) {
        if (readState().isCreatingGroup) return
        updateState { it.copy(createGroupAllowMemberScheduling = allowed) }
    }

    fun submitCreateGroup() {
        val state = readState()
        if (state.isCreatingGroup) return

        val trimmedName = state.createGroupName.trim()
        val nameValidationError = when {
            trimmedName.isEmpty() -> UiText.StringResource(R.string.validation_group_name_required)
            trimmedName.length > GROUP_NAME_MAX_LENGTH -> UiText.StringResource(R.string.validation_name_max_length)
            else -> null
        }
        if (nameValidationError != null) {
            updateState { it.copy(createGroupNameError = nameValidationError) }
            return
        }

        updateState {
            it.copy(
                isCreatingGroup = true,
                createGroupNameError = null,
                createGroupGeneralError = null,
            )
        }

        scope.launch {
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
                updateState {
                    it.copy(
                        groups = it.groups + newOption,
                        activeGroupId = createdGroup.id,
                        activeGroupName = createdGroup.name,
                        activeGroupRole = createdGroup.myRole,
                        isSwitchingGroup = false,
                        isCreatingGroup = false,
                        isCreateGroupSheetVisible = false,
                        createGroupName = "",
                        createGroupAllowMemberScheduling = false,
                        createGroupNameError = null,
                        createGroupGeneralError = null,
                    )
                }
                onGroupCreated(newOption)
            } catch (error: ApiError) {
                val serverNameError = (error as? ApiError.Validation)?.fieldErrors?.get(FIELD_NAME)
                updateState {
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
        if (readState().isLoggingOut) return
        updateState { it.copy(isLoggingOut = true) }
        scope.launch {
            groupRepository.clearActiveGroup()
            authRepository.logoutUser()
        }
    }

    private fun ApiError.toUiText(): UiText =
        detailMessage?.let(UiText::DynamicString) ?: UiText.StringResource(messageResId)

    companion object {
        private const val GROUP_NAME_MAX_LENGTH = 150
        private const val FIELD_NAME = "name"
    }
}
