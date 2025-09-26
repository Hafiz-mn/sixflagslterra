package com.sixflags.kmp.core.ui.analytics

import com.sixflags.kmp.core.ui.analytics.events.AnalyticsEvent
import com.sixflags.kmp.core.ui.analytics.model.NonFatalError

interface AnalyticsService {

    fun logEvent(event: AnalyticsEvent)

    fun logNonFatal(error: NonFatalError)

    fun setUserProperties(props: Map<String, String>)
}
