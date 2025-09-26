package com.sixflags.kmp.core.api.domain

import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.RepositoryError.Generic
import com.sixflags.kmp.core.domain.RepositoryError.Network
import com.sixflags.kmp.core.domain.RepositoryError.Server
import com.sixflags.kmp.core.model.ApiException
import com.sixflags.kmp.core.model.UnauthorisedException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.utils.io.errors.IOException

fun RepositoryError.Companion.fromException(
    e: Throwable,
    message: String?,
    responseCode: Int? = null,
): RepositoryError {
    val bundledMessage = message ?: e.message
    return when (e) {
        is ApiException, is UnauthorisedException -> Server(e, bundledMessage, responseCode)
        is HttpRequestTimeoutException -> Server(e, bundledMessage, responseCode)
        is IOException -> Network(e)
        else -> Generic(e, bundledMessage)
    }
}
