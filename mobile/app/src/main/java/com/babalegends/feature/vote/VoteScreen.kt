package com.babalegends.feature.vote

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.babalegends.core.theme.TextSubtle
import com.babalegends.core.theme.WarningAmber
import com.babalegends.core.ui.UiText
import com.babalegends.core.ui.UserAvatar
import com.babalegends.core.ui.asString
import com.babalegends.data.dto.VoteCategory

@Composable
fun VoteScreen(
    matchId: String,
    onBack: () -> Unit,
    onVotesSubmitted: () -> Unit,
    viewModel: VoteViewModel = hiltViewModel<VoteViewModel, VoteViewModel.Factory>(
        creationCallback = { factory -> factory.create(matchId) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.hasSubmittedSuccessfully) {
        if (uiState.hasSubmittedSuccessfully) {
            onVotesSubmitted()
        }
    }

    val handleBackNavigation = {
        if (!uiState.isSubmitting) {
            if (uiState.hasUnsavedDrafts) {
                viewModel.openDiscardDialog()
            } else {
                onBack()
            }
        }
    }

    BackHandler(
        enabled = uiState.activeSheet == null &&
            !uiState.showSubmitDialog &&
            !uiState.showDiscardDialog &&
            uiState.hasUnsavedDrafts,
        onBack = handleBackNavigation,
    )

    VoteContent(
        uiState = uiState,
        onBack = handleBackNavigation,
        onRetry = viewModel::loadVotingData,
        onPlayerClick = viewModel::openPlayerSheet,
        onSelectSheetTab = viewModel::selectSheetTab,
        onUpdateSheetOverallScore = viewModel::updateSheetOverallScore,
        onUpdateSheetAttributeScore = viewModel::updateSheetAttributeScore,
        onClearSheetAttributeScore = viewModel::clearSheetAttributeScore,
        onSaveSheetRating = viewModel::saveSheetRating,
        onRemoveSheetRating = viewModel::removeSheetRating,
        onDismissSheet = viewModel::dismissPlayerSheet,
        onSubmitClick = viewModel::openSubmitDialog,
        onDismissSubmitDialog = viewModel::dismissSubmitDialog,
        onConfirmSubmit = viewModel::confirmSubmitVotes,
        onDismissDiscardDialog = viewModel::dismissDiscardDialog,
        onConfirmDiscard = {
            viewModel.dismissDiscardDialog()
            onBack()
        },
    )
}

@Composable
fun VoteContent(
    uiState: VoteUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onPlayerClick: (String) -> Unit,
    onSelectSheetTab: (VoteRatingTab) -> Unit,
    onUpdateSheetOverallScore: (Int) -> Unit,
    onUpdateSheetAttributeScore: (VoteCategory, Int) -> Unit,
    onClearSheetAttributeScore: (VoteCategory) -> Unit,
    onSaveSheetRating: () -> Unit,
    onRemoveSheetRating: () -> Unit,
    onDismissSheet: () -> Unit,
    onSubmitClick: () -> Unit,
    onDismissSubmitDialog: () -> Unit,
    onConfirmSubmit: () -> Unit,
    onDismissDiscardDialog: () -> Unit,
    onConfirmDiscard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val showVotingList = !uiState.isLoading &&
        !uiState.isNotFound &&
        uiState.errorMessage == null &&
        uiState.unavailableReason == null

    val subtitle = if (uiState.groupName.isNotBlank() && uiState.matchShortDateLabel.isNotBlank()) {
        stringResource(R.string.vote_subtitle, uiState.groupName, uiState.matchShortDateLabel)
    } else {
        null
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark),
        containerColor = BackgroundDark,
        topBar = {
            VoteTopBar(
                subtitle = subtitle,
                onBack = onBack,
                modifier = Modifier.statusBarsPadding(),
            )
        },
        bottomBar = {
            if (showVotingList) {
                VoteStickyBottomBar(
                    ratedCount = uiState.ratedCount,
                    canSubmit = uiState.canSubmit,
                    onSubmitClick = onSubmitClick,
                    modifier = Modifier.navigationBarsPadding(),
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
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
                    VoteCenteredMessageState(
                        message = stringResource(R.string.match_detail_not_found_subtitle),
                        actionLabel = stringResource(R.string.vote_action_back),
                        onAction = onBack,
                    )
                }

                uiState.errorMessage != null -> {
                    VoteCenteredMessageState(
                        message = uiState.errorMessage.asString(),
                        actionLabel = stringResource(R.string.home_button_retry),
                        isError = true,
                        onAction = onRetry,
                    )
                }

                uiState.unavailableReason != null -> {
                    val messageResId = when (uiState.unavailableReason) {
                        VoteUnavailableReason.CLOSED -> R.string.vote_unavailable_closed
                        VoteUnavailableReason.ALREADY_VOTED -> R.string.vote_unavailable_already_voted
                        VoteUnavailableReason.NOT_PARTICIPANT -> R.string.vote_unavailable_not_participant
                        VoteUnavailableReason.NO_PLAYERS -> R.string.vote_unavailable_no_players
                    }
                    VoteCenteredMessageState(
                        message = stringResource(messageResId),
                        actionLabel = stringResource(R.string.vote_action_back),
                        onAction = onBack,
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item(key = "info_card") {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                VoteInfoCard(deadlineLabel = uiState.votingDeadlineLabel)
                                Text(
                                    text = stringResource(
                                        R.string.vote_progress_count,
                                        uiState.ratedCount,
                                        uiState.totalPlayers,
                                    ),
                                    style = TextStyle(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp,
                                        color = TextMuted,
                                    ),
                                    modifier = Modifier.padding(horizontal = 2.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        items(
                            items = uiState.players,
                            key = { player -> player.userId },
                        ) { player ->
                            VotePlayerRowCard(
                                player = player,
                                onClick = { onPlayerClick(player.userId) },
                            )
                        }
                    }
                }
            }
        }
    }

    val activeSheet = uiState.activeSheet
    if (activeSheet != null) {
        RatePlayerBottomSheet(
            sheetState = activeSheet,
            onSelectTab = onSelectSheetTab,
            onOverallScoreChange = onUpdateSheetOverallScore,
            onAttributeScoreChange = onUpdateSheetAttributeScore,
            onClearAttributeScore = onClearSheetAttributeScore,
            onSave = onSaveSheetRating,
            onRemove = onRemoveSheetRating,
            onDismiss = onDismissSheet,
        )
    }

    if (uiState.showSubmitDialog) {
        SubmitVotesConfirmationDialog(
            ratedCount = uiState.ratedCount,
            totalPlayers = uiState.totalPlayers,
            isSubmitting = uiState.isSubmitting,
            errorMessage = uiState.submitErrorMessage,
            onDismiss = onDismissSubmitDialog,
            onConfirm = onConfirmSubmit,
        )
    }

    if (uiState.showDiscardDialog) {
        DiscardVotesConfirmationDialog(
            onDismiss = onDismissDiscardDialog,
            onConfirm = onConfirmDiscard,
        )
    }
}

@Composable
private fun VoteTopBar(
    subtitle: String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .clickable(
                    role = Role.Button,
                    onClickLabel = stringResource(R.string.vote_action_back),
                    onClick = onBack,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_left),
                contentDescription = stringResource(R.string.vote_action_back),
                tint = TextPrimary,
                modifier = Modifier.size(22.dp),
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.vote_title),
                style = TextStyle(
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 24.sp,
                    lineHeight = 28.sp,
                    letterSpacing = (-0.6).sp,
                    color = TextPrimary,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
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
        }
    }
}

@Composable
private fun VoteInfoCard(deadlineLabel: String?) {
    val cardShape = RoundedCornerShape(16.dp)
    val deadlineText = if (deadlineLabel != null) {
        stringResource(R.string.vote_info_deadline, deadlineLabel)
    } else {
        stringResource(R.string.vote_info_deadline_fallback)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(SurfaceDark)
            .border(width = 1.dp, color = BorderSubtle, shape = cardShape)
            .padding(17.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_clock),
                contentDescription = null,
                tint = WarningAmber,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = deadlineText,
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = TextPrimary,
                ),
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_lock),
                contentDescription = null,
                tint = TextSubtle,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = stringResource(R.string.vote_info_anonymous),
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
}

