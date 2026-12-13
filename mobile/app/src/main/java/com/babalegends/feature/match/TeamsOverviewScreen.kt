package com.babalegends.feature.match

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.babalegends.core.theme.TeamARose
import com.babalegends.core.theme.TeamBBlue
import com.babalegends.core.theme.TeamCPurple
import com.babalegends.core.theme.TeamDOrange
import com.babalegends.core.theme.TextMuted
import com.babalegends.core.theme.TextPrimary
import com.babalegends.core.ui.PlayerCard
import com.babalegends.core.ui.PlayerCardSize
import com.babalegends.core.ui.asString
import com.babalegends.data.dto.CardResponseDto
import com.babalegends.data.dto.TeamResponseDto

/**
 * Resolves the accent color for a drawn team by its name (`A`..`D`), falling back by index.
 */
internal fun resolveTeamAccentColor(teamName: String, fallbackIndex: Int = 0): Color {
    return when (teamName.trim().uppercase()) {
        "A" -> TeamARose
        "B" -> TeamBBlue
        "C" -> TeamCPurple
        "D" -> TeamDOrange
        else -> when (fallbackIndex % 4) {
            0 -> TeamARose
            1 -> TeamBBlue
            2 -> TeamCPurple
            else -> TeamDOrange
        }
    }
}

