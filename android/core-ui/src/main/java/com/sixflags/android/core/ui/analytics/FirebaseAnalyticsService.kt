package com.sixflags.android.core.ui.analytics

import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.ktx.logEvent
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.installations.FirebaseInstallations
import com.sixflags.android.core.ui.analytics.model.DiningCreditsException
import com.sixflags.kmp.core.ui.analytics.AnalyticsProvider
import com.sixflags.kmp.core.ui.analytics.AnalyticsService
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsEvent
import com.sixflags.kmp.core.ui.analytics.model.NonFatalError

class FirebaseAnalyticsService(
    private val firebaseAnalytics: FirebaseAnalytics,
    private val firebaseCrashlytics: FirebaseCrashlytics,
) : AnalyticsService {

    init {
        FirebaseInstallations.getInstance().id.addOnSuccessListener { id ->
            AnalyticsProvider.setDeviceId(id)
        }
    }

    override fun logEvent(event: AnalyticsEvent) {
        firebaseAnalytics.logEvent(event.key) {
            event.params.forEach { (key, value) ->
                param(key, value)
            }
        }
    }

    override fun logNonFatal(error: NonFatalError) {
        firebaseCrashlytics.log(error.log.orEmpty())
        firebaseCrashlytics.recordException(
            DiningCreditsException(error.properties.toString()),
        )
    }

    override fun setUserProperties(props: Map<String, String>) {
        props.forEach { prop ->
            firebaseAnalytics.setUserProperty(prop.key, prop.value)
        }
    }
}
