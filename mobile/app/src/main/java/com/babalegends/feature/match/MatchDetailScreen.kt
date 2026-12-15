package com.babalegends.feature.match

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.babalegends.R
import com.babalegends.core.theme.BabaLegendsTheme
import com.babalegends.core.theme.BackgroundDark
import com.babalegends.core.theme.BarlowCondensedFontFamily
import com.babalegends.core.theme.BorderSubtle
import com.babalegends.core.theme.DangerRed
import com.babalegends.core.theme.GoldHighlight
import com.babalegends.core.theme.InfoBlue
import com.babalegends.core.theme.InterFontFamily
import com.babalegends.core.theme.OnPrimaryDark
import com.babalegends.core.theme.PrimaryGreen
import com.babalegends.core.theme.SurfaceDark
import com.babalegends.core.theme.SurfaceHigh
import com.babalegends.core.theme.TeamARose
import com.babalegends.core.theme.TeamBBlue
import com.babalegends.core.theme.TextMuted
import com.babalegends.core.theme.TextPrimary
import com.babalegends.core.theme.TextSubtle
import com.babalegends.core.theme.WarningAmber
import com.babalegends.core.ui.ChangeAttendanceBottomSheet
import com.babalegends.core.ui.MatchStatusPill
import com.babalegends.core.ui.UiText
import com.babalegends.core.ui.UserAvatar
import com.babalegends.core.ui.asString
import com.babalegends.data.dto.AttendanceStatus
import com.babalegends.data.dto.MatchStatus

