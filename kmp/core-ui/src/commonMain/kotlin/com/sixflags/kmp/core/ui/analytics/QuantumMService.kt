package com.sixflags.kmp.core.ui.analytics

import com.sixflags.kmp.core.ui.analytics.events.AnalyticsEvent

interface QuantumMService {
    fun stopQuantumMetric()

    fun resetQuantumMetricSession()

    fun logQuantumMetricEvent(id: Int, eventType: String)

    fun logQuantumMetricEvent(event: AnalyticsEvent)

    fun logError(id: Int, error: String)
}
