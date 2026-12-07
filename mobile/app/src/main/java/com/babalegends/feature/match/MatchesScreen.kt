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
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.babalegends.core.theme.InfoBlue
import com.babalegends.core.theme.InterFontFamily
import com.babalegends.core.theme.OnPrimaryDark
import com.babalegends.core.theme.PrimaryGreen
import com.babalegends.core.theme.SurfaceDark
import com.babalegends.core.theme.SurfaceHigh
import com.babalegends.core.theme.TextMuted
import com.babalegends.core.theme.TextPrimary
import com.babalegends.core.ui.BabaLegendsBottomBar
import com.babalegends.core.ui.BabaLegendsTab
import com.babalegends.core.ui.CreateGroupBottomSheet
import com.babalegends.core.ui.GroupOptionUiModel
import com.babalegends.core.ui.GroupSelectorBottomSheet
import com.babalegends.core.ui.GroupTopBar
import com.babalegends.core.ui.asString
import com.babalegends.data.dto.GroupRole
import com.babalegends.data.dto.MatchStatus

@Composable
fun MatchesScreen(
    onNavigateHome: () -> Unit = {},
    viewModel: MatchesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MatchesContent(
        uiState = uiState,
        onRetry = viewModel::loadMatchesData,
        onOpenGroupSelector = viewModel::openGroupSelectorSheet,
        onDismissGroupSelector = viewModel::dismissGroupSelectorSheet,
        onSelectGroup = viewModel::selectActiveGroup,
        onOpenGroupSettings = {},
        onOpenCreateGroup = viewModel::openCreateGroupSheet,
        onDismissCreateGroup = viewModel::dismissCreateGroupSheet,
        onCreateGroupNameChange = viewModel::updateCreateGroupName,
        onCreateGroupAllowSchedulingChange = viewModel::updateCreateGroupAllowMemberScheduling,
        onSubmitCreateGroup = viewModel::submitCreateGroup,
        onSelectFilter = viewModel::selectFilter,
        onToggleSortDirection = viewModel::toggleSortDirection,
        onScheduleMatchClick = {},
        onViewMatchClick = {},
        onSelectTab = { tab ->
            if (tab == BabaLegendsTab.HOME) {
                onNavigateHome()
            }
        },
        onLogout = viewModel::logoutUser,
    )
}

