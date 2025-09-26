package com.sixflags.kmp.core.api.data.api.park.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PromotionBannerApiModel(
    @SerialName("textHeading")
    val textHeading: String,
    @SerialName("textSubheading1")
    val textSubheading1: String,
    @SerialName("textSubheading2")
    val textSubheading2: String,
    @SerialName("textButton")
    val textButton: String,
    @SerialName("urlButton")
    val urlButton: String,
    @SerialName("textRibbon")
    val textRibbon: String,
    @SerialName("startTime")
    val startTime: String,
    @SerialName("endTime")
    val endTime: String,
)
