package com.sixflags.kmp.core.api.data.api.foodordering.model

import com.sixflags.kmp.core.api.data.api.core.model.VNAccessTokenApiModel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.DeprecationLevel.HIDDEN

@Serializable
data class VNLocationOrderApiModel(
    @SerialName("bag")
    val order: VNOrderApiModel,
)

@Serializable
data class VNOrderApiModel(
    @Deprecated(
        message = "The `parkId` should not be referenced in the dining flow as the mobile" +
            "app uses `drupalParkId` value everywhere. The B.E does not typically send us both" +
            "properties so we typically don't need to differentiate between the two. However, in" +
            "the case when both are sent, only the `drupalParkId` should be used.",
        level = HIDDEN,
    )
    @SerialName("parkId")
    val originParkId: Int,
    @SerialName("drupalParkId")
    val parkId: Int,
    @SerialName("drupalRestaurantId")
    val restaurantId: Int,
    @SerialName("venueUuid")
    val venueUuid: String,
    @SerialName("standUuid")
    val standUuid: String,
    @SerialName("standMenuUuid")
    val standMenuUuid: String,
    @SerialName("orderId")
    val orderId: String,
    @SerialName("folioIds")
    val folioIds: List<String>,
    @SerialName("accessToken")
    val accessToken: VNAccessTokenApiModel,
    @SerialName("affiliations")
    val affiliations: List<String>,
    @SerialName("discounts")
    val discounts: List<String>,
    @SerialName("timeSlot")
    val timeSlot: String?,
    @SerialName("tenders")
    val tenders: List<TenderApiModel>,
    @SerialName("items")
    val items: List<BagItemApiModel>,
    @SerialName("paymentNonce")
    val paymentNonce: String?,
    @SerialName("paymentType")
    val paymentType: String?,
    @SerialName("discountFolioId")
    val discountFolioId: String?,
)
