package com.sixflags.kmp.core.domain.park.model

import com.soywiz.klock.DateTime

data class PromotionBanner(
    val textHeading: String,
    val textSubheading1: String,
    val textSubheading2: String,
    val textButton: String,
    val urlButton: String,
    val textRibbon: String,
    val startTime: DateTime,
    val endTime: DateTime,
    val isPromotionBannerActive: Boolean,
)
