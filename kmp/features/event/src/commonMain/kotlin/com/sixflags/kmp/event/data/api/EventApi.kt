package com.sixflags.kmp.event.data.api

import com.sixflags.kmp.core.api.data.api.core.Endpoints.eventById
import com.sixflags.kmp.core.api.data.api.core.Endpoints.parkEvents
import com.sixflags.kmp.core.api.data.api.core.execute
import com.sixflags.kmp.core.api.data.api.core.get
import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.event.data.api.model.EventPreviewApiModel
import com.sixflags.kmp.event.data.api.model.EventsApiModel
import io.ktor.client.HttpClient

interface EventApi {

    suspend fun fetchEvents(parkId: Int): ApiResult<EventsApiModel>

    suspend fun fetchEventById(eventId: Int): ApiResult<EventPreviewApiModel>
}

internal class DefaultEventApi(
    private val client: HttpClient,
) : EventApi {

    override suspend fun fetchEvents(parkId: Int): ApiResult<EventsApiModel> {
        return client.execute {
            get(endpoint = parkEvents(parkId))
        }
    }

    override suspend fun fetchEventById(eventId: Int): ApiResult<EventPreviewApiModel> {
        return client.execute {
            get(endpoint = eventById(eventId))
        }
    }
}
