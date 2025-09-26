package com.sixflags.kmp.core.domain.pass.model

import com.soywiz.klock.DateTimeRange

data class Coupon(
    val name: String,
    val type: CouponType,
    val displayDate: String,
    val description: String,
    val expiryDate: List<DateTimeRange>,
    val terms: String,
    val validAtParkIds: List<Int>,
)
