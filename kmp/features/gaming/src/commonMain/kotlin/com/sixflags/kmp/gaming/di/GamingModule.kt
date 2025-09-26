package com.sixflags.kmp.gaming.di

import com.sixflags.kmp.core.db.dao.GamingReservationDao
import com.sixflags.kmp.core.domain.gaming.GamingRepository
import com.sixflags.kmp.gaming.data.api.DefaultGamingApi
import com.sixflags.kmp.gaming.data.api.GamingApi
import com.sixflags.kmp.gaming.data.db.LocalGamingReservationDao
import com.sixflags.kmp.gaming.domain.GamingRepositoryMapper
import com.sixflags.kmp.gaming.domain.RemoteGamingRepository
import com.sixflags.kmp.gaming.presentation.GamingUiMapper
import com.sixflags.kmp.gaming.presentation.confirmation.GamingConfirmationViewModel
import com.sixflags.kmp.gaming.presentation.schedule.TimeSlotSelectionViewModel
import com.sixflags.kmp.gaming.presentation.signup.GamingSignupViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val gamingModule = module {

    // Data
    singleOf(::DefaultGamingApi).bind<GamingApi>()
    singleOf(::LocalGamingReservationDao).bind<GamingReservationDao>()

    // Domain
    singleOf(::RemoteGamingRepository).bind<GamingRepository>()
    factoryOf(::GamingRepositoryMapper)

    // Presentation
    factoryOf(::GamingSignupViewModel)
    factoryOf(::TimeSlotSelectionViewModel)
    factoryOf(::GamingUiMapper)
    factoryOf(::GamingConfirmationViewModel)
}
