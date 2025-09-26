package com.sixflags.kmp.ride.di

import com.sixflags.kmp.core.domain.ride.RideRepository
import com.sixflags.kmp.ride.domain.RemoteRideRepository
import com.sixflags.kmp.ride.domain.RideRepositoryMapper
import com.sixflags.kmp.ride.presentation.RideUiMapper
import com.sixflags.kmp.ride.presentation.ridedetail.RideDetailViewModel
import com.sixflags.kmp.ride.presentation.ridelist.RideListViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val rideModule = module {

    // Domain
    singleOf(::RemoteRideRepository).bind<RideRepository>()
    factoryOf(::RideRepositoryMapper)

    // Presentation
    factoryOf(::RideListViewModel)
    factoryOf(::RideDetailViewModel)

    factoryOf(::RideUiMapper)
}
