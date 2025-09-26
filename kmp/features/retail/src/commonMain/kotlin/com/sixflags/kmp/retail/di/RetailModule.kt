package com.sixflags.kmp.retail.di

import com.sixflags.kmp.core.domain.retail.RetailRepository
import com.sixflags.kmp.retail.data.api.DefaultRetailApi
import com.sixflags.kmp.retail.data.api.RetailApi
import com.sixflags.kmp.retail.domain.RemoteRetailRepository
import com.sixflags.kmp.retail.domain.RetailRepositoryMapper
import com.sixflags.kmp.retail.presentation.RetailUiMapper
import com.sixflags.kmp.retail.presentation.shopdetail.ShopDetailViewModel
import com.sixflags.kmp.retail.presentation.shoplist.ShopListViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val retailModule = module {

    // Data
    singleOf(::DefaultRetailApi).bind<RetailApi>()

    // Domain
    singleOf(::RemoteRetailRepository).bind<RetailRepository>()
    factoryOf(::RetailRepositoryMapper)

    // Presentation
    factoryOf(::ShopListViewModel)
    factoryOf(::ShopDetailViewModel)

    factoryOf(::RetailUiMapper)
}
