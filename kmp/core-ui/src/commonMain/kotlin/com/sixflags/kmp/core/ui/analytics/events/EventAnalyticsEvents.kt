package com.sixflags.kmp.core.ui.analytics.events

import com.sixflags.kmp.core.ui.analytics.AnalyticsProvider
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.ID
import com.sixflags.kmp.core.ui.analytics.events.EventKeys.EVENT_LIST_VIEWED
import com.sixflags.kmp.core.ui.analytics.events.EventKeys.EVENT_VIEWED_INTENT
import com.sixflags.kmp.core.ui.analytics.events.model.EventSchema.EVENT_ID
import com.sixflags.kmp.core.ui.analytics.events.model.EventSchema.EVENT_NAME
import com.sixflags.kmp.core.ui.analytics.events.model.ParkSchema.PARK_ID
import com.sixflags.kmp.core.ui.analytics.events.model.ParkSchema.PARK_NAME

object EventAnalyticsEvents {

    class EventsListViewed(
        parkId: Int,
        parkName: String,
    ) : AnalyticsEvent {
        override val key: String = EVENT_LIST_VIEWED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            PARK_ID to parkId.toString(),
            PARK_NAME to parkName,
        )
    }

    class EventViewIntent(
        parkId: Int,
        parkName: String,
        eventId: Int,
        eventName: String,
    ) : AnalyticsEvent {
        override val key: String = EVENT_VIEWED_INTENT
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            PARK_ID to parkId.toString(),
            PARK_NAME to parkName,
            EVENT_ID to eventId.toString(),
            EVENT_NAME to eventName,
        )
    }
}

private object EventKeys {
    const val EVENT_LIST_VIEWED = "all_events_list_viewed"
    const val EVENT_VIEWED_INTENT = "event_view_intent"
}