@Composable
private fun VotePlayerRowCard(
    player: VotePlayerUiModel,
    onClick: () -> Unit,
) {
    val cardShape = RoundedCornerShape(16.dp)
    val borderColor = if (player.isRated) PrimaryGreen.copy(alpha = 0.6f) else BorderSubtle

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .clip(cardShape)
            .background(SurfaceDark)
            .border(width = 1.dp, color = borderColor, shape = cardShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        UserAvatar(
            name = player.name,
            pictureUrl = player.pictureUrl,
            size = 40.dp,
            backgroundColor = SurfaceHigh,
            borderWidth = 1.dp,
            borderColor = BorderSubtle,
            textSize = 13.sp,
        )

        Text(
            text = player.name,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                color = TextPrimary,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )

        if (player.isRated) {
            Row(
                modifier = Modifier
                    .height(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PrimaryGreen.copy(alpha = 0.15f))
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = stringResource(R.string.vote_status_rated),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = PrimaryGreen,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .height(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(width = 1.dp, color = PrimaryGreen, shape = RoundedCornerShape(12.dp))
                    .padding(horizontal = 17.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.vote_action_rate),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = PrimaryGreen,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                )
            }
        }
    }
}

@Composable
private fun VoteStickyBottomBar(
    ratedCount: Int,
    canSubmit: Boolean,
    onSubmitClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SurfaceDark),
    ) {
        HorizontalDivider(thickness = 1.dp, color = BorderSubtle)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 13.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.vote_footer_hint),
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

            Button(
                onClick = onSubmitClick,
                enabled = canSubmit,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryGreen,
                    contentColor = OnPrimaryDark,
                    disabledContainerColor = SurfaceHigh,
                    disabledContentColor = TextSubtle,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text(
                    text = if (ratedCount > 0) {
                        stringResource(R.string.vote_action_submit_count, ratedCount)
                    } else {
                        stringResource(R.string.vote_action_submit)
                    },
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
private fun VoteCenteredMessageState(
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    isError: Boolean = false,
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
                color = if (isError) DangerRed else TextMuted,
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 280.dp),
        )

        Spacer(modifier = Modifier.height(16.dp))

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
                    fontSize = 14.sp,
                ),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubmitVotesConfirmationDialog(
    ratedCount: Int,
    totalPlayers: Int,
    isSubmitting: Boolean,
    errorMessage: UiText?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    VoteConfirmationDialog(
        title = stringResource(R.string.vote_dialog_submit_title),
        body = stringResource(R.string.vote_dialog_submit_body, ratedCount, totalPlayers),
        cancelLabel = stringResource(R.string.vote_dialog_submit_cancel),
        confirmLabel = stringResource(
            if (isSubmitting) R.string.vote_dialog_submit_submitting else R.string.vote_dialog_submit_confirm,
        ),
        isDestructive = false,
        isSubmitting = isSubmitting,
        errorMessage = errorMessage,
        onDismiss = onDismiss,
        onConfirm = onConfirm,
    )
}

