package com.sixflags.kmp.di

import com.quantummetric.instrument.QuantumMetric
import com.russhwolf.settings.Settings
import com.sixflags.kmp.core.EncryptedSettingsFactory
import com.sixflags.kmp.core.SettingsFactory
import com.sixflags.kmp.core.db.AndroidDatabaseDriverFactory
import com.sixflags.kmp.core.db.DatabaseDriverFactory
import com.sixflags.kmp.core.di.NamedDefinitions
import com.sixflags.kmp.core.ui.service.AndroidDeviceWalletService
import com.sixflags.kmp.core.ui.service.DeviceWalletService
import com.sixflags.kmp.core.utils.AndroidDispatcherProvider
import com.sixflags.kmp.core.utils.AndroidLocaleProvider
import com.sixflags.kmp.core.utils.AndroidLocationHandler
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.utils.AndroidStringResolver
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import java.util.concurrent.TimeUnit

actual val platformModule = module {

    singleOf<HttpClientEngine>(httpClient()::engine) // Android Http Client Engine
    singleOf<DispatcherProvider>(::AndroidDispatcherProvider)
    singleOf(::AndroidLocationHandler).bind<LocationHandler>()
    singleOf(::AndroidStringResolver).bind<StringResolver>()

    single<Settings>(named(NamedDefinitions.SECURE_SETTINGS)) {
        EncryptedSettingsFactory(context = get()).create(ENC_SHARED_PREFS_NAME)
    }
    single<Settings>(named(NamedDefinitions.SETTINGS)) {
        SettingsFactory(context = get()).create(SHARED_PREFS_NAME)
    }

    single<DatabaseDriverFactory> { AndroidDatabaseDriverFactory(context = get()) }

    singleOf(::AndroidLocaleProvider).bind<LocaleProvider>()

    singleOf(::AndroidDeviceWalletService).bind<DeviceWalletService>()
}

actual fun httpClient(config: HttpClientConfig<*>.() -> Unit) = HttpClient(OkHttp) {
    config(this)

    engine {
        config {
            retryOnConnectionFailure(true)
            connectTimeout(0, TimeUnit.SECONDS)
            readTimeout(0, TimeUnit.SECONDS)
        }
        addNetworkInterceptor(interceptor = QuantumMetric.getOkHttp3Interceptor())
    }
}

private const val SHARED_PREFS_NAME = "sixflags-prefs"
private const val ENC_SHARED_PREFS_NAME = "sixflags-enc-prefs"
