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
import com.babalegends.feature.home.HomeScreen
import com.babalegends.feature.match.MatchDetailScreen
import com.babalegends.feature.match.MatchesScreen
import com.babalegends.feature.match.TeamRevealScreen
import com.babalegends.feature.match.TeamsOverviewScreen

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
                    onNavigateToMatches = {
                        if (backStack.lastOrNull() !is MatchesRoute) {
                            backStack.add(MatchesRoute)
                        }
                    },
                    onNavigateToMatchDetail = { matchId ->
                        val target = MatchDetailRoute(matchId = matchId)
                        if (backStack.lastOrNull() != target) {
                            backStack.add(target)
                        }
                    },
                )
            }
            entry<MatchesRoute> {
                MatchesScreen(
                    onNavigateHome = {
                        if (backStack.none { it is HomeRoute }) {
                            backStack.add(0, HomeRoute)
                        }
                        backStack.removeAll { it is MatchesRoute }
                    },
                    onNavigateToMatchDetail = { matchId ->
                        val target = MatchDetailRoute(matchId = matchId)
                        if (backStack.lastOrNull() != target) {
                            backStack.add(target)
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
        },
    )
}
