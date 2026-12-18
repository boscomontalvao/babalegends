package com.babalegends.feature.group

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.babalegends.core.theme.TextSubtle
import com.babalegends.core.ui.UiText
import com.babalegends.core.ui.asString
import com.babalegends.data.dto.GroupResponseDto
import com.babalegends.data.dto.GroupRole

@Composable
fun GroupSettingsScreen(
    groupId: String,
    onBack: () -> Unit,
    viewModel: GroupSettingsViewModel = hiltViewModel<GroupSettingsViewModel, GroupSettingsViewModel.Factory>(
        creationCallback = { factory -> factory.create(groupId) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val snackbarText = uiState.snackBarMessage?.asString()
    LaunchedEffect(uiState.snackBarMessage, snackbarText) {
        if (uiState.snackBarMessage != null && snackbarText != null) {
            snackbarHostState.showSnackbar(snackbarText)
            viewModel.consumeSnackBarMessage()
        }
    }

    GroupSettingsContent(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::loadGroup,
        onOpenEditNameSheet = viewModel::openEditNameSheet,
        onDismissEditNameSheet = viewModel::dismissEditNameSheet,
        onNameInputChange = viewModel::updateNameInput,
        onSaveGroupName = viewModel::submitGroupName,
        onToggleAllowMemberScheduling = viewModel::toggleAllowMemberScheduling,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
fun GroupSettingsContent(
    uiState: GroupSettingsUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onOpenEditNameSheet: () -> Unit,
    onDismissEditNameSheet: () -> Unit,
    onNameInputChange: (String) -> Unit,
    onSaveGroupName: () -> Unit,
    onToggleAllowMemberScheduling: (Boolean) -> Unit,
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
            GroupSettingsHeader(
                groupName = uiState.group?.name,
                onBack = onBack,
            )

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = PrimaryGreen)
                    }
                }

                uiState.isForbidden -> {
                    GroupSettingsMessageState(
                        message = stringResource(R.string.error_forbidden),
                        actionLabel = stringResource(R.string.group_settings_action_back),
                        onAction = onBack,
                    )
                }

                uiState.isNotFound -> {
                    GroupSettingsNotFoundState(onBack = onBack)
                }

                uiState.errorMessage != null || uiState.group == null -> {
                    GroupSettingsErrorState(
                        message = uiState.errorMessage?.asString()
                            ?: stringResource(R.string.error_unexpected),
                        onRetry = onRetry,
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        GroupDataCard(
                            groupName = uiState.group.name,
                            onEditNameClick = onOpenEditNameSheet,
                        )

                        GroupPermissionsCard(
                            allowMemberScheduling = uiState.group.allowMemberScheduling,
                            isUpdating = uiState.isUpdatingScheduling,
                            onToggleAllowMemberScheduling = onToggleAllowMemberScheduling,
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

    if (uiState.isEditNameSheetVisible) {
        EditGroupNameBottomSheet(
            name = uiState.nameInput,
            nameError = uiState.nameError,
            canSave = uiState.canSaveName,
            isSaving = uiState.isSavingName,
            onNameChange = onNameInputChange,
            onSave = onSaveGroupName,
            onDismiss = onDismissEditNameSheet,
        )
    }
}

@Composable
private fun GroupSettingsHeader(
    groupName: String?,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 16.dp)
                .height(40.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = stringResource(R.string.group_settings_action_back),
                        onClick = onBack,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_left),
                    contentDescription = stringResource(R.string.group_settings_action_back),
                    tint = TextPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }

            Text(
                text = stringResource(R.string.group_settings_title),
                style = TextStyle(
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 30.sp,
                    letterSpacing = (-0.6).sp,
                    color = TextPrimary,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
            )
        }

        if (groupName != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.group_settings_subtitle, groupName),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    lineHeight = 19.25.sp,
                    color = TextMuted,
                ),
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }
}

