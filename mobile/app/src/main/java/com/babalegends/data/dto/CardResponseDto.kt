package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class CardResponseDto(
    val userId: String,
    val name: String,
    val pictureUrl: String? = null,
    val overall: Int,
    val pace: Int,
    val shooting: Int,
    val passing: Int,
    val dribbling: Int,
    val defending: Int,
    val physicality: Int,
    val calibrated: Boolean? = null,
)
