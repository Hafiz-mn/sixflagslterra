package com.sixflags.android

import android.app.Application
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.crashlytics.ktx.crashlytics
import com.google.firebase.ktx.Firebase
import com.google.firebase.ktx.initialize
import com.quantummetric.instrument.QuantumMetric
import com.sixflags.android.BuildConfig.DEBUG
import com.sixflags.android.BuildConfig.QUANTUMMETRIC_SUBSCRIPTION
import com.sixflags.android.BuildConfig.QUANTUMMETRIC_UID
import com.sixflags.android.core.ui.analytics.FirebaseAnalyticsService
import com.sixflags.android.core.ui.analytics.QuantumMetricService
import com.sixflags.android.deeplinks.AndroidDynamicLinkGenerator
import com.sixflags.android.di.appModule
import com.sixflags.android.extensions.isPlayServicesEnabled
import com.sixflags.android.sessionManager.AndroidQMSessionManager
import com.sixflags.android.utils.AndroidRemoteConfigHelper
import com.sixflags.kmp.di.injectApplication
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.logger.Level.ERROR
import org.koin.core.logger.Level.NONE

class SixFlagsApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val analyticsService = FirebaseAnalyticsService(
            firebaseAnalytics = Firebase.analytics,
            firebaseCrashlytics = Firebase.crashlytics,
        )

        QuantumMetric.initialize(
            QUANTUMMETRIC_SUBSCRIPTION,
            QUANTUMMETRIC_UID,
            this,
        ).start()
        QuantumMetricService()
        Firebase.initialize(this)
        AndroidQMSessionManager.startSession()

        injectApplication(
            dynamicLinkGenerator = AndroidDynamicLinkGenerator(hasGooglePlayServices = isPlayServicesEnabled()),
            analyticsService = analyticsService,
            remoteConfigHelper = AndroidRemoteConfigHelper(),
            qmSessionManager = AndroidQMSessionManager,
        ) {
            androidContext(this@SixFlagsApp)
            androidLogger(if (DEBUG) ERROR else NONE)
            modules(appModule)
        }
    }
}
