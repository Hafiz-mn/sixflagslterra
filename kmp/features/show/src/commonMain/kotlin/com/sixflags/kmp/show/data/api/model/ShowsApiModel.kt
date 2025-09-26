package com.sixflags.kmp.show.data.api.model

import com.sixflags.kmp.core.api.data.api.core.model.ImageApiModel
import com.sixflags.kmp.core.api.data.api.core.model.SponsorApiModel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
class ShowsApiModel(
    @SerialName("shows")
    val shows: List<ShowPreviewApiModel>,
)

@Serializable
class ShowPreviewApiModel(
    @SerialName("showId")
    val id: Int,
    @SerialName("name")
    val name: String,
    @SerialName("description")
    val description: String? = null,
    @SerialName("locationInPark")
    val locationInPark: String?,
    @SerialName("images")
    val images: List<ImageApiModel>,
    @SerialName("startTimes")
    val startTimes: List<String>,
    @SerialName("showType")
    val showType: List<ShowTypeApiModel>,
    @SerialName("isFeatured")
    val isFeatured: Boolean,
    @SerialName("verticalListViewImage")
    val portraitImageUrl: String? = null,
    @SerialName("coverPageImage")
    val squareImageUrl: String? = null,
    @SerialName("horizonalListViewImage")
    val landscapeImageUrl: String? = null,
    @SerialName("sponsor")
    val sponsor: SponsorApiModel? = null,
)
