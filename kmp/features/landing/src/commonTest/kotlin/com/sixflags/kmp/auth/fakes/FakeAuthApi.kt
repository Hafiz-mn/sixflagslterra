package com.sixflags.kmp.auth.fakes

import com.sixflags.kmp.auth.data.api.auth.AuthApi
import com.sixflags.kmp.auth.data.api.auth.model.TokenApiModel
import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.core.test.FakeApi

internal class FakeAuthApi(
    override val isError: Boolean = false,
) : AuthApi, FakeApi {

    internal companion object {
        val fakeAuthToken: TokenApiModel = TokenApiModel("token123", expiresIn = 2592000L)
    }

    override suspend fun authenticate(): ApiResult<TokenApiModel> = apiResult { fakeAuthToken }
}