@Composable
fun MatchDetailScreen(
    matchId: String,
    onBack: () -> Unit,
    onEditMatchClick: (String) -> Unit = {},
    onRevealTeamsClick: (String) -> Unit = {},
    onViewTeamsClick: (String) -> Unit = {},
    onVoteClick: (String) -> Unit = {},
    viewModel: MatchDetailViewModel = hiltViewModel<MatchDetailViewModel, MatchDetailViewModel.Factory>(
        creationCallback = { factory -> factory.create(matchId) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MatchDetailContent(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::loadMatchDetail,
        onEditMatchClick = { onEditMatchClick(matchId) },
        onRespondGoing = { viewModel.respondToAttendance(AttendanceStatus.CONFIRMED) },
        onRespondNotGoing = { viewModel.respondToAttendance(AttendanceStatus.DECLINED) },
        onOpenAttendanceSheet = viewModel::openAttendanceSheet,
        onDismissAttendanceSheet = viewModel::dismissAttendanceSheet,
        onSelectSheetStatus = viewModel::selectSheetAttendanceStatus,
        onConfirmSheetChange = viewModel::confirmSheetAttendanceChange,
        onSelectTeamCount = viewModel::selectTeamCount,
        onDrawTeamsClick = viewModel::onDrawTeamsClick,
        onRevealTeamsClick = {
            if (uiState.isCurrentUserConfirmedInTeams) {
                onRevealTeamsClick(matchId)
            } else {
                onViewTeamsClick(matchId)
            }
        },
        onViewTeamsClick = { onViewTeamsClick(matchId) },
        onOpenDeleteTeamsDialog = viewModel::openDeleteTeamsDialog,
        onOpenCompleteMatchDialog = viewModel::openCompleteMatchDialog,
        onOpenCancelMatchDialog = viewModel::openCancelMatchDialog,
        onDismissConfirmationDialog = viewModel::dismissConfirmationDialog,
        onConfirmDialogAction = viewModel::confirmDialogAction,
        onVoteClick = { onVoteClick(matchId) },
    )
}

@Composable
fun MatchDetailContent(
    uiState: MatchDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onEditMatchClick: () -> Unit,
    onRespondGoing: () -> Unit,
    onRespondNotGoing: () -> Unit,
    onOpenAttendanceSheet: () -> Unit,
    onDismissAttendanceSheet: () -> Unit,
    onSelectSheetStatus: (AttendanceStatus) -> Unit,
    onConfirmSheetChange: () -> Unit,
    onSelectTeamCount: (Int) -> Unit,
    onDrawTeamsClick: () -> Unit,
    onRevealTeamsClick: () -> Unit,
    onViewTeamsClick: () -> Unit,
    onOpenDeleteTeamsDialog: () -> Unit,
    onOpenCompleteMatchDialog: () -> Unit,
    onOpenCancelMatchDialog: () -> Unit,
    onDismissConfirmationDialog: () -> Unit,
    onConfirmDialogAction: () -> Unit,
    onVoteClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val showEditAction = !uiState.isLoading &&
        !uiState.isNotFound &&
        uiState.errorMessage == null &&
        uiState.canManageMatch

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        MatchDetailTopBar(
            showEditAction = showEditAction,
            onBack = onBack,
            onEditMatchClick = onEditMatchClick,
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

            uiState.isNotFound -> {
                MatchDetailNotFoundState(onBack = onBack)
            }

            uiState.errorMessage != null -> {
                MatchDetailErrorState(
                    message = uiState.errorMessage.asString(),
                    onRetry = onRetry,
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    val votingBanner = uiState.votingBanner
                    if (votingBanner != null) {
                        item(key = "voting_banner") {
                            MatchVotingBannerCard(
                                banner = votingBanner,
                                onVoteClick = onVoteClick,
                            )
                        }
                    }

                    item(key = "header_card") {
                        MatchHeaderCard(
                            scheduleLabel = uiState.fullScheduleLabel,
                            status = uiState.status,
                            location = uiState.location,
                        )
                    }

                    if (uiState.status == MatchStatus.SCHEDULED && !uiState.isPastMatchTime) {
                        item(key = "your_attendance") {
                            YourAttendanceCard(
                                myStatus = uiState.myStatus,
                                myRespondedAtLabel = uiState.myRespondedAtLabel,
                                isMatchFull = uiState.isMatchFull,
                                isSubmitting = uiState.isSubmittingAttendance,
                                errorMessage = uiState.attendanceErrorMessage?.asString(),
                                onRespondGoing = onRespondGoing,
                                onRespondNotGoing = onRespondNotGoing,
                                onOpenAttendanceSheet = onOpenAttendanceSheet,
                            )
                        }
                    }

                    if (uiState.showTeamDrawPanel) {
                        item(key = "team_draw_panel") {
                            TeamDrawPanelCard(
                                confirmedCount = uiState.confirmedCount,
                                selectedTeamCount = uiState.selectedTeamCount,
                                maxTeamCount = uiState.maxTeamCount,
                                isPastMatchTime = uiState.isPastMatchTime,
                                isDrawAvailable = uiState.isDrawAvailable,
                                hasDrawnTeams = uiState.teams.isNotEmpty(),
                                isDrawing = uiState.isDrawingTeams,
                                errorMessage = uiState.drawErrorMessage?.asString(),
                                onSelectTeamCount = onSelectTeamCount,
                                onDrawTeamsClick = onDrawTeamsClick,
                            )
                        }
                    }

                    if (uiState.status == MatchStatus.SCHEDULED && uiState.teams.isNotEmpty()) {
                        item(key = "drawn_teams_summary") {
                            DrawnTeamsSummaryCard(
                                teams = uiState.teams,
                                isAdmin = uiState.isAdmin,
                                showMemberViewTeamsInsteadOfReveal = uiState.showMemberViewTeamsInsteadOfReveal,
                                canDeleteTeams = uiState.canDeleteTeams,
                                onRevealTeamsClick = onRevealTeamsClick,
                                onViewTeamsClick = onViewTeamsClick,
                                onDeleteTeamsClick = onOpenDeleteTeamsDialog,
                            )
                        }
                    }

                    if (uiState.status == MatchStatus.COMPLETED && uiState.teams.isNotEmpty()) {
                        item(key = "completed_drawn_teams") {
                            CompletedDrawnTeamsSection(teams = uiState.teams)
                        }
                    }

                    if (uiState.canManageMatch) {
                        item(key = "admin_match_actions") {
                            AdminMatchActionsRow(
                                onCompleteClick = onOpenCompleteMatchDialog,
                                onCancelClick = onOpenCancelMatchDialog,
                            )
                        }
                    }

                    item(key = "attendances_section") {
                        MatchAttendancesSection(
                            confirmedCount = uiState.confirmedCount,
                            slots = uiState.slots,
                            attendees = uiState.attendees,
                        )
                    }
                }
            }
        }
    }

    if (uiState.isAttendanceSheetVisible && !uiState.isPastMatchTime) {
        ChangeAttendanceBottomSheet(
            scheduleLabel = uiState.shortScheduleLabel,
            currentStatus = uiState.myStatus,
            selectedStatus = uiState.sheetSelectedStatus,
            isSubmitting = uiState.isSubmittingAttendance,
            errorMessage = uiState.attendanceErrorMessage,
            onSelectStatus = onSelectSheetStatus,
            onConfirm = onConfirmSheetChange,
            onDismiss = onDismissAttendanceSheet,
        )
    }

    val confirmationAction = uiState.activeConfirmationAction
    if (confirmationAction != null) {
        MatchConfirmationAlertDialog(
            action = confirmationAction,
            isSubmitting = uiState.isSubmittingConfirmation,
            errorMessage = uiState.confirmationErrorMessage,
            onDismiss = onDismissConfirmationDialog,
            onConfirm = onConfirmDialogAction,
        )
    }
}

@Composable
private fun MatchDetailTopBar(
    showEditAction: Boolean,
    onBack: () -> Unit,
    onEditMatchClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = stringResource(R.string.match_detail_action_back),
                        onClick = onBack,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_left),
                    contentDescription = stringResource(R.string.match_detail_action_back),
                    tint = TextPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }

            Text(
                text = stringResource(R.string.match_detail_title),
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

        if (showEditAction) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = stringResource(R.string.match_detail_action_edit),
                        onClick = onEditMatchClick,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_edit),
                    contentDescription = stringResource(R.string.match_detail_action_edit),
                    tint = TextPrimary,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@Composable
