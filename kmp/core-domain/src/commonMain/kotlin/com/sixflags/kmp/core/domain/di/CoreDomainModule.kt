package com.sixflags.kmp.core.domain.di

import com.sixflags.kmp.core.domain.cache.ParkListCache
import com.sixflags.kmp.core.domain.park.OfflineFirstParkRepository
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.ParkRepositoryMapper
import com.sixflags.kmp.core.util.DefaultRestaurantFilterHandler
import com.sixflags.kmp.core.util.DefaultRideFilterHandler
import com.sixflags.kmp.core.util.RestaurantFilterHandler
import com.sixflags.kmp.core.util.RideFilterHandler
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val coreDomainModule = module {

    // Cache
    singleOf(::ParkListCache)

    // Parks
    singleOf(::OfflineFirstParkRepository).bind<ParkRepository>()
    factoryOf(::ParkRepositoryMapper)

    singleOf(::DefaultRideFilterHandler).bind<RideFilterHandler>()
    singleOf(::DefaultRestaurantFilterHandler).bind<RestaurantFilterHandler>()
}
