package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class RespondAttendanceRequestDto(
    val status: AttendanceStatus,
)
