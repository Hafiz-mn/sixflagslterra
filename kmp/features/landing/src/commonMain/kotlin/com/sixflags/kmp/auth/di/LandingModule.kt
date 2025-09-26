package com.sixflags.kmp.auth.di

import com.sixflags.kmp.auth.data.api.auth.AuthApi
import com.sixflags.kmp.auth.data.api.auth.AuthInterceptor
import com.sixflags.kmp.auth.data.api.auth.DefaultAuthApi
import com.sixflags.kmp.auth.domain.auth.AuthRepository
import com.sixflags.kmp.auth.domain.auth.DefaultAuthRepository
import com.sixflags.kmp.auth.domain.onboarding.LocalOnboardingRepository
import com.sixflags.kmp.auth.domain.onboarding.OnboardingRepository
import com.sixflags.kmp.auth.presentation.onboarding.OnboardingViewModel
import com.sixflags.kmp.auth.presentation.splash.SplashLoadingViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val landingModule = module {

    // Data layer
    factoryOf(::DefaultAuthApi).bind<AuthApi>()
    singleOf(::AuthInterceptor)

    // Domain Layer
    singleOf(::DefaultAuthRepository).bind<AuthRepository>()
    singleOf(::LocalOnboardingRepository).bind<OnboardingRepository>()

    // Presentation
    factoryOf(::SplashLoadingViewModel)
    factoryOf(::OnboardingViewModel)
}
