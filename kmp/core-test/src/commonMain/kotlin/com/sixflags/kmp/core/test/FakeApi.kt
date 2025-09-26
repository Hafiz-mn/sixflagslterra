package com.sixflags.kmp.core.test

import com.sixflags.kmp.core.api.data.api.core.model.ApiResult

interface FakeApi {

    val isError: Boolean

    /**
     * Returns an [ApiResult] of the specified type. When [isError] is set to false, the [block]
     * lambda is executed to return the result. Otherwise an IllegalStateException is returned
     */
    suspend fun <T> apiResult(block: () -> T): ApiResult<T> {
        return if (isError) {
            ApiResult.Failure(IllegalStateException("Error"))
        } else {
            ApiResult.Success(block())
        }
    }
}
