package com.babalegends.feature.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.babalegends.R
import com.babalegends.core.theme.BabaLegendsTheme
import com.babalegends.core.theme.BackgroundDark
import com.babalegends.core.theme.BarlowCondensedFontFamily
import com.babalegends.core.theme.BorderSubtle
import com.babalegends.core.theme.DangerRed
import com.babalegends.core.theme.InfoBlue
import com.babalegends.core.theme.InterFontFamily
import com.babalegends.core.theme.OnPrimaryDark
import com.babalegends.core.theme.PrimaryGreen
import com.babalegends.core.theme.SurfaceDark
import com.babalegends.core.theme.SurfaceHigh
import com.babalegends.core.theme.TextMuted
import com.babalegends.core.theme.TextPrimary
import com.babalegends.core.theme.WarningAmber
import com.babalegends.core.ui.BabaLegendsBottomBar
import com.babalegends.core.ui.BabaLegendsTab
import com.babalegends.core.ui.ChangeAttendanceBottomSheet
import com.babalegends.core.ui.CreateGroupBottomSheet
import com.babalegends.core.ui.GroupOptionUiModel
import com.babalegends.core.ui.GroupSelectorBottomSheet
import com.babalegends.core.ui.GroupTopBar
import com.babalegends.core.ui.MatchCountdown
import com.babalegends.core.ui.UserAvatar
import com.babalegends.core.ui.asString
import com.babalegends.data.dto.AttendanceStatus
import com.babalegends.data.dto.GroupRole
import com.babalegends.data.dto.MatchStatus

private const val MAX_VISIBLE_CONFIRMED_AVATARS = 5

@Composable
fun HomeScreen(
    onNavigateToGroupSettings: (String) -> Unit = {},
    onNavigateToMatches: () -> Unit = {},
    onNavigateToMembers: () -> Unit = {},
    onNavigateToMyCard: () -> Unit = {},
    onNavigateToMatchDetail: (String) -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeContent(
        uiState = uiState,
        onRetry = viewModel::loadHomeData,
        onOpenGroupSelector = viewModel::openGroupSelectorSheet,
        onDismissGroupSelector = viewModel::dismissGroupSelectorSheet,
        onSelectGroup = viewModel::selectActiveGroup,
        onOpenGroupSettings = {
            viewModel.dismissGroupSelectorSheet()
            uiState.activeGroupId?.let(onNavigateToGroupSettings)
        },
        onOpenCreateGroup = viewModel::openCreateGroupSheet,
        onDismissCreateGroup = viewModel::dismissCreateGroupSheet,
        onCreateGroupNameChange = viewModel::updateCreateGroupName,
        onCreateGroupAllowSchedulingChange = viewModel::updateCreateGroupAllowMemberScheduling,
        onSubmitCreateGroup = viewModel::submitCreateGroup,
        onRespondGoing = { viewModel.respondToNextMatch(AttendanceStatus.CONFIRMED) },
        onRespondNotGoing = { viewModel.respondToNextMatch(AttendanceStatus.DECLINED) },
        onOpenAttendanceSheet = viewModel::openAttendanceSheet,
        onDismissAttendanceSheet = viewModel::dismissAttendanceSheet,
        onSelectSheetStatus = viewModel::selectSheetAttendanceStatus,
        onConfirmSheetChange = viewModel::confirmSheetAttendanceChange,
        onNavigateToMatches = onNavigateToMatches,
        onNavigateToMembers = onNavigateToMembers,
        onNavigateToMyCard = onNavigateToMyCard,
        onNavigateToMatchDetail = onNavigateToMatchDetail,
        onNavigateToProfile = onNavigateToProfile,
        onLogout = viewModel::logoutUser,
    )
}

