package com.sixflags.kmp.core.ui.analytics.events

import com.sixflags.kmp.core.ui.analytics.AnalyticsProvider
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.ID
import com.sixflags.kmp.core.ui.analytics.events.AwayFromParkKeys.PAGE_VIEWED

sealed class AwayFromParkEvents {

    object PageViewed : AnalyticsEvent {
        override val key: String = PAGE_VIEWED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
        )
    }
}

private object AwayFromParkKeys {
    const val PAGE_VIEWED = "awp_home_viewed"
}
