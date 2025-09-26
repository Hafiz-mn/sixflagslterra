package com.sixflags.kmp.core.db.di

import app.cash.sqldelight.db.SqlDriver
import com.sixflags.kmp.core.data.EnvironmentChangeListener
import com.sixflags.kmp.core.db.DatabaseDriverFactory
import com.sixflags.kmp.core.db.ParkDbModel
import com.sixflags.kmp.core.db.ParkHoursAdapter
import com.sixflags.kmp.core.db.PromotionBannerAdapter
import com.sixflags.kmp.core.db.SixFlagsDb
import com.sixflags.kmp.core.db.bagItemAdapter
import com.sixflags.kmp.core.db.dao.FoodOrderCreditDao
import com.sixflags.kmp.core.db.dao.FoodOrderDao
import com.sixflags.kmp.core.db.dao.ParksDao
import com.sixflags.kmp.core.db.dao.TokenDao
import com.sixflags.kmp.core.db.folioAdapter
import com.sixflags.kmp.core.db.folioRedeemableAdapter
import com.sixflags.kmp.core.db.gamingReservationAdapter
import com.sixflags.kmp.core.db.orderItemAdapter
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val persistenceModule = module {

    single { provideDbDriver(driverFactory = get()) }
    single {
        SixFlagsDb(
            driver = get(),
            bagItemAdapter,
            folioAdapter,
            folioRedeemableAdapter,
            orderItemAdapter,
            gamingReservationAdapter,
            ParkDbModel.Adapter(
                hoursAdapter = get<ParkHoursAdapter>(),
                promotionBannerAdapter = get<PromotionBannerAdapter>(),
            ),
        )
    }
    singleOf(::ParkHoursAdapter)
    singleOf(::PromotionBannerAdapter)
    singleOf(::ParksDao)
    singleOf(::TokenDao) bind EnvironmentChangeListener::class
    singleOf(::FoodOrderDao)
    singleOf(::FoodOrderCreditDao)
}

private fun provideDbDriver(driverFactory: DatabaseDriverFactory): SqlDriver {
    return driverFactory.create()
}
