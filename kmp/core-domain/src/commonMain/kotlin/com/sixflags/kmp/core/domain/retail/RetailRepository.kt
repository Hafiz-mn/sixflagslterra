package com.sixflags.kmp.core.domain.retail

import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.domain.retail.model.Shop
import com.sixflags.kmp.core.domain.retail.model.ShopPreview

interface RetailRepository {

    /**
     * Returns a list of shops segregated into featured and not featured shops,
     * with each group sorted alphabetically.
     *
     * @param parkId [Park] ID to get shops for
     */
    suspend fun getSortedShops(parkId: Int): RepositoryResult<List<Shop>>

    suspend fun getShop(shopId: Int): RepositoryResult<Shop>

    suspend fun getFeaturedShops(
        parkId: Int,
        maxLimit: Int,
    ): RepositoryResult<List<ShopPreview>>
}
