package com.sixflags.kmp.core.ui.extensions

import com.sixflags.kmp.core.domain.event.model.EventDate
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.DATE_RANGE_CONTENT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.DATE_TODAY_CONTENT
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.StringResolver

fun EventDate?.generateHumanReadableDate(
    dateTimeProvider: DateTimeProvider,
    stringResolver: StringResolver,
    localeProvider: LocaleProvider,
): String {
    if (this == null) {
        // If for some reason an `Event` has its date as null,
        // we just display an empty string for the User as info
        // about the event since we have no other information
        // we could possibly show.
        return ""
    } else {
        if (isEventInProgress(dateTimeProvider = dateTimeProvider, eventDate = this)) {
            return stringResolver.resolve(
                id = DATE_RANGE_CONTENT,
                args = arrayOf(
                    stringResolver.resolve(DATE_TODAY_CONTENT),
                    end.format(localeProvider.getDisplayDateFormat()),
                ),
            )
        } else {
            return stringResolver.resolve(
                id = DATE_RANGE_CONTENT,
                args = arrayOf(
                    start.format(localeProvider.getDisplayDateFormat()),
                    end.format(localeProvider.getDisplayDateFormat()),
                ),
            )
        }
    }
}

private fun isEventInProgress(
    dateTimeProvider: DateTimeProvider,
    eventDate: EventDate,
): Boolean {
    val now = dateTimeProvider.now()
    return now >= eventDate.start && now <= eventDate.end
}