@Composable
fun HomeContent(
    uiState: HomeUiState,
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
    onRespondGoing: () -> Unit,
    onRespondNotGoing: () -> Unit,
    onOpenAttendanceSheet: () -> Unit,
    onDismissAttendanceSheet: () -> Unit,
    onSelectSheetStatus: (AttendanceStatus) -> Unit,
    onConfirmSheetChange: () -> Unit,
    onNavigateToMatches: () -> Unit,
    onNavigateToMyCard: () -> Unit,
    onNavigateToMatchDetail: (String) -> Unit,
    onNavigateToProfile: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToMembers: () -> Unit = {},
) {
    val showBottomBar = !uiState.isLoading && uiState.errorMessage == null && uiState.activeGroupId != null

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
                HomeErrorState(
                    message = uiState.errorMessage.asString(),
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
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            top = 12.dp,
                            bottom = if (showBottomBar) 104.dp else 24.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    HomeHeader(
                        groupName = uiState.activeGroupName,
                        userFirstName = uiState.userFirstName,
                        userFullName = uiState.userFullName,
                        userPictureUrl = uiState.userPictureUrl,
                        userRole = uiState.activeGroupRole,
                        isLoggingOut = uiState.isLoggingOut,
                        onGroupSelectorClick = onOpenGroupSelector,
                        onProfileClick = onNavigateToProfile,
                        onLogout = onLogout,
                    )

                    if (uiState.activeGroupId == null) {
                        EmptyGroupsState(onCreateGroupClick = onOpenCreateGroup)
                    } else if (uiState.isSwitchingGroup) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 64.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = PrimaryGreen)
                        }
                    } else {
                        val nextMatch = uiState.nextMatch
                        if (nextMatch != null) {
                            NextMatchHighlightCard(
                                match = nextMatch,
                                isSubmittingAttendance = uiState.isSubmittingAttendance,
                                attendanceErrorMessage = uiState.attendanceErrorMessage?.asString(),
                                onRespondGoing = onRespondGoing,
                                onRespondNotGoing = onRespondNotGoing,
                                onOpenAttendanceSheet = onOpenAttendanceSheet,
                            )

                            WhoIsGoingSection(
                                match = nextMatch,
                                onViewMatchClick = { onNavigateToMatchDetail(nextMatch.id) },
                            )
                        } else {
                            NoScheduledMatchCard()
                        }

                        RecentMatchesSection(
                            recentMatches = uiState.recentMatches,
                            onViewAllClick = onNavigateToMatches,
                            onMatchClick = onNavigateToMatchDetail,
                        )
                    }
                }
            }
        }

        if (showBottomBar) {
            BabaLegendsBottomBar(
                selectedTab = BabaLegendsTab.HOME,
                onSelectTab = { tab ->
                    when (tab) {
                        BabaLegendsTab.MATCHES -> onNavigateToMatches()
                        BabaLegendsTab.MEMBERS -> onNavigateToMembers()
                        BabaLegendsTab.CARD -> onNavigateToMyCard()
                        BabaLegendsTab.HOME -> Unit
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }

    val activeNextMatch = uiState.nextMatch
    if (uiState.isAttendanceSheetVisible && activeNextMatch != null) {
        ChangeAttendanceBottomSheet(
            scheduleLabel = activeNextMatch.scheduleLabel,
            currentStatus = activeNextMatch.myStatus,
            selectedStatus = uiState.sheetSelectedStatus,
            isSubmitting = uiState.isSubmittingAttendance,
            errorMessage = uiState.attendanceErrorMessage,
            onSelectStatus = onSelectSheetStatus,
            onConfirm = onConfirmSheetChange,
            onDismiss = onDismissAttendanceSheet,
        )
    }

    if (uiState.isGroupSelectorSheetVisible && uiState.groups.isNotEmpty()) {
        GroupSelectorBottomSheet(
            groups = uiState.groups,
            activeGroupId = uiState.activeGroupId,
            activeGroupRole = uiState.activeGroupRole,
            onSelectGroup = onSelectGroup,
            onOpenGroupSettings = onOpenGroupSettings,
            onCreateGroup = onOpenCreateGroup,
            onDismiss = onDismissGroupSelector,
        )
    }

    if (uiState.isCreateGroupSheetVisible) {
        CreateGroupBottomSheet(
            name = uiState.createGroupName,
            allowMemberScheduling = uiState.createGroupAllowMemberScheduling,
            nameError = uiState.createGroupNameError,
            generalError = uiState.createGroupGeneralError,
            isSubmitting = uiState.isCreatingGroup,
            onNameChange = onCreateGroupNameChange,
            onAllowMemberSchedulingChange = onCreateGroupAllowSchedulingChange,
            onConfirm = onSubmitCreateGroup,
            onDismiss = onDismissCreateGroup,
        )
    }
}

@Composable
private fun HomeHeader(
    groupName: String?,
    userFirstName: String,
    userFullName: String,
    userPictureUrl: String?,
    userRole: GroupRole?,
    isLoggingOut: Boolean,
    onGroupSelectorClick: () -> Unit,
    onProfileClick: () -> Unit,
    onLogout: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        GroupTopBar(
            groupName = groupName,
            userFullName = userFullName,
            userPictureUrl = userPictureUrl,
            userRole = userRole,
            isLoggingOut = isLoggingOut,
            onGroupSelectorClick = onGroupSelectorClick,
            onProfileClick = onProfileClick,
            onLogout = onLogout,
        )

        Text(
            text = stringResource(R.string.home_greeting_title, userFirstName),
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
    }
}

@Composable
private fun NextMatchHighlightCard(
    match: HomeNextMatchUiModel,
    isSubmittingAttendance: Boolean,
    attendanceErrorMessage: String?,
    onRespondGoing: () -> Unit,
    onRespondNotGoing: () -> Unit,
    onOpenAttendanceSheet: () -> Unit,
) {
    val isConfirmed = match.myStatus == AttendanceStatus.CONFIRMED
    val cardShape = RoundedCornerShape(16.dp)
    val cardBorderColor = if (isConfirmed) PrimaryGreen else BorderSubtle
    val cardBackgroundModifier = if (isConfirmed) {
        Modifier
            .background(SurfaceDark, cardShape)
            .background(
                brush = Brush.verticalGradient(
                    0.0f to PrimaryGreen.copy(alpha = 0.06f),
                    0.6f to Color.Transparent,
                ),
                shape = cardShape,
            )
    } else {
        Modifier.background(SurfaceDark, cardShape)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .then(cardBackgroundModifier)
            .border(width = 1.dp, color = cardBorderColor, shape = cardShape)
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.home_next_match_title),
                style = TextStyle(
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 24.sp,
                    color = TextPrimary,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
            )

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(InfoBlue.copy(alpha = 0.10f))
                    .border(width = 1.dp, color = InfoBlue.copy(alpha = 0.30f), shape = CircleShape)
                    .padding(horizontal = 11.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(InfoBlue),
                )
                Text(
                    text = stringResource(R.string.home_match_status_scheduled),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = InfoBlue,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = match.scheduleLabel,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = TextPrimary,
            ),
        )

        Spacer(modifier = Modifier.height(4.dp))

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_map_pin),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = match.location,
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = TextMuted,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_clock),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = countdownText(match.countdown),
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

        Spacer(modifier = Modifier.height(10.dp))

        VacancyProgressBar(
            confirmedCount = match.confirmedCount,
            slots = match.slots,
        )

        if (attendanceErrorMessage != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(DangerRed.copy(alpha = 0.12f))
                    .border(1.dp, DangerRed.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(
                    text = attendanceErrorMessage,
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

        Spacer(modifier = Modifier.height(12.dp))

        when (match.myStatus) {
            AttendanceStatus.PENDING -> {
                PendingAttendanceActions(
                    isSubmitting = isSubmittingAttendance,
                    onGoingClick = onRespondGoing,
                    onNotGoingClick = onRespondNotGoing,
                )
            }

            AttendanceStatus.CONFIRMED -> {
                AttendanceStatusStrip(
                    iconResId = R.drawable.ic_check_circle,
                    title = stringResource(R.string.home_status_going_title),
                    subtitle = match.myRespondedAtLabel?.let { formatted ->
                        stringResource(R.string.home_status_going_subtitle, formatted)
                    } ?: stringResource(R.string.home_status_going_subtitle_no_date),
                    containerColor = PrimaryGreen.copy(alpha = 0.10f),
                    borderColor = PrimaryGreen.copy(alpha = 0.40f),
                    changeButtonBorderColor = PrimaryGreen.copy(alpha = 0.60f),
                    changeButtonTextColor = PrimaryGreen,
                    onChangeClick = onOpenAttendanceSheet,
                )
            }

            AttendanceStatus.DECLINED -> {
                AttendanceStatusStrip(
                    iconResId = R.drawable.ic_close_circle,
                    title = stringResource(R.string.home_status_not_going_title),
                    subtitle = match.myRespondedAtLabel?.let { formatted ->
                        stringResource(R.string.home_status_not_going_subtitle, formatted)
                    } ?: stringResource(R.string.home_status_not_going_subtitle_no_date),
                    containerColor = SurfaceHigh,
                    borderColor = BorderSubtle,
                    changeButtonBorderColor = BorderSubtle,
                    changeButtonTextColor = TextMuted,
                    onChangeClick = onOpenAttendanceSheet,
                )
            }
        }
    }
}

@Composable
private fun VacancyProgressBar(
    confirmedCount: Int,
    slots: Int,
) {
    val missingPlayers = (slots - confirmedCount).coerceAtLeast(0)
    val fillFraction = if (slots > 0) {
        (confirmedCount.toFloat() / slots.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.home_confirmed_progress, confirmedCount, slots),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = TextPrimary,
                ),
            )
            Text(
                text = when (missingPlayers) {
                    0 -> stringResource(R.string.home_missing_players_none)
                    1 -> stringResource(R.string.home_missing_players_one)
                    else -> stringResource(R.string.home_missing_players_many, missingPlayers)
                },
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = TextMuted,
                ),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(BackgroundDark),
        ) {
            if (fillFraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fillFraction)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(PrimaryGreen),
                )
            }
        }
    }
}

