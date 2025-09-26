package com.sixflags.kmp.core.ui.analytics.events

import com.sixflags.kmp.core.ui.analytics.AnalyticsProvider
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.ID
import com.sixflags.kmp.core.ui.analytics.events.TermsKeys.ACCESSIBILITY_GUIDE_VIEW_INTENT
import com.sixflags.kmp.core.ui.analytics.events.TermsKeys.FAQ_VIEW_INTENT
import com.sixflags.kmp.core.ui.analytics.events.TermsKeys.GUEST_SAFETY_GUIDE_VIEW_INTENT
import com.sixflags.kmp.core.ui.analytics.events.TermsKeys.HEALTH_SAFETY_GUIDE_VIEW_INTENT
import com.sixflags.kmp.core.ui.analytics.events.TermsKeys.PARK_POLICIES_VIEW_INTENT

sealed class TermsEvents {

    object AccessibilityViewIntent : AnalyticsEvent {
        override val key = ACCESSIBILITY_GUIDE_VIEW_INTENT
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
        )
    }

    object HealthSafetyViewIntent : AnalyticsEvent {
        override val key = HEALTH_SAFETY_GUIDE_VIEW_INTENT
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
        )
    }

    object GuestSafetyViewIntent : AnalyticsEvent {
        override val key = GUEST_SAFETY_GUIDE_VIEW_INTENT
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
        )
    }

    object ParkPoliciesViewIntent : AnalyticsEvent {
        override val key = PARK_POLICIES_VIEW_INTENT
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
        )
    }

    object FaqViewIntent : AnalyticsEvent {
        override val key = FAQ_VIEW_INTENT
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
        )
    }
}

private object TermsKeys {
    const val ACCESSIBILITY_GUIDE_VIEW_INTENT = "accessibility_guide_view_intent"
    const val HEALTH_SAFETY_GUIDE_VIEW_INTENT = "health_safety_guide_view_intent"
    const val GUEST_SAFETY_GUIDE_VIEW_INTENT = "guest_safety_guide_view_intent"
    const val PARK_POLICIES_VIEW_INTENT = "park_policies_view_intent"
    const val FAQ_VIEW_INTENT = "faq_view_intent"
}
