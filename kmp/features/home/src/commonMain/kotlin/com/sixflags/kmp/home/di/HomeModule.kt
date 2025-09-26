package com.sixflags.kmp.home.di

import com.sixflags.kmp.home.presentation.awayfrompark.AwayFromParkUiMapper
import com.sixflags.kmp.home.presentation.awayfrompark.AwayFromParkViewModel
import com.sixflags.kmp.home.presentation.parkhome.ParkHomeUiMapper
import com.sixflags.kmp.home.presentation.parkhome.ParkHomeViewModel
import com.sixflags.kmp.home.presentation.selectpark.SelectParkUiMapper
import com.sixflags.kmp.home.presentation.selectpark.list.SelectParkListViewModel
import com.sixflags.kmp.home.presentation.selectpark.map.SelectParkMapViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val homeModule =
    module {

        factoryOf(::AwayFromParkViewModel)
        factoryOf(::AwayFromParkUiMapper)

        factoryOf(::SelectParkListViewModel)
        factoryOf(::SelectParkMapViewModel)
        factoryOf(::SelectParkUiMapper)

        factory {
            ParkHomeViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        factoryOf(::ParkHomeUiMapper)
    }
