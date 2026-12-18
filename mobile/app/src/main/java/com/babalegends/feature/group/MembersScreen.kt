package com.babalegends.feature.group

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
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
import com.babalegends.core.theme.BronzeBadge
import com.babalegends.core.theme.DangerRed
import com.babalegends.core.theme.GoldCardLight
import com.babalegends.core.theme.InterFontFamily
import com.babalegends.core.theme.LegendaryCyan
import com.babalegends.core.theme.LegendaryPurple
import com.babalegends.core.theme.OnPrimaryDark
import com.babalegends.core.theme.PrimaryGreen
import com.babalegends.core.theme.SilverCardBorder
import com.babalegends.core.theme.SurfaceDark
import com.babalegends.core.theme.SurfaceHigh
import com.babalegends.core.theme.TextMuted
import com.babalegends.core.theme.TextPrimary
import com.babalegends.core.theme.WarningAmber
import com.babalegends.core.ui.BabaLegendsBottomBar
import com.babalegends.core.ui.BabaLegendsTab
import com.babalegends.core.ui.CardTier
import com.babalegends.core.ui.CreateGroupBottomSheet
import com.babalegends.core.ui.GroupContextUiState
import com.babalegends.core.ui.GroupOptionUiModel
import com.babalegends.core.ui.GroupSelectorBottomSheet
import com.babalegends.core.ui.GroupTopBar
import com.babalegends.core.ui.UserAvatar
import com.babalegends.core.ui.asString
import com.babalegends.data.dto.GroupRole
import com.babalegends.data.dto.VoteCategory

private object MembersDefaults {
    const val OVERALL_NUMBER_FEATURES = "tnum"
}

@Composable
fun MembersScreen(
    onNavigateToGroupSettings: (String) -> Unit = {},
    onNavigateHome: () -> Unit = {},
    onNavigateToMatches: () -> Unit = {},
    onNavigateToMyCard: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    viewModel: MembersViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MembersContent(
        uiState = uiState,
        onRetry = viewModel::loadMembersData,
        onOpenGroupSelector = viewModel::openGroupSelectorSheet,
        onDismissGroupSelector = viewModel::dismissGroupSelectorSheet,
        onSelectGroup = viewModel::selectActiveGroup,
        onOpenGroupSettings = {
            viewModel.dismissGroupSelectorSheet()
            uiState.groupContext.activeGroupId?.let(onNavigateToGroupSettings)
        },
        onOpenCreateGroup = viewModel::openCreateGroupSheet,
        onDismissCreateGroup = viewModel::dismissCreateGroupSheet,
        onCreateGroupNameChange = viewModel::updateCreateGroupName,
        onCreateGroupAllowSchedulingChange = viewModel::updateCreateGroupAllowMemberScheduling,
        onSubmitCreateGroup = viewModel::submitCreateGroup,
        onAddMemberClick = viewModel::openAddMemberSheet,
        onAddMemberEmailChange = viewModel::updateAddMemberEmail,
        onSubmitAddMember = viewModel::submitAddMember,
        onDismissAddMemberSheet = viewModel::dismissAddMemberSheet,
        onMemberClick = viewModel::openMemberCardSheet,
        onDismissMemberSheet = viewModel::dismissMemberCardSheet,
        onRetryLoadMemberCard = viewModel::retryLoadMemberCard,
        onEditMemberCardClick = viewModel::enterEditCardMode,
        onCancelEditMemberCard = viewModel::cancelEditCardMode,
        onSelectEditCardTab = viewModel::selectEditCardTab,
        onEditAttributeSliderChange = viewModel::updateEditAttributeFromSlider,
        onEditAttributeTextChange = viewModel::updateEditAttributeFromText,
        onEditOverallSliderChange = viewModel::updateEditOverallFromSlider,
        onEditOverallTextChange = viewModel::updateEditOverallFromText,
        onSaveEditMemberCard = viewModel::saveMemberCardChanges,
        onRequestChangeRole = viewModel::openChangeRoleDialog,
        onRequestRemoveOrLeave = viewModel::openRemoveOrLeaveDialog,
        onDismissConfirmationDialog = viewModel::dismissConfirmationDialog,
        onConfirmDialogAction = viewModel::confirmDialogAction,
        onNavigateToProfile = onNavigateToProfile,
        onSelectTab = { tab ->
            when (tab) {
                BabaLegendsTab.HOME -> onNavigateHome()
                BabaLegendsTab.MATCHES -> onNavigateToMatches()
                BabaLegendsTab.CARD -> onNavigateToMyCard()
                BabaLegendsTab.MEMBERS -> Unit
            }
        },
        onLogout = viewModel::logoutUser,
    )
}

