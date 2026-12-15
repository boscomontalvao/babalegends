package com.babalegends.data.repository

import com.babalegends.R
import com.babalegends.core.network.ApiError
import com.babalegends.core.network.ApiErrorMapper
import com.babalegends.core.session.SessionStorage
import com.babalegends.data.api.AuthApi
import com.babalegends.data.dto.LoginRequestDto
import com.babalegends.data.dto.RegisterRequestDto
import com.babalegends.data.dto.UserResponseDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

sealed interface RegistrationResult {
    val user: UserResponseDto

    data class Authenticated(override val user: UserResponseDto) : RegistrationResult

    data class RequiresManualLogin(override val user: UserResponseDto) : RegistrationResult
}

@Singleton
class AuthRepository @Inject constructor(
    private val authApi: AuthApi,
    private val sessionStorage: SessionStorage,
    private val apiErrorMapper: ApiErrorMapper,
) {
    val isAuthenticated: Flow<Boolean> = sessionStorage.isAuthenticated

    private val _loggedUserUpdates = MutableSharedFlow<UserResponseDto>(extraBufferCapacity = 1)
    val loggedUserUpdates: SharedFlow<UserResponseDto> = _loggedUserUpdates.asSharedFlow()

    private val userCacheMutex = Mutex()
    private var cachedAccessToken: String? = null
    private var cachedLoggedUser: UserResponseDto? = null

    suspend fun loginUser(email: String, password: String) {
        val trimmedEmail = email.trim()
        val response = try {
            authApi.loginUser(LoginRequestDto(email = trimmedEmail, password = password))
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }

        if (!response.isSuccessful) {
            if (response.code() == HTTP_UNAUTHORIZED) {
                throw ApiError.Unauthorized(messageResId = R.string.error_invalid_credentials)
            }
            throw apiErrorMapper.mapApiError(HttpException(response))
        }

        val token = extractBearerToken(response.headers()[AUTHORIZATION_HEADER])
            ?: throw ApiError.Unexpected(messageResId = R.string.error_missing_auth_token)

        userCacheMutex.withLock {
            cachedAccessToken = null
            cachedLoggedUser = null
        }
        sessionStorage.saveAccessToken(token)
    }

    suspend fun registerUser(name: String, email: String, password: String): RegistrationResult {
        val trimmedName = name.trim()
        val trimmedEmail = email.trim()

        val createdUser = try {
            authApi.registerUser(
                RegisterRequestDto(
                    name = trimmedName,
                    email = trimmedEmail,
                    password = password,
                ),
            )
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            val mappedError = apiErrorMapper.mapApiError(throwable)
            if (mappedError is ApiError.Conflict) {
                throw ApiError.Conflict(
                    detailMessage = null,
                    messageResId = R.string.error_email_already_registered,
                )
            }
            throw mappedError
        }

        return try {
            loginUser(email = trimmedEmail, password = password)
            RegistrationResult.Authenticated(createdUser)
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            RegistrationResult.RequiresManualLogin(createdUser)
        }
    }

    suspend fun getLoggedUser(): UserResponseDto {
        val currentToken = sessionStorage.getAccessToken()
        return userCacheMutex.withLock {
            val existingUser = cachedLoggedUser
            if (currentToken != null && currentToken == cachedAccessToken && existingUser != null) {
                return@withLock existingUser
            }
            val fetchedUser = try {
                authApi.getLoggedUser()
            } catch (throwable: Throwable) {
                if (throwable is CancellationException) throw throwable
                throw apiErrorMapper.mapApiError(throwable)
            }
            if (currentToken != null) {
                cachedAccessToken = currentToken
                cachedLoggedUser = fetchedUser
            }
            fetchedUser
        }
    }

    suspend fun updateCachedLoggedUser(user: UserResponseDto) {
        val currentToken = sessionStorage.getAccessToken()
        userCacheMutex.withLock {
            if (currentToken != null) {
                cachedAccessToken = currentToken
                cachedLoggedUser = user
            }
        }
        _loggedUserUpdates.tryEmit(user)
    }

    suspend fun logoutUser() {
        userCacheMutex.withLock {
            cachedAccessToken = null
            cachedLoggedUser = null
        }
        sessionStorage.clearSession()
    }

    private fun extractBearerToken(authorizationHeader: String?): String? {
        if (authorizationHeader == null) return null
        if (!authorizationHeader.startsWith(BEARER_PREFIX, ignoreCase = true)) return null
        return authorizationHeader.substring(BEARER_PREFIX.length).trim().takeIf { it.isNotEmpty() }
    }

    companion object {
        private const val AUTHORIZATION_HEADER = "Authorization"
        private const val BEARER_PREFIX = "Bearer "
        private const val HTTP_UNAUTHORIZED = 401
    }
}
