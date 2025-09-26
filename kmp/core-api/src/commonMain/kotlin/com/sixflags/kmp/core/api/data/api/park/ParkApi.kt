package com.sixflags.kmp.core.api.data.api.park

import com.sixflags.kmp.core.api.data.api.core.Endpoints.PARKS
import com.sixflags.kmp.core.api.data.api.core.execute
import com.sixflags.kmp.core.api.data.api.core.get
import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.core.api.data.api.park.model.ParksApiModel
import io.ktor.client.HttpClient

interface ParkApi {

    suspend fun getAllParks(): ApiResult<ParksApiModel>
}

internal class DefaultParkApi(
    private val client: HttpClient,
) : ParkApi {

    override suspend fun getAllParks(): ApiResult<ParksApiModel> {
        return client.execute { get(endpoint = PARKS) }
    }
}
