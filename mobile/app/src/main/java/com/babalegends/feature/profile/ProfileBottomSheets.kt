package com.babalegends.feature.profile

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.babalegends.R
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
import com.babalegends.core.theme.TextSubtle
import com.babalegends.core.ui.UiText
import com.babalegends.core.ui.asString

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileModalSheet(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceHigh,
        scrimColor = Color.Black.copy(alpha = 0.6f),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 17.dp, bottom = 16.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(BorderSubtle),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            content()
        }
    }
}

@Composable
fun ProfilePictureBottomSheet(
    hasProfilePicture: Boolean,
    isUpdating: Boolean,
    isRemoving: Boolean,
    errorMessage: UiText?,
    onChoosePhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    onDismiss: () -> Unit,
) {
    ProfileModalSheet(onDismiss = onDismiss) {
        SheetTitle(text = stringResource(R.string.profile_sheet_profile_photo_title))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SheetOptionRow(
                iconResId = R.drawable.ic_image,
                iconTint = TextMuted,
                label = stringResource(R.string.profile_sheet_profile_photo_choose),
                textColor = TextPrimary,
                enabled = !isUpdating,
                isLoading = isUpdating && !isRemoving,
                onClick = onChoosePhoto,
            )

            if (hasProfilePicture) {
                SheetOptionRow(
                    iconResId = R.drawable.ic_trash,
                    iconTint = DangerRed,
                    label = stringResource(R.string.profile_sheet_photo_remove),
                    textColor = DangerRed,
                    enabled = !isUpdating,
                    onClick = onRemovePhoto,
                )
            }
        }

        if (errorMessage != null && !isRemoving) {
            SheetErrorBanner(message = errorMessage.asString())
        }
    }
}

@Composable
fun CardPictureBottomSheet(
    hasCustomCardPicture: Boolean,
    hasProfilePicture: Boolean,
    isUpdating: Boolean,
    isRemoving: Boolean,
    errorMessage: UiText?,
    onChoosePhoto: () -> Unit,
    onResetOrRemovePhoto: () -> Unit,
    onDismiss: () -> Unit,
) {
    ProfileModalSheet(onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SheetTitle(text = stringResource(R.string.profile_sheet_card_photo_title))
            Text(
                text = stringResource(R.string.profile_sheet_card_photo_description),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = TextMuted,
                ),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SheetOptionRow(
                iconResId = R.drawable.ic_image,
                iconTint = TextMuted,
                label = stringResource(R.string.profile_sheet_card_photo_choose),
                textColor = TextPrimary,
                enabled = !isUpdating,
                isLoading = isUpdating && !isRemoving,
                onClick = onChoosePhoto,
            )

            if (hasCustomCardPicture) {
                val removeLabelRes = if (hasProfilePicture) {
                    R.string.profile_sheet_card_photo_use_profile
                } else {
                    R.string.profile_sheet_photo_remove
                }
                val removeIconRes = if (hasProfilePicture) {
                    R.drawable.ic_person
                } else {
                    R.drawable.ic_trash
                }
                val removeColor = if (hasProfilePicture) TextPrimary else DangerRed
                val removeIconTint = if (hasProfilePicture) TextMuted else DangerRed

                SheetOptionRow(
                    iconResId = removeIconRes,
                    iconTint = removeIconTint,
                    label = stringResource(removeLabelRes),
                    textColor = removeColor,
                    enabled = !isUpdating,
                    onClick = onResetOrRemovePhoto,
                )
            }
        }

        if (errorMessage != null && !isRemoving) {
            SheetErrorBanner(message = errorMessage.asString())
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemovePhotoConfirmationDialog(
    target: PhotoRemovalTarget,
    hasProfilePicture: Boolean,
    isSubmitting: Boolean,
    errorMessage: UiText?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val dialogShape = RoundedCornerShape(16.dp)
    val titleResId = when (target) {
        PhotoRemovalTarget.PROFILE_PICTURE -> R.string.profile_dialog_remove_profile_photo_title
        PhotoRemovalTarget.CARD_PICTURE -> R.string.profile_dialog_remove_card_photo_title
    }
    val bodyResId = when (target) {
        PhotoRemovalTarget.PROFILE_PICTURE -> R.string.profile_dialog_remove_profile_photo_body
        PhotoRemovalTarget.CARD_PICTURE -> if (hasProfilePicture) {
            R.string.profile_dialog_remove_card_photo_body_with_profile
        } else {
            R.string.profile_dialog_remove_card_photo_body_no_profile
        }
    }

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(dialogShape)
                .background(SurfaceHigh)
                .border(width = 1.dp, color = BorderSubtle, shape = dialogShape)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(titleResId),
                    style = TextStyle(
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        lineHeight = 32.sp,
                        letterSpacing = 0.6.sp,
                        color = TextPrimary,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                )

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(
                            enabled = !isSubmitting,
                            role = Role.Button,
                            onClickLabel = stringResource(R.string.match_detail_dialog_close),
                            onClick = onDismiss,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.match_detail_dialog_close),
                        tint = TextMuted,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }

            Text(
                text = stringResource(bodyResId),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = TextMuted,
                ),
            )

            if (errorMessage != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_alert_circle),
                        contentDescription = null,
                        tint = DangerRed,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = errorMessage.asString(),
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = DangerRed,
                        ),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HorizontalDivider(thickness = 1.dp, color = BorderSubtle)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = onDismiss,
                        enabled = !isSubmitting,
                    ) {
                        Text(
                            text = stringResource(R.string.profile_dialog_remove_photo_cancel),
                            style = TextStyle(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                color = TextMuted,
                            ),
                        )
                    }

                    Button(
                        onClick = onConfirm,
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DangerRed,
                            contentColor = TextPrimary,
                            disabledContainerColor = DangerRed.copy(alpha = 0.55f),
                            disabledContentColor = TextPrimary,
                        ),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = stringResource(
                                if (isSubmitting) {
                                    R.string.profile_dialog_remove_photo_submitting
                                } else {
                                    R.string.profile_dialog_remove_photo_confirm
                                },
                            ),
                            style = TextStyle(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChangeNameBottomSheet(
    name: String,
    nameError: UiText?,
    canSave: Boolean,
    isSaving: Boolean,
    onNameChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    ProfileModalSheet(onDismiss = onDismiss) {
        SheetTitle(text = stringResource(R.string.profile_sheet_name_title))

        SheetInputField(
            label = stringResource(R.string.profile_sheet_name_label),
            value = name,
            placeholder = stringResource(R.string.auth_placeholder_name),
            onValueChange = onNameChange,
            enabled = !isSaving,
            error = nameError,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { if (canSave) onSave() }),
        )

        SheetPrimaryButton(
            text = stringResource(
                if (isSaving) R.string.profile_sheet_saving else R.string.profile_sheet_name_save,
            ),
            enabled = canSave,
            onClick = onSave,
        )
    }
}

