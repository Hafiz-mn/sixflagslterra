package com.sixflags.kmp.show.data.api

import com.sixflags.kmp.core.api.data.api.core.Endpoints.parkShows
import com.sixflags.kmp.core.api.data.api.core.Endpoints.showById
import com.sixflags.kmp.core.api.data.api.core.execute
import com.sixflags.kmp.core.api.data.api.core.get
import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.show.data.api.model.ShowApiModel
import com.sixflags.kmp.show.data.api.model.ShowsApiModel
import io.ktor.client.HttpClient

interface ShowApi {

    suspend fun fetchShows(parkId: Int): ApiResult<ShowsApiModel>

    suspend fun fetchShowById(showId: Int): ApiResult<ShowApiModel>
}

internal class DefaultShowApi(
    private val client: HttpClient,
) : ShowApi {

    override suspend fun fetchShows(parkId: Int): ApiResult<ShowsApiModel> {
        return client.execute {
            get(endpoint = parkShows(parkId))
        }
    }

    override suspend fun fetchShowById(showId: Int): ApiResult<ShowApiModel> {
        return client.execute {
            get(endpoint = showById(showId))
        }
    }
}
