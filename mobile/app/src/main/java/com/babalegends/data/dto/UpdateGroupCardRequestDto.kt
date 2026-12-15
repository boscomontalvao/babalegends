package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class UpdateGroupCardRequestDto(
    val overall: Int? = null,
    val attributes: Map<VoteCategory, Int>? = null,
)
