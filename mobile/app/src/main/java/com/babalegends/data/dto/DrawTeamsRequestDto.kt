package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class DrawTeamsRequestDto(
    val teamCount: Int,
)
