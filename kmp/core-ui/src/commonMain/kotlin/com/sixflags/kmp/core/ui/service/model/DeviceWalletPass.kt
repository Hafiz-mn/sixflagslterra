package com.sixflags.kmp.core.ui.service.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DeviceWalletPass(
    @SerialName("accountName")
    val accountName: String,
    @SerialName("passLevel")
    val passLevel: String,
    @SerialName("passId")
    val passId: String,
    @SerialName("hasMembershipLoyalty")
    val hasMembershipLoyalty: Boolean,
    @SerialName("passType")
    val passType: String,
    @SerialName("diningStatus")
    val diningStatus: String,
    @SerialName("parkingStatus")
    val parkingStatus: String,
    @SerialName("flashPassStatus")
    val flashPassStatus: String,
    @SerialName("colorCode")
    val colorCode: String,
)
