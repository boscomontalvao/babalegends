package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class AttendanceResponseDto(
    val userId: String,
    val name: String,
    val picture: String? = null,
    val status: AttendanceStatus,
    val respondedAt: String? = null,
)
