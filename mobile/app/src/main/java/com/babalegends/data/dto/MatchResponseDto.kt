package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class MatchResponseDto(
    val id: String,
    val groupId: String,
    val scheduledAt: String,
    val location: String,
    val slots: Int,
    val status: MatchStatus,
    val confirmedCount: Long,
)
