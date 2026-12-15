package com.babalegends.feature.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.babalegends.R
import com.babalegends.core.theme.BabaLegendsTheme
import com.babalegends.core.theme.BackgroundDark
import com.babalegends.core.theme.BarlowCondensedFontFamily
import com.babalegends.core.theme.BorderSubtle
import com.babalegends.core.theme.DangerRed
import com.babalegends.core.theme.InterFontFamily
import com.babalegends.core.theme.OnPrimaryDark
import com.babalegends.core.theme.PrimaryGreen
import com.babalegends.core.theme.SurfaceDark
import com.babalegends.core.theme.SurfaceHigh
import com.babalegends.core.theme.TextMuted
import com.babalegends.core.theme.TextPrimary
import com.babalegends.core.ui.PlayerCard
import com.babalegends.core.ui.PlayerCardSize
import com.babalegends.core.ui.UserAvatar
import com.babalegends.core.ui.asString
import com.babalegends.data.dto.CardResponseDto
import com.babalegends.data.dto.UserResponseDto

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val profilePhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.onProfilePictureSelected(uri)
        }
    }

    val cardPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.onCardPictureSelected(uri)
        }
    }

    val snackbarText = uiState.snackbarMessage?.asString()
    LaunchedEffect(uiState.snackbarMessage, snackbarText) {
        if (uiState.snackbarMessage != null && snackbarText != null) {
            snackbarHostState.showSnackbar(snackbarText)
            viewModel.consumeSnackbarMessage()
        }
    }

    ProfileContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onRetry = viewModel::loadProfile,
        onOpenProfilePictureSheet = viewModel::openProfilePictureSheet,
        onOpenCardPictureSheet = viewModel::openCardPictureSheet,
        onOpenChangeNameSheet = viewModel::openChangeNameSheet,
        onOpenChangeEmailSheet = viewModel::openChangeEmailSheet,
        onOpenChangePasswordSheet = viewModel::openChangePasswordSheet,
        onOpenDeleteAccountSheet = viewModel::openDeleteAccountSheet,
        onDismissSheet = viewModel::dismissActiveSheet,
        onPickProfilePhoto = {
            profilePhotoPicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
            )
        },
        onRemoveProfilePhoto = viewModel::requestRemoveProfilePicture,
        onPickCardPhoto = {
            cardPhotoPicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
            )
        },
        onResetOrRemoveCardPhoto = viewModel::requestRemoveCardPicture,
        onDismissPhotoRemovalDialog = viewModel::dismissPhotoRemovalDialog,
        onConfirmPhotoRemoval = viewModel::confirmPhotoRemoval,
        onNameChange = viewModel::updateNameInput,
        onSaveName = viewModel::submitChangeName,
        onNewEmailChange = viewModel::updateNewEmailInput,
        onEmailPasswordChange = viewModel::updateEmailCurrentPasswordInput,
        onToggleEmailPasswordVisibility = viewModel::toggleEmailPasswordVisibility,
        onSubmitChangeEmail = viewModel::submitChangeEmail,
        onCurrentPasswordChange = viewModel::updateCurrentPasswordInput,
        onNewPasswordChange = viewModel::updateNewPasswordInput,
        onConfirmPasswordChange = viewModel::updateConfirmPasswordInput,
        onToggleCurrentPasswordVisibility = viewModel::toggleCurrentPasswordVisibility,
        onToggleNewPasswordVisibility = viewModel::toggleNewPasswordVisibility,
        onToggleConfirmPasswordVisibility = viewModel::toggleConfirmPasswordVisibility,
        onSubmitChangePassword = viewModel::submitChangePassword,
        onDeletePasswordChange = viewModel::updateDeletePasswordInput,
        onToggleDeletePasswordVisibility = viewModel::toggleDeletePasswordVisibility,
        onConfirmDeleteAccount = viewModel::submitDeleteAccount,
        onLogout = viewModel::logoutUser,
    )
}

