package com.sixflags.kmp.auth.data.api.auth

import com.sixflags.kmp.auth.data.api.auth.model.TokenApiModel
import com.sixflags.kmp.core.api.data.api.core.ApiKeys.KEY_AUTHORIZATION
import com.sixflags.kmp.core.api.data.api.core.ApiPath.MOBILE_API
import com.sixflags.kmp.core.api.data.api.core.model.ApiResult.Success
import com.sixflags.kmp.core.data.local.AuthDao
import com.sixflags.kmp.core.utils.DateTimeProvider
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.plugin
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.content.TextContent
import io.ktor.http.HttpStatusCode.Companion.Unauthorized

class AuthInterceptor internal constructor(
    private val client: HttpClient,
    private val authApi: AuthApi,
    private val authDao: AuthDao,
    private val dateTimeProvider: DateTimeProvider,
) {

    fun install() {
        client.plugin(HttpSend).intercept { request ->
            if (request.url.pathSegments[1] == MOBILE_API) {
                // If the token has expired, fetch a new token
                if (shouldFetchToken()) {
                    fetchToken()
                }
                (request.body as? TextContent)?.text
                // Add the auth token to requests originating from the [MOBILE_API] endpoint
                request.appendToken()
                // Attempt to make the request to verify if the call succeeds before continuing.
                // If the request returns [Unauthorized], fetch a new token, update the request
                // with the new token and return a new execution of the updated request.
                // Otherwise, return the first executed request. (which is _not_ [Unauthorized]).
                val call = execute(request)
                if (call.response.status == Unauthorized) {
                    fetchToken()
                    request.appendToken()
                    execute(request)
                } else {
                    call
                }
            } else {
                execute(request)
            }
        }
    }

    /**
     * Appends the current value of the auth token from [authDao] to the HttpRequest
     */
    private fun HttpRequestBuilder.appendToken(): HttpRequestBuilder = apply {
        header(
            key = KEY_AUTHORIZATION,
            value = "Bearer ${authDao.authToken}",
        )
    }

    private fun shouldFetchToken(): Boolean {
        val now = dateTimeProvider.now()
        return authDao.isTokenExpired(now)
    }

    private suspend fun fetchToken() {
        when (val result = authApi.authenticate()) {
            is Success -> cacheAuthToken(result.data)
            else -> authDao.clear()
        }
    }

    private fun cacheAuthToken(apiModel: TokenApiModel) {
        val now = dateTimeProvider.now()
        authDao.cacheToken(now, apiModel.accessToken, apiModel.expiresIn)
    }
}
