package com.sixflags.kmp.core.ui.analytics.events

import com.sixflags.kmp.core.ui.analytics.AnalyticsProvider
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.ID
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.VALUE_FALSE
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.VALUE_TRUE
import com.sixflags.kmp.core.ui.analytics.events.SystemKeys.KEY_LOCATION_PERMISSION
import com.sixflags.kmp.core.ui.analytics.events.SystemKeys.KEY_NOTIFICATIONS_ALLOWED
import com.sixflags.kmp.core.ui.analytics.events.SystemKeys.KEY_SCREEN_NAME
import com.sixflags.kmp.core.ui.analytics.events.SystemKeys.LOCATION_PERMISSION
import com.sixflags.kmp.core.ui.analytics.events.SystemKeys.NOTIFICATION_PERMISSION
import com.sixflags.kmp.core.ui.analytics.events.SystemKeys.SETTINGS_REDIRECT

sealed class SystemEvents {

    object NotificationApproved : AnalyticsEvent {
        override val key: String = NOTIFICATION_PERMISSION
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            KEY_NOTIFICATIONS_ALLOWED to VALUE_TRUE,
        )
    }

    object NotificationDenied : AnalyticsEvent {
        override val key: String = LOCATION_PERMISSION
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            KEY_NOTIFICATIONS_ALLOWED to VALUE_FALSE,
        )
    }

    object LocationApproved : AnalyticsEvent {
        override val key: String = LOCATION_PERMISSION
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            KEY_LOCATION_PERMISSION to VALUE_TRUE,
        )
    }

    object LocationDenied : AnalyticsEvent {
        override val key: String = LOCATION_PERMISSION
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            KEY_LOCATION_PERMISSION to VALUE_FALSE,
        )
    }

    data class SettingsRedirect(
        val screen: String,
    ) : AnalyticsEvent {
        override val key: String = SETTINGS_REDIRECT
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            KEY_SCREEN_NAME to screen,
        )
    }
}

private object SystemKeys {
    const val NOTIFICATION_PERMISSION = "notification_prompt_answered"
    const val LOCATION_PERMISSION = "location_prompt_answered"
    const val SETTINGS_REDIRECT = "location_settings_redirect"

    const val KEY_NOTIFICATIONS_ALLOWED = "allowed"
    const val KEY_LOCATION_PERMISSION = "permission"
    const val KEY_SCREEN_NAME = "screen"
}