@Composable
fun MatchesContent(
    uiState: MatchesUiState,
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
    onSelectFilter: (MatchListFilter) -> Unit,
    onToggleSortDirection: () -> Unit,
    onScheduleMatchClick: () -> Unit,
    onViewMatchClick: (String) -> Unit,
    onSelectTab: (BabaLegendsTab) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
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
                MatchesErrorState(
                    message = uiState.errorMessage.asString(),
                    onRetry = onRetry,
                    onLogout = onLogout,
                    isLoggingOut = uiState.isLoggingOut,
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(
                        top = 12.dp,
                        bottom = if (showBottomBar) 104.dp else 24.dp,
                    ),
                ) {
                    item(key = "header") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                        ) {
                            GroupTopBar(
                                groupName = uiState.activeGroupName,
                                userFullName = uiState.userFullName,
                                userPictureUrl = uiState.userPictureUrl,
                                isLoggingOut = uiState.isLoggingOut,
                                onGroupSelectorClick = onOpenGroupSelector,
                                onLogout = onLogout,
                            )

                            if (uiState.activeGroupId != null) {
                                Spacer(modifier = Modifier.height(16.dp))
                                MatchesTitleRow(
                                    canScheduleMatches = uiState.canScheduleMatches,
                                    onScheduleMatchClick = onScheduleMatchClick,
                                )
                            } else {
                                Spacer(modifier = Modifier.height(24.dp))
                                NoGroupsMatchesPlaceholder(onCreateGroupClick = onOpenCreateGroup)
                            }
                        }
                    }

                    if (uiState.activeGroupId != null) {
                        item(key = "filter_chips") {
                            Spacer(modifier = Modifier.height(16.dp))
                            MatchesFilterChipsRow(
                                selectedFilter = uiState.selectedFilter,
                                totalCount = uiState.totalCount,
                                scheduledCount = uiState.scheduledCount,
                                completedCount = uiState.completedCount,
                                cancelledCount = uiState.cancelledCount,
                                onSelectFilter = onSelectFilter,
                            )
                        }

                        when {
                            uiState.isSwitchingGroup -> {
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

                            uiState.filteredMatches.isEmpty() -> {
                                item(key = "empty_state") {
                                    Spacer(modifier = Modifier.height(16.dp))
                                    MatchesEmptyStateCard(
                                        selectedFilter = uiState.selectedFilter,
                                        canScheduleMatches = uiState.canScheduleMatches,
                                        onScheduleMatchClick = onScheduleMatchClick,
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                    )
                                }
                            }

                            else -> {
                                item(key = "count_and_sort") {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    MatchesCountAndSortRow(
                                        matchCount = uiState.filteredMatches.size,
                                        sortDirection = uiState.sortDirection,
                                        onToggleSortDirection = onToggleSortDirection,
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                }

                                itemsIndexed(
                                    items = uiState.filteredMatches,
                                    key = { _, match -> match.id },
                                ) { index, match ->
                                    if (index > 0) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                    }
                                    MatchListCard(
                                        match = match,
                                        onViewMatchClick = { onViewMatchClick(match.id) },
                                        modifier = Modifier.padding(horizontal = 16.dp),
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
                selectedTab = BabaLegendsTab.MATCHES,
                onSelectTab = onSelectTab,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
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
private fun MatchesTitleRow(
    canScheduleMatches: Boolean,
    onScheduleMatchClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.matches_title),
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

        if (canScheduleMatches) {
            ScheduleMatchButton(onClick = onScheduleMatchClick)
        }
    }
}

@Composable
private fun ScheduleMatchButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = PrimaryGreen,
            contentColor = OnPrimaryDark,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp),
        modifier = modifier.height(48.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_calendar_plus),
                contentDescription = null,
                tint = OnPrimaryDark,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = stringResource(R.string.matches_action_schedule),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
            )
        }
    }
}

@Composable
private fun MatchesFilterChipsRow(
    selectedFilter: MatchListFilter,
    totalCount: Int,
    scheduledCount: Int,
    completedCount: Int,
    cancelledCount: Int,
    onSelectFilter: (MatchListFilter) -> Unit,
) {
    val chips = listOf(
        MatchFilterChipItem(MatchListFilter.ALL, R.string.matches_filter_all, totalCount),
        MatchFilterChipItem(MatchListFilter.SCHEDULED, R.string.matches_filter_scheduled, scheduledCount),
        MatchFilterChipItem(MatchListFilter.COMPLETED, R.string.matches_filter_completed, completedCount),
        MatchFilterChipItem(MatchListFilter.CANCELLED, R.string.matches_filter_cancelled, cancelledCount),
    )

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(
            items = chips,
            key = { it.filter.name },
        ) { chip ->
            MatchFilterChip(
                label = stringResource(chip.labelResId),
                count = chip.count,
                isSelected = chip.filter == selectedFilter,
                onClick = { onSelectFilter(chip.filter) },
            )
        }
    }
}

@Composable
private fun MatchFilterChip(
    label: String,
    count: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val containerColor = if (isSelected) PrimaryGreen.copy(alpha = 0.15f) else SurfaceDark
    val borderColor = if (isSelected) PrimaryGreen else BorderSubtle
    val labelColor = if (isSelected) PrimaryGreen else TextMuted
    val labelFontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(containerColor)
            .border(width = 1.dp, color = borderColor, shape = CircleShape)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(start = 15.dp, end = 9.dp, top = 7.dp, bottom = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = labelFontWeight,
                fontSize = 13.sp,
                lineHeight = 13.sp,
                color = labelColor,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )

        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 20.dp, minHeight = 20.dp)
                .clip(CircleShape)
                .background(BackgroundDark)
                .padding(horizontal = 5.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = count.toString(),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    lineHeight = 12.sp,
                    color = labelColor,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
            )
        }
    }
}

