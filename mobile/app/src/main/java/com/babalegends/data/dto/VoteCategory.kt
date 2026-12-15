package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
enum class VoteCategory {
    OVERALL,
    PACE,
    SHOOTING,
    PASSING,
    DRIBBLING,
    DEFENDING,
    PHYSICALITY,
}