@Composable
fun ProfileContent(
    uiState: ProfileUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onOpenProfilePictureSheet: () -> Unit,
    onOpenCardPictureSheet: () -> Unit,
    onOpenChangeNameSheet: () -> Unit,
    onOpenChangeEmailSheet: () -> Unit,
    onOpenChangePasswordSheet: () -> Unit,
    onOpenDeleteAccountSheet: () -> Unit,
    onDismissSheet: () -> Unit,
    onPickProfilePhoto: () -> Unit,
    onRemoveProfilePhoto: () -> Unit,
    onPickCardPhoto: () -> Unit,
    onResetOrRemoveCardPhoto: () -> Unit,
    onDismissPhotoRemovalDialog: () -> Unit,
    onConfirmPhotoRemoval: () -> Unit,
    onNameChange: (String) -> Unit,
    onSaveName: () -> Unit,
    onNewEmailChange: (String) -> Unit,
    onEmailPasswordChange: (String) -> Unit,
    onToggleEmailPasswordVisibility: () -> Unit,
    onSubmitChangeEmail: () -> Unit,
    onCurrentPasswordChange: (String) -> Unit,
    onNewPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onToggleCurrentPasswordVisibility: () -> Unit,
    onToggleNewPasswordVisibility: () -> Unit,
    onToggleConfirmPasswordVisibility: () -> Unit,
    onSubmitChangePassword: () -> Unit,
    onDeletePasswordChange: (String) -> Unit,
    onToggleDeletePasswordVisibility: () -> Unit,
    onConfirmDeleteAccount: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            ProfileTopBar(onBack = onBack)

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = PrimaryGreen)
                    }
                }

                uiState.errorMessage != null || uiState.user == null || uiState.card == null -> {
                    ProfileErrorState(
                        message = uiState.errorMessage?.asString()
                            ?: stringResource(R.string.error_unexpected),
                        onRetry = onRetry,
                        onLogout = onLogout,
                        isLoggingOut = uiState.isLoggingOut,
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                    ) {
                        ProfileIdentityBlock(
                            user = uiState.user,
                            onChangeProfilePhotoClick = onOpenProfilePictureSheet,
                        )

                        AccountDataSection(
                            user = uiState.user,
                            onNameClick = onOpenChangeNameSheet,
                            onEmailClick = onOpenChangeEmailSheet,
                            onPasswordClick = onOpenChangePasswordSheet,
                        )

                        ProfileCardSection(
                            user = uiState.user,
                            card = uiState.card,
                            hasCustomCardPicture = uiState.hasCustomCardPicture,
                            onCardPhotoClick = onOpenCardPictureSheet,
                        )

                        AccountActionsSection(
                            isLoggingOut = uiState.isLoggingOut,
                            onLogoutClick = onLogout,
                            onDeleteAccountClick = onOpenDeleteAccountSheet,
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }

    when (uiState.activeSheet) {
        ProfileSheet.PROFILE_PICTURE -> ProfilePictureBottomSheet(
            hasProfilePicture = uiState.hasProfilePicture,
            isUpdating = uiState.isUpdatingProfilePicture,
            isRemoving = uiState.pendingPhotoRemoval == PhotoRemovalTarget.PROFILE_PICTURE,
            errorMessage = uiState.profilePictureError,
            onChoosePhoto = onPickProfilePhoto,
            onRemovePhoto = onRemoveProfilePhoto,
            onDismiss = onDismissSheet,
        )

        ProfileSheet.CARD_PICTURE -> CardPictureBottomSheet(
            hasCustomCardPicture = uiState.hasCustomCardPicture,
            hasProfilePicture = uiState.hasProfilePicture,
            isUpdating = uiState.isUpdatingCardPicture,
            isRemoving = uiState.pendingPhotoRemoval == PhotoRemovalTarget.CARD_PICTURE,
            errorMessage = uiState.cardPictureError,
            onChoosePhoto = onPickCardPhoto,
            onResetOrRemovePhoto = onResetOrRemoveCardPhoto,
            onDismiss = onDismissSheet,
        )

        ProfileSheet.CHANGE_NAME -> ChangeNameBottomSheet(
            name = uiState.nameInput,
            nameError = uiState.nameError,
            canSave = uiState.canSaveName,
            isSaving = uiState.isSavingName,
            onNameChange = onNameChange,
            onSave = onSaveName,
            onDismiss = onDismissSheet,
        )

        ProfileSheet.CHANGE_EMAIL -> ChangeEmailBottomSheet(
            newEmail = uiState.newEmailInput,
            currentPassword = uiState.emailCurrentPasswordInput,
            isPasswordVisible = uiState.isEmailPasswordVisible,
            newEmailError = uiState.newEmailError,
            passwordError = uiState.emailPasswordError,
            generalError = uiState.emailGeneralError,
            canSave = uiState.canSaveEmail,
            isSaving = uiState.isSavingEmail,
            onNewEmailChange = onNewEmailChange,
            onCurrentPasswordChange = onEmailPasswordChange,
            onTogglePasswordVisibility = onToggleEmailPasswordVisibility,
            onSubmit = onSubmitChangeEmail,
            onDismiss = onDismissSheet,
        )

        ProfileSheet.CHANGE_PASSWORD -> ChangePasswordBottomSheet(
            currentPassword = uiState.currentPasswordInput,
            newPassword = uiState.newPasswordInput,
            confirmPassword = uiState.confirmPasswordInput,
            isCurrentPasswordVisible = uiState.isCurrentPasswordVisible,
            isNewPasswordVisible = uiState.isNewPasswordVisible,
            isConfirmPasswordVisible = uiState.isConfirmPasswordVisible,
            currentPasswordError = uiState.currentPasswordError,
            newPasswordError = uiState.newPasswordError,
            confirmPasswordMismatch = uiState.confirmPasswordMismatch,
            generalError = uiState.passwordGeneralError,
            canSave = uiState.canSavePassword,
            isSaving = uiState.isSavingPassword,
            onCurrentPasswordChange = onCurrentPasswordChange,
            onNewPasswordChange = onNewPasswordChange,
            onConfirmPasswordChange = onConfirmPasswordChange,
            onToggleCurrentPasswordVisibility = onToggleCurrentPasswordVisibility,
            onToggleNewPasswordVisibility = onToggleNewPasswordVisibility,
            onToggleConfirmPasswordVisibility = onToggleConfirmPasswordVisibility,
            onSubmit = onSubmitChangePassword,
            onDismiss = onDismissSheet,
        )

        ProfileSheet.DELETE_ACCOUNT -> DeleteAccountBottomSheet(
            password = uiState.deletePasswordInput,
            isPasswordVisible = uiState.isDeletePasswordVisible,
            passwordError = uiState.deletePasswordError,
            generalError = uiState.deleteGeneralError,
            canDelete = uiState.canDeleteAccount,
            isDeleting = uiState.isDeletingAccount,
            onPasswordChange = onDeletePasswordChange,
            onTogglePasswordVisibility = onToggleDeletePasswordVisibility,
            onConfirmDelete = onConfirmDeleteAccount,
            onDismiss = onDismissSheet,
        )

        null -> Unit
    }

    val pendingRemoval = uiState.pendingPhotoRemoval
    if (pendingRemoval != null) {
        val isSubmittingRemoval = when (pendingRemoval) {
            PhotoRemovalTarget.PROFILE_PICTURE -> uiState.isUpdatingProfilePicture
            PhotoRemovalTarget.CARD_PICTURE -> uiState.isUpdatingCardPicture
        }
        val removalError = when (pendingRemoval) {
            PhotoRemovalTarget.PROFILE_PICTURE -> uiState.profilePictureError
            PhotoRemovalTarget.CARD_PICTURE -> uiState.cardPictureError
        }
        RemovePhotoConfirmationDialog(
            target = pendingRemoval,
            hasProfilePicture = uiState.hasProfilePicture,
            isSubmitting = isSubmittingRemoval,
            errorMessage = removalError,
            onDismiss = onDismissPhotoRemovalDialog,
            onConfirm = onConfirmPhotoRemoval,
        )
    }
}

@Composable
private fun ProfileTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 10.dp, end = 16.dp, top = 12.dp, bottom = 12.dp)
            .height(40.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .clickable(
                    role = Role.Button,
                    onClickLabel = stringResource(R.string.profile_action_back),
                    onClick = onBack,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_left),
                contentDescription = stringResource(R.string.profile_action_back),
                tint = TextPrimary,
                modifier = Modifier.size(22.dp),
            )
        }

        Text(
            text = stringResource(R.string.profile_title),
            style = TextStyle(
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 28.sp,
                letterSpacing = (-0.6).sp,
                color = TextPrimary,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )
    }
}

