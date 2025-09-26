package com.sixflags.kmp.retail.domain

import com.sixflags.kmp.core.domain.model.Sponsor
import com.sixflags.kmp.core.domain.retail.model.Shop
import com.sixflags.kmp.core.domain.retail.model.ShopPreview
import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.retail.data.api.model.ShopApiModel
import com.sixflags.kmp.retail.data.api.model.ShopsApiModel

internal class RetailRepositoryMapper {

    fun mapShopApiModels(apiModels: List<ShopApiModel>): List<Shop> {
        return apiModels.map(::mapShopApiModel)
    }

    fun mapShopApiModel(apiModel: ShopApiModel): Shop {
        return Shop(
            id = apiModel.id,
            name = apiModel.name,
            description = apiModel.description,
            isFeatured = apiModel.isFeatured,
            location = Location(
                latitude = apiModel.location?.latitude ?: 0.0,
                longitude = apiModel.location?.longitude ?: 0.0,
            ),
            imageUrl = apiModel.landscapeImageUrl ?: apiModel.images.first().imageUrl.orEmpty(),
            thumbnailUrl = apiModel.squareImageUrl ?: apiModel.images.first().thumbnailUrl.orEmpty(),
            sponsor = Sponsor(logoUrl = apiModel.sponsor?.logo),
        )
    }

    fun mapPreviews(apiModel: ShopsApiModel): List<ShopPreview> {
        return apiModel.shops.map { shop ->
            ShopPreview(
                id = shop.id,
                name = shop.name,
                isFeatured = shop.isFeatured,
                imageUrl = shop.landscapeImageUrl ?: shop.thumbnailUrl.orEmpty(),
                location = Location(
                    latitude = shop.location?.latitude ?: 0.0,
                    longitude = shop.location?.longitude ?: 0.0,
                ),
                sponsor = Sponsor(logoUrl = shop.sponsor?.logo),
            )
        }
    }
}
