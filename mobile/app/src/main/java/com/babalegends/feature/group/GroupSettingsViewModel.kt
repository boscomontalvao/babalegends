package com.babalegends.feature.group

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babalegends.R
import com.babalegends.core.network.ApiError
import com.babalegends.core.ui.UiText
import com.babalegends.data.dto.GroupRole
import com.babalegends.data.repository.GroupRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = GroupSettingsViewModel.Factory::class)
class GroupSettingsViewModel @AssistedInject constructor(
    @Assisted private val groupId: String,
    private val groupRepository: GroupRepository,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(groupId: String): GroupSettingsViewModel
    }

    private val _uiState = MutableStateFlow(GroupSettingsUiState())
    val uiState: StateFlow<GroupSettingsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadGroup()
    }

    fun loadGroup() {
        loadJob?.cancel()
        _uiState.update {
            it.copy(
                isLoading = true,
                isForbidden = false,
                isNotFound = false,
                errorMessage = null,
            )
        }

        loadJob = viewModelScope.launch {
            try {
                val group = groupRepository.getGroup(groupId = groupId)
                if (group.myRole != GroupRole.ADMIN) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isForbidden = true,
                            isNotFound = false,
                            errorMessage = null,
                            group = null,
                        )
                    }
                    return@launch
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isForbidden = false,
                        isNotFound = false,
                        errorMessage = null,
                        group = group,
                    )
                }
            } catch (error: ApiError) {
                when (error) {
                    is ApiError.Forbidden -> _uiState.update {
                        it.copy(
                            isLoading = false,
                            isForbidden = true,
                            isNotFound = false,
                            errorMessage = null,
                            group = null,
                        )
                    }
                    is ApiError.NotFound -> _uiState.update {
                        it.copy(
                            isLoading = false,
                            isForbidden = false,
                            isNotFound = true,
                            errorMessage = null,
                            group = null,
                        )
                    }
                    else -> _uiState.update {
                        it.copy(
                            isLoading = false,
                            isForbidden = false,
                            isNotFound = false,
                            errorMessage = error.toUiText(),
                        )
                    }
                }
            }
        }
    }

    fun openEditNameSheet() {
        val state = _uiState.value
        val currentGroup = state.group ?: return
        if (state.isSavingName) return

        _uiState.update {
            it.copy(
                isEditNameSheetVisible = true,
                nameInput = currentGroup.name,
                nameError = null,
            )
        }
    }

    fun dismissEditNameSheet() {
        if (_uiState.value.isSavingName) return
        _uiState.update {
            it.copy(
                isEditNameSheetVisible = false,
                nameError = null,
            )
        }
    }

    fun updateNameInput(name: String) {
        val trimmed = name.trim()
        val lengthError = if (trimmed.length > GroupSettingsUiState.GROUP_NAME_MAX_LENGTH) {
            UiText.StringResource(R.string.validation_name_max_length)
        } else {
            null
        }
        _uiState.update {
            it.copy(
                nameInput = name,
                nameError = lengthError,
            )
        }
    }

    fun submitGroupName() {
        val state = _uiState.value
        if (!state.canSaveName) return
        val trimmedName = state.nameInput.trim()

        _uiState.update {
            it.copy(
                isSavingName = true,
                nameError = null,
            )
        }

        viewModelScope.launch {
            try {
                val updatedGroup = groupRepository.updateGroup(
                    groupId = groupId,
                    name = trimmedName,
                )
                _uiState.update {
                    it.copy(
                        group = updatedGroup,
                        isSavingName = false,
                        nameError = null,
                        isEditNameSheetVisible = false,
                        snackBarMessage = UiText.StringResource(R.string.group_settings_toast_name_updated),
                    )
                }
            } catch (error: ApiError) {
                when (error) {
                    is ApiError.Forbidden -> _uiState.update {
                        it.copy(
                            isSavingName = false,
                            isEditNameSheetVisible = false,
                            isForbidden = true,
                            group = null,
                        )
                    }
                    is ApiError.NotFound -> _uiState.update {
                        it.copy(
                            isSavingName = false,
                            isEditNameSheetVisible = false,
                            isNotFound = true,
                            group = null,
                        )
                    }
                    is ApiError.Validation -> {
                        val fieldError = error.fieldErrors[FIELD_NAME]
                            ?.let(UiText::DynamicString)
                            ?: error.toUiText()
                        _uiState.update {
                            it.copy(
                                isSavingName = false,
                                nameError = fieldError,
                            )
                        }
                    }
                    else -> _uiState.update {
                        it.copy(
                            isSavingName = false,
                            nameError = error.toUiText(),
                        )
                    }
                }
            }
        }
    }

    fun toggleAllowMemberScheduling(allowed: Boolean) {
        val state = _uiState.value
        val currentGroup = state.group ?: return
        if (state.isUpdatingScheduling || currentGroup.allowMemberScheduling == allowed) return

        _uiState.update {
            it.copy(
                isUpdatingScheduling = true,
                group = currentGroup.copy(allowMemberScheduling = allowed),
            )
        }

        viewModelScope.launch {
            try {
                val updatedGroup = groupRepository.updateGroup(
                    groupId = groupId,
                    allowMemberScheduling = allowed,
                )
                _uiState.update {
                    it.copy(
                        group = updatedGroup,
                        isUpdatingScheduling = false,
                        snackBarMessage = UiText.StringResource(
                            R.string.group_settings_toast_permissions_updated,
                        ),
                    )
                }
            } catch (error: ApiError) {
                when (error) {
                    is ApiError.Forbidden -> _uiState.update {
                        it.copy(
                            isUpdatingScheduling = false,
                            isForbidden = true,
                            group = null,
                        )
                    }
                    is ApiError.NotFound -> _uiState.update {
                        it.copy(
                            isUpdatingScheduling = false,
                            isNotFound = true,
                            group = null,
                        )
                    }
                    else -> _uiState.update {
                        it.copy(
                            group = currentGroup,
                            isUpdatingScheduling = false,
                            snackBarMessage = error.toUiText(),
                        )
                    }
                }
            }
        }
    }

    fun consumeSnackBarMessage() {
        _uiState.update { it.copy(snackBarMessage = null) }
    }

    private fun ApiError.toUiText(): UiText =
        detailMessage?.let(UiText::DynamicString) ?: UiText.StringResource(messageResId)

    companion object {
        private const val FIELD_NAME = "name"
    }
}
