package com.sixflags.kmp.core.ui.di

import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.deeplinks.DeepLinkHandler
import com.sixflags.kmp.core.ui.presentation.app.AppUiMapper
import com.sixflags.kmp.core.ui.presentation.app.AppViewModel
import com.sixflags.kmp.core.ui.presentation.event.EventUiMapper
import com.sixflags.kmp.core.ui.presentation.gaming.GamingReservationUiMapper
import com.sixflags.kmp.core.ui.service.LocalNotificationTokenService
import com.sixflags.kmp.core.ui.service.NotificationMessageParsingService
import com.sixflags.kmp.core.ui.service.NotificationTokenService
import com.sixflags.kmp.core.ui.service.RemoteNotificationMessageParsingService
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val coreUiModule = module {
    factoryOf(::AppViewModel)
    factoryOf(::AppUiMapper)

    singleOf(::DeepLinkHandler)

    factoryOf(::LocalNotificationTokenService).bind<NotificationTokenService>()
    factoryOf(::RemoteNotificationMessageParsingService).bind<NotificationMessageParsingService>()

    factoryOf(::EventUiMapper)
    factoryOf(::GamingReservationUiMapper)

    single { AnalyticsHandler(services = getKoin().getAll()) }
}
