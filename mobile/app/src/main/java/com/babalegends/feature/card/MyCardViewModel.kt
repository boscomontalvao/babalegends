package com.babalegends.feature.card

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babalegends.core.network.ApiError
import com.babalegends.core.ui.GroupContextController
import com.babalegends.core.ui.GroupOptionUiModel
import com.babalegends.core.ui.UiText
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
import javax.inject.Inject

@HiltViewModel
class MyCardViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val groupRepository: GroupRepository,
    private val cardRepository: CardRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyCardUiState())
    val uiState: StateFlow<MyCardUiState> = _uiState.asStateFlow()

    private var cardLoadJob: Job? = null

    private val groupContextController = GroupContextController(
        scope = viewModelScope,
        authRepository = authRepository,
        groupRepository = groupRepository,
        readState = { _uiState.value.groupContext },
        updateState = { transform ->
            _uiState.update { it.copy(groupContext = transform(it.groupContext)) }
        },
        onReloadRequested = ::loadMyCardData,
        onActiveGroupSelected = ::loadCardForGroup,
        onGroupCreated = ::loadCardForGroup,
    )

    init {
        loadMyCardData()
        groupContextController.startObservingActiveGroupChanges(
            isLoading = { _uiState.value.isLoading },
        )
        observeCardUpdates()
    }

    fun loadMyCardData() {
        cardLoadJob?.cancel()
        _uiState.update {
            it.copy(
                isLoading = true,
                isNotFound = false,
                errorMessage = null,
                groupContext = it.groupContext.copy(isSwitchingGroup = false),
            )
        }

        cardLoadJob = viewModelScope.launch {
            try {
                val activeGroup = groupContextController.loadUserAndGroups()
                if (activeGroup == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isNotFound = false,
                            errorMessage = null,
                            card = null,
                        )
                    }
                    return@launch
                }

                val card = cardRepository.getMyGroupCard(groupId = activeGroup.id)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isNotFound = false,
                        errorMessage = null,
                        card = card,
                    )
                }
            } catch (error: ApiError) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isNotFound = error is ApiError.NotFound,
                        card = if (error is ApiError.NotFound) null else it.card,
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

    private fun loadCardForGroup(group: GroupOptionUiModel) {
        cardLoadJob?.cancel()
        _uiState.update {
            it.copy(
                isNotFound = false,
                errorMessage = null,
                groupContext = it.groupContext.copy(isSwitchingGroup = true),
            )
        }

        cardLoadJob = viewModelScope.launch {
            try {
                val card = cardRepository.getMyGroupCard(groupId = group.id)
                _uiState.update {
                    it.copy(
                        isNotFound = false,
                        errorMessage = null,
                        card = card,
                        groupContext = it.groupContext.copy(isSwitchingGroup = false),
                    )
                }
            } catch (error: ApiError) {
                _uiState.update {
                    it.copy(
                        isNotFound = error is ApiError.NotFound,
                        card = if (error is ApiError.NotFound) null else it.card,
                        errorMessage = if (error is ApiError.NotFound) null else error.toUiText(),
                        groupContext = it.groupContext.copy(isSwitchingGroup = false),
                    )
                }
            }
        }
    }

    private fun observeCardUpdates() {
        viewModelScope.launch {
            cardRepository.cardUpdates.collect {
                val state = _uiState.value
                val activeGroupId = state.groupContext.activeGroupId ?: return@collect
                if (state.isLoading || state.groupContext.isSwitchingGroup) {
                    return@collect
                }
                try {
                    val refreshedCard = cardRepository.getMyGroupCard(groupId = activeGroupId)
                    if (_uiState.value.groupContext.activeGroupId != activeGroupId) {
                        return@collect
                    }
                    _uiState.update { it.copy(card = refreshedCard) }
                } catch (_: ApiError) {
                    // Keep the last loaded card if background refresh fails.
                }
            }
        }
    }

    private fun ApiError.toUiText(): UiText =
        detailMessage?.let(UiText::DynamicString) ?: UiText.StringResource(messageResId)
}
