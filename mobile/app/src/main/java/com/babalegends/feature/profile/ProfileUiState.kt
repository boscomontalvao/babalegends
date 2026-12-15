package com.babalegends.feature.profile

import com.babalegends.core.ui.UiText
import com.babalegends.data.dto.CardResponseDto
import com.babalegends.data.dto.UserResponseDto

enum class ProfileSheet {
    PROFILE_PICTURE,
    CARD_PICTURE,
    CHANGE_NAME,
    CHANGE_EMAIL,
    CHANGE_PASSWORD,
    DELETE_ACCOUNT,
}

enum class PhotoRemovalTarget {
    PROFILE_PICTURE,
    CARD_PICTURE,
}

data class ProfileUiState(
    val isLoading: Boolean = true,
    val errorMessage: UiText? = null,
    val user: UserResponseDto? = null,
    val card: CardResponseDto? = null,
    val activeSheet: ProfileSheet? = null,
    val pendingPhotoRemoval: PhotoRemovalTarget? = null,
    val isUpdatingProfilePicture: Boolean = false,
    val profilePictureError: UiText? = null,
    val isUpdatingCardPicture: Boolean = false,
    val cardPictureError: UiText? = null,
    val nameInput: String = "",
    val nameError: UiText? = null,
    val isSavingName: Boolean = false,
    val newEmailInput: String = "",
    val emailCurrentPasswordInput: String = "",
    val isEmailPasswordVisible: Boolean = false,
    val newEmailError: UiText? = null,
    val emailPasswordError: UiText? = null,
    val emailGeneralError: UiText? = null,
    val isSavingEmail: Boolean = false,
    val currentPasswordInput: String = "",
    val newPasswordInput: String = "",
    val confirmPasswordInput: String = "",
    val isCurrentPasswordVisible: Boolean = false,
    val isNewPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val currentPasswordError: UiText? = null,
    val newPasswordError: UiText? = null,
    val passwordGeneralError: UiText? = null,
    val isSavingPassword: Boolean = false,
    val deletePasswordInput: String = "",
    val isDeletePasswordVisible: Boolean = false,
    val deletePasswordError: UiText? = null,
    val deleteGeneralError: UiText? = null,
    val isDeletingAccount: Boolean = false,
    val isLoggingOut: Boolean = false,
    val snackbarMessage: UiText? = null,
) {
    val hasProfilePicture: Boolean
        get() = !user?.picture.isNullOrBlank()

    val hasCustomCardPicture: Boolean
        get() {
            val cardPicture = card?.pictureUrl?.takeIf { it.isNotBlank() }
            val profilePicture = user?.picture?.takeIf { it.isNotBlank() }
            return cardPicture != null && cardPicture != profilePicture
        }

    val canSaveName: Boolean
        get() {
            val currentUser = user ?: return false
            val trimmed = nameInput.trim()
            return trimmed.isNotEmpty() &&
                trimmed.length <= NAME_MAX_LENGTH &&
                trimmed != currentUser.name &&
                !isSavingName
        }

    val canSaveEmail: Boolean
        get() {
            val trimmedEmail = newEmailInput.trim()
            return trimmedEmail.isNotEmpty() &&
                trimmedEmail.length <= EMAIL_MAX_LENGTH &&
                EMAIL_REGEX.matches(trimmedEmail) &&
                emailCurrentPasswordInput.trim().isNotEmpty() &&
                newEmailError == null &&
                emailPasswordError == null &&
                !isSavingEmail
        }

    val confirmPasswordMismatch: Boolean
        get() = confirmPasswordInput.isNotEmpty() && confirmPasswordInput != newPasswordInput

    val canSavePassword: Boolean
        get() = currentPasswordInput.trim().isNotEmpty() &&
            newPasswordInput.trim().isNotEmpty() &&
            newPasswordInput.length in PASSWORD_MIN_LENGTH..PASSWORD_MAX_LENGTH &&
            confirmPasswordInput == newPasswordInput &&
            currentPasswordError == null &&
            newPasswordError == null &&
            !isSavingPassword

    val canDeleteAccount: Boolean
        get() = deletePasswordInput.trim().isNotEmpty() &&
            deletePasswordError == null &&
            !isDeletingAccount

    val isSheetBusy: Boolean
        get() = isUpdatingProfilePicture ||
            isUpdatingCardPicture ||
            isSavingName ||
            isSavingEmail ||
            isSavingPassword ||
            isDeletingAccount

    companion object {
        const val NAME_MAX_LENGTH = 150
        const val EMAIL_MAX_LENGTH = 150
        const val PASSWORD_MIN_LENGTH = 8
        const val PASSWORD_MAX_LENGTH = 72
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@([A-Za-z0-9-]+\\.)+[A-Za-z]{2,}$")
    }
}