@Composable
private fun ProfileIdentityBlock(
    user: UserResponseDto,
    onChangeProfilePhotoClick: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clickable(role = Role.Button, onClick = onChangeProfilePhotoClick),
            ) {
                UserAvatar(
                    name = user.name,
                    pictureUrl = user.picture,
                    size = 96.dp,
                    backgroundColor = SurfaceHigh,
                    borderWidth = 2.dp,
                    borderColor = BorderSubtle,
                    textSize = 30.sp,
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(PrimaryGreen)
                        .border(width = 2.dp, color = BackgroundDark, shape = CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_camera),
                        contentDescription = stringResource(R.string.profile_action_change_photo),
                        tint = OnPrimaryDark,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }

            Text(
                text = stringResource(R.string.profile_action_change_photo),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = PrimaryGreen,
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(role = Role.Button, onClick = onChangeProfilePhotoClick)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = user.name,
                style = TextStyle(
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    lineHeight = 32.sp,
                    color = TextPrimary,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
                textAlign = TextAlign.Center,
            )
            Text(
                text = user.email,
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = TextMuted,
                ),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun AccountDataSection(
    user: UserResponseDto,
    onNameClick: () -> Unit,
    onEmailClick: () -> Unit,
    onPasswordClick: () -> Unit,
) {
    val cardShape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.profile_section_account_data),
            style = TextStyle(
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 24.sp,
                color = TextPrimary,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(SurfaceDark)
                .border(width = 1.dp, color = BorderSubtle, shape = cardShape),
        ) {
            AccountDataRow(
                iconResId = R.drawable.ic_person,
                label = stringResource(R.string.profile_row_name),
                value = user.name,
                onClick = onNameClick,
            )
            HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
            AccountDataRow(
                iconResId = R.drawable.ic_mail,
                label = stringResource(R.string.profile_row_email),
                value = user.email,
                onClick = onEmailClick,
            )
            HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
            AccountDataRow(
                iconResId = R.drawable.ic_lock,
                label = stringResource(R.string.profile_row_password),
                value = stringResource(R.string.profile_password_masked),
                valueLetterSpacing = 0.65.sp,
                onClick = onPasswordClick,
            )
        }
    }
}

