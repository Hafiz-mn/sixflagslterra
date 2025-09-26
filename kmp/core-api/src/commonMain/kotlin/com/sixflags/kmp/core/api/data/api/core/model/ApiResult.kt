package com.sixflags.kmp.core.api.data.api.core.model

import com.sixflags.kmp.core.api.data.api.core.model.ApiResult.Failure
import com.sixflags.kmp.core.api.data.api.core.model.ApiResult.Success
import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.api.domain.RepositoryResult.Companion.error
import com.sixflags.kmp.core.api.domain.RepositoryResult.Companion.success
import com.sixflags.kmp.core.api.domain.fromException
import com.sixflags.kmp.core.domain.RepositoryError

/**
 * A sealed wrapper class to wrap the results of all API calls
 */
sealed class ApiResult<out T> {
    class Success<out T>(val data: T) : ApiResult<T>()
    class Failure(
        val throwable: Throwable,
        val message: String? = null,
        val responseCode: Int? = null,
    ) : ApiResult<Nothing>()
}

inline fun <T> ApiResult<T>.onSuccess(block: (result: T) -> Unit): ApiResult<T> {
    if (this is Success && data != null) {
        block(this.data)
    }
    return this
}

inline fun <T> ApiResult<T>.onError(block: (error: Throwable, responseCode: Int) -> Unit): ApiResult<T> {
    if (this is Failure) {
        block(this.throwable, this.responseCode ?: 0)
    }
    return this
}

inline fun <T, R> ApiResult<T>.map(transform: (T) -> R): ApiResult<R> = try {
    Success(transform((this as Success).data))
} catch (e: Throwable) {
    Failure(e)
}

inline fun <T> ApiResult<T>.asRepositoryResult(): RepositoryResult<T> {
    return when (this) {
        is Success -> success(data)
        is Failure -> error(RepositoryError.fromException(throwable, message, responseCode))
    }
}
