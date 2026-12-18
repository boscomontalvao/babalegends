package com.babalegends.feature.group

import com.babalegends.core.ui.UiText
import com.babalegends.data.dto.GroupResponseDto

data class GroupSettingsUiState(
    val isLoading: Boolean = true,
    val isForbidden: Boolean = false,
    val isNotFound: Boolean = false,
    val errorMessage: UiText? = null,
    val group: GroupResponseDto? = null,
    val isUpdatingScheduling: Boolean = false,
    val isEditNameSheetVisible: Boolean = false,
    val nameInput: String = "",
    val nameError: UiText? = null,
    val isSavingName: Boolean = false,
    val snackBarMessage: UiText? = null
) {
    val canSaveName: Boolean
        get() {
            val currentGroup = group ?: return false
            val trimmed = nameInput.trim()
            return trimmed.isNotEmpty() &&
                    trimmed.length <= GROUP_NAME_MAX_LENGTH &&
                    trimmed != currentGroup.name &&
                    !isSavingName
        }

    companion object {
        const val GROUP_NAME_MAX_LENGTH = 150
    }
}