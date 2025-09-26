package com.sixflags.kmp.utils

import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.AnalyticsService
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.PROP_PARK
import com.sixflags.kmp.core.ui.analytics.events.ErrorEvents.Error
import com.sixflags.kmp.core.ui.analytics.events.model.ErrorType.API
import com.sixflags.kmp.core.utils.AnalyticsBridge

internal class DefaultAnalyticsBridge(
    private val analyticsService: AnalyticsService,
    private val analyticsHandler: AnalyticsHandler,
) : AnalyticsBridge {

    override fun onApiError(code: Int, message: String) {
        analyticsHandler.logEvent(
            Error(
                errorType = API,
                errorCode = code,
                errorMessage = message,
            ),
        )
    }

    override fun onParkSelected(parkAbbreviation: String) {
        analyticsService.setUserProperties(mapOf(PROP_PARK to parkAbbreviation))
    }
}
