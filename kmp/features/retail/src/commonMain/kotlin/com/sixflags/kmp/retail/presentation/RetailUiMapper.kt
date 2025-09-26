package com.sixflags.kmp.retail.presentation

import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.retail.model.Shop
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RETAIL_SHOPS_TITLE
import com.sixflags.kmp.core.ui.extensions.toUiModel
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.retail.presentation.model.ShopUiModel

internal class RetailUiMapper(
    private val stringResolver: StringResolver,
) {

    fun mapShops(shops: List<Shop>, showWayFindingCTA: Boolean): List<ShopUiModel> {
        return shops.map { mapShop(it, showWayFindingCTA) }
    }

    fun mapShop(shop: Shop, showWayFindingCTA: Boolean): ShopUiModel {
        return ShopUiModel(
            id = shop.id,
            name = shop.name,
            description = shop.description,
            thumbnailUrl = shop.imageUrl,
            isFeatured = shop.isFeatured,
            location = LocationUiModel(
                latitude = shop.location.latitude,
                longitude = shop.location.longitude,
            ),
            showWayFindingCTA = showWayFindingCTA,
            sponsor = shop.sponsor?.toUiModel(stringResolver),
        )
    }

    fun createShopsTitle(park: Park): String {
        return stringResolver.resolve(RETAIL_SHOPS_TITLE, arrayOf(park.name))
    }
}
