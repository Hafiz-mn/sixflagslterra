package com.sixflags.kmp.passes.data.api.model

import com.sixflags.kmp.core.domain.model.PassType
import com.sixflags.kmp.core.utils.DateTimeUtils
import com.sixflags.kmp.core.utils.DateTimeUtils.API_DATE_TIME_WITH_MILLIS
import com.sixflags.kmp.core.utils.parseDateTime
import com.sixflags.kmp.passes.domain.PassConstants.REDEMPTION_TYPE_ADMISSION
import com.sixflags.kmp.passes.domain.PassConstants.REDEMPTION_TYPE_ALT_ADMISSION
import com.sixflags.kmp.passes.domain.PassConstants.REDEMPTION_TYPE_DINING
import com.sixflags.kmp.passes.domain.PassConstants.REDEMPTION_TYPE_PARKING
import com.sixflags.kmp.passes.domain.PassConstants.SPEEDY_GENERAL
import com.sixflags.kmp.passes.domain.PassConstants.SPEEDY_PREFERRED
import com.sixflags.kmp.passes.domain.PassConstants.SPEEDY_VALET
import com.soywiz.klock.DateFormat
import com.soywiz.klock.DateTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class FolioApiModel(
    @SerialName("folioId")
    val id: String,
    @SerialName("firstName")
    val firstName: String?,
    @SerialName("lastName")
    val lastName: String?,
    @SerialName("redeemables")
    val redeemables: List<RedeemableApiModel>,
    @SerialName("activeMediaNumber")
    val mediaNumber: String,
    @SerialName("passType")
    val passType: String?,
    @SerialName("passTypeId")
    val passTypeId: Int,
    @SerialName("isAllParkPassport")
    val isAllParkPassport: Boolean,
    @SerialName("passLevel")
    val passLevel: String,
    @SerialName("terms")
    val terms: String,
    @SerialName("validAt")
    val validParkIds: List<Int>,
    @SerialName("homePark")
    val homeParkId: Int,
    @SerialName("memberLoyalty")
    val hasMembershipLoyalty: Boolean? = false,
    @SerialName("colorCode")
    val colorCode: String,
    @SerialName("redemptionDate")
    val redemptionDate: String? = null,
) {
    /**
     * @return true if the Folio has a [REDEMPTION_TYPE_ADMISSION] that is currently active.
     */
    fun isActive(now: DateTime): Boolean {
        return redeemables.firstOrNull {
            it.type == if (it.hasSpeedy()) {
                REDEMPTION_TYPE_PARKING
            } else if (it.isDining()) {
                REDEMPTION_TYPE_DINING
            } else {
                REDEMPTION_TYPE_ADMISSION
            }
        }
            ?.isActive(now) ?: false
    }

    /**
     * @return true if the Folio has been used.
     */
    fun isUsed(now: DateTime): Boolean {
        var datePattern = ""
        val isCurrentDay = if (!redemptionDate.isNullOrEmpty()) {
            datePattern = if (redemptionDate.length > DateTimeUtils.API_DATE_TIME.length) {
                API_DATE_TIME_WITH_MILLIS
            } else {
                DateTimeUtils.API_DATE_TIME
            }
            redemptionDate.parseDateTime(
                expectedFormat = DateFormat(
                    datePattern,
                ),
            ).date == now.date
        } else {
            false
        }

        return if (!redemptionDate.isNullOrEmpty()) {
            redemptionDate.parseDateTime(
                expectedFormat = DateFormat(
                    datePattern,
                ),
            ) <= now && !isCurrentDay
        } else {
            false
        }
    }

    fun isSpeedy(): Boolean {
        return when (passLevel) {
            SPEEDY_PREFERRED, SPEEDY_VALET, SPEEDY_GENERAL -> true
            else -> false
        }
    }

    fun isFrightFest(passType: PassType): Boolean {
        return redeemables.any { it.type == REDEMPTION_TYPE_ALT_ADMISSION } && (passType == PassType.DAY)
    }

    fun isDailyPass(): Boolean {
        return DAILY_PASS_ID.contains(passTypeId)
    }

    fun isSeasonPass(): Boolean {
        return SEASON_PASS_ID.contains(passTypeId)
    }

    fun isMembership(): Boolean {
        return SEASON_MEMBERSHIP_ID.contains(passTypeId)
    }
}

private val SEASON_PASS_ID = listOf(2, 3)
private val SEASON_MEMBERSHIP_ID = listOf(15, 16, 53, 57, 74)
private val DAILY_PASS_ID = listOf(6, 13, 65)
