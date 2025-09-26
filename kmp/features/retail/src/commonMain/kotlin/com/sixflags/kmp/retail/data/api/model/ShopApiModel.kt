package com.sixflags.kmp.retail.data.api.model

import com.sixflags.kmp.core.api.data.api.core.model.ImageApiModel
import com.sixflags.kmp.core.api.data.api.core.model.LocationApiModel
import com.sixflags.kmp.core.api.data.api.core.model.SponsorApiModel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal class ShopsApiModel(
    @SerialName("shops")
    val shops: List<ShopApiModel>,
)

@Serializable
internal class ShopApiModel(
    @SerialName("shopId")
    val id: Int,
    @SerialName("name")
    val name: String,
    @SerialName("description")
    val description: String?,
    @SerialName("isFeatured")
    val isFeatured: Boolean,
    @SerialName("entranceLocation")
    val location: LocationApiModel? = null,
    @SerialName("images")
    val images: List<ImageApiModel>,
    @SerialName("thumbnailUri")
    val thumbnailUrl: String? = null,
    @SerialName("verticalListViewImage")
    val portraitImageUrl: String? = null,
    @SerialName("coverPageImage")
    val squareImageUrl: String? = null,
    @SerialName("horizonalListViewImage")
    val landscapeImageUrl: String? = null,
    @SerialName("sponsor")
    val sponsor: SponsorApiModel? = null,
)
