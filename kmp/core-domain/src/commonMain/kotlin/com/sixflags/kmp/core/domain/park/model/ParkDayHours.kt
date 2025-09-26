package com.sixflags.kmp.core.domain.park.model

import com.soywiz.klock.DateTime

data class ParkDayHours(
    val openUtc: DateTime,
    val closeUtc: DateTime,
    val timezoneId: String,
) {
    fun isParkOpen(now: DateTime): Boolean {
        return now in openUtc..closeUtc
    }
}
