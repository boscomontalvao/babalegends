package com.babalegends.feature.group

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.babalegends.R
import com.babalegends.core.theme.BabaLegendsTheme
import com.babalegends.core.theme.BarlowCondensedFontFamily
import com.babalegends.core.theme.BorderSubtle
import com.babalegends.core.theme.DangerRed
import com.babalegends.core.theme.GoldCardLight
import com.babalegends.core.theme.InterFontFamily
import com.babalegends.core.theme.OnPrimaryDark
import com.babalegends.core.theme.PrimaryGreen
import com.babalegends.core.theme.SurfaceDark
import com.babalegends.core.theme.SurfaceHigh
import com.babalegends.core.theme.TextMuted
import com.babalegends.core.theme.TextPrimary
import com.babalegends.core.theme.WarningAmber
import com.babalegends.core.ui.PlayerCard
import com.babalegends.core.ui.PlayerCardSize
import com.babalegends.core.ui.UiText
import com.babalegends.core.ui.UserAvatar
import com.babalegends.core.ui.asString
import com.babalegends.data.dto.CardResponseDto
import com.babalegends.data.dto.GroupRole
import com.babalegends.data.dto.VoteCategory

/**
 * Bottom sheet displaying the selected group member's card and the actions available to the viewer.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberCardBottomSheet(
    sheetState: MemberSheetUiState,
    isActiveUserAdmin: Boolean,
    isSubmittingAction: Boolean,
    onRetryLoadCard: () -> Unit,
    onEditCardClick: () -> Unit,
    onCancelEditCard: () -> Unit,
    onSelectEditTab: (CardEditTab) -> Unit,
    onEditAttributeSliderChange: (VoteCategory, Int) -> Unit,
    onEditAttributeTextChange: (VoteCategory, String) -> Unit,
    onEditOverallSliderChange: (Int) -> Unit,
    onEditOverallTextChange: (String) -> Unit,
    onSaveEditCard: () -> Unit,
    onChangeRoleClick: () -> Unit,
    onRemoveOrLeaveClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    val modalSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = modalSheetState,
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
        val currentEditState = sheetState.editState
        if (currentEditState != null) {
            EditMemberCardSection(
                memberName = sheetState.member.name,
                editState = currentEditState,
                onSelectTab = onSelectEditTab,
                onAttributeSliderChange = onEditAttributeSliderChange,
                onAttributeTextChange = onEditAttributeTextChange,
                onOverallSliderChange = onEditOverallSliderChange,
                onOverallTextChange = onEditOverallTextChange,
                onSave = onSaveEditCard,
                onCancel = onCancelEditCard,
            )
        } else {
            MemberCardSheetContent(
                sheetState = sheetState,
                isActiveUserAdmin = isActiveUserAdmin,
                isSubmittingAction = isSubmittingAction,
                onRetryLoadCard = onRetryLoadCard,
                onEditCardClick = onEditCardClick,
                onChangeRoleClick = onChangeRoleClick,
                onRemoveOrLeaveClick = onRemoveOrLeaveClick,
            )
        }
    }
}

@Composable
internal fun MemberCardSheetContent(
    sheetState: MemberSheetUiState,
    isActiveUserAdmin: Boolean,
    isSubmittingAction: Boolean,
    onRetryLoadCard: () -> Unit,
    onEditCardClick: () -> Unit,
    onChangeRoleClick: () -> Unit,
    onRemoveOrLeaveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val member = sheetState.member
    val canEditCard = isActiveUserAdmin
    val canChangeRole = isActiveUserAdmin
    val canRemoveOrLeave = isActiveUserAdmin || member.isCurrentUser
    val hasAnyAction = canEditCard || canChangeRole || canRemoveOrLeave

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            UserAvatar(
                name = member.name,
                pictureUrl = member.pictureUrl,
                size = 44.dp,
                backgroundColor = SurfaceDark,
                borderWidth = 1.dp,
                borderColor = PrimaryGreen.copy(alpha = 0.50f),
                textSize = 14.sp,
                textColor = PrimaryGreen,
            )

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = member.name,
                    style = TextStyle(
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 22.sp,
                        lineHeight = 22.sp,
                        color = TextPrimary,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )

                MemberRoleBadge(
                    role = member.role,
                    memberSurfaceBackground = SurfaceDark,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (!sheetState.isLoadingCard && sheetState.card?.calibrated == false) {
            MemberUncalibratedBanner()
            Spacer(modifier = Modifier.height(16.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            when {
                sheetState.isLoadingCard -> {
                    PlayerCardSkeleton()
                }

                sheetState.cardErrorMessage != null -> {
                    MemberCardLoadErrorBox(
                        message = sheetState.cardErrorMessage.asString(),
                        onRetry = onRetryLoadCard,
                    )
                }

                sheetState.card != null -> {
                    PlayerCard(
                        card = sheetState.card,
                        size = PlayerCardSize.FINAL_MEDIUM,
                    )
                }
            }
        }

        if (hasAnyAction) {
            Spacer(modifier = Modifier.height(20.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (canEditCard) {
                    MemberSheetActionButton(
                        label = stringResource(R.string.members_sheet_action_edit_card),
                        textColor = PrimaryGreen,
                        borderColor = PrimaryGreen,
                        fontWeight = FontWeight.SemiBold,
                        enabled = !isSubmittingAction && !sheetState.isLoadingCard && sheetState.card != null,
                        onClick = onEditCardClick,
                    )
                }

                if (canChangeRole) {
                    val roleActionLabelResId = if (member.role == GroupRole.ADMIN) {
                        R.string.members_sheet_action_remove_admin
                    } else {
                        R.string.members_sheet_action_make_admin
                    }
                    MemberSheetActionButton(
                        label = stringResource(roleActionLabelResId),
                        textColor = TextPrimary,
                        borderColor = BorderSubtle,
                        fontWeight = FontWeight.Medium,
                        enabled = !isSubmittingAction,
                        onClick = onChangeRoleClick,
                    )
                }

                if (canRemoveOrLeave) {
                    val removeActionLabelResId = if (member.isCurrentUser) {
                        R.string.members_sheet_action_leave_group
                    } else {
                        R.string.members_sheet_action_remove_from_group
                    }
                    MemberSheetActionButton(
                        label = stringResource(removeActionLabelResId),
                        textColor = DangerRed,
                        borderColor = DangerRed.copy(alpha = 0.50f),
                        fontWeight = FontWeight.Medium,
                        enabled = !isSubmittingAction,
                        onClick = onRemoveOrLeaveClick,
                    )
                }
            }
        }
    }
}

private object MemberCardSkeletonDefaults {
    const val PULSE_MIN_ALPHA = 0.45f
    const val PULSE_MAX_ALPHA = 1f
    const val PULSE_DURATION_MS = 900
    const val ATTRIBUTE_ROWS = 3
}

@Composable
private fun MemberUncalibratedBanner(
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(WarningAmber.copy(alpha = 0.15f))
            .border(width = 1.dp, color = WarningAmber.copy(alpha = 0.30f), shape = shape)
            .padding(13.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_warning_triangle),
            contentDescription = null,
            tint = WarningAmber,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp),
        )
        Text(
            text = stringResource(R.string.members_sheet_uncalibrated_warning),
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = WarningAmber,
            ),
        )
    }
}

@Composable
private fun PlayerCardSkeleton(
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "member_card_skeleton")
    val pulseAlpha by transition.animateFloat(
        initialValue = MemberCardSkeletonDefaults.PULSE_MIN_ALPHA,
        targetValue = MemberCardSkeletonDefaults.PULSE_MAX_ALPHA,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = MemberCardSkeletonDefaults.PULSE_DURATION_MS,
                easing = FastOutSlowInEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "skeleton_pulse_alpha",
    )

    val cardShape = RoundedCornerShape(PlayerCardSize.FINAL_MEDIUM.cornerRadius)
    val strongBlockColor = BorderSubtle.copy(alpha = pulseAlpha)
    val softBlockColor = BorderSubtle.copy(alpha = 0.70f * pulseAlpha)
    val dividerColor = BorderSubtle.copy(alpha = 0.50f * pulseAlpha)

    Column(
        modifier = modifier
            .width(PlayerCardSize.FINAL_MEDIUM.defaultWidth)
            .height(PlayerCardSize.FINAL_MEDIUM.defaultHeight)
            .clip(cardShape)
            .background(SurfaceDark)
            .border(
                width = 1.dp,
                color = BorderSubtle.copy(alpha = 0.60f),
                shape = cardShape,
            )
            .padding(PlayerCardSize.FINAL_MEDIUM.contentPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 28.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(strongBlockColor),
                )
                Box(
                    modifier = Modifier
                        .size(width = 44.dp, height = 12.dp)
                        .clip(CircleShape)
                        .background(strongBlockColor),
                )
            }

            Box(
                modifier = Modifier
                    .size(width = 30.dp, height = 36.dp)
                    .clip(RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
                    .background(strongBlockColor),
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(softBlockColor),
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(width = 100.dp, height = 14.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(strongBlockColor),
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(dividerColor),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                repeat(MemberCardSkeletonDefaults.ATTRIBUTE_ROWS) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(12.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(softBlockColor),
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(12.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(softBlockColor),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberCardLoadErrorBox(
    message: String,
    onRetry: () -> Unit,
) {
    val cardShape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(SurfaceDark)
            .border(width = 1.dp, color = BorderSubtle, shape = cardShape)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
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
        OutlinedButton(
            onClick = onRetry,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(width = 1.dp, color = BorderSubtle),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Text(
                text = stringResource(R.string.home_button_retry),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                ),
            )
        }
    }
}

@Composable
private fun MemberSheetActionButton(
    label: String,
    textColor: Color,
    borderColor: Color,
    fontWeight: FontWeight,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(width = 1.dp, color = borderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = textColor,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = textColor.copy(alpha = 0.50f),
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = fontWeight,
                fontSize = 15.sp,
                lineHeight = 20.sp,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Confirmation dialog for changing a member's role or removing/leaving a group,
 * following the project's shared BasicAlertDialog styling.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberConfirmationAlertDialog(
    dialogState: MemberConfirmationDialogState,
    isSubmitting: Boolean,
    errorMessage: UiText?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val dialogShape = RoundedCornerShape(16.dp)
    val isDestructive = when (dialogState) {
        is MemberConfirmationDialogState.ChangeRole -> dialogState.targetRole != GroupRole.ADMIN
        is MemberConfirmationDialogState.RemoveOrLeave -> true
    }

    val titleText = when (dialogState) {
        is MemberConfirmationDialogState.ChangeRole -> when {
            dialogState.targetRole == GroupRole.ADMIN -> {
                stringResource(R.string.members_dialog_promote_title, dialogState.member.name)
            }
            dialogState.member.isCurrentUser -> {
                stringResource(R.string.members_dialog_demote_self_title)
            }
            else -> {
                stringResource(R.string.members_dialog_demote_other_title, dialogState.member.name)
            }
        }
        is MemberConfirmationDialogState.RemoveOrLeave -> if (dialogState.isLeavingSelf) {
            stringResource(R.string.members_dialog_leave_title)
        } else {
            stringResource(R.string.members_dialog_remove_title, dialogState.member.name)
        }
    }

    val bodyText = when (dialogState) {
        is MemberConfirmationDialogState.ChangeRole -> when {
            dialogState.targetRole == GroupRole.ADMIN -> {
                stringResource(R.string.members_dialog_promote_body)
            }
            dialogState.member.isCurrentUser -> {
                stringResource(R.string.members_dialog_demote_self_body)
            }
            else -> {
                stringResource(R.string.members_dialog_demote_other_body)
            }
        }
        is MemberConfirmationDialogState.RemoveOrLeave -> if (dialogState.isLeavingSelf) {
            stringResource(R.string.members_dialog_leave_body)
        } else {
            stringResource(R.string.members_dialog_remove_body)
        }
    }

    val confirmText = when (dialogState) {
        is MemberConfirmationDialogState.ChangeRole -> when {
            dialogState.targetRole == GroupRole.ADMIN -> stringResource(
                if (isSubmitting) R.string.members_dialog_role_saving else R.string.members_dialog_promote_confirm,
            )
            dialogState.member.isCurrentUser -> stringResource(
                if (isSubmitting) R.string.members_dialog_role_saving else R.string.members_dialog_demote_self_confirm,
            )
            else -> stringResource(
                if (isSubmitting) R.string.members_dialog_role_removing else R.string.members_dialog_demote_other_confirm,
            )
        }
        is MemberConfirmationDialogState.RemoveOrLeave -> if (dialogState.isLeavingSelf) {
            stringResource(
                if (isSubmitting) R.string.members_dialog_leave_submitting else R.string.members_dialog_leave_confirm,
            )
        } else {
            stringResource(
                if (isSubmitting) R.string.members_dialog_remove_submitting else R.string.members_dialog_remove_confirm,
            )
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
                    text = titleText,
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
                text = bodyText,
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
                    verticalAlignment = Alignment.Top,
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
                            text = stringResource(R.string.match_detail_dialog_back),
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
                            containerColor = if (isDestructive) DangerRed else PrimaryGreen,
                            contentColor = if (isDestructive) TextPrimary else OnPrimaryDark,
                            disabledContainerColor = if (isDestructive) {
                                DangerRed.copy(alpha = 0.55f)
                            } else {
                                PrimaryGreen.copy(alpha = 0.55f)
                            },
                            disabledContentColor = if (isDestructive) TextPrimary else OnPrimaryDark,
                        ),
                        contentPadding = PaddingValues(horizontal = 15.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = confirmText,
                            style = TextStyle(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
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
internal fun MemberRoleBadge(
    role: GroupRole,
    memberSurfaceBackground: Color,
    modifier: Modifier = Modifier,
) {
    val isAdmin = role == GroupRole.ADMIN
    val badgeShape = RoundedCornerShape(6.dp)
    val backgroundColor = if (isAdmin) GoldCardLight.copy(alpha = 0.10f) else memberSurfaceBackground
    val borderColor = if (isAdmin) GoldCardLight.copy(alpha = 0.40f) else BorderSubtle
    val textColor = if (isAdmin) GoldCardLight else TextMuted
    val fontWeight = if (isAdmin) FontWeight.SemiBold else FontWeight.Medium
    val labelResId = if (isAdmin) R.string.home_group_role_admin else R.string.home_group_role_member

    Box(
        modifier = modifier
            .clip(badgeShape)
            .background(backgroundColor)
            .border(width = 1.dp, color = borderColor, shape = badgeShape)
            .padding(horizontal = 9.dp, vertical = 3.dp),
    ) {
        Text(
            text = stringResource(labelResId),
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = fontWeight,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                color = textColor,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
            maxLines = 1,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A2D24)
@Composable
private fun MemberCardSheetAdminPreview() {
    BabaLegendsTheme {
        MemberCardSheetContent(
            sheetState = MemberSheetUiState(
                member = MemberRowUiModel(
                    userId = "u-bruno",
                    name = "Bruno Costa",
                    pictureUrl = null,
                    role = GroupRole.MEMBER,
                    overall = 66,
                    calibrated = true,
                    isCurrentUser = false,
                ),
                isLoadingCard = false,
                card = CardResponseDto(
                    userId = "u-bruno",
                    name = "Bruno Costa",
                    pictureUrl = null,
                    overall = 66,
                    pace = 70,
                    shooting = 62,
                    passing = 68,
                    dribbling = 71,
                    defending = 55,
                    physicality = 70,
                    calibrated = true,
                ),
            ),
            isActiveUserAdmin = true,
            isSubmittingAction = false,
            onRetryLoadCard = {},
            onEditCardClick = {},
            onChangeRoleClick = {},
            onRemoveOrLeaveClick = {},
            modifier = Modifier.background(SurfaceHigh),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A2D24)
@Composable
private fun MemberCardSheetNonAdminSelfPreview() {
    BabaLegendsTheme {
        MemberCardSheetContent(
            sheetState = MemberSheetUiState(
                member = MemberRowUiModel(
                    userId = "u-bruno",
                    name = "Bruno Costa",
                    pictureUrl = null,
                    role = GroupRole.MEMBER,
                    overall = 66,
                    calibrated = true,
                    isCurrentUser = true,
                ),
                isLoadingCard = false,
                card = CardResponseDto(
                    userId = "u-bruno",
                    name = "Bruno Costa",
                    pictureUrl = null,
                    overall = 66,
                    pace = 70,
                    shooting = 62,
                    passing = 68,
                    dribbling = 71,
                    defending = 55,
                    physicality = 70,
                    calibrated = true,
                ),
            ),
            isActiveUserAdmin = false,
            isSubmittingAction = false,
            onRetryLoadCard = {},
            onEditCardClick = {},
            onChangeRoleClick = {},
            onRemoveOrLeaveClick = {},
            modifier = Modifier.background(SurfaceHigh),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A2D24)
@Composable
private fun MemberCardSheetLoadingPreview() {
    BabaLegendsTheme {
        MemberCardSheetContent(
            sheetState = MemberSheetUiState(
                member = MemberRowUiModel(
                    userId = "u-bruno",
                    name = "Bruno Costa",
                    pictureUrl = null,
                    role = GroupRole.MEMBER,
                    overall = 66,
                    calibrated = true,
                    isCurrentUser = false,
                ),
                isLoadingCard = true,
                card = null,
            ),
            isActiveUserAdmin = true,
            isSubmittingAction = false,
            onRetryLoadCard = {},
            onEditCardClick = {},
            onChangeRoleClick = {},
            onRemoveOrLeaveClick = {},
            modifier = Modifier.background(SurfaceHigh),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A2D24)
@Composable
private fun MemberCardSheetUncalibratedPreview() {
    BabaLegendsTheme {
        MemberCardSheetContent(
            sheetState = MemberSheetUiState(
                member = MemberRowUiModel(
                    userId = "u-henrique",
                    name = "Henrique Alves",
                    pictureUrl = null,
                    role = GroupRole.MEMBER,
                    overall = 50,
                    calibrated = false,
                    isCurrentUser = false,
                ),
                isLoadingCard = false,
                card = CardResponseDto(
                    userId = "u-henrique",
                    name = "Henrique Alves",
                    pictureUrl = null,
                    overall = 50,
                    pace = 50,
                    shooting = 50,
                    passing = 50,
                    dribbling = 50,
                    defending = 50,
                    physicality = 50,
                    calibrated = false,
                ),
            ),
            isActiveUserAdmin = true,
            isSubmittingAction = false,
            onRetryLoadCard = {},
            onEditCardClick = {},
            onChangeRoleClick = {},
            onRemoveOrLeaveClick = {},
            modifier = Modifier.background(SurfaceHigh),
        )
    }
}
