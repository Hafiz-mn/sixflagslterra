package com.sixflags.kmp.utils

import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.RepositoryError.Generic
import com.sixflags.kmp.core.domain.RepositoryError.Network
import com.sixflags.kmp.core.domain.RepositoryError.Server
import com.sixflags.kmp.core.model.ApiException
import com.sixflags.kmp.core.model.UnauthorisedException
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.ERROR_DEFAULT_FAILEDCONNECTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.ERROR_DEFAULT_GENERAL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.ERROR_DEFAULT_UNAUTHORIZED
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.StringResolver

internal class DefaultErrorHandler(
    private val stringResolver: StringResolver,
) : ErrorHandler {

    override fun getErrorMessage(throwable: Throwable): String {
        return when (throwable) {
            is ApiException -> stringResolver.resolve(ERROR_DEFAULT_FAILEDCONNECTION)
            is UnauthorisedException -> stringResolver.resolve(ERROR_DEFAULT_UNAUTHORIZED)
            else -> stringResolver.resolve(ERROR_DEFAULT_GENERAL)
        }
    }

    override fun getErrorMessage(error: RepositoryError): String {
        val bundledMessage = error.message
        return when (error) {
            is Generic -> bundledMessage ?: stringResolver.resolve(ERROR_DEFAULT_GENERAL)
            is Network -> bundledMessage ?: stringResolver.resolve(ERROR_DEFAULT_FAILEDCONNECTION)
            is Server -> bundledMessage ?: stringResolver.resolve(ERROR_DEFAULT_FAILEDCONNECTION)
        }
    }
}
