package com.babalegends.core.network

import com.babalegends.BuildConfig
import com.babalegends.core.session.SessionStorage
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Attaches the Bearer token to protected API requests and clears the session on 401 responses.
 */
@Singleton
class AuthInterceptor @Inject constructor(
    private val sessionStorage: SessionStorage,
) : Interceptor {

    private val apiBaseUrlPrefix: String = BuildConfig.API_BASE_URL.trimEnd('/') + "/"
    private val authUrlPrefix: String = "${apiBaseUrlPrefix}auth/"

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val requestUrl = originalRequest.url.toString()
        val isProtectedApiCall = isApiRequest(requestUrl) && !isAuthRequest(requestUrl)

        val requestToSend = if (isProtectedApiCall) {
            val token = sessionStorage.readAccessTokenBlocking()
            if (token != null) {
                originalRequest.newBuilder()
                    .header(AUTHORIZATION_HEADER, "$BEARER_PREFIX$token")
                    .build()
            } else {
                originalRequest
            }
        } else {
            originalRequest
        }

        val response = chain.proceed(requestToSend)
        if (isProtectedApiCall && response.code == HTTP_UNAUTHORIZED) {
            sessionStorage.clearSessionBlocking()
        }
        return response
    }

    private fun isApiRequest(requestUrl: String): Boolean = requestUrl.startsWith(apiBaseUrlPrefix)

    private fun isAuthRequest(requestUrl: String): Boolean = requestUrl.startsWith(authUrlPrefix)

    companion object {
        private const val AUTHORIZATION_HEADER = "Authorization"
        private const val BEARER_PREFIX = "Bearer "
        private const val HTTP_UNAUTHORIZED = 401
    }
}