@Composable
private fun PendingAttendanceActions(
    isSubmitting: Boolean,
    onGoingClick: () -> Unit,
    onNotGoingClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Button(
            onClick = onGoingClick,
            enabled = !isSubmitting,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryGreen,
                contentColor = OnPrimaryDark,
                disabledContainerColor = PrimaryGreen.copy(alpha = 0.55f),
                disabledContentColor = OnPrimaryDark,
            ),
            contentPadding = PaddingValues(horizontal = 12.dp),
            modifier = Modifier
                .weight(1f)
                .height(40.dp),
        ) {
            Text(
                text = stringResource(R.string.home_action_going),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                ),
            )
        }

        OutlinedButton(
            onClick = onNotGoingClick,
            enabled = !isSubmitting,
            shape = RoundedCornerShape(12.dp),
            border = ButtonDefaults.outlinedButtonBorder(enabled = !isSubmitting).copy(
                width = 1.dp,
                brush = SolidColor(BorderSubtle),
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.Transparent,
                contentColor = TextPrimary,
                disabledContentColor = TextMuted,
            ),
            contentPadding = PaddingValues(horizontal = 12.dp),
            modifier = Modifier
                .weight(1f)
                .height(40.dp),
        ) {
            Text(
                text = stringResource(R.string.home_action_not_going),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                ),
            )
        }
    }
}

