package com.sixflags.kmp.retail.domain

import com.sixflags.kmp.core.api.data.api.core.model.asRepositoryResult
import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.api.domain.flatMap
import com.sixflags.kmp.core.domain.retail.RetailRepository
import com.sixflags.kmp.core.domain.retail.model.Shop
import com.sixflags.kmp.core.domain.retail.model.ShopPreview
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.retail.data.api.RetailApi
import com.sixflags.kmp.retail.data.api.model.ShopApiModel
import com.sixflags.kmp.retail.data.api.model.ShopsApiModel
import kotlinx.coroutines.withContext

internal class RemoteRetailRepository(
    private val dispatcherProvider: DispatcherProvider,
    private val retailApi: RetailApi,
    private val mapper: RetailRepositoryMapper,
) : RetailRepository {

    override suspend fun getSortedShops(parkId: Int): RepositoryResult<List<Shop>> {
        return fetchShops(parkId = parkId).flatMap { apiModel -> apiModel.shops }
            .flatMap(mapper::mapShopApiModels)
            .flatMap { shops ->
                val featuredShops = shops.filter { it.isFeatured }.sortedBy { it.name }
                val otherShops = shops.filter { !it.isFeatured }.sortedBy { it.name }
                featuredShops + otherShops
            }
    }

    override suspend fun getFeaturedShops(
        parkId: Int,
        maxLimit: Int,
    ): RepositoryResult<List<ShopPreview>> {
        return fetchShops(parkId = parkId)
            .flatMap { apiModel ->
                val hasFeatured = apiModel.shops.any { it.isFeatured }
                mapper.mapPreviews(apiModel)
                    // If we have featured shops filter them by featured, otherwise take them all
                    .filter { if (hasFeatured) it.isFeatured else true }
                    .take(maxLimit)
            }
    }

    private suspend fun fetchShops(parkId: Int): RepositoryResult<ShopsApiModel> {
        return withContext(dispatcherProvider.io()) {
            retailApi.fetchShops(parkId = parkId).asRepositoryResult()
        }
    }

    override suspend fun getShop(shopId: Int): RepositoryResult<Shop> {
        return fetchShop(shopId = shopId).flatMap(mapper::mapShopApiModel)
    }

    private suspend fun fetchShop(shopId: Int): RepositoryResult<ShopApiModel> {
        return withContext(dispatcherProvider.io()) {
            retailApi.fetchShop(shopId = shopId).asRepositoryResult()
        }
    }
}
