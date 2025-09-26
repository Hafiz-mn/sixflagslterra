package com.sixflags.android.di

import com.sixflags.android.core.ui.payments.PaymentTokenHandler
import org.koin.dsl.module

val appModule = module {
    single { PaymentTokenHandler() }
}
