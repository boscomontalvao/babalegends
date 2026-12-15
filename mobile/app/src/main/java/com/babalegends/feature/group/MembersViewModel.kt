package com.babalegends.feature.group

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babalegends.R
import com.babalegends.core.network.ApiError
import com.babalegends.core.ui.GroupContextController
import com.babalegends.core.ui.GroupOptionUiModel
import com.babalegends.core.ui.UiText
import com.babalegends.data.dto.GroupRole
import com.babalegends.data.dto.MemberResponseDto
import com.babalegends.data.dto.VoteCategory
import com.babalegends.data.repository.AuthRepository
import com.babalegends.data.repository.CardRepository
import com.babalegends.data.repository.GroupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.Collator
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class MembersViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val groupRepository: GroupRepository,
    private val cardRepository: CardRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MembersUiState())
    val uiState: StateFlow<MembersUiState> = _uiState.asStateFlow()

    private val ptBrCollator: Collator = Collator.getInstance(Locale.forLanguageTag(LOCALE_PT_BR))
    private var membersLoadJob: Job? = null
    private var memberCardLoadJob: Job? = null
    private var rawMembers: List<MemberResponseDto> = emptyList()

    private val groupContextController = GroupContextController(
        scope = viewModelScope,
        authRepository = authRepository,
        groupRepository = groupRepository,
        readState = { _uiState.value.groupContext },
        updateState = { transform ->
            _uiState.update { it.copy(groupContext = transform(it.groupContext)) }
        },
        onReloadRequested = ::loadMembersData,
        onActiveGroupSelected = ::loadMembersForGroup,
        onGroupCreated = ::loadMembersForGroup,
    )

    init {
        loadMembersData()
        groupContextController.startObservingActiveGroupChanges(
            isLoading = { _uiState.value.isLoading },
        )
        observeLoggedUserProfileUpdates()
    }

    fun loadMembersData() {
        membersLoadJob?.cancel()
        memberCardLoadJob?.cancel()
        _uiState.update {
            it.copy(
                isLoading = true,
                isNotFound = false,
                errorMessage = null,
                addMemberSheet = null,
                selectedMemberSheet = null,
                confirmationDialog = null,
                isSubmittingAction = false,
                actionErrorMessage = null,
                groupContext = it.groupContext.copy(isSwitchingGroup = false),
            )
        }

        membersLoadJob = viewModelScope.launch {
            try {
                val activeGroup = groupContextController.loadUserAndGroups()
                if (activeGroup == null) {
                    rawMembers = emptyList()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isNotFound = false,
                            errorMessage = null,
                            members = emptyList(),
                        )
                    }
                    return@launch
                }

                val fetchedMembers = groupRepository.listGroupMembers(groupId = activeGroup.id)
                rawMembers = fetchedMembers
                val currentUserId = _uiState.value.groupContext.userId
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isNotFound = false,
                        errorMessage = null,
                        members = mapAndSortMembers(fetchedMembers, currentUserId),
                    )
                }
            } catch (error: ApiError) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isNotFound = error is ApiError.NotFound,
                        members = if (error is ApiError.NotFound) emptyList() else it.members,
                        errorMessage = if (error is ApiError.NotFound) null else error.toUiText(),
                    )
                }
            }
        }
    }

    fun openGroupSelectorSheet() = groupContextController.openGroupSelectorSheet()

    fun dismissGroupSelectorSheet() = groupContextController.dismissGroupSelectorSheet()

    fun selectActiveGroup(groupId: String) {
        val state = _uiState.value
        groupContextController.selectActiveGroup(
            groupId = groupId,
            forceReload = state.errorMessage != null || state.isNotFound,
        )
    }

    fun openCreateGroupSheet() = groupContextController.openCreateGroupSheet()

    fun dismissCreateGroupSheet() = groupContextController.dismissCreateGroupSheet()

    fun updateCreateGroupName(name: String) = groupContextController.updateCreateGroupName(name)

    fun updateCreateGroupAllowMemberScheduling(allowed: Boolean) =
        groupContextController.updateCreateGroupAllowMemberScheduling(allowed)

    fun submitCreateGroup() = groupContextController.submitCreateGroup()

    fun logoutUser() = groupContextController.logoutUser()

    fun openAddMemberSheet() {
        val state = _uiState.value
        if (!state.isActiveUserAdmin || state.isSubmittingAction) return
        _uiState.update {
            it.copy(addMemberSheet = AddMemberSheetUiState())
        }
    }

    fun dismissAddMemberSheet() {
        if (_uiState.value.addMemberSheet?.isSubmitting == true) return
        _uiState.update {
            it.copy(addMemberSheet = null)
        }
    }

    fun updateAddMemberEmail(email: String) {
        _uiState.update { state ->
            val currentSheet = state.addMemberSheet ?: return@update state
            val lengthError = if (email.trim().length > AddMemberSheetUiState.EMAIL_MAX_LENGTH) {
                UiText.StringResource(R.string.validation_email_max_length)
            } else {
                null
            }
            state.copy(
                addMemberSheet = currentSheet.copy(
                    emailInput = email,
                    emailError = lengthError,
                    generalError = null,
                ),
            )
        }
    }

    fun submitAddMember() {
        val state = _uiState.value
        val activeGroupId = state.groupContext.activeGroupId ?: return
        val currentSheet = state.addMemberSheet ?: return
        if (currentSheet.isSubmitting) return

        val trimmedEmail = currentSheet.emailInput.trim()
        val validationError = when {
            trimmedEmail.isEmpty() -> UiText.StringResource(R.string.validation_email_required)
            trimmedEmail.length > AddMemberSheetUiState.EMAIL_MAX_LENGTH -> {
                UiText.StringResource(R.string.validation_email_max_length)
            }
            !AddMemberSheetUiState.isValidEmail(trimmedEmail) -> {
                UiText.StringResource(R.string.validation_email_invalid)
            }
            else -> null
        }
        if (validationError != null) {
            _uiState.update {
                it.copy(
                    addMemberSheet = currentSheet.copy(
                        emailError = validationError,
                        generalError = null,
                    ),
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                addMemberSheet = currentSheet.copy(
                    isSubmitting = true,
                    emailError = null,
                    generalError = null,
                ),
            )
        }

        viewModelScope.launch {
            try {
                val addedMember = groupRepository.addGroupMember(
                    groupId = activeGroupId,
                    email = trimmedEmail,
                )
                if (_uiState.value.groupContext.activeGroupId != activeGroupId) return@launch
                rawMembers = rawMembers.filterNot { it.userId == addedMember.userId } + addedMember
                val currentUserId = _uiState.value.groupContext.userId
                _uiState.update {
                    it.copy(
                        members = mapAndSortMembers(rawMembers, currentUserId),
                        addMemberSheet = null,
                    )
                }
            } catch (error: ApiError) {
                _uiState.update { latest ->
                    val latestSheet = latest.addMemberSheet ?: return@update latest
                    when {
                        error is ApiError.NotFound -> latest.copy(
                            addMemberSheet = latestSheet.copy(
                                isSubmitting = false,
                                emailError = UiText.StringResource(R.string.members_sheet_add_error_user_not_found),
                            ),
                        )
                        error is ApiError.Conflict -> latest.copy(
                            addMemberSheet = latestSheet.copy(
                                isSubmitting = false,
                                emailError = error.toUiText(),
                            ),
                        )
                        error is ApiError.Validation && error.fieldErrors.containsKey(FIELD_EMAIL) -> latest.copy(
                            addMemberSheet = latestSheet.copy(
                                isSubmitting = false,
                                emailError = UiText.StringResource(R.string.validation_email_invalid),
                            ),
                        )
                        else -> latest.copy(
                            addMemberSheet = latestSheet.copy(
                                isSubmitting = false,
                                generalError = error.toUiText(),
                            ),
                        )
                    }
                }
                if (error is ApiError.Forbidden) {
                    refreshMembersSilently(activeGroupId)
                }
            }
        }
    }

    fun openMemberCardSheet(member: MemberRowUiModel) {
        val activeGroupId = _uiState.value.groupContext.activeGroupId ?: return
        _uiState.update {
            it.copy(
                selectedMemberSheet = MemberSheetUiState(
                    member = member,
                    isLoadingCard = true,
                    card = null,
                    cardErrorMessage = null,
                ),
                confirmationDialog = null,
                actionErrorMessage = null,
            )
        }
        loadSelectedMemberCard(groupId = activeGroupId, userId = member.userId)
    }

    fun retryLoadMemberCard() {
        val state = _uiState.value
        val activeGroupId = state.groupContext.activeGroupId ?: return
        val selectedMember = state.selectedMemberSheet?.member ?: return
        _uiState.update {
            it.copy(
                selectedMemberSheet = it.selectedMemberSheet?.copy(
                    isLoadingCard = true,
                    cardErrorMessage = null,
                ),
            )
        }
        loadSelectedMemberCard(groupId = activeGroupId, userId = selectedMember.userId)
    }

    fun dismissMemberCardSheet() {
        val state = _uiState.value
        if (state.isSubmittingAction || state.selectedMemberSheet?.editState?.isSaving == true) {
            return
        }
        memberCardLoadJob?.cancel()
        _uiState.update {
            it.copy(
                selectedMemberSheet = null,
                confirmationDialog = null,
                actionErrorMessage = null,
            )
        }
    }

    fun enterEditCardMode() {
        val state = _uiState.value
        val currentSheet = state.selectedMemberSheet ?: return
        if (!state.isActiveUserAdmin || state.isSubmittingAction || currentSheet.isLoadingCard) return
        val card = currentSheet.card ?: return
        _uiState.update {
            it.copy(
                selectedMemberSheet = currentSheet.copy(
                    editState = EditMemberCardUiState.fromCard(card),
                ),
            )
        }
    }

    fun cancelEditCardMode() {
        val currentSheet = _uiState.value.selectedMemberSheet ?: return
        val currentEditState = currentSheet.editState ?: return
        if (currentEditState.isSaving) return
        _uiState.update {
            it.copy(
                selectedMemberSheet = currentSheet.copy(editState = null),
            )
        }
    }

    fun selectEditCardTab(tab: CardEditTab) {
        _uiState.update { state ->
            val currentSheet = state.selectedMemberSheet ?: return@update state
            val currentEditState = currentSheet.editState ?: return@update state
            if (currentEditState.isSaving || currentEditState.selectedTab == tab) return@update state
            state.copy(
                selectedMemberSheet = currentSheet.copy(
                    editState = currentEditState.copy(
                        selectedTab = tab,
                        saveErrorMessage = null,
                    ),
                ),
            )
        }
    }

    fun updateEditAttributeFromSlider(category: VoteCategory, value: Int) {
        val clamped = value.coerceIn(EditMemberCardUiState.MIN_SCORE, EditMemberCardUiState.MAX_SCORE)
        updateEditAttributeRaw(category = category, sanitizedDigits = clamped.toString())
    }

    fun updateEditAttributeFromText(category: VoteCategory, rawValue: String) {
        val sanitized = rawValue.filter(Char::isDigit).take(EditMemberCardUiState.MAX_SCORE_DIGITS)
        updateEditAttributeRaw(category = category, sanitizedDigits = sanitized)
    }

    fun updateEditOverallFromSlider(value: Int) {
        val clamped = value.coerceIn(EditMemberCardUiState.MIN_SCORE, EditMemberCardUiState.MAX_SCORE)
        updateEditOverallRaw(sanitizedDigits = clamped.toString())
    }

    fun updateEditOverallFromText(rawValue: String) {
        val sanitized = rawValue.filter(Char::isDigit).take(EditMemberCardUiState.MAX_SCORE_DIGITS)
        updateEditOverallRaw(sanitizedDigits = sanitized)
    }

    fun saveMemberCardChanges() {
        val state = _uiState.value
        val activeGroupId = state.groupContext.activeGroupId ?: return
        val currentSheet = state.selectedMemberSheet ?: return
        val currentEditState = currentSheet.editState ?: return
        val request = currentEditState.buildRequest() ?: return

        _uiState.update {
            it.copy(
                selectedMemberSheet = currentSheet.copy(
                    editState = currentEditState.copy(
                        isSaving = true,
                        saveErrorMessage = null,
                    ),
                ),
            )
        }

        val targetUserId = currentSheet.member.userId
        viewModelScope.launch {
            try {
                val updatedCard = cardRepository.updateMemberGroupCard(
                    groupId = activeGroupId,
                    userId = targetUserId,
                    request = request,
                )
                if (_uiState.value.groupContext.activeGroupId != activeGroupId) return@launch

                val updatedCalibrated = updatedCard.calibrated ?: true
                rawMembers = rawMembers.map { existing ->
                    if (existing.userId == targetUserId) {
                        existing.copy(
                            overall = updatedCard.overall,
                            calibrated = updatedCalibrated,
                        )
                    } else {
                        existing
                    }
                }
                val currentUserId = _uiState.value.groupContext.userId
                val updatedRows = mapAndSortMembers(rawMembers, currentUserId)
                val updatedRow = updatedRows.firstOrNull { it.userId == targetUserId }

                _uiState.update { latest ->
                    val latestSheet = latest.selectedMemberSheet
                    val refreshedSheet = if (latestSheet != null && latestSheet.member.userId == targetUserId) {
                        latestSheet.copy(
                            member = updatedRow ?: latestSheet.member.copy(
                                overall = updatedCard.overall,
                                calibrated = updatedCalibrated,
                            ),
                            isLoadingCard = false,
                            card = updatedCard,
                            cardErrorMessage = null,
                            editState = null,
                        )
                    } else {
                        latestSheet
                    }
                    latest.copy(
                        members = updatedRows,
                        selectedMemberSheet = refreshedSheet,
                    )
                }
            } catch (error: ApiError) {
                _uiState.update { latest ->
                    val latestSheet = latest.selectedMemberSheet ?: return@update latest
                    val latestEditState = latestSheet.editState ?: return@update latest
                    latest.copy(
                        selectedMemberSheet = latestSheet.copy(
                            editState = latestEditState.copy(
                                isSaving = false,
                                saveErrorMessage = error.toUiText(),
                            ),
                        ),
                    )
                }
                if (error is ApiError.Forbidden || error is ApiError.NotFound) {
                    refreshMembersSilently(activeGroupId)
                }
            }
        }
    }

    private fun updateEditAttributeRaw(category: VoteCategory, sanitizedDigits: String) {
        _uiState.update { state ->
            val currentSheet = state.selectedMemberSheet ?: return@update state
            val currentEditState = currentSheet.editState ?: return@update state
            if (currentEditState.isSaving) return@update state
            state.copy(
                selectedMemberSheet = currentSheet.copy(
                    editState = currentEditState.copy(
                        attributeTextInputs = currentEditState.attributeTextInputs + (category to sanitizedDigits),
                        saveErrorMessage = null,
                    ),
                ),
            )
        }
    }

    private fun updateEditOverallRaw(sanitizedDigits: String) {
        _uiState.update { state ->
            val currentSheet = state.selectedMemberSheet ?: return@update state
            val currentEditState = currentSheet.editState ?: return@update state
            if (currentEditState.isSaving) return@update state
            state.copy(
                selectedMemberSheet = currentSheet.copy(
                    editState = currentEditState.copy(
                        overallTextInput = sanitizedDigits,
                        saveErrorMessage = null,
                    ),
                ),
            )
        }
    }

    fun openChangeRoleDialog() {
        val state = _uiState.value
        if (!state.isActiveUserAdmin || state.isSubmittingAction) return
        val member = state.selectedMemberSheet?.member ?: return
        val nextRole = if (member.role == GroupRole.ADMIN) GroupRole.MEMBER else GroupRole.ADMIN
        _uiState.update {
            it.copy(
                confirmationDialog = MemberConfirmationDialogState.ChangeRole(
                    member = member,
                    targetRole = nextRole,
                ),
                actionErrorMessage = null,
            )
        }
    }

    fun openRemoveOrLeaveDialog() {
        val state = _uiState.value
        if (state.isSubmittingAction) return
        val member = state.selectedMemberSheet?.member ?: return
        val canRemoveOrLeave = state.isActiveUserAdmin || member.isCurrentUser
        if (!canRemoveOrLeave) return

        _uiState.update {
            it.copy(
                confirmationDialog = MemberConfirmationDialogState.RemoveOrLeave(
                    member = member,
                    isLeavingSelf = member.isCurrentUser,
                ),
                actionErrorMessage = null,
            )
        }
    }

    fun dismissConfirmationDialog() {
        if (_uiState.value.isSubmittingAction) return
        _uiState.update {
            it.copy(
                confirmationDialog = null,
                actionErrorMessage = null,
            )
        }
    }

    fun confirmDialogAction() {
        val state = _uiState.value
        if (state.isSubmittingAction) return
        val activeGroupId = state.groupContext.activeGroupId ?: return
        val dialog = state.confirmationDialog ?: return

        when (dialog) {
            is MemberConfirmationDialogState.ChangeRole -> {
                submitChangeRole(
                    groupId = activeGroupId,
                    member = dialog.member,
                    targetRole = dialog.targetRole,
                )
            }
            is MemberConfirmationDialogState.RemoveOrLeave -> {
                submitRemoveOrLeave(
                    groupId = activeGroupId,
                    member = dialog.member,
                    isLeavingSelf = dialog.isLeavingSelf,
                )
            }
        }
    }

    private fun submitChangeRole(
        groupId: String,
        member: MemberRowUiModel,
        targetRole: GroupRole,
    ) {
        _uiState.update { it.copy(isSubmittingAction = true, actionErrorMessage = null) }

        viewModelScope.launch {
            try {
                val updatedMember = groupRepository.changeMemberRole(
                    groupId = groupId,
                    userId = member.userId,
                    role = targetRole,
                )
                rawMembers = rawMembers.map { existing ->
                    if (existing.userId == updatedMember.userId) updatedMember else existing
                }
                val currentUserId = _uiState.value.groupContext.userId
                if (member.isCurrentUser) {
                    groupContextController.updateGroupRole(
                        groupId = groupId,
                        newRole = updatedMember.role,
                    )
                }
                _uiState.update {
                    it.copy(
                        members = mapAndSortMembers(rawMembers, currentUserId),
                        selectedMemberSheet = null,
                        confirmationDialog = null,
                        isSubmittingAction = false,
                        actionErrorMessage = null,
                    )
                }
            } catch (error: ApiError) {
                _uiState.update {
                    it.copy(
                        isSubmittingAction = false,
                        actionErrorMessage = error.toUiText(),
                    )
                }
                if (error is ApiError.Forbidden || error is ApiError.NotFound) {
                    refreshMembersSilently(groupId)
                }
            }
        }
    }

    private fun submitRemoveOrLeave(
        groupId: String,
        member: MemberRowUiModel,
        isLeavingSelf: Boolean,
    ) {
        _uiState.update { it.copy(isSubmittingAction = true, actionErrorMessage = null) }

        viewModelScope.launch {
            try {
                groupRepository.removeGroupMember(
                    groupId = groupId,
                    userId = member.userId,
                )
                if (isLeavingSelf) {
                    _uiState.update {
                        it.copy(
                            selectedMemberSheet = null,
                            confirmationDialog = null,
                            isSubmittingAction = false,
                            actionErrorMessage = null,
                        )
                    }
                    loadMembersData()
                    groupRepository.notifyGroupMembershipUpdated()
                } else {
                    rawMembers = rawMembers.filterNot { it.userId == member.userId }
                    val currentUserId = _uiState.value.groupContext.userId
                    _uiState.update {
                        it.copy(
                            members = mapAndSortMembers(rawMembers, currentUserId),
                            selectedMemberSheet = null,
                            confirmationDialog = null,
                            isSubmittingAction = false,
                            actionErrorMessage = null,
                        )
                    }
                }
            } catch (error: ApiError) {
                _uiState.update {
                    it.copy(
                        isSubmittingAction = false,
                        actionErrorMessage = error.toUiText(),
                    )
                }
                if (error is ApiError.Forbidden || error is ApiError.NotFound) {
                    refreshMembersSilently(groupId)
                }
            }
        }
    }

    private fun loadMembersForGroup(group: GroupOptionUiModel) {
        membersLoadJob?.cancel()
        memberCardLoadJob?.cancel()
        _uiState.update {
            it.copy(
                isNotFound = false,
                errorMessage = null,
                addMemberSheet = null,
                selectedMemberSheet = null,
                confirmationDialog = null,
                isSubmittingAction = false,
                actionErrorMessage = null,
                groupContext = it.groupContext.copy(isSwitchingGroup = true),
            )
        }

        membersLoadJob = viewModelScope.launch {
            try {
                val fetchedMembers = groupRepository.listGroupMembers(groupId = group.id)
                rawMembers = fetchedMembers
                val currentUserId = _uiState.value.groupContext.userId
                _uiState.update {
                    it.copy(
                        isNotFound = false,
                        errorMessage = null,
                        members = mapAndSortMembers(fetchedMembers, currentUserId),
                        groupContext = it.groupContext.copy(isSwitchingGroup = false),
                    )
                }
            } catch (error: ApiError) {
                _uiState.update {
                    it.copy(
                        isNotFound = error is ApiError.NotFound,
                        members = if (error is ApiError.NotFound) emptyList() else it.members,
                        errorMessage = if (error is ApiError.NotFound) null else error.toUiText(),
                        groupContext = it.groupContext.copy(isSwitchingGroup = false),
                    )
                }
            }
        }
    }

    private fun loadSelectedMemberCard(groupId: String, userId: String) {
        memberCardLoadJob?.cancel()
        memberCardLoadJob = viewModelScope.launch {
            try {
                val card = cardRepository.getMemberGroupCard(groupId = groupId, userId = userId)
                _uiState.update { state ->
                    val currentSheet = state.selectedMemberSheet
                    if (currentSheet == null || currentSheet.member.userId != userId) {
                        state
                    } else {
                        state.copy(
                            selectedMemberSheet = currentSheet.copy(
                                isLoadingCard = false,
                                card = card,
                                cardErrorMessage = null,
                            ),
                        )
                    }
                }
            } catch (error: ApiError) {
                val errorText = if (error is ApiError.NotFound) {
                    UiText.StringResource(R.string.members_sheet_card_not_found)
                } else {
                    error.toUiText()
                }
                _uiState.update { state ->
                    val currentSheet = state.selectedMemberSheet
                    if (currentSheet == null || currentSheet.member.userId != userId) {
                        state
                    } else {
                        state.copy(
                            selectedMemberSheet = currentSheet.copy(
                                isLoadingCard = false,
                                card = null,
                                cardErrorMessage = errorText,
                            ),
                        )
                    }
                }
            }
        }
    }

    private fun refreshMembersSilently(groupId: String) {
        viewModelScope.launch {
            try {
                val refreshed = groupRepository.listGroupMembers(groupId = groupId)
                if (_uiState.value.groupContext.activeGroupId != groupId) return@launch
                rawMembers = refreshed
                val currentUserId = _uiState.value.groupContext.userId
                _uiState.update {
                    it.copy(members = mapAndSortMembers(refreshed, currentUserId))
                }
            } catch (_: ApiError) {
                // Keep the current list when a silent refresh after an action error fails.
            }
        }
    }

    private fun observeLoggedUserProfileUpdates() {
        viewModelScope.launch {
            authRepository.loggedUserUpdates.collect { updatedUser ->
                if (rawMembers.none { it.userId == updatedUser.id }) return@collect
                rawMembers = rawMembers.map { member ->
                    if (member.userId == updatedUser.id) {
                        member.copy(name = updatedUser.name, picture = updatedUser.picture)
                    } else {
                        member
                    }
                }
                _uiState.update { state ->
                    state.copy(
                        members = mapAndSortMembers(rawMembers, updatedUser.id),
                    )
                }
            }
        }
    }

    private fun mapAndSortMembers(
        members: List<MemberResponseDto>,
        currentUserId: String,
    ): List<MemberRowUiModel> {
        return members
            .sortedWith { first, second ->
                val roleComparison = first.role.sortOrder().compareTo(second.role.sortOrder())
                if (roleComparison != 0) return@sortedWith roleComparison

                val overallComparison = second.overall.compareTo(first.overall)
                if (overallComparison != 0) return@sortedWith overallComparison

                val nameComparison = ptBrCollator.compare(first.name, second.name)
                if (nameComparison != 0) return@sortedWith nameComparison

                first.userId.compareTo(second.userId)
            }
            .map { member ->
                MemberRowUiModel(
                    userId = member.userId,
                    name = member.name,
                    pictureUrl = member.picture,
                    role = member.role,
                    overall = member.overall,
                    calibrated = member.calibrated,
                    isCurrentUser = member.userId == currentUserId,
                )
            }
    }

    private fun GroupRole.sortOrder(): Int = when (this) {
        GroupRole.ADMIN -> 0
        GroupRole.MEMBER -> 1
    }

    private fun ApiError.toUiText(): UiText =
        detailMessage?.let(UiText::DynamicString) ?: UiText.StringResource(messageResId)

    companion object {
        private const val LOCALE_PT_BR = "pt-BR"
        private const val FIELD_EMAIL = "email"
    }
}
