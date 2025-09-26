package com.sixflags.kmp.passes.presentation.coupons.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

/**
 * @param name name of the coupon
 * @param code the coupon's unique code
 * @param validityText text to signify coupon's validity
 */
@ImmutableModel
data class CouponUiModel(
    val name: String,
    val code: String,
    val validityText: String,
    val remainingText: String,
    val expirationDayWarning: Boolean,
    val isRedeemed: Boolean,
    val mediaNumber: String,
    val excludeBarcode: Boolean,
)
