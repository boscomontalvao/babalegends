package com.babalegends.core.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.babalegends.feature.auth.AuthScreen
import com.babalegends.feature.card.MyCardScreen
import com.babalegends.feature.group.GroupSettingsScreen
import com.babalegends.feature.group.MembersScreen
import com.babalegends.feature.home.HomeScreen
import com.babalegends.feature.match.EditMatchScreen
import com.babalegends.feature.match.MatchDetailScreen
import com.babalegends.feature.match.MatchesScreen
import com.babalegends.feature.match.ScheduleMatchScreen
import com.babalegends.feature.match.TeamRevealScreen
import com.babalegends.feature.match.TeamsOverviewScreen
import com.babalegends.feature.profile.ProfileScreen
import com.babalegends.feature.vote.VoteScreen

@Composable
fun BabaLegendsNavDisplay(
    sessionViewModel: AppSessionViewModel = hiltViewModel(),
) {
    val sessionState by sessionViewModel.uiState.collectAsStateWithLifecycle()

    if (sessionState is AppSessionUiState.Loading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        )
        return
    }

    val initialRoute: NavKey = if (sessionState is AppSessionUiState.Authenticated) {
        HomeRoute
    } else {
        AuthRoute
    }
    val backStack = rememberNavBackStack(initialRoute)

    LaunchedEffect(sessionState) {
        when (sessionState) {
            AppSessionUiState.Authenticated -> {
                if (backStack.isEmpty() || backStack.any { it is AuthRoute }) {
                    backStack.add(HomeRoute)
                    backStack.removeAll { it is AuthRoute }
                }
            }
            AppSessionUiState.Unauthenticated -> {
                if (backStack.lastOrNull() !is AuthRoute || backStack.size != 1) {
                    backStack.add(AuthRoute)
                    backStack.removeAll { it !is AuthRoute }
                }
            }
            AppSessionUiState.Loading -> Unit
        }
    }

    val navigateHome: () -> Unit = {
        if (backStack.none { it is HomeRoute }) {
            backStack.add(0, HomeRoute)
        }
        backStack.removeAll { it is MatchesRoute || it is MembersRoute || it is MyCardRoute }
    }

    val navigateToGroupSettings: (String) -> Unit = { groupId ->
        val target = GroupSettingsRoute(groupId = groupId)
        if (backStack.lastOrNull() != target) {
            backStack.add(target)
        }
    }

    val navigateToMatches: () -> Unit = {
        backStack.removeAll { it is MembersRoute || it is MyCardRoute }
        if (backStack.lastOrNull() !is MatchesRoute) {
            backStack.removeAll { it is MatchesRoute }
            backStack.add(MatchesRoute)
        }
    }
    val navigateToMembers: () -> Unit = {
        backStack.removeAll { it is MatchesRoute || it is MyCardRoute }
        if (backStack.lastOrNull() !is MembersRoute) {
            backStack.removeAll { it is MembersRoute }
            backStack.add(MembersRoute)
        }
    }
    val navigateToMyCard: () -> Unit = {
        backStack.removeAll { it is MatchesRoute || it is MembersRoute }
        if (backStack.lastOrNull() !is MyCardRoute) {
            backStack.removeAll { it is MyCardRoute }
            backStack.add(MyCardRoute)
        }
    }
    val navigateToProfile: () -> Unit = {
        if (backStack.lastOrNull() !is ProfileRoute) {
            backStack.add(ProfileRoute)
        }
    }

    NavDisplay(
        backStack = backStack,
        onBack = {
            if (backStack.size > 1) {
                backStack.removeLastOrNull()
            }
        },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<AuthRoute> {
                AuthScreen()
            }
            entry<HomeRoute> {
                HomeScreen(
                    onNavigateToGroupSettings = navigateToGroupSettings,
                    onNavigateToMatches = navigateToMatches,
                    onNavigateToMembers = navigateToMembers,
                    onNavigateToMyCard = navigateToMyCard,
                    onNavigateToMatchDetail = { matchId ->
                        val target = MatchDetailRoute(matchId = matchId)
                        if (backStack.lastOrNull() != target) {
                            backStack.add(target)
                        }
                    },
                    onNavigateToProfile = navigateToProfile,
                )
            }
            entry<GroupSettingsRoute> { route ->
                GroupSettingsScreen(
                    groupId = route.groupId,
                    onBack = {
                        if (backStack.size > 1) {
                            backStack.removeLastOrNull()
                        }
                    }
                )
            }
            entry<MatchesRoute> {
                MatchesScreen(
                    onNavigateToGroupSettings = navigateToGroupSettings,
                    onNavigateHome = navigateHome,
                    onNavigateToMembers = navigateToMembers,
                    onNavigateToMyCard = navigateToMyCard,
                    onNavigateToMatchDetail = { matchId ->
                        val target = MatchDetailRoute(matchId = matchId)
                        if (backStack.lastOrNull() != target) {
                            backStack.add(target)
                        }
                    },
                    onNavigateToScheduleMatch = { groupId ->
                        val target = ScheduleMatchRoute(groupId = groupId)
                        if (backStack.lastOrNull() != target) {
                            backStack.add(target)
                        }
                    },
                    onNavigateToProfile = navigateToProfile,
                )
            }
            entry<MembersRoute> {
                MembersScreen(
                    onNavigateToGroupSettings = navigateToGroupSettings,
                    onNavigateHome = navigateHome,
                    onNavigateToMatches = navigateToMatches,
                    onNavigateToMyCard = navigateToMyCard,
                    onNavigateToProfile = navigateToProfile,
                )
            }
            entry<MyCardRoute> {
                MyCardScreen(
                    onNavigateToGroupSettings = navigateToGroupSettings,
                    onNavigateHome = navigateHome,
                    onNavigateToMatches = navigateToMatches,
                    onNavigateToMembers = navigateToMembers,
                    onNavigateToProfile = navigateToProfile,
                )
            }
            entry<ProfileRoute> {
                ProfileScreen(
                    onBack = {
                        if (backStack.size > 1) {
                            backStack.removeLastOrNull()
                        }
                    },
                )
            }
            entry<MatchDetailRoute> { route ->
                MatchDetailScreen(
                    matchId = route.matchId,
                    onBack = {
                        if (backStack.size > 1) {
                            backStack.removeLastOrNull()
                        }
                    },
                    onEditMatchClick = { matchId ->
                        val target = EditMatchRoute(matchId = matchId)
                        if (backStack.lastOrNull() != target) {
                            backStack.add(target)
                        }
                    },
                    onRevealTeamsClick = { matchId ->
                        val target = TeamRevealRoute(matchId = matchId)
                        if (backStack.lastOrNull() != target) {
                            backStack.add(target)
                        }
                    },
                    onViewTeamsClick = { matchId ->
                        val target = TeamsOverviewRoute(matchId = matchId)
                        if (backStack.lastOrNull() != target) {
                            backStack.add(target)
                        }
                    },
                    onVoteClick = { matchId ->
                        val target = VoteRoute(matchId = matchId)
                        if (backStack.lastOrNull() != target) {
                            backStack.add(target)
                        }
                    },
                )
            }
            entry<ScheduleMatchRoute> { route ->
                ScheduleMatchScreen(
                    groupId = route.groupId,
                    onClose = {
                        if (backStack.size > 1) {
                            backStack.removeLastOrNull()
                        }
                    },
                    onMatchCreated = { createdMatchId ->
                        backStack.removeAll { it is ScheduleMatchRoute }
                        val target = MatchDetailRoute(matchId = createdMatchId)
                        if (backStack.lastOrNull() != target) {
                            backStack.add(target)
                        }
                    },
                )
            }
            entry<EditMatchRoute> { route ->
                EditMatchScreen(
                    matchId = route.matchId,
                    onClose = {
                        if (backStack.size > 1) {
                            backStack.removeLastOrNull()
                        }
                    },
                    onMatchUpdated = {
                        backStack.removeAll { it is EditMatchRoute }
                    },
                )
            }
            entry<TeamsOverviewRoute> { route ->
                TeamsOverviewScreen(
                    matchId = route.matchId,
                    onBack = {
                        if (backStack.size > 1) {
                            backStack.removeLastOrNull()
                        }
                    },
                )
            }
            entry<TeamRevealRoute> { route ->
                val openOverviewReplacingReveal = {
                    val target = TeamsOverviewRoute(matchId = route.matchId)
                    backStack.removeAll { it is TeamRevealRoute }
                    if (backStack.lastOrNull() != target) {
                        backStack.add(target)
                    }
                }
                TeamRevealScreen(
                    matchId = route.matchId,
                    onBackToMatch = {
                        if (backStack.size > 1) {
                            backStack.removeLastOrNull()
                        }
                    },
                    onNavigateToOverview = openOverviewReplacingReveal,
                    onRedirectToOverview = openOverviewReplacingReveal,
                )
            }
            entry<VoteRoute> { route ->
                VoteScreen(
                    matchId = route.matchId,
                    onBack = {
                        if (backStack.size > 1) {
                            backStack.removeLastOrNull()
                        }
                    },
                    onVotesSubmitted = {
                        backStack.removeAll { it is VoteRoute }
                    },
                )
            }
        },
    )
}