@Composable
private fun GroupDataCard(
    groupName: String,
    onEditNameClick: () -> Unit,
) {
    val cardShape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(SurfaceDark)
            .border(width = 1.dp, color = BorderSubtle, shape = cardShape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.group_settings_section_data),
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                lineHeight = 11.sp,
                letterSpacing = 0.55.sp,
                color = TextMuted,
            ),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(role = Role.Button, onClick = onEditNameClick),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.group_settings_name_label),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = TextMuted,
                    ),
                )
                Text(
                    text = groupName,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        lineHeight = 20.6.sp,
                        color = TextPrimary,
                    ),
                )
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
private fun GroupPermissionsCard(
    allowMemberScheduling: Boolean,
    isUpdating: Boolean,
    onToggleAllowMemberScheduling: (Boolean) -> Unit,
) {
    val cardShape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(SurfaceDark)
            .border(width = 1.dp, color = BorderSubtle, shape = cardShape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.group_settings_section_permissions),
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                lineHeight = 11.sp,
                letterSpacing = 0.55.sp,
                color = TextMuted,
            ),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable(
                    enabled = !isUpdating,
                    role = Role.Switch,
                    onClick = { onToggleAllowMemberScheduling(!allowMemberScheduling) },
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.group_settings_allow_scheduling_title),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    lineHeight = 20.6.sp,
                    color = TextPrimary,
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
            )

            Switch(
                checked = allowMemberScheduling,
                onCheckedChange = onToggleAllowMemberScheduling,
                enabled = !isUpdating,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = OnPrimaryDark,
                    checkedTrackColor = PrimaryGreen,
                    checkedBorderColor = PrimaryGreen,
                    uncheckedThumbColor = TextMuted,
                    uncheckedTrackColor = SurfaceHigh,
                    uncheckedBorderColor = TextSubtle,
                ),
            )
        }

        Text(
            text = stringResource(R.string.group_settings_allow_scheduling_description),
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 21.sp,
                color = TextMuted,
            ),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditGroupNameBottomSheet(
    name: String,
    nameError: UiText?,
    canSave: Boolean,
    isSaving: Boolean,
    onNameChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isFocused by remember { mutableStateOf(false) }

    val borderColor = when {
        nameError != null -> DangerRed
        isFocused -> PrimaryGreen
        else -> BorderSubtle
    }
    val fieldShape = RoundedCornerShape(12.dp)
    val isOverLimit = name.trim().length > GroupSettingsUiState.GROUP_NAME_MAX_LENGTH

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
            Text(
                text = stringResource(R.string.group_settings_sheet_name_title),
                style = TextStyle(
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 22.sp,
                    lineHeight = 27.5.sp,
                    color = TextPrimary,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.group_settings_name_label),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = TextMuted,
                    ),
                )

                BasicTextField(
                    value = name,
                    onValueChange = onNameChange,
                    enabled = !isSaving,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                        color = TextPrimary,
                    ),
                    cursorBrush = SolidColor(PrimaryGreen),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { if (canSave) onSave() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .onFocusChanged { focusState -> isFocused = focusState.isFocused },
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(fieldShape)
                                .background(SurfaceDark)
                                .border(width = 1.dp, color = borderColor, shape = fieldShape)
                                .padding(horizontal = 15.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (name.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.home_create_group_name_placeholder),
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
                    },
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                    ) {
                        if (nameError != null) {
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
                                    text = nameError.asString(),
                                    style = TextStyle(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        color = DangerRed,
                                    ),
                                )
                            }
                        }
                    }

                    Text(
                        text = stringResource(
                            R.string.group_settings_sheet_name_counter,
                            name.length,
                            GroupSettingsUiState.GROUP_NAME_MAX_LENGTH,
                        ),
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            lineHeight = 12.sp,
                            color = if (isOverLimit) DangerRed else TextMuted,
                        ),
                    )
                }
            }

            Button(
                onClick = onSave,
                enabled = canSave,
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
                    text = stringResource(
                        if (isSaving) {
                            R.string.group_settings_sheet_saving
                        } else {
                            R.string.group_settings_sheet_save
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

@Composable
private fun GroupSettingsMessageState(
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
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
                color = TextMuted,
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 280.dp),
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onAction,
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
                text = actionLabel,
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                ),
            )
        }
    }
}

@Composable
private fun GroupSettingsNotFoundState(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.members_not_found_title),
            style = TextStyle(
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 26.sp,
                color = TextPrimary,
            ),
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.members_not_found_subtitle),
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = TextMuted,
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 280.dp),
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onBack,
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
                text = stringResource(R.string.group_settings_action_back),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                ),
            )
        }
    }
}

@Composable
private fun GroupSettingsErrorState(
    message: String,
    onRetry: () -> Unit,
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
                    fontSize = 15.sp,
                ),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410)
@Composable
private fun GroupSettingsContentPreview() {
    BabaLegendsTheme {
        GroupSettingsContent(
            uiState = GroupSettingsUiState(
                isLoading = false,
                group = GroupResponseDto(
                    id = "00000000-0000-0000-0000-000000000101",
                    name = "Pelada de Quinta",
                    allowMemberScheduling = false,
                    myRole = GroupRole.ADMIN,
                ),
            ),
            onBack = {},
            onRetry = {},
            onOpenEditNameSheet = {},
            onDismissEditNameSheet = {},
            onNameInputChange = {},
            onSaveGroupName = {},
            onToggleAllowMemberScheduling = {},
        )
    }
}
