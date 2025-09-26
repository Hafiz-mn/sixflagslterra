package com.sixflags.kmp.core.test

import com.russhwolf.settings.MapSettings
import com.sixflags.kmp.core.data.local.AuthDao
import com.sixflags.kmp.core.data.local.SettingsDao
import com.sixflags.kmp.core.test.fakes.FakeDateTimeProvider
import com.sixflags.kmp.core.test.fakes.FakeErrorHandler
import com.sixflags.kmp.core.test.fakes.FakeLocaleProvider
import com.sixflags.kmp.core.test.fakes.FakeStringResolver
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.StringResolver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

fun injectTest(
    dispatcherProvider: DispatcherProvider,
) {
    startKoin {
        modules(coreTestModule(dispatcherProvider))
    }
}

fun endTest() {
    stopKoin()
}

private fun coreTestModule(dispatcherProvider: DispatcherProvider) = module {
    single { dispatcherProvider }
    singleOf<ErrorHandler>(::FakeErrorHandler)
    singleOf<StringResolver>(::FakeStringResolver)
    singleOf<DateTimeProvider>(::FakeDateTimeProvider)
    singleOf<LocaleProvider>(::FakeLocaleProvider)
    single { CoroutineScope(Dispatchers.Default) }
    single { AuthDao(MapSettings()) }
    single { SettingsDao(MapSettings()) }
}
