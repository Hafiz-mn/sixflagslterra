package com.sixflags.kmp.core.api.data.api.ride.model

import com.sixflags.kmp.core.api.data.api.core.model.LocationApiModel
import com.sixflags.kmp.core.api.data.api.core.model.SeasonApiModel
import com.sixflags.kmp.core.api.data.api.core.model.SponsorApiModel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
class RidesApiModel(
    @SerialName("rides")
    val rides: List<RidePreviewApiModel>,
)

@Serializable
class RidePreviewApiModel(
    @SerialName("rideId")
    val id: Int,
    @SerialName("rideType")
    val rideType: List<RideTypeApiModel>?,
    @SerialName("isFeatured")
    val isFeatured: Boolean,
    @SerialName("isFlashPassEligible")
    val isFlashPassEligible: Boolean,
    @SerialName("name")
    val name: String,
    @SerialName("thumbnailUri")
    val thumbnailUrl: String? = null,
    @SerialName("entranceLocation")
    val location: LocationApiModel? = null,
    @SerialName("waitTime")
    val waitTime: String?,
    @SerialName("seasonal")
    val seasonal: List<SeasonApiModel>,
    @SerialName("status")
    val status: RideStatusApiModel,
    @SerialName("verticalListViewImage")
    val portraitImageUrl: String? = null,
    @SerialName("coverPageImage")
    val squareImageUrl: String? = null,
    @SerialName("horizonalListViewImage")
    val landscapeImageUrl: String? = null,
    @SerialName("sponsor")
    val sponsor: SponsorApiModel? = null,
    @SerialName("isSensource")
    val isSensource: Boolean,
) {
    fun isSeasonalRide() = seasonal.any {
        it.isFrightFest || it.isHolidayInPark
    }
}