@Composable
private fun MatchesCountAndSortRow(
    matchCount: Int,
    sortDirection: MatchSortDirection,
    onToggleSortDirection: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val countLabel = if (matchCount == 1) {
        stringResource(R.string.matches_showing_count_one)
    } else {
        stringResource(R.string.matches_showing_count_many, matchCount)
    }
    val sortLabel = when (sortDirection) {
        MatchSortDirection.DESC -> stringResource(R.string.matches_sort_newest)
        MatchSortDirection.ASC -> stringResource(R.string.matches_sort_oldest)
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = countLabel,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = TextMuted,
            ),
        )

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.Button, onClick = onToggleSortDirection)
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_sort_arrows),
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = sortLabel,
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = TextPrimary,
                ),
            )
        }
    }
}

@Composable
private fun MatchListCard(
    match: MatchCardUiModel,
    onViewMatchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardShape = RoundedCornerShape(16.dp)
    val fillFraction = if (match.slots > 0) {
        (match.confirmedCount.toFloat() / match.slots.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val progressColor = if (match.status == MatchStatus.CANCELLED) DangerRed else PrimaryGreen

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(SurfaceDark)
            .border(width = 1.dp, color = BorderSubtle, shape = cardShape)
            .clickable(role = Role.Button, onClick = onViewMatchClick)
            .padding(17.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = match.scheduleLabel,
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    color = TextPrimary,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
            )

            MatchStatusPill(status = match.status)
        }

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

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                            .background(progressColor),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(
                        R.string.home_confirmed_progress,
                        match.confirmedCount,
                        match.slots,
                    ),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = TextMuted,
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
        }
    }
}

@Composable
private fun MatchStatusPill(status: MatchStatus) {
    when (status) {
        MatchStatus.SCHEDULED -> {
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

        MatchStatus.COMPLETED -> {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PrimaryGreen.copy(alpha = 0.15f))
                    .padding(horizontal = 10.dp, vertical = 2.dp),
            ) {
                Text(
                    text = stringResource(R.string.home_match_status_completed),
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

        MatchStatus.CANCELLED -> {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(DangerRed.copy(alpha = 0.15f))
                    .padding(horizontal = 10.dp, vertical = 2.dp),
            ) {
                Text(
                    text = stringResource(R.string.home_match_status_cancelled),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = DangerRed,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                )
            }
        }
    }
}

@Composable
private fun MatchesEmptyStateCard(
    selectedFilter: MatchListFilter,
    canScheduleMatches: Boolean,
    onScheduleMatchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardShape = RoundedCornerShape(16.dp)
    val titleResId = when (selectedFilter) {
        MatchListFilter.COMPLETED -> R.string.matches_empty_completed_title
        MatchListFilter.CANCELLED -> R.string.matches_empty_cancelled_title
        MatchListFilter.ALL,
        MatchListFilter.SCHEDULED,
        -> R.string.matches_empty_scheduled_title
    }
    val subtitleResId = when (selectedFilter) {
        MatchListFilter.COMPLETED -> R.string.matches_empty_completed_subtitle
        MatchListFilter.CANCELLED -> R.string.matches_empty_cancelled_subtitle
        MatchListFilter.ALL,
        MatchListFilter.SCHEDULED,
        -> if (canScheduleMatches) {
            R.string.matches_empty_scheduled_organizer_subtitle
        } else {
            R.string.matches_empty_scheduled_member_subtitle
        }
    }
    val showScheduleCta = canScheduleMatches &&
        (selectedFilter == MatchListFilter.ALL || selectedFilter == MatchListFilter.SCHEDULED)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(SurfaceDark)
            .border(width = 1.dp, color = BorderSubtle, shape = cardShape)
            .padding(horizontal = 24.dp, vertical = 36.dp),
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
                painter = painterResource(R.drawable.ic_calendar_empty),
                contentDescription = null,
                modifier = Modifier.size(28.dp),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(titleResId),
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

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(subtitleResId),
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

        if (showScheduleCta) {
            Spacer(modifier = Modifier.height(20.dp))
            ScheduleMatchButton(onClick = onScheduleMatchClick)
        }
    }
}

