package com.sixflags.kmp.event.domain

import com.sixflags.kmp.core.api.data.api.core.ApiConstants.GAMER_HOUSE_CATEGORY
import com.sixflags.kmp.core.api.data.api.core.sanitiseUrl
import com.sixflags.kmp.core.domain.event.model.EventDate
import com.sixflags.kmp.core.domain.event.model.EventPreview
import com.sixflags.kmp.core.domain.model.Sponsor
import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.parseDateTime
import com.sixflags.kmp.event.data.api.model.EventDateApiModel
import com.sixflags.kmp.event.data.api.model.EventPreviewApiModel

internal class EventRepositoryMapper(
    private val dateTimeProvider: DateTimeProvider,
) {

    fun mapEvent(event: EventPreviewApiModel): EventPreview {
        return EventPreview(
            id = event.id,
            isFeatured = event.isFeatured,
            name = event.name,
            description = event.description.orEmpty(),
            imageUrl = event.portraitImageUrl ?: event.thumbnailUrl,
            thumbnailUrl = event.squareImageUrl ?: event.thumbnailUrl,
            location = event.location?.let {
                Location(
                    latitude = it.latitude,
                    longitude = it.longitude,
                )
            },
            date = mapEventDate(event.dates),
            eventUrl = event.eventUrl?.sanitiseUrl(),
            isGamingHouse = event.category == GAMER_HOUSE_CATEGORY,
            sponsor = Sponsor(
                logoUrl = event.sponsor?.logo,
            ),
        )
    }

    /**
     * Takes a list of `EventDateApiModel`s and maps it to the first `EventDate` which has an
     * endDate this is in the future.
     */
    private fun mapEventDate(dates: List<EventDateApiModel>): EventDate? {
        return dates.map { apiModel ->
            EventDate(
                start = apiModel.startTime.parseDateTime(),
                end = apiModel.endTime.parseDateTime(),
            )
        }.firstOrNull { eventDate ->
            eventDate.end > dateTimeProvider.now()
        }
    }
}
