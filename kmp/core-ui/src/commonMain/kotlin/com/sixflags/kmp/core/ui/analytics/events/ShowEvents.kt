package com.sixflags.kmp.core.ui.analytics.events

import com.sixflags.kmp.core.ui.analytics.AnalyticsProvider
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.ID
import com.sixflags.kmp.core.ui.analytics.events.ShowKeys.SHOWS_LIST_VIEWED
import com.sixflags.kmp.core.ui.analytics.events.ShowKeys.SHOW_DETAIL_VIEWED
import com.sixflags.kmp.core.ui.analytics.events.model.ParkSchema.PARK_ID
import com.sixflags.kmp.core.ui.analytics.events.model.ParkSchema.PARK_NAME
import com.sixflags.kmp.core.ui.analytics.events.model.ShowSchema.SHOW_ID
import com.sixflags.kmp.core.ui.analytics.events.model.ShowSchema.SHOW_NAME

sealed class ShowEvents {

    data class ShowsListViewed(
        val parkId: Int,
        val parkName: String,
    ) : AnalyticsEvent {
        override val key = SHOWS_LIST_VIEWED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            PARK_ID to parkId.toString(),
            PARK_NAME to parkName,
        )
    }

    data class ShowDetailViewed(
        val parkId: Int,
        val parkName: String,
        val showId: Int,
        val showName: String,
    ) : AnalyticsEvent {
        override val key = SHOW_DETAIL_VIEWED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            PARK_ID to parkId.toString(),
            PARK_NAME to parkName,
            SHOW_ID to showId.toString(),
            SHOW_NAME to showName,
        )
    }
}

private object ShowKeys {
    const val SHOWS_LIST_VIEWED = "all_shows_list_viewed"
    const val SHOW_DETAIL_VIEWED = "show_viewed"
}
