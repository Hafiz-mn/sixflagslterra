package com.sixflags.kmp.auth.data.api.auth

import com.sixflags.kmp.auth.data.api.auth.model.TokenApiModel
import com.sixflags.kmp.core.api.data.api.core.ApiConstants.GRANT_CREDENTIALS
import com.sixflags.kmp.core.api.data.api.core.ApiConstants.SCOPE_MOBILE
import com.sixflags.kmp.core.api.data.api.core.ApiKeys.KEY_AUTHORIZATION
import com.sixflags.kmp.core.api.data.api.core.ApiKeys.KEY_GRANT_TYPE
import com.sixflags.kmp.core.api.data.api.core.ApiKeys.KEY_SCOPE
import com.sixflags.kmp.core.api.data.api.core.Endpoints.AUTH
import com.sixflags.kmp.core.api.data.api.core.execute
import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.core.api.data.api.core.post
import com.sixflags.kmp.core.environment.EnvironmentUtils
import io.ktor.client.HttpClient
import io.ktor.client.request.forms.FormDataContent
import io.ktor.http.Parameters
import io.ktor.util.encodeBase64

internal interface AuthApi {

    suspend fun authenticate(): ApiResult<TokenApiModel>
}

internal class DefaultAuthApi(
    private val client: HttpClient,
) : AuthApi {

    override suspend fun authenticate(): ApiResult<TokenApiModel> {
        val authorization = EnvironmentUtils.getAuthorizationToken().encodeBase64()
        val body = FormDataContent(
            Parameters.build {
                append(KEY_GRANT_TYPE, GRANT_CREDENTIALS)
                append(KEY_SCOPE, SCOPE_MOBILE)
            },
        )
        return client.execute {
            post(
                endpoint = AUTH,
                headers = mapOf(KEY_AUTHORIZATION to "Basic $authorization"),
                formDataContentBody = body,
            )
        }
    }
}
