package com.sixflags.kmp.event.domain

import com.sixflags.kmp.core.api.data.api.core.model.asRepositoryResult
import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.api.domain.flatMap
import com.sixflags.kmp.core.domain.event.EventRepository
import com.sixflags.kmp.core.domain.event.model.EventPreview
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.event.data.api.EventApi
import com.sixflags.kmp.event.data.api.model.EventPreviewApiModel
import com.sixflags.kmp.event.data.api.model.EventsApiModel
import kotlinx.coroutines.withContext

internal class RemoteEventRepository(
    private val eventApi: EventApi,
    private val dispatcherProvider: DispatcherProvider,
    private val mapper: EventRepositoryMapper,
) : EventRepository {

    override suspend fun getEvents(parkId: Int): RepositoryResult<List<EventPreview>> {
        return fetchEvents(parkId)
            .flatMap { apiModel ->
                apiModel.events
                    .map(mapper::mapEvent)
            }
    }

    override suspend fun getFeaturedEvents(
        parkId: Int,
        maxLimit: Int,
    ): RepositoryResult<List<EventPreview>> {
        return fetchEvents(parkId = parkId)
            .flatMap { apiModel ->
                val hasFeatured = apiModel.events.any { it.isFeatured }
                apiModel.events
                    // If we have featured events filter them by featured, otherwise take them all
                    .filter { if (hasFeatured) it.isFeatured else true }
                    .take(maxLimit)
                    .map(mapper::mapEvent)
            }
    }

    private suspend fun fetchEvents(parkId: Int): RepositoryResult<EventsApiModel> {
        return withContext(dispatcherProvider.io()) {
            eventApi.fetchEvents(parkId = parkId).asRepositoryResult()
        }
    }

    override suspend fun getEventById(eventId: Int): RepositoryResult<EventPreview> {
        return fetchEventById(eventId = eventId).flatMap(mapper::mapEvent)
    }

    private suspend fun fetchEventById(eventId: Int): RepositoryResult<EventPreviewApiModel> {
        return withContext(dispatcherProvider.io()) {
            eventApi.fetchEventById(eventId = eventId).asRepositoryResult()
        }
    }
}
