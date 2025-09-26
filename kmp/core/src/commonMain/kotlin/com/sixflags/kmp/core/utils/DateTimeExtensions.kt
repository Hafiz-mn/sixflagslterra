package com.sixflags.kmp.core.utils

import com.sixflags.kmp.core.utils.DateTimeUtils.API_DATE_TIME
import com.sixflags.kmp.core.utils.DateTimeUtils.API_DATE_TIME_WITH_MILLIS
import com.soywiz.klock.DateFormat
import com.soywiz.klock.DateTime
import com.soywiz.klock.parseUtc

fun String.parseDateTimeNullable(expectedFormat: DateFormat = DateFormat(API_DATE_TIME)): DateTime? {
    try {
        val parsedDateTime = expectedFormat.parseUtc(this)
        return parsedDateTime
    } catch (e: Exception) {
        return null
    }
}

fun String.parseDateTime(expectedFormat: DateFormat = DateFormat(API_DATE_TIME)): DateTime {
    return expectedFormat.parseUtc(this)
}

fun String.parseDateTimeMillis(expectedFormat: DateFormat = DateFormat(API_DATE_TIME_WITH_MILLIS)): DateTime {
    return expectedFormat.parseUtc(this)
}