@Composable
private fun AccountDataRow(
    @DrawableRes iconResId: Int,
    label: String,
    value: String,
    onClick: () -> Unit,
    valueLetterSpacing: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(iconResId),
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    color = TextPrimary,
                ),
            )
        }

        Row(
            modifier = Modifier
                .weight(1f, fill = false)
                .padding(start = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = value,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    letterSpacing = valueLetterSpacing,
                    color = TextMuted,
                ),
            )
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun ProfileCardSection(
    user: UserResponseDto,
    card: CardResponseDto,
    hasCustomCardPicture: Boolean,
    onCardPhotoClick: () -> Unit,
) {
    val rowShape = RoundedCornerShape(16.dp)
    val subtitleResId = if (hasCustomCardPicture) {
        R.string.profile_card_photo_custom
    } else {
        R.string.profile_card_photo_using_profile
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.profile_section_card),
            style = TextStyle(
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 24.sp,
                color = TextPrimary,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            PlayerCard(
                card = card,
                size = PlayerCardSize.FINAL_MEDIUM,
            )
        }

        Text(
            text = stringResource(R.string.profile_card_caption),
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = TextMuted,
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(rowShape)
                .background(SurfaceDark)
                .border(width = 1.dp, color = BorderSubtle, shape = rowShape)
                .clickable(role = Role.Button, onClick = onCardPhotoClick)
                .padding(horizontal = 17.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                UserAvatar(
                    name = user.name,
                    pictureUrl = card.pictureUrl,
                    size = 40.dp,
                    backgroundColor = SurfaceHigh,
                    borderWidth = 1.dp,
                    borderColor = BorderSubtle,
                    textSize = 15.sp,
                    textColor = TextMuted,
                )

                Column {
                    Text(
                        text = stringResource(R.string.profile_row_card_photo),
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            lineHeight = 18.sp,
                            color = TextPrimary,
                        ),
                    )
                    Text(
                        text = stringResource(subtitleResId),
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = TextMuted,
                        ),
                    )
                }
            }

            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun AccountActionsSection(
    isLoggingOut: Boolean,
    onLogoutClick: () -> Unit,
    onDeleteAccountClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        OutlinedButton(
            onClick = onLogoutClick,
            enabled = !isLoggingOut,
            shape = RoundedCornerShape(12.dp),
            border = ButtonDefaults.outlinedButtonBorder(enabled = !isLoggingOut).copy(
                width = 1.dp,
                brush = SolidColor(BorderSubtle),
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.Transparent,
                contentColor = TextPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_logout),
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = stringResource(R.string.profile_action_logout),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                    ),
                )
            }
        }

        OutlinedButton(
            onClick = onDeleteAccountClick,
            enabled = !isLoggingOut,
            shape = RoundedCornerShape(12.dp),
            border = ButtonDefaults.outlinedButtonBorder(enabled = !isLoggingOut).copy(
                width = 1.dp,
                brush = SolidColor(DangerRed.copy(alpha = 0.50f)),
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.Transparent,
                contentColor = DangerRed,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Text(
                text = stringResource(R.string.profile_action_delete_account),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                ),
            )
        }
    }
}