private fun MatchVotingBannerCard(
    banner: MatchVotingBannerUiModel,
    onVoteClick: () -> Unit,
) {
    val cardShape = RoundedCornerShape(16.dp)
    val isOpenToVote = banner is MatchVotingBannerUiModel.OpenToVote
    val accentColor = if (isOpenToVote) InfoBlue else PrimaryGreen
    val borderColor = if (isOpenToVote) InfoBlue else PrimaryGreen.copy(alpha = 0.6f)
    val backgroundColor = accentColor.copy(alpha = 0.08f)

    val titleText = when (banner) {
        is MatchVotingBannerUiModel.OpenToVote -> if (banner.remainingHours < 1L) {
            stringResource(R.string.match_detail_voting_open_less_than_hour)
        } else {
            stringResource(R.string.match_detail_voting_open_hours, banner.remainingHours.toInt())
        }
        MatchVotingBannerUiModel.AlreadyVoted -> stringResource(R.string.match_detail_voting_already_voted_title)
    }

    val subtitleText = when (banner) {
        is MatchVotingBannerUiModel.OpenToVote -> stringResource(R.string.match_detail_voting_open_subtitle)
        MatchVotingBannerUiModel.AlreadyVoted -> stringResource(R.string.match_detail_voting_already_voted_subtitle)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(backgroundColor)
            .border(width = 1.dp, color = borderColor, shape = cardShape)
            .padding(17.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(
                    if (isOpenToVote) R.drawable.ic_info_circle else R.drawable.ic_check_circle_outline,
                ),
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = titleText,
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    color = TextPrimary,
                ),
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = subtitleText,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = TextMuted,
            ),
        )

        if (isOpenToVote) {
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onVoteClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryGreen,
                    contentColor = OnPrimaryDark,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
            ) {
                Text(
                    text = stringResource(R.string.match_detail_voting_action_rate),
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

@Composable
private fun MatchHeaderCard(
    scheduleLabel: String,
    status: MatchStatus,
    location: String,
) {
    val cardShape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(SurfaceDark)
            .border(width = 1.dp, color = BorderSubtle, shape = cardShape)
            .padding(17.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = scheduleLabel,
            style = TextStyle(
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 28.sp,
                color = TextPrimary,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )

        MatchStatusPill(
            status = status,
            showDetailStyle = true,
        )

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
                text = location,
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = TextMuted,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun YourAttendanceCard(
    myStatus: AttendanceStatus,
    myRespondedAtLabel: String?,
    isMatchFull: Boolean,
    isSubmitting: Boolean,
    errorMessage: String?,
    onRespondGoing: () -> Unit,
    onRespondNotGoing: () -> Unit,
    onOpenAttendanceSheet: () -> Unit,
) {
    val isConfirmed = myStatus == AttendanceStatus.CONFIRMED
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
            .padding(17.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.match_detail_your_attendance_title),
                style = TextStyle(
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 24.sp,
                    color = TextPrimary,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
            )

            if (myStatus == AttendanceStatus.PENDING) {
                val subtitleResId = if (isMatchFull) {
                    R.string.match_detail_your_attendance_full_subtitle
                } else {
                    R.string.match_detail_your_attendance_pending_subtitle
                }
                Text(
                    text = stringResource(subtitleResId),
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

        if (errorMessage != null) {
            InlineErrorBanner(message = errorMessage)
        }

        when (myStatus) {
            AttendanceStatus.PENDING -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Button(
                        onClick = onRespondGoing,
                        enabled = !isMatchFull && !isSubmitting,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryGreen,
                            contentColor = OnPrimaryDark,
                            disabledContainerColor = SurfaceHigh,
                            disabledContentColor = TextSubtle,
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
                        onClick = onRespondNotGoing,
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

            AttendanceStatus.CONFIRMED -> {
                AttendanceStatusStrip(
                    iconResId = R.drawable.ic_check_circle,
                    title = stringResource(R.string.home_status_going_title),
                    subtitle = myRespondedAtLabel?.let { formatted ->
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
                    subtitle = myRespondedAtLabel?.let { formatted ->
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
private fun TeamDrawPanelCard(
    confirmedCount: Int,
    selectedTeamCount: Int,
    maxTeamCount: Int,
    isPastMatchTime: Boolean,
    isDrawAvailable: Boolean,
    hasDrawnTeams: Boolean,
    isDrawing: Boolean,
    errorMessage: String?,
    onSelectTeamCount: (Int) -> Unit,
    onDrawTeamsClick: () -> Unit,
) {
    val cardShape = RoundedCornerShape(16.dp)
    val segmentShape = RoundedCornerShape(12.dp)
    val teamOptions = listOf(2, 3, 4)

    val rulesText = when {
        maxTeamCount < 2 -> stringResource(R.string.match_detail_draw_rules_under_min)
        maxTeamCount == 2 -> stringResource(R.string.match_detail_draw_rules_two_only, confirmedCount)
        else -> stringResource(R.string.match_detail_draw_rules_up_to, confirmedCount, maxTeamCount)
    }

    val unavailableReason = when {
        isPastMatchTime -> stringResource(R.string.match_detail_draw_unavailable_past)
        maxTeamCount < 2 -> if (confirmedCount == 1) {
            stringResource(R.string.match_detail_draw_unavailable_count_one)
        } else {
            stringResource(R.string.match_detail_draw_unavailable_count_many, confirmedCount)
        }
        else -> null
    }

    val buttonLabel = when {
        isDrawing -> stringResource(R.string.match_detail_action_drawing_teams)
        isDrawAvailable && hasDrawnTeams -> stringResource(R.string.match_detail_action_redraw_teams)
        else -> stringResource(R.string.match_detail_action_draw_teams)
    }

    val captionText = when {
        isPastMatchTime -> stringResource(R.string.match_detail_draw_caption_past)
        !isDrawAvailable -> stringResource(R.string.match_detail_draw_caption_waiting)
        hasDrawnTeams -> stringResource(R.string.match_detail_draw_caption_redraw)
        else -> null
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(SurfaceDark)
            .border(width = 1.dp, color = BorderSubtle, shape = cardShape)
            .padding(17.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.match_detail_draw_title),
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
                text = stringResource(R.string.match_detail_draw_auto_balance),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = TextMuted,
                ),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(segmentShape)
                .background(BackgroundDark)
                .border(width = 1.dp, color = BorderSubtle, shape = segmentShape)
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            teamOptions.forEach { optionCount ->
                val isSelected = selectedTeamCount == optionCount
                val isOptionDisabled = isPastMatchTime ||
                    isDrawing ||
                    (maxTeamCount < 2 && optionCount > 2) ||
                    (maxTeamCount >= 2 && optionCount > maxTeamCount)
                val optionBg = if (isSelected) SurfaceHigh else Color.Transparent
                val optionTextColor = when {
                    isSelected -> PrimaryGreen
                    isOptionDisabled -> TextSubtle
                    else -> TextMuted
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(optionBg)
                        .clickable(
                            enabled = !isOptionDisabled,
                            role = Role.Tab,
                            onClick = { onSelectTeamCount(optionCount) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.match_detail_draw_team_option, optionCount),
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            fontSize = 13.sp,
                            lineHeight = 19.5.sp,
                            color = optionTextColor,
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                        ),
                    )
                }
            }
        }

        Text(
            text = rulesText,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = TextMuted,
            ),
        )

        if (unavailableReason != null) {
            val warningShape = RoundedCornerShape(12.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(warningShape)
                    .background(WarningAmber.copy(alpha = 0.10f))
                    .border(width = 1.dp, color = WarningAmber, shape = warningShape)
                    .padding(13.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_warning_triangle),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(top = 1.dp)
                        .size(width = 18.dp, height = 20.dp),
                )

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.match_detail_draw_unavailable_title),
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = WarningAmber,
                        ),
                    )
                    Text(
                        text = unavailableReason,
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
        }

        if (errorMessage != null) {
            InlineErrorBanner(message = errorMessage)
        }

        Button(
            onClick = onDrawTeamsClick,
            enabled = isDrawAvailable && !isDrawing,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryGreen,
                contentColor = OnPrimaryDark,
                disabledContainerColor = if (isDrawing) PrimaryGreen.copy(alpha = 0.55f) else SurfaceHigh,
                disabledContentColor = if (isDrawing) OnPrimaryDark else TextSubtle,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val iconTint = when {
                    isDrawAvailable && !isDrawing -> OnPrimaryDark
                    isDrawing -> OnPrimaryDark
                    else -> TextSubtle
                }
                Icon(
                    painter = painterResource(R.drawable.ic_shuffle),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = buttonLabel,
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                    ),
                )
            }
        }

        if (captionText != null) {
            Text(
                text = captionText,
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = TextSubtle,
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun DrawnTeamsSummaryCard(
    teams: List<MatchDrawnTeamUiModel>,
    isAdmin: Boolean,
    showMemberViewTeamsInsteadOfReveal: Boolean,
    canDeleteTeams: Boolean,
    onRevealTeamsClick: () -> Unit,
    onViewTeamsClick: () -> Unit,
    onDeleteTeamsClick: () -> Unit,
) {
    val cardShape = RoundedCornerShape(16.dp)
    val minPlayers = teams.minOfOrNull { it.players.size } ?: 0
    val maxPlayers = teams.maxOfOrNull { it.players.size } ?: 0
    val baseSummary = if (minPlayers == maxPlayers) {
        stringResource(R.string.match_detail_drawn_teams_summary_equal, teams.size, minPlayers)
    } else {
        stringResource(R.string.match_detail_drawn_teams_summary_range, teams.size, minPlayers, maxPlayers)
    }
    val summaryText = if (isAdmin || showMemberViewTeamsInsteadOfReveal) {
        baseSummary
    } else {
        stringResource(R.string.match_detail_drawn_teams_member_suffix, baseSummary)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(SurfaceDark)
            .border(width = 1.dp, color = BorderSubtle, shape = cardShape)
            .padding(17.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_teams_group),
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = stringResource(R.string.match_detail_drawn_teams_title),
                    style = TextStyle(
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        lineHeight = 24.sp,
                        color = TextPrimary,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                )
            }

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PrimaryGreen.copy(alpha = 0.15f))
                    .border(width = 1.dp, color = PrimaryGreen.copy(alpha = 0.30f), shape = CircleShape)
                    .padding(horizontal = 11.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = stringResource(R.string.match_detail_drawn_teams_balanced_badge),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = PrimaryGreen,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                )
            }
        }

        Text(
            text = summaryText,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = TextMuted,
            ),
        )

        Button(
            onClick = if (showMemberViewTeamsInsteadOfReveal) onViewTeamsClick else onRevealTeamsClick,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryGreen,
                contentColor = OnPrimaryDark,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            if (showMemberViewTeamsInsteadOfReveal) {
                Text(
                    text = stringResource(R.string.match_detail_action_view_teams),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                    ),
                )
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_sparkles),
                        contentDescription = null,
                        tint = OnPrimaryDark,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.match_detail_action_reveal_teams),
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                        ),
                    )
                }
            }
        }

        if (isAdmin) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onViewTeamsClick,
                    shape = RoundedCornerShape(12.dp),
                    border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                        width = 1.dp,
                        brush = SolidColor(BorderSubtle),
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = TextPrimary,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    Text(
                        text = stringResource(R.string.match_detail_action_view_teams),
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                        ),
                    )
                }

                OutlinedButton(
                    onClick = onDeleteTeamsClick,
                    enabled = canDeleteTeams,
                    shape = RoundedCornerShape(12.dp),
                    border = ButtonDefaults.outlinedButtonBorder(enabled = canDeleteTeams).copy(
                        width = 1.dp,
                        brush = SolidColor(if (canDeleteTeams) DangerRed else BorderSubtle),
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = DangerRed,
                        disabledContentColor = TextSubtle,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_trash),
                            contentDescription = null,
                            tint = if (canDeleteTeams) DangerRed else TextSubtle,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.match_detail_action_delete_teams),
                            style = TextStyle(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                lineHeight = 21.sp,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompletedDrawnTeamsSection(
    teams: List<MatchDrawnTeamUiModel>,
) {
    val stripeColors = listOf(TeamARose, TeamBBlue, GoldHighlight, PrimaryGreen)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_teams_group),
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = stringResource(R.string.match_detail_drawn_teams_title),
                style = TextStyle(
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 24.sp,
                    color = TextPrimary,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            teams.forEachIndexed { index, team ->
                val cardShape = RoundedCornerShape(16.dp)
                val stripeColor = stripeColors[index % stripeColors.size]

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(SurfaceDark)
                        .border(width = 1.dp, color = BorderSubtle, shape = cardShape),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(stripeColor),
                    )

                    Text(
                        text = stringResource(R.string.match_detail_team_name, team.name),
                        style = TextStyle(
                            fontFamily = BarlowCondensedFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            lineHeight = 22.sp,
                            color = TextPrimary,
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                        ),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    )

                    team.players.forEach { player ->
                        HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            UserAvatar(
                                name = player.name,
                                pictureUrl = player.pictureUrl,
                                size = 32.dp,
                                backgroundColor = SurfaceHigh,
                                borderWidth = 1.dp,
                                borderColor = BorderSubtle,
                                textSize = 11.sp,
                            )
                            Text(
                                text = player.name,
                                style = TextStyle(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp,
                                    lineHeight = 18.sp,
                                    color = TextPrimary,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMatchActionsRow(
    onCompleteClick: () -> Unit,
    onCancelClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedButton(
            onClick = onCompleteClick,
            shape = RoundedCornerShape(12.dp),
            border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                width = 1.dp,
                brush = SolidColor(PrimaryGreen),
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.Transparent,
                contentColor = PrimaryGreen,
            ),
            contentPadding = PaddingValues(horizontal = 12.dp),
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check_circle_outline),
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(R.string.match_detail_action_complete_match),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        OutlinedButton(
            onClick = onCancelClick,
            shape = RoundedCornerShape(12.dp),
            border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                width = 1.dp,
                brush = SolidColor(DangerRed),
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.Transparent,
                contentColor = DangerRed,
            ),
            contentPadding = PaddingValues(horizontal = 12.dp),
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_close_circle_outline),
                    contentDescription = null,
                    tint = DangerRed,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(R.string.match_detail_action_cancel_match),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun MatchAttendancesSection(
    confirmedCount: Int,
    slots: Int,
    attendees: List<MatchAttendeeRowUiModel>,
) {
    val cardShape = RoundedCornerShape(16.dp)
    val fillFraction = if (slots > 0) {
        (confirmedCount.toFloat() / slots.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = stringResource(R.string.match_detail_attendances_title),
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
                    text = stringResource(R.string.match_detail_confirmed_slots, confirmedCount, slots),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = PrimaryGreen,
                    ),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(SurfaceDark),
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

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(SurfaceDark)
                .border(width = 1.dp, color = BorderSubtle, shape = cardShape),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.match_detail_column_player),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        letterSpacing = 0.55.sp,
                        color = TextSubtle,
                    ),
                )
                Text(
                    text = stringResource(R.string.match_detail_column_responded_at),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        letterSpacing = 0.55.sp,
                        color = TextSubtle,
                    ),
                )
            }

            attendees.forEach { attendee ->
                HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
                MatchAttendeeRow(attendee = attendee)
            }
        }
    }
}

