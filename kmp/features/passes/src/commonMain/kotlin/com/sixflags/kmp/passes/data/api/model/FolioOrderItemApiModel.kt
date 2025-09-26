package com.sixflags.kmp.passes.data.api.model

import com.sixflags.kmp.core.domain.model.PassType
import com.sixflags.kmp.passes.domain.PassConstants.REDEMPTION_TYPE_ALT_ADMISSION
import com.sixflags.kmp.passes.domain.PassConstants.SPEEDY_GENERAL
import com.sixflags.kmp.passes.domain.PassConstants.SPEEDY_PREFERRED
import com.sixflags.kmp.passes.domain.PassConstants.SPEEDY_VALET
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal class FolioOrderItemApiModel(
    @SerialName("redeemableId")
    val id: String,
    @SerialName("productName")
    val name: String? = null,
    @SerialName("redemptionType")
    val redemptionType: String,
    @SerialName("validOn")
    val validDateRanges: List<DateTimeRangeApiModel>,
    @SerialName("productLevel")
    val productLevel: String,
    @SerialName("productType")
    val productType: String,
    @SerialName("validAt")
    val parkIds: List<Int>,
) {
    fun isSpeedyLevel(): Boolean {
        return when (productLevel) {
            SPEEDY_PREFERRED, SPEEDY_VALET, SPEEDY_GENERAL -> true
            else -> false
        }
    }

    fun isFrightFest(passType: PassType): Boolean {
        return redemptionType == REDEMPTION_TYPE_ALT_ADMISSION && (passType == PassType.DAY)
    }
}
