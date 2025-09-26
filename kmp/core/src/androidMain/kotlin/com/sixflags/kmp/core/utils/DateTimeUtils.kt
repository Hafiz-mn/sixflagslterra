package com.sixflags.kmp.core.utils

import com.sixflags.kmp.core.utils.DateTimeUtils.convertSecondsToHours
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

actual fun mapDateTimeStringWithOffset(dateTime: String, tz: String): String? {
    val incomingFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssVV")
    val zonedDateTime = ZonedDateTime.parse("$dateTime$tz", incomingFormat)
    val outgoingFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX")
    return outgoingFormat.format(zonedDateTime)
}

actual fun mapTimezoneIdToTimezoneShortName(timezoneId: String): String {
    return ZoneId.SHORT_IDS.entries.firstOrNull { it.value == timezoneId }?.key
        ?: ZoneId.getAvailableZoneIds().firstOrNull { it == timezoneId }?.let {
            val zonedDateTime = ZonedDateTime.now().withZoneSameLocal(ZoneId.of(it))
            val outgoingFormat = DateTimeFormatter.ofPattern("z")
            outgoingFormat.format(zonedDateTime)
        }.orEmpty()
}

actual fun mapTimezoneIdToHours(timezoneId: String): Int {
    val zonedDateTime = ZonedDateTime.now().withZoneSameLocal(ZoneId.of(timezoneId))
    return convertSecondsToHours(zonedDateTime.offset.totalSeconds)
}
