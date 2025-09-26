package com.sixflags.kmp.passes.di

import com.sixflags.kmp.core.db.dao.FolioDao
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.passes.data.api.DefaultFolioApi
import com.sixflags.kmp.passes.data.api.FolioApi
import com.sixflags.kmp.passes.data.db.LocalFolioDao
import com.sixflags.kmp.passes.domain.PassRepositoryMapper
import com.sixflags.kmp.passes.domain.RemotePassRepository
import com.sixflags.kmp.passes.presentation.PassesUiMapper
import com.sixflags.kmp.passes.presentation.buypass.BuyPassUiMapper
import com.sixflags.kmp.passes.presentation.buypass.PassProductsHandler
import com.sixflags.kmp.passes.presentation.buypass.detail.BuyPassDetailViewModel
import com.sixflags.kmp.passes.presentation.buypass.list.BuyPassViewModel
import com.sixflags.kmp.passes.presentation.coupons.CouponDetailsViewModel
import com.sixflags.kmp.passes.presentation.coupons.CouponsUiMapper
import com.sixflags.kmp.passes.presentation.coupons.CouponsViewModel
import com.sixflags.kmp.passes.presentation.gaming.GamingPassDetailViewModel
import com.sixflags.kmp.passes.presentation.lookup.LookUpPassViewModel
import com.sixflags.kmp.passes.presentation.mypasses.MyPassesViewModel
import com.sixflags.kmp.passes.presentation.orderdetails.OrderDetailsUiMapper
import com.sixflags.kmp.passes.presentation.orderdetails.OrderDetailsViewModel
import com.sixflags.kmp.passes.presentation.orders.OrdersUiMapper
import com.sixflags.kmp.passes.presentation.orders.OrdersViewModel
import com.sixflags.kmp.passes.presentation.passbenefits.PassBenefitsViewModel
import com.sixflags.kmp.passes.presentation.scan.ScanPassViewModel
import com.sixflags.kmp.passes.presentation.success.LookUpSuccessViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val passesModule =
    module {

        // Data
        singleOf(::DefaultFolioApi).bind<FolioApi>()
        singleOf(::LocalFolioDao).bind<FolioDao>()

        // Domain
        singleOf(::RemotePassRepository).bind<PassRepository>()
        factoryOf(::PassRepositoryMapper)

        // Presentation
        factoryOf(::ScanPassViewModel)
        factoryOf(::LookUpPassViewModel)
        factory { (args: BuyPassViewModel.Args) ->
            BuyPassViewModel(
                args = args,
                parkRepository = get(),
                passRepository = get(),
                passProductsHandler = get(),
                errorHandler = get(),
                uiMapper = get(),
                settingsDao = get(),
            )
        }
        factoryOf(::BuyPassDetailViewModel)

        singleOf(::PassProductsHandler)

        factory { (args: MyPassesViewModel.Args) ->
            MyPassesViewModel(
                args = args,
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
        factoryOf(::PassesUiMapper)
        factoryOf(::BuyPassUiMapper)

        factoryOf(::PassBenefitsViewModel)

        factoryOf(::OrdersViewModel)
        factoryOf(::OrdersUiMapper)

        factoryOf(::OrderDetailsViewModel)
        factoryOf(::OrderDetailsUiMapper)

        factoryOf(::LookUpSuccessViewModel)

        factoryOf(::CouponsViewModel)
        factoryOf(::CouponsUiMapper)

        factoryOf(::CouponDetailsViewModel)

        factoryOf(::GamingPassDetailViewModel)
    }
