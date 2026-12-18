package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateMatchRequestDto(
    val scheduledAt: String,
    val location: String,
    val slots: Int,
)
