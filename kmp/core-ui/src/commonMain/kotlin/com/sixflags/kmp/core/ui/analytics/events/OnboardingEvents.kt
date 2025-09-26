package com.sixflags.kmp.core.ui.analytics.events

import com.sixflags.kmp.core.ui.analytics.AnalyticsProvider
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.ID
import com.sixflags.kmp.core.ui.analytics.events.OnboardingKeys.ONBOARDING_PRE_LOCATION_PROMPT_VIEWED
import com.sixflags.kmp.core.ui.analytics.events.OnboardingKeys.ONBOARDING_PRE_NOTIFICATIONS_PROMPT_VIEWED
import com.sixflags.kmp.core.ui.analytics.events.OnboardingKeys.ONBOARDING_START_VIEWED

sealed class OnboardingEvents {

    object StartViewed : AnalyticsEvent {
        override val key = ONBOARDING_START_VIEWED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
        )
    }

    object PreNotificationsPromptViewed : AnalyticsEvent {
        override val key = ONBOARDING_PRE_NOTIFICATIONS_PROMPT_VIEWED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
        )
    }

    object PreLocationPromptViewed : AnalyticsEvent {
        override val key = ONBOARDING_PRE_LOCATION_PROMPT_VIEWED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
        )
    }
}

private object OnboardingKeys {
    const val ONBOARDING_START_VIEWED = "onboarding_start_viewed"
    const val ONBOARDING_PRE_NOTIFICATIONS_PROMPT_VIEWED =
        "onboarding_pre_notifs_prompt_viewed"
    const val ONBOARDING_PRE_LOCATION_PROMPT_VIEWED = "onboarding_pre_location_prompt_viewed"
}
