package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequestDto(
    val name: String,
    val email: String,
    val password: String,
) {
    override fun toString(): String = "RegisterRequestDto(name=$name, email=$email, password=[REDACTED])"
}
