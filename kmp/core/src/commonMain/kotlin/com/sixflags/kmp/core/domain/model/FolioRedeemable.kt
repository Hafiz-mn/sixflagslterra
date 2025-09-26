package com.sixflags.kmp.core.domain.model

import com.soywiz.klock.DateTime
import com.soywiz.klock.DateTimeRange

data class FolioRedeemable(
    val id: String,
    val type: FolioRedeemableType,
    val passTypeId: Int?,
    val title: String,
    val validityRange: DateTimeRange,
    val licensePlate: String?,
    val licensePlate2: String?,
    val hasSpeedy: Boolean,
    val isAllParkPassport: Boolean,
) {
    // We shouldn't have any expired redeemables, but its helpful to have a sanity check to be sure
    fun isActive(now: DateTime): Boolean {
        return now in validityRange
    }

    fun isExpired(now: DateTime): Boolean {
        return now !in validityRange
    }
}