@Composable
private fun AttendanceStatusStrip(
    iconResId: Int,
    title: String,
    subtitle: String,
    containerColor: Color,
    borderColor: Color,
    changeButtonBorderColor: Color,
    changeButtonTextColor: Color,
    onChangeClick: () -> Unit,
) {
    val stripShape = RoundedCornerShape(12.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(stripShape)
            .background(containerColor)
            .border(width = 1.dp, color = borderColor, shape = stripShape)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(iconResId),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )

            Column {
                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        color = TextPrimary,
                    ),
                )
                Text(
                    text = subtitle,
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

        Box(
            modifier = Modifier
                .height(36.dp)
                .clip(CircleShape)
                .border(width = 1.dp, color = changeButtonBorderColor, shape = CircleShape)
                .clickable(role = Role.Button, onClick = onChangeClick)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.home_action_change_attendance),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    lineHeight = 19.5.sp,
                    color = changeButtonTextColor,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
            )
        }
    }
}

@Composable
private fun NoScheduledMatchCard() {
    val cardShape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(SurfaceDark)
            .border(width = 1.dp, color = BorderSubtle, shape = cardShape)
            .padding(horizontal = 17.dp, vertical = 33.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_calendar_empty),
            contentDescription = null,
            modifier = Modifier
                .padding(bottom = 4.dp)
                .size(32.dp),
        )
        Text(
            text = stringResource(R.string.home_empty_match_title),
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
            text = stringResource(R.string.home_empty_match_subtitle),
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = TextMuted,
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 260.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WhoIsGoingSection(
    match: HomeNextMatchUiModel,
    onViewMatchClick: () -> Unit,
) {
    val visibleAttendees = match.confirmedAttendees.take(MAX_VISIBLE_CONFIRMED_AVATARS)
    val overflowCount = (match.confirmedAttendees.size - MAX_VISIBLE_CONFIRMED_AVATARS).coerceAtLeast(0)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.home_who_is_going_title),
                style = TextStyle(
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 24.sp,
                    color = TextPrimary,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
            )
            Text(
                text = stringResource(R.string.home_action_view_match),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = PrimaryGreen,
                ),
                modifier = Modifier.clickable(role = Role.Button, onClick = onViewMatchClick),
            )
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatusCountChip(
                text = stringResource(R.string.home_chip_confirmed, match.confirmedCount),
                color = PrimaryGreen,
            )
            StatusCountChip(
                text = stringResource(R.string.home_chip_pending, match.pendingCount),
                color = WarningAmber,
            )
            StatusCountChip(
                text = stringResource(R.string.home_chip_declined, match.declinedCount),
                color = DangerRed,
            )
        }

        if (visibleAttendees.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy((-8).dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                visibleAttendees.forEach { attendee ->
                    UserAvatar(
                        name = attendee.name,
                        pictureUrl = attendee.pictureUrl,
                        size = 36.dp,
                        backgroundColor = SurfaceHigh,
                        borderWidth = 2.dp,
                        borderColor = if (attendee.isCurrentUser) PrimaryGreen else BackgroundDark,
                        textSize = 12.sp,
                        modifier = if (attendee.isCurrentUser) Modifier.zIndex(1f) else Modifier,
                    )
                }

                if (overflowCount > 0) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(SurfaceDark)
                            .border(width = 2.dp, color = BackgroundDark, shape = CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.home_extra_confirmed_count, overflowCount),
                            style = TextStyle(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = TextMuted,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusCountChip(
    text: String,
    color: Color,
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = color,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )
    }
}

@Composable
private fun RecentMatchesSection(
    recentMatches: List<HomeRecentMatchUiModel>,
    onViewAllClick: () -> Unit,
    onMatchClick: (String) -> Unit,
) {
    val cardShape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.home_recent_matches_title),
                style = TextStyle(
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 24.sp,
                    color = TextPrimary,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
            )
            Text(
                text = stringResource(R.string.home_action_view_all_matches),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = PrimaryGreen,
                ),
                modifier = Modifier.clickable(role = Role.Button, onClick = onViewAllClick),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(SurfaceDark)
                .border(width = 1.dp, color = BorderSubtle, shape = cardShape),
        ) {
            if (recentMatches.isEmpty()) {
                Text(
                    text = stringResource(R.string.home_recent_matches_empty),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = TextMuted,
                    ),
                    modifier = Modifier.padding(16.dp),
                )
            } else {
                recentMatches.forEachIndexed { index, match ->
                    if (index > 0) {
                        HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
                    }
                    RecentMatchRow(
                        match = match,
                        onClick = { onMatchClick(match.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentMatchRow(
    match: HomeRecentMatchUiModel,
    onClick: () -> Unit,
) {
    val (statusLabelResId, statusColor) = when (match.status) {
        MatchStatus.COMPLETED -> R.string.home_match_status_completed to PrimaryGreen
        MatchStatus.CANCELLED -> R.string.home_match_status_cancelled to DangerRed
        MatchStatus.SCHEDULED -> R.string.home_match_status_scheduled to InfoBlue
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = match.scheduleLabel,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = TextPrimary,
            ),
        )

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(statusColor.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    text = stringResource(statusLabelResId),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        color = statusColor,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                )
            }
            Text(
                text = stringResource(
                    R.string.home_recent_match_confirmed_ratio,
                    match.confirmedCount,
                    match.slots,
                ),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    color = TextMuted,
                ),
            )
        }
    }
}

