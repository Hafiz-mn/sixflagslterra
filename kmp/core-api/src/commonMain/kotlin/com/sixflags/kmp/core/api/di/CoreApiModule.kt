package com.sixflags.kmp.core.api.di

import com.sixflags.kmp.core.api.data.api.core.AnalyticsInterceptor
import com.sixflags.kmp.core.api.data.api.core.LanguageInterceptor
import com.sixflags.kmp.core.api.data.api.park.DefaultParkApi
import com.sixflags.kmp.core.api.data.api.park.ParkApi
import com.sixflags.kmp.core.api.data.api.ride.DefaultRideApi
import com.sixflags.kmp.core.api.data.api.ride.RideApi
import com.sixflags.kmp.core.api.utils.HttpLogger
import com.sixflags.kmp.core.environment.EnvironmentUtils
import com.sixflags.kmp.core.environment.model.Build
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val coreApiModule = module {

    singleOf(::provideJson)
    singleOf(::provideHttpClient)
    singleOf(::LanguageInterceptor)
    singleOf(::AnalyticsInterceptor)
    singleOf(::DefaultParkApi).bind<ParkApi>()
    singleOf(::DefaultRideApi).bind<RideApi>()
}

private fun provideJson(): Json {
    return Json {
        isLenient = true
        ignoreUnknownKeys = true
        prettyPrint = true
    }
}

private fun provideHttpClient(
    engine: HttpClientEngine,
    json: Json,
): HttpClient {
    return HttpClient(engine) {
        install(ContentNegotiation) {
            json(json)
        }
        install(Logging) {
            logger = HttpLogger
            level = if (EnvironmentUtils.getBuild() == Build.DEBUG) LogLevel.ALL else LogLevel.NONE
        }
    }
}
