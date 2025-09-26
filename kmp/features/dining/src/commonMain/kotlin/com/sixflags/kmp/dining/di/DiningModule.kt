package com.sixflags.kmp.dining.di

import com.sixflags.kmp.core.api.data.api.foodordering.FoodOrderingApi
import com.sixflags.kmp.core.domain.restaurant.BagRepository
import com.sixflags.kmp.core.domain.restaurant.RestaurantRepository
import com.sixflags.kmp.dining.data.BagDao
import com.sixflags.kmp.dining.data.DefaultFoodOrderingApi
import com.sixflags.kmp.dining.data.DefaultRestaurantApi
import com.sixflags.kmp.dining.data.FoodOrderDataProvider
import com.sixflags.kmp.dining.data.RestaurantApi
import com.sixflags.kmp.dining.domain.BagRepositoryMapper
import com.sixflags.kmp.dining.domain.FoodOrderRepository
import com.sixflags.kmp.dining.domain.FoodOrderRepositoryMapper
import com.sixflags.kmp.dining.domain.LocalBagRepository
import com.sixflags.kmp.dining.domain.OfflineFirstFoodOrderRepository
import com.sixflags.kmp.dining.domain.RemoteRestaurantRepository
import com.sixflags.kmp.dining.domain.RestaurantListCache
import com.sixflags.kmp.dining.domain.RestaurantRepositoryMapper
import com.sixflags.kmp.dining.presentation.RestaurantMenuHandler
import com.sixflags.kmp.dining.presentation.bag.BagUiMapper
import com.sixflags.kmp.dining.presentation.bag.BagViewModel
import com.sixflags.kmp.dining.presentation.confirmation.ConfirmFoodOrderViewModel
import com.sixflags.kmp.dining.presentation.diningpass.ApplyCreditViewModel
import com.sixflags.kmp.dining.presentation.diningpass.DiningPassHandler
import com.sixflags.kmp.dining.presentation.diningpass.DiningPassUiMapper
import com.sixflags.kmp.dining.presentation.diningpass.DiningPassViewModel
import com.sixflags.kmp.dining.presentation.diningpass.PassHolderUiMapper
import com.sixflags.kmp.dining.presentation.menu.RestaurantMenuUiMapper
import com.sixflags.kmp.dining.presentation.menu.RestaurantMenuViewModel
import com.sixflags.kmp.dining.presentation.menuitem.CustomizeItemViewModel
import com.sixflags.kmp.dining.presentation.menuitem.MenuItemUiMapper
import com.sixflags.kmp.dining.presentation.menuitem.MenuItemViewModel
import com.sixflags.kmp.dining.presentation.orderresult.FoodOrderResultViewModel
import com.sixflags.kmp.dining.presentation.orders.detail.FoodOrderDetailUiMapper
import com.sixflags.kmp.dining.presentation.orders.detail.FoodOrderDetailViewModel
import com.sixflags.kmp.dining.presentation.orders.list.FoodOrderListUiMapper
import com.sixflags.kmp.dining.presentation.orders.list.FoodOrderListViewModel
import com.sixflags.kmp.dining.presentation.restaurants.RestaurantListViewModel
import com.sixflags.kmp.dining.presentation.restaurants.RestaurantsUiMapper
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val diningModule =
    module {

        // Data
        singleOf(::DefaultRestaurantApi).bind<RestaurantApi>()
        singleOf(::DefaultFoodOrderingApi).bind<FoodOrderingApi>()
        singleOf(::BagDao)

        // Domain
        singleOf(::RemoteRestaurantRepository).bind<RestaurantRepository>()
        factoryOf(::RestaurantRepositoryMapper)
        single {
            LocalBagRepository(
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
        }.bind<BagRepository>()
        factoryOf(::BagRepositoryMapper)
        singleOf(::OfflineFirstFoodOrderRepository).bind<FoodOrderRepository>()
        factoryOf(::FoodOrderRepositoryMapper)
        singleOf(::RestaurantListCache)

        // Presentation
        factoryOf(::RestaurantListViewModel)
        factory {
            // :sadface:
            RestaurantMenuViewModel(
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
        factoryOf(::MenuItemViewModel)
        factoryOf(::CustomizeItemViewModel)
        factory {
            // :sadface:
            BagViewModel(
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
        factoryOf(::FoodOrderResultViewModel)
        factoryOf(::FoodOrderListViewModel)
        factoryOf(::FoodOrderDetailViewModel)
        factoryOf(::DiningPassViewModel)
        factoryOf(::ApplyCreditViewModel)
        factoryOf(::ConfirmFoodOrderViewModel)

        factoryOf(::RestaurantsUiMapper)
        factoryOf(::RestaurantMenuUiMapper)
        factoryOf(::MenuItemUiMapper)
        factoryOf(::BagUiMapper)
        factoryOf(::FoodOrderListUiMapper)
        factoryOf(::FoodOrderDetailUiMapper)
        factoryOf(::DiningPassUiMapper)
        factoryOf(::PassHolderUiMapper)

        singleOf(::RestaurantMenuHandler)
        singleOf(::DiningPassHandler)

        singleOf(::FoodOrderDataProvider)
    }
