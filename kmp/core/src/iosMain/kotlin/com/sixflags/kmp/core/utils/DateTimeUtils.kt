package com.sixflags.kmp.core.utils

import com.sixflags.kmp.core.utils.DateTimeUtils.convertSecondsToHours
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.NSTimeZone
import platform.Foundation.abbreviation
import platform.Foundation.secondsFromGMT
import platform.Foundation.timeZoneWithName
import platform.UIKit.UIDevice

actual fun mapDateTimeStringWithOffset(dateTime: String, tz: String): String? {
    val incomingFormat = NSDateFormatter().apply {
        dateFormat = "yyyy-MM-dd'T'HH:mm:ssVV"
        if (iOSVersion().startsWith("16")) {
            locale = NSLocale(localeIdentifier = "en_US_POSIX")
        }
    }
    val date = incomingFormat.dateFromString("$dateTime$tz")
    val outgoingFormat = NSDateFormatter().apply {
        dateFormat = "yyyy-MM-dd'T'HH:mm:ssXXX"
        if (iOSVersion().startsWith("16")) {
            locale = NSLocale(localeIdentifier = "en_US_POSIX")
        }
    }
    return if (date != null) {
        return outgoingFormat.stringFromDate(date)
    } else {
        null
    }
}

actual fun mapTimezoneIdToTimezoneShortName(timezoneId: String): String {
    val timezone = NSTimeZone.timeZoneWithName(timezoneId)
    return timezone?.abbreviation.orEmpty()
}

actual fun mapTimezoneIdToHours(timezoneId: String): Int {
    val timezone = NSTimeZone.timeZoneWithName(timezoneId)
    return convertSecondsToHours(timezone?.secondsFromGMT?.toInt() ?: 0)
}

// iOS version - example "16.5.1"
fun iOSVersion() = UIDevice.currentDevice.systemVersion