@Composable
fun ChangeEmailBottomSheet(
    newEmail: String,
    currentPassword: String,
    isPasswordVisible: Boolean,
    newEmailError: UiText?,
    passwordError: UiText?,
    generalError: UiText?,
    canSave: Boolean,
    isSaving: Boolean,
    onNewEmailChange: (String) -> Unit,
    onCurrentPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    ProfileModalSheet(onDismiss = onDismiss) {
        SheetTitle(text = stringResource(R.string.profile_sheet_email_title))

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SheetInputField(
                label = stringResource(R.string.profile_sheet_email_new_label),
                value = newEmail,
                placeholder = stringResource(R.string.profile_sheet_email_new_placeholder),
                onValueChange = onNewEmailChange,
                enabled = !isSaving,
                error = newEmailError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                ),
            )

            SheetInputField(
                label = stringResource(R.string.profile_sheet_current_password_label),
                value = currentPassword,
                placeholder = stringResource(R.string.auth_placeholder_login_password),
                onValueChange = onCurrentPasswordChange,
                enabled = !isSaving,
                error = passwordError,
                isPassword = true,
                isPasswordVisible = isPasswordVisible,
                onTogglePasswordVisibility = onTogglePasswordVisibility,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { if (canSave) onSubmit() }),
            )

            Text(
                text = stringResource(R.string.profile_sheet_email_helper),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = TextSubtle,
                ),
            )

            if (generalError != null) {
                SheetErrorBanner(message = generalError.asString())
            }

            Box(modifier = Modifier.padding(top = 4.dp)) {
                SheetPrimaryButton(
                    text = stringResource(
                        if (isSaving) R.string.profile_sheet_saving else R.string.profile_sheet_email_submit,
                    ),
                    enabled = canSave,
                    onClick = onSubmit,
                )
            }
        }
    }
}

