package com.sixflags.kmp.map.di

import com.sixflags.kmp.core.domain.map.MapRepository
import com.sixflags.kmp.map.data.api.Concept3DMapApi
import com.sixflags.kmp.map.data.api.MapApi
import com.sixflags.kmp.map.domain.LocalMapRepository
import com.sixflags.kmp.map.domain.MapRepositoryMapper
import com.sixflags.kmp.map.presentation.Concept3DMapHandler
import com.sixflags.kmp.map.presentation.MapHandler
import com.sixflags.kmp.map.presentation.filters.FiltersUiMapper
import com.sixflags.kmp.map.presentation.filters.FiltersViewModel
import com.sixflags.kmp.map.presentation.map.AttractionMapViewModel
import com.sixflags.kmp.map.presentation.map.MapUiMapper
import com.sixflags.kmp.map.presentation.map.MapViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val mapModule = module {

    // Data
    singleOf(::Concept3DMapApi).bind<MapApi>()

    // Domain
    singleOf(::LocalMapRepository).bind<MapRepository>()
    factoryOf(::MapRepositoryMapper)

    // Presentation
    factory {
        MapViewModel(
            get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(),
        )
    }
    factory {
        AttractionMapViewModel(
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
        )
    }
    factoryOf(::MapUiMapper)

    factoryOf(::FiltersViewModel)
    factoryOf(::FiltersUiMapper)

    singleOf(::Concept3DMapHandler).bind<MapHandler>()
}
