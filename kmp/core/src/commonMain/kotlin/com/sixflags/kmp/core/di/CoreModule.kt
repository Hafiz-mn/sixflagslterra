package com.sixflags.kmp.core.di

import com.sixflags.kmp.core.data.EnvironmentChangeListener
import com.sixflags.kmp.core.data.local.AuthDao
import com.sixflags.kmp.core.data.local.SettingsDao
import com.sixflags.kmp.core.utils.Concept3DWayFindingHandler
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.DefaultDateTimeProvider
import com.sixflags.kmp.core.utils.DefaultGamingReservationHandler
import com.sixflags.kmp.core.utils.EventBus
import com.sixflags.kmp.core.utils.EventBusImpl
import com.sixflags.kmp.core.utils.GamingReservationHandler
import com.sixflags.kmp.core.utils.WayFindingHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

val coreModule = module {

    singleOf<EventBus>(::EventBusImpl)
    singleOf<DateTimeProvider>(::DefaultDateTimeProvider)
    singleOf<WayFindingHandler>(::Concept3DWayFindingHandler)
    singleOf<GamingReservationHandler>(::DefaultGamingReservationHandler)

    factory { CoroutineScope(Dispatchers.Default + SupervisorJob()) }

    factory {
        SettingsDao(
            settings = get(
                qualifier = named(NamedDefinitions.SETTINGS),
            ),
        )
    }

    factory {
        AuthDao(
            settings = get(
                qualifier = named(NamedDefinitions.SECURE_SETTINGS),
            ),
        )
    } bind EnvironmentChangeListener::class
}