@Composable
private fun MatchAttendeeRow(attendee: MatchAttendeeRowUiModel) {
    val (statusLabelResId, statusColor) = when (attendee.status) {
        AttendanceStatus.CONFIRMED -> R.string.match_detail_status_confirmed to PrimaryGreen
        AttendanceStatus.PENDING -> R.string.match_detail_status_pending to WarningAmber
        AttendanceStatus.DECLINED -> R.string.match_detail_status_declined to DangerRed
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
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
                name = attendee.name,
                pictureUrl = attendee.pictureUrl,
                size = 36.dp,
                backgroundColor = SurfaceHigh,
                borderWidth = 1.dp,
                borderColor = BorderSubtle,
                textSize = 12.sp,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = attendee.name,
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        color = TextPrimary,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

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
            }
        }

        Text(
            text = attendee.respondedAtLabel ?: stringResource(R.string.match_detail_responded_at_empty),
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MatchConfirmationAlertDialog(
    action: MatchConfirmationAction,
    isSubmitting: Boolean,
    errorMessage: UiText?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val dialogShape = RoundedCornerShape(16.dp)
    val isDestructive = action == MatchConfirmationAction.CANCEL_MATCH ||
        action == MatchConfirmationAction.DELETE_TEAMS

    val titleResId = when (action) {
        MatchConfirmationAction.COMPLETE_MATCH -> R.string.match_detail_dialog_complete_title
        MatchConfirmationAction.CANCEL_MATCH -> R.string.match_detail_dialog_cancel_title
        MatchConfirmationAction.DELETE_TEAMS -> R.string.match_detail_dialog_delete_teams_title
        MatchConfirmationAction.REDRAW_TEAMS -> R.string.match_detail_dialog_redraw_title
    }
    val bodyResId = when (action) {
        MatchConfirmationAction.COMPLETE_MATCH -> R.string.match_detail_dialog_complete_body
        MatchConfirmationAction.CANCEL_MATCH -> R.string.match_detail_dialog_cancel_body
        MatchConfirmationAction.DELETE_TEAMS -> R.string.match_detail_dialog_delete_teams_body
        MatchConfirmationAction.REDRAW_TEAMS -> R.string.match_detail_dialog_redraw_body
    }
    val confirmResId = when (action) {
        MatchConfirmationAction.COMPLETE_MATCH -> if (isSubmitting) {
            R.string.match_detail_dialog_complete_submitting
        } else {
            R.string.match_detail_dialog_complete_confirm
        }
        MatchConfirmationAction.CANCEL_MATCH -> if (isSubmitting) {
            R.string.match_detail_dialog_cancel_submitting
        } else {
            R.string.match_detail_dialog_cancel_confirm
        }
        MatchConfirmationAction.DELETE_TEAMS -> if (isSubmitting) {
            R.string.match_detail_dialog_delete_teams_submitting
        } else {
            R.string.match_detail_dialog_delete_teams_confirm
        }
        MatchConfirmationAction.REDRAW_TEAMS -> if (isSubmitting) {
            R.string.match_detail_dialog_redraw_submitting
        } else {
            R.string.match_detail_dialog_redraw_confirm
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
                    Image(
                        painter = painterResource(R.drawable.ic_alert_circle),
                        contentDescription = null,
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
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = stringResource(confirmResId),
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
private fun InlineErrorBanner(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(DangerRed.copy(alpha = 0.12f))
            .border(1.dp, DangerRed.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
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

@Composable
private fun MatchDetailNotFoundState(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.match_detail_not_found_title),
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
            text = stringResource(R.string.match_detail_not_found_subtitle),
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
                text = stringResource(R.string.match_detail_not_found_back),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                ),
            )
        }
    }
}

@Composable
private fun MatchDetailErrorState(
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
                    fontSize = 14.sp,
                ),
            )
        }
    }
}

