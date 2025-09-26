package com.sixflags.kmp.show.domain

import com.sixflags.kmp.core.api.data.api.core.model.asRepositoryResult
import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.api.domain.flatMap
import com.sixflags.kmp.core.domain.show.ShowRepository
import com.sixflags.kmp.core.domain.show.model.Show
import com.sixflags.kmp.core.domain.show.model.ShowPreview
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.show.data.api.ShowApi
import com.sixflags.kmp.show.data.api.model.ShowApiModel
import com.sixflags.kmp.show.data.api.model.ShowsApiModel
import kotlinx.coroutines.withContext

internal class RemoteShowRepository(
    private val showApi: ShowApi,
    private val dispatcherProvider: DispatcherProvider,
    private val mapper: ShowRepositoryMapper,
) : ShowRepository {

    override suspend fun getShowsByStartTime(parkId: Int): RepositoryResult<List<ShowPreview>> {
        return fetchShows(parkId)
            .flatMap { it.shows.map(mapper::mapShowPreview) }
            .flatMap { it.sortedWith(compareBy(nullsLast()) { show -> show.startTimes.firstOrNull() }) }
    }

    override suspend fun getFeaturedShows(
        parkId: Int,
        maxLimit: Int,
    ): RepositoryResult<List<ShowPreview>> {
        return fetchShows(parkId = parkId)
            .flatMap { apiModel ->
                val hasFeatured = apiModel.shows.any { it.isFeatured }
                apiModel.shows
                    // If we have featured shows filter them by featured, otherwise take them all
                    .filter { if (hasFeatured) it.isFeatured else true }
                    .take(maxLimit)
                    .map(mapper::mapShowPreview)
            }
    }

    private suspend fun fetchShows(parkId: Int): RepositoryResult<ShowsApiModel> {
        return withContext(dispatcherProvider.io()) {
            showApi.fetchShows(parkId = parkId).asRepositoryResult()
        }
    }

    override suspend fun getShowById(showId: Int): RepositoryResult<Show> {
        return fetchShowById(showId = showId).flatMap(mapper::mapShow)
    }

    private suspend fun fetchShowById(showId: Int): RepositoryResult<ShowApiModel> {
        return withContext(dispatcherProvider.io()) {
            showApi.fetchShowById(showId = showId).asRepositoryResult()
        }
    }
}
