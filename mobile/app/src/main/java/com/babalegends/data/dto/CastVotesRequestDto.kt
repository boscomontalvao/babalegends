package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class CastVotesRequestDto(
    val ratings: List<PlayerRatingRequestDto>,
)
