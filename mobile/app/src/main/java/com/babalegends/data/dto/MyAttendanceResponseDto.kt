package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class MyAttendanceResponseDto(
    val matchId: String,
    val status: AttendanceStatus,
    val respondedAt: String? = null,
)
