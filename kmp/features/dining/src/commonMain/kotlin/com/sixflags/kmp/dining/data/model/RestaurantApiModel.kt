package com.sixflags.kmp.dining.data.model

import com.sixflags.kmp.core.api.data.api.core.model.LocationApiModel
import com.sixflags.kmp.core.api.data.api.core.model.SponsorApiModel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal class RestaurantsApiModel(
    @SerialName("restaurants")
    val restaurants: List<RestaurantApiModel>,
)

@Serializable
internal class RestaurantApiModel(
    @SerialName("restaurantId")
    val id: Int,
    // Restaurants featured flag uses this [hasFeaturedItem] as opposed to other API models
    // which tend to use the [isFeatured] property. The reason for this is currently unknown.
    @SerialName("hasFeaturedItem")
    val isFeatured: Boolean,
    @SerialName("name")
    val name: String,
    @SerialName("thumbnailUri")
    val thumbnailUrl: String,
    @SerialName("cuisines")
    val cuisines: List<CuisineApiModel>,
    @SerialName("description")
    val description: String? = null,
    @SerialName("entranceLocation")
    val location: LocationApiModel? = null,
    @SerialName("parkId")
    val parkId: Int,
    @SerialName("restaurantOptions")
    val restaurantOptions: List<String>,
    @SerialName("menuItems")
    val menuItems: List<SimpleMenuItemApiModel>,
    @SerialName("supportsMobileFoodOrdering")
    val hasMobileFoodOrdering: Boolean = false,
    @SerialName("timeslotsAvailable")
    val hasTimeslots: Boolean = false,
    @SerialName("verticalListViewImage")
    val portraitImageUrl: String? = null,
    @SerialName("coverPageImage")
    val squareImageUrl: String? = null,
    @SerialName("horizonalListViewImage")
    val landscapeImageUrl: String? = null,
    @SerialName("sponsor")
    val sponsor: SponsorApiModel? = null,
)
