package com.sixflags.kmp.core.ui.analytics.events

import com.sixflags.kmp.core.ui.analytics.AnalyticsProvider
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.ID
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.ORIGIN
import com.sixflags.kmp.core.ui.analytics.events.ParkKeys.ONE_DAY_ADDONS_INTENT
import com.sixflags.kmp.core.ui.analytics.events.ParkKeys.PARK_SELECTED
import com.sixflags.kmp.core.ui.analytics.events.ParkKeys.PARK_VIEWED
import com.sixflags.kmp.core.ui.analytics.events.ParkKeys.SEARCH_QUERY
import com.sixflags.kmp.core.ui.analytics.events.ParkKeys.SELECT_PARK_LIST_VIEWED
import com.sixflags.kmp.core.ui.analytics.events.ParkKeys.SELECT_PARK_MAP_VIEWED
import com.sixflags.kmp.core.ui.analytics.events.model.ParkSchema.PARK_ID
import com.sixflags.kmp.core.ui.analytics.events.model.ParkSchema.PARK_NAME

sealed class ParkEvents {

    data class SelectParkListViewed(
        val origin: String,
    ) : AnalyticsEvent {
        override val key: String = SELECT_PARK_LIST_VIEWED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            ORIGIN to origin,
        )
    }

    object SelectParkMapViewed : AnalyticsEvent {
        override val key: String = SELECT_PARK_MAP_VIEWED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
        )
    }

    data class ParkSelected(
        val origin: String,
        val parkId: Int,
        val parkName: String,
        val searchQuery: String = "",
    ) : AnalyticsEvent {
        override val key: String = PARK_SELECTED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            ORIGIN to origin,
            PARK_ID to parkId.toString(),
            PARK_NAME to parkName,
            SEARCH_QUERY to searchQuery,
        )
    }

    data class ParkViewed(
        val parkId: Int,
        val parkName: String,
    ) : AnalyticsEvent {
        override val key: String = PARK_VIEWED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            PARK_ID to parkId.toString(),
            PARK_NAME to parkName,
        )
    }

    data class OneDayAddonsIntent(
        val parkId: Int,
        val parkName: String,
    ) : AnalyticsEvent {
        override val key: String = ONE_DAY_ADDONS_INTENT
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            PARK_ID to parkId.toString(),
            PARK_NAME to parkName,
        )
    }
}

object ParkKeys {
    const val SELECT_PARK_LIST_VIEWED = "select_parks_list_viewed"
    const val SELECT_PARK_MAP_VIEWED = "select_parks_map_viewed"
    const val PARK_SELECTED = "park_selected"
    const val PARK_VIEWED = "park_home_tab_viewed"
    const val ONE_DAY_ADDONS_INTENT = "one_day_addons_intent"

    const val SEARCH_QUERY = "search_query"

    const val ORIGIN_BUY_PASSES = "buy_passes"
    const val ORIGIN_PARK_LIST = "list"
    const val ORIGIN_HOME_CAROUSEL = "home_carousel"
    const val ORIGIN_SEARCH = "search"
}
