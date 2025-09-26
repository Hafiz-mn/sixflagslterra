package com.sixflags.kmp.di

import com.sixflags.kmp.core.utils.AnalyticsBridge
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.utils.DefaultAnalyticsBridge
import com.sixflags.kmp.utils.DefaultErrorHandler
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module

val sharedModule = module {
    factoryOf(::DefaultErrorHandler).bind<ErrorHandler>()
    factory { DefaultAnalyticsBridge(get(), get()) }.bind<AnalyticsBridge>()
    // factory { DefaultQuantumMetricBridge(get(), get()) }.bind<QuantumMetricBridge>()
}
