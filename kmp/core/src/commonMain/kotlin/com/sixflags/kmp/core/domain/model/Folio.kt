package com.sixflags.kmp.core.domain.model

import com.sixflags.kmp.core.domain.model.FolioRedeemableType.ALT_GATE_ADMISSION
import com.sixflags.kmp.core.domain.model.FolioRedeemableType.ATTRACTION_PASS
import com.sixflags.kmp.core.domain.model.FolioRedeemableType.DINING
import com.sixflags.kmp.core.domain.model.FolioRedeemableType.FLASH_PASS
import com.sixflags.kmp.core.domain.model.FolioRedeemableType.GATE_ADMISSION
import com.sixflags.kmp.core.domain.model.FolioRedeemableType.GO_KARTS
import com.sixflags.kmp.core.domain.model.FolioRedeemableType.PARKING
import com.sixflags.kmp.core.utils.DateTimeUtils
import com.sixflags.kmp.core.utils.DateTimeUtils.API_DATE_TIME_WITH_MILLIS
import com.sixflags.kmp.core.utils.parseDateTime
import com.soywiz.klock.DateFormat
import com.soywiz.klock.DateTime

/**
 * A [Folio] is a representation of a user's pass and its benefits. When a user orders a new pass/ticket
 * a Folio is created with that users credentials, (such as name, email etc...) then new [FolioRedeemable]s
 * are added to that [Folio].
 *
 * @param passLevel The [PassLevel] of the underlying gate admission redeemable. It is possible
 *                  that other redeemables have a different level.
 * @param passType The [PassType] of the underlying date admission redeemable. It is possible
 *                  that other redeemables have a different level.
 */
data class Folio(
    val id: String,
    val name: String,
    val homeParkId: Int,
    val firstName: String,
    val lastName: String,
    val mediaNumber: String,
    val passType: PassType,
    val passTypeId: Int?,
    val isAllParkPassport: Boolean,
    val passLevel: PassLevel,
    val parkIds: List<Int>,
    val redeemables: List<FolioRedeemable>,
    val hasActiveParkingCoupon: Boolean,
    // We aren't actively using/displaying the following properties on the Folio or Pass,
    // however they are required to be added to the Google / Apple wallets, due to the
    // schema that's already been defined from the previous app version.
    val hasMembershipLoyalty: Boolean,
    val colorCode: String,
    val rawPassLevel: String,
    val isFolioActive: Boolean,
    val redemptionDate: String?,
) {
    val ownerName: String
        get() = "$firstName $lastName".trim()

    fun hasActiveDiningPlan(now: DateTime): Boolean {
        return redeemables.any { it.type == DINING && it.isActive(now) }
    }

    fun hasActiveDiningPass(): Boolean {
        return redeemables.any { it.type == DINING }
    }

    // Parking comes from the BE in two forms - 1. as a redeemable and 2. as a coupon. We
    // Need to validate both to ensure we check if parking is included on this folio.
    fun hasActiveParking(now: DateTime): Boolean {
        return redeemables.any { it.type == PARKING && it.isActive(now) } || hasActiveParkingCoupon
    }

    fun hasActiveFlashPass(now: DateTime): Boolean {
        return redeemables.any { it.type == FLASH_PASS && it.isActive(now) }
    }
    fun hasActiveFrightFest(now: DateTime): Boolean {
        return redeemables.any { it.type == ALT_GATE_ADMISSION && it.isActive(now) }
    }

    fun hasActiveGoKart(now: DateTime): Boolean {
        return redeemables.any { it.type == GO_KARTS && it.isActive(now) }
    }

    fun hasActiveDiscountedFriend(now: DateTime): Boolean {
        return redeemables.any { it.type == FolioRedeemableType.NON_REDEEMABLE && it.isActive(now) }
    }

    fun hasActiveAttractionPass(now: DateTime): Boolean {
        return redeemables.any { it.type == ATTRACTION_PASS && it.isActive(now) }
    }

    fun isActive(now: DateTime): Boolean {
        return redeemables.firstOrNull { it.type == GATE_ADMISSION }
            ?.isActive(now)
            ?: false
    }

    fun isPassUsed(now: DateTime): Boolean {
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
        val isPassTypeSeason = isSeasonPass() || passType == PassType.MEMBERSHIP
        return if (!redemptionDate.isNullOrEmpty()) {
            !isPassTypeSeason && redemptionDate.parseDateTime(
                expectedFormat = DateFormat(
                    datePattern,
                ),
            ) <= now && !isCurrentDay
        } else {
            false
        }
    }
    fun isDailyPass(): Boolean {
        return DAILY_PASS_ID.contains(passTypeId)
    }

    fun isSeasonPass(): Boolean {
        return SEASON_PASS_ID.contains(passTypeId)
    }

    fun isPassExpired(now: DateTime): Boolean {
        return redeemables.firstOrNull()?.isExpired(now) ?: false
    }
}

private val SEASON_PASS_ID = listOf(2, 3)
private val DAILY_PASS_ID = listOf(6, 13, 65)
