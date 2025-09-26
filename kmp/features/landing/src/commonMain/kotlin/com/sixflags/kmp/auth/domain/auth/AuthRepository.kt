package com.sixflags.kmp.auth.domain.auth

import com.sixflags.kmp.auth.data.api.auth.AuthApi
import com.sixflags.kmp.auth.data.api.auth.model.TokenApiModel
import com.sixflags.kmp.core.api.data.api.core.model.asRepositoryResult
import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.api.domain.flatMap
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.data.local.AuthDao
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.DispatcherProvider
import kotlinx.coroutines.withContext

internal interface AuthRepository {

    suspend fun authenticate(): RepositoryResult<Unit>

    suspend fun signOut()
}

internal class DefaultAuthRepository(
    private val dispatcherProvider: DispatcherProvider,
    private val authApi: AuthApi,
    private val authDao: AuthDao,
    private val dateTimeProvider: DateTimeProvider,
) : AuthRepository {

    override suspend fun authenticate(): RepositoryResult<Unit> {
        val now = dateTimeProvider.now()
        return if (authDao.isTokenExpired(now)) {
            fetchAuthentication()
                .onSuccess(::cacheAuthToken)
                // Flat mapping to Unit, as callers of this function don't need any kind of data returned. Best to keep this internal to data sources.
                .flatMap {}
        } else {
            RepositoryResult.success(Unit)
        }
    }

    private suspend fun fetchAuthentication(): RepositoryResult<TokenApiModel> =
        withContext(dispatcherProvider.io()) {
            authApi.authenticate().asRepositoryResult()
        }

    private fun cacheAuthToken(apiModel: TokenApiModel) {
        val now = dateTimeProvider.now()
        authDao.cacheToken(now, apiModel.accessToken, apiModel.expiresIn)
    }

    override suspend fun signOut() {
        authDao.clear()
    }
}
