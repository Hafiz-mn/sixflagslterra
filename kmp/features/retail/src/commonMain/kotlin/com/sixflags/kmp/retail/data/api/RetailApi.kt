package com.sixflags.kmp.retail.data.api

import com.sixflags.kmp.core.api.data.api.core.Endpoints.parkShops
import com.sixflags.kmp.core.api.data.api.core.Endpoints.shopById
import com.sixflags.kmp.core.api.data.api.core.execute
import com.sixflags.kmp.core.api.data.api.core.get
import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.retail.data.api.model.ShopApiModel
import com.sixflags.kmp.retail.data.api.model.ShopsApiModel
import io.ktor.client.HttpClient

internal interface RetailApi {

    suspend fun fetchShops(parkId: Int): ApiResult<ShopsApiModel>

    suspend fun fetchShop(shopId: Int): ApiResult<ShopApiModel>
}

internal class DefaultRetailApi internal constructor(
    private val client: HttpClient,
) : RetailApi {

    override suspend fun fetchShops(parkId: Int): ApiResult<ShopsApiModel> {
        return client.execute {
            get(endpoint = parkShops(parkId))
        }
    }

    override suspend fun fetchShop(shopId: Int): ApiResult<ShopApiModel> {
        return client.execute {
            get(endpoint = shopById(shopId))
        }
    }
}
