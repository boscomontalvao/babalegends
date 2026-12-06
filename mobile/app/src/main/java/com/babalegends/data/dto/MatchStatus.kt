package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
enum class MatchStatus {
    SCHEDULED,
    CANCELLED,
    COMPLETED,
}
