package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class UpdateMatchRequestDto(
    val scheduledAt: String? = null,
    val location: String? = null,
    val slots: Int? = null,
)
