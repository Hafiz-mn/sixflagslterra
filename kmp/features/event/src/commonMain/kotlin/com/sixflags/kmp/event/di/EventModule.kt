package com.sixflags.kmp.event.di

import com.sixflags.kmp.core.domain.event.EventRepository
import com.sixflags.kmp.event.data.api.DefaultEventApi
import com.sixflags.kmp.event.data.api.EventApi
import com.sixflags.kmp.event.domain.EventRepositoryMapper
import com.sixflags.kmp.event.domain.RemoteEventRepository
import com.sixflags.kmp.event.presentation.eventlist.EventListViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val eventModule = module {

    // Data
    singleOf(::DefaultEventApi).bind<EventApi>()

    // Domain
    singleOf(::RemoteEventRepository).bind<EventRepository>()
    factoryOf(::EventRepositoryMapper)

    // Presentation
    factoryOf(::EventListViewModel)
}
