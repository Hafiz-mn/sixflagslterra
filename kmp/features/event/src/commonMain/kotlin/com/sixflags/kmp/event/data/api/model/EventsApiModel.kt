package com.sixflags.kmp.event.data.api.model

import com.sixflags.kmp.core.api.data.api.core.model.LocationApiModel
import com.sixflags.kmp.core.api.data.api.core.model.SponsorApiModel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
class EventsApiModel(
    @SerialName("parkEvents")
    val events: List<EventPreviewApiModel>,
)

@Serializable
class EventPreviewApiModel(
    @SerialName("eventId")
    val id: Int,
    @SerialName("isFeatured")
    val isFeatured: Boolean,
    @SerialName("name")
    val name: String,
    @SerialName("description")
    val description: String? = null,
    @SerialName("thumbnailUri")
    val thumbnailUrl: String,
    @SerialName("entranceLocation")
    val location: LocationApiModel? = null,
    @SerialName("eventDates")
    val dates: List<EventDateApiModel>,
    @SerialName("eventUrl")
    val eventUrl: String?,
    @SerialName("verticalListViewImage")
    val portraitImageUrl: String? = null,
    @SerialName("coverPageImage")
    val squareImageUrl: String? = null,
    @SerialName("horizonalListViewImage")
    val landscapeImageUrl: String? = null,
    @SerialName("category")
    val category: String? = null,
    @SerialName("sponsor")
    val sponsor: SponsorApiModel? = null,
)
