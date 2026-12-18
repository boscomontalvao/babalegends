package com.babalegends.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object AuthRoute : NavKey

@Serializable
data object HomeRoute : NavKey

@Serializable
data class GroupSettingsRoute(val groupId: String): NavKey

@Serializable
data object MatchesRoute : NavKey

@Serializable
data object MembersRoute : NavKey

@Serializable
data class MatchDetailRoute(val matchId: String) : NavKey

@Serializable
data class ScheduleMatchRoute(val groupId: String) : NavKey

@Serializable
data class EditMatchRoute(val matchId: String) : NavKey

@Serializable
data class TeamsOverviewRoute(val matchId: String) : NavKey

@Serializable
data class TeamRevealRoute(val matchId: String) : NavKey

@Serializable
data class VoteRoute(val matchId: String) : NavKey

@Serializable
data object MyCardRoute : NavKey

@Serializable
data object ProfileRoute : NavKey
