package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class TeamResponseDto(
    val id: String,
    val name: String,
    val averageRating: Int,
    val players: List<CardResponseDto>,
)
