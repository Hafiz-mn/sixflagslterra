package com.sixflags.kmp.core.ui.analytics.events

import com.sixflags.kmp.core.ui.analytics.AnalyticsProvider
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.ID
import com.sixflags.kmp.core.ui.analytics.events.MapKeys.APPLIED_FILTERS
import com.sixflags.kmp.core.ui.analytics.events.MapKeys.MAP_FILTERS_APPLIED
import com.sixflags.kmp.core.ui.analytics.events.MapKeys.MAP_FILTERS_OPENED
import com.sixflags.kmp.core.ui.analytics.events.MapKeys.MAP_TAB_VIEWED
import com.sixflags.kmp.core.ui.analytics.events.MapKeys.SELECTED_FILTERS_COUNT
import com.sixflags.kmp.core.ui.analytics.events.model.ParkSchema.PARK_ID
import com.sixflags.kmp.core.ui.analytics.events.model.ParkSchema.PARK_NAME

sealed class MapEvents {

    data class MapViewed(
        val origin: String,
        val parkId: Int? = null,
        val parkName: String? = null,
    ) : AnalyticsEvent {
        override val key = MAP_TAB_VIEWED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            origin to origin,
        ).also {
            if (parkId != null && parkName != null) {
                PARK_ID to parkId
                PARK_NAME to parkName
            }
        }
    }

    data class FiltersOpened(
        val parkId: Int,
        val parkName: String,
        val selectedFiltersCount: Int,
    ) : AnalyticsEvent {
        override val key = MAP_FILTERS_OPENED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            PARK_ID to parkId.toString(),
            PARK_NAME to parkName,
            SELECTED_FILTERS_COUNT to selectedFiltersCount.toString(),
        )
    }

    data class FiltersApplied(
        val parkId: Int,
        val parkName: String,
        val appliedFilters: List<String>,
    ) : AnalyticsEvent {
        override val key = MAP_FILTERS_APPLIED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            PARK_ID to parkId.toString(),
            PARK_NAME to parkName,
            APPLIED_FILTERS to appliedFilters.joinToString { ", " },
        )
    }
}

object MapKeys {
    const val MAP_TAB_VIEWED = "map_tab_viewed"
    const val MAP_FILTERS_OPENED = "map_filters_opened"
    const val MAP_FILTERS_APPLIED = "map_filters_applied"

    const val SELECTED_FILTERS_COUNT = "selected_filters_count"
    const val APPLIED_FILTERS = "applied_filters"

    const val ORIGIN_MAP_TAB = "map_tab"
    const val ORIGIN_MAP_THUMBNAIL = "map_thumbnail"
}