@Composable
fun TeamsOverviewScreen(
    matchId: String,
    onBack: () -> Unit,
    viewModel: TeamsOverviewViewModel = hiltViewModel<TeamsOverviewViewModel, TeamsOverviewViewModel.Factory>(
        creationCallback = { factory -> factory.create(matchId) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TeamsOverviewContent(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::loadTeams,
        onSelectTeam = viewModel::selectTeam,
    )
}

@Composable
fun TeamsOverviewContent(
    uiState: TeamsOverviewUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onSelectTeam: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        TeamsOverviewTopBar(onBack = onBack)

        val selectedTeam = uiState.selectedTeam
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
                TeamsOverviewNotFoundState(onBack = onBack)
            }

            uiState.errorMessage != null -> {
                TeamsOverviewErrorState(
                    message = uiState.errorMessage.asString(),
                    onRetry = onRetry,
                )
            }

            uiState.teams.isEmpty() || selectedTeam == null -> {
                TeamsOverviewEmptyState()
            }

            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item(
                        key = "team_selector_bar",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        TeamSegmentedBar(
                            teams = uiState.teams,
                            selectedTeamIndex = uiState.selectedTeamIndex,
                            onSelectTeam = onSelectTeam,
                        )
                    }

                    item(
                        key = "team_summary_bar",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        TeamSummaryBar(
                            playerCount = selectedTeam.players.size,
                            averageRating = selectedTeam.averageRating,
                        )
                    }

                    items(
                        items = selectedTeam.players,
                        key = { player -> player.userId },
                    ) { player ->
                        PlayerCard(
                            card = player,
                            size = PlayerCardSize.OVERVIEW_FULL,
                            isCurrentUser = player.userId == uiState.currentUserId,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TeamsOverviewTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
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
            text = stringResource(R.string.teams_overview_title),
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
private fun TeamSegmentedBar(
    teams: List<TeamResponseDto>,
    selectedTeamIndex: Int,
    onSelectTeam: (Int) -> Unit,
) {
    val barShape = RoundedCornerShape(12.dp)
    val isScrollable = teams.size > 2

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(barShape)
            .background(SurfaceDark)
            .border(width = 1.dp, color = BorderSubtle, shape = barShape)
            .padding(5.dp),
    ) {
        if (isScrollable) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                teams.forEachIndexed { index, team ->
                    TeamSegmentedTab(
                        teamName = team.name,
                        accentColor = resolveTeamAccentColor(team.name, fallbackIndex = index),
                        isSelected = index == selectedTeamIndex,
                        onClick = { onSelectTeam(index) },
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(min = 104.dp),
                        horizontalPadding = 18.dp,
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                teams.forEachIndexed { index, team ->
                    TeamSegmentedTab(
                        teamName = team.name,
                        accentColor = resolveTeamAccentColor(team.name, fallbackIndex = index),
                        isSelected = index == selectedTeamIndex,
                        onClick = { onSelectTeam(index) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        horizontalPadding = 12.dp,
                    )
                }
            }
        }
    }
}

@Composable
private fun TeamSegmentedTab(
    teamName: String,
    accentColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    val tabShape = RoundedCornerShape(8.dp)
    val backgroundColor = if (isSelected) SurfaceHigh else Color.Transparent
    val borderColor = if (isSelected) accentColor else Color.Transparent

    Row(
        modifier = modifier
            .clip(tabShape)
            .background(backgroundColor)
            .border(width = 1.dp, color = borderColor, shape = tabShape)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { selected = isSelected }
            .padding(horizontal = horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(accentColor),
        )
        Text(
            text = stringResource(R.string.match_detail_team_name, teamName),
            maxLines = 1,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = if (isSelected) TextPrimary else TextMuted,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )
    }
}

@Composable
private fun TeamSummaryBar(
    playerCount: Int,
    averageRating: Int,
) {
    val barShape = RoundedCornerShape(12.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(barShape)
            .background(SurfaceDark)
            .border(width = 1.dp, color = BorderSubtle, shape = barShape),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SummaryStatCell(
            label = stringResource(R.string.teams_overview_players_label),
            value = playerCount.toString(),
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(BorderSubtle),
        )
        SummaryStatCell(
            label = stringResource(R.string.teams_overview_average_label),
            value = averageRating.toString(),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SummaryStatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                color = TextMuted,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = TextStyle(
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 24.sp,
                color = TextPrimary,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )
    }
}

@Composable
private fun TeamsOverviewEmptyState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.teams_overview_empty_title),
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
            text = stringResource(R.string.teams_overview_empty_subtitle),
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
    }
}

@Composable
private fun TeamsOverviewNotFoundState(onBack: () -> Unit) {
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
                text = stringResource(R.string.teams_overview_not_found_back),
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
private fun TeamsOverviewErrorState(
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

private object TeamsOverviewPreviewData {
    val teamAPlayers = listOf(
        CardResponseDto("u1", "Eduardo Lima", null, 75, 78, 74, 76, 75, 70, 77, true),
        CardResponseDto("u2", "Carlos Souza", null, 70, 68, 74, 72, 66, 70, 70, true),
        CardResponseDto("u3", "Bruno Costa", null, 66, 60, 72, 70, 62, 64, 68, true),
        CardResponseDto("u4", "Joao Ferreira", null, 62, 66, 58, 60, 64, 56, 68, true),
        CardResponseDto("u5", "Henrique Alves", null, 51, 54, 48, 52, 50, 49, 53, true),
    )

    val teamBPlayers = listOf(
        CardResponseDto("u6", "Ana Silva", null, 88, 90, 86, 89, 91, 78, 84, true),
        CardResponseDto("u7", "Igor Pereira", null, 78, 82, 76, 75, 80, 68, 79, true),
        CardResponseDto("u8", "Gabriel Santos", null, 64, 66, 62, 65, 63, 60, 66, true),
        CardResponseDto("u9", "Felipe Rocha", null, 58, 60, 56, 57, 59, 55, 61, true),
        CardResponseDto("u10", "Diego Almeida", null, 54, 55, 52, 54, 53, 51, 58, true),
    )

    val twoTeams = listOf(
        TeamResponseDto(id = "t1", name = "A", averageRating = 65, players = teamAPlayers),
        TeamResponseDto(id = "t2", name = "B", averageRating = 68, players = teamBPlayers),
    )

    val fourTeams = listOf(
        TeamResponseDto(id = "t1", name = "A", averageRating = 65, players = teamAPlayers),
        TeamResponseDto(id = "t2", name = "B", averageRating = 68, players = teamBPlayers),
        TeamResponseDto(id = "t3", name = "C", averageRating = 72, players = teamAPlayers),
        TeamResponseDto(id = "t4", name = "D", averageRating = 64, players = teamBPlayers),
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, heightDp = 884)
@Composable
private fun TeamsOverviewTwoTeamsPreview() {
    BabaLegendsTheme {
        TeamsOverviewContent(
            uiState = TeamsOverviewUiState(
                matchId = "m1",
                isLoading = false,
                currentUserId = "u1",
                teams = TeamsOverviewPreviewData.twoTeams,
                selectedTeamIndex = 0,
            ),
            onBack = {},
            onRetry = {},
            onSelectTeam = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, heightDp = 884)
@Composable
private fun TeamsOverviewFourTeamsScrollPreview() {
    BabaLegendsTheme {
        TeamsOverviewContent(
            uiState = TeamsOverviewUiState(
                matchId = "m1",
                isLoading = false,
                currentUserId = "u1",
                teams = TeamsOverviewPreviewData.fourTeams,
                selectedTeamIndex = 2,
            ),
            onBack = {},
            onRetry = {},
            onSelectTeam = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, heightDp = 640)
@Composable
private fun TeamsOverviewEmptyPreview() {
    BabaLegendsTheme {
        TeamsOverviewContent(
            uiState = TeamsOverviewUiState(
                matchId = "m1",
                isLoading = false,
                teams = emptyList(),
            ),
            onBack = {},
            onRetry = {},
            onSelectTeam = {},
        )
    }
}
