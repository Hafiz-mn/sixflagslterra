package com.sixflags.kmp.dining.fakes

import com.sixflags.kmp.core.ui.analytics.AnalyticsService
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsEvent
import com.sixflags.kmp.core.ui.analytics.model.NonFatalError

class FakeAnalyticsHandler : AnalyticsService {

    val loggedEvents = mutableListOf<AnalyticsEvent>()

    override fun logEvent(event: AnalyticsEvent) {
        loggedEvents.add(event)
    }

    override fun logNonFatal(error: NonFatalError) {
        // We can leave this empty since not needed for the test
    }

    override fun setUserProperties(props: Map<String, String>) {
        // We can leave this empty since not needed for the test
    }
}