private fun sampleMatchAttendees(
    myStatus: AttendanceStatus,
    allConfirmed: Boolean = false,
): List<MatchAttendeeRowUiModel> {
    if (allConfirmed) {
        return listOf(
            MatchAttendeeRowUiModel("u1", "Eduardo Lima", null, AttendanceStatus.CONFIRMED, "22/11, 14:30", true),
            MatchAttendeeRowUiModel("u2", "Ana Silva", null, AttendanceStatus.CONFIRMED, "22/11, 15:10", false),
            MatchAttendeeRowUiModel("u3", "Igor Pereira", null, AttendanceStatus.CONFIRMED, "22/11, 16:45", false),
            MatchAttendeeRowUiModel("u4", "Carlos Souza", null, AttendanceStatus.CONFIRMED, "22/11, 18:20", false),
            MatchAttendeeRowUiModel("u5", "Gabriel Santos", null, AttendanceStatus.CONFIRMED, "23/11, 09:15", false),
            MatchAttendeeRowUiModel("u6", "Bruno Costa", null, AttendanceStatus.CONFIRMED, "23/11, 11:40", false),
            MatchAttendeeRowUiModel("u7", "Joao Ferreira", null, AttendanceStatus.CONFIRMED, "23/11, 14:05", false),
            MatchAttendeeRowUiModel("u8", "Felipe Rocha", null, AttendanceStatus.CONFIRMED, "23/11, 17:30", false),
            MatchAttendeeRowUiModel("u9", "Diego Almeida", null, AttendanceStatus.CONFIRMED, "24/11, 10:20", false),
            MatchAttendeeRowUiModel("u10", "Henrique Alves", null, AttendanceStatus.CONFIRMED, "24/11, 12:45", false),
        )
    }

    return listOf(
        MatchAttendeeRowUiModel("u1", "Eduardo Lima", null, myStatus, null, true),
        MatchAttendeeRowUiModel("u2", "Ana Silva", null, AttendanceStatus.CONFIRMED, "22/11, 15:10", false),
        MatchAttendeeRowUiModel("u3", "Igor Pereira", null, AttendanceStatus.CONFIRMED, "22/11, 16:45", false),
        MatchAttendeeRowUiModel("u4", "Carlos Souza", null, AttendanceStatus.CONFIRMED, "22/11, 18:20", false),
        MatchAttendeeRowUiModel("u5", "Gabriel Santos", null, AttendanceStatus.CONFIRMED, "23/11, 09:15", false),
        MatchAttendeeRowUiModel("u6", "Bruno Costa", null, AttendanceStatus.CONFIRMED, "23/11, 11:40", false),
        MatchAttendeeRowUiModel("u7", "Joao Ferreira", null, AttendanceStatus.DECLINED, "23/11, 14:05", false),
        MatchAttendeeRowUiModel("u8", "Felipe Rocha", null, AttendanceStatus.CONFIRMED, "23/11, 17:30", false),
        MatchAttendeeRowUiModel("u9", "Diego Almeida", null, AttendanceStatus.CONFIRMED, "24/11, 10:20", false),
        MatchAttendeeRowUiModel("u10", "Henrique Alves", null, AttendanceStatus.PENDING, null, false),
    )
}

