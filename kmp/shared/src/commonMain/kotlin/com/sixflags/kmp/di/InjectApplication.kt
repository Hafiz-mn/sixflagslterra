package com.sixflags.kmp.di

import com.russhwolf.settings.Settings
import com.sixflags.kmp.auth.data.api.auth.AuthInterceptor
import com.sixflags.kmp.auth.di.landingModule
import com.sixflags.kmp.core.api.data.api.core.AnalyticsInterceptor
import com.sixflags.kmp.core.api.data.api.core.LanguageInterceptor
import com.sixflags.kmp.core.api.di.coreApiModule
import com.sixflags.kmp.core.db.di.persistenceModule
import com.sixflags.kmp.core.di.NamedDefinitions.SECURE_SETTINGS
import com.sixflags.kmp.core.di.NamedDefinitions.SETTINGS
import com.sixflags.kmp.core.di.coreModule
import com.sixflags.kmp.core.domain.di.coreDomainModule
import com.sixflags.kmp.core.ui.analytics.AnalyticsService
import com.sixflags.kmp.core.ui.deeplinks.DynamicLinkGenerator
import com.sixflags.kmp.core.ui.di.coreUiModule
import com.sixflags.kmp.core.ui.sessionManager.QMSessionManager
import com.sixflags.kmp.core.ui.utils.RemoteConfigHelper
import com.sixflags.kmp.dining.di.diningModule
import com.sixflags.kmp.event.di.eventModule
import com.sixflags.kmp.gaming.di.gamingModule
import com.sixflags.kmp.home.di.homeModule
import com.sixflags.kmp.map.di.mapModule
import com.sixflags.kmp.passes.di.passesModule
import com.sixflags.kmp.retail.di.retailModule
import com.sixflags.kmp.ride.di.rideModule
import com.sixflags.kmp.show.di.showModule
import com.sixflags.kmp.utils.clearKeychainOnInstall
import com.sixflags.kmp.utils.setupCrashlytics
import org.koin.core.Koin
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.bind
import org.koin.dsl.module

fun injectApplication(
    dynamicLinkGenerator: DynamicLinkGenerator,
    qmSessionManager: QMSessionManager,
    analyticsService: AnalyticsService,
    remoteConfigHelper: RemoteConfigHelper,
    appDeclaration: KoinAppDeclaration = {},
) {
    startKoin {
        appDeclaration()
        modules(coreModules(dynamicLinkGenerator, remoteConfigHelper, analyticsService, qmSessionManager))
        modules(featureModules())
        installAuthInterceptor(koin)
        installLanguageInterceptor(koin)
        installAnalyticsInterceptor(koin)
        clearAppleKeychainSettings(koin)
        httpClient()
    }
    setupCrashlytics()
}

private fun coreModules(
    dynamicLinkGenerator: DynamicLinkGenerator,
    remoteConfigHelper: RemoteConfigHelper,
    analyticsService: AnalyticsService,
    qmSessionManager: QMSessionManager,
): List<Module> = listOf(
    coreModule,
    coreApiModule,
    coreDomainModule,
    coreUiModule,
    platformModule,
    persistenceModule,
    sharedModule,
    module {
        single { remoteConfigHelper }
        single { dynamicLinkGenerator }
        single { qmSessionManager }
        single { analyticsService } bind AnalyticsService::class
    },
)

private fun featureModules(): List<Module> = listOf(
    landingModule,
    homeModule,
    passesModule,
    mapModule,
    diningModule,
    retailModule,
    rideModule,
    eventModule,
    showModule,
    gamingModule,
)

private fun installAuthInterceptor(koin: Koin) {
    val interceptor = koin.get<AuthInterceptor>()
    interceptor.install()
}

private fun installLanguageInterceptor(koin: Koin) {
    val interceptor = koin.get<LanguageInterceptor>()
    interceptor.install()
}

private fun installAnalyticsInterceptor(koin: Koin) {
    val interceptor = koin.get<AnalyticsInterceptor>()
    interceptor.install()
}

private fun clearAppleKeychainSettings(koin: Koin) {
    val unSecureSettings = koin.get<Settings>(qualifier = named(SETTINGS))
    val secureSettings = koin.get<Settings>(qualifier = named(SECURE_SETTINGS))
    clearKeychainOnInstall(
        unsecureSettings = unSecureSettings,
        secureSettings = secureSettings,
    )
}