@Composable
private fun NoGroupsMatchesPlaceholder(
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
private fun MatchesErrorState(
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

private data class MatchFilterChipItem(
    val filter: MatchListFilter,
    val labelResId: Int,
    val count: Int,
)

private fun sampleMatchesState(
    canScheduleMatches: Boolean = true,
    selectedFilter: MatchListFilter = MatchListFilter.ALL,
    matches: List<MatchCardUiModel> = sampleMatchCards(),
): MatchesUiState = MatchesUiState(
    isLoading = false,
    userFullName = "Eduardo Lima",
    groups = listOf(
        GroupOptionUiModel("g1", "Pelada de Quinta", GroupRole.ADMIN, allowMemberScheduling = false),
        GroupOptionUiModel("g2", "Racha da Firma", GroupRole.MEMBER, allowMemberScheduling = false),
    ),
    activeGroupId = "g1",
    activeGroupName = "Pelada de Quinta",
    activeGroupRole = if (canScheduleMatches) GroupRole.ADMIN else GroupRole.MEMBER,
    canScheduleMatches = canScheduleMatches,
    selectedFilter = selectedFilter,
    totalCount = 5,
    scheduledCount = if (matches.isEmpty() && selectedFilter == MatchListFilter.SCHEDULED) 0 else 1,
    completedCount = 3,
    cancelledCount = 1,
    filteredMatches = matches,
)

private fun sampleMatchCards(): List<MatchCardUiModel> = listOf(
    MatchCardUiModel(
        id = "m1",
        scheduleLabel = "Quinta, 26 Nov · 20:00",
        location = "Society Gol de Placa",
        status = MatchStatus.SCHEDULED,
        confirmedCount = 7,
        slots = 10,
    ),
    MatchCardUiModel(
        id = "m2",
        scheduleLabel = "Quinta, 17 Out · 20:00",
        location = "Society Gol de Placa",
        status = MatchStatus.COMPLETED,
        confirmedCount = 10,
        slots = 10,
    ),
    MatchCardUiModel(
        id = "m3",
        scheduleLabel = "Quinta, 10 Out · 20:00",
        location = "Society Gol de Placa",
        status = MatchStatus.COMPLETED,
        confirmedCount = 10,
        slots = 10,
    ),
    MatchCardUiModel(
        id = "m4",
        scheduleLabel = "Quinta, 03 Out · 20:00",
        location = "Society Gol de Placa",
        status = MatchStatus.CANCELLED,
        confirmedCount = 6,
        slots = 10,
    ),
    MatchCardUiModel(
        id = "m5",
        scheduleLabel = "Quinta, 26 Set · 20:00",
        location = "Society Gol de Placa",
        status = MatchStatus.COMPLETED,
        confirmedCount = 10,
        slots = 10,
    ),
)

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, showSystemUi = true)
@Composable
private fun MatchesAdminListPreview() {
    BabaLegendsTheme {
        MatchesContentPreviewWrapper(uiState = sampleMatchesState(canScheduleMatches = true))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, showSystemUi = true)
@Composable
private fun MatchesMemberNoSchedulePreview() {
    BabaLegendsTheme {
        MatchesContentPreviewWrapper(uiState = sampleMatchesState(canScheduleMatches = false))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, showSystemUi = true)
@Composable
private fun MatchesEmptyStatePreview() {
    BabaLegendsTheme {
        MatchesContentPreviewWrapper(
            uiState = sampleMatchesState(
                canScheduleMatches = true,
                selectedFilter = MatchListFilter.SCHEDULED,
                matches = emptyList(),
            ),
        )
    }
}

@Composable
private fun MatchesContentPreviewWrapper(uiState: MatchesUiState) {
    MatchesContent(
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
        onSelectFilter = {},
        onToggleSortDirection = {},
        onScheduleMatchClick = {},
        onViewMatchClick = {},
        onSelectTab = {},
        onLogout = {},
    )
}