@Composable
fun ChangePasswordBottomSheet(
    currentPassword: String,
    newPassword: String,
    confirmPassword: String,
    isCurrentPasswordVisible: Boolean,
    isNewPasswordVisible: Boolean,
    isConfirmPasswordVisible: Boolean,
    currentPasswordError: UiText?,
    newPasswordError: UiText?,
    confirmPasswordMismatch: Boolean,
    generalError: UiText?,
    canSave: Boolean,
    isSaving: Boolean,
    onCurrentPasswordChange: (String) -> Unit,
    onNewPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onToggleCurrentPasswordVisibility: () -> Unit,
    onToggleNewPasswordVisibility: () -> Unit,
    onToggleConfirmPasswordVisibility: () -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    ProfileModalSheet(onDismiss = onDismiss) {
        SheetTitle(text = stringResource(R.string.profile_sheet_password_title))

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SheetInputField(
                label = stringResource(R.string.profile_sheet_current_password_label),
                value = currentPassword,
                placeholder = stringResource(R.string.auth_placeholder_login_password),
                onValueChange = onCurrentPasswordChange,
                enabled = !isSaving,
                error = currentPasswordError,
                isPassword = true,
                isPasswordVisible = isCurrentPasswordVisible,
                onTogglePasswordVisibility = onToggleCurrentPasswordVisibility,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next,
                ),
            )

            SheetInputField(
                label = stringResource(R.string.profile_sheet_new_password_label),
                value = newPassword,
                placeholder = stringResource(R.string.auth_placeholder_register_password),
                onValueChange = onNewPasswordChange,
                enabled = !isSaving,
                error = newPasswordError,
                helperText = stringResource(R.string.profile_sheet_new_password_helper),
                isPassword = true,
                isPasswordVisible = isNewPasswordVisible,
                onTogglePasswordVisibility = onToggleNewPasswordVisibility,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next,
                ),
            )

            SheetInputField(
                label = stringResource(R.string.profile_sheet_confirm_password_label),
                value = confirmPassword,
                placeholder = stringResource(R.string.auth_placeholder_confirm_password),
                onValueChange = onConfirmPasswordChange,
                enabled = !isSaving,
                error = if (confirmPasswordMismatch) {
                    UiText.StringResource(R.string.validation_passwords_mismatch)
                } else {
                    null
                },
                isPassword = true,
                isPasswordVisible = isConfirmPasswordVisible,
                onTogglePasswordVisibility = onToggleConfirmPasswordVisibility,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { if (canSave) onSubmit() }),
            )

            if (generalError != null) {
                SheetErrorBanner(message = generalError.asString())
            }

            Box(modifier = Modifier.padding(top = 4.dp)) {
                SheetPrimaryButton(
                    text = stringResource(
                        if (isSaving) R.string.profile_sheet_saving else R.string.profile_sheet_password_submit,
                    ),
                    enabled = canSave,
                    onClick = onSubmit,
                )
            }
        }
    }
}

