package com.sixflags.kmp.core.domain.pass.model

import com.soywiz.klock.DateTimeRange

data class CouponPreview(
    val name: String,
    val code: String,
    val type: CouponType,
    val validity: DateTimeRange,
    val availableQuantity: Int,
    val usedQuantity: Int,
    val isUnlimited: Boolean,
    val isRedeemed: Boolean,
    val mediaNumber: String,
    val excludeBarcode: Boolean,
    val validAt: List<Int>,
    val redemptionDate: String?,
)
