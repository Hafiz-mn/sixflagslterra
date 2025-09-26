package com.sixflags.kmp.show.di

import com.sixflags.kmp.core.domain.show.ShowRepository
import com.sixflags.kmp.show.data.api.DefaultShowApi
import com.sixflags.kmp.show.data.api.ShowApi
import com.sixflags.kmp.show.domain.RemoteShowRepository
import com.sixflags.kmp.show.domain.ShowRepositoryMapper
import com.sixflags.kmp.show.presentation.ShowUiMapper
import com.sixflags.kmp.show.presentation.showdetail.ShowDetailViewModel
import com.sixflags.kmp.show.presentation.showlist.ShowListViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val showModule = module {

    // Data
    singleOf(::DefaultShowApi).bind<ShowApi>()

    // Domain
    singleOf(::RemoteShowRepository).bind<ShowRepository>()
    factoryOf(::ShowRepositoryMapper)

    // Presentation
    factoryOf(::ShowListViewModel)
    factoryOf(::ShowDetailViewModel)

    factoryOf(::ShowUiMapper)
}