@Composable
fun MembersContent(
    uiState: MembersUiState,
    onRetry: () -> Unit,
    onOpenGroupSelector: () -> Unit,
    onDismissGroupSelector: () -> Unit,
    onSelectGroup: (String) -> Unit,
    onOpenGroupSettings: () -> Unit,
    onOpenCreateGroup: () -> Unit,
    onDismissCreateGroup: () -> Unit,
    onCreateGroupNameChange: (String) -> Unit,
    onCreateGroupAllowSchedulingChange: (Boolean) -> Unit,
    onSubmitCreateGroup: () -> Unit,
    onAddMemberClick: () -> Unit,
    onAddMemberEmailChange: (String) -> Unit,
    onSubmitAddMember: () -> Unit,
    onDismissAddMemberSheet: () -> Unit,
    onMemberClick: (MemberRowUiModel) -> Unit,
    onDismissMemberSheet: () -> Unit,
    onRetryLoadMemberCard: () -> Unit,
    onEditMemberCardClick: () -> Unit,
    onCancelEditMemberCard: () -> Unit,
    onSelectEditCardTab: (CardEditTab) -> Unit,
    onEditAttributeSliderChange: (VoteCategory, Int) -> Unit,
    onEditAttributeTextChange: (VoteCategory, String) -> Unit,
    onEditOverallSliderChange: (Int) -> Unit,
    onEditOverallTextChange: (String) -> Unit,
    onSaveEditMemberCard: () -> Unit,
    onRequestChangeRole: () -> Unit,
    onRequestRemoveOrLeave: () -> Unit,
    onDismissConfirmationDialog: () -> Unit,
    onConfirmDialogAction: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onSelectTab: (BabaLegendsTab) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val groupContext = uiState.groupContext
    val showBottomBar = !uiState.isLoading && uiState.errorMessage == null && groupContext.activeGroupId != null

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark),
    ) {
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = PrimaryGreen)
                }
            }

            uiState.errorMessage != null -> {
                MembersErrorState(
                    message = uiState.errorMessage.asString(),
                    onRetry = onRetry,
                    onLogout = onLogout,
                    isLoggingOut = groupContext.isLoggingOut,
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = if (showBottomBar) 112.dp else 24.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item(key = "top_bar_and_header") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            GroupTopBar(
                                groupName = groupContext.activeGroupName,
                                userFullName = groupContext.userFullName,
                                userPictureUrl = groupContext.userPictureUrl,
                                userRole = groupContext.activeGroupRole,
                                isLoggingOut = groupContext.isLoggingOut,
                                onGroupSelectorClick = onOpenGroupSelector,
                                onProfileClick = onNavigateToProfile,
                                onLogout = onLogout,
                            )

                            if (groupContext.activeGroupId != null) {
                                MembersHeader(
                                    memberCount = uiState.members.size,
                                    showAddButton = uiState.isActiveUserAdmin && !groupContext.isSwitchingGroup && !uiState.isNotFound,
                                    onAddMemberClick = onAddMemberClick,
                                )
                            } else {
                                NoGroupsMembersPlaceholder(onCreateGroupClick = onOpenCreateGroup)
                            }
                        }
                    }

                    if (groupContext.activeGroupId != null) {
                        when {
                            groupContext.isSwitchingGroup -> {
                                item(key = "switching_group") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 64.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        CircularProgressIndicator(color = PrimaryGreen)
                                    }
                                }
                            }

                            uiState.isNotFound -> {
                                item(key = "not_found") {
                                    MembersNotFoundPlaceholder()
                                }
                            }

                            else -> {
                                items(
                                    items = uiState.members,
                                    key = { it.userId },
                                ) { member ->
                                    MemberRowCard(
                                        member = member,
                                        onClick = { onMemberClick(member) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showBottomBar) {
            BabaLegendsBottomBar(
                selectedTab = BabaLegendsTab.MEMBERS,
                onSelectTab = onSelectTab,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }

    val addMemberSheet = uiState.addMemberSheet
    if (addMemberSheet != null) {
        AddMemberBottomSheet(
            sheetState = addMemberSheet,
            onEmailChange = onAddMemberEmailChange,
            onSubmit = onSubmitAddMember,
            onDismiss = onDismissAddMemberSheet,
        )
    }

    val selectedSheet = uiState.selectedMemberSheet
    if (selectedSheet != null) {
        MemberCardBottomSheet(
            sheetState = selectedSheet,
            isActiveUserAdmin = uiState.isActiveUserAdmin,
            isSubmittingAction = uiState.isSubmittingAction,
            onRetryLoadCard = onRetryLoadMemberCard,
            onEditCardClick = onEditMemberCardClick,
            onCancelEditCard = onCancelEditMemberCard,
            onSelectEditTab = onSelectEditCardTab,
            onEditAttributeSliderChange = onEditAttributeSliderChange,
            onEditAttributeTextChange = onEditAttributeTextChange,
            onEditOverallSliderChange = onEditOverallSliderChange,
            onEditOverallTextChange = onEditOverallTextChange,
            onSaveEditCard = onSaveEditMemberCard,
            onChangeRoleClick = onRequestChangeRole,
            onRemoveOrLeaveClick = onRequestRemoveOrLeave,
            onDismiss = onDismissMemberSheet,
        )
    }

    val dialogState = uiState.confirmationDialog
    if (dialogState != null) {
        MemberConfirmationAlertDialog(
            dialogState = dialogState,
            isSubmitting = uiState.isSubmittingAction,
            errorMessage = uiState.actionErrorMessage,
            onDismiss = onDismissConfirmationDialog,
            onConfirm = onConfirmDialogAction,
        )
    }

    if (groupContext.isGroupSelectorSheetVisible && groupContext.groups.isNotEmpty()) {
        GroupSelectorBottomSheet(
            groups = groupContext.groups,
            activeGroupId = groupContext.activeGroupId,
            activeGroupRole = groupContext.activeGroupRole,
            onSelectGroup = onSelectGroup,
            onOpenGroupSettings = onOpenGroupSettings,
            onCreateGroup = onOpenCreateGroup,
            onDismiss = onDismissGroupSelector,
        )
    }

    if (groupContext.isCreateGroupSheetVisible) {
        CreateGroupBottomSheet(
            name = groupContext.createGroupName,
            allowMemberScheduling = groupContext.createGroupAllowMemberScheduling,
            nameError = groupContext.createGroupNameError,
            generalError = groupContext.createGroupGeneralError,
            isSubmitting = groupContext.isCreatingGroup,
            onNameChange = onCreateGroupNameChange,
            onAllowMemberSchedulingChange = onCreateGroupAllowSchedulingChange,
            onConfirm = onSubmitCreateGroup,
            onDismiss = onDismissCreateGroup,
        )
    }
}

@Composable
private fun MembersHeader(
    memberCount: Int,
    showAddButton: Boolean,
    onAddMemberClick: () -> Unit,
) {
    val countLabel = if (memberCount == 1) {
        stringResource(R.string.members_count_one)
    } else {
        stringResource(R.string.members_count_many, memberCount)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.members_title),
                style = TextStyle(
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    lineHeight = 34.sp,
                    letterSpacing = (-0.75).sp,
                    color = TextPrimary,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
            )

            if (showAddButton) {
                Button(
                    onClick = onAddMemberClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryGreen,
                        contentColor = OnPrimaryDark,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier.height(40.dp),
                ) {
                    Text(
                        text = stringResource(R.string.members_action_add),
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }

        Text(
            text = countLabel,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = TextMuted,
            ),
        )
    }
}

@Composable
private fun MemberRowCard(
    member: MemberRowUiModel,
    onClick: () -> Unit,
) {
    val cardShape = RoundedCornerShape(16.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 72.dp)
            .clip(cardShape)
            .background(SurfaceDark)
            .border(width = 1.dp, color = BorderSubtle, shape = cardShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            UserAvatar(
                name = member.name,
                pictureUrl = member.pictureUrl,
                size = 44.dp,
                backgroundColor = SurfaceHigh,
                borderWidth = 1.dp,
                borderColor = PrimaryGreen.copy(alpha = 0.50f),
                textSize = 14.sp,
                textColor = PrimaryGreen,
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = member.name,
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                        color = TextPrimary,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MemberRoleBadge(
                        role = member.role,
                        memberSurfaceBackground = SurfaceHigh,
                    )

                    if (!member.calibrated) {
                        UncalibratedBadge()
                    }
                }
            }
        }

        MemberOverallBadge(overall = member.overall)
    }
}

@Composable
private fun UncalibratedBadge() {
    val badgeShape = RoundedCornerShape(6.dp)
    Box(
        modifier = Modifier
            .clip(badgeShape)
            .background(WarningAmber.copy(alpha = 0.15f))
            .border(width = 1.dp, color = WarningAmber.copy(alpha = 0.40f), shape = badgeShape)
            .padding(horizontal = 9.dp, vertical = 3.dp),
    ) {
        Text(
            text = stringResource(R.string.members_badge_uncalibrated),
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                color = WarningAmber,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun MemberOverallBadge(
    overall: Int,
) {
    val tier = CardTier.fromOverall(overall)
    val badgeShape = RoundedCornerShape(8.dp)
    val (backgroundColor, borderColor, textColor) = when (tier) {
        CardTier.BRONZE -> Triple(
            BronzeBadge.copy(alpha = 0.15f),
            BronzeBadge.copy(alpha = 0.50f),
            BronzeBadge,
        )
        CardTier.SILVER -> Triple(
            SilverCardBorder.copy(alpha = 0.10f),
            SilverCardBorder.copy(alpha = 0.35f),
            SilverCardBorder,
        )
        CardTier.GOLD -> Triple(
            GoldCardLight.copy(alpha = 0.10f),
            GoldCardLight.copy(alpha = 0.40f),
            GoldCardLight,
        )
        CardTier.LEGENDARY -> Triple(
            LegendaryPurple.copy(alpha = 0.15f),
            LegendaryCyan.copy(alpha = 0.40f),
            LegendaryCyan,
        )
    }

    Box(
        modifier = Modifier
            .width(44.dp)
            .height(32.dp)
            .clip(badgeShape)
            .background(backgroundColor)
            .border(width = 1.dp, color = borderColor, shape = badgeShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = overall.toString(),
            style = TextStyle(
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 18.sp,
                color = textColor,
                fontFeatureSettings = MembersDefaults.OVERALL_NUMBER_FEATURES,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun MembersNotFoundPlaceholder() {
    val cardShape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(SurfaceDark)
            .border(width = 1.dp, color = BorderSubtle, shape = cardShape)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.members_not_found_title),
            style = TextStyle(
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 26.sp,
                color = TextPrimary,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
            textAlign = TextAlign.Center,
        )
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
        )
    }
}

@Composable
private fun NoGroupsMembersPlaceholder(
    onCreateGroupClick: () -> Unit,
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
    ) {
        Text(
            text = stringResource(R.string.home_empty_groups_title),
            style = TextStyle(
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 28.sp,
                color = TextPrimary,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.home_empty_groups_subtitle),
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = TextMuted,
            ),
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onCreateGroupClick,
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
                text = stringResource(R.string.home_empty_groups_action_create),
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
private fun MembersErrorState(
    message: String,
    onRetry: () -> Unit,
    onLogout: () -> Unit,
    isLoggingOut: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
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
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = onLogout,
            enabled = !isLoggingOut,
            shape = RoundedCornerShape(12.dp),
            border = ButtonDefaults.outlinedButtonBorder(enabled = !isLoggingOut).copy(
                brush = SolidColor(BorderSubtle),
            ),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextMuted),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Text(
                text = stringResource(R.string.home_button_logout),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                ),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, heightDp = 960)
@Composable
private fun MembersContentAdminPreview() {
    BabaLegendsTheme {
        MembersContent(
            uiState = MembersUiState(
                isLoading = false,
                groupContext = GroupContextUiState(
                    userId = "u-1",
                    userFullName = "Eduardo Lima",
                    groups = listOf(
                        GroupOptionUiModel(
                            id = "g-1",
                            name = "Pelada de Quinta",
                            myRole = GroupRole.ADMIN,
                        ),
                    ),
                    activeGroupId = "g-1",
                    activeGroupName = "Pelada de Quinta",
                    activeGroupRole = GroupRole.ADMIN,
                ),
                members = listOf(
                    MemberRowUiModel("u-1", "Eduardo Lima", null, GroupRole.ADMIN, 82, true, true),
                    MemberRowUiModel("u-2", "Ana Silva", null, GroupRole.ADMIN, 77, true, false),
                    MemberRowUiModel("u-3", "Igor Pereira", null, GroupRole.MEMBER, 71, true, false),
                    MemberRowUiModel("u-4", "Carlos Souza", null, GroupRole.MEMBER, 70, true, false),
                    MemberRowUiModel("u-5", "Gabriel Santos", null, GroupRole.MEMBER, 67, true, false),
                    MemberRowUiModel("u-6", "Bruno Costa", null, GroupRole.MEMBER, 66, true, false),
                    MemberRowUiModel("u-7", "Diego Almeida", null, GroupRole.MEMBER, 56, true, false),
                    MemberRowUiModel("u-8", "Henrique Alves", null, GroupRole.MEMBER, 50, false, false),
                ),
            ),
            onRetry = {},
            onOpenGroupSelector = {},
            onDismissGroupSelector = {},
            onSelectGroup = {},
            onOpenGroupSettings = {},
            onOpenCreateGroup = {},
            onDismissCreateGroup = {},
            onCreateGroupNameChange = {},
            onCreateGroupAllowSchedulingChange = {},
            onSubmitCreateGroup = {},
            onAddMemberClick = {},
            onAddMemberEmailChange = {},
            onSubmitAddMember = {},
            onDismissAddMemberSheet = {},
            onMemberClick = {},
            onDismissMemberSheet = {},
            onRetryLoadMemberCard = {},
            onEditMemberCardClick = {},
            onCancelEditMemberCard = {},
            onSelectEditCardTab = {},
            onEditAttributeSliderChange = { _, _ -> },
            onEditAttributeTextChange = { _, _ -> },
            onEditOverallSliderChange = {},
            onEditOverallTextChange = {},
            onSaveEditMemberCard = {},
            onRequestChangeRole = {},
            onRequestRemoveOrLeave = {},
            onDismissConfirmationDialog = {},
            onConfirmDialogAction = {},
            onNavigateToProfile = {},
            onSelectTab = {},
            onLogout = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, heightDp = 640)
@Composable
private fun MembersContentMemberPreview() {
    BabaLegendsTheme {
        MembersContent(
            uiState = MembersUiState(
                isLoading = false,
                groupContext = GroupContextUiState(
                    userId = "u-3",
                    userFullName = "Igor Pereira",
                    groups = listOf(
                        GroupOptionUiModel(
                            id = "g-1",
                            name = "Pelada de Quinta",
                            myRole = GroupRole.MEMBER,
                        ),
                    ),
                    activeGroupId = "g-1",
                    activeGroupName = "Pelada de Quinta",
                    activeGroupRole = GroupRole.MEMBER,
                ),
                members = listOf(
                    MemberRowUiModel("u-1", "Eduardo Lima", null, GroupRole.ADMIN, 82, true, false),
                    MemberRowUiModel("u-3", "Igor Pereira", null, GroupRole.MEMBER, 71, true, true),
                    MemberRowUiModel("u-8", "Henrique Alves", null, GroupRole.MEMBER, 50, false, false),
                ),
            ),
            onRetry = {},
            onOpenGroupSelector = {},
            onDismissGroupSelector = {},
            onSelectGroup = {},
            onOpenGroupSettings = {},
            onOpenCreateGroup = {},
            onDismissCreateGroup = {},
            onCreateGroupNameChange = {},
            onCreateGroupAllowSchedulingChange = {},
            onSubmitCreateGroup = {},
            onAddMemberClick = {},
            onAddMemberEmailChange = {},
            onSubmitAddMember = {},
            onDismissAddMemberSheet = {},
            onMemberClick = {},
            onDismissMemberSheet = {},
            onRetryLoadMemberCard = {},
            onEditMemberCardClick = {},
            onCancelEditMemberCard = {},
            onSelectEditCardTab = {},
            onEditAttributeSliderChange = { _, _ -> },
            onEditAttributeTextChange = { _, _ -> },
            onEditOverallSliderChange = {},
            onEditOverallTextChange = {},
            onSaveEditMemberCard = {},
            onRequestChangeRole = {},
            onRequestRemoveOrLeave = {},
            onDismissConfirmationDialog = {},
            onConfirmDialogAction = {},
            onNavigateToProfile = {},
            onSelectTab = {},
            onLogout = {},
        )
    }
}
