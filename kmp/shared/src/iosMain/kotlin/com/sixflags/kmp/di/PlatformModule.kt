package com.sixflags.kmp.di

import com.russhwolf.settings.ExperimentalSettingsImplementation
import com.russhwolf.settings.KeychainSettings
import com.russhwolf.settings.NSUserDefaultsSettings
import com.russhwolf.settings.Settings
import com.sixflags.kmp.core.db.DatabaseDriverFactory
import com.sixflags.kmp.core.db.IosDatabaseDriverFactory
import com.sixflags.kmp.core.di.NamedDefinitions
import com.sixflags.kmp.core.ui.service.DeviceWalletService
import com.sixflags.kmp.core.ui.service.IosDeviceWalletService
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.core.utils.IosDispatcherProvider
import com.sixflags.kmp.core.utils.IosLocaleProvider
import com.sixflags.kmp.core.utils.IosLocationHandler
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.utils.IosStringResolver
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import platform.Foundation.NSUserDefaults

@OptIn(ExperimentalSettingsImplementation::class)
actual val platformModule = module {

    singleOf<HttpClientEngine>(Darwin::create) // Darwin Http Client Engine
    singleOf<DispatcherProvider>(::IosDispatcherProvider)
    singleOf(::IosLocationHandler).bind<LocationHandler>()
    single<StringResolver> { IosStringResolver }

    single<Settings>(named(NamedDefinitions.SECURE_SETTINGS)) {
        KeychainSettings(KEYCHAIN_SETTINGS)
    }

    single<Settings>(named(NamedDefinitions.SETTINGS)) {
        NSUserDefaultsSettings(NSUserDefaults.standardUserDefaults)
    }
    single<DatabaseDriverFactory> { IosDatabaseDriverFactory() }

    singleOf(::IosLocaleProvider).bind<LocaleProvider>()

    singleOf(::IosDeviceWalletService).bind<DeviceWalletService>()
}

actual fun httpClient(config: HttpClientConfig<*>.() -> Unit) = HttpClient(Darwin) {
    config(this)
    engine {
        configureRequest {
            // setAllowsCellularAccess(true)
        }
    }
}

private const val KEYCHAIN_SETTINGS = "sixflags-enc-settings"
