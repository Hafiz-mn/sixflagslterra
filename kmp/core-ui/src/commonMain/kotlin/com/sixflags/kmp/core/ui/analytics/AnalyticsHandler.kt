package com.sixflags.kmp.core.ui.analytics

import com.sixflags.kmp.core.ui.analytics.events.AnalyticsEvent
import com.sixflags.kmp.core.ui.analytics.model.NonFatalError
import org.koin.core.component.KoinComponent

class AnalyticsHandler(
    private val services: List<AnalyticsService>,
) : KoinComponent {

    fun logEvent(event: AnalyticsEvent) {
        services.forEach { it.logEvent(event) }
    }

    fun logNonFatal(error: NonFatalError) {
        services.forEach { it.logNonFatal(error) }
    }
}
