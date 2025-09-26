package com.sixflags.kmp.core.api.data.api.ride.model

import com.sixflags.kmp.core.api.data.api.core.model.ImageApiModel
import com.sixflags.kmp.core.api.data.api.core.model.LocationApiModel
import com.sixflags.kmp.core.api.data.api.core.model.SeasonApiModel
import com.sixflags.kmp.core.api.data.api.core.model.SponsorApiModel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RideApiModel(
    @SerialName("rideId")
    val id: Int,
    @SerialName("rideType")
    val rideType: List<RideTypeApiModel>?,
    @SerialName("isFeatured")
    val isFeatured: Boolean,
    @SerialName("isNew")
    val isNew: Boolean,
    @SerialName("isRegularSeason")
    val isRegularSeason: Boolean,
    @SerialName("isFeeRequired")
    val isFeeRequired: Boolean,
    @SerialName("isFlashPassEligible")
    val isFlashPassEligible: Boolean,
    @SerialName("flashPassUrl")
    val flashPassUrl: String?,
    @SerialName("name")
    val name: String,
    @SerialName("description")
    val description: String?,
    @SerialName("thumbnailUri")
    val thumbnailUrl: String? = null,
    @SerialName("entranceLocation")
    val location: LocationApiModel? = null,
    @SerialName("waitTime")
    val waitTime: String?,
    @SerialName("tagLine")
    val tagLine: String?,
    @SerialName("videoUri")
    val videoUri: String?,
    @SerialName("adaGuidelinesUri")
    val adaGuidelinesUri: String?,
    @SerialName("rideInfoUri")
    val rideInfoUri: String?,
    @SerialName("parkSection")
    val parkSection: String?,
    @SerialName("thrillLevel")
    val thrillLevel: RideThrillLevelApiModel,
    @SerialName("rideAttributes")
    val rideAttributes: RideAttributesApiModel,
    @SerialName("minimumHeight")
    val minimumHeight: Double,
    @SerialName("minimumHeightDisplay")
    val minimumHeightDisplay: String?,
    @SerialName("images")
    val images: List<ImageApiModel>,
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
)
