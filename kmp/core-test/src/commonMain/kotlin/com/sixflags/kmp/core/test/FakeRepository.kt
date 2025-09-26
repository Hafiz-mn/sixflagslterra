package com.sixflags.kmp.core.test

import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.api.domain.RepositoryResult.Companion.error
import com.sixflags.kmp.core.api.domain.RepositoryResult.Companion.success
import com.sixflags.kmp.core.domain.RepositoryError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface FakeRepository {

    val isError: Boolean

    /**
     * Creates a [Flow] of the specified Type, simulates some computation time (500ms) to represent
     * and API call and/or DB query being made, and emits the value if [isError] is false. Otherwise
     * an IllegalStateException is thrown.
     */
    fun <T> flowResult(block: suspend () -> T): Flow<T> = flow {
        emit(block())
    }

    fun <T> repositoryResult(exception: Exception = IllegalStateException(), block: () -> T): RepositoryResult<T> {
        return repositoryResult(
            error = RepositoryError.Generic(exception),
            block = block,
        )
    }

    fun <T> repositoryResult(error: RepositoryError, block: () -> T): RepositoryResult<T> {
        return when (isError) {
            true -> error(error)
            false -> success(block())
        }
    }
}
