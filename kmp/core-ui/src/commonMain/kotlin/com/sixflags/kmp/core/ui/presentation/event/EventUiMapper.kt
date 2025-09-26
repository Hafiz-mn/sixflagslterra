package com.sixflags.kmp.core.ui.presentation.event

import com.sixflags.kmp.core.domain.event.model.EventDate
import com.sixflags.kmp.core.domain.event.model.EventPreview
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.DATE_RANGE_CONTENT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.EVENTS_TITLE
import com.sixflags.kmp.core.ui.extensions.toUiModel
import com.sixflags.kmp.core.ui.model.event.EventUiModel
import com.sixflags.kmp.core.utils.DateTimeUtils.DISPLAY_DAY
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.StringResolver

class EventUiMapper(
    private val stringResolver: StringResolver,
    private val localeProvider: LocaleProvider,
) {

    fun mapEventPreviews(events: List<EventPreview>): List<EventUiModel> {
        // Group events by whether or not they have a date.
        val groupedEvents = events.groupBy { it.date != null }
        // Sort the events that have a date.
        val sortedEvents = groupedEvents[true]?.sortedBy { it.date?.start }.orEmpty()
        // Build a new list with sorted events first then events with no dates last.
        val allEvents = buildList {
            addAll(sortedEvents)
            groupedEvents[false]?.let(::addAll)
        }
        return allEvents.map(::mapEventPreview)
    }

    private fun mapEventPreview(event: EventPreview): EventUiModel {
        return EventUiModel(
            id = event.id,
            name = event.name,
            thumbnailUrl = event.imageUrl,
            date = event.date?.let(::mapEventDate).orEmpty(),
            url = event.eventUrl,
            sponsor = event.sponsor?.toUiModel(stringResolver = stringResolver),
            isGamingHouse = event.isGamingHouse,
        )
    }

    fun createEventListTitle(park: Park): String {
        return stringResolver.resolve(EVENTS_TITLE, arrayOf(park.name))
    }

    private fun mapEventDate(date: EventDate): String {
        return if (date.start.date == date.end.date) {
            date.start.format(localeProvider.getDisplayNamedMonthAndDayFormat())
        } else if (date.start.month == date.end.month) {
            stringResolver.resolve(
                id = DATE_RANGE_CONTENT,
                args = arrayOf(
                    date.start.format(localeProvider.getDisplayNamedMonthAndDayFormat()),
                    date.end.format(DISPLAY_DAY),
                ),
            )
        } else {
            stringResolver.resolve(
                id = DATE_RANGE_CONTENT,
                args = arrayOf(
                    date.start.format(localeProvider.getDisplayNamedMonthAndDayFormat()),
                    date.end.format(localeProvider.getDisplayNamedMonthAndDayFormat()),
                ),
            )
        }
    }
}
