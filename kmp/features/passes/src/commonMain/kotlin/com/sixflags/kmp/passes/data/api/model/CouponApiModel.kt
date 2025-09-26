package com.sixflags.kmp.passes.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class CouponsApiModel(
    @SerialName("coupons")
    val coupons: List<CouponApiModel>,
    @SerialName("redemptionDate")
    val redemptionDate: String? = null,
)

@Serializable
internal data class CouponApiModel(
    @SerialName("name")
    val name: String,
    @SerialName("availableQuantity")
    val availableQuantity: Int,
    @SerialName("usedQuantity")
    val usedQuantity: Int,
    @SerialName("couponCode")
    val couponCode: String,
    @SerialName("category")
    val type: String,
    @SerialName("validDates")
    val validDates: List<DateTimeRangeApiModel>,
    @SerialName("isUnlimited")
    val isUnlimited: Boolean,
    @SerialName("excludeBarcode")
    val excludeBarcode: Boolean,
    @SerialName("validAt")
    val validAt: List<Int>,
) {
    /**
     * @return true if the coupon is redeemed.
     */
    fun isRedeemed(): Boolean {
        return !isUnlimited && availableQuantity <= 0
    }
}
