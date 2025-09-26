package com.sixflags.kmp.core.ui.analytics.events

import com.sixflags.kmp.core.domain.ride.model.Ride
import com.sixflags.kmp.core.domain.ride.model.RidePreview
import com.sixflags.kmp.core.ui.analytics.AnalyticsProvider
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.FILTER
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.FILTERS
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.ID
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.RIDE_COUNT
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.SEARCH_QUERY
import com.sixflags.kmp.core.ui.analytics.events.RideKeys.FILTERS_APPLIED
import com.sixflags.kmp.core.ui.analytics.events.RideKeys.RIDES_TAB_VIEWED
import com.sixflags.kmp.core.ui.analytics.events.RideKeys.RIDE_SELECTED
import com.sixflags.kmp.core.ui.analytics.events.RideKeys.RIDE_SHARE_INTENT
import com.sixflags.kmp.core.ui.analytics.events.model.RideSchema.FLASH_PASS
import com.sixflags.kmp.core.ui.analytics.events.model.RideSchema.RIDE_ID
import com.sixflags.kmp.core.ui.analytics.events.model.RideSchema.RIDE_NAME
import com.sixflags.kmp.core.ui.analytics.events.model.RideSchema.RIDE_TYPE
import com.sixflags.kmp.core.ui.analytics.events.model.RideSchema.STATUS

sealed class RideEvents {

    object RidesViewed : AnalyticsEvent {
        override val key = RIDES_TAB_VIEWED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
        )
    }

    class RideFiltersApplied(
        filters: String,
        rideCount: Int,
    ) : AnalyticsEvent {
        override val key: String = FILTERS_APPLIED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            FILTER to filters,
            RIDE_COUNT to rideCount.toString(),
        )
    }

    class RideSelected(
        ride: RidePreview,
        filters: String,
        searchQuery: String,
    ) : AnalyticsEvent {
        override val key: String = RIDE_SELECTED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            FILTERS to filters,
            SEARCH_QUERY to searchQuery,
            RIDE_ID to ride.id.toString(),
            RIDE_NAME to ride.name,
            FLASH_PASS to ride.isFlashPassEligible.toString(),
            STATUS to ride.status.name,
            RIDE_TYPE to ride.type.name,
        )
    }

    class RideShareIntent(
        ride: Ride,
    ) : AnalyticsEvent {
        override val key: String = RIDE_SHARE_INTENT
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            RIDE_ID to ride.id.toString(),
            RIDE_NAME to ride.name,
            FLASH_PASS to ride.isFlashPassEligible.toString(),
            STATUS to ride.status.name,
            RIDE_TYPE to ride.type.name,
        )
    }
}

private object RideKeys {
    const val RIDES_TAB_VIEWED = "rides_tab_viewed"
    const val RIDE = "ride"
    const val FILTERS_APPLIED = "rides_filters_applied"
    const val RIDE_SELECTED = "${RIDE}_selected"
    const val RIDE_SHARE_INTENT = "${RIDE}_share_intent"
}
