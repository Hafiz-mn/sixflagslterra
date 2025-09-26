package com.sixflags.kmp.di

import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.AnalyticsProvider
import com.sixflags.kmp.core.ui.service.NotificationTokenService
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

object DependencyProvider : KoinComponent {

    fun getNotificationTokenService(): NotificationTokenService = get()

    fun getAnalyticsProvider(): AnalyticsProvider = get()

    fun getAnalyticsHandler(): AnalyticsHandler = get()
}
