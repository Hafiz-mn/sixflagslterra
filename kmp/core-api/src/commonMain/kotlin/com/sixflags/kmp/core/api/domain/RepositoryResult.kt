package com.sixflags.kmp.core.api.domain

import com.sixflags.kmp.core.api.domain.RepositoryResult.Companion.error
import com.sixflags.kmp.core.api.domain.RepositoryResult.Companion.success
import com.sixflags.kmp.core.domain.RepositoryError

/**
 * Used be Repositories to return data from possible data sources. Can either be type [T] or
 * [RepositoryError]. The [RepositoryResult] can be unpacked using Kotlin Destructuring:
 *
 * val (result, error) = someRepository.doSomeTask()
 * result?.let {
 *     // Access the result
 * }
 * error?.let {
 *     // Access the error
 * }
 *
 * Only one of [result] and [error] is ever null. Alternatively, the useful extension functions
 * can be used:
 *
 * someRepository.doSomeTask()
 *     .onSuccess {
 *         // Access the result
 *     }
 *     .onError {
 *         // Access the error
 *     }
 *
 */
class RepositoryResult<T> private constructor() {

    var result: T? = null
        private set

    var error: RepositoryError? = null
        private set

    operator fun component1(): T? = this.result
    operator fun component2(): RepositoryError? = this.error

    companion object {
        fun <T> success(result: T) = RepositoryResult<T>().apply {
            this.result = result
        }

        fun <T> error(error: RepositoryError) = RepositoryResult<T>().apply {
            this.error = error
        }
    }
}

inline fun <T> RepositoryResult<T>.onSuccess(block: (result: T) -> Unit): RepositoryResult<T> {
    if (result != null) {
        block(result!!)
    }
    return this
}

inline fun <T> RepositoryResult<T>.onError(block: (error: RepositoryError) -> Unit): RepositoryResult<T> {
    if (error != null) {
        block(error!!)
    }
    return this
}

inline fun <T, R> RepositoryResult<T>.map(mapper: (T) -> RepositoryResult<R>): RepositoryResult<R> {
    return result?.let {
        try {
            mapper(it)
        } catch (e: Throwable) {
            error(RepositoryError.fromException(e, message = null))
        }
    } ?: error(error!!) // Safe double bang as either result or error must contain a value
}

inline fun <T, R> RepositoryResult<T>.flatMap(mapper: (T) -> R): RepositoryResult<R> {
    return result?.let {
        try {
            success(mapper(it))
        } catch (e: Throwable) {
            error(RepositoryError.fromException(e, message = null))
        }
    } ?: error(error!!) // Safe double bang as either result or error must contain a value
}

suspend inline fun <T, R> RepositoryResult<T>.flatMapSuspend(crossinline mapper: suspend (T) -> RepositoryResult<R>): RepositoryResult<R> {
    return result?.let { payload ->
        try {
            val (result, error) = mapper(payload)
            result?.let { success(it) } ?: error(error!!)
        } catch (e: Throwable) {
            error(RepositoryError.fromException(e, null))
        }
    } ?: error(error!!) // Safe double bang as either result or error must contain a value
}

inline fun <T> RepositoryResult.Companion.executeCatching(block: () -> T): RepositoryResult<T> {
    return try {
        success(block())
    } catch (e: Exception) {
        error(RepositoryError.fromException(e, null))
    }
}
