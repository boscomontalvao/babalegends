package com.babalegends.feature.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babalegends.R
import com.babalegends.core.network.ApiError
import com.babalegends.core.ui.UiText
import com.babalegends.data.repository.AuthRepository
import com.babalegends.data.repository.CardRepository
import com.babalegends.data.repository.GroupRepository
import com.babalegends.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val cardRepository: CardRepository,
    private val groupRepository: GroupRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val (user, card) = coroutineScope {
                    val userDeferred = async { authRepository.getLoggedUser() }
                    val cardDeferred = async { cardRepository.getMyProfileCard() }
                    userDeferred.await() to cardDeferred.await()
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        user = user,
                        card = card,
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

    fun openProfilePictureSheet() {
        _uiState.update {
            it.copy(
                activeSheet = ProfileSheet.PROFILE_PICTURE,
                profilePictureError = null,
            )
        }
    }

    fun openCardPictureSheet() {
        _uiState.update {
            it.copy(
                activeSheet = ProfileSheet.CARD_PICTURE,
                cardPictureError = null,
            )
        }
    }

    fun openChangeNameSheet() {
        val currentName = _uiState.value.user?.name.orEmpty()
        _uiState.update {
            it.copy(
                activeSheet = ProfileSheet.CHANGE_NAME,
                nameInput = currentName,
                nameError = null,
            )
        }
    }

    fun openChangeEmailSheet() {
        _uiState.update {
            it.copy(
                activeSheet = ProfileSheet.CHANGE_EMAIL,
                newEmailInput = "",
                emailCurrentPasswordInput = "",
                isEmailPasswordVisible = false,
                newEmailError = null,
                emailPasswordError = null,
                emailGeneralError = null,
            )
        }
    }

    fun openChangePasswordSheet() {
        _uiState.update {
            it.copy(
                activeSheet = ProfileSheet.CHANGE_PASSWORD,
                currentPasswordInput = "",
                newPasswordInput = "",
                confirmPasswordInput = "",
                isCurrentPasswordVisible = false,
                isNewPasswordVisible = false,
                isConfirmPasswordVisible = false,
                currentPasswordError = null,
                newPasswordError = null,
                passwordGeneralError = null,
            )
        }
    }

    fun openDeleteAccountSheet() {
        _uiState.update {
            it.copy(
                activeSheet = ProfileSheet.DELETE_ACCOUNT,
                deletePasswordInput = "",
                isDeletePasswordVisible = false,
                deletePasswordError = null,
                deleteGeneralError = null,
            )
        }
    }

    fun dismissActiveSheet() {
        if (_uiState.value.isSheetBusy) return
        _uiState.update { it.copy(activeSheet = null, pendingPhotoRemoval = null) }
    }

    fun requestRemoveProfilePicture() {
        val state = _uiState.value
        if (state.isUpdatingProfilePicture || !state.hasProfilePicture) return
        _uiState.update {
            it.copy(
                pendingPhotoRemoval = PhotoRemovalTarget.PROFILE_PICTURE,
                profilePictureError = null,
            )
        }
    }

    fun requestRemoveCardPicture() {
        val state = _uiState.value
        if (state.isUpdatingCardPicture || !state.hasCustomCardPicture) return
        _uiState.update {
            it.copy(
                pendingPhotoRemoval = PhotoRemovalTarget.CARD_PICTURE,
                cardPictureError = null,
            )
        }
    }

    fun dismissPhotoRemovalDialog() {
        if (_uiState.value.isSheetBusy) return
        _uiState.update {
            it.copy(
                pendingPhotoRemoval = null,
                profilePictureError = null,
                cardPictureError = null,
            )
        }
    }

    fun confirmPhotoRemoval() {
        when (_uiState.value.pendingPhotoRemoval) {
            PhotoRemovalTarget.PROFILE_PICTURE -> removeProfilePicture()
            PhotoRemovalTarget.CARD_PICTURE -> resetOrRemoveCardPicture()
            null -> Unit
        }
    }

    fun onProfilePictureSelected(imageUri: Uri) {
        if (_uiState.value.isUpdatingProfilePicture) return
        _uiState.update {
            it.copy(
                isUpdatingProfilePicture = true,
                profilePictureError = null,
            )
        }
        viewModelScope.launch {
            try {
                val updatedUser = userRepository.updateUserProfilePicture(imageUri)
                val updatedCard = runCatching { cardRepository.getMyProfileCard() }.getOrNull()
                _uiState.update {
                    it.copy(
                        user = updatedUser,
                        card = updatedCard ?: it.card,
                        isUpdatingProfilePicture = false,
                        profilePictureError = null,
                        pendingPhotoRemoval = null,
                        activeSheet = null,
                        snackbarMessage = UiText.StringResource(R.string.profile_toast_updated),
                    )
                }
            } catch (error: ApiError) {
                _uiState.update {
                    it.copy(
                        isUpdatingProfilePicture = false,
                        profilePictureError = error.toImageUiText(),
                    )
                }
            }
        }
    }

    fun removeProfilePicture() {
        if (_uiState.value.isUpdatingProfilePicture || !_uiState.value.hasProfilePicture) return
        _uiState.update {
            it.copy(
                isUpdatingProfilePicture = true,
                profilePictureError = null,
            )
        }
        viewModelScope.launch {
            try {
                val updatedUser = userRepository.removeUserProfilePicture()
                val updatedCard = runCatching { cardRepository.getMyProfileCard() }.getOrNull()
                _uiState.update {
                    it.copy(
                        user = updatedUser,
                        card = updatedCard ?: it.card,
                        isUpdatingProfilePicture = false,
                        profilePictureError = null,
                        pendingPhotoRemoval = null,
                        activeSheet = null,
                        snackbarMessage = UiText.StringResource(R.string.profile_toast_updated),
                    )
                }
            } catch (error: ApiError) {
                _uiState.update {
                    it.copy(
                        isUpdatingProfilePicture = false,
                        profilePictureError = error.toUiText(),
                    )
                }
            }
        }
    }

    fun onCardPictureSelected(imageUri: Uri) {
        if (_uiState.value.isUpdatingCardPicture) return
        _uiState.update {
            it.copy(
                isUpdatingCardPicture = true,
                cardPictureError = null,
            )
        }
        viewModelScope.launch {
            try {
                val updatedCard = cardRepository.updateMyCardPicture(imageUri)
                _uiState.update {
                    it.copy(
                        card = updatedCard,
                        isUpdatingCardPicture = false,
                        cardPictureError = null,
                        pendingPhotoRemoval = null,
                        activeSheet = null,
                        snackbarMessage = UiText.StringResource(R.string.profile_toast_card_photo_updated),
                    )
                }
            } catch (error: ApiError) {
                _uiState.update {
                    it.copy(
                        isUpdatingCardPicture = false,
                        cardPictureError = error.toImageUiText(),
                    )
                }
            }
        }
    }

    fun resetOrRemoveCardPicture() {
        if (_uiState.value.isUpdatingCardPicture || !_uiState.value.hasCustomCardPicture) return
        _uiState.update {
            it.copy(
                isUpdatingCardPicture = true,
                cardPictureError = null,
            )
        }
        viewModelScope.launch {
            try {
                val updatedCard = cardRepository.removeMyCardPicture()
                _uiState.update {
                    it.copy(
                        card = updatedCard,
                        isUpdatingCardPicture = false,
                        cardPictureError = null,
                        pendingPhotoRemoval = null,
                        activeSheet = null,
                        snackbarMessage = UiText.StringResource(R.string.profile_toast_card_photo_updated),
                    )
                }
            } catch (error: ApiError) {
                _uiState.update {
                    it.copy(
                        isUpdatingCardPicture = false,
                        cardPictureError = error.toUiText(),
                    )
                }
            }
        }
    }

    fun updateNameInput(name: String) {
        _uiState.update {
            val trimmed = name.trim()
            val lengthError = if (trimmed.length > ProfileUiState.NAME_MAX_LENGTH) {
                UiText.StringResource(R.string.validation_name_max_length)
            } else {
                null
            }
            it.copy(
                nameInput = name,
                nameError = lengthError,
            )
        }
    }

    fun submitChangeName() {
        val state = _uiState.value
        if (!state.canSaveName) return
        val trimmedName = state.nameInput.trim()

        _uiState.update { it.copy(isSavingName = true, nameError = null) }
        viewModelScope.launch {
            try {
                val updatedUser = userRepository.updateUserName(trimmedName)
                _uiState.update { current ->
                    current.copy(
                        user = updatedUser,
                        card = current.card?.copy(name = updatedUser.name),
                        isSavingName = false,
                        nameError = null,
                        activeSheet = null,
                        snackbarMessage = UiText.StringResource(R.string.profile_toast_updated),
                    )
                }
            } catch (error: ApiError) {
                val errorText = if (
                    error is ApiError.Validation &&
                    (error.fieldErrors.containsKey(FIELD_NEW_NAME) || error.fieldErrors.containsKey(FIELD_NAME))
                ) {
                    UiText.StringResource(R.string.validation_name_required)
                } else {
                    error.toUiText()
                }
                _uiState.update {
                    it.copy(
                        isSavingName = false,
                        nameError = errorText,
                    )
                }
            }
        }
    }

    fun updateNewEmailInput(email: String) {
        _uiState.update {
            it.copy(
                newEmailInput = email,
                newEmailError = null,
                emailGeneralError = null,
            )
        }
    }

    fun updateEmailCurrentPasswordInput(password: String) {
        _uiState.update {
            it.copy(
                emailCurrentPasswordInput = password,
                emailPasswordError = null,
                emailGeneralError = null,
            )
        }
    }

    fun toggleEmailPasswordVisibility() {
        _uiState.update { it.copy(isEmailPasswordVisible = !it.isEmailPasswordVisible) }
    }

    fun submitChangeEmail() {
        val state = _uiState.value
        if (!state.canSaveEmail) return

        _uiState.update {
            it.copy(
                isSavingEmail = true,
                newEmailError = null,
                emailPasswordError = null,
                emailGeneralError = null,
            )
        }
        viewModelScope.launch {
            try {
                val updatedUser = userRepository.updateUserEmail(
                    newEmail = state.newEmailInput,
                    currentPassword = state.emailCurrentPasswordInput,
                )
                _uiState.update {
                    it.copy(
                        user = updatedUser,
                        isSavingEmail = false,
                        activeSheet = null,
                        snackbarMessage = UiText.StringResource(R.string.profile_toast_email_updated),
                    )
                }
            } catch (error: ApiError) {
                _uiState.update { current ->
                    when {
                        error is ApiError.Conflict -> current.copy(
                            isSavingEmail = false,
                            newEmailError = error.toUiText(),
                        )
                        error is ApiError.Validation && error.fieldErrors.containsKey(FIELD_NEW_EMAIL) -> current.copy(
                            isSavingEmail = false,
                            newEmailError = UiText.StringResource(R.string.validation_email_invalid),
                        )
                        error is ApiError.Validation && (
                            error.fieldErrors.containsKey(FIELD_CURRENT_PASSWORD) ||
                                error.messageResId == R.string.error_incorrect_current_password ||
                                error.detailMessage?.contains("password", ignoreCase = true) == true
                            ) -> current.copy(
                            isSavingEmail = false,
                            emailPasswordError = UiText.StringResource(R.string.error_incorrect_current_password),
                        )
                        else -> current.copy(
                            isSavingEmail = false,
                            emailGeneralError = error.toUiText(),
                        )
                    }
                }
            }
        }
    }

    fun updateCurrentPasswordInput(password: String) {
        _uiState.update {
            it.copy(
                currentPasswordInput = password,
                currentPasswordError = null,
                passwordGeneralError = null,
            )
        }
    }

    fun updateNewPasswordInput(password: String) {
        _uiState.update {
            val inlineError = when {
                password.isNotEmpty() && password.length < ProfileUiState.PASSWORD_MIN_LENGTH -> {
                    UiText.StringResource(R.string.profile_validation_new_password_min_length)
                }
                password.length > ProfileUiState.PASSWORD_MAX_LENGTH -> {
                    UiText.StringResource(R.string.profile_validation_new_password_max_length)
                }
                else -> null
            }
            it.copy(
                newPasswordInput = password,
                newPasswordError = inlineError,
                passwordGeneralError = null,
            )
        }
    }

    fun updateConfirmPasswordInput(password: String) {
        _uiState.update {
            it.copy(
                confirmPasswordInput = password,
                passwordGeneralError = null,
            )
        }
    }

    fun toggleCurrentPasswordVisibility() {
        _uiState.update { it.copy(isCurrentPasswordVisible = !it.isCurrentPasswordVisible) }
    }

    fun toggleNewPasswordVisibility() {
        _uiState.update { it.copy(isNewPasswordVisible = !it.isNewPasswordVisible) }
    }

    fun toggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun submitChangePassword() {
        val state = _uiState.value
        if (!state.canSavePassword) return

        _uiState.update {
            it.copy(
                isSavingPassword = true,
                currentPasswordError = null,
                newPasswordError = null,
                passwordGeneralError = null,
            )
        }
        viewModelScope.launch {
            try {
                userRepository.updateUserPassword(
                    currentPassword = state.currentPasswordInput,
                    newPassword = state.newPasswordInput,
                )
                _uiState.update {
                    it.copy(
                        isSavingPassword = false,
                        activeSheet = null,
                        snackbarMessage = UiText.StringResource(R.string.profile_toast_password_updated),
                    )
                }
            } catch (error: ApiError) {
                _uiState.update { current ->
                    when {
                        error is ApiError.Validation && error.fieldErrors.containsKey(FIELD_NEW_PASSWORD) -> current.copy(
                            isSavingPassword = false,
                            newPasswordError = UiText.StringResource(R.string.profile_validation_new_password_min_length),
                        )
                        error is ApiError.Validation && (
                            error.fieldErrors.containsKey(FIELD_CURRENT_PASSWORD) ||
                                error.messageResId == R.string.error_incorrect_current_password ||
                                error.detailMessage?.contains("password", ignoreCase = true) == true
                            ) -> current.copy(
                            isSavingPassword = false,
                            currentPasswordError = UiText.StringResource(R.string.error_incorrect_current_password),
                        )
                        else -> current.copy(
                            isSavingPassword = false,
                            passwordGeneralError = error.toUiText(),
                        )
                    }
                }
            }
        }
    }

    fun updateDeletePasswordInput(password: String) {
        _uiState.update {
            it.copy(
                deletePasswordInput = password,
                deletePasswordError = null,
                deleteGeneralError = null,
            )
        }
    }

    fun toggleDeletePasswordVisibility() {
        _uiState.update { it.copy(isDeletePasswordVisible = !it.isDeletePasswordVisible) }
    }

    fun submitDeleteAccount() {
        val state = _uiState.value
        if (!state.canDeleteAccount) return

        _uiState.update {
            it.copy(
                isDeletingAccount = true,
                deletePasswordError = null,
                deleteGeneralError = null,
            )
        }
        viewModelScope.launch {
            try {
                userRepository.deleteMyAccount(password = state.deletePasswordInput)
                groupRepository.clearActiveGroup()
                authRepository.logoutUser()
            } catch (error: ApiError) {
                _uiState.update { current ->
                    when {
                        error is ApiError.Validation && (
                            error.fieldErrors.containsKey(FIELD_PASSWORD) ||
                                error.messageResId == R.string.error_incorrect_current_password ||
                                error.detailMessage?.contains("password", ignoreCase = true) == true
                            ) -> current.copy(
                            isDeletingAccount = false,
                            deletePasswordError = UiText.StringResource(R.string.error_incorrect_current_password),
                        )
                        else -> current.copy(
                            isDeletingAccount = false,
                            deleteGeneralError = error.toUiText(),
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

    fun consumeSnackbarMessage() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun ApiError.toImageUiText(): UiText = when (this) {
        is ApiError.Validation -> UiText.StringResource(R.string.profile_error_invalid_image)
        else -> toUiText()
    }

    private fun ApiError.toUiText(): UiText = when {
        this is ApiError.Conflict && formatArgs.isNotEmpty() -> {
            UiText.StringResource(messageResId, formatArgs)
        }
        detailMessage != null -> UiText.DynamicString(detailMessage!!)
        else -> UiText.StringResource(messageResId)
    }

    companion object {
        private const val FIELD_NAME = "name"
        private const val FIELD_NEW_NAME = "newName"
        private const val FIELD_NEW_EMAIL = "newEmail"
        private const val FIELD_CURRENT_PASSWORD = "currentPassword"
        private const val FIELD_NEW_PASSWORD = "newPassword"
        private const val FIELD_PASSWORD = "password"
    }
}