@Composable
private fun EmptyGroupsState(
    onCreateGroupClick: () -> Unit,
) {
    val cardShape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(SurfaceDark)
                .border(width = 1.dp, color = BorderSubtle, shape = cardShape)
                .padding(25.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(SurfaceHigh),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_empty_groups),
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.home_empty_groups_title),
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
                modifier = Modifier.padding(horizontal = 8.dp),
            )

            Spacer(modifier = Modifier.height(24.dp))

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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_plus),
                        contentDescription = null,
                        tint = OnPrimaryDark,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = stringResource(R.string.home_empty_groups_action_create),
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            lineHeight = 22.5.sp,
                        ),
                    )
                }
            }
        }

        Text(
            text = stringResource(R.string.home_empty_groups_member_hint),
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = TextMuted,
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 10.dp),
        )
    }
}

@Composable
private fun HomeErrorState(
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

@Composable
private fun countdownText(countdown: MatchCountdown): String = when (countdown) {
    MatchCountdown.AlreadyReached -> stringResource(R.string.home_countdown_now)
    is MatchCountdown.DaysAndHours -> stringResource(
        R.string.home_countdown_days_hours,
        dayUnitText(countdown.days),
        hourUnitText(countdown.hours),
    )

    is MatchCountdown.DaysOnly -> stringResource(
        R.string.home_countdown_single_unit,
        dayUnitText(countdown.days),
    )

    is MatchCountdown.HoursAndMinutes -> stringResource(
        R.string.home_countdown_days_hours,
        hourUnitText(countdown.hours),
        minuteUnitText(countdown.minutes),
    )

    is MatchCountdown.HoursOnly -> stringResource(
        R.string.home_countdown_single_unit,
        hourUnitText(countdown.hours),
    )

    is MatchCountdown.MinutesOnly -> stringResource(
        R.string.home_countdown_single_unit,
        minuteUnitText(countdown.minutes),
    )
}

@Composable
private fun dayUnitText(days: Int): String = if (days == 1) {
    stringResource(R.string.home_unit_day_one)
} else {
    stringResource(R.string.home_unit_day_many, days)
}

@Composable
private fun hourUnitText(hours: Int): String = if (hours == 1) {
    stringResource(R.string.home_unit_hour_one)
} else {
    stringResource(R.string.home_unit_hour_many, hours)
}

@Composable
private fun minuteUnitText(minutes: Int): String = if (minutes == 1) {
    stringResource(R.string.home_unit_minute_one)
} else {
    stringResource(R.string.home_unit_minute_many, minutes)
}

private fun sampleHomeState(
    myStatus: AttendanceStatus,
    hasNextMatch: Boolean = true,
): HomeUiState {
    val sampleConfirmedAttendees = buildList {
        if (myStatus == AttendanceStatus.CONFIRMED) {
            add(HomeAttendeeUiModel("u1", "Eduardo Lima", null, isCurrentUser = true))
        }
        add(HomeAttendeeUiModel("u2", "Ana Silva", null, isCurrentUser = false))
        add(HomeAttendeeUiModel("u3", "Carlos Souza", null, isCurrentUser = false))
        add(HomeAttendeeUiModel("u4", "Gabriel Santos", null, isCurrentUser = false))
        add(HomeAttendeeUiModel("u5", "Bruno Costa", null, isCurrentUser = false))
        add(HomeAttendeeUiModel("u6", "Felipe Rocha", null, isCurrentUser = false))
        add(HomeAttendeeUiModel("u7", "Henrique Alves", null, isCurrentUser = false))
        if (myStatus == AttendanceStatus.CONFIRMED) {
            add(HomeAttendeeUiModel("u8", "Diego Martins", null, isCurrentUser = false))
        }
    }

    return HomeUiState(
        isLoading = false,
        userFirstName = "Eduardo",
        userFullName = "Eduardo Lima",
        groups = listOf(
            GroupOptionUiModel("g1", "Pelada de Quinta", GroupRole.ADMIN, allowMemberScheduling = false),
            GroupOptionUiModel("g2", "Racha da Firma", GroupRole.MEMBER, allowMemberScheduling = false),
        ),
        activeGroupId = "g1",
        activeGroupName = "Pelada de Quinta",
        activeGroupRole = GroupRole.ADMIN,
        nextMatch = if (hasNextMatch) {
            HomeNextMatchUiModel(
                id = "m1",
                scheduleLabel = "Quinta, 26 Nov · 20:00",
                location = "Society Gol de Placa",
                countdown = MatchCountdown.DaysAndHours(days = 2, hours = 4),
                confirmedCount = if (myStatus == AttendanceStatus.CONFIRMED) 8 else 7,
                slots = 10,
                pendingCount = if (myStatus == AttendanceStatus.PENDING) 2 else 1,
                declinedCount = if (myStatus == AttendanceStatus.DECLINED) 2 else 1,
                myStatus = myStatus,
                myRespondedAtLabel = if (myStatus == AttendanceStatus.PENDING) null else "22/11, 14:30",
                confirmedAttendees = sampleConfirmedAttendees,
            )
        } else {
            null
        },
        recentMatches = listOf(
            HomeRecentMatchUiModel("r1", "Quinta, 17 Out · 20:00", MatchStatus.COMPLETED, 10, 10),
            HomeRecentMatchUiModel("r2", "Quinta, 10 Out · 20:00", MatchStatus.COMPLETED, 10, 10),
            HomeRecentMatchUiModel("r3", "Quinta, 03 Out · 20:00", MatchStatus.CANCELLED, 6, 10),
        ),
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, showSystemUi = true)
@Composable
private fun HomePendingPreview() {
    BabaLegendsTheme {
        HomeContentPreviewWrapper(uiState = sampleHomeState(myStatus = AttendanceStatus.PENDING))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, showSystemUi = true)
@Composable
private fun HomeConfirmedPreview() {
    BabaLegendsTheme {
        HomeContentPreviewWrapper(uiState = sampleHomeState(myStatus = AttendanceStatus.CONFIRMED))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, showSystemUi = true)
@Composable
private fun HomeDeclinedPreview() {
    BabaLegendsTheme {
        HomeContentPreviewWrapper(uiState = sampleHomeState(myStatus = AttendanceStatus.DECLINED))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, showSystemUi = true)
@Composable
private fun HomeEmptyMatchPreview() {
    BabaLegendsTheme {
        HomeContentPreviewWrapper(
            uiState = sampleHomeState(myStatus = AttendanceStatus.PENDING, hasNextMatch = false),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, showSystemUi = true)
@Composable
private fun HomeEmptyGroupsPreview() {
    BabaLegendsTheme {
        HomeContentPreviewWrapper(
            uiState = HomeUiState(
                isLoading = false,
                userFirstName = "Eduardo",
                userFullName = "Eduardo Lima",
                groups = emptyList(),
                activeGroupId = null,
                activeGroupName = null,
            ),
        )
    }
}

@Composable
private fun HomeContentPreviewWrapper(uiState: HomeUiState) {
    HomeContent(
        uiState = uiState,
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
        onRespondGoing = {},
        onRespondNotGoing = {},
        onOpenAttendanceSheet = {},
        onDismissAttendanceSheet = {},
        onSelectSheetStatus = {},
        onConfirmSheetChange = {},
        onNavigateToMatches = {},
        onNavigateToMyCard = {},
        onNavigateToMatchDetail = {},
        onNavigateToProfile = {},
        onLogout = {},
    )
}