@Composable
private fun ProfileErrorState(
    message: String,
    onRetry: () -> Unit,
    onLogout: () -> Unit,
    isLoggingOut: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = message,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = DangerRed,
            ),
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryGreen,
                contentColor = OnPrimaryDark,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Text(
                text = stringResource(R.string.home_button_retry),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                ),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = onLogout,
            enabled = !isLoggingOut,
            shape = RoundedCornerShape(12.dp),
            border = ButtonDefaults.outlinedButtonBorder(enabled = !isLoggingOut).copy(
                width = 1.dp,
                brush = SolidColor(BorderSubtle),
            ),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Text(
                text = stringResource(R.string.home_button_logout),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                ),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410)
@Composable
private fun ProfileContentPreview() {
    BabaLegendsTheme {
        ProfileContent(
            uiState = ProfileUiState(
                isLoading = false,
                user = UserResponseDto(
                    id = "u1",
                    name = "Eduardo Lima",
                    email = "eduardo@email.com",
                    picture = null,
                ),
                card = CardResponseDto(
                    userId = "u1",
                    name = "Eduardo Lima",
                    pictureUrl = null,
                    overall = 77,
                    pace = 78,
                    shooting = 74,
                    passing = 80,
                    dribbling = 79,
                    defending = 70,
                    physicality = 81,
                    calibrated = null,
                ),
            ),
            onBack = {},
            onRetry = {},
            onOpenProfilePictureSheet = {},
            onOpenCardPictureSheet = {},
            onOpenChangeNameSheet = {},
            onOpenChangeEmailSheet = {},
            onOpenChangePasswordSheet = {},
            onOpenDeleteAccountSheet = {},
            onDismissSheet = {},
            onPickProfilePhoto = {},
            onRemoveProfilePhoto = {},
            onPickCardPhoto = {},
            onResetOrRemoveCardPhoto = {},
            onDismissPhotoRemovalDialog = {},
            onConfirmPhotoRemoval = {},
            onNameChange = {},
            onSaveName = {},
            onNewEmailChange = {},
            onEmailPasswordChange = {},
            onToggleEmailPasswordVisibility = {},
            onSubmitChangeEmail = {},
            onCurrentPasswordChange = {},
            onNewPasswordChange = {},
            onConfirmPasswordChange = {},
            onToggleCurrentPasswordVisibility = {},
            onToggleNewPasswordVisibility = {},
            onToggleConfirmPasswordVisibility = {},
            onSubmitChangePassword = {},
            onDeletePasswordChange = {},
            onToggleDeletePasswordVisibility = {},
            onConfirmDeleteAccount = {},
            onLogout = {},
        )
    }
}