@Composable
private fun DiscardVotesConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    VoteConfirmationDialog(
        title = stringResource(R.string.vote_dialog_discard_title),
        body = stringResource(R.string.vote_dialog_discard_body),
        cancelLabel = stringResource(R.string.vote_dialog_discard_keep),
        confirmLabel = stringResource(R.string.vote_dialog_discard_confirm),
        isDestructive = true,
        isSubmitting = false,
        errorMessage = null,
        onDismiss = onDismiss,
        onConfirm = onConfirm,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VoteConfirmationDialog(
    title: String,
    body: String,
    cancelLabel: String,
    confirmLabel: String,
    isDestructive: Boolean,
    isSubmitting: Boolean,
    errorMessage: UiText?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val dialogShape = RoundedCornerShape(16.dp)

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
                    text = title,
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
                text = body,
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
                            text = cancelLabel,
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
                            text = confirmLabel,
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

private fun sampleVotePlayers(ratedIds: Set<String> = emptySet()): List<VotePlayerUiModel> = listOf(
    VotePlayerUiModel("u1", "Bruno Lima", null, "u1" in ratedIds),
    VotePlayerUiModel("u2", "Carlos Souza", null, "u2" in ratedIds),
    VotePlayerUiModel("u3", "Diego Alves", null, "u3" in ratedIds),
    VotePlayerUiModel("u4", "Eduardo Reis", null, "u4" in ratedIds),
    VotePlayerUiModel("u5", "Gabriel Nunes", null, "u5" in ratedIds),
    VotePlayerUiModel("u6", "Henrique Alves", null, "u6" in ratedIds),
    VotePlayerUiModel("u7", "Igor Matos", null, "u7" in ratedIds),
    VotePlayerUiModel("u8", "João Pereira", null, "u8" in ratedIds),
)

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, showSystemUi = true)
@Composable
private fun VoteScreenEmptyPreview() {
    BabaLegendsTheme {
        VoteContentPreviewWrapper(
            uiState = VoteUiState(
                isLoading = false,
                groupName = "Pelada de Quinta",
                matchShortDateLabel = "12 dez",
                votingDeadlineLabel = "sáb, 14 dez · 18:30",
                players = sampleVotePlayers(),
            ),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, showSystemUi = true)
@Composable
private fun VoteScreenThreeRatedPreview() {
    BabaLegendsTheme {
        VoteContentPreviewWrapper(
            uiState = VoteUiState(
                isLoading = false,
                groupName = "Pelada de Quinta",
                matchShortDateLabel = "12 dez",
                votingDeadlineLabel = "sáb, 14 dez · 18:30",
                players = sampleVotePlayers(ratedIds = setOf("u1", "u3", "u4")),
                drafts = mapOf(
                    "u1" to PlayerVoteDraft.Overall(8),
                    "u3" to PlayerVoteDraft.Overall(7),
                    "u4" to PlayerVoteDraft.Attributes(mapOf(VoteCategory.PACE to 9)),
                ),
            ),
        )
    }
}

@Composable
private fun VoteContentPreviewWrapper(uiState: VoteUiState) {
    VoteContent(
        uiState = uiState,
        onBack = {},
        onRetry = {},
        onPlayerClick = {},
        onSelectSheetTab = {},
        onUpdateSheetOverallScore = {},
        onUpdateSheetAttributeScore = { _, _ -> },
        onClearSheetAttributeScore = {},
        onSaveSheetRating = {},
        onRemoveSheetRating = {},
        onDismissSheet = {},
        onSubmitClick = {},
        onDismissSubmitDialog = {},
        onConfirmSubmit = {},
        onDismissDiscardDialog = {},
        onConfirmDiscard = {},
    )
}
