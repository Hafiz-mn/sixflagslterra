package com.sixflags.kmp.home.presentation.model

import com.sixflags.kmp.core.ui.analytics.events.AnalyticsEvent

data class ParkVisitLink(
    val labelText: String,
    val url: String,
    val analyticsEvent: AnalyticsEvent,
    val tag: String,
)