@Composable
fun DeleteAccountBottomSheet(
    password: String,
    isPasswordVisible: Boolean,
    passwordError: UiText?,
    generalError: UiText?,
    canDelete: Boolean,
    isDeleting: Boolean,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    ProfileModalSheet(onDismiss = onDismiss) {
        SheetTitle(text = stringResource(R.string.profile_sheet_delete_title))

        val warningShape = RoundedCornerShape(12.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(warningShape)
                .background(DangerRed.copy(alpha = 0.10f))
                .border(width = 1.dp, color = DangerRed.copy(alpha = 0.50f), shape = warningShape)
                .padding(13.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_warning_triangle),
                contentDescription = null,
                tint = DangerRed,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(20.dp),
            )
            Text(
                text = stringResource(R.string.profile_sheet_delete_warning),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = TextPrimary,
                ),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SheetInputField(
                label = stringResource(R.string.profile_sheet_delete_password_label),
                value = password,
                placeholder = stringResource(R.string.auth_placeholder_login_password),
                onValueChange = onPasswordChange,
                enabled = !isDeleting,
                error = passwordError,
                helperText = stringResource(R.string.profile_sheet_delete_password_helper),
                isPassword = true,
                isPasswordVisible = isPasswordVisible,
                onTogglePasswordVisibility = onTogglePasswordVisibility,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { if (canDelete) onConfirmDelete() }),
            )

            if (generalError != null) {
                SheetErrorBanner(message = generalError.asString())
            }

            Box(modifier = Modifier.padding(top = 4.dp)) {
                Button(
                    onClick = onConfirmDelete,
                    enabled = canDelete,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DangerRed,
                        contentColor = Color.White,
                        disabledContainerColor = DangerRed.copy(alpha = 0.40f),
                        disabledContentColor = Color.White.copy(alpha = 0.70f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Text(
                        text = stringResource(
                            if (isDeleting) {
                                R.string.profile_sheet_deleting
                            } else {
                                R.string.profile_sheet_delete_submit
                            },
                        ),
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun SheetTitle(text: String) {
    Text(
        text = text,
        style = TextStyle(
            fontFamily = BarlowCondensedFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            lineHeight = 26.sp,
            color = TextPrimary,
            platformStyle = PlatformTextStyle(includeFontPadding = false),
        ),
    )
}

@Composable
private fun SheetOptionRow(
    @DrawableRes iconResId: Int,
    iconTint: Color,
    label: String,
    textColor: Color,
    enabled: Boolean,
    isLoading: Boolean = false,
    onClick: () -> Unit,
) {
    val rowShape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(rowShape)
            .background(SurfaceDark)
            .border(width = 1.dp, color = BorderSubtle, shape = rowShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 17.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(iconResId),
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = label,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                color = textColor,
            ),
            modifier = Modifier.weight(1f),
        )
        if (isLoading) {
            CircularProgressIndicator(
                color = PrimaryGreen,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun SheetInputField(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    error: UiText? = null,
    helperText: String? = null,
    isPassword: Boolean = false,
    isPasswordVisible: Boolean = false,
    onTogglePasswordVisibility: (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    var isFocused by remember { mutableStateOf(false) }
    val borderColor = when {
        error != null -> DangerRed
        isFocused -> PrimaryGreen
        else -> BorderSubtle
    }
    val visualTransformation = if (isPassword && !isPasswordVisible) {
        PasswordVisualTransformation()
    } else {
        VisualTransformation.None
    }
    val fieldShape = RoundedCornerShape(12.dp)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = TextMuted,
            ),
        )

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            textStyle = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                color = TextPrimary,
            ),
            cursorBrush = SolidColor(PrimaryGreen),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .onFocusChanged { focusState -> isFocused = focusState.isFocused },
            decorationBox = { innerTextField ->
                val endPadding = if (isPassword) 8.dp else 15.dp
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(fieldShape)
                        .background(SurfaceDark)
                        .border(width = 1.dp, color = borderColor, shape = fieldShape)
                        .padding(start = 15.dp, end = endPadding),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = TextStyle(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 15.sp,
                                    lineHeight = 20.sp,
                                    color = TextSubtle,
                                ),
                            )
                        }
                        innerTextField()
                    }

                    if (isPassword && onTogglePasswordVisibility != null) {
                        val iconRes = if (isPasswordVisible) R.drawable.ic_eye_off else R.drawable.ic_eye
                        val descriptionRes = if (isPasswordVisible) {
                            R.string.auth_action_hide_password
                        } else {
                            R.string.auth_action_show_password
                        }
                        IconButton(
                            onClick = onTogglePasswordVisibility,
                            enabled = enabled,
                            modifier = Modifier.size(36.dp),
                        ) {
                            Icon(
                                painter = painterResource(iconRes),
                                contentDescription = stringResource(descriptionRes),
                                tint = TextMuted,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            },
        )

        if (error != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_alert_circle),
                    contentDescription = null,
                    tint = DangerRed,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = error.asString(),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = DangerRed,
                    ),
                )
            }
        } else if (helperText != null) {
            Text(
                text = helperText,
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = TextSubtle,
                ),
            )
        }
    }
}

@Composable
private fun SheetPrimaryButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = PrimaryGreen,
            contentColor = OnPrimaryDark,
            disabledContainerColor = PrimaryGreen.copy(alpha = 0.40f),
            disabledContentColor = OnPrimaryDark.copy(alpha = 0.65f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                lineHeight = 20.sp,
            ),
        )
    }
}

@Composable
private fun SheetErrorBanner(message: String) {
    val bannerShape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(bannerShape)
            .background(DangerRed.copy(alpha = 0.12f))
            .border(width = 1.dp, color = DangerRed.copy(alpha = 0.35f), shape = bannerShape)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Text(
            text = message,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = DangerRed,
            ),
        )
    }
}
