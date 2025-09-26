package com.sixflags.kmp.core.domain.event

import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.domain.event.model.EventPreview

interface EventRepository {

    suspend fun getEvents(parkId: Int): RepositoryResult<List<EventPreview>>

    suspend fun getFeaturedEvents(parkId: Int, maxLimit: Int): RepositoryResult<List<EventPreview>>

    suspend fun getEventById(eventId: Int): RepositoryResult<EventPreview>
}
