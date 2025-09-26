package com.sixflags.android.core.ui.analytics

import com.quantummetric.instrument.QuantumMetric
import com.sixflags.kmp.core.ui.analytics.QuantumMService
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsEvent

class QuantumMetricService : QuantumMService {

    companion object {
        const val QUANTUM_METRIC_EVENT = 42
    }

    override fun stopQuantumMetric() {
        QuantumMetric.stop()
    }

    override fun resetQuantumMetricSession() {
        QuantumMetric.resetSession(true)
    }

    override fun logQuantumMetricEvent(
        id: Int,
        eventType: String,
    ) {
        QuantumMetric.sendEvent(id, eventType)
    }

    override fun logError(id: Int, error: String) {
        QuantumMetric.sendError(id, error)
    }

    override fun logQuantumMetricEvent(event: AnalyticsEvent) {
        event.params.forEach { (key, value) ->
            QuantumMetric.sendEvent(QUANTUM_METRIC_EVENT, value)
        }
    }
}
