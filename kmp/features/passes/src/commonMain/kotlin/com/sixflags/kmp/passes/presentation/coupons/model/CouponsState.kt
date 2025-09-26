package com.sixflags.kmp.passes.presentation.coupons.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel

/**
 * @param inProgress true if API call to fetch `Coupon`s is in progress
 * @param errorMessage Error message to be displayed if API call to fetch `Order`s fails
 * @param titleText Title text to display on the screen header
 * @param couponType `CouponType` to help setup the UI for the screen's header
 * @param coupons list of filtered `CouponUiModel`s to display as a list on the screen
 */
@ImmutableModel
data class CouponsState internal constructor(
    val inProgress: Boolean,
    val titleText: String,
    val couponType: CouponTypeUiModel?,
    val coupons: List<CouponUiModel?>,
    val errorMessage: String?,
    val mediaNumber: String,
    val excludeBarcode: Boolean,
) : ViewState {
    companion object {
        fun initState() = CouponsState(
            inProgress = false,
            errorMessage = null,
            titleText = "",
            couponType = null,
            coupons = emptyList(),
            mediaNumber = "",
            excludeBarcode = false,
        )
    }
}
