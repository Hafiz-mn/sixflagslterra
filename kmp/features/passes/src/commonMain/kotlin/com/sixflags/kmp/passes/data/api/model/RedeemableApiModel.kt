package com.sixflags.kmp.passes.data.api.model

import com.sixflags.kmp.core.utils.parseDateTime
import com.sixflags.kmp.passes.domain.PassConstants.REDEMPTION_TYPE_ALT_ADMISSION
import com.sixflags.kmp.passes.domain.PassConstants.REDEMPTION_TYPE_DINING
import com.sixflags.kmp.passes.domain.PassConstants.REDEMPTION_TYPE_PARKING
import com.sixflags.kmp.passes.domain.PassConstants.SPEEDY_GENERAL
import com.sixflags.kmp.passes.domain.PassConstants.SPEEDY_PREFERRED
import com.sixflags.kmp.passes.domain.PassConstants.SPEEDY_VALET
import com.soywiz.klock.DateTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class RedeemableApiModel(
    @SerialName("redeemableId")
    val id: String,
    @SerialName("productLevelDisplayName")
    val productLevelDisplayName: String,
    @SerialName("productLevelName")
    val productLevelName: String,
    @SerialName("redeemableDates")
    val redeemableDates: List<DateTimeRangeApiModel>,
    @SerialName("folioId")
    val folioId: String,
    @SerialName("name")
    val name: String,
    @SerialName("redemptionType")
    val type: String,
    @SerialName("passTypeId")
    val passTypeId: Int?,
    @SerialName("isAllParkPassport")
    val isAllParkPassport: Boolean,
    @SerialName("licensePlate")
    val licensePlate: String? = null,
    @SerialName("licensePlate2")
    val licensePlate2: String? = null,
) {
    fun isActive(now: DateTime): Boolean {
        return redeemableDates.any {
            val start = it.startDateTime.parseDateTime()
            val end = it.endDateTime.parseDateTime()
            now in start..end
        }
    }

    fun hasSpeedy(): Boolean {
        return type == REDEMPTION_TYPE_PARKING && isSpeedyLevel(productLevelName)
    }

    fun isDining(): Boolean {
        return type == REDEMPTION_TYPE_DINING
    }
    fun isFrightFest(): Boolean {
        return type == REDEMPTION_TYPE_ALT_ADMISSION
    }

    private fun isSpeedyLevel(levelName: String): Boolean {
        return when (levelName) {
            SPEEDY_PREFERRED, SPEEDY_VALET, SPEEDY_GENERAL -> true
            else -> false
        }
    }
}
