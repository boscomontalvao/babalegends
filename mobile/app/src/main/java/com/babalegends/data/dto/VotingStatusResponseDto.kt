package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class VotingStatusResponseDto(
    val open: Boolean,
    val hasVoted: Boolean,
    val votingClosesAt: String? = null,
)