private fun sampleDrawnTeams(): List<MatchDrawnTeamUiModel> = listOf(
    MatchDrawnTeamUiModel(
        id = "team-a",
        name = "A",
        players = listOf(
            MatchTeamPlayerUiModel("u1", "Eduardo Lima", null),
            MatchTeamPlayerUiModel("u4", "Carlos Souza", null),
            MatchTeamPlayerUiModel("u6", "Bruno Costa", null),
            MatchTeamPlayerUiModel("u7", "Joao Ferreira", null),
            MatchTeamPlayerUiModel("u10", "Henrique Alves", null),
        ),
    ),
    MatchDrawnTeamUiModel(
        id = "team-b",
        name = "B",
        players = listOf(
            MatchTeamPlayerUiModel("u2", "Ana Silva", null),
            MatchTeamPlayerUiModel("u3", "Igor Pereira", null),
            MatchTeamPlayerUiModel("u5", "Gabriel Santos", null),
            MatchTeamPlayerUiModel("u8", "Felipe Rocha", null),
            MatchTeamPlayerUiModel("u9", "Diego Almeida", null),
        ),
    ),
)

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, showSystemUi = true)
@Composable
private fun MatchDetailMemberPendingPreview() {
    BabaLegendsTheme {
        MatchDetailContentPreviewWrapper(
            uiState = MatchDetailUiState(
                isLoading = false,
                matchId = "m1",
                fullScheduleLabel = "Quinta-feira, 26 Nov · 20:00",
                shortScheduleLabel = "Quinta, 26 Nov · 20:00",
                location = "Society Gol de Placa",
                status = MatchStatus.SCHEDULED,
                confirmedCount = 7,
                slots = 10,
                myStatus = AttendanceStatus.PENDING,
                attendees = sampleMatchAttendees(AttendanceStatus.PENDING),
            ),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, showSystemUi = true)
@Composable
private fun MatchDetailFullMatchPreview() {
    BabaLegendsTheme {
        MatchDetailContentPreviewWrapper(
            uiState = MatchDetailUiState(
                isLoading = false,
                matchId = "m1",
                fullScheduleLabel = "Quinta-feira, 26 Nov · 20:00",
                shortScheduleLabel = "Quinta, 26 Nov · 20:00",
                location = "Society Gol de Placa",
                status = MatchStatus.SCHEDULED,
                confirmedCount = 8,
                slots = 8,
                myStatus = AttendanceStatus.PENDING,
                attendees = sampleMatchAttendees(AttendanceStatus.PENDING),
            ),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, showSystemUi = true)
@Composable
private fun MatchDetailAdminUnavailableDrawPreview() {
    BabaLegendsTheme {
        MatchDetailContentPreviewWrapper(
            uiState = MatchDetailUiState(
                isLoading = false,
                matchId = "m1",
                fullScheduleLabel = "Quinta-feira, 26 Nov · 20:00",
                shortScheduleLabel = "Quinta, 26 Nov · 20:00",
                location = "Society Gol de Placa",
                status = MatchStatus.SCHEDULED,
                confirmedCount = 7,
                slots = 10,
                isAdmin = true,
                canScheduleMatches = true,
                myStatus = AttendanceStatus.PENDING,
                maxTeamCount = 1,
                attendees = sampleMatchAttendees(AttendanceStatus.PENDING),
            ),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, showSystemUi = true)
@Composable
private fun MatchDetailAdminDrawnPreview() {
    BabaLegendsTheme {
        MatchDetailContentPreviewWrapper(
            uiState = MatchDetailUiState(
                isLoading = false,
                matchId = "m1",
                fullScheduleLabel = "Quinta-feira, 26 Nov · 20:00",
                shortScheduleLabel = "Quinta, 26 Nov · 20:00",
                location = "Society Gol de Placa",
                status = MatchStatus.SCHEDULED,
                confirmedCount = 10,
                slots = 10,
                isAdmin = true,
                canScheduleMatches = true,
                myStatus = AttendanceStatus.CONFIRMED,
                myRespondedAtLabel = "22/11, 14:30",
                maxTeamCount = 2,
                teams = sampleDrawnTeams(),
                attendees = sampleMatchAttendees(AttendanceStatus.CONFIRMED, allConfirmed = true),
            ),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, showSystemUi = true)
@Composable
private fun MatchDetailMemberDrawnPreview() {
    BabaLegendsTheme {
        MatchDetailContentPreviewWrapper(
            uiState = MatchDetailUiState(
                isLoading = false,
                matchId = "m1",
                fullScheduleLabel = "Quinta-feira, 26 Nov · 20:00",
                shortScheduleLabel = "Quinta, 26 Nov · 20:00",
                location = "Society Gol de Placa",
                status = MatchStatus.SCHEDULED,
                confirmedCount = 10,
                slots = 10,
                myStatus = AttendanceStatus.CONFIRMED,
                myRespondedAtLabel = "22/11, 14:30",
                maxTeamCount = 2,
                teams = sampleDrawnTeams(),
                attendees = sampleMatchAttendees(AttendanceStatus.CONFIRMED, allConfirmed = true),
            ),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, showSystemUi = true)
@Composable
private fun MatchDetailMemberRevealedPreview() {
    BabaLegendsTheme {
        MatchDetailContentPreviewWrapper(
            uiState = MatchDetailUiState(
                isLoading = false,
                matchId = "m1",
                fullScheduleLabel = "Quinta-feira, 26 Nov · 20:00",
                shortScheduleLabel = "Quinta, 26 Nov · 20:00",
                location = "Society Gol de Placa",
                status = MatchStatus.SCHEDULED,
                confirmedCount = 10,
                slots = 10,
                myStatus = AttendanceStatus.CONFIRMED,
                myRespondedAtLabel = "22/11, 14:30",
                maxTeamCount = 2,
                teams = sampleDrawnTeams(),
                revealedTeamIdsSignature = "team-a,team-b",
                attendees = sampleMatchAttendees(AttendanceStatus.CONFIRMED, allConfirmed = true),
            ),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, showSystemUi = true)
@Composable
private fun MatchDetailCompletedPreview() {
    BabaLegendsTheme {
        MatchDetailContentPreviewWrapper(
            uiState = MatchDetailUiState(
                isLoading = false,
                matchId = "m1",
                fullScheduleLabel = "Quinta-feira, 26 Nov · 20:00",
                shortScheduleLabel = "Quinta, 26 Nov · 20:00",
                location = "Society Gol de Placa",
                status = MatchStatus.COMPLETED,
                confirmedCount = 10,
                slots = 10,
                teams = sampleDrawnTeams(),
                attendees = sampleMatchAttendees(AttendanceStatus.CONFIRMED, allConfirmed = true),
            ),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, showSystemUi = true)
@Composable
private fun MatchDetailCompletedOpenVotingPreview() {
    BabaLegendsTheme {
        MatchDetailContentPreviewWrapper(
            uiState = MatchDetailUiState(
                isLoading = false,
                matchId = "m1",
                fullScheduleLabel = "Quinta-feira, 26 Nov · 20:00",
                shortScheduleLabel = "Quinta, 26 Nov · 20:00",
                location = "Society Gol de Placa",
                status = MatchStatus.COMPLETED,
                confirmedCount = 10,
                slots = 10,
                myStatus = AttendanceStatus.CONFIRMED,
                teams = sampleDrawnTeams(),
                attendees = sampleMatchAttendees(AttendanceStatus.CONFIRMED, allConfirmed = true),
                votingBanner = MatchVotingBannerUiModel.OpenToVote(remainingHours = 36L),
            ),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, showSystemUi = true)
@Composable
private fun MatchDetailCompletedAlreadyVotedPreview() {
    BabaLegendsTheme {
        MatchDetailContentPreviewWrapper(
            uiState = MatchDetailUiState(
                isLoading = false,
                matchId = "m1",
                fullScheduleLabel = "Quinta-feira, 26 Nov · 20:00",
                shortScheduleLabel = "Quinta, 26 Nov · 20:00",
                location = "Society Gol de Placa",
                status = MatchStatus.COMPLETED,
                confirmedCount = 10,
                slots = 10,
                myStatus = AttendanceStatus.CONFIRMED,
                teams = sampleDrawnTeams(),
                attendees = sampleMatchAttendees(AttendanceStatus.CONFIRMED, allConfirmed = true),
                votingBanner = MatchVotingBannerUiModel.AlreadyVoted,
            ),
        )
    }
}

@Composable
private fun MatchDetailContentPreviewWrapper(uiState: MatchDetailUiState) {
    MatchDetailContent(
        uiState = uiState,
        onBack = {},
        onRetry = {},
        onEditMatchClick = {},
        onRespondGoing = {},
        onRespondNotGoing = {},
        onOpenAttendanceSheet = {},
        onDismissAttendanceSheet = {},
        onSelectSheetStatus = {},
        onConfirmSheetChange = {},
        onSelectTeamCount = {},
        onDrawTeamsClick = {},
        onRevealTeamsClick = {},
        onViewTeamsClick = {},
        onOpenDeleteTeamsDialog = {},
        onOpenCompleteMatchDialog = {},
        onOpenCancelMatchDialog = {},
        onDismissConfirmationDialog = {},
        onConfirmDialogAction = {},
    )
}
