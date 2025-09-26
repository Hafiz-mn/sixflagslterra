package com.sixflags.kmp.core.db.dao.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
class ParkHoursDbModel(
    @SerialName("open")
    val openDateTime: String,
    @SerialName("close")
    val closeDateTime: String,
    @SerialName("operatingDate")
    val operatingDate: String,
    @SerialName("timezoneId")
    val timezoneId: String,
)
